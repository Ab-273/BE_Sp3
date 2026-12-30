package com.bej.user.controller;

import com.bej.common.dto.ApiResponse;
import com.bej.common.security.SecurityUtils;
import com.bej.user.dto.AddressRequest;
import com.bej.user.dto.RegisterRequest;
import com.bej.user.dto.UpdateProfileRequest;
import com.bej.user.entity.UserAddress;
import com.bej.user.entity.UserProfile;
import com.bej.user.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserProfileService userProfileService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserProfile> register(@RequestBody @Valid RegisterRequest request) {
        return ApiResponse.success("Registration successful", userProfileService.registerCustomer(request));
    }

    @GetMapping("/me")
    public ApiResponse<UserProfile> getMyProfile() {
        return ApiResponse.success(userProfileService.getProfileByKeycloakId(SecurityUtils.getCurrentUserId()));
    }

    @PutMapping("/me")
    public ApiResponse<UserProfile> updateMyProfile(@RequestBody @Valid UpdateProfileRequest request) {
        return ApiResponse.success(userProfileService.updateMyProfile(SecurityUtils.getCurrentUserId(), request));
    }

    @GetMapping("/me/addresses")
    public ApiResponse<List<UserAddress>> getMyAddresses() {
        return ApiResponse.success(userProfileService.getMyAddresses(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/me/addresses")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserAddress> addAddress(@RequestBody @Valid AddressRequest request) {
        return ApiResponse.success(userProfileService.addAddress(SecurityUtils.getCurrentUserId(), request));
    }

    @DeleteMapping("/me/addresses/{addressId}")
    public ApiResponse<Void> deleteAddress(@PathVariable String addressId) {
        userProfileService.deleteAddress(SecurityUtils.getCurrentUserId(), addressId);
        return ApiResponse.successMessage("Address deleted");
    }
}
