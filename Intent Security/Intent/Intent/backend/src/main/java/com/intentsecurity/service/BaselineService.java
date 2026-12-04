package com.intentsecurity.service;

import com.intentsecurity.model.CustomerProfile;
import com.intentsecurity.model.CustomerProfile.StatisticalBaseline;
import com.intentsecurity.repository.CustomerProfileRepository;
import com.intentsecurity.repository.TransactionRepository;
import com.intentsecurity.util.StatisticsUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Manages the per-customer robust statistical baseline lifecycle.
 *
 * <h2>Responsibilities</h2>
 * <ol>
 *   <li>Load an existing {@link CustomerProfile} from MongoDB, or initialise a
 *       cold-start profile for new customers with no transaction history.</li>
 *   <li>Compute and refresh the robust statistical baseline from the customer's
 *       historical transactions, respecting the <strong>data-leakage rule</strong>:
 *       only transactions with {@code timestamp < beforeTimestamp} are used.</li>
 *   <li>Persist the refreshed profile back to MongoDB via
 *       {@link CustomerProfileRepository}.</li>
 * </ol>
 *
 * <h2>Threading &amp; performance note</h2>
 * This service is called on the hot assessment path only to <em>read</em> an
 * existing profile.  The {@link #refreshBaseline(String, Instant)} method is
 * intended to be called by an asynchronous scheduler, not synchronously during
 * a payment evaluation.  The {@link #getOrCreateBaseline} method performs a
 * lightweight synchronous read and, for cold-start customers, creates a
 * zero-variance default profile.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class BaselineService {

    private final CustomerProfileRepository customerProfileRepository;
    private final TransactionRepository     transactionRepository;

    // -----------------------------------------------------------------------
    //  Configuration constants
    //  (In production these would be injected from application.yml / @ConfigurationProperties)
    // -----------------------------------------------------------------------

    /** Hours-of-day frequency threshold: an hour must appear in at least this
     *  fraction of historical transactions to be considered "typical". */
    private static final double TYPICAL_HOUR_FREQUENCY_THRESHOLD = 0.08; // 8%

    /** Minimum history required for a meaningful baseline per StatisticsUtils. */
    private static final int MIN_HISTORY = StatisticsUtils.MIN_HISTORY_REQUIRED;

    // =======================================================================
    //  Primary API
    // =======================================================================

    /**
     * Returns the customer's {@link CustomerProfile} for use in an assessment.
     *
     * <p><strong>Data-leakage invariant:</strong> When used on the assessment
     * hot-path, pass {@code beforeTimestamp = currentTransaction.getTimestamp()}.
     * The method forwards this bound to the repository query so that only
     * transactions that existed at the moment of the payment are considered.
     *
     * <p>If no profile exists yet (new customer) or if there is insufficient
     * history (< {@link StatisticsUtils#MIN_HISTORY_REQUIRED} transactions), a
     * cold-start profile with zero-variance defaults is returned and persisted.
     * The {@code lastCalculatedAt} field is set to {@code Instant.now()} in both
     * cases, allowing downstream code to detect how recent the baseline is.
     *
     * @param customerId       bank-assigned, pseudonymous customer identifier
     * @param beforeTimestamp  data-leakage upper bound: only transactions strictly
     *                         before this timestamp will be considered
     * @return the customer's {@link CustomerProfile} (never null)
     */
    public CustomerProfile getOrCreateBaseline(String customerId, Instant beforeTimestamp) {
        log.debug("getOrCreateBaseline: customerId={}, beforeTimestamp={}",
                customerId, beforeTimestamp);

        // 1. Try to load the pre-computed profile from MongoDB
        Optional<CustomerProfile> existing =
                customerProfileRepository.findByCustomerId(customerId);

        if (existing.isPresent()) {
            log.debug("getOrCreateBaseline: found existing profile for customerId={}", customerId);
            return existing.get();
        }

        // 2. No profile exists → compute a fresh baseline from history
        log.info("getOrCreateBaseline: no profile for customerId={}, computing baseline", customerId);
        return refreshBaseline(customerId, beforeTimestamp);
    }

    /**
     * Computes or recomputes the full statistical baseline for a customer from
     * their transaction history, respecting the data-leakage timestamp bound.
     *
     * <p>This method is idempotent and safe to call repeatedly.  Each call
     * overwrites the stored profile with a freshly computed one.
     *
     * <p>If the customer has fewer than {@link StatisticsUtils#MIN_HISTORY_REQUIRED}
     * historical transactions, a cold-start baseline is persisted with:
     * <ul>
     *   <li>All amount stats = 0.0</li>
     *   <li>medianConfirmationTime = 30.0 s (reasonable default)</li>
     *   <li>madConfirmationTime = 10.0 s</li>
     *   <li>typicalTransactionsPerDay = 1.0</li>
     *   <li>typicalTransactionHours = empty list</li>
     * </ul>
     *
     * @param customerId       bank-assigned, pseudonymous customer identifier
     * @param beforeTimestamp  data-leakage upper bound
     * @return the computed and persisted {@link CustomerProfile}
     */
    public CustomerProfile refreshBaseline(String customerId, Instant beforeTimestamp) {
        log.info("refreshBaseline: customerId={}, beforeTimestamp={}", customerId, beforeTimestamp);

        // ── Fetch all historical transactions before the leakage bound ─────
        List<com.intentsecurity.model.Transaction> history =
                transactionRepository.findByCustomerIdAndTimestampBeforeOrderByTimestampDesc(
                        customerId, beforeTimestamp);

        log.debug("refreshBaseline: found {} historical transactions for customerId={}",
                history.size(), customerId);

        StatisticalBaseline baseline;

        if (history.size() < MIN_HISTORY) {
            log.info("refreshBaseline: insufficient history ({} < {}), using cold-start baseline",
                    history.size(), MIN_HISTORY);
            baseline = buildColdStartBaseline();
        } else {
            baseline = computeBaseline(history);
        }

        // ── Build or update the profile document ──────────────────────────
        Optional<CustomerProfile> existingOpt =
                customerProfileRepository.findByCustomerId(customerId);

        CustomerProfile profile = existingOpt.orElseGet(() ->
                CustomerProfile.builder()
                        .customerId(customerId)
                        .build()
        );

        profile.setStatisticalBaseline(baseline);
        profile.setLastCalculatedAt(Instant.now());

        CustomerProfile saved = customerProfileRepository.save(profile);
        log.info("refreshBaseline: saved profile for customerId={}", customerId);
        return saved;
    }

    // =======================================================================
    //  Internal computation helpers
    // =======================================================================

    /**
     * Computes the full {@link StatisticalBaseline} from a non-empty list of
     * historical transactions.
     *
     * <p>All transactions in {@code history} are assumed to have passed the
     * data-leakage guard before being passed here.
     *
     * @param history list of historical {@link com.intentsecurity.model.Transaction}
     *                objects; must have at least {@link #MIN_HISTORY} elements
     * @return computed baseline
     */
    private StatisticalBaseline computeBaseline(
            List<com.intentsecurity.model.Transaction> history) {

        // ── Amount statistics ─────────────────────────────────────────────
        List<Double> amounts = history.stream()
                .map(com.intentsecurity.model.Transaction::getAmount)
                .filter(a -> a != null && !Double.isNaN(a) && !Double.isInfinite(a))
                .collect(Collectors.toList());

        List<Double> sortedAmounts = StatisticsUtils.sortedCopy(amounts);

        Double medianAmount = StatisticsUtils.calculateMedian(amounts);
        Double madAmount    = (medianAmount != null)
                ? StatisticsUtils.calculateMAD(amounts, medianAmount) : null;
        Double p25Amount    = StatisticsUtils.calculatePercentile(sortedAmounts, 0.25);
        Double p75Amount    = StatisticsUtils.calculatePercentile(sortedAmounts, 0.75);
        Double p95Amount    = StatisticsUtils.calculatePercentile(sortedAmounts, 0.95);

        log.debug("computeBaseline: amounts — median={}, mad={}, p25={}, p75={}, p95={}",
                medianAmount, madAmount, p25Amount, p75Amount, p95Amount);

        // ── Velocity baseline ─────────────────────────────────────────────
        double typicalTransactionsPerDay = computeTypicalTransactionsPerDay(history);

        // ── Typical transaction hours ─────────────────────────────────────
        List<Integer> typicalHours = computeTypicalTransactionHours(history);

        log.debug("computeBaseline: velocity={} tx/day, typicalHours={}",
                typicalTransactionsPerDay, typicalHours);

        // ── Confirmation-time baseline ────────────────────────────────────
        // NOTE: Confirmation time is not stored on the Transaction document itself
        // (it's a behavioural signal from BehaviourMetadata at assessment time).
        // We use conservative defaults and expect the baseline to be enriched
        // externally from Assessment.interventionResponse data in a future iteration.
        // For now, a reasonable default is set for new-customer cold starts.
        Double medianConfirmationTime = 30.0;
        Double madConfirmationTime    = 10.0;

        return StatisticalBaseline.builder()
                .medianAmount(safeOrZero(medianAmount))
                .madAmount(safeOrZero(madAmount))
                .p25Amount(safeOrZero(p25Amount))
                .p75Amount(safeOrZero(p75Amount))
                .p95Amount(safeOrZero(p95Amount))
                .medianConfirmationTime(medianConfirmationTime)
                .madConfirmationTime(madConfirmationTime)
                .typicalTransactionsPerDay(typicalTransactionsPerDay)
                .typicalTransactionHours(typicalHours)
                .build();
    }

    /**
     * Builds a zero-variance cold-start baseline for customers with insufficient
     * transaction history.
     *
     * <p>All deviation calculations against this baseline will produce undefined or
     * high raw deviation values.  The feature extractor handles this by returning
     * {@code null} where baseline-dependent features cannot be computed reliably,
     * rather than returning misleading zero-deviation values.
     *
     * <p>The cold-start amount values (all zero) signal to the deviation calculator
     * that it should return {@code null} through the null propagation in
     * {@link StatisticsUtils#safeRobustDeviation}.
     *
     * @return conservative cold-start {@link StatisticalBaseline}
     */
    private StatisticalBaseline buildColdStartBaseline() {
        return StatisticalBaseline.builder()
                .medianAmount(0.0)
                .madAmount(0.0)
                .p25Amount(0.0)
                .p75Amount(0.0)
                .p95Amount(0.0)
                .medianConfirmationTime(30.0)
                .madConfirmationTime(10.0)
                .typicalTransactionsPerDay(1.0)
                .typicalTransactionHours(List.of())
                .build();
    }

    /**
     * Computes the customer's typical transaction rate in transactions per day.
     *
     * <p>Uses the span between the first and last historical transaction to derive
     * a daily rate.  If all transactions occurred on the same day, returns the
     * total count as the daily rate.
     *
     * @param history list of historical transactions; must not be empty
     * @return average transactions per day, minimum 1.0
     */
    private double computeTypicalTransactionsPerDay(
            List<com.intentsecurity.model.Transaction> history) {

        if (history.isEmpty()) {
            return 1.0;
        }

        // Find oldest and newest transaction timestamps
        Instant oldest = history.stream()
                .map(com.intentsecurity.model.Transaction::getTimestamp)
                .filter(t -> t != null)
                .min(Instant::compareTo)
                .orElse(null);

        Instant newest = history.stream()
                .map(com.intentsecurity.model.Transaction::getTimestamp)
                .filter(t -> t != null)
                .max(Instant::compareTo)
                .orElse(null);

        if (oldest == null || newest == null || oldest.equals(newest)) {
            // All on same day or no valid timestamps
            return Math.max(1.0, history.size());
        }

        long spanSeconds = newest.getEpochSecond() - oldest.getEpochSecond();
        double spanDays  = Math.max(1.0, spanSeconds / 86400.0);

        return Math.max(1.0, history.size() / spanDays);
    }

    /**
     * Determines the customer's typical transaction hours of day.
     *
     * <p>An hour (0–23) is considered "typical" if it accounts for at least
     * {@link #TYPICAL_HOUR_FREQUENCY_THRESHOLD} of all historical transactions.
     * This produces a window of hours rather than a single point estimate,
     * acknowledging that transaction patterns span multiple hours.
     *
     * @param history list of historical transactions; must not be empty
     * @return sorted list of hour-of-day values (0–23) that are considered typical
     */
    private List<Integer> computeTypicalTransactionHours(
            List<com.intentsecurity.model.Transaction> history) {

        if (history.isEmpty()) {
            return List.of();
        }

        // Count transactions per hour-of-day
        Map<Integer, Integer> hourCounts = new HashMap<>();
        int totalWithTimestamp = 0;

        for (com.intentsecurity.model.Transaction tx : history) {
            if (tx.getTimestamp() != null) {
                int hour = tx.getTimestamp()
                        .atZone(ZoneOffset.UTC)
                        .getHour();
                hourCounts.merge(hour, 1, Integer::sum);
                totalWithTimestamp++;
            }
        }

        if (totalWithTimestamp == 0) {
            return List.of();
        }

        // Select hours that exceed the frequency threshold
        List<Integer> typicalHours = new ArrayList<>();
        double threshold = TYPICAL_HOUR_FREQUENCY_THRESHOLD * totalWithTimestamp;

        for (Map.Entry<Integer, Integer> entry : hourCounts.entrySet()) {
            if (entry.getValue() >= threshold) {
                typicalHours.add(entry.getKey());
            }
        }

        typicalHours.sort(Integer::compareTo);
        return typicalHours;
    }

    // =======================================================================
    //  Private helpers
    // =======================================================================

    /** Converts a nullable Double to 0.0 for cold-start/missing baseline fields. */
    private static double safeOrZero(Double value) {
        return (value != null && !Double.isNaN(value) && !Double.isInfinite(value))
                ? value : 0.0;
    }
}
