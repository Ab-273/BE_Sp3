package com.bej.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateEmployeeRequest {
    @NotBlank(message = "Phone number is required")
    String phoneNumber;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    String password;

    @NotBlank(message = "Full name is required")
    String fullName;

    @Email
    String email;

    LocalDate dob;
    String gender;
    List<String> roles; // e.g. ["STAFF", "REPAIR_PROCESS"]

    // Forwarded to staff-service via RabbitMQ
    Long departmentId;
    String jobTitle;
    String identityCard;
    LocalDate hireDate;
}
