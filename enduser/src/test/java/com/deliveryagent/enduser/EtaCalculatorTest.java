package com.deliveryagent.enduser;

import com.deliveryagent.enduser.service.EtaCalculator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EtaCalculatorTest {

    private final EtaCalculator calculator = new EtaCalculator();

    @Test
    void distanceKm_samePoint_shouldBeZero() {
        double dist = calculator.distanceKm(28.7041, 77.1025, 28.7041, 77.1025);
        assertEquals(0.0, dist, 0.001);
    }

    @Test
    void distanceKm_knownPoints_shouldBeReasonable() {
        // Delhi to Noida — roughly 15-20 km
        double dist = calculator.distanceKm(28.7041, 77.1025, 28.5355, 77.3910);
        assertTrue(dist > 10 && dist < 40,
                "Expected roughly 15-30 km but got: " + dist);
    }

    @Test
    void estimatedMinutes_fiveKm_shouldBeTenMinutes() {
        // 5 km at 30 km/h = 10 minutes
        long minutes = calculator.estimatedMinutes(5.0);
        assertEquals(10L, minutes);
    }

    @Test
    void estimatedMinutes_zero_shouldBeZero() {
        assertEquals(0L, calculator.estimatedMinutes(0.0));
    }
}
