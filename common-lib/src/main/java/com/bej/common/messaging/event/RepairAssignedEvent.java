package com.bej.common.messaging.event;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RepairAssignedEvent {
    String eventId;
    String orderId;
    String repairTicketId;
    String technicianEmployeeId;
    String deviceModel;
    String issueDescription;
    Instant dueAt;
    Instant occurredAt;
}
