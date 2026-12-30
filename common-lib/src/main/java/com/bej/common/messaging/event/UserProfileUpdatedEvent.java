package com.bej.common.messaging.event;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserProfileUpdatedEvent {
    String eventId;
    String keycloakId;
    String fullName;
    String phoneNumber;
    String email;
    Instant occurredAt;
}
