package com.eventanalyzer.aggregator;

import com.eventanalyzer.model.DeviceEvent;
import com.eventanalyzer.model.SensorReading;
import com.eventanalyzer.model.Severity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SensorReadingAggregatorTest {

    @Test
    void returnsEmptyMapWhenNoSensorReadingsExist() {
        SensorReadingAggregator aggregator = new SensorReadingAggregator();
        aggregator.accept(new DeviceEvent(Severity.INFO, "thermostat-01"));

        assertTrue(aggregator.buildResult().isEmpty());
        assertEquals("sensors.json", aggregator.outputFileName());
    }

    @Test
    void aggregatesMultipleSensorsWithRoundingAndIntegerFormatting() {
        SensorReadingAggregator aggregator = new SensorReadingAggregator();
        aggregator.accept(new SensorReading("temperature_celsius", 18.5));
        aggregator.accept(new SensorReading("temperature_celsius", 25.0));
        aggregator.accept(new SensorReading("temperature_celsius", 20.5));
        aggregator.accept(new SensorReading("temperature_celsius", 21.3));
        aggregator.accept(new SensorReading("humidity_percent", 40));
        aggregator.accept(new SensorReading("humidity_percent", 50));

        Map<String, Object> result = aggregator.buildResult();

        @SuppressWarnings("unchecked")
        Map<String, Object> temp = (Map<String, Object>) result.get("temperature_celsius");
        assertEquals(4, temp.get("count"));
        assertEquals(new BigDecimal("18.5"), temp.get("minimum"));
        assertEquals(new BigDecimal("20.9"), temp.get("median"));
        assertEquals(new BigDecimal("21.3"), temp.get("average"));
        assertEquals(25L, temp.get("maximum"));
        assertEquals(new BigDecimal("2.4"), temp.get("std_dev"));

        @SuppressWarnings("unchecked")
        Map<String, Object> humidity = (Map<String, Object>) result.get("humidity_percent");
        assertEquals(2, humidity.get("count"));
        assertEquals(40L, humidity.get("minimum"));
        assertEquals(45L, humidity.get("median"));
        assertEquals(45L, humidity.get("average"));
        assertEquals(50L, humidity.get("maximum"));
        assertEquals(5L, humidity.get("std_dev"));
    }

    @Test
    void handlesSingleReadingPerSensor() {
        SensorReadingAggregator aggregator = new SensorReadingAggregator();
        aggregator.accept(new SensorReading("pressure", 101.25));

        @SuppressWarnings("unchecked")
        Map<String, Object> stats = (Map<String, Object>) aggregator.buildResult().get("pressure");
        assertEquals(1, stats.get("count"));
        assertEquals(new BigDecimal("101.3"), stats.get("minimum"));
        assertEquals(new BigDecimal("101.3"), stats.get("median"));
        assertEquals(new BigDecimal("101.3"), stats.get("average"));
        assertEquals(new BigDecimal("101.3"), stats.get("maximum"));
        assertEquals(0L, stats.get("std_dev"));
    }
}
