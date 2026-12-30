package com.bej.order.repository;

import com.bej.order.entity.RepairTicket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RepairTicketRepository extends JpaRepository<RepairTicket, String> {
    Optional<RepairTicket> findByOrderId(String orderId);
}
