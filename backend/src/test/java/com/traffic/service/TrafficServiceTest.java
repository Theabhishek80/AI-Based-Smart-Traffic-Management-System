package com.traffic.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TrafficServiceTest {
    @Test void densityThresholdsAreClassified() {
        assertEquals("LOW",TrafficService.density(3));
        assertEquals("MEDIUM",TrafficService.density(10));
        assertEquals("HIGH",TrafficService.density(25));
    }
}
