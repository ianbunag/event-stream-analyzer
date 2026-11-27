package com.eventanalyzer.model;

public record DeviceEvent(Severity severity, String device) implements EventRecord {

    public DeviceEvent {
        if (severity == null) {
            throw new IllegalArgumentException("severity must not be null");
        }
        if (device == null || device.isBlank()) {
            throw new IllegalArgumentException("device must not be blank");
        }
    }
}
