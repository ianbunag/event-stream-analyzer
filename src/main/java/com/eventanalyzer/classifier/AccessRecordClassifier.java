package com.eventanalyzer.classifier;

import com.eventanalyzer.model.AccessRecord;
import com.eventanalyzer.model.EventRecord;

import java.util.Map;
import java.util.Optional;

public class AccessRecordClassifier extends RecordClassifier {

    @Override
    public Optional<EventRecord> classify(Map<String, String> fields) {
        if (fields == null || fields.isEmpty()) {
            return classifyNext(fields);
        }

        String user = fields.get("user");
        String door = fields.get("door");
        Optional<AccessRecord.Result> result = AccessRecord.Result.fromString(fields.get("result"));
        String rawDuration = fields.get("duration_ms");

        if (user == null || user.isBlank()
                || door == null || door.isBlank()
                || result.isEmpty()
                || rawDuration == null || rawDuration.isBlank()) {
            return classifyNext(fields);
        }

        try {
            int durationMs = Integer.parseInt(rawDuration);
            if (durationMs < 0) {
                return classifyNext(fields);
            }
            return Optional.of(new AccessRecord(user, door, result.get(), durationMs));
        } catch (NumberFormatException e) {
            return classifyNext(fields);
        }
    }
}
