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
    void handlesEmptyAndAllMalformedInputFilesAndEachMissingCategory(@TempDir Path tempDir) throws IOException {
        Path emptyInput = tempDir.resolve("empty.txt");
        Files.writeString(emptyInput, "");
        Path emptyOut = tempDir.resolve("empty-out");
        assertEquals(0, runSuccess(emptyInput, emptyOut));
        assertEquals("{}", Files.readString(emptyOut.resolve("sensors.json")));
        assertEquals("{}", Files.readString(emptyOut.resolve("devices.json")));
        assertEquals("{}", Files.readString(emptyOut.resolve("access.json")));

        Path malformedInput = tempDir.resolve("malformed.txt");
        Files.writeString(malformedInput, """

                ###CORRUPTED LINE### !!!
                ts=2024-05-10T08:00:00Z msg="unclosed quote
                ts=2024-05-10T08:00:01Z sensor=temp
                ts=2024-05-10T08:00:02Z sensor=temp reading=abc
                ts=2024-05-10T08:00:03Z sensor=temp reading=NaN
                ts=2024-05-10T08:00:04Z sensor=temp reading=Infinity
                ts=2024-05-10T08:00:05Z sensor="" reading=10
                ts=2024-05-10T08:00:06Z sensor="   " reading=10
                ts=2024-05-10T08:00:07Z severity=DEBUG device=d1
                ts=2024-05-10T08:00:08Z severity=info device=d1
                ts=2024-05-10T08:00:09Z severity=INFO device=""
                ts=2024-05-10T08:00:10Z severity=INFO device="   "
                ts=2024-05-10T08:00:11Z user=u1 door=d1 result=ALLOW duration_ms=10
                ts=2024-05-10T08:00:12Z user=u1 door=d1 result=GRANTED duration_ms=-1
                ts=2024-05-10T08:00:13Z user=u1 door=d1 result=GRANTED duration_ms=1.5
                ts=2024-05-10T08:00:14Z user=u1 door=d1 result=GRANTED duration_ms=999999999999
                ts=2024-05-10T08:00:15Z user="" door=d1 result=GRANTED duration_ms=10
                ts=2024-05-10T08:00:16Z user=u1 door="   " result=GRANTED duration_ms=10
                """);
        Path malformedOut = tempDir.resolve("malformed-out");
        assertEquals(0, runSuccess(malformedInput, malformedOut));
        assertEquals("{}", Files.readString(malformedOut.resolve("sensors.json")));
        assertEquals("{}", Files.readString(malformedOut.resolve("devices.json")));
        assertEquals("{}", Files.readString(malformedOut.resolve("access.json")));

        Path noSensorsInput = tempDir.resolve("no-sensors.txt");
        Files.writeString(noSensorsInput, """
                ts=2024-05-10T08:00:00Z severity=INFO device=thermostat-01
                ts=2024-05-10T08:00:01Z user=u1 door=d1 result=GRANTED duration_ms=10
                """);
        Path noSensorsOut = tempDir.resolve("no-sensors-out");
        assertEquals(0, runSuccess(noSensorsInput, noSensorsOut));
        assertEquals("{}", Files.readString(noSensorsOut.resolve("sensors.json")));
        assertTrue(Files.readString(noSensorsOut.resolve("devices.json")).contains("thermostat-01"));
        assertTrue(Files.readString(noSensorsOut.resolve("access.json")).contains("d1"));

        Path noDevicesInput = tempDir.resolve("no-devices.txt");
        Files.writeString(noDevicesInput, """
                ts=2024-05-10T08:00:00Z sensor=co2_ppm reading=410
                ts=2024-05-10T08:00:01Z user=u1 door=d1 result=GRANTED duration_ms=10
                """);
        Path noDevicesOut = tempDir.resolve("no-devices-out");
        assertEquals(0, runSuccess(noDevicesInput, noDevicesOut));
        assertTrue(Files.readString(noDevicesOut.resolve("sensors.json")).contains("co2_ppm"));
        assertEquals("{}", Files.readString(noDevicesOut.resolve("devices.json")));
        assertTrue(Files.readString(noDevicesOut.resolve("access.json")).contains("d1"));
    }

    @Test
    void computesComplexSensorMetricsWithNegativeValuesEvenOddMedianAndRounding(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("sensors-complex.txt");
        Files.writeString(input, """
                ts=2024-05-10T08:00:00Z sensor=outdoor_temp_c reading=5.5
                ts=2024-05-10T08:00:01Z sensor=outdoor_temp_c reading=-10.0
                ts=2024-05-10T08:00:02Z sensor=outdoor_temp_c reading=0.0
                ts=2024-05-10T08:00:03Z sensor=outdoor_temp_c reading=-5.5
                ts=2024-05-10T08:00:04Z sensor=offset_mv reading=12.0
                ts=2024-05-10T08:00:05Z sensor=offset_mv reading=-1.0
                ts=2024-05-10T08:00:06Z sensor=offset_mv reading=0.0
                ts=2024-05-10T08:00:07Z sensor=offset_mv reading=1.0
                ts=2024-05-10T08:00:08Z sensor=offset_mv reading=-12.0
                ts=2024-05-10T08:00:09Z sensor=zero_norm reading=-0.0
                """);
        Path outDir = tempDir.resolve("out");

        assertEquals(0, runSuccess(input, outDir));

        String expectedSensors = """
                {
                  "outdoor_temp_c": {
                    "count": 4,
                    "minimum": -10,
                    "median": -2.8,
                    "average": -2.5,
                    "maximum": 5.5,
                    "std_dev": 5.8
                  },
                  "offset_mv": {
                    "count": 5,
                    "minimum": -12,
                    "median": 0,
                    "average": 0,
                    "maximum": 12,
                    "std_dev": 7.6
                  },
                  "zero_norm": {
                    "count": 1,
                    "minimum": 0,
                    "median": 0,
                    "average": 0,
                    "maximum": 0,
                    "std_dev": 0
                  }
                }""".replace("\n", System.lineSeparator());

        assertEquals(expectedSensors, Files.readString(outDir.resolve("sensors.json")));
    }

    @Test
    void resolvesMultiWaySeverityTiesAndPartialSeveritySets(@TempDir Path tempDir) throws IOException {
        Path tiesInput = tempDir.resolve("devices-ties.txt");
        Files.writeString(tiesInput, """
                ts=2024-05-10T08:00:00Z severity=INFO device=panel-1
                ts=2024-05-10T08:00:01Z severity=WARN device=panel-1
                ts=2024-05-10T08:00:02Z severity=ERROR device=panel-1
                ts=2024-05-10T08:00:03Z severity=INFO device=panel-1
                ts=2024-05-10T08:00:04Z severity=WARN device=panel-1
                ts=2024-05-10T08:00:05Z severity=ERROR device=panel-1
                ts=2024-05-10T08:00:06Z severity=CRITICAL device=panel-1
                ts=2024-05-10T08:00:07Z severity=INFO device=panel-2
                ts=2024-05-10T08:00:08Z severity=WARN device=panel-2
                ts=2024-05-10T08:00:09Z severity=ERROR device=panel-2
                ts=2024-05-10T08:00:10Z severity=CRITICAL device=panel-2
                """);
        Path tiesOut = tempDir.resolve("ties-out");
        assertEquals(0, runSuccess(tiesInput, tiesOut));

        String expectedTies = """
                {
                  "by_severity": {
                    "CRITICAL": 2,
                    "ERROR": 3,
                    "WARN": 3,
                    "INFO": 3
                  },
                  "by_device": {
                    "panel-1": {
                      "total": 7,
                      "most_frequent_severity": "ERROR"
                    },
                    "panel-2": {
                      "total": 4,
                      "most_frequent_severity": "CRITICAL"
                    }
                  }
                }""".replace("\n", System.lineSeparator());
        assertEquals(expectedTies, Files.readString(tiesOut.resolve("devices.json")));

        Path partialInput = tempDir.resolve("devices-partial.txt");
        Files.writeString(partialInput, """
                ts=2024-05-10T08:00:00Z severity=INFO device=sensor-hub
                ts=2024-05-10T08:00:01Z severity=CRITICAL device=sensor-hub
                """);
        Path partialOut = tempDir.resolve("partial-out");
        assertEquals(0, runSuccess(partialInput, partialOut));

        String expectedPartial = """
                {
                  "by_severity": {
                    "CRITICAL": 1,
                    "INFO": 1
                  },
                  "by_device": {
                    "sensor-hub": {
                      "total": 2,
                      "most_frequent_severity": "CRITICAL"
                    }
                  }
                }""".replace("\n", System.lineSeparator());
        assertEquals(expectedPartial, Files.readString(partialOut.resolve("devices.json")));
    }

    @Test
    void computesNearestRankPercentilesAndPerDoorFlaggedUsersAcrossDoors(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("access-complex.txt");
        Files.writeString(input, """
                ts=2024-05-10T08:00:00Z user=user-A door=door-1 result=DENIED duration_ms=50
                ts=2024-05-10T08:00:01Z user=user-A door=door-1 result=DENIED duration_ms=10
                ts=2024-05-10T08:00:02Z user=user-B door=door-1 result=DENIED duration_ms=90
                ts=2024-05-10T08:00:03Z user=user-B door=door-1 result=DENIED duration_ms=20
                ts=2024-05-10T08:00:04Z user=user-B door=door-1 result=DENIED duration_ms=80
                ts=2024-05-10T08:00:05Z user=user-B door=door-1 result=GRANTED duration_ms=30
                ts=2024-05-10T08:00:06Z user=user-C door=door-1 result=DENIED duration_ms=70
                ts=2024-05-10T08:00:07Z user=user-C door=door-1 result=DENIED duration_ms=40
                ts=2024-05-10T08:00:08Z user=user-C door=door-1 result=DENIED duration_ms=100
                ts=2024-05-10T08:00:09Z user=user-C door=door-1 result=GRANTED duration_ms=60
                ts=2024-05-10T08:00:10Z user=user-A door=door-2 result=DENIED duration_ms=15
                ts=2024-05-10T08:00:11Z user=user-A door=door-2 result=DENIED duration_ms=25
                ts=2024-05-10T08:00:12Z user=user-A door=door-2 result=GRANTED duration_ms=35
                """);
        Path outDir = tempDir.resolve("out");
        assertEquals(0, runSuccess(input, outDir));

        String expectedAccess = """
                {
                  "door-1": {
                    "decision_times": {
                      "min": 10,
                      "50_percentile": 50,
                      "90_percentile": 90,
                      "99_percentile": 100,
                      "max": 100
                    },
                    "results": {
                      "GRANTED": 2,
                      "DENIED": 8
                    },
                    "flagged_users": [
                      "user-B",
                      "user-C"
                    ]
                  },
                  "door-2": {
                    "decision_times": {
                      "min": 15,
                      "50_percentile": 25,
                      "90_percentile": 35,
                      "99_percentile": 35,
                      "max": 35
                    },
                    "results": {
                      "GRANTED": 1,
                      "DENIED": 2
                    },
                    "flagged_users": []
                  }
                }""".replace("\n", System.lineSeparator());

        assertEquals(expectedAccess, Files.readString(outDir.resolve("access.json")));
    }

    @Test
    void handlesQuotedSpacesExtraKeysReversedCliFlagsAndOverwritesExistingOutputs(@TempDir Path tempDir) throws IOException {
        Path firstInput = tempDir.resolve("quoted-extra.txt");
        Files.writeString(firstInput, """
                ts=2024-05-10T08:00:00Z sensor=air_temp reading=22.0 note="rack 42 bay B"
                ts=2024-05-10T08:00:01Z severity=CRITICAL device=door-lock-01 msg="Door forced open" code=E99
                ts=2024-05-10T08:00:02Z user=user-9 door=main-lobby result=GRANTED duration_ms=14 note="badge tap"
                """);
        Path outDir = tempDir.resolve("reused-out");

        ByteArrayOutputStream errBuffer = new ByteArrayOutputStream();
        int firstExit = analyzer.execute(
                new String[]{"--outdir", outDir.toString(), "--file", firstInput.toString()},
                new PrintStream(errBuffer, true, StandardCharsets.UTF_8));
        assertEquals(0, firstExit);
        assertTrue(Files.readString(outDir.resolve("sensors.json")).contains("air_temp"));
        assertTrue(Files.readString(outDir.resolve("devices.json")).contains("door-lock-01"));
        assertTrue(Files.readString(outDir.resolve("access.json")).contains("main-lobby"));

        Path emptyInput = tempDir.resolve("empty.txt");
        Files.writeString(emptyInput, "");
        assertEquals(0, runSuccess(emptyInput, outDir));
        assertEquals("{}", Files.readString(outDir.resolve("sensors.json")));
        assertEquals("{}", Files.readString(outDir.resolve("devices.json")));
        assertEquals("{}", Files.readString(outDir.resolve("access.json")));
    }

    @Test
    void returnsNonZeroAndPrintsErrorForInvalidCliOrMissingFile(@TempDir Path tempDir) {
        String usage = "Usage: --file <filename.txt> [--outdir <directory>]";
        assertFailsWithError(
                new String[]{},
                "Error: Missing required argument: --file" + System.lineSeparator() + usage);
        assertFailsWithError(
                new String[]{"--file"},
                "Error: Missing value for --file" + System.lineSeparator() + usage);
        assertFailsWithError(
                new String[]{"--outdir", tempDir.toString()},
                "Error: Missing required argument: --file" + System.lineSeparator() + usage);
        assertFailsWithError(
                new String[]{"--file", "a.txt", "--outdir"},
                "Error: Missing value for --outdir" + System.lineSeparator() + usage);
        assertFailsWithError(
                new String[]{"--unknown", "value"},
                "Error: Unknown argument: --unknown" + System.lineSeparator() + usage);

        Path missingFile = tempDir.resolve("missing.txt");
        assertFailsWithError(
                new String[]{"--file", missingFile.toString()},
                "Error: Input file does not exist: " + missingFile);
        assertFailsWithError(
                new String[]{"--file", tempDir.toString()},
                "Error: Input file does not exist: " + tempDir);
    }

    private void assertFailsWithError(String[] args, String expectedError) {
        ByteArrayOutputStream errBuffer = new ByteArrayOutputStream();
        int exitCode = analyzer.execute(args, new PrintStream(errBuffer, true, StandardCharsets.UTF_8));

        assertEquals(1, exitCode);
        assertEquals(expectedError + System.lineSeparator(), errBuffer.toString(StandardCharsets.UTF_8));
    }

    private int runSuccess(Path inputFile, Path outDir) {
        ByteArrayOutputStream errBuffer = new ByteArrayOutputStream();
        int exitCode = analyzer.execute(
                new String[]{"--file", inputFile.toString(), "--outdir", outDir.toString()},
                new PrintStream(errBuffer, true, StandardCharsets.UTF_8));
        assertEquals("", errBuffer.toString(StandardCharsets.UTF_8));
        return exitCode;
    }
}
