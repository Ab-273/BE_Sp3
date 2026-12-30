package com.bej.user.controller;

import com.bej.common.dto.ApiResponse;
import com.bej.common.dto.PageResponse;
import com.bej.user.dto.CreateEmployeeRequest;
import com.bej.user.dto.UpdateRolesRequest;
import com.bej.user.entity.UserProfile;
import com.bej.user.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserProfileService userProfileService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF_MANAGE')")
    public ApiResponse<PageResponse<UserProfile>> listUsers(
            @RequestParam(required = false) String accountType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(userProfileService.listUsers(accountType, page, size));
    }

    @PostMapping("/employees")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF_MANAGE')")
    public ApiResponse<UserProfile> createEmployee(@RequestBody @Valid CreateEmployeeRequest request) {
        return ApiResponse.success("Employee created", userProfileService.createEmployee(request));
    }

    @PutMapping("/{userId}/roles")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_ROLE_MANAGE')")
    public ApiResponse<Void> updateRoles(@PathVariable String userId, @RequestBody @Valid UpdateRolesRequest request) {
        userProfileService.updateUserRoles(userId, request.getRoles());
        return ApiResponse.successMessage("Roles updated");
    }

    @PatchMapping("/{userId}/status")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF_MANAGE')")
    public ApiResponse<UserProfile> updateStatus(@PathVariable String userId, @RequestBody Map<String, String> body) {
        return ApiResponse.success(userProfileService.updateUserStatus(userId, body.getOrDefault("status", "ACTIVE")));
    }
}
