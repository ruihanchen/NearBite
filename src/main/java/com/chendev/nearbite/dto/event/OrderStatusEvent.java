package com.chendev.nearbite.dto.event;

import com.chendev.nearbite.entity.enums.OrderStatus;

public record OrderStatusEvent(
        Long orderId,
        OrderStatus oldStatus,
        OrderStatus newStatus,
        Long userId,
        boolean canCancel
) {
}