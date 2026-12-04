package bank_decision_engine_backend.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Local mock implementation of {@link SandboxPaymentProvider}.
 *
 * SANDBOX / SIMULATION ONLY — no real money is transferred,
 * no external API is called, and no real bank account is credited.
 */
@Service
public class MockSandboxPaymentProvider implements SandboxPaymentProvider {

    private static final String MODE = "MOCK_SIMULATION";
    private static final String PROVIDER_ID = "MOCK_SIMULATOR";
    private static final String LABEL = "SANDBOX / SIMULATION — Mock Provider (No real money transferred)";
    private static final String INITIAL_STATUS = "PROCESSING";

    private final Map<String, String> statusStore = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> timestampStore = new ConcurrentHashMap<>();

    @Override
    public String getProviderMode() {
        return MODE;
    }

    @Override
    public String getProviderId() {
        return PROVIDER_ID;
    }

    @Override
    public String providerLabel() {
        return LABEL;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public String getMissingPrerequisitesMessage() {
        return "Operating in Mock Simulation mode. To connect to Wise Sandbox, set WISE_SANDBOX_API_KEY and WISE_PROFILE_ID in environment.";
    }

    @Override
    public ProviderQuoteResult getQuote(String fromCcy, String toCcy, BigDecimal amount) {
        String quoteId = "Q-MOCK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        BigDecimal illustrativeRate = new BigDecimal("83.10");
        BigDecimal fee = new BigDecimal("450.00"); // 450 INR illustrative fee

        BigDecimal net = amount.subtract(fee);
        if (net.compareTo(BigDecimal.ZERO) < 0) net = BigDecimal.ZERO;
        BigDecimal recipientAmt = net.divide(illustrativeRate, 2, RoundingMode.HALF_UP);

        return new ProviderQuoteResult(
                quoteId,
                quoteId,
                illustrativeRate,
                fee,
                fromCcy,
                recipientAmt,
                LocalDateTime.now().plusMinutes(30),
                false,
                MODE,
                "[DEMO/MOCK] Illustrative benchmark quote. Not a live market rate."
        );
    }

    @Override
    public SandboxSubmitResult submit(
            String reference,
            BigDecimal amount,
            String fromCcy,
            String toCcy,
            BigDecimal fxRate,
            String routeId,
            Map<String, String> beneficiaryDetails
    ) {
        statusStore.put(reference, INITIAL_STATUS);
        timestampStore.put(reference, LocalDateTime.now());

        return new SandboxSubmitResult(
                INITIAL_STATUS,
                reference,
                "[SANDBOX/MOCK] Payment instruction accepted by local simulation provider. Route: "
                        + routeId + ". Principal: " + amount + " " + fromCcy
                        + " → illustrative rate " + (fxRate != null ? fxRate : "83.10")
                        + ". This is an educational demonstration — no real funds have been debited.",
                LABEL,
                MODE,
                LocalDateTime.now()
        );
    }

    @Override
    public ProviderStatusResult getPaymentStatus(String providerReference) {
        String st = statusStore.getOrDefault(providerReference, INITIAL_STATUS);
        LocalDateTime ts = timestampStore.getOrDefault(providerReference, LocalDateTime.now());
        boolean terminal = "SANDBOX_COMPLETED".equalsIgnoreCase(st) || "SANDBOX_FAILED".equalsIgnoreCase(st);
        return new ProviderStatusResult(st, providerReference, "Simulated status: " + st, ts, terminal);
    }

    @Override
    public SandboxSubmitResult simulateTransition(String reference, String targetStatus) {
        if (!"SANDBOX_COMPLETED".equalsIgnoreCase(targetStatus)
                && !"SANDBOX_FAILED".equalsIgnoreCase(targetStatus)
                && !"SETTLED".equalsIgnoreCase(targetStatus)) {
            throw new IllegalArgumentException(
                    "Unrecognised sandbox target status: '" + targetStatus
                            + "'. Allowed values: SANDBOX_COMPLETED, SANDBOX_FAILED");
        }

        String normalised = targetStatus.toUpperCase();
        if ("SETTLED".equals(normalised)) normalised = "SANDBOX_COMPLETED";

        statusStore.put(reference, normalised);
        timestampStore.put(reference, LocalDateTime.now());

        String message = "SANDBOX_COMPLETED".equals(normalised)
                ? "[SANDBOX] Simulated settlement complete. The illustrative USD credit to the recipient account is a demo event — no real bank account has been credited."
                : "[SANDBOX] Simulated payment failure. No real debit has occurred. This is a demo failure scenario.";

        return new SandboxSubmitResult(normalised, reference, message, LABEL, MODE, LocalDateTime.now());
    }

    public String getCurrentStatus(String reference) {
        return statusStore.get(reference);
    }
}
