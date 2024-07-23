package com.chendev.nearbite.entity.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderStatusTest {

    // happy path - full delivery flow
    @Test
    void fullDeliveryFlow() {
        assertTrue(OrderStatus.PLACED.canTransitionTo(OrderStatus.CONFIRMED));
        assertTrue(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.PREPARING));
        assertTrue(OrderStatus.PREPARING.canTransitionTo(OrderStatus.READY_FOR_PICKUP));
        assertTrue(OrderStatus.READY_FOR_PICKUP.canTransitionTo(OrderStatus.OUT_FOR_DELIVERY));
        assertTrue(OrderStatus.OUT_FOR_DELIVERY.canTransitionTo(OrderStatus.DELIVERED));
    }

    // cancellation
    @Test
    void canCancelBeforePreparing() {
        assertTrue(OrderStatus.PLACED.canTransitionTo(OrderStatus.CANCELLED));
        assertTrue(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.CANCELLED));
    }

    @Test
    void cannotCancelAfterPreparing() {
        assertFalse(OrderStatus.PREPARING.canTransitionTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.READY_FOR_PICKUP.canTransitionTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.OUT_FOR_DELIVERY.canTransitionTo(OrderStatus.CANCELLED));
    }

    // terminal states can't go anywhere
    @Test
    void deliveredIsTerminal() {
        for (OrderStatus status : OrderStatus.values()) {
            assertFalse(OrderStatus.DELIVERED.canTransitionTo(status));
        }
    }

    @Test
    void cancelledIsTerminal() {
        for (OrderStatus status : OrderStatus.values()) {
            assertFalse(OrderStatus.CANCELLED.canTransitionTo(status));
        }
    }

    // can't skip steps
    @Test
    void cannotSkipSteps() {
        assertFalse(OrderStatus.PLACED.canTransitionTo(OrderStatus.DELIVERED));
        assertFalse(OrderStatus.PLACED.canTransitionTo(OrderStatus.PREPARING));
        assertFalse(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.DELIVERED));
    }

    // can't go backwards
    @Test
    void cannotGoBackwards() {
        assertFalse(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.PLACED));
        assertFalse(OrderStatus.PREPARING.canTransitionTo(OrderStatus.CONFIRMED));
        assertFalse(OrderStatus.DELIVERED.canTransitionTo(OrderStatus.PLACED));
    }
}