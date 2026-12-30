package com.bej.product.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "attribute_definitions", indexes = {
        @Index(name = "idx_attr_code", columnList = "code", unique = true)
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AttributeDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, unique = true, length = 50)
    String code; // e.g. color, size, storage, ram, volume

    @Column(nullable = false, length = 100)
    String name;

    @Column(nullable = false, length = 20)
    @Builder.Default
    String dataType = "TEXT"; // TEXT | NUMBER | SELECT | COLOR

    @Column(columnDefinition = "JSON")
    String allowedValuesJson; // JSON array of suggested values

    @Builder.Default
    boolean isVariantAxis = false;

    @Builder.Default
    boolean isFilterable = true;

    @CreationTimestamp
    Instant createdAt;
}
