package com.eventanalyzer.classifier;

import com.eventanalyzer.model.DeviceEvent;
import com.eventanalyzer.model.EventRecord;
import com.eventanalyzer.model.Severity;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeviceEventClassifierTest {

    private final DeviceEventClassifier classifier = new DeviceEventClassifier();

    @Test
    void classifiesAllValidSeveritiesAndIgnoresExtraKeys() {
        for (Severity severity : Severity.values()) {
            Optional<EventRecord> result = classifier.classify(Map.of(
                    "ts", "2024-05-10T08:00:20Z",
                    "severity", severity.name(),
                    "device", "door-lock-07",
                    "msg", "Latch jammed",
                    "code", "E41"));

            assertEquals(Optional.of(new DeviceEvent(severity, "door-lock-07")), result);
        }
    }

    @Test
    void returnsEmptyForInvalidSeverityOrMissingDevice() {
        assertTrue(classifier.classify(Map.of("severity", "DEBUG", "device", "thermostat-01")).isEmpty());
        assertTrue(classifier.classify(Map.of("severity", "info", "device", "thermostat-01")).isEmpty());
        assertTrue(classifier.classify(Map.of("severity", "WARN")).isEmpty());
        assertTrue(classifier.classify(Map.of("severity", "WARN", "device", "  ")).isEmpty());
        assertTrue(classifier.classify(Map.of("device", "thermostat-01")).isEmpty());
    }

    @Test
    void delegatesToNextWhenUnmatched() {
        RecordClassifier fallback = new RecordClassifier() {
            @Override
            public Optional<EventRecord> classify(Map<String, String> fields) {
                return Optional.of(new DeviceEvent(Severity.INFO, "fallback"));
            }
        };
        RecordClassifier chain = RecordClassifier.link(new DeviceEventClassifier(), fallback);

        assertEquals(
                Optional.of(new DeviceEvent(Severity.INFO, "fallback")),
                chain.classify(Map.of("severity", "UNKNOWN", "device", "d1")));
    }
}
