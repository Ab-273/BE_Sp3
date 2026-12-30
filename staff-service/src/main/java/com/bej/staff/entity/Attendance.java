package com.bej.staff.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity
@Table(name = "attendances", indexes = {
        @Index(name = "idx_att_emp", columnList = "employeeId"),
        @Index(name = "idx_att_sched", columnList = "scheduleId")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, length = 36)
    String employeeId;

    @Column(length = 36)
    String scheduleId;

    Instant checkInAt;
    Instant checkOutAt;

    @Builder.Default
    int workedMinutes = 0;

    @Column(nullable = false, length = 20)
    @Builder.Default
    String status = "ON_TIME"; // ON_TIME | LATE | EARLY_LEAVE | ABSENT
}
