package com.bej.common.messaging.event;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryAuditEvent {
    String eventId;
    String skuId;
    String productId;
    String type;
    int quantityChange;
    BigDecimal unitCost;
    String referenceId;
    String note;
    String createdBy;
    Instant occurredAt;
}
