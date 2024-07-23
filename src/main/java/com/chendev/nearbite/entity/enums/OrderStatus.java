package com.chendev.nearbite.entity.enums;

import java.util.Map;
import java.util.Set;

public enum OrderStatus {
    PLACED,
    CONFIRMED,
    PREPARING,
    READY_FOR_PICKUP,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED;

    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
            PLACED,             Set.of(CONFIRMED, CANCELLED),
            CONFIRMED,          Set.of(PREPARING, CANCELLED),
            PREPARING,          Set.of(READY_FOR_PICKUP),
            READY_FOR_PICKUP,   Set.of(OUT_FOR_DELIVERY),
            OUT_FOR_DELIVERY,   Set.of(DELIVERED),
            DELIVERED,          Set.of(),
            CANCELLED,          Set.of()
    );

    public boolean canTransitionTo(OrderStatus next) {
        return TRANSITIONS.getOrDefault(this, Set.of()).contains(next);
    }
}