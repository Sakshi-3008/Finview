package bank_decision_engine_backend.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Persisted cross-border payment record.
 * Collection: cross_border_transactions
 *
 * Implements strict audit separation between EXTERNAL_SANDBOX and MOCK_SIMULATION modes.
 * Stores masked beneficiary details and distinct principal vs estimated/confirmed recipient amounts.
 */
@Document(collection = "cross_border_transactions")
public class CrossBorderTransactionEntity {

    @Id
    private String id;

    @Indexed
    private String bankId;

    @Indexed(unique = true)
    private String paymentReference;

    @Indexed
    private String transactionId;

    @Indexed
    private String providerReference;

    /** Mode: EXTERNAL_SANDBOX or MOCK_SIMULATION */
    @Indexed
    private String environmentMode;

    private String providerName;
    private String sandboxLabel;

    private String sourceCountry;
    private String destinationCountry;
    private String sourceCurrency;
    private String destinationCurrency;

    private BigDecimal principalAmount;
    private BigDecimal estimatedRecipientAmount;
    private BigDecimal confirmedRecipientAmount;

    private String sourceBank;
    private String destinationBank;
    private String selectedRouteId;
    private String selectedRouteName;
    private String routePath;

    @Indexed
    private String quoteId;
    private BigDecimal fxRate;
    private BigDecimal transferFee;
    private BigDecimal intermediaryFee;
    private BigDecimal totalFees;
    private String feeCurrency;

    private Integer estimatedSettlementDurationHours;
    private LocalDateTime expectedSettlementTime;

    /** Statuses: ACCEPTED, PROCESSING, SETTLED, FAILED, BENEFICIARY_CREDITED */
    @Indexed
    private String paymentStatus;

    /** Decisions: PASSED, REVIEW_REQUIRED, BLOCKED */
    private String riskDecision;
    private List<String> riskReferences;

    // Sender Details (Demo simulation)
    private String senderName;
    private String senderKycStatus;
    private String senderAccountRef;

    // Masked Beneficiary Details (no plain-text full PAN/Aadhaar/Account)
    private String maskedAccountNumber;
    private String maskedRoutingNumber;
    private String beneficiaryName;
    private String beneficiaryAccountType;
    private String recipientAddress;
    private String payoutMethod;
    private String recipientReference;
    private String paymentPurpose;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;
    private LocalDateTime settledAt;
    private LocalDateTime failedAt;
    private LocalDateTime creditedAt;

    private String failureReason;
    private String notes;

    public CrossBorderTransactionEntity() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBankId() { return bankId; }
    public void setBankId(String bankId) { this.bankId = bankId; }

    public String getPaymentReference() { return paymentReference; }
    public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getProviderReference() { return providerReference; }
    public void setProviderReference(String providerReference) { this.providerReference = providerReference; }

    public String getEnvironmentMode() { return environmentMode; }
    public void setEnvironmentMode(String environmentMode) { this.environmentMode = environmentMode; }

    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }

    public String getSandboxLabel() { return sandboxLabel; }
    public void setSandboxLabel(String sandboxLabel) { this.sandboxLabel = sandboxLabel; }

    public String getSourceCountry() { return sourceCountry; }
    public void setSourceCountry(String sourceCountry) { this.sourceCountry = sourceCountry; }

    public String getDestinationCountry() { return destinationCountry; }
    public void setDestinationCountry(String destinationCountry) { this.destinationCountry = destinationCountry; }

    public String getSourceCurrency() { return sourceCurrency; }
    public void setSourceCurrency(String sourceCurrency) { this.sourceCurrency = sourceCurrency; }

    public String getDestinationCurrency() { return destinationCurrency; }
    public void setDestinationCurrency(String destinationCurrency) { this.destinationCurrency = destinationCurrency; }

    public BigDecimal getPrincipalAmount() { return principalAmount; }
    public void setPrincipalAmount(BigDecimal principalAmount) { this.principalAmount = principalAmount; }

    public BigDecimal getEstimatedRecipientAmount() { return estimatedRecipientAmount; }
    public void setEstimatedRecipientAmount(BigDecimal estimatedRecipientAmount) { this.estimatedRecipientAmount = estimatedRecipientAmount; }

    public BigDecimal getConfirmedRecipientAmount() { return confirmedRecipientAmount; }
    public void setConfirmedRecipientAmount(BigDecimal confirmedRecipientAmount) { this.confirmedRecipientAmount = confirmedRecipientAmount; }

    public String getSourceBank() { return sourceBank; }
    public void setSourceBank(String sourceBank) { this.sourceBank = sourceBank; }

    public String getDestinationBank() { return destinationBank; }
    public void setDestinationBank(String destinationBank) { this.destinationBank = destinationBank; }

    public String getSelectedRouteId() { return selectedRouteId; }
    public void setSelectedRouteId(String selectedRouteId) { this.selectedRouteId = selectedRouteId; }

    public String getSelectedRouteName() { return selectedRouteName; }
    public void setSelectedRouteName(String selectedRouteName) { this.selectedRouteName = selectedRouteName; }

    public String getRoutePath() { return routePath; }
    public void setRoutePath(String routePath) { this.routePath = routePath; }

    public String getQuoteId() { return quoteId; }
    public void setQuoteId(String quoteId) { this.quoteId = quoteId; }

    public BigDecimal getFxRate() { return fxRate; }
    public void setFxRate(BigDecimal fxRate) { this.fxRate = fxRate; }

    public BigDecimal getTransferFee() { return transferFee; }
    public void setTransferFee(BigDecimal transferFee) { this.transferFee = transferFee; }

    public BigDecimal getIntermediaryFee() { return intermediaryFee; }
    public void setIntermediaryFee(BigDecimal intermediaryFee) { this.intermediaryFee = intermediaryFee; }

    public BigDecimal getTotalFees() { return totalFees; }
    public void setTotalFees(BigDecimal totalFees) { this.totalFees = totalFees; }

    public String getFeeCurrency() { return feeCurrency; }
    public void setFeeCurrency(String feeCurrency) { this.feeCurrency = feeCurrency; }

    public Integer getEstimatedSettlementDurationHours() { return estimatedSettlementDurationHours; }
    public void setEstimatedSettlementDurationHours(Integer estimatedSettlementDurationHours) { this.estimatedSettlementDurationHours = estimatedSettlementDurationHours; }

    public LocalDateTime getExpectedSettlementTime() { return expectedSettlementTime; }
    public void setExpectedSettlementTime(LocalDateTime expectedSettlementTime) { this.expectedSettlementTime = expectedSettlementTime; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getRiskDecision() { return riskDecision; }
    public void setRiskDecision(String riskDecision) { this.riskDecision = riskDecision; }

    public List<String> getRiskReferences() { return riskReferences; }
    public void setRiskReferences(List<String> riskReferences) { this.riskReferences = riskReferences; }

    public String getMaskedAccountNumber() { return maskedAccountNumber; }
    public void setMaskedAccountNumber(String maskedAccountNumber) { this.maskedAccountNumber = maskedAccountNumber; }

    public String getMaskedRoutingNumber() { return maskedRoutingNumber; }
    public void setMaskedRoutingNumber(String maskedRoutingNumber) { this.maskedRoutingNumber = maskedRoutingNumber; }

    public String getBeneficiaryName() { return beneficiaryName; }
    public void setBeneficiaryName(String beneficiaryName) { this.beneficiaryName = beneficiaryName; }

    public String getBeneficiaryAccountType() { return beneficiaryAccountType; }
    public void setBeneficiaryAccountType(String beneficiaryAccountType) { this.beneficiaryAccountType = beneficiaryAccountType; }

    public String getPaymentPurpose() { return paymentPurpose; }
    public void setPaymentPurpose(String paymentPurpose) { this.paymentPurpose = paymentPurpose; }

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

    public LocalDateTime getCreditedAt() { return creditedAt; }
    public void setCreditedAt(LocalDateTime creditedAt) { this.creditedAt = creditedAt; }

    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getSenderKycStatus() { return senderKycStatus; }
    public void setSenderKycStatus(String senderKycStatus) { this.senderKycStatus = senderKycStatus; }

    public String getSenderAccountRef() { return senderAccountRef; }
    public void setSenderAccountRef(String senderAccountRef) { this.senderAccountRef = senderAccountRef; }

    public String getRecipientAddress() { return recipientAddress; }
    public void setRecipientAddress(String recipientAddress) { this.recipientAddress = recipientAddress; }

    public String getPayoutMethod() { return payoutMethod; }
    public void setPayoutMethod(String payoutMethod) { this.payoutMethod = payoutMethod; }

    public String getRecipientReference() { return recipientReference; }
    public void setRecipientReference(String recipientReference) { this.recipientReference = recipientReference; }
}
