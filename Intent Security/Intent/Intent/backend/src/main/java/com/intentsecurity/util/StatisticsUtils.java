package com.intentsecurity.util;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pure-function robust statistics utility used by the baseline and feature services.
 *
 * <h2>Why robust statistics?</h2>
 * Financial transaction histories are heavy-tailed and contain legitimate
 * extreme outliers (house purchases, medical emergencies, tax payments, etc.).
 * Classical mean/std-dev are severely distorted by such outliers, producing
 * baselines that flag ordinary large-but-legitimate payments as suspicious.
 *
 * <p>Median and MAD (Median Absolute Deviation) are breakdown-point-50% estimators:
 * up to 50% of the data can be extreme outliers without corrupting the estimate.
 *
 * <h2>Core deviation formula (used throughout the service)</h2>
 * <pre>
 *   robustDeviation = |currentValue − median| / (MAD + ε)
 * </pre>
 * where {@code ε = 1e-6} prevents division by zero when MAD is zero (all values
 * in history are identical).
 *
 * <h2>Immutability contract</h2>
 * Every method here is stateless and purely functional.  No Spring bean,
 * no instance state.  Callers may use {@link StatisticsUtils} as a static utility.
 */
@Slf4j
public final class StatisticsUtils {

    // -----------------------------------------------------------------------
    //  Constants
    // -----------------------------------------------------------------------

    /**
     * Epsilon added to MAD in the denominator of the robust deviation formula
     * to prevent division by zero when all historical values are identical.
     */
    public static final double EPSILON = 1e-6;

    /**
     * Default cap applied by {@link #normalizeDeviation(double, double)} when
     * no explicit cap is supplied.  Deviation values above this are treated as
     * equivalent risk signals — capping prevents a single extreme outlier from
     * numerically dominating the fused risk score.
     */
    public static final double DEFAULT_DEVIATION_CAP = 10.0;

    /**
     * Minimum number of historical data points required to compute a meaningful
     * baseline.  Below this threshold, a cold-start / default baseline is used
     * and marked accordingly.
     */
    public static final int MIN_HISTORY_REQUIRED = 3;

    /** Private constructor — utility class; must not be instantiated. */
    private StatisticsUtils() {
        throw new UnsupportedOperationException("StatisticsUtils is a static utility class.");
    }

    // =======================================================================
    //  Core statistical primitives
    // =======================================================================

    /**
     * Computes the median of an unsorted list of doubles.
     *
     * <p>The input list is copied internally before sorting — the caller's list
     * is never mutated.
     *
     * <p>Returns {@code null} if {@code values} is null or empty.
     *
     * @param values list of numeric values (need not be sorted)
     * @return median value, or {@code null} if list is null or empty
     */
    public static Double calculateMedian(List<Double> values) {
        if (values == null || values.isEmpty()) {
            log.trace("calculateMedian: empty or null input, returning null");
            return null;
        }

        List<Double> sorted = sortedCopy(values);
        int n = sorted.size();

        if (n % 2 == 0) {
            // Even count: average of the two middle values
            return (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2.0;
        } else {
            // Odd count: exact middle value
            return sorted.get(n / 2);
        }
    }

    /**
     * Computes the Median Absolute Deviation (MAD) of a list of values given
     * a precomputed median.
     *
     * <pre>
     *   MAD = median( |xᵢ − median| )
     * </pre>
     *
     * <p>Using a pre-supplied median avoids redundant computation when the
     * caller has already calculated it (e.g., in baseline construction).
     *
     * <p>Returns {@code null} if {@code values} is null or empty.
     *
     * @param values list of numeric values (need not be sorted)
     * @param median precomputed median of {@code values}
     * @return MAD value, or {@code null} if list is null or empty
     */
    public static Double calculateMAD(List<Double> values, double median) {
        if (values == null || values.isEmpty()) {
            log.trace("calculateMAD: empty or null input, returning null");
            return null;
        }

        List<Double> absoluteDeviations = new ArrayList<>(values.size());
        for (Double v : values) {
            if (v != null) {
                absoluteDeviations.add(Math.abs(v - median));
            }
        }

        if (absoluteDeviations.isEmpty()) {
            return null;
        }

        return calculateMedian(absoluteDeviations);
    }

    /**
     * Computes an arbitrary percentile from a <em>pre-sorted</em> list of values
     * using linear interpolation (the same algorithm as NumPy's default).
     *
     * <p><strong>Caller's responsibility:</strong> The list MUST be sorted in
     * ascending order.  If an unsorted list is passed the result is undefined.
     * Use {@link #calculatePercentileUnsorted(List, double)} if sorting is needed.
     *
     * <p>Common percentile values:
     * <ul>
     *   <li>{@code 0.25} → p25 (lower quartile)</li>
     *   <li>{@code 0.75} → p75 (upper quartile)</li>
     *   <li>{@code 0.95} → p95 (upper tail)</li>
     * </ul>
     *
     * @param sortedValues ascending-sorted list of numeric values; must not be null or empty
     * @param percentile   target percentile in [0.0, 1.0]
     * @return interpolated percentile value
     * @throws IllegalArgumentException if percentile is outside [0.0, 1.0]
     */
    public static Double calculatePercentile(List<Double> sortedValues, double percentile) {
        if (sortedValues == null || sortedValues.isEmpty()) {
            log.trace("calculatePercentile: empty input, returning null");
            return null;
        }
        if (percentile < 0.0 || percentile > 1.0) {
            throw new IllegalArgumentException(
                    "Percentile must be in [0.0, 1.0], got: " + percentile);
        }

        int n = sortedValues.size();
        if (n == 1) {
            return sortedValues.get(0);
        }

        // Linear interpolation index (0-based)
        double index = percentile * (n - 1);
        int lower = (int) Math.floor(index);
        int upper = (int) Math.ceil(index);

        if (lower == upper) {
            return sortedValues.get(lower);
        }

        // Fractional interpolation
        double fraction = index - lower;
        return sortedValues.get(lower) * (1.0 - fraction)
             + sortedValues.get(upper) * fraction;
    }

    /**
     * Convenience overload that sorts the list internally before computing
     * the percentile.  Use this when the input list is not already sorted.
     *
     * @param values     unsorted list of numeric values
     * @param percentile target percentile in [0.0, 1.0]
     * @return interpolated percentile value, or {@code null} if empty
     */
    public static Double calculatePercentileUnsorted(List<Double> values, double percentile) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        return calculatePercentile(sortedCopy(values), percentile);
    }

    // =======================================================================
    //  Deviation computation
    // =======================================================================

    /**
     * Computes the robust deviation of a current observation from a personal
     * baseline using the MAD-normalised formula.
     *
     * <pre>
     *   robustDeviation = |currentValue − median| / (MAD + ε)
     * </pre>
     *
     * <p>The result is always ≥ 0.  A value of 0 means the observation equals
     * the historical median.  A value of 1 means it deviates by one MAD unit.
     * Values > 3 are considered moderately unusual; > 5 strongly unusual —
     * but these thresholds are calibrated at the risk-fusion layer, not here.
     *
     * <p>Returns {@code null} if either {@code median} or {@code mad} is NaN
     * or if the inputs represent a missing baseline (detected by the caller
     * passing {@code null}s — handled in {@link #safeRobustDeviation}).
     *
     * @param currentValue observed value to evaluate
     * @param median       historical median from the customer's baseline
     * @param mad          historical MAD from the customer's baseline
     * @return non-negative robust deviation score
     */
    public static double calculateRobustDeviation(double currentValue,
                                                   double median,
                                                   double mad) {
        double deviation = Math.abs(currentValue - median) / (mad + EPSILON);
        log.trace("robustDeviation: |{} - {}| / ({} + ε) = {}",
                currentValue, median, mad, deviation);
        return deviation;
    }

    /**
     * Null-safe wrapper around {@link #calculateRobustDeviation}.
     * Returns {@code null} if either baseline parameter is null, indicating
     * the feature is UNAVAILABLE (not zero).
     *
     * @param currentValue observed value (may not be null — caller validates)
     * @param median       nullable historical median
     * @param mad          nullable historical MAD
     * @return deviation score or {@code null} if baseline is absent
     */
    public static Double safeRobustDeviation(double currentValue,
                                              Double median,
                                              Double mad) {
        if (median == null || mad == null) {
            log.debug("safeRobustDeviation: baseline unavailable (median={}, mad={}), returning null",
                    median, mad);
            return null;
        }
        return calculateRobustDeviation(currentValue, median, mad);
    }

    // =======================================================================
    //  Normalisation / capping
    // =======================================================================

    /**
     * Normalises a raw robust deviation into the range {@code [0.0, 1.0]} by
     * clamping it against a configurable maximum cap.
     *
     * <pre>
     *   normalisedDeviation = min(deviation, maxCap) / maxCap
     * </pre>
     *
     * <p>This ensures that extreme outliers (deviation = 50) do not numerically
     * swamp the fused risk score over moderate outliers (deviation = 8).
     *
     * @param deviation raw robust deviation (≥ 0)
     * @param maxCap    maximum deviation value that maps to 1.0; must be > 0
     * @return normalised value in {@code [0.0, 1.0]}
     * @throws IllegalArgumentException if maxCap ≤ 0
     */
    public static double normalizeDeviation(double deviation, double maxCap) {
        if (maxCap <= 0.0) {
            throw new IllegalArgumentException("maxCap must be > 0, got: " + maxCap);
        }
        double clamped = Math.min(Math.max(deviation, 0.0), maxCap);
        return clamped / maxCap;
    }

    /**
     * Convenience overload using {@link #DEFAULT_DEVIATION_CAP}.
     *
     * @param deviation raw robust deviation (≥ 0)
     * @return normalised value in {@code [0.0, 1.0]}
     */
    public static double normalizeDeviation(double deviation) {
        return normalizeDeviation(deviation, DEFAULT_DEVIATION_CAP);
    }

    /**
     * Null-safe normalisation — returns {@code null} if {@code deviation} is null.
     *
     * @param deviation nullable raw deviation
     * @param maxCap    maximum cap for normalisation
     * @return normalised value, or {@code null} if deviation is null
     */
    public static Double safeNormalizeDeviation(Double deviation, double maxCap) {
        if (deviation == null) {
            return null;
        }
        return normalizeDeviation(deviation, maxCap);
    }

    // =======================================================================
    //  Percentile band helper
    // =======================================================================

    /**
     * Classifies an observed amount into a crude percentile band relative to the
     * customer's historical distribution.  Returns a representative percentile
     * value for use as a numeric feature.
     *
     * <pre>
     *   amount &lt; p25  → 0.10  (below lower quartile)
     *   p25 ≤ amount &lt; median → 0.35
     *   median ≤ amount &lt; p75 → 0.60
     *   p75 ≤ amount &lt; p95  → 0.85
     *   amount ≥ p95  → 1.00  (tail)
     * </pre>
     *
     * <p>Returns {@code null} if any baseline value is null.
     *
     * @param amount current transaction amount
     * @param p25    customer's 25th percentile amount
     * @param median customer's median amount
     * @param p75    customer's 75th percentile amount
     * @param p95    customer's 95th percentile amount
     * @return percentile band representative value, or {@code null} if baseline absent
     */
    public static Double classifyAmountPercentileBand(double amount,
                                                       Double p25,
                                                       Double median,
                                                       Double p75,
                                                       Double p95) {
        if (p25 == null || median == null || p75 == null || p95 == null) {
            return null;
        }
        if (amount < p25)           return 0.10;
        if (amount < median)        return 0.35;
        if (amount < p75)           return 0.60;
        if (amount < p95)           return 0.85;
        return 1.00;
    }

    // =======================================================================
    //  Internal helpers
    // =======================================================================

    /**
     * Returns a new sorted (ascending) copy of the input list, filtering out
     * any null elements.  The original list is never modified.
     *
     * @param values source list (may be unsorted, may contain nulls)
     * @return new sorted list with nulls removed
     */
    public static List<Double> sortedCopy(List<Double> values) {
        List<Double> copy = new ArrayList<>(values.size());
        for (Double v : values) {
            if (v != null) {
                copy.add(v);
            }
        }
        Collections.sort(copy);
        return copy;
    }
}
