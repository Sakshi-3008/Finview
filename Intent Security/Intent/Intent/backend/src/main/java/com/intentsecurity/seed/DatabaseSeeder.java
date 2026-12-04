package com.intentsecurity.seed;

import com.intentsecurity.model.*;
import com.intentsecurity.model.Assessment.*;
import com.intentsecurity.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DatabaseSeeder implements CommandLineRunner {

    private final CustomerProfileRepository customerProfileRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final TransactionRepository transactionRepository;
    private final AssessmentRepository assessmentRepository;
    private final OutcomeRepository outcomeRepository;

    @Override
    public void run(String... args) throws Exception {
        customerProfileRepository.deleteAll();
        beneficiaryRepository.deleteAll();
        transactionRepository.deleteAll();
        assessmentRepository.deleteAll();
        outcomeRepository.deleteAll();

        // ── Scenario A: Normal Recurring Customer ─────────────────────────
        CustomerProfile custA = CustomerProfile.builder()
                .customerId("CUST-101")
                .lastCalculatedAt(Instant.now())
                .statisticalBaseline(CustomerProfile.StatisticalBaseline.builder()
                        .medianAmount(5000.0)
                        .madAmount(1200.0)
                        .p25Amount(3500.0)
                        .p75Amount(7000.0)
                        .p95Amount(15000.0)
                        .medianConfirmationTime(3.5)
                        .madConfirmationTime(1.0)
                        .typicalTransactionsPerDay(1.5)
                        .typicalTransactionHours(List.of(9, 10, 11, 14, 18, 19, 20))
                        .build())
                .build();
        customerProfileRepository.save(custA);

        Beneficiary benA = Beneficiary.builder()
                .beneficiaryId("BEN-9001")
                .accountAgeDays(340)
                .isKnownMule(false)
                .riskScore(0.05)
                .updatedAt(Instant.now())
                .aggregateStatistics(Beneficiary.AggregateStatistics.builder()
                        .uniqueSenderCount(1)
                        .newSenderRatio(0.1)
                        .incomingVelocity24h(1.0)
                        .build())
                .build();
        beneficiaryRepository.save(benA);

        // ── Scenario B: Unusual Payment Needing Verification ──────────────
        CustomerProfile custB = CustomerProfile.builder()
                .customerId("CUST-102")
                .lastCalculatedAt(Instant.now())
                .statisticalBaseline(CustomerProfile.StatisticalBaseline.builder()
                        .medianAmount(10000.0)
                        .madAmount(2500.0)
                        .p95Amount(22000.0)
                        .medianConfirmationTime(4.0)
                        .build())
                .build();
        customerProfileRepository.save(custB);

        Beneficiary benB = Beneficiary.builder()
                .beneficiaryId("BEN-9002")
                .accountAgeDays(150)
                .isKnownMule(false)
                .riskScore(0.15)
                .updatedAt(Instant.now())
                .aggregateStatistics(Beneficiary.AggregateStatistics.builder()
                        .uniqueSenderCount(4)
                        .newSenderRatio(0.4)
                        .incomingVelocity24h(2.0)
                        .build())
                .build();
        beneficiaryRepository.save(benB);

        // ── Scenario C: High-Risk Coerced APP Scam ────────────────────────
        CustomerProfile custC = CustomerProfile.builder()
                .customerId("CUST-103")
                .lastCalculatedAt(Instant.now())
                .statisticalBaseline(CustomerProfile.StatisticalBaseline.builder()
                        .medianAmount(4000.0)
                        .madAmount(1000.0)
                        .p95Amount(12000.0)
                        .medianConfirmationTime(4.0)
                        .build())
                .build();
        customerProfileRepository.save(custC);

        Beneficiary benC = Beneficiary.builder()
                .beneficiaryId("BEN-9003")
                .accountAgeDays(3)
                .isKnownMule(true)
                .riskScore(0.92)
                .updatedAt(Instant.now())
                .aggregateStatistics(Beneficiary.AggregateStatistics.builder()
                        .uniqueSenderCount(9)
                        .newSenderRatio(0.95)
                        .incomingVelocity24h(12.0)
                        .build())
                .build();
        beneficiaryRepository.save(benC);

        // ── Seed Prior Transactions ───────────────────────────────────────
        transactionRepository.save(Transaction.builder()
                .transactionId("TX-1001")
                .customerId(custA.getCustomerId())
                .beneficiaryId(benA.getBeneficiaryId())
                .amount(4500.0)
                .currency("GBP")
                .availableBalance(42000.0)
                .timestamp(Instant.now().minus(2, ChronoUnit.HOURS))
                .build());

        transactionRepository.save(Transaction.builder()
                .transactionId("TX-1002")
                .customerId(custB.getCustomerId())
                .beneficiaryId(benB.getBeneficiaryId())
                .amount(18500.0)
                .currency("GBP")
                .availableBalance(25000.0)
                .timestamp(Instant.now().minus(1, ChronoUnit.HOURS))
                .build());

        transactionRepository.save(Transaction.builder()
                .transactionId("TX-1003")
                .customerId(custC.getCustomerId())
                .beneficiaryId(benC.getBeneficiaryId())
                .amount(75000.0)
                .currency("GBP")
                .availableBalance(80000.0)
                .timestamp(Instant.now().minus(30, ChronoUnit.MINUTES))
                .build());

        // ── Seed Assessments Representing Real Bank Pipeline Scenarios ────
        // 1. Normal Low-Risk Assessment (PROCEED)
        Assessment asmtA = Assessment.builder()
                .assessmentId("IAS-1001-NORM")
                .transactionId("TX-1001")
                .customerId(custA.getCustomerId())
                .beneficiaryId(benA.getBeneficiaryId())
                .amount(4500.0)
                .currency("GBP")
                .assessmentStatus(AssessmentStatus.COMPLETED)
                .initialRisk(12)
                .riskLevel(RiskLevel.LOW)
                .evidenceSufficiency(EvidenceSufficiency.HIGH)
                .recommendation(Recommendation.PROCEED)
                .derivedFeatures(Map.of(
                        "amountDeviation", 0.4,
                        "amountPercentile", 0.5,
                        "isNewBeneficiary", false,
                        "balanceTransferRatio", 0.11,
                        "beneficiaryRiskScore", 0.05
                ))
                .reasons(List.of(
                        Reason.builder()
                                .group("TRANSACTION")
                                .code("AMOUNT_WITHIN_BASELINE")
                                .message("Payment amount is consistent with customer's 90-day transaction history.")
                                .build(),
                        Reason.builder()
                                .group("RELATIONSHIP")
                                .code("ESTABLISHED_BENEFICIARY")
                                .message("Prior payments observed between customer and recipient.")
                                .build()
                ))
                .components(RiskComponents.builder()
                        .mlRisk(10.0)
                        .statisticalRisk(12)
                        .contextRisk(0)
                        .beneficiaryRisk(5)
                        .build())
                .intervention(Intervention.builder()
                        .required(false)
                        .type("NONE")
                        .code("NONE")
                        .build())
                .modelVersion("mock-heuristic-v1.0")
                .ruleVersion("rules-v1.0")
                .createdAt(Instant.now().minus(2, ChronoUnit.HOURS))
                .updatedAt(Instant.now().minus(2, ChronoUnit.HOURS))
                .build();
        assessmentRepository.save(asmtA);

        // 2. Medium-Risk Assessment Awaiting Verification (VERIFY)
        Assessment asmtB = Assessment.builder()
                .assessmentId("IAS-1002-VERIFY")
                .transactionId("TX-1002")
                .customerId(custB.getCustomerId())
                .beneficiaryId(benB.getBeneficiaryId())
                .amount(18500.0)
                .currency("GBP")
                .assessmentStatus(AssessmentStatus.NEEDS_VERIFICATION)
                .initialRisk(52)
                .riskLevel(RiskLevel.MEDIUM)
                .evidenceSufficiency(EvidenceSufficiency.MEDIUM)
                .recommendation(Recommendation.VERIFY)
                .derivedFeatures(Map.of(
                        "amountDeviation", 3.4,
                        "amountPercentile", 0.88,
                        "isNewBeneficiary", true,
                        "balanceTransferRatio", 0.74,
                        "beneficiaryRiskScore", 0.15
                ))
                .reasons(List.of(
                        Reason.builder()
                                .group("TRANSACTION")
                                .code("ELEVATED_AMOUNT")
                                .message("Payment amount is in the 88th percentile of customer history.")
                                .build(),
                        Reason.builder()
                                .group("BENEFICIARY")
                                .code("NEW_BENEFICIARY")
                                .message("First observed transaction to this recipient.")
                                .build()
                ))
                .components(RiskComponents.builder()
                        .mlRisk(48.0)
                        .statisticalRisk(55)
                        .contextRisk(15)
                        .beneficiaryRisk(20)
                        .build())
                .intervention(Intervention.builder()
                        .required(true)
                        .type("CONTEXTUAL_QUESTION")
                        .code("GENERAL_SCAM_AWARENESS_CHECK")
                        .question("Before proceeding, please confirm: are you making this payment entirely of your own free will, and not because of any pressure, urgency, or instruction from another person?")
                        .build())
                .modelVersion("mock-heuristic-v1.0")
                .ruleVersion("rules-v1.0")
                .createdAt(Instant.now().minus(1, ChronoUnit.HOURS))
                .updatedAt(Instant.now().minus(1, ChronoUnit.HOURS))
                .build();
        assessmentRepository.save(asmtB);

        // 3. High-Risk Coerced APP Scam (HOLD with customer intervention response & ground truth outcome)
        Assessment asmtC = Assessment.builder()
                .assessmentId("IAS-1003-SCAM")
                .transactionId("TX-1003")
                .customerId(custC.getCustomerId())
                .beneficiaryId(benC.getBeneficiaryId())
                .amount(75000.0)
                .currency("GBP")
                .assessmentStatus(AssessmentStatus.COMPLETED)
                .initialRisk(78)
                .updatedRisk(94)
                .riskLevel(RiskLevel.HIGH)
                .evidenceSufficiency(EvidenceSufficiency.HIGH)
                .recommendation(Recommendation.HOLD)
                .derivedFeatures(Map.of(
                        "amountDeviation", 9.8,
                        "amountPercentile", 0.99,
                        "isNewBeneficiary", true,
                        "balanceTransferRatio", 0.94,
                        "beneficiaryRiskScore", 0.92,
                        "authorityImpersonation", true,
                        "safeAccount", true
                ))
                .reasons(List.of(
                        Reason.builder()
                                .group("TRANSACTION")
                                .code("HIGH_AMOUNT_DEVIATION")
                                .message("Amount exceeds 99th percentile of customer's historical baseline.")
                                .build(),
                        Reason.builder()
                                .group("TRANSACTION")
                                .code("HIGH_BALANCE_RATIO")
                                .message("Payment drains 94% of available account balance.")
                                .build(),
                        Reason.builder()
                                .group("BENEFICIARY")
                                .code("KNOWN_MULE_PATTERN")
                                .message("Receiving account exhibits 95% new-sender ratio and elevated velocity.")
                                .build(),
                        Reason.builder()
                                .group("CONTEXT")
                                .code("SAFE_ACCOUNT_IMPERSONATION")
                                .message("Caller claimed customer's account was compromised and directed transfer.")
                                .build()
                ))
                .riskChangeReasons(List.of(
                        "Customer confirmed third-party directive to move funds to a designated 'safe account'.",
                        "Sequential risk update escalated risk from 78 to 94 (HIGH)."
                ))
                .components(RiskComponents.builder()
                        .mlRisk(85.0)
                        .statisticalRisk(82)
                        .contextRisk(48)
                        .beneficiaryRisk(92)
                        .build())
                .intervention(Intervention.builder()
                        .required(true)
                        .type("CONTEXTUAL_QUESTION")
                        .code("SAFE_ACCOUNT_CHECK")
                        .question("Has anyone told you that your current account or money is unsafe and that you need to transfer it to another account?")
                        .build())
                .interventionResponse(InterventionResponse.builder()
                        .answer("YES")
                        .respondedAt(Instant.now().minus(25, ChronoUnit.MINUTES))
                        .build())
                .modelVersion("mock-heuristic-v1.0")
                .ruleVersion("rules-v1.0")
                .createdAt(Instant.now().minus(30, ChronoUnit.MINUTES))
                .updatedAt(Instant.now().minus(25, ChronoUnit.MINUTES))
                .build();
        assessmentRepository.save(asmtC);

        // Ground-truth outcome record for asmtC
        outcomeRepository.save(Outcome.builder()
                .outcomeId("OUT-1003-SCAM")
                .assessmentId(asmtC.getAssessmentId())
                .transactionId(asmtC.getTransactionId())
                .customerId(asmtC.getCustomerId())
                .outcomeLabel(OutcomeLabel.CONFIRMED_SCAM)
                .reportedRisk(asmtC.getInitialRisk())
                .notes("Customer confirmed caller impersonated bank fraud department. Payment stopped in time.")
                .source("CUSTOMER_REPORT")
                .recordedAt(Instant.now().minus(20, ChronoUnit.MINUTES))
                .build());

        // 4. Borderline High-Value Transfer (HUMAN_REVIEW)
        Assessment asmtD = Assessment.builder()
                .assessmentId("IAS-1004-REVIEW")
                .transactionId("TX-1004")
                .customerId(custA.getCustomerId())
                .beneficiaryId(benB.getBeneficiaryId())
                .amount(62000.0)
                .currency("GBP")
                .assessmentStatus(AssessmentStatus.COMPLETED)
                .initialRisk(82)
                .riskLevel(RiskLevel.CRITICAL)
                .evidenceSufficiency(EvidenceSufficiency.HIGH)
                .recommendation(Recommendation.HUMAN_REVIEW)
                .derivedFeatures(Map.of(
                        "amountDeviation", 8.2,
                        "amountPercentile", 0.98,
                        "isNewBeneficiary", true,
                        "balanceTransferRatio", 0.85
                ))
                .reasons(List.of(
                        Reason.builder()
                                .group("TRANSACTION")
                                .code("CRITICAL_DEVIATION")
                                .message("Amount is 12x above typical customer median.")
                                .build()
                ))
                .components(RiskComponents.builder()
                        .mlRisk(79.0)
                        .statisticalRisk(80)
                        .contextRisk(10)
                        .beneficiaryRisk(30)
                        .build())
                .intervention(Intervention.builder()
                        .required(false)
                        .type("NONE")
                        .code("NONE")
                        .build())
                .modelVersion("mock-heuristic-v1.0")
                .ruleVersion("rules-v1.0")
                .createdAt(Instant.now().minus(15, ChronoUnit.MINUTES))
                .updatedAt(Instant.now().minus(15, ChronoUnit.MINUTES))
                .build();
        assessmentRepository.save(asmtD);

        System.out.println("[DatabaseSeeder] Successfully seeded profiles, beneficiaries, transactions, assessments, and outcomes.");
    }
}
