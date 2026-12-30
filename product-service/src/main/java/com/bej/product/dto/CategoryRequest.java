package com.bej.product.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CategoryRequest {
    Long parentId;
    @NotBlank
    String name;
    @NotBlank
    String slug;
    String code;
    String iconUrl;
    boolean supportsRepair;
    int defaultWarrantyMonths;
    @Builder.Default
    int defaultReturnDays = 7;
    int sortOrder;
}
