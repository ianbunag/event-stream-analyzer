package com.eventanalyzer.aggregator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StatsUtilTest {

    @Test
    void computesAverageAndMedianForOddAndEvenLists() {
        assertEquals(45.0, StatsUtil.average(List.of(40.0, 50.0)));
        assertEquals(20.0, StatsUtil.median(List.of(10.0, 20.0, 30.0)));
        assertEquals(22.5, StatsUtil.median(List.of(10.0, 20.0, 25.0, 40.0)));
    }

    @Test
    void computesPopulationStandardDeviation() {
        assertEquals(0.0, StatsUtil.populationStdDev(List.of(42.0)));
        assertEquals(5.0, StatsUtil.populationStdDev(List.of(40.0, 50.0)), 1e-9);
    }

    @Test
    void computesNearestRankPercentiles() {
        List<Integer> values = List.of(12, 18, 20, 28, 30, 35, 45, 60);

        assertEquals(28, StatsUtil.nearestRankPercentile(values, 50));
        assertEquals(60, StatsUtil.nearestRankPercentile(values, 90));
        assertEquals(60, StatsUtil.nearestRankPercentile(values, 99));
        assertEquals(12, StatsUtil.nearestRankPercentile(List.of(12), 50));
    }

    @Test
    void roundsToOneDecimalAndFormatsExactIntegersWithoutDecimalPoint() {
        assertEquals(40L, StatsUtil.roundOneDecimal(40.0));
        assertEquals(0L, StatsUtil.roundOneDecimal(-0.0));
        assertEquals(3L, StatsUtil.roundOneDecimal(2.99));
        assertEquals(new BigDecimal("21.3"), StatsUtil.roundOneDecimal(21.25));
        assertEquals(new BigDecimal("18.5"), StatsUtil.roundOneDecimal(18.5));
    }

    @Test
    void rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> StatsUtil.average(List.of()));
        assertThrows(IllegalArgumentException.class, () -> StatsUtil.median(null));
        assertThrows(IllegalArgumentException.class, () -> StatsUtil.populationStdDev(List.of()));
        assertThrows(IllegalArgumentException.class, () -> StatsUtil.nearestRankPercentile(List.of(10), 0));
        assertThrows(IllegalArgumentException.class, () -> StatsUtil.nearestRankPercentile(List.of(10), 101));
        assertThrows(IllegalArgumentException.class, () -> StatsUtil.roundOneDecimal(Double.NaN));
    }
}
