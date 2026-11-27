package com.eventanalyzer.classifier;

import com.eventanalyzer.model.EventRecord;

import java.util.Map;
import java.util.Optional;

public abstract class RecordClassifier {

    private RecordClassifier next;

    public static RecordClassifier link(RecordClassifier first, RecordClassifier... chain) {
        RecordClassifier head = first;
        for (RecordClassifier nextInChain : chain) {
            head.next = nextInChain;
            head = nextInChain;
        }
        return first;
    }

    public RecordClassifier setNext(RecordClassifier next) {
        this.next = next;
        return next;
    }

    public abstract Optional<EventRecord> classify(Map<String, String> fields);

    protected Optional<EventRecord> classifyNext(Map<String, String> fields) {
        return next == null ? Optional.empty() : next.classify(fields);
    }
}
