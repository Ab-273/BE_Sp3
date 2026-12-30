package com.bej.order.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "orders", indexes = {
        @Index(name = "idx_order_code", columnList = "orderCode", unique = true),
        @Index(name = "idx_order_user", columnList = "userId"),
        @Index(name = "idx_order_phone", columnList = "phoneNumber"),
        @Index(name = "idx_order_status", columnList = "status"),
        @Index(name = "idx_order_created", columnList = "createdAt")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, unique = true, length = 30)
    String orderCode;

    @Column(nullable = false, length = 36)
    String userId; // keycloakId

    @Column(nullable = false, length = 20)
    @Builder.Default
    String orderType = "SALE"; // SALE | REPAIR

    @Column(nullable = false, length = 20)
    @Builder.Default
    String status = "PENDING"; // PENDING | CONFIRMED | PROCESSING | SHIPPING | COMPLETED | CANCELLED

    @Column(nullable = false, length = 20)
    @Builder.Default
    String paymentMethod = "COD"; // COD | BANK_TRANSFER | CARD

    @Column(nullable = false, length = 20)
    @Builder.Default
    String paymentStatus = "UNPAID"; // UNPAID | PAID | REFUNDED

    @Column(nullable = false, length = 150)
    String customerName;

    @Column(nullable = false, length = 20)
    String phoneNumber;

    @Column(length = 150)
    String email;

    @Column(length = 500)
    String shippingAddress;

    @Column(nullable = false, precision = 15, scale = 2)
    @Builder.Default
    BigDecimal subtotalAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    @Builder.Default
    BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    @Builder.Default
    BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    String note;

    @CreationTimestamp
    Instant createdAt;

    @UpdateTimestamp
    Instant updatedAt;
}
