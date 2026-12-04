package com.intentsecurity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for the {@code POST /api/v1/intent/{assessmentId}/response}
 * endpoint.
 *
 * <p>The customer's response to a targeted intervention question.
 *
 * <h2>Answer semantics</h2>
 * <ul>
 *   <li>A {@code "YES"} response means the customer confirmed the contextual
 *       scenario described by the intervention question.  It is <strong>new
 *       evidence</strong> — not proof of fraud.</li>
 *   <li>A {@code "NO"} response similarly is evidence — not proof of
 *       legitimacy.  Risk may still increase or decrease based on the full
 *       updated evidence set.</li>
 * </ul>
 *
 * <p>Privacy constraint: this DTO must never carry authentication secrets
 * (OTPs, PINs, passwords).  Only the binary YES/NO answer to the presented
 * question is accepted.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterventionResponseRequest {

    /**
     * The intervention code that was presented to the customer.
     * Must match the {@code intervention.code} stored in the Assessment document.
     * Validated by the update service to prevent stale/mismatched responses.
     *
     * <p>Example: {@code "EXTERNAL_INSTRUCTION_CHECK"}
     */
    @NotBlank(message = "interventionCode is required")
    private String interventionCode;

    /**
     * The customer's answer to the intervention question.
     * Must be exactly {@code "YES"} or {@code "NO"} (case-insensitive in the
     * service layer; stored normalised to uppercase).
     */
    @NotBlank(message = "answer is required")
    @Pattern(
        regexp = "(?i)^(YES|NO)$",
        message = "answer must be YES or NO"
    )
    private String answer;

    /**
     * Optional free-text customer remarks captured alongside the YES/NO answer.
     *
     * <p>Examples: "Someone from my bank called me",
     * "My son asked me to send money urgently."
     *
     * <p>This field is stored verbatim in the audit trail and surfaced to human
     * reviewers.  It is <strong>NEVER</strong> parsed or used to change the risk
     * score programmatically, and must not contain any authentication secret
     * (PIN, OTP, CVV, password).
     */
    private String additionalDetails;
}
