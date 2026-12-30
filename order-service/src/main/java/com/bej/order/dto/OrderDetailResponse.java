package com.bej.order.dto;

import com.bej.order.entity.Order;
import com.bej.order.entity.OrderItem;
import com.bej.order.entity.OrderStatusHistory;
import com.bej.order.entity.RepairTicket;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderDetailResponse {
    Order order;
    List<OrderItem> items;
    List<OrderStatusHistory> history;
    RepairTicket repairTicket;
}
