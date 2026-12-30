package com.bej.product.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "category_attributes", indexes = {
        @Index(name = "idx_cat_attr_cat", columnList = "categoryId"),
        @Index(name = "idx_cat_attr_unique", columnList = "categoryId,attributeId", unique = true)
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CategoryAttribute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    Long categoryId;

    @Column(nullable = false)
    Long attributeId;

    @Builder.Default
    boolean isRequired = false;

    @Builder.Default
    int sortOrder = 0;
}
