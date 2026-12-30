package com.bej.common.messaging.event;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderCompletedEvent {
    String eventId;
    String orderId;
    String orderType;
    BigDecimal totalAmount;
    LocalDate orderDate;
    List<OrderCreatedEvent.OrderItemPayload> items;
    Instant occurredAt;
}
