package com.eventanalyzer.model;

import java.util.Optional;

public enum Severity {
    INFO,
    WARN,
    ERROR,
    CRITICAL;

    public static Optional<Severity> fromString(String value) {
        if (value == null) {
            return Optional.empty();
        }
        return switch (value) {
            case "CRITICAL" -> Optional.of(CRITICAL);
            case "ERROR" -> Optional.of(ERROR);
            case "WARN" -> Optional.of(WARN);
            case "INFO" -> Optional.of(INFO);
            default -> Optional.empty();
        };
    }
}
