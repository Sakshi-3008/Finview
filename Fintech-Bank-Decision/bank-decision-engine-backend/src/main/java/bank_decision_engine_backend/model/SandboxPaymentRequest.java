package bank_decision_engine_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request body for the sandbox payment submission endpoint.
 * Carries the data that the frontend sends after the user confirms the payment
 * review screen. Values are drawn from the optimization result — the service
 * layer does not recalculate route costs independently.
 *
 * <p><strong>SANDBOX ONLY — no real money is transferred.</strong>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SandboxPaymentRequest(

        /** INR debit amount. Must be positive and ≥ 100. */
        @NotNull(message = "amountInr is required")
        @DecimalMin(value = "100.00", message = "Minimum sandbox transfer is INR 100")
        BigDecimal amountInr,

        /** Illustrative FX rate (INR per USD) from the greedy optimization result. */
        BigDecimal fxRate,

        /** Pre-calculated USD recipient amount from the optimization result. May be null; service will recalculate. */
        BigDecimal recipientAmountUsd,

        /** Transfer/settlement fee in INR (from selected settlement option). */
        BigDecimal transferFee,

        /** Intermediary/correspondent fee in INR (from route). */
        BigDecimal intermediaryFee,

        /** Route ID from the greedy optimization result. Required. */
        @NotNull(message = "routeId is required")
        String routeId,

        /** Route name from the greedy optimization result. Required. */
        @NotNull(message = "routeName is required")
        String routeName,

        /** Route path description (e.g. "Indian Bank → London → New York → US Bank"). */
        String routePath,

        /** Selected settlement option name (e.g. "1 Day SWIFT"). */
        String settlement,

        /** Sending institution name. */
        @NotNull(message = "sourceBank is required")
        String sourceBank,

        /** Receiving institution name. */
        @NotNull(message = "destinationBank is required")
        String destinationBank,

        /** Payment purpose code (e.g. "Commercial Invoice Settlement"). */
        String paymentPurpose,

        /** Optional payment reference (if retrying an existing payment attempt). */
        String paymentReference,

        // ── Sender Details (Demo / Simulation) ──────────────────────────────
        /** Demo sender legal name. */
        String senderName,

        /** Sender demo KYC / verification status (e.g. "VERIFIED_DEMO_KYC"). */
        String senderKycStatus,

        /** Sender payment method reference (e.g. "HDFC Bank ••••4321"). */
        String senderAccountRef,

        // ── US Recipient / Beneficiary Details ──────────────────────────────
        /** Recipient legal name in the USA. Required. */
        String recipientName,

        /** Recipient account classification: INDIVIDUAL or BUSINESS. */
        String recipientType,

        /** Destination bank in the USA (e.g. "JPMorgan Chase Bank, N.A."). Required. */
        String recipientBankName,

        /** US Account Number (4-17 digits, demo only). Required. */
        String recipientAccountNumber,

        /** US 9-digit ABA Routing Transit Number or SWIFT code. Required. */
        String recipientRoutingNumber,

        /** Recipient US domestic physical address. */
        String recipientAddress,

        /** Selected payout mechanism: FEDWIRE, ACH, or SWIFT. */
        String payoutMethod,

        /** Optional deterministic simulation scenario: AUTO_SUCCESS or SIMULATED_FAILURE */
        String mockScenario
) {
    /** Backward compatible 22-argument constructor defaulting mockScenario to AUTO_SUCCESS */
    public SandboxPaymentRequest(
            BigDecimal amountInr,
            BigDecimal fxRate,
            BigDecimal recipientAmountUsd,
            BigDecimal transferFee,
            BigDecimal intermediaryFee,
            String routeId,
            String routeName,
            String routePath,
            String settlement,
            String sourceBank,
            String destinationBank,
            String paymentPurpose,
            String paymentReference,
            String senderName,
            String senderKycStatus,
            String senderAccountRef,
            String recipientName,
            String recipientType,
            String recipientBankName,
            String recipientAccountNumber,
            String recipientRoutingNumber,
            String recipientAddress,
            String payoutMethod
    ) {
        this(
                amountInr, fxRate, recipientAmountUsd, transferFee, intermediaryFee,
                routeId, routeName, routePath, settlement, sourceBank, destinationBank, paymentPurpose, paymentReference,
                senderName, senderKycStatus, senderAccountRef, recipientName, recipientType, recipientBankName,
                recipientAccountNumber, recipientRoutingNumber, recipientAddress, payoutMethod, "AUTO_SUCCESS"
        );
    }

    /** Full constructor with payment reference (13 arguments) — fills default demo recipient & sender data */
    public SandboxPaymentRequest(
            BigDecimal amountInr,
            BigDecimal fxRate,
            BigDecimal recipientAmountUsd,
            BigDecimal transferFee,
            BigDecimal intermediaryFee,
            String routeId,
            String routeName,
            String routePath,
            String settlement,
            String sourceBank,
            String destinationBank,
            String paymentPurpose,
            String paymentReference
    ) {
        this(
                amountInr, fxRate, recipientAmountUsd, transferFee, intermediaryFee,
                routeId, routeName, routePath, settlement, sourceBank, destinationBank, paymentPurpose, paymentReference,
                "Acme Corp India Private Limited",
                "VERIFIED_DEMO_KYC",
                "HDFC Bank ••••4321",
                "TechForward Global LLC",
                "BUSINESS",
                destinationBank != null ? destinationBank : "JPMorgan Chase Bank, N.A.",
                "123456789012",
                "021000021",
                "383 Madison Ave, New York, NY 10017, USA",
                "FEDWIRE",
                "AUTO_SUCCESS"
        );
    }

    /** Backward compatible 12-argument constructor */
    public SandboxPaymentRequest(
            BigDecimal amountInr,
            BigDecimal recipientAmountUsd,
            BigDecimal fxRate,
            BigDecimal transferFee,
            BigDecimal intermediaryFee,
            String routeId,
            String routeName,
            String routePath,
            String settlement,
            String sourceBank,
            String destinationBank,
            String paymentPurpose
    ) {
        this(amountInr, fxRate, recipientAmountUsd, transferFee, intermediaryFee,
             routeId, routeName, routePath, settlement, sourceBank, destinationBank, paymentPurpose, null);
    }
}
