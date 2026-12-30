package com.bej.order.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "order_status_history", indexes = {
        @Index(name = "idx_history_order", columnList = "orderId")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, length = 36)
    String orderId;

    @Column(length = 20)
    String fromStatus;

    @Column(nullable = false, length = 20)
    String toStatus;

    @Column(length = 255)
    String reason;

    @Column(length = 36)
    String changedBy;

    @CreationTimestamp
    Instant createdAt;
}
