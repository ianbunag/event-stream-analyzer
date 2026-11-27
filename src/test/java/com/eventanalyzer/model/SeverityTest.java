package com.eventanalyzer.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SeverityTest {

    @Test
    void parsesValidSeverityStrings() {
        assertEquals(Optional.of(Severity.CRITICAL), Severity.fromString("CRITICAL"));
        assertEquals(Optional.of(Severity.ERROR), Severity.fromString("ERROR"));
        assertEquals(Optional.of(Severity.WARN), Severity.fromString("WARN"));
        assertEquals(Optional.of(Severity.INFO), Severity.fromString("INFO"));
    }

    @Test
    void returnsEmptyForNullBlankOrUnknownSeverity() {
        assertTrue(Severity.fromString(null).isEmpty());
        assertTrue(Severity.fromString("").isEmpty());
        assertTrue(Severity.fromString("   ").isEmpty());
        assertTrue(Severity.fromString("info").isEmpty());
        assertTrue(Severity.fromString("DEBUG").isEmpty());
    }

    @Test
    void ordersFromInfoToCriticalViaComparable() {
        assertTrue(Severity.CRITICAL.compareTo(Severity.ERROR) > 0);
        assertTrue(Severity.ERROR.compareTo(Severity.WARN) > 0);
        assertTrue(Severity.WARN.compareTo(Severity.INFO) > 0);
        assertFalse(Severity.ERROR.compareTo(Severity.CRITICAL) > 0);
        assertFalse(Severity.WARN.compareTo(Severity.ERROR) > 0);
        assertFalse(Severity.INFO.compareTo(Severity.WARN) > 0);
    }
}
