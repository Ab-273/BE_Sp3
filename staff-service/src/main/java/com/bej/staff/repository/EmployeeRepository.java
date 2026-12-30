package com.bej.staff.repository;

import com.bej.staff.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, String> {
    Optional<Employee> findByUserId(String userId);
    List<Employee> findAllByIdIn(Collection<String> ids);
}
