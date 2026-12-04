
package com.intentsecurity.util;

import static org.assertj.core.api.Assertions.within;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class StatisticsUtilsTest {

    @Nested
    @DisplayName("calculateMedian")
    class CalculateMedian {
        @Test
        void oddLengthReturnsMiddle() {
            List<Double> values = Arrays.asList(5.0, 1.0, 3.0);
            Double median = StatisticsUtils.calculateMedian(values);
            assertThat(median).isEqualTo(3.0);
        }

        @Test
        void evenLengthReturnsAverage() {
            List<Double> values = Arrays.asList(2.0, 4.0, 6.0, 8.0);
            Double median = StatisticsUtils.calculateMedian(values);
            assertThat(median).isEqualTo(5.0);
        }

        @Test
        void singleElementReturnsItself() {
            List<Double> values = Collections.singletonList(42.0);
            Double median = StatisticsUtils.calculateMedian(values);
            assertThat(median).isEqualTo(42.0);
        }

        @Test
        void nullOrEmptyReturnsNull() {
            assertThat(StatisticsUtils.calculateMedian(null)).isNull();
            assertThat(StatisticsUtils.calculateMedian(Collections.emptyList())).isNull();
        }
    }

    @Nested
    @DisplayName("calculateMAD")
    class CalculateMAD {
        @Test
        void typicalList() {
            List<Double> values = Arrays.asList(1.0, 2.0, 3.0, 4.0, 5.0);
            Double median = StatisticsUtils.calculateMedian(values);
            Double mad = StatisticsUtils.calculateMAD(values, median);
            // deviations: 2,1,0,1,2 => median of deviations = 1
            assertThat(mad).isEqualTo(1.0);
        }

        @Test
        void identicalValuesYieldZeroMAD() {
            List<Double> values = Arrays.asList(7.0, 7.0, 7.0);
            Double median = StatisticsUtils.calculateMedian(values);
            Double mad = StatisticsUtils.calculateMAD(values, median);
            assertThat(mad).isEqualTo(0.0);
        }
    }

    @Nested
    @DisplayName("calculatePercentile")
    class CalculatePercentile {
        @Test
        void p25() {
            List<Double> sorted = Arrays.asList(10.0, 20.0, 30.0, 40.0);
            Double p25 = StatisticsUtils.calculatePercentile(sorted, 0.25);
            // index = 0.75 -> lower=0, upper=1, fraction=0.75
            double expected = 10.0 * (1 - 0.75) + 20.0 * 0.75;
            assertThat(p25).isCloseTo(expected, within(1e-9));
        }

        @Test
        void p75() {
            List<Double> sorted = Arrays.asList(10.0, 20.0, 30.0, 40.0);
            Double p75 = StatisticsUtils.calculatePercentile(sorted, 0.75);
            // index = 2.25 -> lower=2, upper=3, fraction=0.25
            double expected = 30.0 * (1 - 0.25) + 40.0 * 0.25;
            assertThat(p75).isCloseTo(expected, within(1e-9));
        }

        @Test
        void p95() {
            List<Double> sorted = Arrays.asList(1.0, 2.0, 3.0, 4.0, 5.0);
            Double p95 = StatisticsUtils.calculatePercentile(sorted, 0.95);
            // index = 0.95*4 = 3.8 -> lower=3, upper=4, fraction=0.8
            double expected = 4.0 * (1 - 0.8) + 5.0 * 0.8;
            assertThat(p95).isCloseTo(expected, within(1e-9));
        }
    }

    @Nested
    @DisplayName("calculateRobustDeviation")
    class CalculateRobustDeviation {
        @Test
        void epsilonPreventsDivisionByZero() {
            double deviation = StatisticsUtils.calculateRobustDeviation(10.0, 10.0, 0.0);
            // numerator 0, denominator epsilon
            assertThat(deviation).isEqualTo(0.0);
        }

        @Test
        void typicalDeviation() {
            double deviation = StatisticsUtils.calculateRobustDeviation(15.0, 10.0, 2.0);
            // |5| / (2 + eps) ≈ 2.5
            assertThat(deviation).isCloseTo(2.5, within(1e-3));
        }
    }

    @Nested
    @DisplayName("normalizeDeviation")
    class NormalizeDeviation {
        @Test
        void clampsToZeroOneRange() {
            double low = StatisticsUtils.normalizeDeviation(2.0, 10.0);
            double high = StatisticsUtils.normalizeDeviation(15.0, 10.0);
            assertThat(low).isBetween(0.0, 1.0);
            assertThat(high).isEqualTo(1.0);
        }
    }
}
