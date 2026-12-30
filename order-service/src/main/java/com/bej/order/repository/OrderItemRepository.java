package com.bej.order.repository;

import com.bej.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, String> {
    List<OrderItem> findAllByOrderId(String orderId);

    @Query("""
            SELECT oi.productId, oi.productNameSnapshot, SUM(oi.quantity) AS totalSold, SUM(oi.lineTotal) AS totalRev
            FROM OrderItem oi
            GROUP BY oi.productId, oi.productNameSnapshot
            ORDER BY totalSold DESC
            """)
    List<Object[]> findTopProducts();
}
