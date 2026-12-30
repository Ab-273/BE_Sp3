package com.bej.user.repository;

import com.bej.user.entity.UserAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserAddressRepository extends JpaRepository<UserAddress, String> {
    List<UserAddress> findAllByUserIdOrderByIsDefaultDescCreatedAtDesc(String userId);
    Optional<UserAddress> findByIdAndUserId(String id, String userId);
}
