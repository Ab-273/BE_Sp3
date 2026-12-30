package com.bej.product.repository;

import com.bej.product.entity.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockReservationRepository extends JpaRepository<StockReservation, String> {
    boolean existsByOrderId(String orderId);
    List<StockReservation> findAllByOrderId(String orderId);
}
