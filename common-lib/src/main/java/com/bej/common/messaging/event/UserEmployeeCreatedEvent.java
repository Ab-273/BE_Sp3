package com.bej.common.messaging.event;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserEmployeeCreatedEvent {
    String eventId;
    String keycloakId;
    String fullName;
    String phoneNumber;
    String email;
    Long departmentId;
    String jobTitle;
    String identityCard;
    LocalDate hireDate;
    Instant occurredAt;
}
