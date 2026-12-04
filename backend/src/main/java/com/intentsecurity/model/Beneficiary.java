package com.intentsecurity.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Represents an observed payment destination (beneficiary / payee account).
 *
 * <p>Aggregate statistics are refreshed asynchronously by the baseline service
 * and are never computed in-line during the pre-payment assessment request to
 * avoid data-leakage from future events.
 *
 * Collection: beneficiaries
 */
@Document(collection = "beneficiaries")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Beneficiary {

    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    /**
     * Bank-assigned beneficiary / account identifier.
     * Indexed uniquely; used as the join key in assessment feature derivation.
     */
    @Indexed(unique = true)
    private String beneficiaryId;

    /**
     * Age of the beneficiary account in whole days.
     * Low values (e.g., < 30 days) are a risk signal.
     */
    private Integer accountAgeDays;

    /**
     * Aggregate network/velocity statistics for this beneficiary account.
     * Populated by the background baseline refresh job; nullable until populated.
     */
    private AggregateStatistics aggregateStatistics;

    /**
     * Flag indicating that this account has been linked to a known mule
     * network through prior confirmed-scam outcomes or intelligence feeds.
     * Treated as strong risk evidence, not automatic fraud proof.
     */
    private Boolean isKnownMule;

    /**
     * Pre-computed beneficiary risk score (0.0–1.0).
     * Derived from aggregateStatistics + network intelligence.
     */
    private Double riskScore;

    /** Timestamp of the last aggregate-statistics update. */
    private Instant updatedAt;

    // -----------------------------------------------------------------------
    //  Embedded value object
    // -----------------------------------------------------------------------

    /**
     * Aggregate network/velocity statistics for a beneficiary account derived
     * from all observed historical transactions leading to this beneficiary.
     *
     * <p>These metrics are used to compute:
     * <ul>
     *   <li>{@code beneficiaryUniqueSenders} — fan-in count</li>
     *   <li>{@code beneficiaryNewSenderRatio} — proportion of first-time senders</li>
     *   <li>{@code beneficiaryIncomingVelocity} — incoming fund velocity</li>
     *   <li>{@code beneficiaryOutgoingVelocity} — rapid onward movement indicator</li>
     * </ul>
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AggregateStatistics {

        /**
         * Total number of distinct senders observed sending funds to this
         * beneficiary.  High values are not inherently suspicious but provide
         * context for {@code newSenderRatio}.
         */
        private Integer uniqueSenderCount;

        /**
         * Proportion (0.0–1.0) of senders making their first-ever payment to
         * this beneficiary.  A high value (e.g., > 0.8) in combination with
         * other signals is a mule-account indicator.
         */
        private Double newSenderRatio;

        /**
         * Incoming transaction velocity over the past 24 hours (count of
         * transactions received).  Spike detection is handled during feature
         * engineering.
         */
        private Double incomingVelocity24h;

        /**
         * Outgoing transaction velocity over the past 24 hours (count of
         * transactions sent onward).  High outgoing velocity relative to
         * incoming is a rapid-onward-movement / fan-out red flag.
         */
        private Double outgoingVelocity24h;
    }
}
