package bank_decision_engine_backend;

import bank_decision_engine_backend.model.*;
import bank_decision_engine_backend.model.entity.ApplicationSettingEntity;
import bank_decision_engine_backend.model.entity.CrossBorderTransactionEntity;
import bank_decision_engine_backend.model.entity.PaymentStatusEventEntity;
import bank_decision_engine_backend.repository.*;
import bank_decision_engine_backend.service.SettlementService;
import bank_decision_engine_backend.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link TransactionService}.
 *
 * Verifies:
 * - Transaction creation with fee and recipient calculation
 * - Fully derived dashboard metrics from MongoDB records
 * - Filtering and lookup by unique payment reference
 * - Retrieval and safe update of application_settings (no secrets stored/exposed)
 * - Safe ledger clearing
 */
class TransactionServiceTest {

    private SettlementService settlementService;
    private TransactionRepository transactionRepository;
    private CrossBorderTransactionRepository crossBorderTxRepository;
    private PaymentRiskAssessmentRepository riskAssessmentRepository;
    private PaymentStatusEventRepository statusEventRepository;
    private ApplicationSettingRepository settingRepository;
    private MongoTemplate mongoTemplate;
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        settlementService = mock(SettlementService.class);
        transactionRepository = mock(TransactionRepository.class);
        crossBorderTxRepository = mock(CrossBorderTransactionRepository.class);
        riskAssessmentRepository = mock(PaymentRiskAssessmentRepository.class);
        statusEventRepository = mock(PaymentStatusEventRepository.class);
        settingRepository = mock(ApplicationSettingRepository.class);
        mongoTemplate = mock(MongoTemplate.class);

        transactionService = new TransactionService(
                settlementService,
                transactionRepository,
                crossBorderTxRepository,
                riskAssessmentRepository,
                statusEventRepository,
                settingRepository,
                mongoTemplate
        );
    }

    @Test
    @DisplayName("createTransaction calculates recipient amount, effective cost, and saves to repository")
    void createTransaction_calculatesValuesAndPersists() {
        TransactionRequest req = new TransactionRequest(
                new BigDecimal("500000"),
                "State Bank of India",
                "JPMorgan Chase",
                "India",
                "USA",
                "INR",
                "USD",
                24,
                "HIGH",
                "ROUTE-A",
                "SBI Direct Clearing",
                "Direct",
                new BigDecimal("83.10"),
                BigDecimal.ZERO,
                new BigDecimal("450.00"),
                new BigDecimal("150.00"),
                null,
                24,
                null,
                "India",
                "Commercial invoice",
                "Same Day",
                "SBI Direct Clearing",
                "JPMorgan Chase",
                "Direct",
                new BigDecimal("83.10"),
                "Low",
                "CONFIRMED",
                "Demo transaction"
        );

        TransactionResponse res = transactionService.createTransaction(req);

        assertNotNull(res);
        assertNotNull(res.transactionId());
        assertEquals("CONFIRMED", res.status());
        assertNotNull(res.recipientAmount());
        assertTrue(res.recipientAmount().compareTo(BigDecimal.ZERO) > 0);
        assertEquals(new BigDecimal("600.00"), res.effectiveCost());

        verify(crossBorderTxRepository, times(1)).save(any(CrossBorderTransactionEntity.class));
        verify(transactionRepository, times(1)).save(any(TransactionDocument.class));
    }

    @Test
    @DisplayName("getDashboardMetrics derives totals, status counts, and settlement latency accurately")
    void getDashboardMetrics_derivesAccurateKPIs() {
        CrossBorderTransactionEntity tx1 = new CrossBorderTransactionEntity();
        tx1.setPaymentReference("SBX-01");
        tx1.setPaymentStatus("PROCESSING");
        tx1.setPrincipalAmount(new BigDecimal("100000"));
        tx1.setTotalFees(new BigDecimal("500"));
        tx1.setEstimatedSettlementDurationHours(12);
        tx1.setEnvironmentMode("MOCK_SIMULATION");

        CrossBorderTransactionEntity tx2 = new CrossBorderTransactionEntity();
        tx2.setPaymentReference("SBX-02");
        tx2.setPaymentStatus("SANDBOX_COMPLETED");
        tx2.setPrincipalAmount(new BigDecimal("200000"));
        tx2.setTotalFees(new BigDecimal("700"));
        tx2.setEstimatedSettlementDurationHours(24);
        tx2.setEnvironmentMode("EXTERNAL_SANDBOX");

        CrossBorderTransactionEntity tx3 = new CrossBorderTransactionEntity();
        tx3.setPaymentReference("SBX-03");
        tx3.setPaymentStatus("SANDBOX_FAILED");
        tx3.setPrincipalAmount(new BigDecimal("50000"));
        tx3.setTotalFees(new BigDecimal("300"));
        tx3.setEstimatedSettlementDurationHours(6);
        tx3.setEnvironmentMode("MOCK_SIMULATION");

        when(crossBorderTxRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(tx1, tx2, tx3));
        when(riskAssessmentRepository.countBySeverityIgnoreCaseAndResolutionStatusIgnoreCase("HIGH", "UNDER_REVIEW")).thenReturn(1L);
        when(statusEventRepository.findTop15ByOrderByTimestampDesc()).thenReturn(List.of());

        Map<String, Object> metrics = transactionService.getDashboardMetrics();

        assertEquals(3L, metrics.get("totalTransactions"));
        assertEquals(1L, metrics.get("processingTransactions"));
        assertEquals(1L, metrics.get("sandboxCompletedTransactions"));
        assertEquals(1L, metrics.get("failedTransactions"));
        assertEquals(new BigDecimal("350000"), metrics.get("totalPrincipalInr"));
        assertEquals(new BigDecimal("1500"), metrics.get("totalFeesInr"));
        assertEquals(14.0, metrics.get("averageSettlementHours"));
        assertEquals(1L, metrics.get("highSeverityUnresolvedRisks"));
        assertEquals(1L, metrics.get("externalSandboxTransactions"));
        assertEquals(2L, metrics.get("mockSimulationTransactions"));
    }

    @Test
    @DisplayName("getTransactionByReference returns mapped transaction from cross_border_transactions")
    void getTransactionByReference_returnsEntityWhenFound() {
        CrossBorderTransactionEntity tx = new CrossBorderTransactionEntity();
        tx.setPaymentReference("SBX-FIND-ME");
        tx.setTransactionId("SBX-FIND-ME");
        tx.setSourceBank("HDFC Bank");
        tx.setDestinationBank("Bank of America");
        tx.setPaymentStatus("PROCESSING");
        tx.setPrincipalAmount(new BigDecimal("250000"));

        when(crossBorderTxRepository.findByPaymentReference("SBX-FIND-ME")).thenReturn(Optional.of(tx));

        Optional<TransactionResponse> opt = transactionService.getTransactionByReference("SBX-FIND-ME");

        assertTrue(opt.isPresent());
        assertEquals("SBX-FIND-ME", opt.get().paymentReference());
        assertEquals("PROCESSING", opt.get().status());
        assertEquals("HDFC Bank", opt.get().sourceBank());
    }

    @Test
    @DisplayName("getApplicationSettings returns non-secret config and does not expose passwords")
    void getApplicationSettings_returnsNonSecretConfig() {
        ApplicationSettingEntity entity = new ApplicationSettingEntity();
        entity.setSettingKey("DEFAULT_SYSTEM_CONFIG");
        entity.setActiveProviderMode("MOCK_SIMULATION");
        entity.setSupportedCorridors(List.of("India-to-USA (INR → USD)"));
        entity.setSupportedCurrencies(List.of("INR", "USD"));
        entity.setMaxSingleTransactionInr(new BigDecimal("1000000"));
        entity.setAutoReviewThresholdInr(new BigDecimal("750000"));
        entity.setStrictRiskGateEnabled(true);

        when(settingRepository.findBySettingKey("DEFAULT_SYSTEM_CONFIG")).thenReturn(Optional.of(entity));
        when(crossBorderTxRepository.count()).thenReturn(5L);

        Map<String, Object> settings = transactionService.getApplicationSettings();

        assertNotNull(settings);
        assertEquals("MOCK_SIMULATION", settings.get("activeProviderMode"));
        assertEquals(new BigDecimal("1000000"), settings.get("maxSingleTransactionInr"));
        assertEquals(new BigDecimal("750000"), settings.get("autoReviewThresholdInr"));
        assertTrue((Boolean) settings.get("strictRiskGateEnabled"));
        assertNull(settings.get("apiKey"));
        assertNull(settings.get("password"));
    }

    @Test
    @DisplayName("clearTransactions purges all transaction and status event collections")
    void clearTransactions_purgesCollections() {
        boolean result = transactionService.clearTransactions();

        assertTrue(result);
        verify(crossBorderTxRepository, times(1)).deleteAll();
        verify(transactionRepository, times(1)).deleteAll();
        verify(statusEventRepository, times(1)).deleteAll();
    }
}
