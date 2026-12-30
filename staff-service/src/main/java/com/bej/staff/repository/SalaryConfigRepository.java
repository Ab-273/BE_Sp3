package com.bej.staff.repository;

import com.bej.staff.entity.SalaryConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SalaryConfigRepository extends JpaRepository<SalaryConfig, String> {
    Optional<SalaryConfig> findByEmployeeId(String employeeId);
}
