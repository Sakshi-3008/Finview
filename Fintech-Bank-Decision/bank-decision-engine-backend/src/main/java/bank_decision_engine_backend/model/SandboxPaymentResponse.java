package bank_decision_engine_backend.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response returned by the sandbox payment submission and status-transition endpoints.
 *
 * <p>The {@code sandboxLabel} and {@code sandboxProvider} fields are always present
 * to make it unambiguous to UI consumers that this is a simulated payment.
 *
 * <p><strong>SANDBOX ONLY — no real money is transferred and no real bank account is credited.</strong>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SandboxPaymentResponse(

        /** Unique payment reference with "SBX-" prefix. */
        String paymentReference,

        /**
         * Current status. Values: PROCESSING | SANDBOX_COMPLETED | SANDBOX_FAILED.
         * "SANDBOX_COMPLETED" means the mock provider acknowledged a simulated settlement —
         * it does NOT mean a real recipient bank account has been credited.
         */
        String status,

        /** Always populated. Clearly states this is a simulation. */
        String sandboxLabel,

        /** Provider implementation label (e.g. "SANDBOX / SIMULATION — Mock Provider"). */
        String sandboxProvider,

        /** Source amount in INR. */
        BigDecimal amountInr,

        String fromCurrency,

        /** Illustrative USD recipient amount. Labelled as estimated/demo data. */
        BigDecimal recipientAmountUsd,

        String toCurrency,

        /** Illustrative FX rate used for this simulation. */
        BigDecimal fxRate,

        BigDecimal transferFee,
        BigDecimal intermediaryFee,

        String routeId,
        String routeName,
        String routePath,
        String settlement,

        String sourceBank,
        String destinationBank,
        String paymentPurpose,

        /** UTC timestamp of initial submission. */
        LocalDateTime submittedAt,

        /** Ordered list of status events for this payment's lifecycle. */
        List<StatusEvent> statusHistory,

        /** Latest provider message describing the current status. */
        String providerMessage,

        // ── Sender Details (Demo / Simulation) ──────────────────────────────
        String senderName,
        String senderKycStatus,
        String senderAccountRef,

        // ── Recipient Details (Masked / Safe metadata) ──────────────────────
        String recipientName,
        String recipientType,
        String recipientBankName,
        String maskedAccountNumber,
        String maskedRoutingNumber,
        String recipientAddress,
        String payoutMethod,
        String recipientReference

) {
    /** Backward compatible 21-argument constructor */
    public SandboxPaymentResponse(
            String paymentReference,
            String status,
            String sandboxLabel,
            String sandboxProvider,
            BigDecimal amountInr,
            String fromCurrency,
            BigDecimal recipientAmountUsd,
            String toCurrency,
            BigDecimal fxRate,
            BigDecimal transferFee,
            BigDecimal intermediaryFee,
            String routeId,
            String routeName,
            String routePath,
            String settlement,
            String sourceBank,
            String destinationBank,
            String paymentPurpose,
            LocalDateTime submittedAt,
            List<StatusEvent> statusHistory,
            String providerMessage
    ) {
        this(
                paymentReference, status, sandboxLabel, sandboxProvider,
                amountInr, fromCurrency, recipientAmountUsd, toCurrency,
                fxRate, transferFee, intermediaryFee,
                routeId, routeName, routePath, settlement,
                sourceBank, destinationBank, paymentPurpose,
                submittedAt, statusHistory, providerMessage,
                null, null, null, null, null, null, null, null, null, null, null
        );
    }

    /**
     * A single entry in the payment's status history timeline.
     */
    public record StatusEvent(
            String status,
            LocalDateTime timestamp,
            String message
    ) {}
}
