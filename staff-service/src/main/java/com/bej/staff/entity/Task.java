package com.bej.staff.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "tasks", indexes = {
        @Index(name = "idx_task_sched", columnList = "scheduleId"),
        @Index(name = "idx_task_emp", columnList = "assignedEmployeeId"),
        @Index(name = "idx_task_status", columnList = "status")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(length = 36)
    String id;

    @Column(length = 36)
    String scheduleId;

    @Column(length = 36)
    String assignedEmployeeId;

    @Column(nullable = false, length = 200)
    String title;

    @Column(columnDefinition = "TEXT")
    String description;

    @Column(nullable = false, length = 20)
    @Builder.Default
    String priority = "MEDIUM"; // LOW | MEDIUM | HIGH

    @Column(nullable = false, length = 20)
    @Builder.Default
    String status = "TODO"; // TODO | IN_PROGRESS | DONE | CANCELLED

    @Column(length = 100)
    String referenceId; // e.g. repairTicketId / orderId

    Instant dueAt;
    Instant completedAt;

    @CreationTimestamp
    Instant createdAt;

    @UpdateTimestamp
    Instant updatedAt;
}
