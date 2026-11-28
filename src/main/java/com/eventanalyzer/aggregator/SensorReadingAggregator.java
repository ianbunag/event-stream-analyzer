package com.eventanalyzer.aggregator;

import com.eventanalyzer.model.EventRecord;
import com.eventanalyzer.model.SensorReading;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SensorReadingAggregator implements RecordAggregator {

    private final Map<String, List<Double>> readingsBySensor = new LinkedHashMap<>();

    @Override
    public void accept(EventRecord record) {
        if (record instanceof SensorReading reading) {
            readingsBySensor
                    .computeIfAbsent(reading.sensor(), k -> new ArrayList<>())
                    .add(reading.reading());
        }
    }

    @Override
    public Map<String, Object> buildResult() {
        if (readingsBySensor.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<String, List<Double>> entry : readingsBySensor.entrySet()) {
            List<Double> sorted = new ArrayList<>(entry.getValue());
            Collections.sort(sorted);

            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("count", sorted.size());
            stats.put("minimum", StatsUtil.roundOneDecimal(sorted.get(0)));
            stats.put("median", StatsUtil.roundOneDecimal(StatsUtil.median(sorted)));
            stats.put("average", StatsUtil.roundOneDecimal(StatsUtil.average(sorted)));
            stats.put("maximum", StatsUtil.roundOneDecimal(sorted.get(sorted.size() - 1)));
            stats.put("std_dev", StatsUtil.roundOneDecimal(StatsUtil.populationStdDev(sorted)));
            result.put(entry.getKey(), Collections.unmodifiableMap(stats));
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public String outputFileName() {
        return "sensors.json";
    }
}
