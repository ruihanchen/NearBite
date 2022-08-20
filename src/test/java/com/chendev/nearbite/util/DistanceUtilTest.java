package com.chendev.nearbite.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DistanceUtilTest {

    @Test
    void samePointShouldBeZero() {
        double distance = DistanceUtil.haversine(37.8755, -122.2588, 37.8755, -122.2588);
        assertEquals(0.0, distance, 0.001);
    }

    @Test
    void sodaHallToGordo() {
        // soda hall to gordo taqueria on college ave, should be ~1.5 miles
        double distance = DistanceUtil.haversine(37.8755, -122.2588, 37.8558, -122.2530);
        assertTrue(distance > 1.0 && distance < 2.0,
                "Expected ~1.5 miles but got " + distance);
    }

    @Test
    void shouldBeSymmetric() {
        double d1 = DistanceUtil.haversine(37.8755, -122.2588, 37.8558, -122.2530);
        double d2 = DistanceUtil.haversine(37.8558, -122.2530, 37.8755, -122.2588);
        assertEquals(d1, d2, 0.001);
    }

    @Test
    void sfToLaShouldBeRoughly340Miles() {
        // SF to LA is about 340 miles straight line
        double distance = DistanceUtil.haversine(37.7749, -122.4194, 34.0522, -118.2437);
        assertTrue(distance > 300 && distance < 400,
                "SF to LA should be ~340 miles but got " + distance);
    }
}