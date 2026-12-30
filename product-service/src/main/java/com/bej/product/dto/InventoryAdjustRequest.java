package com.bej.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InventoryAdjustRequest {
    @NotBlank
    String skuId;
    @NotBlank
    String type; // IMPORT | EXPORT | ADJUST
    @NotNull
    Integer quantityChange;
    BigDecimal unitCost;
    String note;
}
