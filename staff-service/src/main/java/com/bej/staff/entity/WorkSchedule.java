package com.bej.staff.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "work_schedules", indexes = {
        @Index(name = "idx_sched_shift_date", columnList = "shiftId,workDate", unique = true),
        @Index(name = "idx_sched_date", columnList = "workDate")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false)
    Long shiftId; // No FK

    @Column(nullable = false)
    LocalDate workDate;

    @Column(length = 255)
    String note;

    @CreationTimestamp
    Instant createdAt;
}
