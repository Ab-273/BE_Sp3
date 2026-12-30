package com.bej.staff.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "salary_configs", indexes = {
        @Index(name = "idx_salary_emp", columnList = "employeeId", unique = true)
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SalaryConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, unique = true, length = 36)
    String employeeId;

    @Column(nullable = false, length = 20)
    @Builder.Default
    String salaryType = "FIXED"; // FIXED | HOURLY | SHIFT

    @Column(nullable = false, precision = 15, scale = 2)
    @Builder.Default
    BigDecimal baseRate = BigDecimal.ZERO;

    @Column(precision = 5, scale = 2)
    @Builder.Default
    BigDecimal overtimeMultiplier = new BigDecimal("1.50");

    @Column(precision = 5, scale = 2)
    @Builder.Default
    BigDecimal holidayMultiplier = new BigDecimal("3.00");

    @UpdateTimestamp
    Instant updatedAt;
}
