package com.eventanalyzer.output;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonReportWriterTest {

    private final JsonReportWriter writer = new JsonReportWriter();

    @Test
    void writesEmptyJsonObjectWhenDataIsEmpty(@TempDir Path tempDir) throws IOException {
        Path nestedDir = tempDir.resolve("nested/results");
        writer.write(nestedDir, "sensors.json", Collections.emptyMap());

        Path output = nestedDir.resolve("sensors.json");
        assertTrue(Files.exists(output));
        assertEquals("{}", Files.readString(output));
    }

    @Test
    void writesPrettyPrintedJsonWithTwoSpaceIndentationAndExactNumberTypes(@TempDir Path tempDir) throws IOException {
        Map<String, Object> sensorStats = new LinkedHashMap<>();
        sensorStats.put("count", 2);
        sensorStats.put("minimum", 40L);
        sensorStats.put("average", new BigDecimal("21.3"));
        sensorStats.put("tags", List.of("a", "b"));

        Map<String, Object> payload = Map.of("temperature", sensorStats);
        writer.write(tempDir, "sensors.json", payload);

        String json = Files.readString(tempDir.resolve("sensors.json"));
        String expected = """
                {
                  "temperature": {
                    "count": 2,
                    "minimum": 40,
                    "average": 21.3,
                    "tags": [
                      "a",
                      "b"
                    ]
                  }
                }""".replace("\n", System.lineSeparator());
        assertEquals(expected, json);
    }
}
