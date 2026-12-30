package com.bej.order.exception;

import com.bej.common.exception.BaseErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum OrderErrorCode implements BaseErrorCode {
    ORDER_NOT_FOUND(4001, "Order not found", HttpStatus.NOT_FOUND),
    CART_EMPTY(4002, "Cart or order items cannot be empty", HttpStatus.BAD_REQUEST),
    SKU_NOT_AVAILABLE(4003, "One or more SKUs are unavailable or out of stock", HttpStatus.CONFLICT),
    INVALID_STATUS_TRANSITION(4004, "Order cannot transition to requested status", HttpStatus.BAD_REQUEST),
    ORDER_ACCESS_DENIED(4005, "You do not own this order", HttpStatus.FORBIDDEN),
    REPAIR_TICKET_NOT_FOUND(4006, "Repair ticket not found", HttpStatus.NOT_FOUND),
    PRODUCT_SERVICE_ERROR(4007, "Failed to verify products with product-service", HttpStatus.SERVICE_UNAVAILABLE);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;
}
