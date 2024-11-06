package com.chendev.nearbite.entity.enums;

import java.util.List;
import java.util.Map;

public enum OrderStatus {
    PLACED,
    CONFIRMED,
    PREPARING,
    READY_FOR_PICKUP,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED;

    // insertion order = dropdown order in owner dashboard: forward transitions first, cancel last
    private static final Map<OrderStatus, List<OrderStatus>> TRANSITIONS = Map.of(
            PLACED,             List.of(CONFIRMED, CANCELLED),
            CONFIRMED,          List.of(PREPARING, CANCELLED),
            PREPARING,          List.of(READY_FOR_PICKUP),
            READY_FOR_PICKUP,   List.of(OUT_FOR_DELIVERY),
            OUT_FOR_DELIVERY,   List.of(DELIVERED),
            DELIVERED,          List.of(),
            CANCELLED,          List.of()
    );

    public boolean canTransitionTo(OrderStatus next) {
        return TRANSITIONS.getOrDefault(this, List.of()).contains(next);
    }

    public List<String> validTransitions() {
        return TRANSITIONS.getOrDefault(this, List.of()).stream()
                .map(OrderStatus::name)
                .toList();
    }

    // single source of truth for customer cancel eligibility
    public boolean isCustomerCancellable() {
        return this == PLACED;
    }
}