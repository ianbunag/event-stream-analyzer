package com.eventanalyzer.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccessRecordTest {

    @Test
    void createsValidAccessRecord() {
        AccessRecord record = new AccessRecord("user-42", "door-A", AccessRecord.Result.DENIED, 30);

        assertEquals("user-42", record.user());
        assertEquals("door-A", record.door());
        assertEquals(AccessRecord.Result.DENIED, record.result());
        assertEquals(30, record.durationMs());
    }

    @Test
    void parsesResultStrings() {
        assertEquals(Optional.of(AccessRecord.Result.GRANTED), AccessRecord.Result.fromString("GRANTED"));
        assertEquals(Optional.of(AccessRecord.Result.DENIED), AccessRecord.Result.fromString("DENIED"));
        assertTrue(AccessRecord.Result.fromString(null).isEmpty());
        assertTrue(AccessRecord.Result.fromString("").isEmpty());
        assertTrue(AccessRecord.Result.fromString("granted").isEmpty());
        assertTrue(AccessRecord.Result.fromString("ALLOW").isEmpty());
    }

    @Test
    void rejectsInvalidFields() {
        assertThrows(IllegalArgumentException.class, () -> new AccessRecord(null, "door-A", AccessRecord.Result.GRANTED, 10));
        assertThrows(IllegalArgumentException.class, () -> new AccessRecord("  ", "door-A", AccessRecord.Result.GRANTED, 10));
        assertThrows(IllegalArgumentException.class, () -> new AccessRecord("user-1", null, AccessRecord.Result.GRANTED, 10));
        assertThrows(IllegalArgumentException.class, () -> new AccessRecord("user-1", "", AccessRecord.Result.GRANTED, 10));
        assertThrows(IllegalArgumentException.class, () -> new AccessRecord("user-1", "door-A", null, 10));
        assertThrows(IllegalArgumentException.class, () -> new AccessRecord("user-1", "door-A", AccessRecord.Result.GRANTED, -1));
    }
}
