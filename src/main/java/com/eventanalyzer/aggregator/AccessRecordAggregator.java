package com.eventanalyzer.aggregator;

import com.eventanalyzer.model.AccessRecord;
import com.eventanalyzer.model.EventRecord;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AccessRecordAggregator implements RecordAggregator {

    private static final int FLAGGED_DENIED_THRESHOLD = 3;

    private final Map<String, DoorAccumulator> doors = new LinkedHashMap<>();

    @Override
    public void accept(EventRecord record) {
        if (record instanceof AccessRecord access) {
            doors.computeIfAbsent(access.door(), k -> new DoorAccumulator()).add(access);
        }
    }

    @Override
    public Map<String, Object> buildResult() {
        if (doors.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<String, DoorAccumulator> entry : doors.entrySet()) {
            result.put(entry.getKey(), entry.getValue().toResultMap());
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public String outputFileName() {
        return "access.json";
    }

    private static final class DoorAccumulator {
        private final List<Integer> durations = new ArrayList<>();
        private final Map<String, Integer> deniedByUser = new LinkedHashMap<>();
        private int grantedCount;
        private int deniedCount;

        private void add(AccessRecord access) {
            durations.add(access.durationMs());
            if (access.result() == AccessRecord.Result.GRANTED) {
                grantedCount++;
            } else {
                deniedCount++;
                deniedByUser.merge(access.user(), 1, Integer::sum);
            }
        }

        private Map<String, Object> toResultMap() {
            List<Integer> sorted = new ArrayList<>(durations);
            Collections.sort(sorted);

            Map<String, Object> decisionTimes = new LinkedHashMap<>();
            decisionTimes.put("min", sorted.get(0));
            decisionTimes.put("50_percentile", StatsUtil.nearestRankPercentile(sorted, 50));
            decisionTimes.put("90_percentile", StatsUtil.nearestRankPercentile(sorted, 90));
            decisionTimes.put("99_percentile", StatsUtil.nearestRankPercentile(sorted, 99));
            decisionTimes.put("max", sorted.get(sorted.size() - 1));

            Map<String, Object> results = new LinkedHashMap<>();
            results.put("GRANTED", grantedCount);
            results.put("DENIED", deniedCount);

            List<String> flaggedUsers = deniedByUser.entrySet().stream()
                    .filter(e -> e.getValue() >= FLAGGED_DENIED_THRESHOLD)
                    .map(Map.Entry::getKey)
                    .toList();

            Map<String, Object> doorMap = new LinkedHashMap<>();
            doorMap.put("decision_times", Collections.unmodifiableMap(decisionTimes));
            doorMap.put("results", Collections.unmodifiableMap(results));
            doorMap.put("flagged_users", flaggedUsers);
            return Collections.unmodifiableMap(doorMap);
        }
    }
}
