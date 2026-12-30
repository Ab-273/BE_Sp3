package com.bej.staff.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "work_schedule_assignments", indexes = {
        @Index(name = "idx_assign_sched_emp", columnList = "scheduleId,employeeId", unique = true),
        @Index(name = "idx_assign_emp", columnList = "employeeId")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkScheduleAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(nullable = false, length = 36)
    String scheduleId;

    @Column(nullable = false, length = 36)
    String employeeId;

    @Column(nullable = false, length = 20)
    @Builder.Default
    String status = "ASSIGNED"; // ASSIGNED | CONFIRMED | ABSENT
}
