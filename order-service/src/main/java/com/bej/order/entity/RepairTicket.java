package com.bej.order.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "repair_tickets", indexes = {
        @Index(name = "idx_repair_order", columnList = "orderId", unique = true),
        @Index(name = "idx_repair_imei", columnList = "serialImei")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RepairTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, unique = true, length = 36)
    String orderId;

    @Column(nullable = false, length = 150)
    String deviceModel;

    @Column(length = 100)
    String serialImei;

    @Column(columnDefinition = "TEXT")
    String issueDescription;

    @Column(columnDefinition = "TEXT")
    String diagnosisNote;

    @Column(precision = 15, scale = 2)
    BigDecimal estimatedCost;

    @Builder.Default
    boolean customerApproved = false;

    @Column(length = 36)
    String assignedTechnicianId;

    Instant estimatedCompletionAt;

    @CreationTimestamp
    Instant createdAt;

    @UpdateTimestamp
    Instant updatedAt;
}
