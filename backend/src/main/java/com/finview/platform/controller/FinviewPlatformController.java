package com.finview.platform.controller;

import com.finview.platform.model.BankDocument;
import com.finview.platform.model.FinviewAlertDocument;
import com.finview.platform.model.FinviewAuditLogDocument;
import com.finview.platform.model.FinviewUserDocument;
import com.finview.platform.model.RecommendationApprovalDocument;
import com.finview.platform.repository.BankRepository;
import com.finview.platform.repository.FinviewAuditLogRepository;
import com.finview.platform.repository.FinviewUserRepository;
import com.finview.platform.security.BankContext;
import com.finview.platform.security.FinviewPrincipal;
import com.finview.platform.service.FinviewAuditService;
import com.finview.platform.service.FinviewRecommendationService;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/finview")
public class FinviewPlatformController {

    private static final Logger log = LoggerFactory.getLogger(FinviewPlatformController.class);

    private final FinviewRecommendationService recommendationService;
    private final FinviewAuditLogRepository auditLogRepository;
    private final FinviewUserRepository userRepository;
    private final BankRepository bankRepository;
    private final FinviewAuditService auditService;
    private final MongoTemplate mongoTemplate;
    private final String highsServiceUrl;

    public FinviewPlatformController(
            FinviewRecommendationService recommendationService,
            FinviewAuditLogRepository auditLogRepository,
            FinviewUserRepository userRepository,
            BankRepository bankRepository,
            FinviewAuditService auditService,
            MongoTemplate mongoTemplate,
            @Value("${finview.modules.highs-url:http://127.0.0.1:8000}") String highsServiceUrl) {
        this.recommendationService = recommendationService;
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.bankRepository = bankRepository;
        this.auditService = auditService;
        this.mongoTemplate = mongoTemplate;
        this.highsServiceUrl = highsServiceUrl;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        boolean mongoUp = false;
        try {
            mongoTemplate.executeCommand(new Document("ping", 1));
            mongoUp = true;
        } catch (Exception ignored) {
        }

        boolean highsUp = false;
        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(1200)).build();
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(highsServiceUrl.replaceAll("/+$", "") + "/health"))
                    .timeout(Duration.ofMillis(1200))
                    .GET()
                    .build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            highsUp = resp.statusCode() >= 200 && resp.statusCode() < 300;
        } catch (Exception ignored) {
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", mongoUp ? "UP" : "DEGRADED");
        body.put("platform", "FINVIEW — Financial Decision Intelligence Platform");
        body.put("mongodb", mongoUp ? "CONNECTED" : "DISCONNECTED");
        body.put("highsSolverService", highsUp ? "UP" : "OFFLINE");
        body.put("timestamp", Instant.now().toString());
        return ResponseEntity.ok(body);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(@AuthenticationPrincipal FinviewPrincipal principal) {
        try {
            if (principal == null) {
                principal = BankContext.getCurrentPrincipal();
            }
            return ResponseEntity.ok(recommendationService.getDashboard(principal));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Forbidden", "message", ex.getMessage()));
        } catch (Exception ex) {
            log.error("FinView dashboard aggregation failed:", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal Server Error", "message",
                            ex.getMessage() != null ? ex.getMessage() : "Dashboard aggregation failed"));
        }
    }

    @GetMapping("/recommendations")
    public ResponseEntity<?> recommendations() {
        try {
            return ResponseEntity.ok(recommendationService.listRecommendations());
        } catch (Exception ex) {
            log.error("FinView recommendations list failed:", ex);
            return ResponseEntity.ok(Collections.emptyList());
        }
    }

    @GetMapping("/approvals")
    public ResponseEntity<?> approvals() {
        try {
            return ResponseEntity.ok(recommendationService.listApprovals());
        } catch (Exception ex) {
            log.error("FinView approvals list failed:", ex);
            return ResponseEntity.ok(Collections.emptyList());
        }
    }

    @PostMapping("/recommendations/{key}/decide")
    public ResponseEntity<?> decideRecommendation(
            @PathVariable String key,
            @RequestBody FinviewRecommendationService.DecisionRequest request,
            @AuthenticationPrincipal FinviewPrincipal principal) {
        try {
            return ResponseEntity.ok(recommendationService.decideRecommendation(key, request, principal));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/alerts")
    public ResponseEntity<?> alerts() {
        try {
            return ResponseEntity.ok(recommendationService.listAlerts());
        } catch (Exception ex) {
            log.error("FinView alerts query failed:", ex);
            return ResponseEntity.ok(Collections.emptyList());
        }
    }

    @PostMapping("/alerts/{id}/ack")
    public ResponseEntity<?> acknowledgeAlert(
            @PathVariable String id,
            @AuthenticationPrincipal FinviewPrincipal principal) {
        try {
            return ResponseEntity.ok(recommendationService.acknowledgeAlert(id, principal));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/audit")
    public ResponseEntity<List<FinviewAuditLogDocument>> audit(@AuthenticationPrincipal FinviewPrincipal principal) {
        if (principal == null) {
            throw new AccessDeniedException("Authentication required.");
        }
        if (principal.isAdmin()) {
            // Admin sees ONLY platform-level non-confidential governance/auth events
            return ResponseEntity.ok(
                    auditLogRepository.findTop100ByOrderByTimestampDesc().stream()
                            .filter(a -> "PLATFORM".equalsIgnoreCase(a.getModule()))
                            .toList());
        }
        String bankId = BankContext.requireBankIdForConfidentialAccess();
        return ResponseEntity.ok(auditLogRepository.findTop100ByBankIdOrderByTimestampDesc(bankId));
    }

    @GetMapping(value = "/reports/export", produces = "text/csv")
    public ResponseEntity<String> exportCsv() {
        String bankId = BankContext.requireBankIdForConfidentialAccess();
        List<FinviewAuditLogDocument> logs = auditLogRepository.findTop100ByBankIdOrderByTimestampDesc(bankId);

        StringBuilder csv = new StringBuilder();
        csv.append("timestamp,bankId,module,action,resourceType,resourceId,actorEmail,actorRole,summary\n");
        for (FinviewAuditLogDocument l : logs) {
            csv.append(csvEscape(l.getTimestamp() != null ? l.getTimestamp().toString() : "")).append(',')
                    .append(csvEscape(l.getBankId())).append(',')
                    .append(csvEscape(l.getModule())).append(',')
                    .append(csvEscape(l.getAction())).append(',')
                    .append(csvEscape(l.getResourceType())).append(',')
                    .append(csvEscape(l.getResourceId())).append(',')
                    .append(csvEscape(l.getActorEmail())).append(',')
                    .append(csvEscape(l.getActorRole())).append(',')
                    .append(csvEscape(l.getSummary())).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"finview-" + bankId + "-audit-report.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.toString());
    }

    // ─── ADMIN-ONLY AGGREGATED ANALYTICS & GOVERNANCE (ZERO CONFIDENTIAL BANK
    // FINANCIALS) ───

    @GetMapping("/admin/dashboard")
    public ResponseEntity<Map<String, Object>> adminDashboard(@AuthenticationPrincipal FinviewPrincipal principal) {
        requireAdmin(principal);

        List<BankDocument> banks = bankRepository.findAll();
        List<FinviewUserDocument> users = userRepository.findAll();

        Map<String, Long> usersByRole = new LinkedHashMap<>();
        long activeUsers = 0;
        for (FinviewUserDocument u : users) {
            if (u.isActive())
                activeUsers++;
            String roleName = u.getRole() != null ? u.getRole().name() : "UNKNOWN";
            usersByRole.put(roleName, usersByRole.getOrDefault(roleName, 0L) + 1);
        }

        // Aggregated system-level counts ONLY (no amounts, balances, customer PII, or
        // transactions)
        List<Map<String, Object>> bankStats = new ArrayList<>();
        for (BankDocument bank : banks) {
            String code = bank.getId() != null ? bank.getId() : bank.getCode();
            long userCount = users.stream().filter(u -> Objects.equals(code, u.getBankId())).count();
            Query bankQuery = Query.query(Criteria.where("bankId").is(code));
            long assessmentVol = safeCount(bankQuery, "assessments");
            long crossBorderVol = safeCount(bankQuery, "cross_border_transactions");
            long branchCount = safeCount(bankQuery, "branches");
            long negotiationVol = safeCount(bankQuery, "fdi_negotiation_requests");

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("bankId", code);
            row.put("bankName", bank.getName());
            row.put("status", bank.getStatus());
            row.put("registeredUsers", userCount);
            row.put("moduleActivityVolume", Map.of(
                    "liquidityBranches", branchCount,
                    "intentAssessments", assessmentVol,
                    "digitalTwinCases", negotiationVol,
                    "crossBorderPayments", crossBorderVol));
            bankStats.add(row);
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("scope", "PLATFORM_AGGREGATE_NON_CONFIDENTIAL");
        resp.put("totalBanks", banks.size());
        resp.put("totalUsers", users.size());
        resp.put("activeUsers", activeUsers);
        resp.put("usersByRole", usersByRole);
        resp.put("bankMetrics", bankStats);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/admin/banks")
    public ResponseEntity<List<BankDocument>> adminBanks(@AuthenticationPrincipal FinviewPrincipal principal) {
        requireAdmin(principal);
        return ResponseEntity.ok(bankRepository.findAll());
    }

    @PostMapping("/admin/banks")
    public ResponseEntity<?> adminCreateBank(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal FinviewPrincipal principal) {
        requireAdmin(principal);
        String name = body.get("name");
        if (name == null || name.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Bank name is required"));
        }
        Optional<BankDocument> existing = bankRepository.findByNameIgnoreCase(name.trim());
        if (existing.isPresent()) {
            return ResponseEntity.ok(existing.get());
        }
        String code = "BANK-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        BankDocument bank = bankRepository.save(BankDocument.builder()
                .id(code)
                .name(name.trim())
                .code(code)
                .country(body.getOrDefault("country", "Global"))
                .baseCurrency(body.getOrDefault("baseCurrency", "USD"))
                .status("ACTIVE")
                .createdAt(Instant.now())
                .build());
        auditService.recordForBank(BankContext.SYSTEM_BANK_ID, principal.getEmail(), "ADMIN",
                "PLATFORM", "BANK_CREATED", "BANK", code, "Admin registered bank " + bank.getName(), Map.of());
        return ResponseEntity.status(HttpStatus.CREATED).body(bank);
    }

    @GetMapping("/admin/users")
    public ResponseEntity<List<Map<String, Object>>> adminUsers(@AuthenticationPrincipal FinviewPrincipal principal) {
        requireAdmin(principal);
        List<Map<String, Object>> result = userRepository.findAll().stream()
                .map(u -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", u.getId());
                    m.put("email", u.getEmail());
                    m.put("displayName", u.getDisplayName());
                    m.put("role", u.getRole() != null ? u.getRole().name() : null);
                    m.put("roleLabel", u.getRole() != null ? u.getRole().getLabel() : null);
                    m.put("bankId", u.getBankId());
                    m.put("bankName", u.getBankName());
                    m.put("active", u.isActive());
                    m.put("createdAt", u.getCreatedAt());
                    return m;
                })
                .toList();
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/admin/users/{id}")
    public ResponseEntity<?> adminUpdateUserStatus(
            @PathVariable String id,
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal FinviewPrincipal principal) {
        requireAdmin(principal);
        FinviewUserDocument user = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + id));
        if (body.containsKey("active")) {
            user.setActive(Boolean.TRUE.equals(body.get("active")));
            user.setUpdatedAt(Instant.now());
            userRepository.save(user);
            auditService.recordForBank(BankContext.SYSTEM_BANK_ID, principal.getEmail(), "ADMIN",
                    "PLATFORM", "USER_STATUS_UPDATED", "USER", id,
                    "Updated active=" + user.isActive() + " for " + user.getEmail(), Map.of());
        }
        return ResponseEntity.ok(Map.of("id", user.getId(), "email", user.getEmail(), "active", user.isActive()));
    }

    private void requireAdmin(FinviewPrincipal principal) {
        if (principal == null || !principal.isAdmin()) {
            throw new AccessDeniedException("Admin role required.");
        }
    }

    private long safeCount(Query q, String collection) {
        try {
            return mongoTemplate.collectionExists(collection) ? mongoTemplate.count(q, collection) : 0L;
        } catch (Exception e) {
            return 0L;
        }
    }

    private String csvEscape(String val) {
        if (val == null)
            return "\"\"";
        String clean = val.replace("\"", "\"\"");
        return "\"" + clean + "\"";
    }
}
