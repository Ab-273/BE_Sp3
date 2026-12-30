package com.bej.staff.service;

import com.bej.common.exception.AppException;
import com.bej.common.security.SecurityUtils;
import com.bej.staff.entity.*;
import com.bej.staff.exception.StaffErrorCode;
import com.bej.staff.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final ShiftRepository shiftRepository;
    private final WorkScheduleRepository scheduleRepository;
    private final WorkScheduleAssignmentRepository assignmentRepository;
    private final TaskRepository taskRepository;
    private final AttendanceRepository attendanceRepository;
    private final SalaryConfigRepository salaryConfigRepository;

    // ==================== DEPARTMENTS & EMPLOYEES ====================

    public List<Department> listDepartments() {
        return departmentRepository.findAll();
    }

    public Department createDepartment(Department dept) {
        return departmentRepository.save(dept);
    }

    public List<Employee> listEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getEmployeeByKeycloakUserId(String userId) {
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(StaffErrorCode.EMPLOYEE_NOT_FOUND));
    }

    @Transactional
    public Employee updateEmployee(String employeeId, Employee patch) {
        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new AppException(StaffErrorCode.EMPLOYEE_NOT_FOUND));
        if (patch.getDepartmentId() != null) emp.setDepartmentId(patch.getDepartmentId());
        if (patch.getJobTitle() != null) emp.setJobTitle(patch.getJobTitle());
        if (patch.getIdentityCard() != null) emp.setIdentityCard(patch.getIdentityCard());
        if (patch.getEmploymentStatus() != null) emp.setEmploymentStatus(patch.getEmploymentStatus());
        return employeeRepository.save(emp);
    }

    @Transactional
    public SalaryConfig upsertSalaryConfig(String employeeId, SalaryConfig req) {
        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new AppException(StaffErrorCode.EMPLOYEE_NOT_FOUND));
        SalaryConfig config = salaryConfigRepository.findByEmployeeId(employeeId)
                .orElseGet(() -> SalaryConfig.builder().employeeId(employeeId).build());
        config.setSalaryType(req.getSalaryType());
        config.setBaseRate(req.getBaseRate());
        if (req.getOvertimeMultiplier() != null) config.setOvertimeMultiplier(req.getOvertimeMultiplier());
        if (req.getHolidayMultiplier() != null) config.setHolidayMultiplier(req.getHolidayMultiplier());
        return salaryConfigRepository.save(config);
    }

    // ==================== SHIFTS & SCHEDULES (No-JOIN composition) ====================

    public List<Shift> listShifts() {
        return shiftRepository.findAll();
    }

    public Shift createShift(Shift shift) {
        return shiftRepository.save(shift);
    }

    @Transactional
    public Map<String, Object> assignSchedule(Long shiftId, LocalDate workDate, List<String> employeeIds, String note) {
        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new AppException(StaffErrorCode.SHIFT_NOT_FOUND));

        WorkSchedule schedule = scheduleRepository.findByShiftIdAndWorkDate(shiftId, workDate)
                .orElseGet(() -> scheduleRepository.save(WorkSchedule.builder()
                        .shiftId(shiftId).workDate(workDate).note(note).build()));

        if (employeeIds != null) {
            for (String empId : employeeIds) {
                if (!assignmentRepository.existsByScheduleIdAndEmployeeId(schedule.getId(), empId)) {
                    assignmentRepository.save(WorkScheduleAssignment.builder()
                            .scheduleId(schedule.getId())
                            .employeeId(empId)
                            .status("ASSIGNED")
                            .build());
                }
            }
        }
        return Map.of("schedule", schedule, "shift", shift);
    }

    public List<Map<String, Object>> getSchedulesInRange(LocalDate start, LocalDate end) {
        List<WorkSchedule> schedules = scheduleRepository.findByWorkDateBetweenOrderByWorkDateAsc(start, end);
        if (schedules.isEmpty()) return List.of();

        // No-JOIN batch queries
        Map<Long, Shift> shiftMap = shiftRepository.findAllById(
                schedules.stream().map(WorkSchedule::getShiftId).collect(Collectors.toSet())
        ).stream().collect(Collectors.toMap(Shift::getId, Function.identity()));

        List<String> scheduleIds = schedules.stream().map(WorkSchedule::getId).toList();
        List<WorkScheduleAssignment> assignments = assignmentRepository.findAllByScheduleIdIn(scheduleIds);

        Set<String> empIds = assignments.stream().map(WorkScheduleAssignment::getEmployeeId).collect(Collectors.toSet());
        Map<String, Employee> empMap = employeeRepository.findAllByIdIn(empIds).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));

        Map<String, List<WorkScheduleAssignment>> assignBySched = assignments.stream()
                .collect(Collectors.groupingBy(WorkScheduleAssignment::getScheduleId));

        return schedules.stream().map(s -> {
            List<Employee> staff = assignBySched.getOrDefault(s.getId(), List.of()).stream()
                    .map(a -> empMap.get(a.getEmployeeId()))
                    .filter(Objects::nonNull)
                    .toList();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", s.getId());
            m.put("workDate", s.getWorkDate());
            m.put("shift", shiftMap.get(s.getShiftId()));
            m.put("note", s.getNote());
            m.put("employees", staff);
            return m;
        }).toList();
    }

    // ==================== TASKS ====================

    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    public List<Task> listMyTasks() {
        Employee emp = getEmployeeByKeycloakUserId(SecurityUtils.getCurrentUserId());
        return taskRepository.findAllByAssignedEmployeeIdOrderByCreatedAtDesc(emp.getId());
    }

    @Transactional
    public Task updateTaskStatus(String taskId, String status) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new AppException(StaffErrorCode.TASK_NOT_FOUND));
        String normalized = status.toUpperCase();
        task.setStatus(normalized);
        if ("DONE".equals(normalized)) {
            task.setCompletedAt(Instant.now());
        }
        return taskRepository.save(task);
    }

    // ==================== ATTENDANCE ====================

    @Transactional
    public Attendance checkIn(String scheduleId) {
        Employee emp = getEmployeeByKeycloakUserId(SecurityUtils.getCurrentUserId());
        return attendanceRepository.save(Attendance.builder()
                .employeeId(emp.getId())
                .scheduleId(scheduleId)
                .checkInAt(Instant.now())
                .status("ON_TIME")
                .build());
    }

    @Transactional
    public Attendance checkOut() {
        Employee emp = getEmployeeByKeycloakUserId(SecurityUtils.getCurrentUserId());
        Attendance att = attendanceRepository.findFirstByEmployeeIdAndCheckOutAtIsNullOrderByCheckInAtDesc(emp.getId())
                .orElseThrow(() -> new AppException(StaffErrorCode.ATTENDANCE_NOT_FOUND));
        Instant now = Instant.now();
        att.setCheckOutAt(now);
        att.setWorkedMinutes((int) Duration.between(att.getCheckInAt(), now).toMinutes());
        return attendanceRepository.save(att);
    }
}
