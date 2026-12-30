package com.bej.product.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "products", indexes = {
        @Index(name = "idx_prod_cat", columnList = "categoryId"),
        @Index(name = "idx_prod_cat_path", columnList = "categoryPath"),
        @Index(name = "idx_prod_brand", columnList = "brandId"),
        @Index(name = "idx_prod_status", columnList = "status"),
        @Index(name = "idx_prod_slug", columnList = "slug", unique = true)
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false)
    Long categoryId;

    @Column(length = 255)
    String categoryPath; // Denormalized for fast subtree queries (No JOIN)

    Long brandId;

    @Column(nullable = false, length = 255)
    String name;

    @Column(nullable = false, unique = true, length = 255)
    String slug;

    @Column(unique = true, length = 50)
    String productCode;

    @Column(nullable = false, length = 30)
    @Builder.Default
    String productType = "PHYSICAL"; // PHYSICAL | ELECTRONICS | CONSUMABLE | SERVICE

    @Column(columnDefinition = "TEXT")
    String description;

    @Column(columnDefinition = "JSON")
    String specsJson;

    @Column(length = 500)
    String thumbnailKey; // MinIO object key

    @Builder.Default
    int warrantyMonths = 0;

    @Builder.Default
    int returnDays = 7;

    @Builder.Default
    boolean supportsRepair = false;

    @Column(nullable = false, length = 20)
    @Builder.Default
    String status = "ACTIVE"; // DRAFT | ACTIVE | INACTIVE

    @CreationTimestamp
    Instant createdAt;

    @UpdateTimestamp
    Instant updatedAt;
}
