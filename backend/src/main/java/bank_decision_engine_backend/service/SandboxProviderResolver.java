package bank_decision_engine_backend.service;

import bank_decision_engine_backend.model.entity.ApplicationSettingEntity;
import bank_decision_engine_backend.repository.ApplicationSettingRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Resolves whether to use {@link WiseSandboxPaymentProvider} (EXTERNAL_SANDBOX)
 * or {@link MockSandboxPaymentProvider} (MOCK_SIMULATION) based on configuration and availability.
 *
 * Marks as @Primary so any injection of {@link SandboxPaymentProvider} automatically
 * gets the safely resolved adapter.
 */
@Service
@Primary
public class SandboxProviderResolver implements SandboxPaymentProvider {

    private final WiseSandboxPaymentProvider wiseProvider;
    private final MockSandboxPaymentProvider mockProvider;
    private final ApplicationSettingRepository settingRepository;

    public SandboxProviderResolver(
            WiseSandboxPaymentProvider wiseProvider,
            MockSandboxPaymentProvider mockProvider,
            ApplicationSettingRepository settingRepository
    ) {
        this.wiseProvider = wiseProvider;
        this.mockProvider = mockProvider;
        this.settingRepository = settingRepository;
    }

    /**
     * Returns the active provider bean based on environment credentials and configuration.
     */
    public SandboxPaymentProvider getActiveProvider() {
        // If wiseProvider is available (has credentials) and not explicitly disabled, use it
        if (wiseProvider.isAvailable()) {
            return wiseProvider;
        }
        return mockProvider;
    }

    @Override
    public String getProviderMode() {
        return getActiveProvider().getProviderMode();
    }

    @Override
    public String getProviderId() {
        return getActiveProvider().getProviderId();
    }

    @Override
    public String providerLabel() {
        return getActiveProvider().providerLabel();
    }

    @Override
    public boolean isAvailable() {
        return getActiveProvider().isAvailable();
    }

    @Override
    public String getMissingPrerequisitesMessage() {
        return getActiveProvider().getMissingPrerequisitesMessage();
    }

    @Override
    public ProviderQuoteResult getQuote(String fromCcy, String toCcy, BigDecimal amount) {
        if (wiseProvider.isAvailable()) {
            try {
                return wiseProvider.getQuote(fromCcy, toCcy, amount);
            } catch (Exception e) {
                System.err.println("[FinDecision] Wise Sandbox quote call failed, falling back to mock quote: " + e.getMessage());
                return mockProvider.getQuote(fromCcy, toCcy, amount);
            }
        }
        return mockProvider.getQuote(fromCcy, toCcy, amount);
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
        return getActiveProvider().submit(reference, amount, fromCcy, toCcy, fxRate, routeId, beneficiaryDetails);
    }

    @Override
    public ProviderStatusResult getPaymentStatus(String providerReference) {
        return getActiveProvider().getPaymentStatus(providerReference);
    }

    @Override
    public SandboxSubmitResult simulateTransition(String reference, String targetStatus) {
        return getActiveProvider().simulateTransition(reference, targetStatus);
    }

    /**
     * Diagnostics information for Settings and UI dashboard.
     */
    public Map<String, Object> getProviderDiagnostics() {
        Map<String, Object> diag = new HashMap<>();
        boolean wiseAvailable = wiseProvider.isAvailable();
        String activeMode = wiseAvailable ? "EXTERNAL_SANDBOX" : "MOCK_SIMULATION";

        diag.put("activeMode", activeMode);
        diag.put("activeProviderName", wiseAvailable ? "Wise Sandbox (Official External Sandbox)" : "Local Mock Simulation Provider");
        diag.put("isLiveExternalSandbox", wiseAvailable);
        diag.put("sandboxLabel", providerLabel());
        diag.put("wiseBaseUrl", wiseProvider.getBaseUrl());
        diag.put("wiseMaskedKey", wiseProvider.getMaskedApiKey());
        diag.put("missingPrerequisites", wiseProvider.getMissingPrerequisitesMessage());

        diag.put("corridor", "India-to-USA (INR → USD)");
        diag.put("corridorNotes", "Under RBI FEMA / LRS rules, outward remittances from India require AD-I banking clearance, Form A2, and PAN validation.");

        return diag;
    }
}
