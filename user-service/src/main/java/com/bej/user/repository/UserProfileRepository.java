package com.bej.user.repository;

import com.bej.user.entity.UserProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, String> {
    Optional<UserProfile> findByKeycloakId(String keycloakId);
    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByEmail(String email);
    Page<UserProfile> findByAccountType(String accountType, Pageable pageable);
}
