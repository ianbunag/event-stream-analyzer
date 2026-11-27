package com.eventanalyzer.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SensorReadingTest {

    @Test
    void createsValidSensorReading() {
        SensorReading reading = new SensorReading("temperature_celsius", 21.5);

        assertEquals("temperature_celsius", reading.sensor());
        assertEquals(21.5, reading.reading());
    }

    @Test
    void rejectsNullOrBlankSensor() {
        assertThrows(IllegalArgumentException.class, () -> new SensorReading(null, 10.0));
        assertThrows(IllegalArgumentException.class, () -> new SensorReading("", 10.0));
        assertThrows(IllegalArgumentException.class, () -> new SensorReading("   ", 10.0));
    }

    @Test
    void rejectsNonFiniteReading() {
        assertThrows(IllegalArgumentException.class, () -> new SensorReading("humidity", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new SensorReading("humidity", Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> new SensorReading("humidity", Double.NEGATIVE_INFINITY));
    }
}
