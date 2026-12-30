package com.bej.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AddressRequest {
    @NotBlank
    String recipientName;
    @NotBlank
    String phoneNumber;
    String province;
    String district;
    String ward;
    @NotBlank
    String streetDetail;
    boolean isDefault;
}
