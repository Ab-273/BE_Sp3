package com.bej.order.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items", indexes = {
        @Index(name = "idx_order_item_order", columnList = "orderId"),
        @Index(name = "idx_order_item_sku", columnList = "skuId")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, length = 36)
    String orderId; // No FK / No JOIN

    @Column(nullable = false, length = 36)
    String productId;

    @Column(nullable = false, length = 36)
    String skuId;

    @Column(length = 80)
    String skuCodeSnapshot;

    @Column(nullable = false, length = 255)
    String productNameSnapshot;

    @Column(columnDefinition = "JSON")
    String variantAttributesSnapshot;

    @Column(length = 255)
    String variantLabelSnapshot;

    @Column(length = 500)
    String thumbnailSnapshot;

    int warrantyMonthsSnapshot;

    @Column(nullable = false, precision = 15, scale = 2)
    BigDecimal unitPrice;

    int quantity;

    @Column(nullable = false, precision = 15, scale = 2)
    BigDecimal lineTotal;
}
