package com.bej.product.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AttributeDefinitionRequest {
    @NotBlank
    String code;
    @NotBlank
    String name;
    @Builder.Default
    String dataType = "TEXT";
    List<String> allowedValues;
    boolean isVariantAxis;
    @Builder.Default
    boolean isFilterable = true;
}
