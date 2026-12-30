package com.bej.product.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "stock_reservations", indexes = {
        @Index(name = "idx_res_order_sku", columnList = "orderId,skuId", unique = true),
        @Index(name = "idx_res_order", columnList = "orderId")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StockReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, length = 36)
    String orderId;

    @Column(nullable = false, length = 36)
    String skuId;

    int quantity;

    @Column(nullable = false, length = 20)
    @Builder.Default
    String status = "RESERVED"; // RESERVED | COMMITTED | RELEASED

    @CreationTimestamp
    Instant createdAt;
}
