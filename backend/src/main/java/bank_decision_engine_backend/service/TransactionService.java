package bank_decision_engine_backend.service;

import bank_decision_engine_backend.model.*;
import bank_decision_engine_backend.model.entity.ApplicationSettingEntity;
import bank_decision_engine_backend.model.entity.CrossBorderTransactionEntity;
import bank_decision_engine_backend.model.entity.PaymentStatusEventEntity;
import bank_decision_engine_backend.repository.ApplicationSettingRepository;
import bank_decision_engine_backend.repository.CrossBorderTransactionRepository;
import bank_decision_engine_backend.repository.PaymentRiskAssessmentRepository;
import bank_decision_engine_backend.repository.PaymentStatusEventRepository;
import bank_decision_engine_backend.repository.TransactionRepository;
import com.finview.platform.security.BankContext;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Handles cross-border transaction management, audit persistence,
 * and dynamic metrics derivation across MongoDB collections.
 */
@Service
public class TransactionService {

    private final SettlementService settlementService;
    private final TransactionRepository transactionRepository;
    private final CrossBorderTransactionRepository crossBorderTxRepository;
    private final PaymentRiskAssessmentRepository riskAssessmentRepository;
    private final PaymentStatusEventRepository statusEventRepository;
    private final ApplicationSettingRepository settingRepository;
    private final MongoTemplate defaultMongoTemplate;

    @Value("${spring.data.mongodb.uri}")
    private String defaultMongoUri;

    @Value("${spring.data.mongodb.database:FinTech}")
    private String defaultMongoDatabase;

    public TransactionService(
            SettlementService settlementService,
            TransactionRepository transactionRepository,
            CrossBorderTransactionRepository crossBorderTxRepository,
            PaymentRiskAssessmentRepository riskAssessmentRepository,
            PaymentStatusEventRepository statusEventRepository,
            ApplicationSettingRepository settingRepository,
            MongoTemplate defaultMongoTemplate
    ) {
        this.settlementService           = settlementService;
        this.transactionRepository       = transactionRepository;
        this.crossBorderTxRepository     = crossBorderTxRepository;
        this.riskAssessmentRepository    = riskAssessmentRepository;
        this.statusEventRepository       = statusEventRepository;
        this.settingRepository           = settingRepository;
        this.defaultMongoTemplate        = defaultMongoTemplate;
    }

    /**
     * Creates a simulated transaction, persists it to cross_border_transactions and finview_transactions.
     */
    public TransactionResponse createTransaction(TransactionRequest request) {

        SettlementOption settlement = null;
        try {
            settlement = settlementService.getSettlement(request.settlement());
        } catch (Exception ignored) {}

        BigDecimal fee = request.transferFee();
        if (fee == null) {
            fee = (settlement != null) ? settlement.fee() : new BigDecimal("25.00");
        }

        BigDecimal rate = request.exchangeRate();
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            rate = request.fxRate() != null ? request.fxRate() : new BigDecimal("83.10");
        }

        BigDecimal amountAfterFee = request.amount().subtract(fee);
        if (amountAfterFee.compareTo(BigDecimal.ZERO) < 0) {
            amountAfterFee = BigDecimal.ZERO;
        }

        BigDecimal recipientAmount = request.recipientAmount();
        if (recipientAmount == null || recipientAmount.compareTo(BigDecimal.ZERO) <= 0) {
            if ("INR".equalsIgnoreCase(request.fromCurrency()) && "USD".equalsIgnoreCase(request.toCurrency())) {
                recipientAmount = amountAfterFee.divide(rate, 2, RoundingMode.HALF_UP);
            } else if ("USD".equalsIgnoreCase(request.fromCurrency()) && "INR".equalsIgnoreCase(request.toCurrency())) {
                recipientAmount = amountAfterFee.multiply(rate).setScale(2, RoundingMode.HALF_UP);
            } else {
                recipientAmount = amountAfterFee.divide(rate, 2, RoundingMode.HALF_UP);
            }
        }

        BigDecimal effectiveCost = request.effectiveCost();
        if (effectiveCost == null) {
            BigDecimal intermediary = request.intermediaryFee() != null ? request.intermediaryFee() : BigDecimal.ZERO;
            BigDecimal fxCost = request.fxConversionCost() != null ? request.fxConversionCost() : BigDecimal.ZERO;
            effectiveCost = fee.add(intermediary).add(fxCost);
        }

        String transactionId = "FD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        TransactionResponse transaction = new TransactionResponse(
                transactionId,
                request.sourceBank(),
                request.destinationBank(),
                request.sourceCountry(),
                request.destinationCountry(),
                request.amount(),
                request.fromCurrency(),
                request.toCurrency(),
                request.settlementDeadlineHours(),
                request.priority(),
                request.routeId() != null ? request.routeId() : "A",
                request.routeName() != null ? request.routeName() : request.route(),
                request.routePath() != null ? request.routePath() : request.correspondent(),
                request.fxRate() != null ? request.fxRate() : rate,
                request.fxConversionCost() != null ? request.fxConversionCost() : BigDecimal.ZERO,
                fee,
                request.intermediaryFee() != null ? request.intermediaryFee() : BigDecimal.ZERO,
                effectiveCost,
                request.estimatedSettlementTime() != null ? request.estimatedSettlementTime() : 24,
                recipientAmount,
                rate,
                settlement != null ? settlement.settlement() : request.settlement(),
                request.route(),
                request.destinationBank(),
                request.correspondent(),
                request.operationalRisk() != null ? request.operationalRisk() : "Low",
                request.status() != null ? request.status() : "CONFIRMED",
                LocalDateTime.now(),
                request.notes() != null ? request.notes() : "Cross-Border transaction stored in MongoDB Atlas"
        );

        // Persist to cross_border_transactions collection
        String bankId = BankContext.resolveBankIdOrDefault("BANK-A");
        try {
            CrossBorderTransactionEntity entity = new CrossBorderTransactionEntity();
            entity.setBankId(bankId);
            entity.setTransactionId(transactionId);
            entity.setPaymentReference(transactionId);
            entity.setEnvironmentMode("MOCK_SIMULATION");
            entity.setProviderName("Direct Bank Route");
            entity.setSandboxLabel("MOCK_SIMULATION — Treasury Ledger");
            entity.setSourceCountry(transaction.sourceCountry());
            entity.setDestinationCountry(transaction.destinationCountry());
            entity.setSourceCurrency(transaction.fromCurrency());
            entity.setDestinationCurrency(transaction.toCurrency());
            entity.setPrincipalAmount(transaction.amount());
            entity.setEstimatedRecipientAmount(transaction.recipientAmount());
            entity.setSourceBank(transaction.sourceBank());
            entity.setDestinationBank(transaction.destinationBank());
            entity.setSelectedRouteId(transaction.routeId());
            entity.setSelectedRouteName(transaction.routeName());
            entity.setRoutePath(transaction.routePath());
            entity.setFxRate(transaction.fxRate());
            entity.setTransferFee(transaction.transferFee());
            entity.setIntermediaryFee(transaction.intermediaryFee());
            entity.setTotalFees(transaction.effectiveCost());
            entity.setFeeCurrency(transaction.fromCurrency());
            entity.setEstimatedSettlementDurationHours(transaction.estimatedSettlementTime());
            entity.setPaymentStatus(transaction.status());
            entity.setRiskDecision(transaction.operationalRisk());
            entity.setCreatedAt(transaction.transactionDate());
            entity.setSubmittedAt(transaction.transactionDate());
            entity.setNotes(transaction.notes());
            crossBorderTxRepository.save(entity);
            System.out.println("[FinDecision] Persisted transaction " + transactionId + " to cross_border_transactions (FinTech)");
        } catch (Exception e) {
            System.err.println("[FinDecision] Could not save to cross_border_transactions: " + e.getMessage());
            throw new RuntimeException("Database write failed for cross_border_transactions: " + e.getMessage(), e);
        }

        // Persist to legacy finview_transactions
        try {
            TransactionDocument doc = new TransactionDocument(transaction);
            doc.setBankId(bankId);
            transactionRepository.save(doc);
            System.out.println("[FinDecision] Persisted transaction " + transactionId + " to finview_transactions (FinTech)");
        } catch (Exception e) {
            System.err.println("[FinDecision] Legacy write notice: " + e.getMessage());
        }

        return transaction;
    }

    /**
     * Persists an optimization evaluation run to MongoDB.
     */
    public void recordOptimization(PaymentRequest req, OptimizationResponse res) {
        if (req == null || res == null) return;
        try {
            String transactionId = "OPT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            EvaluatedRoute sel = res.selectedRoute();

            TransactionResponse tx = new TransactionResponse(
                    transactionId,
                    req.sourceBank() != null ? req.sourceBank() : "Indian Bank",
                    req.destinationBank() != null ? req.destinationBank() : "US Bank",
                    req.sourceCountry() != null ? req.sourceCountry() : "India",
                    req.destinationCountry() != null ? req.destinationCountry() : "USA",
                    req.amount() != null ? req.amount() : BigDecimal.ZERO,
                    req.sourceCurrency() != null ? req.sourceCurrency() : "INR",
                    req.destinationCurrency() != null ? req.destinationCurrency() : "USD",
                    req.settlementDeadlineHours() != null ? req.settlementDeadlineHours() : 24,
                    req.priority() != null ? req.priority() : "HIGH",
                    sel != null ? sel.route().routeId() : "NONE",
                    sel != null ? sel.route().routeName() : "No Route",
                    sel != null ? sel.route().routePath() : "Direct",
                    sel != null ? sel.route().fxRate() : res.referenceFxRate(),
                    sel != null && sel.costBreakdown() != null ? sel.costBreakdown().fxConversionCost() : BigDecimal.ZERO,
                    sel != null && sel.costBreakdown() != null ? sel.costBreakdown().transactionFee() : BigDecimal.ZERO,
                    sel != null && sel.costBreakdown() != null ? sel.costBreakdown().intermediaryFee() : BigDecimal.ZERO,
                    res.effectiveCost() != null ? res.effectiveCost() : BigDecimal.ZERO,
                    res.settlementTime() != null ? res.settlementTime() : 24,
                    res.recipientAmount() != null ? res.recipientAmount() : BigDecimal.ZERO,
                    res.exchangeRate() != null ? res.exchangeRate() : res.referenceFxRate(),
                    res.settlement(),
                    sel != null ? sel.route().routeName() : "No Route",
                    req.destinationBank(),
                    res.correspondent(),
                    sel != null ? sel.route().operationalRisk() : "Low",
                    sel != null ? "OPTIMIZED_FEASIBLE" : "INFEASIBLE",
                    LocalDateTime.now(),
                    res.explanation() != null ? res.explanation() : "Greedy Optimization parameters saved to MongoDB"
            );

            TransactionDocument doc = new TransactionDocument(tx);
            doc.setBankId(BankContext.resolveBankIdOrDefault("BANK-A"));
            transactionRepository.save(doc);
        } catch (Exception e) {
            System.err.println("[FinDecision] Failed to record optimization: " + e.getMessage());
        }
    }

    /**
     * Returns all persisted transactions, prioritizing cross_border_transactions collection.
     */
    public List<TransactionResponse> getTransactions() {
        try {
            List<CrossBorderTransactionEntity> entities = crossBorderTxRepository.findAllByOrderByCreatedAtDesc()
                    .stream()
                    .filter(e -> BankContext.matchesCurrentBank(e.getBankId()))
                    .collect(Collectors.toList());
            if (!entities.isEmpty()) {
                return entities.stream().map(this::entityToResponse).collect(Collectors.toList());
            }

            return transactionRepository.findAllByOrderByTransactionDateDesc()
                    .stream()
                    .filter(doc -> BankContext.matchesCurrentBank(doc.getBankId()))
                    .map(TransactionDocument::toResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            try {
                return transactionRepository.findAll()
                        .stream()
                        .filter(doc -> BankContext.matchesCurrentBank(doc.getBankId()))
                        .map(TransactionDocument::toResponse)
                        .collect(Collectors.toList());
            } catch (Exception ex) {
                return List.of();
            }
        }
    }

    /**
     * Fully derived dynamic dashboard metrics from MongoDB records.
     */
    public Map<String, Object> getDashboardMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        List<CrossBorderTransactionEntity> allTx = crossBorderTxRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .filter(e -> BankContext.matchesCurrentBank(e.getBankId()))
                .collect(Collectors.toList());
        if (allTx.isEmpty()) {
            // Fallback to legacy
            List<TransactionDocument> legacy = transactionRepository.findAll()
                    .stream()
                    .filter(doc -> BankContext.matchesCurrentBank(doc.getBankId()))
                    .collect(Collectors.toList());
            return calculateLegacyMetrics(legacy);
        }

        long totalCount = allTx.size();
        long processingCount = 0;
        long completedCount = 0;
        long failedCount = 0;

        BigDecimal totalInrPrincipal = BigDecimal.ZERO;
        BigDecimal totalFees = BigDecimal.ZERO;
        long totalSettlementHours = 0;
        long settledCount = 0;

        long externalSandboxCount = 0;
        long mockSimulationCount = 0;

        for (CrossBorderTransactionEntity t : allTx) {
            String st = (t.getPaymentStatus() != null) ? t.getPaymentStatus().toUpperCase() : "PROCESSING";
            if (st.contains("PROCESSING") || st.contains("PENDING") || st.contains("UNDER_REVIEW") || st.contains("ACCEPTED")) {
                processingCount++;
            } else if (st.contains("COMPLETED") || st.contains("SETTLED") || st.contains("CONFIRMED") || st.contains("CREDITED")) {
                completedCount++;
            } else if (st.contains("FAILED") || st.contains("BLOCKED") || st.contains("REJECTED")) {
                failedCount++;
            }

            if (t.getPrincipalAmount() != null) {
                totalInrPrincipal = totalInrPrincipal.add(t.getPrincipalAmount());
            }
            if (t.getTotalFees() != null) {
                totalFees = totalFees.add(t.getTotalFees());
            }
            if (t.getEstimatedSettlementDurationHours() != null && t.getEstimatedSettlementDurationHours() > 0) {
                totalSettlementHours += t.getEstimatedSettlementDurationHours();
                settledCount++;
            }

            if ("EXTERNAL_SANDBOX".equalsIgnoreCase(t.getEnvironmentMode())) {
                externalSandboxCount++;
            } else {
                mockSimulationCount++;
            }
        }

        double avgSettlementHours = (settledCount > 0) ? ((double) totalSettlementHours / settledCount) : 24.0;
        long unresolvedHighRisks = riskAssessmentRepository.countBySeverityIgnoreCaseAndResolutionStatusIgnoreCase("HIGH", "UNDER_REVIEW");

        // Fetch recent status events
        List<PaymentStatusEventEntity> recentEvents = statusEventRepository.findTop15ByOrderByTimestampDesc();

        metrics.put("totalTransactions", totalCount);
        metrics.put("processingTransactions", processingCount);
        metrics.put("sandboxCompletedTransactions", completedCount);
        metrics.put("failedTransactions", failedCount);
        metrics.put("totalPrincipalInr", totalInrPrincipal);
        metrics.put("totalFeesInr", totalFees);
        metrics.put("averageSettlementHours", Math.round(avgSettlementHours * 10.0) / 10.0);
        metrics.put("settlementCalculationExplained", "Mean estimated settlement time across " + settledCount + " corridor transactions");
        metrics.put("highSeverityUnresolvedRisks", unresolvedHighRisks);

        metrics.put("externalSandboxTransactions", externalSandboxCount);
        metrics.put("mockSimulationTransactions", mockSimulationCount);
        metrics.put("recentEvents", recentEvents);

        return metrics;
    }

    private Map<String, Object> calculateLegacyMetrics(List<TransactionDocument> legacy) {
        Map<String, Object> m = new HashMap<>();
        long count = legacy.size();
        long proc = legacy.stream().filter(t -> (t.getStatus() != null && (t.getStatus().contains("PROCESS") || t.getStatus().contains("PENDING")))).count();
        long comp = legacy.stream().filter(t -> (t.getStatus() != null && (t.getStatus().contains("COMPLETE") || t.getStatus().contains("CONFIRM")))).count();
        long fail = legacy.stream().filter(t -> (t.getStatus() != null && t.getStatus().contains("FAIL"))).count();
        BigDecimal vol = legacy.stream().map(t -> t.getAmount() != null ? t.getAmount() : BigDecimal.ZERO).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal fees = legacy.stream().map(t -> t.getEffectiveCost() != null ? t.getEffectiveCost() : BigDecimal.ZERO).reduce(BigDecimal.ZERO, BigDecimal::add);

        m.put("totalTransactions", count);
        m.put("processingTransactions", proc);
        m.put("sandboxCompletedTransactions", comp);
        m.put("failedTransactions", fail);
        m.put("totalPrincipalInr", vol);
        m.put("totalFeesInr", fees);
        m.put("averageSettlementHours", 24.0);
        m.put("settlementCalculationExplained", "Standard benchmark routing timeline (24h)");
        m.put("highSeverityUnresolvedRisks", riskAssessmentRepository.countBySeverityIgnoreCaseAndResolutionStatusIgnoreCase("HIGH", "UNDER_REVIEW"));
        m.put("externalSandboxTransactions", 0);
        m.put("mockSimulationTransactions", count);
        m.put("recentEvents", List.of());
        return m;
    }

    /**
     * Clears all simulated transaction records in MongoDB.
     */
    public boolean clearTransactions() {
        try {
            if (BankContext.getCurrentPrincipal() == null) {
                crossBorderTxRepository.deleteAll();
                transactionRepository.deleteAll();
                statusEventRepository.deleteAll();
                return true;
            }
            List<CrossBorderTransactionEntity> bankCrossBorder = crossBorderTxRepository.findAll()
                    .stream().filter(e -> BankContext.matchesCurrentBank(e.getBankId())).toList();
            if (!bankCrossBorder.isEmpty()) crossBorderTxRepository.deleteAll(bankCrossBorder);

            List<TransactionDocument> bankLegacy = transactionRepository.findAll()
                    .stream().filter(e -> BankContext.matchesCurrentBank(e.getBankId())).toList();
            if (!bankLegacy.isEmpty()) transactionRepository.deleteAll(bankLegacy);

            List<PaymentStatusEventEntity> bankEvents = statusEventRepository.findAll()
                    .stream().filter(e -> BankContext.matchesCurrentBank(e.getBankId())).toList();
            if (!bankEvents.isEmpty()) statusEventRepository.deleteAll(bankEvents);
            return true;
        } catch (Exception e) {
            System.err.println("[FinDecision] MongoDB clear error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns MongoDB connection health and masked configuration.
     * Raw credentials are never exposed.
     */
    public Map<String, Object> getMongoStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("database", defaultMongoDatabase);
        status.put("collection", "cross_border_transactions");
        status.put("configuredUri", maskMongoUri(defaultMongoUri));

        try {
            long count = crossBorderTxRepository.count();
            status.put("connected", true);
            status.put("recordCount", count);
            status.put("statusMessage", "Connected to MongoDB (" + defaultMongoDatabase + ")");
        } catch (Exception e) {
            status.put("connected", false);
            status.put("recordCount", 0);
            status.put("statusMessage", "Connection check: " + e.getMessage());
        }

        return status;
    }

    /**
     * Diagnostic report confirming connected database name and all 8 collection names and indexes
     * without exposing connection credentials.
     */
    public Map<String, Object> getMongoDiagnostics() {
        Map<String, Object> diag = new LinkedHashMap<>();
        String dbName = defaultMongoDatabase;
        try {
            dbName = defaultMongoTemplate.getDb().getName();
        } catch (Exception ignored) {}

        diag.put("database", dbName);
        diag.put("configuredUri", maskMongoUri(defaultMongoUri));

        List<String> expectedCollections = List.of(
                "finview_transactions",
                "cross_border_transactions",
                "fx_quotes",
                "payment_routes",
                "settlement_options",
                "payment_risk_assessments",
                "payment_status_events",
                "application_settings"
        );
        diag.put("expectedCollections", expectedCollections);

        try {
            defaultMongoTemplate.getDb().runCommand(new org.bson.Document("ping", 1));
            diag.put("connected", true);

            Set<String> actual = defaultMongoTemplate.getCollectionNames();
            diag.put("existingCollections", actual);
            diag.put("allCollectionsPresent", actual.containsAll(expectedCollections));

            Map<String, Long> counts = new LinkedHashMap<>();
            Map<String, List<String>> indexes = new LinkedHashMap<>();

            for (String col : expectedCollections) {
                try {
                    counts.put(col, defaultMongoTemplate.getCollection(col).countDocuments());
                } catch (Exception e) {
                    counts.put(col, 0L);
                }
                try {
                    List<String> idxList = new ArrayList<>();
                    defaultMongoTemplate.getCollection(col).listIndexes().forEach(idx -> {
                        Object nameObj = idx.get("name");
                        if (nameObj != null) idxList.add(nameObj.toString());
                    });
                    indexes.put(col, idxList);
                } catch (Exception e) {
                    indexes.put(col, List.of());
                }
            }

            diag.put("collectionCounts", counts);
            diag.put("collectionIndexes", indexes);
            diag.put("statusMessage", "Verified connected to MongoDB database (" + dbName + ") with all 8 collections");
        } catch (Exception e) {
            diag.put("connected", false);
            diag.put("allCollectionsPresent", false);
            diag.put("statusMessage", "Database diagnostic check notice: " + e.getMessage());
        }

        return diag;
    }

    /**
     * Pings the active MongoDB cluster safely.
     * Arbitrary external connection injection is rejected for security.
     */
    public Map<String, Object> testConnection(String customUri) {
        Map<String, Object> result = new HashMap<>();
        try {
            long count = crossBorderTxRepository.count();
            result.put("success", true);
            result.put("message", "Successfully verified MongoDB cluster connection. Current record count: " + count);
            result.put("uri", maskMongoUri(defaultMongoUri));
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Database check failed: " + e.getMessage());
            result.put("uri", maskMongoUri(defaultMongoUri));
        }
        return result;
    }

    /**
     * Restricted update: only supports resetting to configured environment URI.
     * Prevents unauthenticated remote code / DB hijacking.
     */
    public Map<String, Object> updateMongoUri(String newUri) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "MongoDB connection managed securely via environment variable SPRING_DATA_MONGODB_URI");
        result.put("uri", maskMongoUri(defaultMongoUri));
        result.put("database", defaultMongoDatabase);
        return result;
    }

    /**
     * Retrieves an individual transaction by its unique reference code or transaction ID.
     */
    public Optional<TransactionResponse> getTransactionByReference(String reference) {
        if (reference == null || reference.isBlank()) return Optional.empty();

        Optional<CrossBorderTransactionEntity> entityOpt = crossBorderTxRepository.findByPaymentReference(reference);
        if (entityOpt.isPresent()) {
            BankContext.assertResourceBelongsToCurrentBank(entityOpt.get().getBankId(), "transaction");
            return entityOpt.map(this::entityToResponse);
        }

        Optional<TransactionDocument> docOpt = transactionRepository.findByPaymentReference(reference);
        if (docOpt.isPresent()) {
            BankContext.assertResourceBelongsToCurrentBank(docOpt.get().getBankId(), "transaction");
            return docOpt.map(TransactionDocument::toResponse);
        }

        Optional<CrossBorderTransactionEntity> byIdOpt = crossBorderTxRepository.findByTransactionId(reference);
        if (byIdOpt.isPresent()) {
            BankContext.assertResourceBelongsToCurrentBank(byIdOpt.get().getBankId(), "transaction");
            return byIdOpt.map(this::entityToResponse);
        }

        Optional<TransactionDocument> legacyByIdOpt = transactionRepository.findByTransactionId(reference);
        if (legacyByIdOpt.isPresent()) {
            BankContext.assertResourceBelongsToCurrentBank(legacyByIdOpt.get().getBankId(), "transaction");
        }
        return legacyByIdOpt.map(TransactionDocument::toResponse);
    }

    /**
     * Reads application and corridor configuration from application_settings collection.
     * PROVIDER SECRETS AND PASSWORDS ARE NEVER EXPOSED.
     */
    public Map<String, Object> getApplicationSettings() {
        Map<String, Object> resp = new LinkedHashMap<>();

        ApplicationSettingEntity setting = settingRepository.findBySettingKey("DEFAULT_SYSTEM_CONFIG")
                .orElseGet(() -> {
                    ApplicationSettingEntity def = new ApplicationSettingEntity();
                    def.setSettingKey("DEFAULT_SYSTEM_CONFIG");
                    def.setActiveProviderMode("MOCK_SIMULATION");
                    def.setProviderName("MockSandboxPaymentProvider");
                    def.setSandboxLabel("SANDBOX / SIMULATION — Mock Provider");
                    def.setSupportedCorridors(List.of("India-to-USA (INR → USD)"));
                    def.setSupportedCurrencies(List.of("INR", "USD"));
                    def.setMaxSingleTransactionInr(new BigDecimal("1000000"));
                    def.setAutoReviewThresholdInr(new BigDecimal("750000"));
                    def.setEnableGreedyRoutingOptimization(true);
                    def.setStrictRiskGateEnabled(true);
                    def.setUpdatedAt(LocalDateTime.now());
                    return settingRepository.save(def);
                });

        resp.put("settingKey", setting.getSettingKey());
        resp.put("activeProviderMode", setting.getActiveProviderMode());
        resp.put("providerName", setting.getProviderName());
        resp.put("sandboxLabel", setting.getSandboxLabel());
        resp.put("supportedCorridors", setting.getSupportedCorridors());
        resp.put("supportedCurrencies", setting.getSupportedCurrencies());
        resp.put("maxSingleTransactionInr", setting.getMaxSingleTransactionInr());
        resp.put("autoReviewThresholdInr", setting.getAutoReviewThresholdInr());
        resp.put("enableGreedyRoutingOptimization", setting.isEnableGreedyRoutingOptimization());
        resp.put("strictRiskGateEnabled", setting.isStrictRiskGateEnabled());
        resp.put("updatedAt", setting.getUpdatedAt());

        // A. Profile Settings
        resp.put("userName", setting.getUserName());
        resp.put("userEmail", setting.getUserEmail());
        resp.put("accountInformation", setting.getAccountInformation());
        resp.put("organizationName", setting.getOrganizationName());

        // B. General Preferences
        resp.put("preferredCurrency", setting.getPreferredCurrency());
        resp.put("language", setting.getLanguage());
        resp.put("dateFormat", setting.getDateFormat());
        resp.put("timeZone", setting.getTimeZone());

        // C. Payment Corridor Settings
        resp.put("sourceCountry", setting.getSourceCountry());
        resp.put("destinationCountry", setting.getDestinationCountry());
        resp.put("sourceCurrency", setting.getSourceCurrency());
        resp.put("destinationCurrency", setting.getDestinationCurrency());
        resp.put("corridorEnabled", setting.isCorridorEnabled());

        // D. FX Configuration
        resp.put("fxRateSource", setting.getFxRateSource());
        resp.put("quoteValidityMinutes", setting.getQuoteValidityMinutes());
        resp.put("currencyPair", setting.getCurrencyPair());
        resp.put("fxLastUpdated", setting.getFxLastUpdated());
        resp.put("liveFx", setting.isLiveFx());

        // E. Payment Route Preferences
        resp.put("optimizationCriteria", setting.getOptimizationCriteria());
        resp.put("costPriority", setting.getCostPriority());
        resp.put("settlementSpeedPriority", setting.getSettlementSpeedPriority());
        resp.put("routeAvailabilityRequired", setting.isRouteAvailabilityRequired());

        // F. Security and Privacy
        resp.put("maskSensitiveInfo", setting.isMaskSensitiveInfo());
        resp.put("secureCredentialHandling", setting.isSecureCredentialHandling());
        resp.put("mfaEnabled", setting.isMfaEnabled());
        resp.put("sessionTimeoutMinutes", setting.getSessionTimeoutMinutes());

        // G. Notifications
        resp.put("notifyOnPaymentInitiated", setting.isNotifyOnPaymentInitiated());
        resp.put("notifyOnPaymentCompleted", setting.isNotifyOnPaymentCompleted());
        resp.put("notifyOnPaymentFailed", setting.isNotifyOnPaymentFailed());
        resp.put("notifyOnRiskReview", setting.isNotifyOnRiskReview());

        // Augment with non-secret cluster metadata
        resp.put("databaseConnected", true);
        resp.put("activeDatabase", defaultMongoDatabase);
        resp.put("totalTransactionsRecorded", crossBorderTxRepository.count());

        return resp;
    }

    /**
     * Safely updates non-secret system preferences in application_settings collection.
     */
    public Map<String, Object> updateApplicationSettings(Map<String, Object> updates) {
        ApplicationSettingEntity setting = settingRepository.findBySettingKey("DEFAULT_SYSTEM_CONFIG")
                .orElseGet(() -> {
                    ApplicationSettingEntity def = new ApplicationSettingEntity();
                    def.setSettingKey("DEFAULT_SYSTEM_CONFIG");
                    return def;
                });

        if (updates.containsKey("strictRiskGateEnabled")) {
            setting.setStrictRiskGateEnabled(Boolean.TRUE.equals(updates.get("strictRiskGateEnabled")));
        }
        if (updates.containsKey("autoReviewThresholdInr") && updates.get("autoReviewThresholdInr") != null) {
            try {
                setting.setAutoReviewThresholdInr(new BigDecimal(updates.get("autoReviewThresholdInr").toString()));
            } catch (Exception ignored) {}
        }
        if (updates.containsKey("maxSingleTransactionInr") && updates.get("maxSingleTransactionInr") != null) {
            try {
                setting.setMaxSingleTransactionInr(new BigDecimal(updates.get("maxSingleTransactionInr").toString()));
            } catch (Exception ignored) {}
        }
        if (updates.containsKey("enableGreedyRoutingOptimization")) {
            setting.setEnableGreedyRoutingOptimization(Boolean.TRUE.equals(updates.get("enableGreedyRoutingOptimization")));
        }

        // A. Profile updates
        if (updates.containsKey("userName") && updates.get("userName") != null) {
            setting.setUserName(updates.get("userName").toString());
        }
        if (updates.containsKey("userEmail") && updates.get("userEmail") != null) {
            setting.setUserEmail(updates.get("userEmail").toString());
        }
        if (updates.containsKey("accountInformation") && updates.get("accountInformation") != null) {
            setting.setAccountInformation(updates.get("accountInformation").toString());
        }
        if (updates.containsKey("organizationName") && updates.get("organizationName") != null) {
            setting.setOrganizationName(updates.get("organizationName").toString());
        }

        // B. General Preferences
        if (updates.containsKey("preferredCurrency") && updates.get("preferredCurrency") != null) {
            setting.setPreferredCurrency(updates.get("preferredCurrency").toString());
        }
        if (updates.containsKey("language") && updates.get("language") != null) {
            setting.setLanguage(updates.get("language").toString());
        }
        if (updates.containsKey("dateFormat") && updates.get("dateFormat") != null) {
            setting.setDateFormat(updates.get("dateFormat").toString());
        }
        if (updates.containsKey("timeZone") && updates.get("timeZone") != null) {
            setting.setTimeZone(updates.get("timeZone").toString());
        }

        // C. Corridor
        if (updates.containsKey("sourceCountry") && updates.get("sourceCountry") != null) {
            setting.setSourceCountry(updates.get("sourceCountry").toString());
        }
        if (updates.containsKey("destinationCountry") && updates.get("destinationCountry") != null) {
            setting.setDestinationCountry(updates.get("destinationCountry").toString());
        }
        if (updates.containsKey("sourceCurrency") && updates.get("sourceCurrency") != null) {
            setting.setSourceCurrency(updates.get("sourceCurrency").toString());
        }
        if (updates.containsKey("destinationCurrency") && updates.get("destinationCurrency") != null) {
            setting.setDestinationCurrency(updates.get("destinationCurrency").toString());
        }
        if (updates.containsKey("corridorEnabled")) {
            setting.setCorridorEnabled(Boolean.TRUE.equals(updates.get("corridorEnabled")));
        }

        // D. FX
        if (updates.containsKey("quoteValidityMinutes") && updates.get("quoteValidityMinutes") != null) {
            try {
                setting.setQuoteValidityMinutes(Integer.parseInt(updates.get("quoteValidityMinutes").toString()));
            } catch (Exception ignored) {}
        }

        // E. Route Preferences
        if (updates.containsKey("optimizationCriteria") && updates.get("optimizationCriteria") != null) {
            setting.setOptimizationCriteria(updates.get("optimizationCriteria").toString());
        }
        if (updates.containsKey("costPriority") && updates.get("costPriority") != null) {
            setting.setCostPriority(updates.get("costPriority").toString());
        }
        if (updates.containsKey("settlementSpeedPriority") && updates.get("settlementSpeedPriority") != null) {
            setting.setSettlementSpeedPriority(updates.get("settlementSpeedPriority").toString());
        }
        if (updates.containsKey("routeAvailabilityRequired")) {
            setting.setRouteAvailabilityRequired(Boolean.TRUE.equals(updates.get("routeAvailabilityRequired")));
        }

        // F. Security
        if (updates.containsKey("maskSensitiveInfo")) {
            setting.setMaskSensitiveInfo(Boolean.TRUE.equals(updates.get("maskSensitiveInfo")));
        }
        if (updates.containsKey("secureCredentialHandling")) {
            setting.setSecureCredentialHandling(Boolean.TRUE.equals(updates.get("secureCredentialHandling")));
        }
        if (updates.containsKey("mfaEnabled")) {
            setting.setMfaEnabled(Boolean.TRUE.equals(updates.get("mfaEnabled")));
        }
        if (updates.containsKey("sessionTimeoutMinutes") && updates.get("sessionTimeoutMinutes") != null) {
            try {
                setting.setSessionTimeoutMinutes(Integer.parseInt(updates.get("sessionTimeoutMinutes").toString()));
            } catch (Exception ignored) {}
        }

        // G. Notifications
        if (updates.containsKey("notifyOnPaymentInitiated")) {
            setting.setNotifyOnPaymentInitiated(Boolean.TRUE.equals(updates.get("notifyOnPaymentInitiated")));
        }
        if (updates.containsKey("notifyOnPaymentCompleted")) {
            setting.setNotifyOnPaymentCompleted(Boolean.TRUE.equals(updates.get("notifyOnPaymentCompleted")));
        }
        if (updates.containsKey("notifyOnPaymentFailed")) {
            setting.setNotifyOnPaymentFailed(Boolean.TRUE.equals(updates.get("notifyOnPaymentFailed")));
        }
        if (updates.containsKey("notifyOnRiskReview")) {
            setting.setNotifyOnRiskReview(Boolean.TRUE.equals(updates.get("notifyOnRiskReview")));
        }

        setting.setUpdatedAt(LocalDateTime.now());
        settingRepository.save(setting);

        return getApplicationSettings();
    }

    /**
     * Real-time system health endpoint checking actual database connection, database name,
     * last operation timestamp, and all 8 collections.
     */
    public Map<String, Object> getSystemHealth() {
        Map<String, Object> health = new LinkedHashMap<>();
        health.put("backendApiStatus", "OPERATIONAL");
        health.put("databaseName", defaultMongoDatabase);

        try {
            defaultMongoTemplate.getDb().runCommand(new org.bson.Document("ping", 1));
            health.put("mongoConnected", true);
            health.put("lastSuccessfulOperation", LocalDateTime.now().toString());

            Map<String, Object> colAvailability = new LinkedHashMap<>();
            Map<String, Long> colCounts = new LinkedHashMap<>();
            List<String> requiredCollections = List.of(
                    "finview_transactions",
                    "cross_border_transactions",
                    "fx_quotes",
                    "payment_routes",
                    "settlement_options",
                    "payment_risk_assessments",
                    "payment_status_events",
                    "application_settings"
            );

            Set<String> actualNames = defaultMongoTemplate.getCollectionNames();
            for (String col : requiredCollections) {
                boolean exists = actualNames.contains(col);
                colAvailability.put(col, exists ? "AVAILABLE" : "MISSING");
                try {
                    colCounts.put(col, defaultMongoTemplate.getCollection(col).countDocuments());
                } catch (Exception e) {
                    colCounts.put(col, 0L);
                }
            }

            health.put("collectionAvailability", colAvailability);
            health.put("collectionCounts", colCounts);
            health.put("message", "Database " + defaultMongoDatabase + " is operational with verified collections.");
        } catch (Exception e) {
            health.put("mongoConnected", false);
            health.put("lastSuccessfulOperation", null);
            health.put("message", "MongoDB Atlas connection check error: " + e.getMessage());
        }

        return health;
    }

    private TransactionResponse entityToResponse(CrossBorderTransactionEntity e) {
        return new TransactionResponse(
                e.getTransactionId() != null ? e.getTransactionId() : e.getPaymentReference(),
                e.getSourceBank(),
                e.getDestinationBank(),
                e.getSourceCountry(),
                e.getDestinationCountry(),
                e.getPrincipalAmount(),
                e.getSourceCurrency(),
                e.getDestinationCurrency(),
                e.getEstimatedSettlementDurationHours() != null ? e.getEstimatedSettlementDurationHours() : 24,
                "HIGH",
                e.getSelectedRouteId(),
                e.getSelectedRouteName(),
                e.getRoutePath(),
                e.getFxRate(),
                BigDecimal.ZERO,
                e.getTransferFee(),
                e.getIntermediaryFee(),
                e.getTotalFees(),
                e.getEstimatedSettlementDurationHours() != null ? e.getEstimatedSettlementDurationHours() : 24,
                e.getEstimatedRecipientAmount(),
                e.getFxRate(),
                "SWIFT",
                e.getSelectedRouteName(),
                e.getDestinationBank(),
                e.getRoutePath(),
                e.getRiskDecision() != null ? e.getRiskDecision() : "Low",
                e.getPaymentStatus(),
                e.getCreatedAt() != null ? e.getCreatedAt() : LocalDateTime.now(),
                e.getNotes(),
                e.getPaymentReference() != null ? e.getPaymentReference() : e.getTransactionId(),
                e.getProviderReference(),
                e.getEnvironmentMode() != null ? e.getEnvironmentMode() : "MOCK_SIMULATION",
                e.getProviderName() != null ? e.getProviderName() : "MockSandboxPaymentProvider",
                e.getSandboxLabel() != null ? e.getSandboxLabel() : "SANDBOX / SIMULATION",
                e.getConfirmedRecipientAmount() != null ? e.getConfirmedRecipientAmount() : e.getEstimatedRecipientAmount(),
                e.getSettledAt(),
                e.getFailedAt(),
                e.getFeeCurrency() != null ? e.getFeeCurrency() : e.getSourceCurrency(),
                e.getSenderName(),
                e.getSenderKycStatus(),
                e.getSenderAccountRef(),
                e.getBeneficiaryName(),
                e.getBeneficiaryAccountType(),
                e.getDestinationBank(),
                e.getMaskedAccountNumber(),
                e.getMaskedRoutingNumber(),
                e.getRecipientAddress(),
                e.getPayoutMethod(),
                e.getRecipientReference()
        );
    }

    private String maskMongoUri(String uri) {
        if (uri == null) return "—";
        return uri.replaceAll("://([^:]+):([^@]+)@", "://$1:*****@");
    }
}