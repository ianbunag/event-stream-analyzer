package com.eventanalyzer.parser;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeyValueLineParserTest {

    private final KeyValueLineParser parser = new KeyValueLineParser();

    @Test
    void parsesStandardKeyValuePairs() {
        Optional<Map<String, String>> result = parser.parse(
                "ts=2024-05-10T08:00:00Z sensor=temperature_celsius device=thermostat-01 reading=21.5");

        assertTrue(result.isPresent());
        assertEquals(Map.of(
                "ts", "2024-05-10T08:00:00Z",
                "sensor", "temperature_celsius",
                "device", "thermostat-01",
                "reading", "21.5"), result.get());
    }

    @Test
    void parsesDoubleQuotedValuesContainingSpaces() {
        Optional<Map<String, String>> result = parser.parse(
                "ts=2024-05-10T08:00:20Z severity=ERROR device=door-lock-07 msg=\"Latch jammed\" code=E41");

        assertTrue(result.isPresent());
        assertEquals("Latch jammed", result.get().get("msg"));
        assertEquals("E41", result.get().get("code"));
        assertEquals(5, result.get().size());
    }

    @Test
    void handlesMultipleSpacesAndEmptyQuotedValue() {
        Optional<Map<String, String>> result = parser.parse(
                "  a=1   msg=\"\"   note=\"two  spaces\"  ");

        assertTrue(result.isPresent());
        assertEquals(Map.of("a", "1", "msg", "", "note", "two  spaces"), result.get());
    }

    @Test
    void returnsEmptyForNullBlankOrCorruptedLines() {
        assertTrue(parser.parse(null).isEmpty());
        assertTrue(parser.parse("").isEmpty());
        assertTrue(parser.parse("   \t  ").isEmpty());
        assertTrue(parser.parse("ts=2024-05-10T08:00:50Z ###CORRUPTED LINE### !!!").isEmpty());
        assertTrue(parser.parse("=missingKey").isEmpty());
        assertTrue(parser.parse("key=").isEmpty());
        assertTrue(parser.parse("key= value").isEmpty());
    }

    @Test
    void returnsEmptyForUnclosedOrTrailingQuoteErrors() {
        assertTrue(parser.parse("msg=\"unclosed quote").isEmpty());
        assertTrue(parser.parse("msg=\"hello\"extra").isEmpty());
    }
}
