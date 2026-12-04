package bank_decision_engine_backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * MongoDB-persisted transaction record.
 * Collection: finview_transactions
 *
 * Implements full audit persistence for India-to-USA cross-border payments.
 */
@Document(collection = "finview_transactions")
public class TransactionDocument {

    @Id
    private String id;

    @Indexed
    private String bankId;

    @Indexed
    private String transactionId;

    @Indexed
    private String paymentReference;

    @Indexed
    private String providerReference;

    /** Mode: EXTERNAL_SANDBOX or MOCK_SIMULATION */
    @Indexed
    private String environmentMode;

    private String sandboxProvider;
    private String sandboxLabel;

    private String sourceBank;
    private String destinationBank;
    private String sourceCountry;
    private String destinationCountry;
    private BigDecimal amount;
    private String fromCurrency;
    private String toCurrency;
    private Integer settlementDeadlineHours;
    private String priority;

    // Route & Fee Parameters
    private String routeId;
    private String routeName;
    private String routePath;
    private String routeSnapshot;
    private String quoteId;
    private BigDecimal fxRate;
    private BigDecimal fxConversionCost;
    private BigDecimal transferFee;
    private BigDecimal intermediaryFee;
    private BigDecimal effectiveCost;
    private String feeCurrency;
    private Integer estimatedSettlementTime;
    private BigDecimal recipientAmount;
    private BigDecimal confirmedRecipientAmount;
    private BigDecimal exchangeRate;
    private String settlement;
    private String route;
    private String bank;
    private String correspondent;
    private String operationalRisk;
    private String riskDecision;
    private String status;

    private LocalDateTime transactionDate;
    private LocalDateTime createdAt;
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;
    private LocalDateTime settledAt;
    private LocalDateTime failedAt;
    private String failureReason;

    private String notes;
    private String statusHistoryJson;

    // Sender & US Recipient metadata
    private String senderName;
    private String senderKycStatus;
    private String senderAccountRef;
    private String beneficiaryName;
    private String beneficiaryAccountType;
    private String maskedAccountNumber;
    private String maskedRoutingNumber;
    private String recipientBankName;
    private String recipientAddress;
    private String payoutMethod;
    private String recipientReference;

    public TransactionDocument() {}

    public TransactionDocument(TransactionResponse r) {
        this.transactionId             = r.transactionId();
        this.paymentReference          = r.paymentReference() != null ? r.paymentReference() : r.transactionId();
        this.providerReference         = r.providerReference();
        this.environmentMode           = r.environmentMode() != null ? r.environmentMode() : "MOCK_SIMULATION";
        this.sandboxProvider           = r.providerName();
        this.sandboxLabel              = r.sandboxLabel();
        this.sourceBank                = r.sourceBank();
        this.destinationBank           = r.destinationBank();
        this.sourceCountry             = r.sourceCountry();
        this.destinationCountry        = r.destinationCountry();
        this.amount                    = r.amount();
        this.fromCurrency              = r.fromCurrency();
        this.toCurrency                = r.toCurrency();
        this.settlementDeadlineHours   = r.settlementDeadlineHours();
        this.priority                  = r.priority();
        this.routeId                   = r.routeId();
        this.routeName                 = r.routeName();
        this.routePath                 = r.routePath();
        this.fxRate                    = r.fxRate();
        this.fxConversionCost          = r.fxConversionCost();
        this.transferFee               = r.transferFee();
        this.intermediaryFee           = r.intermediaryFee();
        this.effectiveCost             = r.effectiveCost();
        this.feeCurrency               = r.feeCurrency() != null ? r.feeCurrency() : r.fromCurrency();
        this.estimatedSettlementTime   = r.estimatedSettlementTime();
        this.recipientAmount           = r.recipientAmount();
        this.confirmedRecipientAmount  = r.confirmedRecipientAmount();
        this.exchangeRate              = r.exchangeRate();
        this.settlement                = r.settlement();
        this.route                     = r.route();
        this.bank                      = r.bank();
        this.correspondent             = r.correspondent();
        this.operationalRisk           = r.operationalRisk();
        this.riskDecision              = r.operationalRisk();
        this.status                    = r.status();
        this.transactionDate           = r.transactionDate() != null ? r.transactionDate() : LocalDateTime.now();
        this.createdAt                 = this.transactionDate;
        this.submittedAt               = this.transactionDate;
        this.settledAt                 = r.settledAt();
        this.failedAt                  = r.failedAt();
        this.notes                     = r.notes();
        this.senderName                = r.senderName();
        this.senderKycStatus           = r.senderKycStatus();
        this.senderAccountRef          = r.senderAccountRef();
        this.beneficiaryName           = r.recipientName();
        this.beneficiaryAccountType    = r.recipientType();
        this.maskedAccountNumber       = r.maskedAccountNumber();
        this.maskedRoutingNumber       = r.maskedRoutingNumber();
        this.recipientBankName         = r.recipientBankName();
        this.recipientAddress          = r.recipientAddress();
        this.payoutMethod              = r.payoutMethod();
        this.recipientReference        = r.recipientReference();
    }

    /** Convert persisted document back to response DTO */
    public TransactionResponse toResponse() {
        return new TransactionResponse(
                transactionId,
                sourceBank != null ? sourceBank : bank,
                destinationBank != null ? destinationBank : bank,
                sourceCountry != null ? sourceCountry : "India",
                destinationCountry != null ? destinationCountry : "USA",
                amount,
                fromCurrency,
                toCurrency,
                settlementDeadlineHours != null ? settlementDeadlineHours : 24,
                priority != null ? priority : "HIGH",
                routeId != null ? routeId : "A",
                routeName != null ? routeName : route,
                routePath != null ? routePath : route,
                fxRate != null ? fxRate : exchangeRate,
                fxConversionCost != null ? fxConversionCost : BigDecimal.ZERO,
                transferFee != null ? transferFee : BigDecimal.ZERO,
                intermediaryFee != null ? intermediaryFee : BigDecimal.ZERO,
                effectiveCost != null ? effectiveCost : (transferFee != null ? transferFee : BigDecimal.ZERO),
                estimatedSettlementTime != null ? estimatedSettlementTime : 24,
                recipientAmount,
                exchangeRate,
                settlement,
                route,
                bank,
                correspondent,
                operationalRisk != null ? operationalRisk : "Low",
                status != null ? status : "CONFIRMED",
                transactionDate != null ? transactionDate : (createdAt != null ? createdAt : LocalDateTime.now()),
                notes != null ? notes : "",
                paymentReference != null ? paymentReference : transactionId,
                providerReference,
                environmentMode != null ? environmentMode : "MOCK_SIMULATION",
                sandboxProvider != null ? sandboxProvider : "MockSandboxPaymentProvider",
                sandboxLabel != null ? sandboxLabel : "SANDBOX / SIMULATION",
                confirmedRecipientAmount != null ? confirmedRecipientAmount : recipientAmount,
                settledAt,
                failedAt,
                feeCurrency != null ? feeCurrency : fromCurrency,
                senderName,
                senderKycStatus,
                senderAccountRef,
                beneficiaryName,
                beneficiaryAccountType,
                recipientBankName != null ? recipientBankName : destinationBank,
                maskedAccountNumber,
                maskedRoutingNumber,
                recipientAddress,
                payoutMethod,
                recipientReference
        );
    }

    // ── Getters and Setters ──────────────────────────────────────────────────
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBankId() { return bankId; }
    public void setBankId(String bankId) { this.bankId = bankId; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getPaymentReference() { return paymentReference; }
    public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }

    public String getProviderReference() { return providerReference; }
    public void setProviderReference(String providerReference) { this.providerReference = providerReference; }

    public String getEnvironmentMode() { return environmentMode; }
    public void setEnvironmentMode(String environmentMode) { this.environmentMode = environmentMode; }

    public String getSandboxProvider() { return sandboxProvider; }
    public void setSandboxProvider(String sandboxProvider) { this.sandboxProvider = sandboxProvider; }

    public String getSandboxLabel() { return sandboxLabel; }
    public void setSandboxLabel(String sandboxLabel) { this.sandboxLabel = sandboxLabel; }

    public String getSourceBank() { return sourceBank; }
    public void setSourceBank(String sourceBank) { this.sourceBank = sourceBank; }

    public String getDestinationBank() { return destinationBank; }
    public void setDestinationBank(String destinationBank) { this.destinationBank = destinationBank; }

    public String getSourceCountry() { return sourceCountry; }
    public void setSourceCountry(String sourceCountry) { this.sourceCountry = sourceCountry; }

    public String getDestinationCountry() { return destinationCountry; }
    public void setDestinationCountry(String destinationCountry) { this.destinationCountry = destinationCountry; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getFromCurrency() { return fromCurrency; }
    public void setFromCurrency(String fromCurrency) { this.fromCurrency = fromCurrency; }

    public String getToCurrency() { return toCurrency; }
    public void setToCurrency(String toCurrency) { this.toCurrency = toCurrency; }

    public Integer getSettlementDeadlineHours() { return settlementDeadlineHours; }
    public void setSettlementDeadlineHours(Integer settlementDeadlineHours) { this.settlementDeadlineHours = settlementDeadlineHours; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getRouteId() { return routeId; }
    public void setRouteId(String routeId) { this.routeId = routeId; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getRoutePath() { return routePath; }
    public void setRoutePath(String routePath) { this.routePath = routePath; }

    public String getRouteSnapshot() { return routeSnapshot; }
    public void setRouteSnapshot(String routeSnapshot) { this.routeSnapshot = routeSnapshot; }

    public String getQuoteId() { return quoteId; }
    public void setQuoteId(String quoteId) { this.quoteId = quoteId; }

    public BigDecimal getFxRate() { return fxRate; }
    public void setFxRate(BigDecimal fxRate) { this.fxRate = fxRate; }

    public BigDecimal getFxConversionCost() { return fxConversionCost; }
    public void setFxConversionCost(BigDecimal fxConversionCost) { this.fxConversionCost = fxConversionCost; }

    public BigDecimal getTransferFee() { return transferFee; }
    public void setTransferFee(BigDecimal transferFee) { this.transferFee = transferFee; }

    public BigDecimal getIntermediaryFee() { return intermediaryFee; }
    public void setIntermediaryFee(BigDecimal intermediaryFee) { this.intermediaryFee = intermediaryFee; }

    public BigDecimal getEffectiveCost() { return effectiveCost; }
    public void setEffectiveCost(BigDecimal effectiveCost) { this.effectiveCost = effectiveCost; }

    public String getFeeCurrency() { return feeCurrency; }
    public void setFeeCurrency(String feeCurrency) { this.feeCurrency = feeCurrency; }

    public Integer getEstimatedSettlementTime() { return estimatedSettlementTime; }
    public void setEstimatedSettlementTime(Integer estimatedSettlementTime) { this.estimatedSettlementTime = estimatedSettlementTime; }

    public BigDecimal getRecipientAmount() { return recipientAmount; }
    public void setRecipientAmount(BigDecimal recipientAmount) { this.recipientAmount = recipientAmount; }

    public BigDecimal getConfirmedRecipientAmount() { return confirmedRecipientAmount; }
    public void setConfirmedRecipientAmount(BigDecimal confirmedRecipientAmount) { this.confirmedRecipientAmount = confirmedRecipientAmount; }

    public BigDecimal getExchangeRate() { return exchangeRate; }
    public void setExchangeRate(BigDecimal exchangeRate) { this.exchangeRate = exchangeRate; }

    public String getSettlement() { return settlement; }
    public void setSettlement(String settlement) { this.settlement = settlement; }

    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }

    public String getBank() { return bank; }
    public void setBank(String bank) { this.bank = bank; }

    public String getCorrespondent() { return correspondent; }
    public void setCorrespondent(String correspondent) { this.correspondent = correspondent; }

    public String getOperationalRisk() { return operationalRisk; }
    public void setOperationalRisk(String operationalRisk) { this.operationalRisk = operationalRisk; }

    public String getRiskDecision() { return riskDecision; }
    public void setRiskDecision(String riskDecision) { this.riskDecision = riskDecision; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) { this.transactionDate = transactionDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getSettledAt() { return settledAt; }
    public void setSettledAt(LocalDateTime settledAt) { this.settledAt = settledAt; }

    public LocalDateTime getFailedAt() { return failedAt; }
    public void setFailedAt(LocalDateTime failedAt) { this.failedAt = failedAt; }

    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatusHistoryJson() { return statusHistoryJson; }
    public void setStatusHistoryJson(String statusHistoryJson) { this.statusHistoryJson = statusHistoryJson; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getSenderKycStatus() { return senderKycStatus; }
    public void setSenderKycStatus(String senderKycStatus) { this.senderKycStatus = senderKycStatus; }

    public String getSenderAccountRef() { return senderAccountRef; }
    public void setSenderAccountRef(String senderAccountRef) { this.senderAccountRef = senderAccountRef; }

    public String getBeneficiaryName() { return beneficiaryName; }
    public void setBeneficiaryName(String beneficiaryName) { this.beneficiaryName = beneficiaryName; }

    public String getBeneficiaryAccountType() { return beneficiaryAccountType; }
    public void setBeneficiaryAccountType(String beneficiaryAccountType) { this.beneficiaryAccountType = beneficiaryAccountType; }

    public String getMaskedAccountNumber() { return maskedAccountNumber; }
    public void setMaskedAccountNumber(String maskedAccountNumber) { this.maskedAccountNumber = maskedAccountNumber; }

    public String getMaskedRoutingNumber() { return maskedRoutingNumber; }
    public void setMaskedRoutingNumber(String maskedRoutingNumber) { this.maskedRoutingNumber = maskedRoutingNumber; }

    public String getRecipientBankName() { return recipientBankName; }
    public void setRecipientBankName(String recipientBankName) { this.recipientBankName = recipientBankName; }

    public String getRecipientAddress() { return recipientAddress; }
    public void setRecipientAddress(String recipientAddress) { this.recipientAddress = recipientAddress; }

    public String getPayoutMethod() { return payoutMethod; }
    public void setPayoutMethod(String payoutMethod) { this.payoutMethod = payoutMethod; }

    public String getRecipientReference() { return recipientReference; }
    public void setRecipientReference(String recipientReference) { this.recipientReference = recipientReference; }
}
