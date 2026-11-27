package com.eventanalyzer.aggregator;

import com.eventanalyzer.model.AccessRecord;
import com.eventanalyzer.model.SensorReading;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccessRecordAggregatorTest {

    @Test
    void returnsEmptyMapWhenNoAccessRecordsExist() {
        AccessRecordAggregator aggregator = new AccessRecordAggregator();
        aggregator.accept(new SensorReading("temp", 22.0));

        assertTrue(aggregator.buildResult().isEmpty());
        assertEquals("access.json", aggregator.outputFileName());
    }

    @Test
    void computesNearestRankPercentilesResultsAndFlaggedUsersPerDoor() {
        AccessRecordAggregator aggregator = new AccessRecordAggregator();
        aggregator.accept(new AccessRecord("user-42", "door-A", AccessRecord.Result.DENIED, 30));
        aggregator.accept(new AccessRecord("user-42", "door-A", AccessRecord.Result.DENIED, 28));
        aggregator.accept(new AccessRecord("user-42", "door-A", AccessRecord.Result.DENIED, 35));
        aggregator.accept(new AccessRecord("user-08", "door-A", AccessRecord.Result.GRANTED, 12));
        aggregator.accept(new AccessRecord("user-08", "door-A", AccessRecord.Result.GRANTED, 18));
        aggregator.accept(new AccessRecord("user-09", "door-A", AccessRecord.Result.GRANTED, 20));
        aggregator.accept(new AccessRecord("user-10", "door-A", AccessRecord.Result.GRANTED, 45));
        aggregator.accept(new AccessRecord("user-11", "door-A", AccessRecord.Result.GRANTED, 60));

        @SuppressWarnings("unchecked")
        Map<String, Object> doorA = (Map<String, Object>) aggregator.buildResult().get("door-A");
        assertEquals(
                Map.of("min", 12, "50_percentile", 28, "90_percentile", 60, "99_percentile", 60, "max", 60),
                doorA.get("decision_times"));
        assertEquals(Map.of("GRANTED", 5, "DENIED", 3), doorA.get("results"));
        assertEquals(List.of("user-42"), doorA.get("flagged_users"));
    }

    @Test
    void tracksFlaggedUsersIndependentlyPerDoor() {
        AccessRecordAggregator aggregator = new AccessRecordAggregator();
        aggregator.accept(new AccessRecord("user-1", "door-A", AccessRecord.Result.DENIED, 10));
        aggregator.accept(new AccessRecord("user-1", "door-A", AccessRecord.Result.DENIED, 15));
        aggregator.accept(new AccessRecord("user-1", "door-B", AccessRecord.Result.DENIED, 20));
        aggregator.accept(new AccessRecord("user-1", "door-B", AccessRecord.Result.GRANTED, 25));

        Map<String, Object> result = aggregator.buildResult();
        @SuppressWarnings("unchecked")
        Map<String, Object> doorA = (Map<String, Object>) result.get("door-A");
        @SuppressWarnings("unchecked")
        Map<String, Object> doorB = (Map<String, Object>) result.get("door-B");

        assertEquals(List.of(), doorA.get("flagged_users"));
        assertEquals(List.of(), doorB.get("flagged_users"));
        assertEquals(Map.of("GRANTED", 0, "DENIED", 2), doorA.get("results"));
        assertEquals(Map.of("GRANTED", 1, "DENIED", 1), doorB.get("results"));
    }
}
