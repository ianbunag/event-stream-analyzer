package com.eventanalyzer.classifier;

import com.eventanalyzer.model.EventRecord;
import com.eventanalyzer.model.SensorReading;

import java.util.Map;
import java.util.Optional;

public class SensorReadingClassifier extends RecordClassifier {

    @Override
    public Optional<EventRecord> classify(Map<String, String> fields) {
        if (fields == null || fields.isEmpty()) {
            return classifyNext(fields);
        }

        String sensor = fields.get("sensor");
        String rawReading = fields.get("reading");
        if (sensor == null || sensor.isBlank() || rawReading == null || rawReading.isBlank()) {
            return classifyNext(fields);
        }

        try {
            double reading = Double.parseDouble(rawReading);
            if (!Double.isFinite(reading)) {
                return classifyNext(fields);
            }
            return Optional.of(new SensorReading(sensor, reading));
        } catch (NumberFormatException e) {
            return classifyNext(fields);
        }
    }
}
