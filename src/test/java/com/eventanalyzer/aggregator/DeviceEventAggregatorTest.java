package com.eventanalyzer.aggregator;

import com.eventanalyzer.model.DeviceEvent;
import com.eventanalyzer.model.SensorReading;
import com.eventanalyzer.model.Severity;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeviceEventAggregatorTest {

    @Test
    void returnsEmptyMapWhenNoDeviceEventsExist() {
        DeviceEventAggregator aggregator = new DeviceEventAggregator();
        aggregator.accept(new SensorReading("temp", 20.0));

        assertTrue(aggregator.buildResult().isEmpty());
        assertEquals("devices.json", aggregator.outputFileName());
    }

    @Test
    void aggregatesCountsBySeverityAndByDevice() {
        DeviceEventAggregator aggregator = new DeviceEventAggregator();
        aggregator.accept(new DeviceEvent(Severity.INFO, "thermostat-01"));
        aggregator.accept(new DeviceEvent(Severity.INFO, "thermostat-01"));
        aggregator.accept(new DeviceEvent(Severity.INFO, "thermostat-01"));
        aggregator.accept(new DeviceEvent(Severity.WARN, "thermostat-01"));
        aggregator.accept(new DeviceEvent(Severity.ERROR, "door-lock-07"));
        aggregator.accept(new DeviceEvent(Severity.ERROR, "door-lock-07"));
        aggregator.accept(new DeviceEvent(Severity.CRITICAL, "door-lock-07"));

        Map<String, Object> result = aggregator.buildResult();

        assertEquals(
                Map.of("CRITICAL", 1, "ERROR", 2, "WARN", 1, "INFO", 3),
                result.get("by_severity"));

        @SuppressWarnings("unchecked")
        Map<String, Object> byDevice = (Map<String, Object>) result.get("by_device");
        assertEquals(Map.of("total", 4, "most_frequent_severity", "INFO"), byDevice.get("thermostat-01"));
        assertEquals(Map.of("total", 3, "most_frequent_severity", "ERROR"), byDevice.get("door-lock-07"));
    }

    @Test
    void breaksTiesUsingHighestSeverity() {
        DeviceEventAggregator aggregator = new DeviceEventAggregator();
        aggregator.accept(new DeviceEvent(Severity.INFO, "d1"));
        aggregator.accept(new DeviceEvent(Severity.WARN, "d1"));
        aggregator.accept(new DeviceEvent(Severity.ERROR, "d2"));
        aggregator.accept(new DeviceEvent(Severity.CRITICAL, "d2"));

        @SuppressWarnings("unchecked")
        Map<String, Object> byDevice = (Map<String, Object>) aggregator.buildResult().get("by_device");
        assertEquals(Map.of("total", 2, "most_frequent_severity", "WARN"), byDevice.get("d1"));
        assertEquals(Map.of("total", 2, "most_frequent_severity", "CRITICAL"), byDevice.get("d2"));
    }
}
