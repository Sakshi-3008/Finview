package com.intentsecurity.dto;

import com.intentsecurity.exception.SecretPayloadException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Locale;
import java.util.Set;

/**
 * Validated request body for {@code POST /api/v1/intent/evaluate}.
 *
 * <p>This DTO represents a bank's pre-payment intent assessment request.
 * It must contain only pseudonymous identifiers and non-secret financial
 * metadata. All fields align with Section 18 of the specification.
 *
 * <h2>Privacy constraint (Section 29)</h2>
 * This DTO MUST NEVER contain authentication secrets of any kind.
 * {@link #guardAgainstSecrets()} is invoked by the controller before
 * processing to enforce this as a hard API boundary constraint.
 *
 * <h2>Validation strategy</h2>
 * Jakarta Bean Validation enforces all field-level constraints.
 * {@link com.intentsecurity.exception.GlobalExceptionHandler} translates
 * validation failures to structured 400 responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IntentEvaluationRequest {

    // =======================================================================
    //  Zero-secrets enforcement
    // =======================================================================

    /**
     * Keywords whose presence in any free-text field indicates an attempted
     * secret submission. Detection is case-insensitive and exact-substring-match.
     */
    private static final Set<String> SECRET_KEYWORDS = Set.of(
            "otp", "pin", "password", "passwd", "cvv", "cvc",
            "secret", "passphrase", "private_key"
    );

    /**
     * Scans all free-text fields for authentication secret keywords.
     *
     * <p>Called by the controller before delegating to the service layer.
     * Throws {@link SecretPayloadException} on detection; the exception is
     * caught by {@link com.intentsecurity.exception.GlobalExceptionHandler}
     * and returned as HTTP 400.
     *
     * @throws SecretPayloadException if a secret keyword is found in any field
     */
    public void guardAgainstSecrets() {
        String[] freeTextFields = {
            transactionId, customerId, beneficiaryId, currency
        };
        for (String field : freeTextFields) {
            if (field == null) continue;
            String lower = field.toLowerCase(Locale.ROOT);
            for (String keyword : SECRET_KEYWORDS) {
                if (lower.contains(keyword)) {
                    throw new SecretPayloadException(keyword);
                }
            }
        }
    }

    // =======================================================================
    //  Required identifiers
    // =======================================================================

    /**
     * Bank-assigned, globally unique transaction identifier.
     * Must be a pseudonymous reference — never a raw account number.
     */
    @NotBlank(message = "transactionId is required")
    private String transactionId;

    /**
     * Pseudonymous bank customer identifier.
     * Must be an opaque reference — never a name or national ID.
     */
    @NotBlank(message = "customerId is required")
    private String customerId;

    /**
     * Bank-assigned pseudonymous beneficiary/payee identifier.
     */
    @NotBlank(message = "beneficiaryId is required")
    private String beneficiaryId;

    // =======================================================================
    //  Transaction financial fields
    // =======================================================================

    /**
     * Payment amount — must be a strictly positive finite number.
     */
    @NotNull(message = "amount is required")
    @Positive(message = "amount must be a positive number")
    private Double amount;

    /**
     * ISO 4217 currency code (e.g., "INR", "GBP", "USD").
     */
    @NotBlank(message = "currency is required")
    private String currency;

    /**
     * Customer's available balance at payment initiation time.
     * Used to compute the balance-transfer ratio feature.
     * Zero is valid (empty account); null means unknown.
     */
    @DecimalMin(value = "0.0", message = "availableBalance must be non-negative")
    private Double availableBalance;

    /**
     * ISO-8601 timestamp when the bank received the payment initiation.
     * Stored as String to avoid client-side Instant serialisation issues;
     * parsed by the service layer with strict format validation.
     */
    @NotBlank(message = "timestamp is required")
    private String timestamp;

    // =======================================================================
    //  Nested optional signal blocks
    // =======================================================================

    /**
     * Optional behavioural signals from the payment session
     * (keypress dynamics, session duration, paste events).
     * Cascaded validation applied with {@code @Valid}.
     */
    @Valid
    private BehaviourMetadata behaviour;

    /**
     * Optional explicit manipulation-context flags provided by the bank channel.
     * Examples: screen-share detected, call-centre involvement.
     */
    @Valid
    private ContextIndicators context;

    // =======================================================================
    //  Convenience: delegates to the existing AssessmentRequest shape
    // =======================================================================

    /**
     * Converts this spec-aligned request into the existing {@link AssessmentRequest}
     * so the established {@link com.intentsecurity.service.AssessmentOrchestrationService}
     * pipeline can be reused without duplication.
     *
     * @return equivalent {@link AssessmentRequest} for service-layer processing
     */
    public AssessmentRequest toAssessmentRequest() {
        return AssessmentRequest.builder()
                .transactionId(this.transactionId)
                .customerId(this.customerId)
                .beneficiaryId(this.beneficiaryId)
                .amount(this.amount)
                .currency(this.currency)
                .availableBalance(this.availableBalance)
                .timestamp(this.timestamp)
                .behaviour(this.behaviour)
                .context(this.context)
                .build();
    }
}
