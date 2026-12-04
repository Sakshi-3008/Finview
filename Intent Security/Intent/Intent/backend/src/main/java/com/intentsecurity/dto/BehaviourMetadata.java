package com.intentsecurity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Non-secret behavioural metadata observed during this payment session.
 *
 * <p><strong>Privacy invariant:</strong> This DTO MUST NOT carry passwords,
 * PINs, OTPs, CVVs, or raw keystroke sequences.  Only aggregate timing/count
 * metadata that does not reveal authentication secrets is permitted.
 *
 * <p>All fields are nullable; missing behavioural evidence is handled gracefully
 * by the feature extractor (treated as UNAVAILABLE, not zero).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BehaviourMetadata {

    /**
     * Number of elapsed seconds between the customer opening the payment
     * confirmation screen and submitting the final authorisation tap/click.
     *
     * <p>Very short values (< 5 s) may indicate scripted / coached behaviour.
     * Very long values (> 5× the customer's median) may indicate confusion or
     * coercion.  The signal is assessed relative to the customer's personal
     * baseline, never via a universal threshold.
     *
     * <p>Null if the bank did not capture this timing.
     */
    private Double confirmationTimeSeconds;

    /**
     * Total number of times the customer altered the payment amount or
     * beneficiary details during this session before final submission.
     *
     * <p>Multiple corrections can indicate uncertainty/coaching but are also
     * consistent with ordinary typo-fixing.  Treated as supporting evidence only.
     *
     * <p>Null if uncaptured.  Zero and null are semantically distinct:
     * zero means captured and no corrections; null means not measured.
     */
    private Integer correctionCount;

    /**
     * Total duration of the payment session in seconds, from the moment the
     * customer initiated the payment flow to final authorisation.
     *
     * <p>Unusual session lengths (extremely brief or extremely prolonged) are
     * weak indicators when combined with other signals.
     *
     * <p>Null if uncaptured.
     */
    private Double sessionDurationSeconds;
}
