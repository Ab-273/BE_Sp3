package com.bej.staff.controller;

import com.bej.common.dto.ApiResponse;
import com.bej.staff.entity.Attendance;
import com.bej.staff.entity.Task;
import com.bej.staff.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/staff/me")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('STAFF', 'MANAGER', 'ADMIN')")
public class StaffSelfController {

    private final StaffService staffService;

    @GetMapping("/schedules")
    public ApiResponse<List<Map<String, Object>>> getSchedules(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return ApiResponse.success(staffService.getSchedulesInRange(startDate, endDate));
    }

    @GetMapping("/tasks")
    public ApiResponse<List<Task>> getMyTasks() {
        return ApiResponse.success(staffService.listMyTasks());
    }

    @PatchMapping("/tasks/{taskId}/status")
    public ApiResponse<Task> updateMyTaskStatus(@PathVariable String taskId, @RequestBody Map<String, String> body) {
        return ApiResponse.success(staffService.updateTaskStatus(taskId, body.getOrDefault("status", "DONE")));
    }

    @PostMapping("/check-in")
    public ApiResponse<Attendance> checkIn(@RequestParam(required = false) String scheduleId) {
        return ApiResponse.success(staffService.checkIn(scheduleId));
    }

    @PostMapping("/check-out")
    public ApiResponse<Attendance> checkOut() {
        return ApiResponse.success(staffService.checkOut());
    }
}
