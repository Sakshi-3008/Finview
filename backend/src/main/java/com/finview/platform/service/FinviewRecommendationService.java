package com.finview.platform.service;

import bank_decision_engine_backend.model.entity.CrossBorderTransactionEntity;
import bank_decision_engine_backend.model.entity.PaymentRiskAssessmentEntity;
import bank_decision_engine_backend.repository.CrossBorderTransactionRepository;
import bank_decision_engine_backend.repository.PaymentRiskAssessmentRepository;
import com.fdi.banking.model.Enums.NegotiationStatus;
import com.fdi.banking.model.NegotiationRequest;
import com.fdi.banking.repository.CustomerRepository;
import com.fdi.banking.repository.NegotiationRequestRepository;
import com.finview.platform.model.FinviewAlertDocument;
import com.finview.platform.model.FinviewRole;
import com.finview.platform.model.RecommendationApprovalDocument;
import com.finview.platform.repository.FinviewAlertRepository;
import com.finview.platform.repository.RecommendationApprovalRepository;
import com.finview.platform.security.BankContext;
import com.finview.platform.security.FinviewPrincipal;
import com.intentsecurity.model.Assessment;
import com.intentsecurity.model.AssessmentStatus;
import com.intentsecurity.model.RiskLevel;
import com.intentsecurity.repository.AssessmentRepository;
import com.liquidex.dto.LiquiditySummaryDto;
import com.liquidex.model.BranchDocument;
import com.liquidex.repository.BranchRepository;
import com.liquidex.service.LiquidityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
public class FinviewRecommendationService {

    private static final Logger log = LoggerFactory.getLogger(FinviewRecommendationService.class);

    private final BranchRepository branchRepository;
    private final LiquidityService liquidityService;
    private final AssessmentRepository assessmentRepository;
    private final PaymentRiskAssessmentRepository paymentRiskRepository;
    private final CrossBorderTransactionRepository crossBorderTxRepository;
    private final NegotiationRequestRepository negotiationRequestRepository;
    private final CustomerRepository customerRepository;
    private final RecommendationApprovalRepository approvalRepository;
    private final FinviewAlertRepository alertRepository;
    private final FinviewAuditService auditService;

    public FinviewRecommendationService(
            BranchRepository branchRepository,
            LiquidityService liquidityService,
            AssessmentRepository assessmentRepository,
            PaymentRiskAssessmentRepository paymentRiskRepository,
            CrossBorderTransactionRepository crossBorderTxRepository,
            NegotiationRequestRepository negotiationRequestRepository,
            CustomerRepository customerRepository,
            RecommendationApprovalRepository approvalRepository,
            FinviewAlertRepository alertRepository,
            FinviewAuditService auditService) {
        this.branchRepository = branchRepository;
        this.liquidityService = liquidityService;
        this.assessmentRepository = assessmentRepository;
        this.paymentRiskRepository = paymentRiskRepository;
        this.crossBorderTxRepository = crossBorderTxRepository;
        this.negotiationRequestRepository = negotiationRequestRepository;
        this.customerRepository = customerRepository;
        this.approvalRepository = approvalRepository;
        this.alertRepository = alertRepository;
        this.auditService = auditService;
    }

    public record DecisionRequest(
            String decision,
            String notes,
            Map<String, Object> modifiedParameters) {
    }

    private Map<String, Object> safeFactor(String factor, Object value) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("factor", factor != null ? factor : "Parameter");
        map.put("value", value != null ? String.valueOf(value) : "N/A");
        return map;
    }

    public Map<String, Object> getDashboard(FinviewPrincipal principal) {
        if (principal == null) {
            principal = BankContext.getCurrentPrincipal();
        }
        String bankId = (principal != null && principal.getBankId() != null && !principal.getBankId().isBlank())
                ? principal.getBankId()
                : BankContext.resolveBankIdOrDefault("BANK-A");

        String bankName = (principal != null && principal.getBankName() != null && !principal.getBankName().isBlank())
                ? principal.getBankName()
                : ("BANK-B".equalsIgnoreCase(bankId) ? "Metro Commercial Bank" : "First National Bank");

        String roleName = (principal != null && principal.getRole() != null)
                ? principal.getRole().name()
                : "MANAGER";

        String roleLabel = (principal != null && principal.getRole() != null)
                ? principal.getRole().getLabel()
                : "Manager";

        // 1. Liquidity Summary
        double totalCash = 0.0;
        double totalMin = 0.0;
        double projectedSurplus = 0.0;
        int activeConstraints = 0;
        int breaches = 0;
        int branchCount = 0;

        try {
            LiquiditySummaryDto liqSummary = liquidityService.getSummary();
            List<BranchDocument> branches = liquidityService.getAllBranchDocuments();
            if (liqSummary != null) {
                totalCash = liqSummary.getTotalCash() != null ? liqSummary.getTotalCash() : 0.0;
                totalMin = liqSummary.getTotalMinimumLiquidity() != null ? liqSummary.getTotalMinimumLiquidity() : 0.0;
                projectedSurplus = liqSummary.getProjectedSurplus() != null ? liqSummary.getProjectedSurplus() : 0.0;
                activeConstraints = liqSummary.getActiveConstraints() != null ? liqSummary.getActiveConstraints() : 0;
                breaches = liqSummary.getBreaches() != null ? liqSummary.getBreaches() : 0;
            }
            if (branches != null) {
                branchCount = branches.size();
            }
        } catch (Exception ex) {
            log.warn("Liquidity summary lookup warning for bank {}: {}", bankId, ex.getMessage());
        }

        // 2. Intent Security Summary
        int totalAssessments = 0;
        long highIntentCount = 0;
        long pendingVerifyCount = 0;

        try {
            List<Assessment> assessments = assessmentRepository.findAll().stream()
                    .filter(a -> BankContext.matchesCurrentBank(a.getBankId()))
                    .toList();
            totalAssessments = assessments.size();
            highIntentCount = assessments.stream()
                    .filter(a -> a.getRiskLevel() == RiskLevel.HIGH || a.getRiskLevel() == RiskLevel.CRITICAL)
                    .count();
            pendingVerifyCount = assessments.stream()
                    .filter(a -> a.getAssessmentStatus() == AssessmentStatus.NEEDS_VERIFICATION)
                    .count();
        } catch (Exception ex) {
            log.warn("Intent security lookup warning for bank {}: {}", bankId, ex.getMessage());
        }

        // 3. Cross-Border Summary
        int xbCount = 0;
        BigDecimal totalXbPrincipal = BigDecimal.ZERO;
        long underReviewRisks = 0;

        try {
            List<CrossBorderTransactionEntity> xbTxs = crossBorderTxRepository.findAllByOrderByCreatedAtDesc().stream()
                    .filter(t -> BankContext.matchesCurrentBank(t.getBankId()))
                    .toList();
            xbCount = xbTxs.size();
            totalXbPrincipal = xbTxs.stream()
                    .map(CrossBorderTransactionEntity::getPrincipalAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            underReviewRisks = paymentRiskRepository.findAllByOrderByAssessmentTimestampDesc().stream()
                    .filter(r -> BankContext.matchesCurrentBank(r.getBankId()))
                    .filter(r -> r.getResolutionStatus() != null
                            && "UNDER_REVIEW".equalsIgnoreCase(r.getResolutionStatus()))
                    .count();
        } catch (Exception ex) {
            log.warn("Cross-border lookup warning for bank {}: {}", bankId, ex.getMessage());
        }

        // 4. Digital Twin Summary
        long dtCustomers = 0;
        int totalNegotiations = 0;
        long openNegotiations = 0;

        try {
            dtCustomers = customerRepository.findAll().stream()
                    .filter(c -> BankContext.matchesCurrentBank(c.getBankId()))
                    .count();

            List<NegotiationRequest> negotiations = negotiationRequestRepository.findAllByOrderByCreatedAtDesc()
                    .stream()
                    .filter(n -> BankContext.matchesCurrentBank(n.getBankId()))
                    .toList();
            totalNegotiations = negotiations.size();
            openNegotiations = negotiations.stream()
                    .filter(n -> n.getStatus() != null && (n.getStatus() == NegotiationStatus.SUBMITTED
                            || n.getStatus() == NegotiationStatus.UNDER_REVIEW
                            || n.getStatus() == NegotiationStatus.PROPOSAL_DRAFT
                            || n.getStatus() == NegotiationStatus.MODIFICATION_REQUESTED))
                    .count();
        } catch (Exception ex) {
            log.warn("Digital Twin lookup warning for bank {}: {}", bankId, ex.getMessage());
        }

        // 5. Recommendations & Alerts
        List<Map<String, Object>> recommendations = Collections.emptyList();
        long pendingApprovals = 0;
        long unackAlerts = 0;

        try {
            recommendations = listRecommendations();
            pendingApprovals = recommendations.stream()
                    .filter(r -> "PENDING".equals(r.get("status")))
                    .count();
            unackAlerts = alertRepository.countByBankIdAndAcknowledgedFalse(bankId);
        } catch (Exception ex) {
            log.warn("Recommendations/Alerts lookup warning for bank {}: {}", bankId, ex.getMessage());
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("bankId", bankId);
        out.put("bankName", bankName);
        out.put("role", roleName);
        out.put("roleLabel", roleLabel);

        Map<String, Object> liqMap = new LinkedHashMap<>();
        liqMap.put("totalCash", totalCash);
        liqMap.put("totalMinimumLiquidity", totalMin);
        liqMap.put("projectedSurplus", projectedSurplus);
        liqMap.put("activeConstraints", activeConstraints);
        liqMap.put("breaches", breaches);
        liqMap.put("branchCount", branchCount);
        out.put("liquidity", liqMap);

        Map<String, Object> intentMap = new LinkedHashMap<>();
        intentMap.put("totalAssessments", totalAssessments);
        intentMap.put("highRiskCount", highIntentCount);
        intentMap.put("pendingVerificationCount", pendingVerifyCount);
        out.put("intentSecurity", intentMap);

        Map<String, Object> twinMap = new LinkedHashMap<>();
        twinMap.put("customerCount", dtCustomers);
        twinMap.put("totalNegotiations", totalNegotiations);
        twinMap.put("openNegotiations", openNegotiations);
        out.put("digitalTwin", twinMap);

        Map<String, Object> cbMap = new LinkedHashMap<>();
        cbMap.put("transactionCount", xbCount);
        cbMap.put("totalPrincipalInr", totalXbPrincipal);
        cbMap.put("pendingRiskReviews", underReviewRisks);
        out.put("crossBorder", cbMap);

        Map<String, Object> platMap = new LinkedHashMap<>();
        platMap.put("totalRecommendations", recommendations.size());
        platMap.put("pendingApprovals", pendingApprovals);
        platMap.put("unreadAlerts", unackAlerts);
        out.put("platform", platMap);

        return out;
    }

    public List<Map<String, Object>> listRecommendations() {
        FinviewPrincipal principal = BankContext.getCurrentPrincipal();
        String bankId = (principal != null && principal.getBankId() != null && !principal.getBankId().isBlank())
                ? principal.getBankId()
                : BankContext.resolveBankIdOrDefault("BANK-A");

        Map<String, RecommendationApprovalDocument> existingMap = new HashMap<>();
        try {
            for (RecommendationApprovalDocument doc : approvalRepository.findByBankIdOrderByUpdatedAtDesc(bankId)) {
                if (doc != null && doc.getRecommendationKey() != null) {
                    existingMap.put(doc.getRecommendationKey(), doc);
                }
            }
        } catch (Exception ex) {
            log.warn("Approval repository lookup warning: {}", ex.getMessage());
        }

        List<Map<String, Object>> items = new ArrayList<>();

        // 1. Liquidity branch reserve shortages
        try {
            for (BranchDocument branch : branchRepository.findAll()) {
                if (!BankContext.matchesCurrentBank(branch.getBankId()))
                    continue;
                double cash = branch.getCash() != null ? branch.getCash() : 0.0;
                double min = branch.getMinimum() != null ? branch.getMinimum() : 0.0;
                if (cash < min) {
                    double deficit = min - cash;
                    String key = "LIQ-BR-" + (branch.getId() != null ? branch.getId() : UUID.randomUUID().toString());
                    items.add(mergeWithApproval(
                            key, bankId, "LIQUIDITY", "HIGH",
                            "Liquidity Reserve Rebalance — " + (branch.getName() != null ? branch.getName() : "Branch"),
                            String.format("Branch cash (%.2f) is below minimum reserve (%.2f) by %.2f.", cash, min,
                                    deficit),
                            String.format("Approve inter-branch liquidity transfer of %.2f", deficit),
                            List.of(
                                    safeFactor("Current Branch Cash", cash),
                                    safeFactor("Minimum Reserve Policy", min),
                                    safeFactor("Reserve Deficit", deficit)),
                            existingMap.get(key)));
                }
            }
        } catch (Exception ex) {
            log.warn("Branch recommendations check error: {}", ex.getMessage());
        }

        // 2. Intent Security high-risk or pending verification assessments
        try {
            for (Assessment a : assessmentRepository.findAll()) {
                if (!BankContext.matchesCurrentBank(a.getBankId()))
                    continue;
                boolean flagged = a.getRiskLevel() == RiskLevel.HIGH
                        || a.getRiskLevel() == RiskLevel.CRITICAL
                        || a.getAssessmentStatus() == AssessmentStatus.NEEDS_VERIFICATION;
                if (flagged) {
                    String key = "INT-"
                            + (a.getAssessmentId() != null ? a.getAssessmentId() : UUID.randomUUID().toString());
                    int score = a.getUpdatedRisk() != null ? a.getUpdatedRisk()
                            : (a.getInitialRisk() != null ? a.getInitialRisk() : 0);
                    List<Map<String, Object>> factors = new ArrayList<>();
                    factors.add(safeFactor("Effective Risk Score", score + "/100"));
                    if (a.getRiskLevel() != null) {
                        factors.add(safeFactor("Risk Band", a.getRiskLevel().name()));
                    }
                    if (a.getReasons() != null) {
                        for (Assessment.Reason r : a.getReasons()) {
                            if (r != null) {
                                String factorName = r.getCode() != null ? r.getCode()
                                        : (r.getGroup() != null ? r.getGroup() : "Reason");
                                factors.add(
                                        safeFactor(factorName, r.getMessage() != null ? r.getMessage() : "Flagged"));
                            }
                        }
                    }
                    String firstReason = (a.getReasons() != null && !a.getReasons().isEmpty()
                            && a.getReasons().get(0) != null)
                                    ? a.getReasons().get(0).getMessage()
                                    : "Elevated pre-payment intent risk detected by scoring engine.";
                    items.add(mergeWithApproval(
                            key, bankId, "INTENT_SECURITY",
                            a.getRiskLevel() == RiskLevel.CRITICAL ? "CRITICAL" : "HIGH",
                            "Payment Intent Review — " + (a.getTransactionId() != null ? a.getTransactionId() : key),
                            firstReason != null ? firstReason : "Assessment requires review.",
                            a.getRecommendation() != null ? a.getRecommendation().name() : "STEP_UP_VERIFICATION",
                            factors,
                            existingMap.get(key)));
                }
            }
        } catch (Exception ex) {
            log.warn("Intent security recommendations check error: {}", ex.getMessage());
        }

        // 3. Cross-Border Compliance & Corridor Risk Assessments under review
        try {
            for (PaymentRiskAssessmentEntity r : paymentRiskRepository.findAllByOrderByAssessmentTimestampDesc()) {
                if (r == null || !BankContext.matchesCurrentBank(r.getBankId()))
                    continue;
                if ("UNDER_REVIEW".equalsIgnoreCase(r.getResolutionStatus())) {
                    String key = "XB-"
                            + (r.getAssessmentId() != null ? r.getAssessmentId() : UUID.randomUUID().toString());
                    items.add(mergeWithApproval(
                            key, bankId, "CROSS_BORDER",
                            r.getSeverity() != null ? r.getSeverity() : "MEDIUM",
                            "Corridor Compliance Gate — "
                                    + (r.getTransactionReference() != null ? r.getTransactionReference() : key),
                            r.getExplanation() != null ? r.getExplanation()
                                    : "Cross-border payment flagged for compliance review.",
                            "Manual Compliance Sign-Off (" + (r.getDecision() != null ? r.getDecision() : "REVIEW")
                                    + ")",
                            List.of(
                                    safeFactor("Rule Triggered",
                                            r.getRuleName() != null ? r.getRuleName() : r.getRuleId()),
                                    safeFactor("Corridor",
                                            r.getCountryCorridor() != null ? r.getCountryCorridor() : "India-to-USA"),
                                    safeFactor("Amount",
                                            (r.getAmount() != null ? r.getAmount().toPlainString() : "0") + " "
                                                    + (r.getCurrency() != null ? r.getCurrency() : "INR"))),
                            existingMap.get(key)));
                }
            }
        } catch (Exception ex) {
            log.warn("Cross-border recommendations check error: {}", ex.getMessage());
        }

        // 4. Financial Digital Twin pending negotiation restructuring requests
        try {
            for (NegotiationRequest n : negotiationRequestRepository.findAllByOrderByCreatedAtDesc()) {
                if (n == null || !BankContext.matchesCurrentBank(n.getBankId()))
                    continue;
                if (n.getStatus() == NegotiationStatus.SUBMITTED
                        || n.getStatus() == NegotiationStatus.UNDER_REVIEW
                        || n.getStatus() == NegotiationStatus.MODIFICATION_REQUESTED) {
                    String key = "FDI-" + (n.getRequestId() != null ? n.getRequestId() : UUID.randomUUID().toString());
                    items.add(mergeWithApproval(
                            key, bankId, "DIGITAL_TWIN", "MEDIUM",
                            "Repayment Restructuring Review — " + (n.getRequestId() != null ? n.getRequestId() : key),
                            "Customer " + (n.getCustomerId() != null ? n.getCustomerId() : "N/A") + " ("
                                    + (n.getLoanAccount() != null ? n.getLoanAccount() : "Account") + "): "
                                    + (n.getReason() != null ? n.getReason() : "Restructuring requested"),
                            "Review Digital Twin Simulation & Propose Restructured EMI",
                            List.of(
                                    safeFactor("Loan Account", n.getLoanAccount()),
                                    safeFactor("Requested Support",
                                            n.getRequestedSupport() != null ? n.getRequestedSupport() : "Flexible EMI"),
                                    safeFactor("Lifecycle Status",
                                            n.getStatus() != null ? n.getStatus().name() : "PENDING")),
                            existingMap.get(key)));
                }
            }
        } catch (Exception ex) {
            log.warn("Digital Twin recommendations check error: {}", ex.getMessage());
        }

        return items;
    }

    public List<RecommendationApprovalDocument> listApprovals() {
        FinviewPrincipal principal = BankContext.getCurrentPrincipal();
        String bankId = (principal != null && principal.getBankId() != null && !principal.getBankId().isBlank())
                ? principal.getBankId()
                : BankContext.resolveBankIdOrDefault("BANK-A");
        try {
            return approvalRepository.findByBankIdOrderByUpdatedAtDesc(bankId);
        } catch (Exception ex) {
            log.warn("Approvals list query warning for bank {}: {}", bankId, ex.getMessage());
            return Collections.emptyList();
        }
    }

    public RecommendationApprovalDocument decideRecommendation(
            String recommendationKey,
            DecisionRequest request,
            FinviewPrincipal principal) {
        String bankId = BankContext.requireBankIdForConfidentialAccess();
        if (principal.getRole() == FinviewRole.AUDITOR) {
            throw new AccessDeniedException(
                    "Auditors have read-only access and cannot approve or reject recommendations.");
        }
        if (request == null || request.decision() == null || request.decision().isBlank()) {
            throw new IllegalArgumentException("Decision is required (APPROVED, REJECTED, or MODIFIED).");
        }

        String normalizedStatus = switch (request.decision().trim().toUpperCase()) {
            case "APPROVE", "APPROVED" -> "APPROVED";
            case "REJECT", "REJECTED" -> "REJECTED";
            case "MODIFY", "MODIFIED" -> "MODIFIED";
            default -> throw new IllegalArgumentException("Invalid decision. Expected APPROVE, REJECT, or MODIFY.");
        };

        Map<String, Object> target = listRecommendations().stream()
                .filter(r -> recommendationKey.equals(r.get("recommendationKey")))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException(
                        "Recommendation not found for current bank: " + recommendationKey));

        Instant now = Instant.now();
        RecommendationApprovalDocument doc = approvalRepository
                .findByRecommendationKeyAndBankId(recommendationKey, bankId)
                .orElseGet(() -> RecommendationApprovalDocument.builder()
                        .recommendationKey(recommendationKey)
                        .bankId(bankId)
                        .createdAt(now)
                        .build());

        doc.setModule((String) target.get("module"));
        doc.setTitle((String) target.get("title"));
        doc.setSummary((String) target.get("summary"));
        doc.setSeverity((String) target.get("severity"));
        doc.setRecommendedAction((String) target.get("recommendedAction"));
        doc.setExplanation(String.valueOf(target.get("summary")));
        doc.setStatus(normalizedStatus);
        doc.setModifiedParameters(request.modifiedParameters());
        doc.setReviewerEmail(principal.getEmail());
        doc.setReviewerRole(principal.getRole().name());
        doc.setReviewerNotes(request.notes());
        doc.setUpdatedAt(now);

        RecommendationApprovalDocument saved = approvalRepository.save(doc);

        auditService.record(
                saved.getModule(),
                "RECOMMENDATION_" + normalizedStatus,
                "RECOMMENDATION",
                recommendationKey,
                principal.getEmail() + " marked " + recommendationKey + " as " + normalizedStatus
                        + (request.notes() != null && !request.notes().isBlank() ? ": " + request.notes() : ""),
                Map.of(
                        "status", normalizedStatus,
                        "recommendationKey", recommendationKey,
                        "modified", request.modifiedParameters() != null ? request.modifiedParameters() : Map.of()));
        return saved;
    }

    public List<FinviewAlertDocument> listAlerts() {
        FinviewPrincipal principal = BankContext.getCurrentPrincipal();
        String bankId = (principal != null && principal.getBankId() != null && !principal.getBankId().isBlank())
                ? principal.getBankId()
                : BankContext.resolveBankIdOrDefault("BANK-A");
        try {
            return alertRepository.findTop100ByBankIdOrderByCreatedAtDesc(bankId);
        } catch (Exception ex) {
            log.warn("Alerts lookup warning for bank {}: {}", bankId, ex.getMessage());
            return Collections.emptyList();
        }
    }

    public FinviewAlertDocument acknowledgeAlert(String alertId, FinviewPrincipal principal) {
        BankContext.requireBankIdForConfidentialAccess();
        if (principal.getRole() == FinviewRole.AUDITOR) {
            throw new AccessDeniedException("Auditors have read-only access.");
        }
        FinviewAlertDocument alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new NoSuchElementException("Alert not found: " + alertId));
        BankContext.assertResourceBelongsToCurrentBank(alert.getBankId(), "alert");
        alert.setAcknowledged(true);
        alert.setAcknowledgedBy(principal.getEmail());
        FinviewAlertDocument saved = alertRepository.save(alert);
        auditService.record(alert.getModule(), "ALERT_ACKNOWLEDGED", "ALERT", alertId,
                "Acknowledged alert: " + alert.getTitle(), Map.of());
        return saved;
    }

    private Map<String, Object> mergeWithApproval(
            String key,
            String bankId,
            String module,
            String severity,
            String title,
            String summary,
            String recommendedAction,
            List<Map<String, Object>> explainabilityFactors,
            RecommendationApprovalDocument saved) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("recommendationKey", key);
        map.put("bankId", bankId);
        map.put("module", module);
        map.put("severity", severity);
        map.put("title", title);
        map.put("summary", summary);
        map.put("recommendedAction", recommendedAction);
        map.put("explainabilityFactors",
                explainabilityFactors != null ? explainabilityFactors : Collections.emptyList());
        map.put("status", saved != null ? saved.getStatus() : "PENDING");
        map.put("reviewerEmail", saved != null ? saved.getReviewerEmail() : null);
        map.put("reviewerNotes", saved != null ? saved.getReviewerNotes() : null);
        map.put("modifiedParameters", saved != null ? saved.getModifiedParameters() : null);
        map.put("updatedAt", saved != null ? saved.getUpdatedAt() : null);
        return map;
    }
}
