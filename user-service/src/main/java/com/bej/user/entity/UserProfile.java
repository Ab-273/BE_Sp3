package com.bej.user.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "user_profiles", indexes = {
        @Index(name = "idx_user_keycloak_id", columnList = "keycloakId", unique = true),
        @Index(name = "idx_user_phone", columnList = "phoneNumber", unique = true),
        @Index(name = "idx_user_email", columnList = "email", unique = true),
        @Index(name = "idx_user_account_type", columnList = "accountType")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, unique = true, length = 36)
    String keycloakId;

    @Column(nullable = false, unique = true, length = 20)
    String phoneNumber;

    @Column(unique = true, length = 150)
    String email;

    @Column(length = 150)
    String fullName;

    LocalDate dob;

    @Column(length = 10)
    String gender;

    @Column(length = 500)
    String avatarUrl;

    @Column(nullable = false, length = 20)
    @Builder.Default
    String accountType = "CUSTOMER"; // CUSTOMER | EMPLOYEE

    @Column(nullable = false, length = 20)
    @Builder.Default
    String status = "ACTIVE"; // ACTIVE | LOCKED | INACTIVE

    @CreationTimestamp
    Instant createdAt;

    @UpdateTimestamp
    Instant updatedAt;
}
