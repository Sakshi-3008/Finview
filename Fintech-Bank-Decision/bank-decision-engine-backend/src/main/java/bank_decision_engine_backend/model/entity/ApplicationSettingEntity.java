package bank_decision_engine_backend.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Non-secret application and routing configuration.
 * Collection: application_settings
 *
 * Stores active mode, profile, corridors, FX settings, route preferences, security flags, notifications, and non-sensitive risk thresholds.
 * PROVIDER SECRETS ARE NEVER STORED HERE (must come from environment variables).
 */
@Document(collection = "application_settings")
public class ApplicationSettingEntity {

    @Id
    private String id;

    @Indexed(unique = true)
    private String settingKey = "DEFAULT_SYSTEM_CONFIG";

    /** Mode: EXTERNAL_SANDBOX or MOCK_SIMULATION */
    private String activeProviderMode = "MOCK_SIMULATION";

    private String providerName = "Local Mock Simulation Provider";
    private String sandboxLabel = "DEMO MODE — No real funds transferred";

    private List<String> supportedCorridors = List.of("India-to-USA (INR → USD)");
    private List<String> supportedCurrencies = List.of("INR", "USD");

    private BigDecimal maxSingleTransactionInr = new BigDecimal("5000000");
    private BigDecimal autoReviewThresholdInr = new BigDecimal("1000000");

    private boolean enableGreedyRoutingOptimization = true;
    private boolean strictRiskGateEnabled = true;

    private LocalDateTime updatedAt = LocalDateTime.now();

    // ── A. Profile Settings ──────────────────────────────────────────────────
    private String userName = "Treasury Operations Desk";
    private String userEmail = "treasury-desk@fintech-bank.demo";
    private String accountInformation = "Corporate Current A/C ••••4321 (Primary Clearing)";
    private String organizationName = "Acme Corp India Private Limited";

    // ── B. General Preferences ───────────────────────────────────────────────
    private String preferredCurrency = "USD";
    private String language = "en";
    private String dateFormat = "DD/MM/YYYY";
    private String timeZone = "Asia/Kolkata";

    // ── C. Payment Corridor Settings ─────────────────────────────────────────
    private String sourceCountry = "India";
    private String destinationCountry = "USA";
    private String sourceCurrency = "INR";
    private String destinationCurrency = "USD";
    private boolean corridorEnabled = true;

    // ── D. FX Configuration ──────────────────────────────────────────────────
    private String fxRateSource = "Simulated Interbank Benchmark (Mock FX Engine)";
    private int quoteValidityMinutes = 20;
    private String currencyPair = "INR/USD";
    private LocalDateTime fxLastUpdated = LocalDateTime.now();
    private boolean liveFx = false; // demo FX data clearly distinguished from verified external quote

    // ── E. Payment Route Preferences ─────────────────────────────────────────
    private String optimizationCriteria = "COST_AND_SPEED"; // COST, SPEED, BALANCED
    private String costPriority = "HIGH";
    private String settlementSpeedPriority = "MEDIUM";
    private boolean routeAvailabilityRequired = true;

    // ── F. Security and Privacy ──────────────────────────────────────────────
    private boolean maskSensitiveInfo = true;
    private boolean secureCredentialHandling = true;
    private boolean mfaEnabled = true;
    private int sessionTimeoutMinutes = 15;

    // ── G. Notifications ─────────────────────────────────────────────────────
    private boolean notifyOnPaymentInitiated = true;
    private boolean notifyOnPaymentCompleted = true;
    private boolean notifyOnPaymentFailed = true;
    private boolean notifyOnRiskReview = true;

    public ApplicationSettingEntity() {}

    // ── Getters and Setters ───────────────────────────────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSettingKey() { return settingKey; }
    public void setSettingKey(String settingKey) { this.settingKey = settingKey; }

    public String getActiveProviderMode() { return activeProviderMode; }
    public void setActiveProviderMode(String activeProviderMode) { this.activeProviderMode = activeProviderMode; }

    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }

    public String getSandboxLabel() { return sandboxLabel; }
    public void setSandboxLabel(String sandboxLabel) { this.sandboxLabel = sandboxLabel; }

    public List<String> getSupportedCorridors() { return supportedCorridors; }
    public void setSupportedCorridors(List<String> supportedCorridors) { this.supportedCorridors = supportedCorridors; }

    public List<String> getSupportedCurrencies() { return supportedCurrencies; }
    public void setSupportedCurrencies(List<String> supportedCurrencies) { this.supportedCurrencies = supportedCurrencies; }

    public BigDecimal getMaxSingleTransactionInr() { return maxSingleTransactionInr; }
    public void setMaxSingleTransactionInr(BigDecimal maxSingleTransactionInr) { this.maxSingleTransactionInr = maxSingleTransactionInr; }

    public BigDecimal getAutoReviewThresholdInr() { return autoReviewThresholdInr; }
    public void setAutoReviewThresholdInr(BigDecimal autoReviewThresholdInr) { this.autoReviewThresholdInr = autoReviewThresholdInr; }

    public boolean isEnableGreedyRoutingOptimization() { return enableGreedyRoutingOptimization; }
    public void setEnableGreedyRoutingOptimization(boolean enableGreedyRoutingOptimization) { this.enableGreedyRoutingOptimization = enableGreedyRoutingOptimization; }

    public boolean isStrictRiskGateEnabled() { return strictRiskGateEnabled; }
    public void setStrictRiskGateEnabled(boolean strictRiskGateEnabled) { this.strictRiskGateEnabled = strictRiskGateEnabled; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Profile
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getAccountInformation() { return accountInformation; }
    public void setAccountInformation(String accountInformation) { this.accountInformation = accountInformation; }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }

    // General Preferences
    public String getPreferredCurrency() { return preferredCurrency; }
    public void setPreferredCurrency(String preferredCurrency) { this.preferredCurrency = preferredCurrency; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getDateFormat() { return dateFormat; }
    public void setDateFormat(String dateFormat) { this.dateFormat = dateFormat; }

    public String getTimeZone() { return timeZone; }
    public void setTimeZone(String timeZone) { this.timeZone = timeZone; }

    // Corridor
    public String getSourceCountry() { return sourceCountry; }
    public void setSourceCountry(String sourceCountry) { this.sourceCountry = sourceCountry; }

    public String getDestinationCountry() { return destinationCountry; }
    public void setDestinationCountry(String destinationCountry) { this.destinationCountry = destinationCountry; }

    public String getSourceCurrency() { return sourceCurrency; }
    public void setSourceCurrency(String sourceCurrency) { this.sourceCurrency = sourceCurrency; }

    public String getDestinationCurrency() { return destinationCurrency; }
    public void setDestinationCurrency(String destinationCurrency) { this.destinationCurrency = destinationCurrency; }

    public boolean isCorridorEnabled() { return corridorEnabled; }
    public void setCorridorEnabled(boolean corridorEnabled) { this.corridorEnabled = corridorEnabled; }

    // FX
    public String getFxRateSource() { return fxRateSource; }
    public void setFxRateSource(String fxRateSource) { this.fxRateSource = fxRateSource; }

    public int getQuoteValidityMinutes() { return quoteValidityMinutes; }
    public void setQuoteValidityMinutes(int quoteValidityMinutes) { this.quoteValidityMinutes = quoteValidityMinutes; }

    public String getCurrencyPair() { return currencyPair; }
    public void setCurrencyPair(String currencyPair) { this.currencyPair = currencyPair; }

    public LocalDateTime getFxLastUpdated() { return fxLastUpdated; }
    public void setFxLastUpdated(LocalDateTime fxLastUpdated) { this.fxLastUpdated = fxLastUpdated; }

    public boolean isLiveFx() { return liveFx; }
    public void setLiveFx(boolean liveFx) { this.liveFx = liveFx; }

    // Route Preferences
    public String getOptimizationCriteria() { return optimizationCriteria; }
    public void setOptimizationCriteria(String optimizationCriteria) { this.optimizationCriteria = optimizationCriteria; }

    public String getCostPriority() { return costPriority; }
    public void setCostPriority(String costPriority) { this.costPriority = costPriority; }

    public String getSettlementSpeedPriority() { return settlementSpeedPriority; }
    public void setSettlementSpeedPriority(String settlementSpeedPriority) { this.settlementSpeedPriority = settlementSpeedPriority; }

    public boolean isRouteAvailabilityRequired() { return routeAvailabilityRequired; }
    public void setRouteAvailabilityRequired(boolean routeAvailabilityRequired) { this.routeAvailabilityRequired = routeAvailabilityRequired; }

    // Security
    public boolean isMaskSensitiveInfo() { return maskSensitiveInfo; }
    public void setMaskSensitiveInfo(boolean maskSensitiveInfo) { this.maskSensitiveInfo = maskSensitiveInfo; }

    public boolean isSecureCredentialHandling() { return secureCredentialHandling; }
    public void setSecureCredentialHandling(boolean secureCredentialHandling) { this.secureCredentialHandling = secureCredentialHandling; }

    public boolean isMfaEnabled() { return mfaEnabled; }
    public void setMfaEnabled(boolean mfaEnabled) { this.mfaEnabled = mfaEnabled; }

    public int getSessionTimeoutMinutes() { return sessionTimeoutMinutes; }
    public void setSessionTimeoutMinutes(int sessionTimeoutMinutes) { this.sessionTimeoutMinutes = sessionTimeoutMinutes; }

    // Notifications
    public boolean isNotifyOnPaymentInitiated() { return notifyOnPaymentInitiated; }
    public void setNotifyOnPaymentInitiated(boolean notifyOnPaymentInitiated) { this.notifyOnPaymentInitiated = notifyOnPaymentInitiated; }

    public boolean isNotifyOnPaymentCompleted() { return notifyOnPaymentCompleted; }
    public void setNotifyOnPaymentCompleted(boolean notifyOnPaymentCompleted) { this.notifyOnPaymentCompleted = notifyOnPaymentCompleted; }

    public boolean isNotifyOnPaymentFailed() { return notifyOnPaymentFailed; }
    public void setNotifyOnPaymentFailed(boolean notifyOnPaymentFailed) { this.notifyOnPaymentFailed = notifyOnPaymentFailed; }

    public boolean isNotifyOnRiskReview() { return notifyOnRiskReview; }
    public void setNotifyOnRiskReview(boolean notifyOnRiskReview) { this.notifyOnRiskReview = notifyOnRiskReview; }
}
