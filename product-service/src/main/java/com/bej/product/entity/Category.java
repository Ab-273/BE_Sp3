package com.bej.product.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "categories", indexes = {
        @Index(name = "idx_cat_parent", columnList = "parentId"),
        @Index(name = "idx_cat_path", columnList = "path"),
        @Index(name = "idx_cat_slug", columnList = "slug", unique = true)
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    Long parentId; // null for root category (No FK)

    @Column(nullable = false, length = 100)
    String name;

    @Column(nullable = false, unique = true, length = 100)
    String slug;

    @Column(unique = true, length = 50)
    String code;

    @Builder.Default
    int level = 0;

    @Column(length = 255)
    String path; // e.g. "/1/5/12/"

    @Column(length = 500)
    String iconUrl;

    @Builder.Default
    boolean supportsRepair = false;

    @Builder.Default
    int defaultWarrantyMonths = 0;

    @Builder.Default
    int defaultReturnDays = 7;

    @Builder.Default
    int sortOrder = 0;

    @Column(nullable = false, length = 20)
    @Builder.Default
    String status = "ACTIVE";

    @CreationTimestamp
    Instant createdAt;

    @UpdateTimestamp
    Instant updatedAt;
}
