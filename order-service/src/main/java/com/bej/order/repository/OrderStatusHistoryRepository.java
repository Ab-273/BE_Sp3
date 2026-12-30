package com.bej.order.repository;

import com.bej.order.entity.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, String> {
    List<OrderStatusHistory> findAllByOrderIdOrderByCreatedAtAsc(String orderId);
}
