package com.finview.platform.service;

import com.finview.platform.model.BankDocument;
import com.finview.platform.model.FinviewAlertDocument;
import com.finview.platform.model.FinviewRole;
import com.finview.platform.model.FinviewUserDocument;
import com.finview.platform.repository.BankRepository;
import com.finview.platform.repository.FinviewAlertRepository;
import com.finview.platform.repository.FinviewUserRepository;
import com.finview.platform.security.BankContext;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Component
@Order(100)
public class FinviewSeedService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(FinviewSeedService.class);

    private static final List<String> BANK_SCOPED_COLLECTIONS = List.of(
            "branches",
            "constraints",
            "decisions",
            "simplex_demo_models",
            "assessments",
            "transactions",
            "customer_profiles",
            "beneficiaries",
            "outcomes",
            "cross_border_transactions",
            "finview_transactions",
            "payment_risk_assessments",
            "fx_quotes",
            "payment_status_events",
            "fdi_customers",
            "fdi_loans",
            "fdi_financial_profiles",
            "fdi_financial_twins",
            "fdi_simulations",
            "fdi_negotiation_requests",
            "fdi_repayment_history"
    );

    private final BankRepository bankRepository;
    private final FinviewUserRepository userRepository;
    private final FinviewAlertRepository alertRepository;
    private final PasswordEncoder passwordEncoder;
    private final MongoTemplate mongoTemplate;

    public FinviewSeedService(
            BankRepository bankRepository,
            FinviewUserRepository userRepository,
            FinviewAlertRepository alertRepository,
            PasswordEncoder passwordEncoder,
            MongoTemplate mongoTemplate) {
        this.bankRepository = bankRepository;
        this.userRepository = userRepository;
        this.alertRepository = alertRepository;
        this.passwordEncoder = passwordEncoder;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            seedBanks();
            seedUsers();
            backfillMissingBankIds();
            seedDistinctBankBData();
            seedAlertsIfEmpty("BANK-A");
            seedAlertsIfEmpty("BANK-B");
        } catch (Exception e) {
            log.warn("FinView platform seed notice (non-fatal if running offline tests): {}", e.getMessage());
        }
    }

    private void seedBanks() {
        ensureBank("BANK-A", "First National Bank", "BANK-A", "India", "INR");
        ensureBank("BANK-B", "Metro Commercial Bank", "BANK-B", "India", "INR");
        ensureBank("BANK-C", "Apex Global Treasury", "BANK-C", "USA", "USD");
    }

    private void ensureBank(String id, String name, String code, String country, String currency) {
        if (bankRepository.findById(id).isPresent() || bankRepository.findByNameIgnoreCase(name).isPresent()) {
            return;
        }
        bankRepository.save(BankDocument.builder()
                .id(id)
                .name(name)
                .code(code)
                .country(country)
                .baseCurrency(currency)
                .status("ACTIVE")
                .createdAt(Instant.now())
                .build());
    }

    private void seedUsers() {
        String defaultHash = passwordEncoder.encode("Password@123");

        ensureUser("admin@finview.io", defaultHash, "FinView Platform Admin", FinviewRole.ADMIN,
                BankContext.SYSTEM_BANK_ID, "FinView Platform Administration", null);

        // Bank A — First National Bank
        ensureUser("fraud.a@finview.io", defaultHash, "Aarav Mehta (Fraud)", FinviewRole.FRAUD_ANALYST,
                "BANK-A", "First National Bank", null);
        ensureUser("treasury.a@finview.io", defaultHash, "Rohan Kulkarni (Treasury)", FinviewRole.TREASURY_OFFICER,
                "BANK-A", "First National Bank", null);
        ensureUser("analyst.a@finview.io", defaultHash, "Priya Deshmukh (Analyst)", FinviewRole.FINANCIAL_ANALYST,
                "BANK-A", "First National Bank", null);
        ensureUser("fx.a@finview.io", defaultHash, "Neha Verma (FX)", FinviewRole.PAYMENT_FX_OFFICER,
                "BANK-A", "First National Bank", null);
        ensureUser("manager.a@finview.io", defaultHash, "Vikram Khanna (Manager)", FinviewRole.MANAGER,
                "BANK-A", "First National Bank", null);
        ensureUser("auditor.a@finview.io", defaultHash, "Sonia Rao (Auditor)", FinviewRole.AUDITOR,
                "BANK-A", "First National Bank", null);
        ensureUser("amit@example.com", defaultHash, "Amit Sharma (Customer)", FinviewRole.CUSTOMER,
                "BANK-A", "First National Bank", "CUST2001");

        // Bank B — Metro Commercial Bank
        ensureUser("fraud.b@finview.io", defaultHash, "Siddharth Joshi (Fraud B)", FinviewRole.FRAUD_ANALYST,
                "BANK-B", "Metro Commercial Bank", null);
        ensureUser("treasury.b@finview.io", defaultHash, "Meera Nair (Treasury B)", FinviewRole.TREASURY_OFFICER,
                "BANK-B", "Metro Commercial Bank", null);
        ensureUser("analyst.b@finview.io", defaultHash, "Ananya Iyer (Analyst B)", FinviewRole.FINANCIAL_ANALYST,
                "BANK-B", "Metro Commercial Bank", null);
        ensureUser("fx.b@finview.io", defaultHash, "Kabir Malhotra (FX B)", FinviewRole.PAYMENT_FX_OFFICER,
                "BANK-B", "Metro Commercial Bank", null);
        ensureUser("manager.b@finview.io", defaultHash, "Devika Sen (Manager B)", FinviewRole.MANAGER,
                "BANK-B", "Metro Commercial Bank", null);
        ensureUser("auditor.b@finview.io", defaultHash, "Arjun Kapoor (Auditor B)", FinviewRole.AUDITOR,
                "BANK-B", "Metro Commercial Bank", null);
        ensureUser("kavita.nair@metrobank.example", defaultHash, "Kavita Nair (Customer B)", FinviewRole.CUSTOMER,
                "BANK-B", "Metro Commercial Bank", "CUST-B001");
    }

    private void ensureUser(
            String email,
            String passwordHash,
            String displayName,
            FinviewRole role,
            String bankId,
            String bankName,
            String linkedCustomerId) {
        Instant now = Instant.now();
        var existing = userRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent()) {
            FinviewUserDocument user = existing.get();
            user.setPasswordHash(passwordHash);
            user.setDisplayName(displayName);
            user.setRole(role);
            user.setBankId(bankId);
            user.setBankName(bankName);
            user.setLinkedCustomerId(linkedCustomerId);
            user.setActive(true);
            user.setUpdatedAt(now);
            userRepository.save(user);
            return;
        }
        userRepository.save(FinviewUserDocument.builder()
                .email(email)
                .passwordHash(passwordHash)
                .displayName(displayName)
                .role(role)
                .bankId(bankId)
                .bankName(bankName)
                .linkedCustomerId(linkedCustomerId)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build());
    }

    private void backfillMissingBankIds() {
        Query missingBank = Query.query(new Criteria().orOperator(
                Criteria.where("bankId").is(null),
                Criteria.where("bankId").exists(false)
        ));
        Update setDefault = Update.update("bankId", BankContext.DEFAULT_BANK_ID);
        for (String collection : BANK_SCOPED_COLLECTIONS) {
            if (mongoTemplate.collectionExists(collection)) {
                mongoTemplate.updateMulti(missingBank, setDefault, collection);
            }
        }
    }

    private void seedDistinctBankBData() {
        Query bankBQuery = Query.query(Criteria.where("bankId").is("BANK-B"));

        if (mongoTemplate.count(bankBQuery, "branches") == 0) {
            mongoTemplate.insert(new Document()
                    .append("bankId", "BANK-B")
                    .append("name", "Metro HQ Vault")
                    .append("cash", 42000000.0)
                    .append("minimum", 15000000.0), "branches");
            mongoTemplate.insert(new Document()
                    .append("bankId", "BANK-B")
                    .append("name", "Metro South Clearing Hub")
                    .append("cash", 9500000.0)
                    .append("minimum", 12000000.0), "branches");
        }

        if (mongoTemplate.count(bankBQuery, "assessments") == 0) {
            mongoTemplate.insert(new Document()
                    .append("bankId", "BANK-B")
                    .append("assessmentId", "IAS-BANKB-001")
                    .append("transactionId", "TXN-BANKB-901")
                    .append("customerId", "CUST-B101")
                    .append("beneficiaryId", "BEN-B771")
                    .append("amount", 485000.0)
                    .append("currency", "INR")
                    .append("initialRisk", 78)
                    .append("riskLevel", "HIGH")
                    .append("recommendation", "VERIFY_INTENT")
                    .append("assessmentStatus", "NEEDS_VERIFICATION")
                    .append("evidenceSufficiency", "SUFFICIENT")
                    .append("reasons", List.of(
                            new Document("group", "BENEFICIARY")
                                    .append("code", "FIRST_TIME_BENEFICIARY")
                                    .append("message", "High-value first-time beneficiary transfer during off-peak window.")))
                    .append("modelVersion", "mock-heuristic-v1.0")
                    .append("ruleVersion", "intent-rules-v1.0")
                    .append("createdAt", new Date())
                    .append("updatedAt", new Date()), "assessments");
        }

        if (mongoTemplate.count(bankBQuery, "cross_border_transactions") == 0) {
            mongoTemplate.insert(new Document()
                    .append("bankId", "BANK-B")
                    .append("transactionId", "SBX-BANKB-001")
                    .append("paymentReference", "SBX-BANKB-001")
                    .append("environmentMode", "MOCK_SIMULATION")
                    .append("providerName", "Direct Bank Route")
                    .append("sandboxLabel", "MOCK_SIMULATION — Metro Commercial Treasury")
                    .append("sourceCountry", "India")
                    .append("destinationCountry", "USA")
                    .append("sourceCurrency", "INR")
                    .append("destinationCurrency", "USD")
                    .append("principalAmount", new BigDecimal("640000"))
                    .append("estimatedRecipientAmount", new BigDecimal("7680.50"))
                    .append("sourceBank", "Metro Commercial Bank")
                    .append("destinationBank", "Citibank NA")
                    .append("selectedRouteId", "B")
                    .append("selectedRouteName", "Correspondent Bank B")
                    .append("paymentStatus", "SANDBOX_COMPLETED")
                    .append("riskDecision", "APPROVED")
                    .append("createdAt", LocalDateTime.now().minusHours(3))
                    .append("submittedAt", LocalDateTime.now().minusHours(3)), "cross_border_transactions");
        }

        if (mongoTemplate.count(bankBQuery, "payment_risk_assessments") == 0) {
            mongoTemplate.insert(new Document()
                    .append("bankId", "BANK-B")
                    .append("assessmentId", "RISK-BANKB-001")
                    .append("transactionReference", "SBX-BANKB-REVIEW-01")
                    .append("ruleId", "RULE-CORR-DUE-DILIGENCE")
                    .append("ruleName", "Enhanced Correspondent Due Diligence")
                    .append("severity", "MEDIUM")
                    .append("decision", "REVIEW")
                    .append("explanation", "Metro Commercial Bank transfer of INR 820,000 requires manual compliance sign-off.")
                    .append("stage", "Compliance Review")
                    .append("resolutionStatus", "UNDER_REVIEW")
                    .append("countryCorridor", "India-to-USA")
                    .append("amount", new BigDecimal("820000"))
                    .append("currency", "INR")
                    .append("assessmentTimestamp", LocalDateTime.now().minusHours(1)), "payment_risk_assessments");
        }
    }

    private void seedAlertsIfEmpty(String bankId) {
        if (alertRepository.findTop100ByBankIdOrderByCreatedAtDesc(bankId).isEmpty()) {
            alertRepository.save(FinviewAlertDocument.builder()
                    .bankId(bankId)
                    .module("LIQUIDITY")
                    .severity("HIGH")
                    .title("Branch Reserve Threshold Watch")
                    .message("Reserve utilization monitoring active for " + bankId + " liquidity branches.")
                    .sourceId("ALERT-" + bankId + "-LIQ-1")
                    .acknowledged(false)
                    .createdAt(Instant.now())
                    .build());
            alertRepository.save(FinviewAlertDocument.builder()
                    .bankId(bankId)
                    .module("INTENT_SECURITY")
                    .severity("MEDIUM")
                    .title("Pre-Payment Intent Verification Active")
                    .message("Sequential risk scoring and rule checks initialized for " + bankId + ".")
                    .sourceId("ALERT-" + bankId + "-INT-1")
                    .acknowledged(false)
                    .createdAt(Instant.now().minusSeconds(120))
                    .build());
        }
    }
}
