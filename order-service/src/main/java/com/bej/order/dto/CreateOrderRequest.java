package com.bej.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateOrderRequest {
    @Builder.Default
    String orderType = "SALE"; // SALE | REPAIR
    @Builder.Default
    String paymentMethod = "COD";
    @NotBlank
    String customerName;
    @NotBlank
    String phoneNumber;
    String email;
    String shippingAddress;
    @Builder.Default
    BigDecimal discountAmount = BigDecimal.ZERO;
    String note;

    @NotEmpty
    @Valid
    List<OrderItemReq> items;

    // Optional repair ticket info when orderType = REPAIR
    String deviceModel;
    String serialImei;
    String issueDescription;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class OrderItemReq {
        @NotBlank
        String skuId;
        @Min(1)
        int quantity;
    }
}
