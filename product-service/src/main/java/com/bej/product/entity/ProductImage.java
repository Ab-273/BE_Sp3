package com.bej.product.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "product_images", indexes = {
        @Index(name = "idx_img_product", columnList = "productId"),
        @Index(name = "idx_img_sku", columnList = "skuId")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductImage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, length = 36)
    String productId;

    @Column(length = 36)
    String skuId;

    @Column(nullable = false, length = 500)
    String objectKey;

    @Column(nullable = false, length = 20)
    @Builder.Default
    String imageType = "GALLERY"; // GALLERY | SKU_DETAIL

    @Builder.Default
    int sortOrder = 0;
}
