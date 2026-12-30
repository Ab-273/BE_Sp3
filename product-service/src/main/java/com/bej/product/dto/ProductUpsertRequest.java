package com.bej.product.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductUpsertRequest {
    @NotNull
    Long categoryId;
    Long brandId;
    @NotBlank
    String name;
    @NotBlank
    String slug;
    String productCode;
    @Builder.Default
    String productType = "PHYSICAL";
    String description;
    Map<String, Object> specs;
    String thumbnailKey;
    Integer warrantyMonths;
    Integer returnDays;
    Boolean supportsRepair;
    @Builder.Default
    String status = "ACTIVE";

    @NotEmpty
    @Valid
    List<SkuRequest> skus;

    List<ImageRequest> images;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class SkuRequest {
        String id;
        @NotBlank
        String skuCode;
        Map<String, String> variantAttributes;
        String variantLabel;
        String thumbnailKey;
        @NotNull
        BigDecimal costPrice;
        @NotNull
        BigDecimal originalPrice;
        @NotNull
        BigDecimal sellingPrice;
        int weightGrams;
        int stockQuantity;
        @Builder.Default
        int minStockAlert = 5;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class ImageRequest {
        String skuId;
        @NotBlank
        String objectKey;
        @Builder.Default
        String imageType = "GALLERY";
        int sortOrder;
    }
}
