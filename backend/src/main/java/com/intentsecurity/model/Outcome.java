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
 * Ground-truth outcome feedback record submitted by the bank after a payment
 * has been processed and any investigation completed.
 *
 * <p>
 * Outcome documents are the data source for offline model evaluation and
 * calibration. They MUST NOT be fed back into the live ML model automatically.
 *
 * <p>
 * Data-leakage rule: outcome labels are never used as features in pre-payment
 * risk predictions (Section 24 of spec).
 *
 * Collection: outcomes
 */
@Document(collection = "outcomes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Outcome {

    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    /** Unique outcome record identifier (e.g., "OUT-A1B2C3D4E5F6"). */
    @Indexed(unique = true)
    private String outcomeId;

    /**
     * Reference to the parent Assessment document.
     * Indexed for join-free look-ups from the assessment detail view.
     */
    @Indexed
    private String assessmentId;

    /**
     * Reference to the original bank transaction.
     * Indexed to support transaction-level evaluation queries.
     */
    @Indexed
    private String transactionId;

    /**
     * Pseudonymous customer identifier from the parent assessment.
     * Stored here for denormalised audit queries without needing a join.
     */
    @Indexed
    private String customerId;

    /**
     * Ground-truth outcome label for this assessment.
     * Uses a nuanced label set that avoids forcing ambiguous cases into
     * a hard FRAUD/LEGITIMATE binary (Section 25).
     *
     * <p>
     * Field name is {@code outcomeLabel} to align with the REST request DTO
     * ({@link com.intentsecurity.dto.OutcomeRequest#getOutcomeLabel()}).
     *
     * @see OutcomeLabel
     */
    private OutcomeLabel outcomeLabel;

    /**
     * The {@code initialRisk} integer score (0–100) from the assessment at the
     * time the outcome is recorded. Stored for analytics/calibration so that
     * model accuracy can be computed directly from outcome documents without
     * joining back to assessments.
     */
    private Integer reportedRisk;

    /**
     * Optional free-text notes from the bank's fraud investigation team.
     * May include scam type, victim narrative summary, or case reference.
     * Must not contain PINs, OTPs, or other authentication secrets.
     */
    private String notes;

    /**
     * Source of this outcome record (e.g., "CUSTOMER_REPORT",
     * "BANK_INVESTIGATION", "FRAUD_TEAM", "AUTOMATED").
     * Stored for provenance and data-quality filtering during retraining.
     */
    private String source;

    /** Timestamp when the bank submitted this outcome feedback. */
    private Instant recordedAt;
}
