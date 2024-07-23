package com.chendev.nearbite.dto;

import com.chendev.nearbite.entity.enums.OrderStatus;
import lombok.Data;

@Data
public class OrderStatusUpdate {

    private Long orderId;
    private OrderStatus oldStatus;
    private OrderStatus newStatus;

    public OrderStatusUpdate(Long orderId, OrderStatus oldStatus, OrderStatus newStatus) {
        this.orderId = orderId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
    }
}