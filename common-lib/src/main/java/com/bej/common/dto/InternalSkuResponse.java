package com.bej.common.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InternalSkuResponse {
    String skuId;
    String productId;
    String skuCode;
    String productName;
    Map<String, String> variantAttributes;
    String variantLabel;
    String thumbnailKey;
    BigDecimal sellingPrice;
    int stockQuantity;
    int warrantyMonths;
    boolean supportsRepair;
    String status;
}
