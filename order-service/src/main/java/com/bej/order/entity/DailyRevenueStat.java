package com.bej.order.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "daily_revenue_stats")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DailyRevenueStat {

    @Id
    LocalDate statDate;

    @Builder.Default
    int totalOrders = 0;

    @Builder.Default
    int saleOrders = 0;

    @Builder.Default
    int repairOrders = 0;

    @Column(nullable = false, precision = 18, scale = 2)
    @Builder.Default
    BigDecimal totalRevenue = BigDecimal.ZERO;

    @UpdateTimestamp
    Instant updatedAt;
}
