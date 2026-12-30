package com.bej.product.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductDetailResponse {
    String id;
    Long categoryId;
    String categoryName;
    String categoryPath;
    Long brandId;
    String brandName;
    String name;
    String slug;
    String productCode;
    String productType;
    String description;
    Map<String, Object> specs;
    String thumbnailUrl;
    int warrantyMonths;
    int returnDays;
    boolean supportsRepair;
    String status;
    Instant createdAt;
    List<SkuView> skus;
    List<ImageView> images;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class SkuView {
        String id;
        String skuCode;
        Map<String, String> variantAttributes;
        String variantLabel;
        String thumbnailUrl;
        BigDecimal originalPrice;
        BigDecimal sellingPrice;
        int weightGrams;
        int stockQuantity;
        int soldQuantity;
        String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class ImageView {
        String id;
        String skuId;
        String url;
        String imageType;
        int sortOrder;
    }
}
