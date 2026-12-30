package com.bej.order.controller;

import com.bej.common.dto.ApiResponse;
import com.bej.common.dto.PageResponse;
import com.bej.order.dto.OrderDetailResponse;
import com.bej.order.dto.UpdateOrderStatusRequest;
import com.bej.order.entity.Order;
import com.bej.order.entity.RepairTicket;
import com.bej.order.service.OrderReportService;
import com.bej.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;
    private final OrderReportService reportService;

    @GetMapping("/orders")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ORDER_MANAGE')")
    public ApiResponse<PageResponse<Order>> listOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String phone,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(orderService.listAdminOrders(status, phone, page, size));
    }

    @GetMapping("/orders/{orderId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ORDER_MANAGE')")
    public ApiResponse<OrderDetailResponse> getOrderDetail(@PathVariable String orderId) {
        return ApiResponse.success(orderService.getOrderDetailInternal(orderId));
    }

    @PatchMapping("/orders/{orderId}/status")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ORDER_MANAGE')")
    public ApiResponse<Order> updateStatus(
            @PathVariable String orderId,
            @RequestBody @Valid UpdateOrderStatusRequest req) {
        return ApiResponse.success(orderService.updateOrderStatus(orderId, req.getStatus(), req.getReason()));
    }

    @PatchMapping("/repairs/{orderId}/assign")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ORDER_MANAGE', 'REPAIR_PROCESS')")
    public ApiResponse<RepairTicket> assignTechnician(
            @PathVariable String orderId,
            @RequestBody Map<String, String> body) {
        return ApiResponse.success(orderService.assignRepairTechnician(
                orderId, body.get("technicianEmployeeId"), body.get("diagnosisNote")));
    }

    @GetMapping("/reports/revenue")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'REPORT_VIEW')")
    public ApiResponse<Map<String, Object>> getRevenueReport(
            @RequestParam int year,
            @RequestParam(required = false) Integer month) {
        return ApiResponse.success(reportService.getRevenueReport(year, month));
    }

    @GetMapping("/reports/top-products")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'REPORT_VIEW')")
    public ApiResponse<List<Map<String, Object>>> getTopProducts(
            @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.success(reportService.getTopProducts(limit));
    }
}
