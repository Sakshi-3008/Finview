package com.intentsecurity.model;

/**
 * Ground-truth outcome label for a completed Intent Security Assessment.
 *
 * <p>Outcome labels are submitted by banks after the payment has been processed
 * and any fraud complaints investigated.  They are stored exclusively for
 * offline model evaluation and retraining — never used as real-time prediction
 * features (data-leakage rule — Section 24 of spec).
 *
 * <p>The label set acknowledges that perfect ground truth is rare in fraud
 * datasets (Section 25).
 */
public enum OutcomeLabel {

    /** Bank / investigation confirmed this was an APP scam. */
    CONFIRMED_SCAM,

    /**
     * Strong indicators of a scam but not formally confirmed by investigation.
     * Useful for training without forcing a hard binary label.
     */
    PROBABLE_SCAM,

    /** Bank / customer confirmed the payment was entirely legitimate. */
    CONFIRMED_LEGITIMATE,

    /**
     * The risk assessment raised an alert but the payment proved legitimate.
     * Critical for measuring false-positive rate and tuning intervention thresholds.
     */
    FALSE_ALERT,

    /**
     * Outcome could not be determined (e.g., customer unresponsive, payment
     * disputed but not yet resolved).  Must not be treated as legitimate.
     */
    UNKNOWN
}
