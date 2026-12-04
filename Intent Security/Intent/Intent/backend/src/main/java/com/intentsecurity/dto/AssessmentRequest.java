package com.intentsecurity.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Validated request body for {@code POST /api/v1/intent/assess}.
 *
 * <h2>Privacy constraint</h2>
 * This DTO contains ONLY pseudonymous IDs and non-secret financial metadata.
 * Authentication secrets (PINs, OTPs, CVVs, raw keystrokes) MUST NEVER appear here.
 *
 * <h2>Validation strategy</h2>
 * Jakarta Bean Validation annotations enforce all field-level constraints.
 * The {@link com.intentsecurity.exception.GlobalExceptionHandler} translates
 * {@code MethodArgumentNotValidException} into structured 400 responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentRequest {

    // =======================================================================
    //  Transaction fields (required)
    // =======================================================================

    /** Bank-assigned, globally unique transaction identifier. */
    @NotBlank(message = "transactionId is required")
    private String transactionId;

    /** Pseudonymous bank customer identifier. */
    @NotBlank(message = "customerId is required")
    private String customerId;

    /** Bank-assigned pseudonymous beneficiary/payee identifier. */
    @NotBlank(message = "beneficiaryId is required")
    private String beneficiaryId;

    /** Payment amount — must be a positive finite number. */
    @NotNull(message = "amount is required")
    @Positive(message = "amount must be a positive number")
    private Double amount;

    /** ISO 4217 currency code (e.g., "INR", "GBP"). */
    @NotBlank(message = "currency is required")
    private String currency;

    /**
     * Customer's available balance at the moment the payment was initiated.
     * Used to compute balanceTransferRatio.  Must be positive if supplied.
     */
    @DecimalMin(value = "0.0", message = "availableBalance must be non-negative")
    private Double availableBalance;

    /**
     * ISO-8601 timestamp string of when the bank received the payment initiation.
     * Parsed by the service layer using {@code Instant.parse()}.
     */
    @NotBlank(message = "timestamp is required")
    private String timestamp;

    // =======================================================================
    //  Behavioural metadata (optional — null = not captured)
    // =======================================================================

    /**
     * Optional behavioural signals from the payment session.
     * Validated with {@code @Valid} to cascade bean validation on nested fields.
     */
    @Valid
    private BehaviourMetadata behaviour;

    // =======================================================================
    //  Manipulation context indicators (optional)
    // =======================================================================

    /**
     * Optional explicit manipulation-context flags submitted by the bank channel.
     */
    @Valid
    private ContextIndicators context;
}
