package com.eventanalyzer.aggregator;

import com.eventanalyzer.model.DeviceEvent;
import com.eventanalyzer.model.EventRecord;
import com.eventanalyzer.model.Severity;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DeviceEventAggregator implements RecordAggregator {

    private static final List<Severity> SEVERITY_DISPLAY_ORDER = List.of(
            Severity.CRITICAL, Severity.ERROR, Severity.WARN, Severity.INFO);

    private final Map<Severity, Integer> countsBySeverity = new EnumMap<>(Severity.class);
    private final Map<String, Map<Severity, Integer>> countsByDevice = new LinkedHashMap<>();

    @Override
    public void accept(EventRecord record) {
        if (record instanceof DeviceEvent event) {
            countsBySeverity.merge(event.severity(), 1, Integer::sum);
            countsByDevice
                    .computeIfAbsent(event.device(), k -> new EnumMap<>(Severity.class))
                    .merge(event.severity(), 1, Integer::sum);
        }
    }

    @Override
    public Map<String, Object> buildResult() {
        if (countsByDevice.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Integer> bySeverity = new LinkedHashMap<>();
        for (Severity severity : SEVERITY_DISPLAY_ORDER) {
            Integer count = countsBySeverity.get(severity);
            if (count != null && count > 0) {
                bySeverity.put(severity.name(), count);
            }
        }

        Map<String, Object> byDevice = new LinkedHashMap<>();
        for (Map.Entry<String, Map<Severity, Integer>> entry : countsByDevice.entrySet()) {
            Map<Severity, Integer> deviceCounts = entry.getValue();
            int total = deviceCounts.values().stream().mapToInt(Integer::intValue).sum();
            Severity mostFrequent = findMostFrequentSeverity(deviceCounts);

            Map<String, Object> deviceStats = new LinkedHashMap<>();
            deviceStats.put("total", total);
            deviceStats.put("most_frequent_severity", mostFrequent.name());
            byDevice.put(entry.getKey(), Collections.unmodifiableMap(deviceStats));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("by_severity", Collections.unmodifiableMap(bySeverity));
        result.put("by_device", Collections.unmodifiableMap(byDevice));
        return Collections.unmodifiableMap(result);
    }

    @Override
    public String outputFileName() {
        return "devices.json";
    }

    private Severity findMostFrequentSeverity(Map<Severity, Integer> deviceCounts) {
        Severity bestSeverity = null;
        int bestCount = -1;
        for (Map.Entry<Severity, Integer> entry : deviceCounts.entrySet()) {
            Severity severity = entry.getKey();
            int count = entry.getValue();
            if (count > bestCount || (count == bestCount && severity.compareTo(bestSeverity) > 0)) {
                bestCount = count;
                bestSeverity = severity;
            }
        }
        return bestSeverity;
    }
}
