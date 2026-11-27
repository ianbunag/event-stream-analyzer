package com.eventanalyzer.classifier;

import com.eventanalyzer.model.AccessRecord;
import com.eventanalyzer.model.EventRecord;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccessRecordClassifierTest {

    private final AccessRecordClassifier classifier = new AccessRecordClassifier();

    @Test
    void classifiesValidAccessRecordsAndIgnoresExtraKeys() {
        Optional<EventRecord> denied = classifier.classify(Map.of(
                "ts", "2024-05-10T08:00:10Z",
                "user", "user-42",
                "door", "door-A",
                "result", "DENIED",
                "duration_ms", "30",
                "badge", "b-9"));

        Optional<EventRecord> granted = classifier.classify(Map.of(
                "user", "user-17",
                "door", "door-B",
                "result", "GRANTED",
                "duration_ms", "0"));

        assertEquals(Optional.of(new AccessRecord("user-42", "door-A", AccessRecord.Result.DENIED, 30)), denied);
        assertEquals(Optional.of(new AccessRecord("user-17", "door-B", AccessRecord.Result.GRANTED, 0)), granted);
    }

    @Test
    void returnsEmptyForInvalidValuesOrMissingKeys() {
        assertTrue(classifier.classify(Map.of("user", "u1", "door", "d1", "result", "ALLOW", "duration_ms", "10")).isEmpty());
        assertTrue(classifier.classify(Map.of("user", "u1", "door", "d1", "result", "GRANTED", "duration_ms", "12.5")).isEmpty());
        assertTrue(classifier.classify(Map.of("user", "u1", "door", "d1", "result", "GRANTED", "duration_ms", "abc")).isEmpty());
        assertTrue(classifier.classify(Map.of("user", "u1", "door", "d1", "result", "GRANTED", "duration_ms", "-5")).isEmpty());
        assertTrue(classifier.classify(Map.of("user", " ", "door", "d1", "result", "GRANTED", "duration_ms", "10")).isEmpty());
        assertTrue(classifier.classify(Map.of("user", "u1", "result", "GRANTED", "duration_ms", "10")).isEmpty());
    }

    @Test
    void delegatesToNextWhenUnmatched() {
        RecordClassifier fallback = new RecordClassifier() {
            @Override
            public Optional<EventRecord> classify(Map<String, String> fields) {
                return Optional.of(new AccessRecord("fallback", "door", AccessRecord.Result.GRANTED, 1));
            }
        };
        RecordClassifier chain = RecordClassifier.link(new AccessRecordClassifier(), fallback);

        assertEquals(
                Optional.of(new AccessRecord("fallback", "door", AccessRecord.Result.GRANTED, 1)),
                chain.classify(Map.of("user", "u1", "door", "d1")));
    }
}
