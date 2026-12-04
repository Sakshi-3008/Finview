package bank_decision_engine_backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import bank_decision_engine_backend.model.*;
import bank_decision_engine_backend.model.entity.FxQuoteEntity;
import bank_decision_engine_backend.model.entity.PaymentStatusEventEntity;
import bank_decision_engine_backend.service.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cross-border")
public class CrossBorderController {

    private final CrossBorderPaymentService crossBorderPaymentService;
    private final SettlementService settlementService;
    private final TransactionService transactionService;
    private final RiskManagementService riskManagementService;
    private final SandboxPaymentService sandboxPaymentService;
    private final SandboxProviderResolver sandboxProviderResolver;

    public CrossBorderController(
            CrossBorderPaymentService crossBorderPaymentService,
            SettlementService settlementService,
            TransactionService transactionService,
            RiskManagementService riskManagementService,
            SandboxPaymentService sandboxPaymentService,
            SandboxProviderResolver sandboxProviderResolver
    ) {
        this.crossBorderPaymentService = crossBorderPaymentService;
        this.settlementService = settlementService;
        this.transactionService = transactionService;
        this.riskManagementService = riskManagementService;
        this.sandboxPaymentService = sandboxPaymentService;
        this.sandboxProviderResolver = sandboxProviderResolver;
    }

    // =====================================================
    // HEALTH & REAL-TIME SYSTEM / DATABASE HEALTH
    // =====================================================
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("FinDecision Backend is Running");
    }

    @GetMapping("/system-health")
    public ResponseEntity<Map<String, Object>> systemHealth() {
        return ResponseEntity.ok(transactionService.getSystemHealth());
    }

    // =====================================================
    // PROVIDER STATUS & DIAGNOSTICS (EXTERNAL_SANDBOX vs MOCK)
    // =====================================================
    @GetMapping("/provider-status")
    public ResponseEntity<Map<String, Object>> getProviderStatus() {
        return ResponseEntity.ok(sandboxProviderResolver.getProviderDiagnostics());
    }

    // =====================================================
    // DYNAMIC DASHBOARD METRICS (DERIVED FROM MONGODB)
    // =====================================================
    @GetMapping("/dashboard-metrics")
    public ResponseEntity<Map<String, Object>> getDashboardMetrics() {
        return ResponseEntity.ok(transactionService.getDashboardMetrics());
    }

    // =====================================================
    // OPTIMIZE PAYMENT (GREEDY STRATEGY)
    // =====================================================
    @PostMapping("/optimize")
    public ResponseEntity<OptimizationResponse> optimize(
            @Valid @RequestBody PaymentRequest request
    ) {
        OptimizationResponse response = crossBorderPaymentService.optimize(request);
        transactionService.recordOptimization(request, response);
        return ResponseEntity.ok(response);
    }

    // =====================================================
    // GET DEMO ROUTES
    // =====================================================
    @GetMapping("/routes")
    public ResponseEntity<List<PaymentRoute>> getRoutes() {
        return ResponseEntity.ok(crossBorderPaymentService.getDefaultRoutes());
    }

    // =====================================================
    // MARKET
    // =====================================================
    @GetMapping("/market")
    public ResponseEntity<MarketResponse> market() {
        return ResponseEntity.ok(crossBorderPaymentService.getMarketData());
    }

    // =====================================================
    // SETTLEMENT OPTIONS
    // =====================================================
    @GetMapping("/settlement-options")
    public ResponseEntity<List<SettlementOption>> settlementOptions() {
        return ResponseEntity.ok(settlementService.getSettlementOptions());
    }

    // =====================================================
    // PROCEED / STORE TRANSACTION IN MONGODB
    // =====================================================
    @PostMapping("/transaction")
    public ResponseEntity<TransactionResponse> createTransaction(
            @Valid @RequestBody TransactionRequest request
    ) {
        return ResponseEntity.ok(transactionService.createTransaction(request));
    }

    // =====================================================
    // TRANSACTION HISTORY (FROM MONGODB)
    // =====================================================
    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> transactions() {
        return ResponseEntity.ok(transactionService.getTransactions());
    }

    // =====================================================
    // SINGLE TRANSACTION DETAILS
    // =====================================================
    @GetMapping("/transactions/{reference}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable String reference) {
        return transactionService.getTransactionByReference(reference)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // =====================================================
    // TRANSACTION STATUS EVENTS TIMELINE
    // =====================================================
    @GetMapping("/transactions/{reference}/events")
    public ResponseEntity<List<PaymentStatusEventEntity>> getStatusEvents(
            @PathVariable String reference
    ) {
        transactionService.getTransactionByReference(reference);
        return ResponseEntity.ok(sandboxPaymentService.getStatusEvents(reference));
    }

    // =====================================================
    // APPLICATION & CORRIDOR SETTINGS
    // =====================================================
    @GetMapping("/settings")
    public ResponseEntity<Map<String, Object>> getSettings() {
        return ResponseEntity.ok(transactionService.getApplicationSettings());
    }

    @PostMapping("/settings")
    public ResponseEntity<Map<String, Object>> updateSettings(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(transactionService.updateApplicationSettings(body != null ? body : Map.of()));
    }

    // =====================================================
    // CLEAR TRANSACTIONS
    // =====================================================
    @DeleteMapping("/transactions")
    public ResponseEntity<Map<String, Object>> clearTransactions() {
        boolean ok = transactionService.clearTransactions();
        return ResponseEntity.ok(Map.of("success", ok, "message", ok ? "All transaction records deleted" : "Failed to clear"));
    }

    // =====================================================
    // MONGODB STATUS & URL INFO
    // =====================================================
    @GetMapping("/mongo-status")
    public ResponseEntity<Map<String, Object>> mongoStatus() {
        return ResponseEntity.ok(transactionService.getMongoStatus());
    }

    // =====================================================
    // MONGODB DIAGNOSTICS (DATABASE & ALL 8 COLLECTIONS)
    // =====================================================
    @GetMapping("/mongo-diagnostics")
    public ResponseEntity<Map<String, Object>> mongoDiagnostics() {
        return ResponseEntity.ok(transactionService.getMongoDiagnostics());
    }

    // =====================================================
    // TEST MONGODB CONNECTION
    // =====================================================
    @PostMapping("/mongo/test-connection")
    public ResponseEntity<Map<String, Object>> testMongoConnection(
            @RequestBody(required = false) Map<String, String> body
    ) {
        String uri = (body != null) ? body.get("mongoUri") : null;
        return ResponseEntity.ok(transactionService.testConnection(uri));
    }

    // =====================================================
    // UPDATE MONGODB URI (DYNAMIC SWITCHING)
    // =====================================================
    @PostMapping("/mongo/update-uri")
    public ResponseEntity<Map<String, Object>> updateMongoUri(
            @RequestBody(required = false) Map<String, String> body
    ) {
        String uri = (body != null) ? body.get("mongoUri") : null;
        return ResponseEntity.ok(transactionService.updateMongoUri(uri));
    }

    // =====================================================
    // RISK MANAGEMENT (BACKWARD COMPATIBLE & EXPANDED)
    // =====================================================
    @GetMapping("/risks")
    public ResponseEntity<List<PaymentRisk>> risks() {
        return ResponseEntity.ok(riskManagementService.getActiveRisks());
    }

    @GetMapping("/risk-assessments")
    public ResponseEntity<List<RiskAssessmentResponse>> riskAssessments() {
        return ResponseEntity.ok(riskManagementService.getAllRiskAssessments());
    }

    @PostMapping("/risk/resolve")
    public ResponseEntity<?> resolveRisk(
            @RequestBody Map<String, String> body
    ) {
        String assessmentId = body.get("assessmentId");
        String action = body.get("action");
        String notes = body.get("notes");
        String reviewer = body.get("reviewer");

        if (assessmentId == null || assessmentId.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "assessmentId is required"));
        }

        return riskManagementService.resolveRisk(assessmentId, action, notes, reviewer)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // =====================================================
    // RECENT FX QUOTES
    // =====================================================
    @GetMapping("/quotes")
    public ResponseEntity<List<FxQuoteEntity>> quotes() {
        return ResponseEntity.ok(sandboxPaymentService.getRecentQuotes());
    }

    // =====================================================
    // SANDBOX: Submit India-to-USA payment
    // =====================================================
    @PostMapping("/sandbox/payment")
    public ResponseEntity<?> sandboxPayment(
            @Valid @RequestBody SandboxPaymentRequest request
    ) {
        try {
            SandboxPaymentResponse response = sandboxPaymentService.submitPayment(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "VALIDATION_FAILED",
                    "message", e.getMessage(),
                    "sandboxLabel", "SANDBOX / SIMULATION — validation error"
            ));
        } catch (PaymentRiskException e) {
            java.util.Map<String, Object> body = new java.util.LinkedHashMap<>();
            body.put("error", "REVIEW".equalsIgnoreCase(e.getDecision()) ? "PAYMENT_UNDER_REVIEW" : "PAYMENT_BLOCKED");
            body.put("decision", e.getDecision());
            body.put("ruleId", e.getRuleId());
            body.put("ruleName", e.getRuleName());
            body.put("explanation", e.getExplanation());
            body.put("assessmentId", e.getAssessmentId());
            body.put("message", e.getMessage());
            body.put("sandboxLabel", "SANDBOX / SIMULATION — " + ("REVIEW".equalsIgnoreCase(e.getDecision()) ? "compliance review required" : "risk gate blocked payment"));
            return ResponseEntity.status(403).body(body);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(403).body(Map.of(
                    "error", "PAYMENT_BLOCKED",
                    "message", e.getMessage(),
                    "sandboxLabel", "SANDBOX / SIMULATION — risk gate blocked payment"
            ));
        }
    }

    // =====================================================
    // SANDBOX: Advance status transition
    // =====================================================
    @PostMapping("/sandbox/simulate")
    public ResponseEntity<?> sandboxSimulate(
            @Valid @RequestBody SandboxSimulateRequest request
    ) {
        try {
            SandboxPaymentResponse response = sandboxPaymentService.simulateTransition(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "INVALID_REQUEST",
                    "message", e.getMessage()
            ));
        }
    }
}