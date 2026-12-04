package bank_decision_engine_backend.config;

import bank_decision_engine_backend.model.PaymentRoute;
import bank_decision_engine_backend.model.SettlementOption;
import bank_decision_engine_backend.model.TransactionDocument;
import bank_decision_engine_backend.model.entity.*;
import bank_decision_engine_backend.repository.*;
import bank_decision_engine_backend.service.CrossBorderPaymentService;
import bank_decision_engine_backend.service.SettlementService;
import org.bson.Document;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Verifies MongoDB Atlas database connection, ensures all 8 independent collections exist,
 * builds required indexes, and safely seeds demo configuration:
 * 1. finview_transactions (preserved legacy transaction collection)
 * 2. cross_border_transactions
 * 3. fx_quotes
 * 4. payment_routes
 * 5. settlement_options
 * 6. payment_risk_assessments
 * 7. payment_status_events
 * 8. application_settings
 */
@Component
public class MongoDataInitializer implements CommandLineRunner {

    public static final List<String> REQUIRED_COLLECTIONS = List.of(
            "finview_transactions",
            "cross_border_transactions",
            "fx_quotes",
            "payment_routes",
            "settlement_options",
            "payment_risk_assessments",
            "payment_status_events",
            "application_settings"
    );

    private final PaymentRouteRepository routeRepository;
    private final SettlementOptionRepository settlementRepository;
    private final PaymentRiskAssessmentRepository riskRepository;
    private final ApplicationSettingRepository settingRepository;
    private final CrossBorderTransactionRepository transactionRepository;
    private final CrossBorderPaymentService paymentService;
    private final SettlementService settlementService;
    private final MongoTemplate mongoTemplate;

    public MongoDataInitializer(
            PaymentRouteRepository routeRepository,
            SettlementOptionRepository settlementRepository,
            PaymentRiskAssessmentRepository riskRepository,
            ApplicationSettingRepository settingRepository,
            CrossBorderTransactionRepository transactionRepository,
            CrossBorderPaymentService paymentService,
            SettlementService settlementService,
            MongoTemplate mongoTemplate
    ) {
        this.routeRepository = routeRepository;
        this.settlementRepository = settlementRepository;
        this.riskRepository = riskRepository;
        this.settingRepository = settingRepository;
        this.transactionRepository = transactionRepository;
        this.paymentService = paymentService;
        this.settlementService = settlementService;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            verifyConnectionAndEnsureCollections();
            createRequiredIndexes();
            initRoutes();
            initSettlementOptions();
            initSettings();
            initBaselineRisks();
            migrateLegacyTransactions();
        } catch (Exception e) {
            System.err.println("[FinDecision][DataInitializer] Non-fatal init notice: " + e.getMessage());
        }
    }

    private void verifyConnectionAndEnsureCollections() {
        try {
            // Safe ping verification without logging connection secrets
            mongoTemplate.getDb().runCommand(new Document("ping", 1));
            String dbName = mongoTemplate.getDb().getName();
            System.out.println("[FinDecision] Connected to MongoDB database: " + dbName);

            for (String col : REQUIRED_COLLECTIONS) {
                if (!mongoTemplate.collectionExists(col)) {
                    mongoTemplate.createCollection(col);
                    System.out.println("[FinDecision] Explicitly created missing collection: " + col);
                } else {
                    System.out.println("[FinDecision] Verified existing collection: " + col);
                }
            }

            Set<String> actualCollections = mongoTemplate.getCollectionNames();
            System.out.println("[FinDecision] All 8 verified collections present in '" + dbName + "': " + actualCollections);
        } catch (Exception e) {
            System.err.println("[FinDecision] Collection verification notice: " + e.getMessage());
        }
    }

    private void createRequiredIndexes() {
        try {
            // 1. cross_border_transactions
            mongoTemplate.indexOps("cross_border_transactions")
                    .ensureIndex(new Index().on("paymentReference", Sort.Direction.ASC).unique());
            mongoTemplate.indexOps("cross_border_transactions")
                    .ensureIndex(new Index().on("transactionId", Sort.Direction.ASC));
            mongoTemplate.indexOps("cross_border_transactions")
                    .ensureIndex(new Index().on("createdAt", Sort.Direction.DESC));
            mongoTemplate.indexOps("cross_border_transactions")
                    .ensureIndex(new Index().on("paymentStatus", Sort.Direction.ASC));

            // 2. fx_quotes
            mongoTemplate.indexOps("fx_quotes")
                    .ensureIndex(new Index().on("quoteId", Sort.Direction.ASC).unique());
            mongoTemplate.indexOps("fx_quotes")
                    .ensureIndex(new Index().on("providerReference", Sort.Direction.ASC));
            mongoTemplate.indexOps("fx_quotes")
                    .ensureIndex(new Index().on("createdAt", Sort.Direction.DESC));

            // 3. payment_status_events
            mongoTemplate.indexOps("payment_status_events")
                    .ensureIndex(new Index().on("transactionReference", Sort.Direction.ASC));
            mongoTemplate.indexOps("payment_status_events")
                    .ensureIndex(new Index().on("timestamp", Sort.Direction.DESC));

            // 4. finview_transactions
            mongoTemplate.indexOps("finview_transactions")
                    .ensureIndex(new Index().on("paymentReference", Sort.Direction.ASC));
            mongoTemplate.indexOps("finview_transactions")
                    .ensureIndex(new Index().on("transactionId", Sort.Direction.ASC));
            mongoTemplate.indexOps("finview_transactions")
                    .ensureIndex(new Index().on("transactionDate", Sort.Direction.DESC));

            // 5. payment_risk_assessments
            mongoTemplate.indexOps("payment_risk_assessments")
                    .ensureIndex(new Index().on("assessmentId", Sort.Direction.ASC).unique());
            mongoTemplate.indexOps("payment_risk_assessments")
                    .ensureIndex(new Index().on("transactionReference", Sort.Direction.ASC));
            mongoTemplate.indexOps("payment_risk_assessments")
                    .ensureIndex(new Index().on("assessmentTimestamp", Sort.Direction.DESC));

            // 6. application_settings
            mongoTemplate.indexOps("application_settings")
                    .ensureIndex(new Index().on("settingKey", Sort.Direction.ASC).unique());

            // 7. payment_routes
            mongoTemplate.indexOps("payment_routes")
                    .ensureIndex(new Index().on("routeId", Sort.Direction.ASC).unique());

            // 8. settlement_options
            mongoTemplate.indexOps("settlement_options")
                    .ensureIndex(new Index().on("settlementName", Sort.Direction.ASC).unique());

            System.out.println("[FinDecision] Verified indexes for all 8 collections in database");
        } catch (Exception e) {
            System.err.println("[FinDecision] Index creation notice: " + e.getMessage());
        }
    }

    private void initRoutes() {
        if (routeRepository.count() == 0) {
            List<PaymentRoute> defaultRoutes = paymentService.getDefaultRoutes();
            for (PaymentRoute r : defaultRoutes) {
                PaymentRouteEntity entity = new PaymentRouteEntity();
                entity.setRouteId(r.routeId());
                entity.setRouteName(r.routeName());
                entity.setSourceBank(r.sourceBank());
                entity.setDestinationBank(r.destinationBank());
                entity.setIntermediaryBanks(r.intermediaryBanks());
                entity.setRoutePath(r.routePath());
                entity.setSourceCurrency(r.sourceCurrency());
                entity.setDestinationCurrency(r.destinationCurrency());
                entity.setFxRate(r.fxRate());
                entity.setTransactionFee(r.transactionFee());
                entity.setIntermediaryFee(r.intermediaryFee());
                entity.setEstimatedSettlementTimeHours(r.estimatedSettlementTime());
                entity.setRouteCapacity(r.routeCapacity());
                entity.setAvailable(r.available());
                entity.setOperationalRisk(r.operationalRisk());
                entity.setUpdatedAt(LocalDateTime.now());
                routeRepository.save(entity);
            }
            System.out.println("[FinDecision] Seeded " + defaultRoutes.size() + " routes into payment_routes collection");
        }
    }

    private void initSettlementOptions() {
        if (settlementRepository.count() == 0) {
            List<SettlementOption> options = settlementService.getSettlementOptions();
            for (SettlementOption opt : options) {
                SettlementOptionEntity entity = new SettlementOptionEntity(
                        opt.settlement(),
                        opt.description(),
                        opt.fee(),
                        opt.feeCurrency(),
                        opt.estimatedDays(),
                        "17:00 UTC",
                        true
                );
                settlementRepository.save(entity);
            }
            System.out.println("[FinDecision] Seeded " + options.size() + " settlement options into settlement_options collection");
        }
    }

    private void initSettings() {
        if (settingRepository.findBySettingKey("DEFAULT_SYSTEM_CONFIG").isEmpty()) {
            ApplicationSettingEntity config = new ApplicationSettingEntity();
            config.setSettingKey("DEFAULT_SYSTEM_CONFIG");
            // Mode defaults to MOCK_SIMULATION unless external sandbox credentials are provided
            config.setActiveProviderMode("MOCK_SIMULATION");
            config.setProviderName("Wise Sandbox / Mock Provider");
            config.setSandboxLabel("SANDBOX / SIMULATION — Demonstration Mode (No real money transferred)");
            config.setSupportedCorridors(List.of("India-to-USA (INR → USD)", "India-to-UK (INR → GBP)", "India-to-EU (INR → EUR)"));
            config.setSupportedCurrencies(List.of("INR", "USD", "EUR", "GBP"));
            config.setMaxSingleTransactionInr(new BigDecimal("5000000"));
            config.setAutoReviewThresholdInr(new BigDecimal("1000000"));
            config.setEnableGreedyRoutingOptimization(true);
            config.setStrictRiskGateEnabled(true);
            config.setUpdatedAt(LocalDateTime.now());
            settingRepository.save(config);
            System.out.println("[FinDecision] Seeded system config in application_settings collection");
        }
    }

    private void initBaselineRisks() {
        if (riskRepository.count() == 0) {
            PaymentRiskAssessmentEntity r1 = new PaymentRiskAssessmentEntity();
            r1.setAssessmentId("RISK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            r1.setTransactionReference("SBX-INIT-01");
            r1.setRuleId("RULE-CORR-LATENCY");
            r1.setRuleName("Correspondent Bank Latency");
            r1.setSeverity("MEDIUM");
            r1.setDecision("REVIEW");
            r1.setExplanation("Payment instruction delayed at intermediary correspondent clearing node");
            r1.setStage("Correspondent Bank");
            r1.setResolutionStatus("UNDER_REVIEW");
            r1.setCountryCorridor("India-to-USA");
            r1.setAmount(new BigDecimal("450000"));
            r1.setCurrency("INR");
            r1.setAssessmentTimestamp(LocalDateTime.now().minusHours(4));
            riskRepository.save(r1);

            PaymentRiskAssessmentEntity r2 = new PaymentRiskAssessmentEntity();
            r2.setAssessmentId("RISK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            r2.setTransactionReference("SBX-INIT-02");
            r2.setRuleId("RULE-SANCTION-NAME");
            r2.setRuleName("Sanctions & AML Threshold Review");
            r2.setSeverity("HIGH");
            r2.setDecision("BLOCK");
            r2.setExplanation("High-value single transfer exceeding standard LRS automated processing threshold");
            r2.setStage("Compliance Review");
            r2.setResolutionStatus("UNDER_REVIEW");
            r2.setCountryCorridor("India-to-USA");
            r2.setAmount(new BigDecimal("1200000"));
            r2.setCurrency("INR");
            r2.setAssessmentTimestamp(LocalDateTime.now().minusHours(2));
            riskRepository.save(r2);

            PaymentRiskAssessmentEntity r3 = new PaymentRiskAssessmentEntity();
            r3.setAssessmentId("RISK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            r3.setTransactionReference("SBX-INIT-03");
            r3.setRuleId("RULE-BENEFICIARY-RECHECK");
            r3.setRuleName("Recipient Bank Verification");
            r3.setSeverity("LOW");
            r3.setDecision("PASS");
            r3.setExplanation("Recipient bank routing ABA code validated against Fedwire routing directory");
            r3.setStage("Recipient Bank");
            r3.setResolutionStatus("APPROVED");
            r3.setCountryCorridor("India-to-USA");
            r3.setAmount(new BigDecimal("150000"));
            r3.setCurrency("INR");
            r3.setAssessmentTimestamp(LocalDateTime.now().minusMinutes(30));
            riskRepository.save(r3);

            System.out.println("[FinDecision] Seeded 3 baseline risk assessments in payment_risk_assessments collection");
        }
    }

    private void migrateLegacyTransactions() {
        if (transactionRepository.count() == 0) {
            try {
                if (mongoTemplate.collectionExists("finview_transactions")) {
                    List<TransactionDocument> legacy = mongoTemplate.findAll(TransactionDocument.class, "finview_transactions");
                    for (TransactionDocument doc : legacy) {
                        CrossBorderTransactionEntity tx = new CrossBorderTransactionEntity();
                        tx.setTransactionId(doc.getTransactionId());
                        tx.setPaymentReference(doc.getPaymentReference() != null ? doc.getPaymentReference() : doc.getTransactionId());
                        tx.setProviderReference(doc.getPaymentReference());
                        tx.setEnvironmentMode(doc.getSandboxProvider() != null ? "MOCK_SIMULATION" : "MOCK_SIMULATION");
                        tx.setProviderName(doc.getSandboxProvider() != null ? doc.getSandboxProvider() : "MockSandboxPaymentProvider");
                        tx.setSandboxLabel(doc.getSandboxLabel() != null ? doc.getSandboxLabel() : "SANDBOX / SIMULATION");
                        tx.setSourceCountry(doc.getSourceCountry());
                        tx.setDestinationCountry(doc.getDestinationCountry());
                        tx.setSourceCurrency(doc.getFromCurrency());
                        tx.setDestinationCurrency(doc.getToCurrency());
                        tx.setPrincipalAmount(doc.getAmount());
                        tx.setEstimatedRecipientAmount(doc.getRecipientAmount());
                        tx.setSourceBank(doc.getSourceBank());
                        tx.setDestinationBank(doc.getDestinationBank());
                        tx.setSelectedRouteId(doc.getRouteId());
                        tx.setSelectedRouteName(doc.getRouteName());
                        tx.setRoutePath(doc.getRoutePath());
                        tx.setFxRate(doc.getFxRate());
                        tx.setTransferFee(doc.getTransferFee());
                        tx.setIntermediaryFee(doc.getIntermediaryFee());
                        tx.setTotalFees(doc.getEffectiveCost());
                        tx.setFeeCurrency(doc.getFromCurrency());
                        tx.setEstimatedSettlementDurationHours(doc.getEstimatedSettlementTime());
                        tx.setPaymentStatus(doc.getStatus());
                        tx.setRiskDecision("PASSED");
                        tx.setCreatedAt(doc.getTransactionDate() != null ? doc.getTransactionDate() : LocalDateTime.now());
                        tx.setSubmittedAt(doc.getTransactionDate());
                        tx.setNotes(doc.getNotes());
                        transactionRepository.save(tx);
                    }
                    System.out.println("[FinDecision] Migrated " + legacy.size() + " legacy transactions to cross_border_transactions");
                }
            } catch (Exception e) {
                System.err.println("[FinDecision] Legacy migration notice: " + e.getMessage());
            }
        }
    }
}
