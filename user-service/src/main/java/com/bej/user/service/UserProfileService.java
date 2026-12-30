package com.bej.user.service;

import com.bej.common.dto.PageResponse;
import com.bej.common.exception.AppException;
import com.bej.common.messaging.MessagingConstants;
import com.bej.common.messaging.event.UserEmployeeCreatedEvent;
import com.bej.common.messaging.event.UserProfileUpdatedEvent;
import com.bej.common.security.SecurityUtils;
import com.bej.user.dto.AddressRequest;
import com.bej.user.dto.CreateEmployeeRequest;
import com.bej.user.dto.RegisterRequest;
import com.bej.user.dto.UpdateProfileRequest;
import com.bej.user.entity.UserAddress;
import com.bej.user.entity.UserProfile;
import com.bej.user.exception.UserErrorCode;
import com.bej.user.repository.UserAddressRepository;
import com.bej.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final UserAddressRepository userAddressRepository;
    private final KeycloakAdminService keycloakAdminService;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public UserProfile registerCustomer(RegisterRequest request) {
        if (userProfileRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new AppException(UserErrorCode.PHONE_ALREADY_EXISTS);
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()
                && userProfileRepository.existsByEmail(request.getEmail())) {
            throw new AppException(UserErrorCode.EMAIL_ALREADY_EXISTS);
        }

        String keycloakId = keycloakAdminService.createKeycloakUser(
                request.getPhoneNumber(),
                request.getPassword(),
                request.getEmail(),
                request.getFullName(),
                List.of("CUSTOMER")
        );

        UserProfile profile = UserProfile.builder()
                .keycloakId(keycloakId)
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .fullName(request.getFullName())
                .dob(request.getDob())
                .gender(request.getGender())
                .accountType("CUSTOMER")
                .status("ACTIVE")
                .build();

        return userProfileRepository.save(profile);
    }

    @Transactional
    public UserProfile createEmployee(CreateEmployeeRequest request) {
        if (userProfileRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new AppException(UserErrorCode.PHONE_ALREADY_EXISTS);
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()
                && userProfileRepository.existsByEmail(request.getEmail())) {
            throw new AppException(UserErrorCode.EMAIL_ALREADY_EXISTS);
        }

        List<String> roles = (request.getRoles() == null || request.getRoles().isEmpty())
                ? List.of("STAFF", "CUSTOMER")
                : request.getRoles();

        String keycloakId = keycloakAdminService.createKeycloakUser(
                request.getPhoneNumber(),
                request.getPassword(),
                request.getEmail(),
                request.getFullName(),
                roles
        );

        UserProfile profile = UserProfile.builder()
                .keycloakId(keycloakId)
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .fullName(request.getFullName())
                .dob(request.getDob())
                .gender(request.getGender())
                .accountType("EMPLOYEE")
                .status("ACTIVE")
                .build();

        UserProfile saved = userProfileRepository.save(profile);

        // Publish event to staff-service so it creates HR Employee record
        UserEmployeeCreatedEvent event = UserEmployeeCreatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .keycloakId(keycloakId)
                .fullName(saved.getFullName())
                .phoneNumber(saved.getPhoneNumber())
                .email(saved.getEmail())
                .departmentId(request.getDepartmentId())
                .jobTitle(request.getJobTitle())
                .identityCard(request.getIdentityCard())
                .hireDate(request.getHireDate() != null ? request.getHireDate() : LocalDate.now())
                .occurredAt(Instant.now())
                .build();

        rabbitTemplate.convertAndSend(
                MessagingConstants.USER_EXCHANGE,
                MessagingConstants.RK_USER_EMPLOYEE_CREATED,
                event
        );
        log.info("Published user.employee.created for keycloakId={}", keycloakId);

        return saved;
    }

    @Cacheable(value = "user:profile", key = "#keycloakId")
    public UserProfile getProfileByKeycloakId(String keycloakId) {
        return userProfileRepository.findByKeycloakId(keycloakId)
                .orElseGet(() -> {
                    // Auto-bootstrap profile for seeded Keycloak users on first login
                    String username = SecurityUtils.getCurrentPreferredUsername();
                    if (username == null) {
                        throw new AppException(UserErrorCode.USER_NOT_FOUND);
                    }
                    UserProfile profile = UserProfile.builder()
                            .keycloakId(keycloakId)
                            .phoneNumber(username)
                            .fullName(username)
                            .accountType(SecurityUtils.hasAuthority("STAFF") ? "EMPLOYEE" : "CUSTOMER")
                            .status("ACTIVE")
                            .build();
                    return userProfileRepository.save(profile);
                });
    }

    @Transactional
    @CacheEvict(value = "user:profile", key = "#keycloakId")
    public UserProfile updateMyProfile(String keycloakId, UpdateProfileRequest request) {
        UserProfile profile = getProfileByKeycloakId(keycloakId);
        if (request.getFullName() != null) profile.setFullName(request.getFullName());
        if (request.getEmail() != null) profile.setEmail(request.getEmail());
        if (request.getDob() != null) profile.setDob(request.getDob());
        if (request.getGender() != null) profile.setGender(request.getGender());
        if (request.getAvatarUrl() != null) profile.setAvatarUrl(request.getAvatarUrl());

        UserProfile saved = userProfileRepository.save(profile);

        if ("EMPLOYEE".equals(saved.getAccountType())) {
            rabbitTemplate.convertAndSend(
                    MessagingConstants.USER_EXCHANGE,
                    MessagingConstants.RK_USER_PROFILE_UPDATED,
                    UserProfileUpdatedEvent.builder()
                            .eventId(UUID.randomUUID().toString())
                            .keycloakId(saved.getKeycloakId())
                            .fullName(saved.getFullName())
                            .phoneNumber(saved.getPhoneNumber())
                            .email(saved.getEmail())
                            .occurredAt(Instant.now())
                            .build()
            );
        }
        return saved;
    }

    // ==================== ADDRESSES ====================

    public List<UserAddress> getMyAddresses(String keycloakId) {
        UserProfile profile = getProfileByKeycloakId(keycloakId);
        return userAddressRepository.findAllByUserIdOrderByIsDefaultDescCreatedAtDesc(profile.getId());
    }

    @Transactional
    public UserAddress addAddress(String keycloakId, AddressRequest request) {
        UserProfile profile = getProfileByKeycloakId(keycloakId);
        if (request.isDefault()) {
            clearDefaultAddresses(profile.getId());
        }
        UserAddress address = UserAddress.builder()
                .userId(profile.getId())
                .recipientName(request.getRecipientName())
                .phoneNumber(request.getPhoneNumber())
                .province(request.getProvince())
                .district(request.getDistrict())
                .ward(request.getWard())
                .streetDetail(request.getStreetDetail())
                .isDefault(request.isDefault())
                .build();
        return userAddressRepository.save(address);
    }

    @Transactional
    public void deleteAddress(String keycloakId, String addressId) {
        UserProfile profile = getProfileByKeycloakId(keycloakId);
        UserAddress address = userAddressRepository.findByIdAndUserId(addressId, profile.getId())
                .orElseThrow(() -> new AppException(UserErrorCode.ADDRESS_NOT_FOUND));
        userAddressRepository.delete(address);
    }

    private void clearDefaultAddresses(String userId) {
        List<UserAddress> existing = userAddressRepository.findAllByUserIdOrderByIsDefaultDescCreatedAtDesc(userId);
        existing.stream().filter(UserAddress::isDefault).forEach(a -> {
            a.setDefault(false);
            userAddressRepository.save(a);
        });
    }

    // ==================== ADMIN ====================

    public PageResponse<UserProfile> listUsers(String accountType, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<UserProfile> result = (accountType != null && !accountType.isBlank())
                ? userProfileRepository.findByAccountType(accountType.toUpperCase(), pageable)
                : userProfileRepository.findAll(pageable);

        return PageResponse.<UserProfile>builder()
                .items(result.getContent())
                .page(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .build();
    }

    @Transactional
    @CacheEvict(value = "user:profile", key = "#result.keycloakId")
    public UserProfile updateUserStatus(String userId, String status) {
        UserProfile profile = userProfileRepository.findById(userId)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_FOUND));
        String normalized = status.toUpperCase();
        profile.setStatus(normalized);
        keycloakAdminService.setEnabled(profile.getKeycloakId(), "ACTIVE".equals(normalized));
        return userProfileRepository.save(profile);
    }

    public void updateUserRoles(String userId, List<String> roles) {
        UserProfile profile = userProfileRepository.findById(userId)
                .orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_FOUND));
        keycloakAdminService.replaceRealmRoles(profile.getKeycloakId(), roles);
    }
}
