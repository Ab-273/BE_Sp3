package com.bej.common.messaging.event;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderCancelledEvent {
    String eventId;
    String orderId;
    String reason;
    List<OrderCreatedEvent.OrderItemPayload> items;
    Instant occurredAt;
}
