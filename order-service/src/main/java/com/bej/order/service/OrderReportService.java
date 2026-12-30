package com.bej.order.service;

import com.bej.common.messaging.MessagingConstants;
import com.bej.common.messaging.event.OrderCompletedEvent;
import com.bej.order.entity.DailyRevenueStat;
import com.bej.order.repository.DailyRevenueStatRepository;
import com.bej.order.repository.OrderItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderReportService {

    private final DailyRevenueStatRepository statRepository;
    private final OrderItemRepository orderItemRepository;

    @Transactional
    @CacheEvict(value = "report:revenue", allEntries = true)
    @KafkaListener(topics = MessagingConstants.TOPIC_ORDER_COMPLETED, groupId = "order-stats-cg")
    public void handleOrderCompleted(OrderCompletedEvent event) {
        LocalDate date = event.getOrderDate() != null ? event.getOrderDate() : LocalDate.now();
        DailyRevenueStat stat = statRepository.findById(date)
                .orElseGet(() -> DailyRevenueStat.builder().statDate(date).build());

        stat.setTotalOrders(stat.getTotalOrders() + 1);
        if ("REPAIR".equalsIgnoreCase(event.getOrderType())) {
            stat.setRepairOrders(stat.getRepairOrders() + 1);
        } else {
            stat.setSaleOrders(stat.getSaleOrders() + 1);
        }
        stat.setTotalRevenue(stat.getTotalRevenue().add(event.getTotalAmount()));
        statRepository.save(stat);
        log.info("Updated daily_revenue_stats for date={} (+{})", date, event.getTotalAmount());
    }

    @Cacheable(value = "report:revenue", key = "#year + '-' + (#month != null ? #month : 'all')")
    public Map<String, Object> getRevenueReport(int year, Integer month) {
        LocalDate start = (month != null) ? YearMonth.of(year, month).atDay(1) : LocalDate.of(year, 1, 1);
        LocalDate end = (month != null) ? YearMonth.of(year, month).atEndOfMonth() : LocalDate.of(year, 12, 31);

        List<DailyRevenueStat> stats = statRepository.findByStatDateBetweenOrderByStatDateAsc(start, end);
        BigDecimal totalRevenue = stats.stream().map(DailyRevenueStat::getTotalRevenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalOrders = stats.stream().mapToInt(DailyRevenueStat::getTotalOrders).sum();
        int saleOrders = stats.stream().mapToInt(DailyRevenueStat::getSaleOrders).sum();
        int repairOrders = stats.stream().mapToInt(DailyRevenueStat::getRepairOrders).sum();

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("year", year);
        res.put("month", month);
        res.put("totalRevenue", totalRevenue);
        res.put("totalOrders", totalOrders);
        res.put("saleOrders", saleOrders);
        res.put("repairOrders", repairOrders);
        res.put("dailyBreakdown", stats);
        return res;
    }

    public List<Map<String, Object>> getTopProducts(int limit) {
        return orderItemRepository.findTopProducts().stream()
                .limit(Math.max(1, limit))
                .map(row -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("productId", row[0]);
                    m.put("productName", row[1]);
                    m.put("totalSold", ((Number) row[2]).longValue());
                    m.put("totalRevenue", row[3]);
                    return m;
                }).toList();
    }
}
