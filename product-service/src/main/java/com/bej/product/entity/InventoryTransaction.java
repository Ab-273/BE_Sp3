package com.bej.product.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "inventory_transactions", indexes = {
        @Index(name = "idx_inv_tx_sku", columnList = "skuId"),
        @Index(name = "idx_inv_tx_ref", columnList = "referenceId")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, length = 36)
    String skuId;

    @Column(nullable = false, length = 20)
    String type; // IMPORT | EXPORT | SALE | RETURN | ADJUST

    int quantityChange;

    @Column(precision = 15, scale = 2)
    BigDecimal unitCost;

    @Column(length = 100)
    String referenceId;

    @Column(length = 255)
    String note;

    @Column(length = 36)
    String createdBy;

    @CreationTimestamp
    Instant createdAt;
}
