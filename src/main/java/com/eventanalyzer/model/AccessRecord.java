package com.eventanalyzer.model;

import java.util.Optional;

public record AccessRecord(String user, String door, Result result, int durationMs) implements EventRecord {

    public AccessRecord {
        if (user == null || user.isBlank()) {
            throw new IllegalArgumentException("user must not be blank");
        }
        if (door == null || door.isBlank()) {
            throw new IllegalArgumentException("door must not be blank");
        }
        if (result == null) {
            throw new IllegalArgumentException("result must not be null");
        }
        if (durationMs < 0) {
            throw new IllegalArgumentException("durationMs must not be negative");
        }
    }

    public enum Result {
        GRANTED,
        DENIED;

        public static Optional<Result> fromString(String value) {
            if (value == null) {
                return Optional.empty();
            }
            return switch (value) {
                case "GRANTED" -> Optional.of(GRANTED);
                case "DENIED" -> Optional.of(DENIED);
                default -> Optional.empty();
            };
        }
    }
}
