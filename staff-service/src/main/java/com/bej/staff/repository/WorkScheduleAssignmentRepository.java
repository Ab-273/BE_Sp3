package com.bej.staff.repository;

import com.bej.staff.entity.WorkScheduleAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface WorkScheduleAssignmentRepository extends JpaRepository<WorkScheduleAssignment, String> {
    List<WorkScheduleAssignment> findAllByScheduleIdIn(Collection<String> scheduleIds);
    List<WorkScheduleAssignment> findAllByEmployeeId(String employeeId);
    boolean existsByScheduleIdAndEmployeeId(String scheduleId, String employeeId);
}
