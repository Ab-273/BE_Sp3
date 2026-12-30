package com.bej.staff.service;

import com.bej.common.messaging.MessagingConstants;
import com.bej.common.messaging.event.RepairAssignedEvent;
import com.bej.common.messaging.event.UserEmployeeCreatedEvent;
import com.bej.common.messaging.event.UserProfileUpdatedEvent;
import com.bej.staff.entity.Employee;
import com.bej.staff.entity.Task;
import com.bej.staff.repository.EmployeeRepository;
import com.bej.staff.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StaffEventListener {

    private final EmployeeRepository employeeRepository;
    private final TaskRepository taskRepository;

    @Transactional
    @RabbitListener(queues = MessagingConstants.Q_STAFF_EMPLOYEE_SYNC + ".created")
    public void handleEmployeeCreated(UserEmployeeCreatedEvent event) {
        log.info("Received user.employee.created for keycloakId={}", event.getKeycloakId());
        if (employeeRepository.findByUserId(event.getKeycloakId()).isPresent()) {
            return; // idempotent
        }
        String code = "NV-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        employeeRepository.save(Employee.builder()
                .userId(event.getKeycloakId())
                .employeeCode(code)
                .fullName(event.getFullName())
                .phoneNumber(event.getPhoneNumber())
                .email(event.getEmail())
                .departmentId(event.getDepartmentId())
                .jobTitle(event.getJobTitle())
                .identityCard(event.getIdentityCard())
                .hireDate(event.getHireDate())
                .employmentStatus("ACTIVE")
                .build());
    }

    @Transactional
    @RabbitListener(queues = MessagingConstants.Q_STAFF_EMPLOYEE_SYNC + ".updated")
    public void handleProfileUpdated(UserProfileUpdatedEvent event) {
        employeeRepository.findByUserId(event.getKeycloakId()).ifPresent(emp -> {
            if (event.getFullName() != null) emp.setFullName(event.getFullName());
            if (event.getPhoneNumber() != null) emp.setPhoneNumber(event.getPhoneNumber());
            if (event.getEmail() != null) emp.setEmail(event.getEmail());
            employeeRepository.save(emp);
            log.info("Synced updated profile snapshot for employee userId={}", event.getKeycloakId());
        });
    }

    @Transactional
    @RabbitListener(queues = MessagingConstants.Q_STAFF_REPAIR_TASK)
    public void handleRepairAssigned(RepairAssignedEvent event) {
        log.info("Creating repair task for technician={} orderId={}", event.getTechnicianEmployeeId(), event.getOrderId());
        taskRepository.save(Task.builder()
                .assignedEmployeeId(event.getTechnicianEmployeeId())
                .title("Repair: " + event.getDeviceModel())
                .description(event.getIssueDescription())
                .priority("HIGH")
                .status("TODO")
                .referenceId(event.getRepairTicketId())
                .dueAt(event.getDueAt())
                .build());
    }
}
