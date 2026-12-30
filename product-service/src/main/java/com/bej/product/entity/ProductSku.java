package com.bej.product.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "product_skus", indexes = {
        @Index(name = "idx_sku_product_id", columnList = "productId"),
        @Index(name = "idx_sku_code", columnList = "skuCode", unique = true)
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductSku {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, length = 36)
    String productId; // No FK / No JOIN

    @Column(nullable = false, unique = true, length = 80)
    String skuCode;

    @Column(columnDefinition = "JSON")
    String variantAttributesJson; // e.g. {"color":"Black","size":"L"} or {}

    @Column(length = 255)
    String variantLabel; // e.g. "Black - Size L"

    @Column(length = 500)
    String thumbnailKey;

    @Column(nullable = false, precision = 15, scale = 2)
    @Builder.Default
    BigDecimal costPrice = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    @Builder.Default
    BigDecimal originalPrice = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    @Builder.Default
    BigDecimal sellingPrice = BigDecimal.ZERO;

    @Builder.Default
    int weightGrams = 0;

    @Builder.Default
    int stockQuantity = 0;

    @Builder.Default
    int reservedQuantity = 0;

    @Builder.Default
    int soldQuantity = 0;

    @Builder.Default
    int minStockAlert = 5;

    @Column(nullable = false, length = 20)
    @Builder.Default
    String status = "ACTIVE"; // ACTIVE | OUT_OF_STOCK | INACTIVE

    @Version
    Long version;

    @CreationTimestamp
    Instant createdAt;

    @UpdateTimestamp
    Instant updatedAt;
}
