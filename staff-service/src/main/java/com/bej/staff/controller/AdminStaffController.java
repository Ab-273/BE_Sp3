package com.bej.staff.controller;

import com.bej.common.dto.ApiResponse;
import com.bej.staff.entity.*;
import com.bej.staff.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminStaffController {

    private final StaffService staffService;

    @GetMapping("/departments")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF_MANAGE')")
    public ApiResponse<List<Department>> listDepartments() {
        return ApiResponse.success(staffService.listDepartments());
    }

    @PostMapping("/departments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF_MANAGE')")
    public ApiResponse<Department> createDepartment(@RequestBody Department dept) {
        return ApiResponse.success(staffService.createDepartment(dept));
    }

    @GetMapping("/employees")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF_MANAGE')")
    public ApiResponse<List<Employee>> listEmployees() {
        return ApiResponse.success(staffService.listEmployees());
    }

    @PutMapping("/employees/{employeeId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF_MANAGE')")
    public ApiResponse<Employee> updateEmployee(@PathVariable String employeeId, @RequestBody Employee patch) {
        return ApiResponse.success(staffService.updateEmployee(employeeId, patch));
    }

    @PutMapping("/employees/{employeeId}/salary-config")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF_MANAGE')")
    public ApiResponse<SalaryConfig> upsertSalaryConfig(@PathVariable String employeeId, @RequestBody SalaryConfig req) {
        return ApiResponse.success(staffService.upsertSalaryConfig(employeeId, req));
    }

    @GetMapping("/shifts")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SCHEDULE_MANAGE')")
    public ApiResponse<List<Shift>> listShifts() {
        return ApiResponse.success(staffService.listShifts());
    }

    @PostMapping("/shifts")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SCHEDULE_MANAGE')")
    public ApiResponse<Shift> createShift(@RequestBody Shift shift) {
        return ApiResponse.success(staffService.createShift(shift));
    }

    @GetMapping("/schedules")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SCHEDULE_MANAGE')")
    public ApiResponse<List<Map<String, Object>>> getSchedules(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return ApiResponse.success(staffService.getSchedulesInRange(startDate, endDate));
    }

    @PostMapping("/schedules")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SCHEDULE_MANAGE')")
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> assignSchedule(@RequestBody Map<String, Object> body) {
        Long shiftId = ((Number) body.get("shiftId")).longValue();
        LocalDate workDate = LocalDate.parse(String.valueOf(body.get("workDate")));
        List<String> employeeIds = (List<String>) body.get("employeeIds");
        String note = (String) body.get("note");
        return ApiResponse.success(staffService.assignSchedule(shiftId, workDate, employeeIds, note));
    }

    @PostMapping("/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SCHEDULE_MANAGE')")
    public ApiResponse<Task> createTask(@RequestBody Task task) {
        return ApiResponse.success(staffService.createTask(task));
    }
}
