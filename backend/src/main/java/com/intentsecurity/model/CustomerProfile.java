package com.intentsecurity.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

/**
 * Stores the per-customer robust statistical baseline used for personalised
 * deviation analysis. No authentication secrets are ever stored here.
 *
 * Collection: customer_profiles
 */
@Document(collection = "customer_profiles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerProfile {

    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    /**
     * External / bank-assigned customer identifier.
     * Indexed uniquely for fast pre-payment look-up.
     */
    @Indexed(unique = true)
    private String customerId;

    /**
     * Embedded robust statistical baseline derived from historical transactions.
     * Computed offline; never recomputed mid-request.
     */
    private StatisticalBaseline statisticalBaseline;

    /** Timestamp of the last baseline recalculation. */
    private Instant lastCalculatedAt;

    // -----------------------------------------------------------------------
    // Embedded value object
    // -----------------------------------------------------------------------

    /**
     * Robust statistical summary of a customer's historical payment behaviour.
     *
     * <p>
     * Uses median / MAD (Median Absolute Deviation) instead of mean / std-dev
     * to avoid distortion from legitimate large outlier transactions.
     *
     * <p>
     * Formula for robust deviation used downstream:
     * 
     * <pre>
     *   robustDeviation = |currentValue - median| / (MAD + ε)
     * </pre>
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatisticalBaseline {

        // -- Amount baseline --------------------------------------------------

        /** Median historical transaction amount (INR or local currency). */
        private Double medianAmount;

        /** Median absolute deviation of historical transaction amounts. */
        private Double madAmount;

        /** 25th percentile amount — lower bound of typical range. */
        private Double p25Amount;

        /** 75th percentile amount — upper bound of typical range. */
        private Double p75Amount;

        /**
         * 95th percentile amount — upper tail; breach signals significant deviation.
         */
        private Double p95Amount;

        // -- Confirmation-time baseline ---------------------------------------

        /** Median time (seconds) the customer typically takes to confirm a payment. */
        private Double medianConfirmationTime;

        /** MAD of confirmation time — used for behavioural deviation scoring. */
        private Double madConfirmationTime;

        // -- Velocity baseline ------------------------------------------------

        /** Typical number of transactions the customer initiates per calendar day. */
        private Double typicalTransactionsPerDay;

        /**
         * Hour-of-day bucket (0–23) values that represent the customer's
         * typical transaction window. Used to detect off-hours anomalies.
         */
        private List<Integer> typicalTransactionHours;
    }
}
