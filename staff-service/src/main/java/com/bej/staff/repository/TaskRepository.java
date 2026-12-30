package com.bej.staff.repository;

import com.bej.staff.entity.Attendance;
import com.bej.staff.entity.SalaryConfig;
import com.bej.staff.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, String> {
    List<Task> findAllByAssignedEmployeeIdOrderByCreatedAtDesc(String employeeId);
    List<Task> findAllByScheduleIdOrderByCreatedAtDesc(String scheduleId);
}
