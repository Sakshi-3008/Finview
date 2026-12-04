package bank_decision_engine_backend.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Persisted FX Quote record.
 * Collection: fx_quotes
 *
 * Stores immutable historical quotes. Clearly separates illustrative/demo rates
 * from live provider rates.
 */
@Document(collection = "fx_quotes")
public class FxQuoteEntity {

    @Id
    private String id;

    @Indexed
    private String bankId;

    @Indexed(unique = true)
    private String quoteId;

    @Indexed
    private String providerReference;

    private String sourceCurrency;
    private String targetCurrency;
    private BigDecimal sourceAmount;
    private BigDecimal estimatedRecipientAmount;

    private BigDecimal exchangeRate;
    private BigDecimal fee;
    private String feeCurrency;

    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

    /** Mode: EXTERNAL_SANDBOX or MOCK_SIMULATION */
    @Indexed
    private String providerMode;

    /** Status: ACTIVE, EXPIRED, CONSUMED */
    private String quoteStatus;

    /** True if this is an illustrative simulated rate, false if live sandbox quote */
    private boolean demoData;

    private String providerName;

    public FxQuoteEntity() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBankId() { return bankId; }
    public void setBankId(String bankId) { this.bankId = bankId; }

    public String getQuoteId() { return quoteId; }
    public void setQuoteId(String quoteId) { this.quoteId = quoteId; }

    public String getProviderReference() { return providerReference; }
    public void setProviderReference(String providerReference) { this.providerReference = providerReference; }

    public String getSourceCurrency() { return sourceCurrency; }
    public void setSourceCurrency(String sourceCurrency) { this.sourceCurrency = sourceCurrency; }

    public String getTargetCurrency() { return targetCurrency; }
    public void setTargetCurrency(String targetCurrency) { this.targetCurrency = targetCurrency; }

    public BigDecimal getSourceAmount() { return sourceAmount; }
    public void setSourceAmount(BigDecimal sourceAmount) { this.sourceAmount = sourceAmount; }

    public BigDecimal getEstimatedRecipientAmount() { return estimatedRecipientAmount; }
    public void setEstimatedRecipientAmount(BigDecimal estimatedRecipientAmount) { this.estimatedRecipientAmount = estimatedRecipientAmount; }

    public BigDecimal getExchangeRate() { return exchangeRate; }
    public void setExchangeRate(BigDecimal exchangeRate) { this.exchangeRate = exchangeRate; }

    public BigDecimal getFee() { return fee; }
    public void setFee(BigDecimal fee) { this.fee = fee; }

    public String getFeeCurrency() { return feeCurrency; }
    public void setFeeCurrency(String feeCurrency) { this.feeCurrency = feeCurrency; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }

    public String getProviderMode() { return providerMode; }
    public void setProviderMode(String providerMode) { this.providerMode = providerMode; }

    public String getQuoteStatus() { return quoteStatus; }
    public void setQuoteStatus(String quoteStatus) { this.quoteStatus = quoteStatus; }

    public boolean isDemoData() { return demoData; }
    public void setDemoData(boolean demoData) { this.demoData = demoData; }

    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
}
