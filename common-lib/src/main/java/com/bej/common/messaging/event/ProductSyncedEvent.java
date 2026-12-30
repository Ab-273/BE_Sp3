package com.bej.common.messaging.event;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductSyncedEvent {
    String eventId;
    String action; // UPSERT | DELETE
    String productId;
    String slug;
    String name;
    String description;
    String specsText;
    String status;
    String productType;
    Long categoryId;
    String categoryPath;
    String categoryName;
    Long brandId;
    String brandName;
    BigDecimal minPrice;
    BigDecimal maxPrice;
    boolean inStock;
    int soldCount;
    String thumbnailKey;
    List<AttributeEntry> attributes;
    Instant createdAt;
    Instant occurredAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class AttributeEntry {
        String key;
        String value;
    }
}
