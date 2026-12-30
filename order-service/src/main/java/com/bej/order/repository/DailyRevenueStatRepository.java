package com.bej.order.repository;

import com.bej.order.entity.DailyRevenueStat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DailyRevenueStatRepository extends JpaRepository<DailyRevenueStat, LocalDate> {
    List<DailyRevenueStat> findByStatDateBetweenOrderByStatDateAsc(LocalDate start, LocalDate end);
}
