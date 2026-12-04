package com.intentsecurity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for {@code POST /api/v1/intent/{assessmentId}/outcome}.
 *
 * <p>Records the confirmed ground-truth outcome of a payment after the
 * fact — used for offline ML model retraining and accuracy measurement.
 *
 * <h2>Allowed label values (per OutcomeLabel enum)</h2>
 * <ul>
 *   <li>{@code CONFIRMED_SCAM} — customer confirmed they were defrauded</li>
 *   <li>{@code LEGITIMATE_CUSTOMER_CONFIRMED} — customer confirmed legitimate intent</li>
 *   <li>{@code BANK_BLOCKED_SUSPECTED} — bank blocked on suspicion; outcome unconfirmed</li>
 *   <li>{@code FALSE_POSITIVE} — payment was legitimate; system incorrectly flagged it</li>
 *   <li>{@code UNKNOWN} — outcome could not be determined</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutcomeRequest {

    /**
     * Ground-truth outcome label.
     * Must match one of the {@link com.intentsecurity.model.OutcomeLabel} enum names.
     */
    @NotBlank(message = "outcomeLabel is required")
    private String outcomeLabel;

    /**
     * Optional free-text notes from the bank or fraud analyst.
     * Must not contain any authentication secrets.
     */
    private String notes;

    /**
     * Optional source of this outcome record
     * (e.g., "CUSTOMER_REPORT", "BANK_INVESTIGATION", "FRAUD_TEAM").
     */
    private String source;
}
