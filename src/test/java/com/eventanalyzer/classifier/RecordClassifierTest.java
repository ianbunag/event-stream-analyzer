package com.eventanalyzer.classifier;

import com.eventanalyzer.model.EventRecord;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecordClassifierTest {

    private record DummyRecord(String id) implements EventRecord {
    }

    @Test
    void forwardsToNextClassifierWhenCurrentDoesNotMatch() {
        RecordClassifier first = new RecordClassifier() {
            @Override
            public Optional<EventRecord> classify(Map<String, String> fields) {
                return classifyNext(fields);
            }
        };
        RecordClassifier second = new RecordClassifier() {
            @Override
            public Optional<EventRecord> classify(Map<String, String> fields) {
                return Optional.of(new DummyRecord(fields.get("id")));
            }
        };

        RecordClassifier chain = RecordClassifier.link(first, second);
        Optional<EventRecord> result = chain.classify(Map.of("id", "42"));

        assertEquals(Optional.of(new DummyRecord("42")), result);
    }

    @Test
    void shortCircuitsWhenCurrentClassifierMatches() {
        AtomicBoolean secondCalled = new AtomicBoolean(false);
        RecordClassifier first = new RecordClassifier() {
            @Override
            public Optional<EventRecord> classify(Map<String, String> fields) {
                return Optional.of(new DummyRecord("first"));
            }
        };
        RecordClassifier second = new RecordClassifier() {
            @Override
            public Optional<EventRecord> classify(Map<String, String> fields) {
                secondCalled.set(true);
                return classifyNext(fields);
            }
        };

        RecordClassifier chain = RecordClassifier.link(first, second);
        Optional<EventRecord> result = chain.classify(Map.of());

        assertEquals(Optional.of(new DummyRecord("first")), result);
        assertFalse(secondCalled.get());
    }

    @Test
    void returnsEmptyAtEndOfChain() {
        RecordClassifier terminal = new RecordClassifier() {
            @Override
            public Optional<EventRecord> classify(Map<String, String> fields) {
                return classifyNext(fields);
            }
        };

        assertTrue(terminal.classify(Map.of("k", "v")).isEmpty());
    }
}
