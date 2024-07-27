package com.chendev.nearbite.entity.enums;

import org.junit.jupiter.api.Test;

import static com.chendev.nearbite.entity.enums.OrderStatus.*;
import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @Test
    void placedCanTransitionToConfirmedOrCancelled() {
        assertThat(PLACED.canTransitionTo(CONFIRMED)).isTrue();
        assertThat(PLACED.canTransitionTo(CANCELLED)).isTrue();
        assertThat(PLACED.canTransitionTo(PREPARING)).isFalse();
        assertThat(PLACED.canTransitionTo(DELIVERED)).isFalse();
    }

    @Test
    void confirmedCanTransitionToPreparingOrCancelled() {
        assertThat(CONFIRMED.canTransitionTo(PREPARING)).isTrue();
        assertThat(CONFIRMED.canTransitionTo(CANCELLED)).isTrue();
        assertThat(CONFIRMED.canTransitionTo(PLACED)).isFalse();
        assertThat(CONFIRMED.canTransitionTo(DELIVERED)).isFalse();
    }

    @Test
    void preparingCanOnlyTransitionToReadyForPickup() {
        assertThat(PREPARING.canTransitionTo(READY_FOR_PICKUP)).isTrue();
        assertThat(PREPARING.canTransitionTo(CANCELLED)).isFalse();
        assertThat(PREPARING.canTransitionTo(DELIVERED)).isFalse();
    }

    @Test
    void deliveredAndCancelledAreTerminal() {
        for (OrderStatus target : OrderStatus.values()) {
            assertThat(DELIVERED.canTransitionTo(target))
                    .as("DELIVERED should not transition to %s", target)
                    .isFalse();
            assertThat(CANCELLED.canTransitionTo(target))
                    .as("CANCELLED should not transition to %s", target)
                    .isFalse();
        }
    }

    @Test
    void fullHappyPath() {
        assertThat(PLACED.canTransitionTo(CONFIRMED)).isTrue();
        assertThat(CONFIRMED.canTransitionTo(PREPARING)).isTrue();
        assertThat(PREPARING.canTransitionTo(READY_FOR_PICKUP)).isTrue();
        assertThat(READY_FOR_PICKUP.canTransitionTo(OUT_FOR_DELIVERY)).isTrue();
        assertThat(OUT_FOR_DELIVERY.canTransitionTo(DELIVERED)).isTrue();
    }
}