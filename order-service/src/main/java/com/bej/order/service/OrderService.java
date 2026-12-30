package com.bej.order.service;

import com.bej.common.dto.ApiResponse;
import com.bej.common.dto.InternalSkuResponse;
import com.bej.common.dto.PageResponse;
import com.bej.common.exception.AppException;
import com.bej.common.messaging.MessagingConstants;
import com.bej.common.messaging.event.*;
import com.bej.common.security.SecurityUtils;
import com.bej.order.dto.CreateOrderRequest;
import com.bej.order.dto.OrderDetailResponse;
import com.bej.order.entity.Order;
import com.bej.order.entity.OrderItem;
import com.bej.order.entity.OrderStatusHistory;
import com.bej.order.entity.RepairTicket;
import com.bej.order.exception.OrderErrorCode;
import com.bej.order.repository.OrderItemRepository;
import com.bej.order.repository.OrderRepository;
import com.bej.order.repository.OrderStatusHistoryRepository;
import com.bej.order.repository.RepairTicketRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final RepairTicketRepository repairTicketRepository;
    private final CartService cartService;
    private final RestClient productRestClient;
    private final RabbitTemplate rabbitTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Transactional
    public OrderDetailResponse createOrder(CreateOrderRequest req, String idempotencyKey) {
        String userId = SecurityUtils.getCurrentUserId();

        // Redis Idempotency check (prevent double-click duplicate orders)
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            String idemKey = "idem:order:" + userId + ":" + idempotencyKey;
            String existingOrderId = redisTemplate.opsForValue().get(idemKey);
            if (existingOrderId != null) {
                log.info("Idempotent replay returning existing orderId={}", existingOrderId);
                return getOrderDetailInternal(existingOrderId);
            }
        }

        List<String> skuIds = req.getItems().stream().map(CreateOrderRequest.OrderItemReq::getSkuId).distinct().toList();
        Map<String, InternalSkuResponse> skuMap = fetchSkusFromProductService(skuIds);

        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItem> pendingItems = new ArrayList<>();

        for (var itemReq : req.getItems()) {
            InternalSkuResponse sku = skuMap.get(itemReq.getSkuId());
            if (sku == null || !"ACTIVE".equalsIgnoreCase(sku.getStatus()) || sku.getStockQuantity() < itemReq.getQuantity()) {
                throw new AppException(OrderErrorCode.SKU_NOT_AVAILABLE,
                        "SKU unavailable or insufficient stock: " + itemReq.getSkuId());
            }

            BigDecimal lineTotal = sku.getSellingPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            subtotal = subtotal.add(lineTotal);

            pendingItems.add(OrderItem.builder()
                    .productId(sku.getProductId())
                    .skuId(sku.getSkuId())
                    .skuCodeSnapshot(sku.getSkuCode())
                    .productNameSnapshot(sku.getProductName())
                    .variantAttributesSnapshot(writeJson(sku.getVariantAttributes()))
                    .variantLabelSnapshot(sku.getVariantLabel())
                    .thumbnailSnapshot(sku.getThumbnailKey())
                    .warrantyMonthsSnapshot(sku.getWarrantyMonths())
                    .unitPrice(sku.getSellingPrice())
                    .quantity(itemReq.getQuantity())
                    .lineTotal(lineTotal)
                    .build());
        }

        BigDecimal discount = req.getDiscountAmount() != null ? req.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal totalAmount = subtotal.subtract(discount).max(BigDecimal.ZERO);

        String orderCode = "ORD-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        Order order = orderRepository.save(Order.builder()
                .orderCode(orderCode)
                .userId(userId)
                .orderType(req.getOrderType().toUpperCase())
                .status("PENDING")
                .paymentMethod(req.getPaymentMethod().toUpperCase())
                .paymentStatus("UNPAID")
                .customerName(req.getCustomerName())
                .phoneNumber(req.getPhoneNumber())
                .email(req.getEmail())
                .shippingAddress(req.getShippingAddress())
                .subtotalAmount(subtotal)
                .discountAmount(discount)
                .totalAmount(totalAmount)
                .note(req.getNote())
                .build());

        pendingItems.forEach(i -> i.setOrderId(order.getId()));
        List<OrderItem> savedItems = orderItemRepository.saveAll(pendingItems);

        OrderStatusHistory initHistory = historyRepository.save(OrderStatusHistory.builder()
                .orderId(order.getId())
                .fromStatus(null)
                .toStatus("PENDING")
                .reason("Order created")
                .changedBy(userId)
                .build());

        RepairTicket ticket = null;
        if ("REPAIR".equalsIgnoreCase(order.getOrderType()) && req.getDeviceModel() != null) {
            ticket = repairTicketRepository.save(RepairTicket.builder()
                    .orderId(order.getId())
                    .deviceModel(req.getDeviceModel())
                    .serialImei(req.getSerialImei())
                    .issueDescription(req.getIssueDescription())
                    .estimatedCost(totalAmount)
                    .build());
        }

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            redisTemplate.opsForValue().set("idem:order:" + userId + ":" + idempotencyKey, order.getId(), Duration.ofMinutes(10));
        }

        // Start Saga: publish order.created to RabbitMQ
        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(order.getId())
                .orderCode(order.getOrderCode())
                .userId(userId)
                .items(savedItems.stream().map(i -> OrderCreatedEvent.OrderItemPayload.builder()
                        .productId(i.getProductId())
                        .skuId(i.getSkuId())
                        .quantity(i.getQuantity())
                        .unitPrice(i.getUnitPrice())
                        .build()).toList())
                .occurredAt(Instant.now())
                .build();

        rabbitTemplate.convertAndSend(MessagingConstants.ORDER_EXCHANGE, MessagingConstants.RK_ORDER_CREATED, event);
        log.info("Published order.created for orderId={}", order.getId());

        return OrderDetailResponse.builder()
                .order(order)
                .items(savedItems)
                .history(List.of(initHistory))
                .repairTicket(ticket)
                .build();
    }

    // ==================== SAGA LISTENERS ====================

    @Transactional
    @RabbitListener(queues = MessagingConstants.Q_ORDER_INVENTORY_RESERVED)
    public void handleInventoryReserved(InventoryResultEvent event) {
        log.info("Received inventory.reserved for orderId={}", event.getOrderId());
        orderRepository.findById(event.getOrderId()).ifPresent(order -> {
            if (!"PENDING".equals(order.getStatus())) return;
            order.setStatus("CONFIRMED");
            orderRepository.save(order);

            historyRepository.save(OrderStatusHistory.builder()
                    .orderId(order.getId())
                    .fromStatus("PENDING")
                    .toStatus("CONFIRMED")
                    .reason("Inventory reserved")
                    .changedBy("SYSTEM")
                    .build());

            // Clear purchased SKUs from Redis Cart
            List<String> skuIds = orderItemRepository.findAllByOrderId(order.getId()).stream()
                    .map(OrderItem::getSkuId).toList();
            cartService.removeItems(order.getUserId(), skuIds);
        });
    }

    @Transactional
    @RabbitListener(queues = MessagingConstants.Q_ORDER_INVENTORY_REJECTED)
    public void handleInventoryRejected(InventoryResultEvent event) {
        log.warn("Received inventory.rejected for orderId={}: {}", event.getOrderId(), event.getReason());
        orderRepository.findById(event.getOrderId()).ifPresent(order -> {
            if (!"PENDING".equals(order.getStatus())) return;
            order.setStatus("CANCELLED");
            orderRepository.save(order);

            historyRepository.save(OrderStatusHistory.builder()
                    .orderId(order.getId())
                    .fromStatus("PENDING")
                    .toStatus("CANCELLED")
                    .reason("Inventory rejected: " + event.getReason())
                    .changedBy("SYSTEM")
                    .build());
        });
    }

    // ==================== CUSTOMER & ADMIN QUERIES / UPDATES ====================

    public PageResponse<Order> listMyOrders(int page, int size) {
        String userId = SecurityUtils.getCurrentUserId();
        Page<Order> result = orderRepository.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size));
        return toPageResponse(result);
    }

    public OrderDetailResponse getMyOrderDetail(String orderId) {
        String userId = SecurityUtils.getCurrentUserId();
        OrderDetailResponse detail = getOrderDetailInternal(orderId);
        if (!detail.getOrder().getUserId().equals(userId)) {
            throw new AppException(OrderErrorCode.ORDER_ACCESS_DENIED);
        }
        return detail;
    }

    @Transactional
    public Order cancelMyOrder(String orderId, String reason) {
        String userId = SecurityUtils.getCurrentUserId();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(OrderErrorCode.ORDER_NOT_FOUND));
        if (!order.getUserId().equals(userId)) {
            throw new AppException(OrderErrorCode.ORDER_ACCESS_DENIED);
        }
        if (!List.of("PENDING", "CONFIRMED").contains(order.getStatus())) {
            throw new AppException(OrderErrorCode.INVALID_STATUS_TRANSITION,
                    "Only PENDING or CONFIRMED orders can be cancelled");
        }
        return performStatusUpdate(order, "CANCELLED", reason != null ? reason : "Cancelled by customer", userId);
    }

    public PageResponse<Order> listAdminOrders(String status, String phone, int page, int size) {
        var pageable = PageRequest.of(page, size);
        Page<Order> result;
        if (phone != null && !phone.isBlank()) {
            result = orderRepository.findByPhoneNumberContainingOrderByCreatedAtDesc(phone, pageable);
        } else if (status != null && !status.isBlank()) {
            result = orderRepository.findByStatusOrderByCreatedAtDesc(status.toUpperCase(), pageable);
        } else {
            result = orderRepository.findAll(pageable);
        }
        return toPageResponse(result);
    }

    public OrderDetailResponse getOrderDetailInternal(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(OrderErrorCode.ORDER_NOT_FOUND));
        List<OrderItem> items = orderItemRepository.findAllByOrderId(orderId);
        List<OrderStatusHistory> history = historyRepository.findAllByOrderIdOrderByCreatedAtAsc(orderId);
        RepairTicket ticket = repairTicketRepository.findByOrderId(orderId).orElse(null);
        return OrderDetailResponse.builder()
                .order(order).items(items).history(history).repairTicket(ticket).build();
    }

    @Transactional
    public Order updateOrderStatus(String orderId, String newStatus, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(OrderErrorCode.ORDER_NOT_FOUND));
        return performStatusUpdate(order, newStatus.toUpperCase(), reason, SecurityUtils.getCurrentUserId());
    }

    @Transactional
    public RepairTicket assignRepairTechnician(String orderId, String technicianEmployeeId, String diagnosisNote) {
        RepairTicket ticket = repairTicketRepository.findByOrderId(orderId)
                .orElseThrow(() -> new AppException(OrderErrorCode.REPAIR_TICKET_NOT_FOUND));
        ticket.setAssignedTechnicianId(technicianEmployeeId);
        if (diagnosisNote != null) ticket.setDiagnosisNote(diagnosisNote);
        RepairTicket saved = repairTicketRepository.save(ticket);

        rabbitTemplate.convertAndSend(
                MessagingConstants.ORDER_EXCHANGE,
                MessagingConstants.RK_REPAIR_ASSIGNED,
                RepairAssignedEvent.builder()
                        .eventId(UUID.randomUUID().toString())
                        .orderId(orderId)
                        .repairTicketId(saved.getId())
                        .technicianEmployeeId(technicianEmployeeId)
                        .deviceModel(saved.getDeviceModel())
                        .issueDescription(saved.getIssueDescription())
                        .dueAt(saved.getEstimatedCompletionAt())
                        .occurredAt(Instant.now())
                        .build()
        );
        return saved;
    }

    // ==================== HELPERS ====================

    private Order performStatusUpdate(Order order, String toStatus, String reason, String actor) {
        String fromStatus = order.getStatus();
        if (fromStatus.equals(toStatus)) return order;

        order.setStatus(toStatus);
        if ("COMPLETED".equals(toStatus)) {
            order.setPaymentStatus("PAID");
        }
        Order saved = orderRepository.save(order);

        historyRepository.save(OrderStatusHistory.builder()
                .orderId(order.getId())
                .fromStatus(fromStatus)
                .toStatus(toStatus)
                .reason(reason)
                .changedBy(actor)
                .build());

        List<OrderItem> items = orderItemRepository.findAllByOrderId(order.getId());
        List<OrderCreatedEvent.OrderItemPayload> payloads = items.stream()
                .map(i -> OrderCreatedEvent.OrderItemPayload.builder()
                        .productId(i.getProductId()).skuId(i.getSkuId())
                        .quantity(i.getQuantity()).unitPrice(i.getUnitPrice()).build())
                .toList();

        if ("CANCELLED".equals(toStatus) && !"PENDING".equals(fromStatus)) {
            // Release previously reserved stock
            rabbitTemplate.convertAndSend(MessagingConstants.ORDER_EXCHANGE, MessagingConstants.RK_ORDER_CANCELLED,
                    OrderCancelledEvent.builder()
                            .eventId(UUID.randomUUID().toString())
                            .orderId(order.getId())
                            .reason(reason)
                            .items(payloads)
                            .occurredAt(Instant.now())
                            .build());
        } else if ("COMPLETED".equals(toStatus)) {
            // Publish to Kafka for real-time revenue stats read model
            kafkaTemplate.send(MessagingConstants.TOPIC_ORDER_COMPLETED, order.getId(),
                    OrderCompletedEvent.builder()
                            .eventId(UUID.randomUUID().toString())
                            .orderId(order.getId())
                            .orderType(order.getOrderType())
                            .totalAmount(order.getTotalAmount())
                            .orderDate(LocalDate.now())
                            .items(payloads)
                            .occurredAt(Instant.now())
                            .build());
        }
        return saved;
    }

    private Map<String, InternalSkuResponse> fetchSkusFromProductService(List<String> skuIds) {
        try {
            String idsParam = String.join(",", skuIds);
            ApiResponse<List<InternalSkuResponse>> resp = productRestClient.get()
                    .uri("/internal/v1/skus/batch?ids={ids}", idsParam)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            if (resp == null || resp.getData() == null) {
                throw new AppException(OrderErrorCode.PRODUCT_SERVICE_ERROR);
            }
            return resp.getData().stream()
                    .collect(Collectors.toMap(InternalSkuResponse::getSkuId, Function.identity()));
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to fetch SKUs from product-service", e);
            throw new AppException(OrderErrorCode.PRODUCT_SERVICE_ERROR);
        }
    }

    private PageResponse<Order> toPageResponse(Page<Order> p) {
        return PageResponse.<Order>builder()
                .items(p.getContent())
                .page(p.getNumber())
                .size(p.getSize())
                .totalElements(p.getTotalElements())
                .totalPages(p.getTotalPages())
                .build();
    }

    private String writeJson(Object obj) {
        if (obj == null) return null;
        try { return objectMapper.writeValueAsString(obj); } catch (Exception e) { return null; }
    }
}
