package com.bej.product.service;

import com.bej.common.messaging.MessagingConstants;
import com.bej.common.messaging.event.InventoryAuditEvent;
import com.bej.common.messaging.event.InventoryResultEvent;
import com.bej.common.messaging.event.OrderCancelledEvent;
import com.bej.common.messaging.event.OrderCreatedEvent;
import com.bej.product.entity.InventoryTransaction;
import com.bej.product.entity.ProductSku;
import com.bej.product.entity.StockReservation;
import com.bej.product.repository.InventoryTransactionRepository;
import com.bej.product.repository.ProductSkuRepository;
import com.bej.product.repository.StockReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.CacheManager;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventorySagaService {

    private final ProductSkuRepository skuRepository;
    private final StockReservationRepository reservationRepository;
    private final InventoryTransactionRepository inventoryTxRepository;
    private final ProductService productService;
    private final RabbitTemplate rabbitTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final CacheManager cacheManager;

    @Transactional
    @RabbitListener(queues = MessagingConstants.Q_PRODUCT_ORDER_CREATED)
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Received order.created for orderId={}", event.getOrderId());

        // Idempotency check
        if (reservationRepository.existsByOrderId(event.getOrderId())) {
            log.warn("Duplicate order.created ignored for orderId={}", event.getOrderId());
            return;
        }

        List<String> skuIds = event.getItems().stream().map(OrderCreatedEvent.OrderItemPayload::getSkuId).toList();
        Map<String, ProductSku> skuMap = new HashMap<>();
        skuRepository.findAllByIdIn(skuIds).forEach(s -> skuMap.put(s.getId(), s));

        // Validate all SKUs have sufficient stock
        for (var item : event.getItems()) {
            ProductSku sku = skuMap.get(item.getSkuId());
            if (sku == null || sku.getStockQuantity() < item.getQuantity()) {
                String reason = (sku == null)
                        ? "SKU not found: " + item.getSkuId()
                        : "Insufficient stock for SKU " + sku.getSkuCode();
                log.warn("Inventory rejected for orderId={}: {}", event.getOrderId(), reason);

                rabbitTemplate.convertAndSend(
                        MessagingConstants.INVENTORY_EXCHANGE,
                        MessagingConstants.RK_INVENTORY_REJECTED,
                        InventoryResultEvent.builder()
                                .eventId(UUID.randomUUID().toString())
                                .orderId(event.getOrderId())
                                .reserved(false)
                                .reason(reason)
                                .occurredAt(Instant.now())
                                .build()
                );
                return;
            }
        }

        // Deduct stock atomically (Optimistic lock @Version protects concurrent updates)
        Set<String> affectedProductIds = new HashSet<>();
        for (var item : event.getItems()) {
            ProductSku sku = skuMap.get(item.getSkuId());
            sku.setStockQuantity(sku.getStockQuantity() - item.getQuantity());
            sku.setSoldQuantity(sku.getSoldQuantity() + item.getQuantity());
            if (sku.getStockQuantity() == 0) {
                sku.setStatus("OUT_OF_STOCK");
            }
            skuRepository.save(sku);
            affectedProductIds.add(sku.getProductId());

            reservationRepository.save(StockReservation.builder()
                    .orderId(event.getOrderId())
                    .skuId(sku.getId())
                    .quantity(item.getQuantity())
                    .status("COMMITTED")
                    .build());

            inventoryTxRepository.save(InventoryTransaction.builder()
                    .skuId(sku.getId())
                    .type("SALE")
                    .quantityChange(-item.getQuantity())
                    .unitCost(sku.getCostPrice())
                    .referenceId(event.getOrderId())
                    .note("Order " + event.getOrderCode())
                    .createdBy(event.getUserId())
                    .build());

            kafkaTemplate.send(MessagingConstants.TOPIC_INVENTORY_AUDIT, sku.getId(),
                    InventoryAuditEvent.builder()
                            .eventId(UUID.randomUUID().toString())
                            .skuId(sku.getId())
                            .productId(sku.getProductId())
                            .type("SALE")
                            .quantityChange(-item.getQuantity())
                            .unitCost(sku.getCostPrice())
                            .referenceId(event.getOrderId())
                            .note("Order " + event.getOrderCode())
                            .createdBy(event.getUserId())
                            .occurredAt(Instant.now())
                            .build());
        }

        // Evict cache & re-sync ES
        var cache = cacheManager.getCache("product:detail");
        for (String pid : affectedProductIds) {
            if (cache != null) cache.evict(pid);
            productService.syncProductToSearch(pid);
        }

        rabbitTemplate.convertAndSend(
                MessagingConstants.INVENTORY_EXCHANGE,
                MessagingConstants.RK_INVENTORY_RESERVED,
                InventoryResultEvent.builder()
                        .eventId(UUID.randomUUID().toString())
                        .orderId(event.getOrderId())
                        .reserved(true)
                        .occurredAt(Instant.now())
                        .build()
        );
        log.info("Inventory reserved for orderId={}", event.getOrderId());
    }

    @Transactional
    @RabbitListener(queues = MessagingConstants.Q_PRODUCT_ORDER_CANCELLED)
    public void handleOrderCancelled(OrderCancelledEvent event) {
        log.info("Received order.cancelled for orderId={}", event.getOrderId());
        List<StockReservation> reservations = reservationRepository.findAllByOrderId(event.getOrderId());
        if (reservations.isEmpty()) {
            log.info("No stock reservation found for cancelled orderId={}", event.getOrderId());
            return;
        }

        Set<String> affectedProductIds = new HashSet<>();
        for (StockReservation res : reservations) {
            if ("RELEASED".equals(res.getStatus())) continue;
            skuRepository.findById(res.getSkuId()).ifPresent(sku -> {
                sku.setStockQuantity(sku.getStockQuantity() + res.getQuantity());
                sku.setSoldQuantity(Math.max(0, sku.getSoldQuantity() - res.getQuantity()));
                if (sku.getStockQuantity() > 0 && "OUT_OF_STOCK".equals(sku.getStatus())) {
                    sku.setStatus("ACTIVE");
                }
                skuRepository.save(sku);
                affectedProductIds.add(sku.getProductId());

                inventoryTxRepository.save(InventoryTransaction.builder()
                        .skuId(sku.getId())
                        .type("RETURN")
                        .quantityChange(res.getQuantity())
                        .unitCost(sku.getCostPrice())
                        .referenceId(event.getOrderId())
                        .note("Order cancelled: " + event.getReason())
                        .build());
            });
            res.setStatus("RELEASED");
            reservationRepository.save(res);
        }

        var cache = cacheManager.getCache("product:detail");
        for (String pid : affectedProductIds) {
            if (cache != null) cache.evict(pid);
            productService.syncProductToSearch(pid);
        }
    }
}
