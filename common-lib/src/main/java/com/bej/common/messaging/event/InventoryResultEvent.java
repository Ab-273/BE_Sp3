package com.bej.common.messaging.event;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryResultEvent {
    String eventId;
    String orderId;
    boolean reserved;
    String reason;
    Instant occurredAt;
}
