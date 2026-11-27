package com.eventanalyzer.aggregator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public final class StatsUtil {

    private StatsUtil() {
    }

    public static double average(List<Double> values) {
        requireNonEmpty(values);
        double sum = 0.0;
        for (double value : values) {
            sum += value;
        }
        return sum / values.size();
    }

    public static double median(List<Double> sortedValues) {
        requireNonEmpty(sortedValues);
        int size = sortedValues.size();
        int mid = size / 2;
        if (size % 2 == 1) {
            return sortedValues.get(mid);
        }
        return (sortedValues.get(mid - 1) + sortedValues.get(mid)) / 2.0;
    }

    public static double populationStdDev(List<Double> values) {
        requireNonEmpty(values);
        double mean = average(values);
        double squaredDiffSum = 0.0;
        for (double value : values) {
            double diff = value - mean;
            squaredDiffSum += diff * diff;
        }
        return Math.sqrt(squaredDiffSum / values.size());
    }

    public static int nearestRankPercentile(List<Integer> sortedValues, int percentile) {
        requireNonEmpty(sortedValues);
        if (percentile < 1 || percentile > 100) {
            throw new IllegalArgumentException("percentile must be between 1 and 100");
        }
        int index = (int) Math.ceil((percentile / 100.0) * sortedValues.size()) - 1;
        int boundedIndex = Math.max(0, Math.min(sortedValues.size() - 1, index));
        return sortedValues.get(boundedIndex);
    }

    public static Number roundOneDecimal(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("value must be finite");
        }
        BigDecimal rounded = BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP);
        if (rounded.compareTo(BigDecimal.ZERO) == 0) {
            return 0L;
        }
        BigDecimal stripped = rounded.stripTrailingZeros();
        if (stripped.scale() <= 0) {
            return stripped.longValueExact();
        }
        return rounded;
    }

    private static void requireNonEmpty(List<?> values) {
        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("values must not be empty");
        }
    }
}
