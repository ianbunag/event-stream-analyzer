package com.eventanalyzer.classifier;

import com.eventanalyzer.model.EventRecord;
import com.eventanalyzer.model.SensorReading;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SensorReadingClassifierTest {

    private final SensorReadingClassifier classifier = new SensorReadingClassifier();

    @Test
    void classifiesValidSensorReadingAndIgnoresExtraKeys() {
        Optional<EventRecord> result = classifier.classify(Map.of(
                "ts", "2024-05-10T08:00:00Z",
                "sensor", "temperature_celsius",
                "device", "thermostat-01",
                "reading", "21.5"));

        assertEquals(Optional.of(new SensorReading("temperature_celsius", 21.5)), result);
    }

    @Test
    void rejectsNonNumericOrNonFiniteReading() {
        assertTrue(classifier.classify(Map.of("sensor", "temp", "reading", "abc")).isEmpty());
        assertTrue(classifier.classify(Map.of("sensor", "temp", "reading", "NaN")).isEmpty());
        assertTrue(classifier.classify(Map.of("sensor", "temp", "reading", "Infinity")).isEmpty());
    }

    @Test
    void delegatesToNextWhenRequiredKeysAreMissingOrInvalid() {
        RecordClassifier fallback = new RecordClassifier() {
            @Override
            public Optional<EventRecord> classify(Map<String, String> fields) {
                return Optional.of(new SensorReading("fallback", 0));
            }
        };
        RecordClassifier chain = RecordClassifier.link(new SensorReadingClassifier(), fallback);

        assertEquals(Optional.of(new SensorReading("fallback", 0)), chain.classify(Map.of("sensor", "temp")));
        assertEquals(Optional.of(new SensorReading("fallback", 0)), chain.classify(Map.of("reading", "10")));
        assertEquals(Optional.of(new SensorReading("fallback", 0)), chain.classify(Map.of("sensor", " ", "reading", "10")));
        assertEquals(Optional.of(new SensorReading("fallback", 0)), chain.classify(Map.of("sensor", "temp", "reading", "bad")));
    }
}
