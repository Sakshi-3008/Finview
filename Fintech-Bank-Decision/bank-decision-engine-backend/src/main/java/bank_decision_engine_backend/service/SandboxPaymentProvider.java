package bank_decision_engine_backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Provider abstraction for cross-border payment submission and quote management.
 *
 * Implemented by:
 * - {@link WiseSandboxPaymentProvider} (Real External Sandbox integration via Wise API)
 * - {@link MockSandboxPaymentProvider} (Educational simulation fallback)
 *
 * SANDBOX ONLY — no real money is transferred.
 */
public interface SandboxPaymentProvider {

    /**
     * Mode identifier: "EXTERNAL_SANDBOX" or "MOCK_SIMULATION".
     */
    String getProviderMode();

    /**
     * Unique provider identifier (e.g., "WISE_SANDBOX", "MOCK_SIMULATOR").
     */
    String getProviderId();

    /**
     * Display label surfaced in UI, ensuring simulation awareness.
     */
    String providerLabel();

    /**
     * Whether the provider has complete credentials and is currently reachable.
     */
    boolean isAvailable();

    /**
     * Missing prerequisites checklist/explanation if unavailable.
     */
    String getMissingPrerequisitesMessage();

    /**
     * Retrieves an FX quote from the provider (or illustrative in mock mode).
     */
    ProviderQuoteResult getQuote(String fromCcy, String toCcy, BigDecimal amount);

    /**
     * Submit a sandbox payment instruction.
     */
    SandboxSubmitResult submit(
            String reference,
            BigDecimal amount,
            String fromCcy,
            String toCcy,
            BigDecimal fxRate,
            String routeId,
            Map<String, String> beneficiaryDetails
    );

    /**
     * Look up payment status from the provider.
     */
    ProviderStatusResult getPaymentStatus(String providerReference);

    /**
     * Simulate a status transition (for mock or demo advancement).
     */
    SandboxSubmitResult simulateTransition(String reference, String targetStatus);

    // ─── Result DTOs ──────────────────────────────────────────────────────────

    record ProviderQuoteResult(
            String quoteId,
            String providerRef,
            BigDecimal exchangeRate,
            BigDecimal fee,
            String feeCurrency,
            BigDecimal estimatedRecipientAmount,
            LocalDateTime expiresAt,
            boolean isLiveSandbox,
            String providerMode,
            String notes
    ) {}

    record SandboxSubmitResult(
            String status,
            String providerRef,
            String message,
            String sandboxLabel,
            String providerMode,
            LocalDateTime timestamp
    ) {}

    record ProviderStatusResult(
            String status,
            String providerRef,
            String statusDescription,
            LocalDateTime lastUpdated,
            boolean isTerminal
    ) {}
}
