package com.bej.staff.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "employees", indexes = {
        @Index(name = "idx_emp_user_id", columnList = "userId", unique = true),
        @Index(name = "idx_emp_code", columnList = "employeeCode", unique = true),
        @Index(name = "idx_emp_dept", columnList = "departmentId")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, unique = true, length = 36)
    String userId; // keycloakId synced from user-service

    @Column(nullable = false, unique = true, length = 30)
    String employeeCode;

    @Column(nullable = false, length = 150)
    String fullName; // snapshot synced via RabbitMQ

    @Column(length = 20)
    String phoneNumber; // snapshot

    @Column(length = 150)
    String email; // snapshot

    @Column(unique = true, length = 20)
    String identityCard;

    Long departmentId; // No FK / No JOIN

    @Column(length = 100)
    String jobTitle;

    LocalDate hireDate;

    @Column(nullable = false, length = 20)
    @Builder.Default
    String employmentStatus = "ACTIVE"; // ACTIVE | ON_LEAVE | TERMINATED

    @CreationTimestamp
    Instant createdAt;

    @UpdateTimestamp
    Instant updatedAt;
}
