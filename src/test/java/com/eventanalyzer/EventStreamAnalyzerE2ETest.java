package com.eventanalyzer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventStreamAnalyzerE2ETest {

    private final EventStreamAnalyzer analyzer = new EventStreamAnalyzer();

    @Test
    void processesSampleInputFileEndToEnd(@TempDir Path outDir) throws IOException {
        ByteArrayOutputStream errBuffer = new ByteArrayOutputStream();
        int exitCode = analyzer.execute(
                new String[]{"--file", "examples/sample-input-file.txt", "--outdir", outDir.toString()},
                new PrintStream(errBuffer, true, StandardCharsets.UTF_8));

        assertEquals(0, exitCode);
        assertEquals("", errBuffer.toString(StandardCharsets.UTF_8));

        String expectedSensors = """
                {
                  "temperature_celsius": {
                    "count": 2,
                    "minimum": 21.5,
                    "median": 23.3,
                    "average": 23.3,
                    "maximum": 25,
                    "std_dev": 1.8
                  },
                  "humidity_percent": {
                    "count": 1,
                    "minimum": 45,
                    "median": 45,
                    "average": 45,
                    "maximum": 45,
                    "std_dev": 0
                  }
                }""".replace("\n", System.lineSeparator());

        String expectedDevices = """
                {
                  "by_severity": {
                    "CRITICAL": 1,
                    "ERROR": 1,
                    "WARN": 1,
                    "INFO": 1
                  },
                  "by_device": {
                    "thermostat-01": {
                      "total": 2,
                      "most_frequent_severity": "WARN"
                    },
                    "door-lock-07": {
                      "total": 2,
                      "most_frequent_severity": "CRITICAL"
                    }
                  }
                }""".replace("\n", System.lineSeparator());

        String expectedAccess = """
                {
                  "door-A": {
                    "decision_times": {
                      "min": 18,
                      "50_percentile": 28,
                      "90_percentile": 35,
                      "99_percentile": 35,
                      "max": 35
                    },
                    "results": {
                      "GRANTED": 1,
                      "DENIED": 3
                    },
                    "flagged_users": [
                      "user-42"
                    ]
                  },
                  "door-B": {
                    "decision_times": {
                      "min": 12,
                      "50_percentile": 12,
                      "90_percentile": 12,
                      "99_percentile": 12,
                      "max": 12
                    },
                    "results": {
                      "GRANTED": 1,
                      "DENIED": 0
                    },
                    "flagged_users": []
                  }
                }""".replace("\n", System.lineSeparator());

        assertEquals(expectedSensors, Files.readString(outDir.resolve("sensors.json")));
        assertEquals(expectedDevices, Files.readString(outDir.resolve("devices.json")));
        assertEquals(expectedAccess, Files.readString(outDir.resolve("access.json")));
    }

    @Test
    void writesEmptyJsonObjectsForMissingRecordCategories(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("only-sensors.txt");
        Files.writeString(input, """
                ts=2024-05-10T08:00:00Z sensor=co2_ppm reading=410
                corrupted line without key value
                """);
        Path outDir = tempDir.resolve("out");

        ByteArrayOutputStream errBuffer = new ByteArrayOutputStream();
        int exitCode = analyzer.execute(
                new String[]{"--file", input.toString(), "--outdir", outDir.toString()},
                new PrintStream(errBuffer, true, StandardCharsets.UTF_8));

        String expectedSensors = """
                {
                  "co2_ppm": {
                    "count": 1,
                    "minimum": 410,
                    "median": 410,
                    "average": 410,
                    "maximum": 410,
                    "std_dev": 0
                  }
                }""".replace("\n", System.lineSeparator());

        assertEquals(0, exitCode);
        assertEquals(expectedSensors, Files.readString(outDir.resolve("sensors.json")));
        assertEquals("{}", Files.readString(outDir.resolve("devices.json")));
        assertEquals("{}", Files.readString(outDir.resolve("access.json")));
    }

    @Test
    void returnsNonZeroAndPrintsErrorForInvalidCliOrMissingFile(@TempDir Path tempDir) {
        assertFailsWithError(new String[]{});
        assertFailsWithError(new String[]{"--file"});
        assertFailsWithError(new String[]{"--file", "a.txt", "--outdir"});
        assertFailsWithError(new String[]{"--unknown", "value"});
        assertFailsWithError(new String[]{"--file", tempDir.resolve("missing.txt").toString()});
    }

    private void assertFailsWithError(String[] args) {
        ByteArrayOutputStream errBuffer = new ByteArrayOutputStream();
        int exitCode = analyzer.execute(args, new PrintStream(errBuffer, true, StandardCharsets.UTF_8));

        assertEquals(1, exitCode);
        assertTrue(errBuffer.toString(StandardCharsets.UTF_8).contains("Error:"));
    }
}
