package com.bej.common.messaging.event;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderCreatedEvent {
    String eventId;
    String orderId;
    String orderCode;
    String userId;
    List<OrderItemPayload> items;
    Instant occurredAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class OrderItemPayload {
        String productId;
        String skuId;
        int quantity;
        BigDecimal unitPrice;
    }
}
