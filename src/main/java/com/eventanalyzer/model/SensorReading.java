package com.eventanalyzer.model;

public record SensorReading(String sensor, double reading) implements EventRecord {

    public SensorReading {
        if (sensor == null || sensor.isBlank()) {
            throw new IllegalArgumentException("sensor must not be blank");
        }
        if (!Double.isFinite(reading)) {
            throw new IllegalArgumentException("reading must be finite");
        }
    }
}
