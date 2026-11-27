package com.eventanalyzer.classifier;

import com.eventanalyzer.model.DeviceEvent;
import com.eventanalyzer.model.EventRecord;
import com.eventanalyzer.model.Severity;

import java.util.Map;
import java.util.Optional;

public class DeviceEventClassifier extends RecordClassifier {

    @Override
    public Optional<EventRecord> classify(Map<String, String> fields) {
        if (fields == null || fields.isEmpty()) {
            return classifyNext(fields);
        }

        String device = fields.get("device");
        Optional<Severity> severity = Severity.fromString(fields.get("severity"));
        if (device == null || device.isBlank() || severity.isEmpty()) {
            return classifyNext(fields);
        }

        return Optional.of(new DeviceEvent(severity.get(), device));
    }
}
