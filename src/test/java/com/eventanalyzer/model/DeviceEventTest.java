package com.eventanalyzer.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeviceEventTest {

    @Test
    void createsValidDeviceEvent() {
        DeviceEvent event = new DeviceEvent(Severity.ERROR, "door-lock-07");

        assertEquals(Severity.ERROR, event.severity());
        assertEquals("door-lock-07", event.device());
    }

    @Test
    void rejectsNullSeverity() {
        assertThrows(IllegalArgumentException.class, () -> new DeviceEvent(null, "thermostat-01"));
    }

    @Test
    void rejectsNullOrBlankDevice() {
        assertThrows(IllegalArgumentException.class, () -> new DeviceEvent(Severity.INFO, null));
        assertThrows(IllegalArgumentException.class, () -> new DeviceEvent(Severity.INFO, ""));
        assertThrows(IllegalArgumentException.class, () -> new DeviceEvent(Severity.INFO, "   "));
    }
}
