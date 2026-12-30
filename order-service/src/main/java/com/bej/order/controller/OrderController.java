package com.bej.order.controller;

import com.bej.common.dto.ApiResponse;
import com.bej.common.dto.PageResponse;
import com.bej.order.dto.CreateOrderRequest;
import com.bej.order.dto.OrderDetailResponse;
import com.bej.order.entity.Order;
import com.bej.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderDetailResponse> createOrder(
            @RequestBody @Valid CreateOrderRequest req,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey) {
        return ApiResponse.success("Order placed", orderService.createOrder(req, idempotencyKey));
    }

    @GetMapping("/me")
    public ApiResponse<PageResponse<Order>> listMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(orderService.listMyOrders(page, size));
    }

    @GetMapping("/me/{orderId}")
    public ApiResponse<OrderDetailResponse> getMyOrderDetail(@PathVariable String orderId) {
        return ApiResponse.success(orderService.getMyOrderDetail(orderId));
    }

    @PostMapping("/me/{orderId}/cancel")
    public ApiResponse<Order> cancelMyOrder(
            @PathVariable String orderId,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        return ApiResponse.success(orderService.cancelMyOrder(orderId, reason));
    }
}
