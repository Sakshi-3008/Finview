package bank_decision_engine_backend.service;

import bank_decision_engine_backend.model.SandboxPaymentRequest;
import bank_decision_engine_backend.model.SandboxPaymentResponse;
import bank_decision_engine_backend.model.SandboxSimulateRequest;
import bank_decision_engine_backend.model.TransactionDocument;
import bank_decision_engine_backend.model.entity.CrossBorderTransactionEntity;
import bank_decision_engine_backend.model.entity.FxQuoteEntity;
import bank_decision_engine_backend.model.entity.PaymentStatusEventEntity;
import bank_decision_engine_backend.repository.CrossBorderTransactionRepository;
import bank_decision_engine_backend.repository.FxQuoteRepository;
import bank_decision_engine_backend.repository.PaymentStatusEventRepository;
import bank_decision_engine_backend.repository.TransactionRepository;
import com.finview.platform.security.BankContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Orchestrates the India-to-USA sandbox cross-border payment workflow:
 *
 * <ol>
 *   <li>Validate required fields and corridor (INR → USD).</li>
 *   <li>Check risk gate — blocks payment if an active high-risk item blocks the corridor.</li>
 *   <li>Obtain / create immutable FX quote and persist to 'fx_quotes' collection.</li>
 *   <li>Submit payment instruction to {@link SandboxPaymentProvider}.</li>
 *   <li>Persist transaction to 'cross_border_transactions' collection with masked details.</li>
 *   <li>Record status event in 'payment_status_events' collection.</li>
 *   <li>Preserve legacy persistence for backward compatibility.</li>
 * </ol>
 *
 * <p><strong>SANDBOX ONLY — no real money is transferred and no real bank account credited.</strong>
 */
@Service
public class SandboxPaymentService {

    private final SandboxPaymentProvider sandboxProvider;
    private final RiskManagementService riskManagementService;
    private final CrossBorderTransactionRepository crossBorderTxRepository;
    private final FxQuoteRepository fxQuoteRepository;
    private final PaymentStatusEventRepository statusEventRepository;
    private final TransactionRepository transactionRepository;
    private final MongoTemplate mongoTemplate;

    @Value("${mock.simulation.delay-ms:2000}")
    private long mockSimulationDelayMs = 2000;

    public SandboxPaymentService(
            SandboxPaymentProvider sandboxProvider,
            RiskManagementService riskManagementService,
            CrossBorderTransactionRepository crossBorderTxRepository,
            FxQuoteRepository fxQuoteRepository,
            PaymentStatusEventRepository statusEventRepository,
            TransactionRepository transactionRepository,
            MongoTemplate mongoTemplate
    ) {
        this.sandboxProvider = sandboxProvider;
        this.riskManagementService = riskManagementService;
        this.crossBorderTxRepository = crossBorderTxRepository;
        this.fxQuoteRepository = fxQuoteRepository;
        this.statusEventRepository = statusEventRepository;
        this.transactionRepository = transactionRepository;
        this.mongoTemplate = mongoTemplate;
    }

    /**
     * Submits a new India-to-USA sandbox payment. Returns a {@link SandboxPaymentResponse}
     * with status PROCESSING and a unique SBX- reference.
     *
     * @throws IllegalArgumentException if validation fails.
     * @throws IllegalStateException if blocked by risk management controls.
     */
    public SandboxPaymentResponse submitPayment(SandboxPaymentRequest req) {

        // 1. Backend Validation
        List<String> errors = validate(req);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Validation failed: " + String.join("; ", errors));
        }

        // 2. Prevent duplicate submissions if an explicit reference is supplied
        if (req.paymentReference() != null && !req.paymentReference().isBlank()) {
            Optional<CrossBorderTransactionEntity> existing = crossBorderTxRepository.findByPaymentReference(req.paymentReference());
            if (existing.isPresent()) {
                throw new IllegalStateException("Duplicate submission prevented: transaction with reference "
                        + req.paymentReference() + " already exists with status " + existing.get().getPaymentStatus());
            }
        }

        // 3. Generate or accept unique sandbox payment reference
        String reference = (req.paymentReference() != null && !req.paymentReference().isBlank())
                ? req.paymentReference()
                : "SBX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // 4. Risk gate — properly scoped compliance check for THIS payment attempt
        RiskManagementService.RiskEvaluationResult riskResult = riskManagementService.evaluatePreFlightRisk(req, reference);
        if (!riskResult.passed()) {
            // Record status event for audit trail
            PaymentStatusEventEntity event = new PaymentStatusEventEntity(
                    "EVT-" + UUID.randomUUID().toString().substring(0, 8),
                    reference,
                    "INITIATED",
                    riskResult.isBlocked() ? "BLOCKED" : "UNDER_REVIEW",
                    "COMPLIANCE_GATE",
                    riskResult.primaryRisk() != null ? riskResult.primaryRisk().getExplanation() : "Payment flagged by compliance risk gate",
                    riskResult.primaryRisk() != null ? riskResult.primaryRisk().getAssessmentId() : null,
                    LocalDateTime.now()
            );
            try {
                statusEventRepository.save(event);
            } catch (Exception ignored) {}

            String explanation = (riskResult.primaryRisk() != null && riskResult.primaryRisk().getExplanation() != null)
                    ? riskResult.primaryRisk().getExplanation()
                    : "Payment flagged by compliance risk gate.";

            String ruleId = (riskResult.primaryRisk() != null) ? riskResult.primaryRisk().getRuleId() : "RULE-RISK-GATE";
            String ruleName = (riskResult.primaryRisk() != null) ? riskResult.primaryRisk().getRuleName() : "Compliance Gate";
            String assessmentId = (riskResult.primaryRisk() != null) ? riskResult.primaryRisk().getAssessmentId() : "";

            throw new bank_decision_engine_backend.model.PaymentRiskException(
                    riskResult.decision(),
                    ruleId,
                    ruleName,
                    "Payment " + (riskResult.isBlocked() ? "blocked" : "held for review") + " by compliance rule [" + ruleId + " - " + ruleName + "]: " + explanation,
                    assessmentId
            );
        }

        // 4. Obtain Quote and persist to fx_quotes collection
        SandboxPaymentProvider.ProviderQuoteResult quoteResult;
        try {
            quoteResult = sandboxProvider.getQuote("INR", "USD", req.amountInr());
        } catch (Exception e) {
            quoteResult = new SandboxPaymentProvider.ProviderQuoteResult(
                    "Q-" + UUID.randomUUID().toString().substring(0, 8),
                    "REF-" + UUID.randomUUID().toString().substring(0, 8),
                    req.fxRate() != null ? req.fxRate() : new BigDecimal("83.10"),
                    req.transferFee() != null ? req.transferFee() : new BigDecimal("450.00"),
                    "INR",
                    req.recipientAmountUsd() != null ? req.recipientAmountUsd() : new BigDecimal("6000.00"),
                    LocalDateTime.now().plusMinutes(20),
                    false,
                    sandboxProvider.getProviderMode(),
                    "Illustrative fallback quote"
            );
        }

        // Persist quote entity
        FxQuoteEntity quoteEntity = new FxQuoteEntity();
        quoteEntity.setBankId(BankContext.resolveBankIdOrDefault("BANK-A"));
        quoteEntity.setQuoteId(quoteResult.quoteId());
        quoteEntity.setProviderReference(quoteResult.providerRef());
        quoteEntity.setSourceCurrency("INR");
        quoteEntity.setTargetCurrency("USD");
        quoteEntity.setSourceAmount(req.amountInr());
        quoteEntity.setEstimatedRecipientAmount(quoteResult.estimatedRecipientAmount());
        quoteEntity.setExchangeRate(quoteResult.exchangeRate());
        quoteEntity.setFee(quoteResult.fee());
        quoteEntity.setFeeCurrency(quoteResult.feeCurrency());
        quoteEntity.setCreatedAt(LocalDateTime.now());
        quoteEntity.setExpiresAt(quoteResult.expiresAt());
        quoteEntity.setProviderMode(sandboxProvider.getProviderMode());
        quoteEntity.setQuoteStatus("CONSUMED");
        quoteEntity.setDemoData(!quoteResult.isLiveSandbox());
        quoteEntity.setProviderName(sandboxProvider.getProviderId());
        try {
            fxQuoteRepository.save(quoteEntity);
        } catch (Exception e) {
            System.err.println("[FinDecision] Could not save FX quote: " + e.getMessage());
        }

        // 5. Illustrative or Quote-derived USD recipient amount
        BigDecimal recipientAmount = req.recipientAmountUsd();
        if (recipientAmount == null || recipientAmount.compareTo(BigDecimal.ZERO) <= 0) {
            BigDecimal fxRate = quoteResult.exchangeRate() != null && quoteResult.exchangeRate().compareTo(BigDecimal.ZERO) > 0
                    ? quoteResult.exchangeRate()
                    : new BigDecimal("83.10");
            BigDecimal totalFee = safeDecimal(req.transferFee()).add(safeDecimal(req.intermediaryFee()));
            BigDecimal netAmount = req.amountInr().subtract(totalFee);
            if (netAmount.compareTo(BigDecimal.ZERO) < 0) netAmount = BigDecimal.ZERO;
            recipientAmount = netAmount.divide(fxRate, 2, RoundingMode.HALF_UP);
        }

        // 6. Beneficiary details masking (safe masking for privacy)
        String maskedAccount = maskAccountNumber(req.recipientAccountNumber());
        String maskedRouting = maskRoutingNumber(req.recipientRoutingNumber());
        String recipientRef = "REC-US-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Map<String, String> safeBeneficiaryMap = new HashMap<>();
        safeBeneficiaryMap.put("targetAccount", maskedAccount);
        safeBeneficiaryMap.put("routingNumber", maskedRouting);
        safeBeneficiaryMap.put("recipientName", req.recipientName() != null ? req.recipientName() : "TechForward Global LLC");
        safeBeneficiaryMap.put("destinationBank", req.recipientBankName() != null ? req.recipientBankName() : req.destinationBank());
        safeBeneficiaryMap.put("payoutMethod", req.payoutMethod() != null ? req.payoutMethod() : "FEDWIRE");
        safeBeneficiaryMap.put("recipientReference", recipientRef);

        // 7. Submit to Sandbox Provider
        SandboxPaymentProvider.SandboxSubmitResult providerResult = sandboxProvider.submit(
                reference,
                req.amountInr(),
                "INR",
                "USD",
                quoteResult.exchangeRate(),
                req.routeId(),
                safeBeneficiaryMap
        );

        // 8. Build initial status event & record to payment_status_events
        PaymentStatusEventEntity eventEntity = new PaymentStatusEventEntity(
                "EVT-" + UUID.randomUUID().toString().substring(0, 8),
                reference,
                "INITIATED",
                providerResult.status(),
                sandboxProvider.getProviderMode().equals("EXTERNAL_SANDBOX") ? "EXTERNAL_PROVIDER" : "SIMULATION",
                providerResult.message(),
                providerResult.providerRef(),
                LocalDateTime.now()
        );
        eventEntity.setBankId(BankContext.resolveBankIdOrDefault("BANK-A"));
        try {
            statusEventRepository.save(eventEntity);
            System.out.println("[FinDecision] Persisted payment_status_events for " + reference + " with status: " + providerResult.status());
        } catch (Exception e) {
            System.err.println("[FinDecision] Could not save status event for " + reference + ": " + e.getMessage());
        }

        List<SandboxPaymentResponse.StatusEvent> statusHistory = new ArrayList<>();
        statusHistory.add(new SandboxPaymentResponse.StatusEvent(
                providerResult.status(),
                LocalDateTime.now(),
                providerResult.message()
        ));

        // 9. Build response
        SandboxPaymentResponse response = new SandboxPaymentResponse(
                reference,
                providerResult.status(),
                providerResult.sandboxLabel(),
                sandboxProvider.providerLabel(),
                req.amountInr(),
                "INR",
                recipientAmount,
                "USD",
                quoteResult.exchangeRate(),
                req.transferFee(),
                req.intermediaryFee(),
                req.routeId(),
                req.routeName(),
                req.routePath(),
                req.settlement(),
                req.sourceBank(),
                req.destinationBank(),
                req.paymentPurpose(),
                LocalDateTime.now(),
                statusHistory,
                providerResult.message(),
                req.senderName() != null ? req.senderName() : "Acme Corp India Private Limited",
                req.senderKycStatus() != null ? req.senderKycStatus() : "VERIFIED_DEMO_KYC",
                req.senderAccountRef() != null ? req.senderAccountRef() : "HDFC Bank ••••4321",
                req.recipientName() != null ? req.recipientName() : "TechForward Global LLC",
                req.recipientType() != null ? req.recipientType() : "BUSINESS",
                req.recipientBankName() != null ? req.recipientBankName() : req.destinationBank(),
                maskedAccount,
                maskedRouting,
                req.recipientAddress() != null ? req.recipientAddress() : "383 Madison Ave, New York, NY 10017, USA",
                req.payoutMethod() != null ? req.payoutMethod() : "FEDWIRE",
                recipientRef
        );

        // 10. Persist to cross_border_transactions collection
        persistCrossBorderTransaction(
                response,
                quoteResult.quoteId(),
                providerResult.providerRef(),
                "APPROVED",
                (riskResult.primaryRisk() != null ? List.of(riskResult.primaryRisk().getAssessmentId()) : List.of())
        );

        // 11. Legacy persistence to finview_transactions for backward compatibility
        persistLegacy(response);

        // 12. Trigger deterministic automatic mock simulation transition without manual clicks
        scheduleAutomaticMockSimulation(response.paymentReference(), req.mockScenario(), req.recipientName(), req.paymentPurpose());

        return response;
    }

    /**
     * Advances the status of an existing sandbox payment for demonstration.
     * Allowed transitions: PROCESSING → SANDBOX_COMPLETED | SANDBOX_FAILED
     *
     * <p>Enforces strict transition guards: cannot change non-existent transactions,
     * cannot repeat terminal states, and records actual previous status in payment_status_events.
     */
    public SandboxPaymentResponse simulateTransition(SandboxSimulateRequest req) {
        if (req.paymentReference() == null || req.paymentReference().isBlank()) {
            throw new IllegalArgumentException("paymentReference is required");
        }
        if (req.targetStatus() == null || req.targetStatus().isBlank()) {
            throw new IllegalArgumentException("targetStatus is required");
        }

        String targetStatus = req.targetStatus().trim().toUpperCase();
        if ("SETTLED".equals(targetStatus)) targetStatus = "SANDBOX_COMPLETED";
        if (!"SANDBOX_COMPLETED".equals(targetStatus) && !"SANDBOX_FAILED".equals(targetStatus)) {
            throw new IllegalArgumentException("Unrecognised sandbox target status: '" + req.targetStatus()
                    + "'. Allowed transitions: SANDBOX_COMPLETED, SANDBOX_FAILED");
        }

        // Verify transaction exists in MongoDB to prevent changing arbitrary or unknown transactions
        Optional<CrossBorderTransactionEntity> optTx = crossBorderTxRepository.findByPaymentReference(req.paymentReference());
        Optional<TransactionDocument> optLegacy = optTx.isEmpty()
                ? transactionRepository.findByTransactionId(req.paymentReference())
                : Optional.empty();

        if (optTx.isEmpty() && optLegacy.isEmpty()) {
            throw new IllegalArgumentException("Payment not found for reference: " + req.paymentReference()
                    + ". Cannot simulate status transition on unknown or arbitrary transactions.");
        }

        String currentStatus = optTx.map(CrossBorderTransactionEntity::getPaymentStatus)
                .orElseGet(() -> optLegacy.map(TransactionDocument::getStatus).orElse("PROCESSING"));

        // Guard against silently repeating terminal transitions
        if ("SANDBOX_COMPLETED".equalsIgnoreCase(currentStatus) || "SANDBOX_FAILED".equalsIgnoreCase(currentStatus)) {
            throw new IllegalStateException("Payment " + req.paymentReference() + " is already in terminal state '"
                    + currentStatus + "'. Cannot repeat or modify terminal status transition.");
        }

        SandboxPaymentProvider.SandboxSubmitResult result =
                sandboxProvider.simulateTransition(req.paymentReference(), targetStatus);

        // Record status event with ACTUAL previous status for audit integrity
        PaymentStatusEventEntity event = new PaymentStatusEventEntity(
                "EVT-" + UUID.randomUUID().toString().substring(0, 8),
                req.paymentReference(),
                currentStatus,
                result.status(),
                "SIMULATION",
                result.message(),
                result.providerRef(),
                LocalDateTime.now()
        );
        try {
            statusEventRepository.save(event);
        } catch (Exception ignored) {}

        // Update cross_border_transactions
        try {
            if (optTx.isPresent()) {
                CrossBorderTransactionEntity tx = optTx.get();
                tx.setPaymentStatus(result.status());
                tx.setUpdatedAt(LocalDateTime.now());
                if ("SANDBOX_COMPLETED".equalsIgnoreCase(result.status())) {
                    tx.setSettledAt(LocalDateTime.now());
                    tx.setConfirmedRecipientAmount(tx.getEstimatedRecipientAmount());
                } else if ("SANDBOX_FAILED".equalsIgnoreCase(result.status())) {
                    tx.setFailedAt(LocalDateTime.now());
                    tx.setFailureReason(result.message());
                }
                crossBorderTxRepository.save(tx);
            }
        } catch (Exception e) {
            System.err.println("[FinDecision] Could not update cross_border_transactions: " + e.getMessage());
        }

        // Update legacy finview_transactions document
        updateLegacyStatus(req.paymentReference(), result.status(), result.message());

        return new SandboxPaymentResponse(
                req.paymentReference(),
                result.status(),
                result.sandboxLabel(),
                sandboxProvider.providerLabel(),
                optTx.map(CrossBorderTransactionEntity::getPrincipalAmount).orElse(null),
                "INR",
                optTx.map(CrossBorderTransactionEntity::getEstimatedRecipientAmount).orElse(null),
                "USD",
                optTx.map(CrossBorderTransactionEntity::getFxRate).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getTransferFee).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getIntermediaryFee).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getSelectedRouteId).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getSelectedRouteName).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getRoutePath).orElse(null),
                null,
                optTx.map(CrossBorderTransactionEntity::getSourceBank).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getDestinationBank).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getPaymentPurpose).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getSubmittedAt).orElse(LocalDateTime.now()),
                List.of(new SandboxPaymentResponse.StatusEvent(
                        result.status(), LocalDateTime.now(), result.message())),
                result.message(),
                optTx.map(CrossBorderTransactionEntity::getSenderName).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getSenderKycStatus).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getSenderAccountRef).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getBeneficiaryName).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getBeneficiaryAccountType).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getDestinationBank).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getMaskedAccountNumber).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getMaskedRoutingNumber).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getRecipientAddress).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getPayoutMethod).orElse(null),
                optTx.map(CrossBorderTransactionEntity::getRecipientReference).orElse(null)
        );
    }

    public List<FxQuoteEntity> getRecentQuotes() {
        return fxQuoteRepository.findTop10ByOrderByCreatedAtDesc().stream()
                .filter(q -> BankContext.matchesCurrentBank(q.getBankId()))
                .toList();
    }

    public List<PaymentStatusEventEntity> getStatusEvents(String reference) {
        return statusEventRepository.findByTransactionReferenceOrderByTimestampAsc(reference).stream()
                .filter(e -> BankContext.matchesCurrentBank(e.getBankId()))
                .toList();
    }

    // ─── Persistence helpers ──────────────────────────────────────────────────

    private void persistCrossBorderTransaction(
            SandboxPaymentResponse r,
            String quoteId,
            String providerRef,
            String riskDecision,
            List<String> riskReferences
    ) {
        String currentBankId = BankContext.resolveBankIdOrDefault("BANK-A");
        try {
            CrossBorderTransactionEntity tx = new CrossBorderTransactionEntity();
            tx.setBankId(currentBankId);
            tx.setPaymentReference(r.paymentReference());
            tx.setTransactionId(r.paymentReference());
            tx.setProviderReference(providerRef);
            tx.setEnvironmentMode(sandboxProvider.getProviderMode());
            tx.setProviderName(sandboxProvider.getProviderId());
            tx.setSandboxLabel(r.sandboxLabel());
            tx.setSourceCountry("India");
            tx.setDestinationCountry("USA");
            tx.setSourceCurrency("INR");
            tx.setDestinationCurrency("USD");
            tx.setPrincipalAmount(r.amountInr());
            tx.setEstimatedRecipientAmount(r.recipientAmountUsd());
            tx.setSourceBank(r.sourceBank());
            tx.setDestinationBank(r.destinationBank());
            tx.setSelectedRouteId(r.routeId());
            tx.setSelectedRouteName(r.routeName());
            tx.setRoutePath(r.routePath());
            tx.setQuoteId(quoteId);
            tx.setFxRate(r.fxRate());
            tx.setTransferFee(safeDecimal(r.transferFee()));
            tx.setIntermediaryFee(safeDecimal(r.intermediaryFee()));
            tx.setTotalFees(safeDecimal(r.transferFee()).add(safeDecimal(r.intermediaryFee())));
            tx.setFeeCurrency("INR");
            tx.setEstimatedSettlementDurationHours(24);
            tx.setExpectedSettlementTime(LocalDateTime.now().plusHours(24));
            tx.setPaymentStatus(r.status());
            tx.setRiskDecision(riskDecision != null ? riskDecision : "APPROVED");
            tx.setRiskReferences(riskReferences);

            // Dynamic Sender and US Recipient details with masking
            tx.setSenderName(r.senderName());
            tx.setSenderKycStatus(r.senderKycStatus());
            tx.setSenderAccountRef(r.senderAccountRef());
            tx.setMaskedAccountNumber(r.maskedAccountNumber());
            tx.setMaskedRoutingNumber(r.maskedRoutingNumber());
            tx.setBeneficiaryName(r.recipientName());
            tx.setBeneficiaryAccountType(r.recipientType());
            tx.setRecipientAddress(r.recipientAddress());
            tx.setPayoutMethod(r.payoutMethod());
            tx.setRecipientReference(r.recipientReference());

            tx.setPaymentPurpose(r.paymentPurpose());
            tx.setCreatedAt(r.submittedAt());
            tx.setSubmittedAt(r.submittedAt());
            tx.setUpdatedAt(LocalDateTime.now());
            tx.setNotes("[SANDBOX] Recipient: " + tx.getBeneficiaryName() + " (" + tx.getMaskedAccountNumber()
                    + ", " + tx.getPayoutMethod() + "). Purpose: " + r.paymentPurpose()
                    + ". Mode: " + sandboxProvider.getProviderMode());

            crossBorderTxRepository.save(tx);
            System.out.println("[FinDecision] Persisted transaction " + tx.getPaymentReference() + " to cross_border_transactions (FinTech)");
        } catch (Exception e) {
            System.err.println("[FinDecision] CRITICAL: MongoDB cross_border_transactions write failure for " + r.paymentReference() + ": " + e.getMessage());
            throw new RuntimeException("Database write failed for cross_border_transactions: " + e.getMessage(), e);
        }
    }

    private void persistLegacy(SandboxPaymentResponse r) {
        try {
            TransactionDocument doc = new TransactionDocument();
            doc.setBankId(BankContext.resolveBankIdOrDefault("BANK-A"));
            doc.setTransactionId(r.paymentReference());
            doc.setSourceBank(r.sourceBank());
            doc.setDestinationBank(r.destinationBank());
            doc.setSourceCountry("India");
            doc.setDestinationCountry("USA");
            doc.setAmount(r.amountInr());
            doc.setFromCurrency("INR");
            doc.setToCurrency("USD");
            doc.setSettlementDeadlineHours(24);
            doc.setPriority("HIGH");
            doc.setRouteId(r.routeId());
            doc.setRouteName(r.routeName());
            doc.setRoutePath(r.routePath());
            doc.setFxRate(r.fxRate());
            doc.setFxConversionCost(BigDecimal.ZERO);
            doc.setTransferFee(safeDecimal(r.transferFee()));
            doc.setIntermediaryFee(safeDecimal(r.intermediaryFee()));
            doc.setEffectiveCost(safeDecimal(r.transferFee()).add(safeDecimal(r.intermediaryFee())));
            doc.setEstimatedSettlementTime(24);
            doc.setRecipientAmount(r.recipientAmountUsd());
            doc.setExchangeRate(r.fxRate());
            doc.setSettlement(r.settlement() != null ? r.settlement() : "SWIFT");
            doc.setRoute(r.routeName());
            doc.setBank(r.destinationBank());
            doc.setCorrespondent(r.routePath());
            doc.setOperationalRisk("Low");
            doc.setRiskDecision("APPROVED");
            doc.setStatus(r.status());
            doc.setTransactionDate(r.submittedAt());
            doc.setCreatedAt(r.submittedAt());
            doc.setSubmittedAt(r.submittedAt());
            doc.setUpdatedAt(LocalDateTime.now());
            doc.setSandboxProvider(r.sandboxProvider());
            doc.setSandboxLabel(r.sandboxLabel());
            doc.setPaymentReference(r.paymentReference());
            doc.setProviderReference(r.paymentReference());
            doc.setEnvironmentMode(sandboxProvider.getProviderMode());
            doc.setFeeCurrency("INR");
            doc.setConfirmedRecipientAmount(r.recipientAmountUsd());

            // Sender and US Recipient metadata
            doc.setSenderName(r.senderName());
            doc.setSenderKycStatus(r.senderKycStatus());
            doc.setSenderAccountRef(r.senderAccountRef());
            doc.setBeneficiaryName(r.recipientName());
            doc.setBeneficiaryAccountType(r.recipientType());
            doc.setMaskedAccountNumber(r.maskedAccountNumber());
            doc.setMaskedRoutingNumber(r.maskedRoutingNumber());
            doc.setRecipientBankName(r.recipientBankName());
            doc.setRecipientAddress(r.recipientAddress());
            doc.setPayoutMethod(r.payoutMethod());
            doc.setRecipientReference(r.recipientReference());

            doc.setNotes("[SANDBOX] Recipient: " + r.recipientName() + " (" + r.maskedAccountNumber() + "). Purpose: " + r.paymentPurpose());
            doc.setStatusHistoryJson(statusHistoryToJson(r.statusHistory()));

            transactionRepository.save(doc);
            System.out.println("[FinDecision] Persisted transaction " + doc.getPaymentReference() + " to finview_transactions (FinTech)");
        } catch (Exception e) {
            System.err.println("[FinDecision] Legacy finview_transactions write notice: " + e.getMessage());
        }
    }

    private void updateLegacyStatus(String reference, String newStatus, String message) {
        try {
            Query query = new Query(new Criteria().orOperator(
                    Criteria.where("transactionId").is(reference),
                    Criteria.where("paymentReference").is(reference)
            ));
            String newEvent = "{\"status\":\"" + newStatus
                    + "\",\"timestamp\":\"" + LocalDateTime.now()
                    + "\",\"message\":\"" + escapeJson(message) + "\"}";
            Update update = new Update()
                    .set("status", newStatus)
                    .set("updatedAt", LocalDateTime.now())
                    .push("statusHistoryJson", newEvent);

            if ("SANDBOX_COMPLETED".equalsIgnoreCase(newStatus) || "SETTLED".equalsIgnoreCase(newStatus)) {
                update.set("settledAt", LocalDateTime.now());
            } else if ("SANDBOX_FAILED".equalsIgnoreCase(newStatus) || "FAILED".equalsIgnoreCase(newStatus)) {
                update.set("failedAt", LocalDateTime.now());
                update.set("failureReason", message);
            }

            mongoTemplate.updateFirst(query, update, "finview_transactions");
        } catch (Exception e) {
            System.err.println("[FinDecision] Legacy status update warning: " + e.getMessage());
        }
    }

    // ─── Validation ───────────────────────────────────────────────────────────

    private List<String> validate(SandboxPaymentRequest req) {
        List<String> errors = new ArrayList<>();

        if (req.amountInr() == null || req.amountInr().compareTo(BigDecimal.ONE) < 0) {
            errors.add("amountInr must be at least 1 INR");
        }
        if (req.routeId() == null || req.routeId().isBlank()) {
            errors.add("routeId is required");
        }
        if (req.routeName() == null || req.routeName().isBlank()) {
            errors.add("routeName is required");
        }
        if (req.fxRate() != null && req.fxRate().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("fxRate must be positive");
        }
        if (req.sourceBank() == null || req.sourceBank().isBlank()) {
            errors.add("sourceBank is required");
        }
        if (req.destinationBank() == null || req.destinationBank().isBlank()) {
            errors.add("destinationBank is required");
        }
        if (req.amountInr() != null && req.amountInr().compareTo(new BigDecimal("100")) < 0) {
            errors.add("Minimum sandbox transfer amount is INR 100");
        }

        // Section B: Sender validation (demo/simulation details)
        if (req.senderName() == null || req.senderName().trim().isEmpty()) {
            errors.add("senderName is required");
        }
        if (req.senderAccountRef() == null || req.senderAccountRef().trim().isEmpty()) {
            errors.add("senderAccountRef is required");
        }

        // Section C: US Recipient DTO validation (format syntax validation; not a claim of real account existence)
        if (req.recipientName() == null || req.recipientName().trim().isEmpty()) {
            errors.add("recipientName is required");
        }
        if (req.recipientBankName() == null || req.recipientBankName().trim().isEmpty()) {
            errors.add("recipientBankName is required");
        }
        if (req.recipientAccountNumber() == null || !req.recipientAccountNumber().trim().matches("^\\d{4,17}$")) {
            errors.add("recipientAccountNumber must be between 4 and 17 numeric digits (Note: format validation does not prove account existence)");
        }

        // Reject Indian IFSC codes for US recipient
        if (req.recipientRoutingNumber() != null) {
            String routing = req.recipientRoutingNumber().trim();
            if (routing.matches("^[A-Za-z]{4}0[A-Za-z0-9]{6}$")) {
                errors.add("Invalid US routing identifier: Indian IFSC code (" + routing + ") cannot be used for US recipient banks. Please provide a 9-digit US ABA routing transit number or SWIFT/BIC code.");
            }
        }

        if (req.recipientRoutingNumber() == null ||
                (!req.recipientRoutingNumber().trim().matches("^\\d{9}$")
                        && !req.recipientRoutingNumber().trim().matches("^[A-Za-z0-9]{8}([A-Za-z0-9]{3})?$"))) {
            errors.add("recipientRoutingNumber must be a 9-digit US ABA routing transit number or SWIFT/BIC code (Note: format validation does not prove bank branch existence)");
        }

        return errors;
    }

    private String maskAccountNumber(String account) {
        if (account == null || account.isBlank()) return "****-****-6789";
        String digits = account.replaceAll("\\D", "");
        if (digits.length() <= 4) {
            return "****-****-" + digits;
        }
        return "****-****-" + digits.substring(digits.length() - 4);
    }

    private String maskRoutingNumber(String routing) {
        if (routing == null || routing.isBlank()) return "021*****4";
        String trimmed = routing.trim();
        if (trimmed.length() >= 5) {
            return trimmed.substring(0, 3) + "*****" + trimmed.substring(trimmed.length() - 1);
        }
        return "021*****4";
    }

    private BigDecimal safeDecimal(BigDecimal val) {
        return val != null ? val : BigDecimal.ZERO;
    }

    private String statusHistoryToJson(List<SandboxPaymentResponse.StatusEvent> events) {
        if (events == null || events.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < events.size(); i++) {
            SandboxPaymentResponse.StatusEvent e = events.get(i);
            sb.append("{\"status\":\"").append(e.status())
              .append("\",\"timestamp\":\"").append(e.timestamp())
              .append("\",\"message\":\"").append(escapeJson(e.message())).append("\"}");
            if (i < events.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    /**
     * Executes automatic deterministic status transition for MOCK_SIMULATION mode.
     * Transitions from PROCESSING to SANDBOX_COMPLETED or SANDBOX_FAILED after a configurable delay,
     * without requiring any user click on manual simulation buttons.
     */
    private void scheduleAutomaticMockSimulation(String reference, String mockScenario, String recipientName, String paymentPurpose) {
        if (!"MOCK_SIMULATION".equalsIgnoreCase(sandboxProvider.getProviderMode())) {
            return;
        }

        boolean isFailure = (mockScenario != null && mockScenario.toUpperCase().contains("FAIL"))
                || (recipientName != null && recipientName.toUpperCase().contains("FAIL"))
                || (paymentPurpose != null && paymentPurpose.toUpperCase().contains("FAIL"));

        String targetStatus = isFailure ? "SANDBOX_FAILED" : "SANDBOX_COMPLETED";
        String message = isFailure
                ? "[SANDBOX] Simulated ACH/Fedwire return: destination bank account rejected or closed (Demo Failure Scenario). No real funds were moved."
                : "[SANDBOX] Simulated settlement complete via Fedwire. Illustrative USD credit recorded in demo ledger. No real funds were transferred.";

        CompletableFuture.runAsync(() -> {
            try {
                Optional<CrossBorderTransactionEntity> optTx = crossBorderTxRepository.findByPaymentReference(reference);
                if (optTx.isEmpty()) return;

                CrossBorderTransactionEntity tx = optTx.get();
                String previousStatus = tx.getPaymentStatus();
                // Enforce that only PROCESSING status can transition automatically
                if (!"PROCESSING".equalsIgnoreCase(previousStatus)) {
                    return;
                }

                // Update mock provider in-memory store
                try {
                    sandboxProvider.simulateTransition(reference, targetStatus);
                } catch (Exception ignored) {}

                // Record status event with ACTUAL previous status
                PaymentStatusEventEntity event = new PaymentStatusEventEntity(
                        "EVT-" + UUID.randomUUID().toString().substring(0, 8),
                        reference,
                        previousStatus,
                        targetStatus,
                        "SIMULATION",
                        message,
                        tx.getProviderReference(),
                        LocalDateTime.now()
                );
                event.setBankId(tx.getBankId());
                try {
                    statusEventRepository.save(event);
                } catch (Exception e) {
                    System.err.println("[FinDecision] Could not save auto-sim status event: " + e.getMessage());
                }

                // Update cross_border_transactions
                tx.setPaymentStatus(targetStatus);
                tx.setUpdatedAt(LocalDateTime.now());
                if ("SANDBOX_COMPLETED".equalsIgnoreCase(targetStatus)) {
                    tx.setSettledAt(LocalDateTime.now());
                    tx.setConfirmedRecipientAmount(tx.getEstimatedRecipientAmount());
                } else {
                    tx.setFailedAt(LocalDateTime.now());
                    tx.setFailureReason(message);
                }
                crossBorderTxRepository.save(tx);

                // Update legacy finview_transactions
                updateLegacyStatus(reference, targetStatus, message);

                System.out.println("[FinDecision] Automatic mock simulation finished for " + reference + " [" + previousStatus + " -> " + targetStatus + "]");
            } catch (Exception e) {
                System.err.println("[FinDecision] Auto-simulation error for " + reference + ": " + e.getMessage());
            }
        }, CompletableFuture.delayedExecutor(mockSimulationDelayMs, TimeUnit.MILLISECONDS));
    }
}
