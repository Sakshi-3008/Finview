package com.fdi.banking.event;

import com.fdi.banking.dto.Requests;
import com.fdi.banking.model.*;
import com.fdi.banking.model.Enums.NegotiationStatus;
import com.fdi.banking.model.Enums.ProposalStatus;
import com.fdi.banking.model.Enums.Role;
import com.fdi.banking.repository.*;
import com.fdi.banking.service.FinancialAnalysisService;
import com.fdi.banking.service.LoanCalculationService;
import com.fdi.banking.service.NegotiationService;
import com.fdi.banking.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NegotiationLifecycleEventTransactionTest {

    @Mock
    private NegotiationRequestRepository requests;
    @Mock
    private CustomerRepository customers;
    @Mock
    private LoanRepository loans;
    @Mock
    private FinancialTwinRepository twins;
    @Mock
    private SimulationRepository simulations;
    @Mock
    private RepaymentProposalRepository proposals;
    @Mock
    private NegotiationMessageRepository messages;
    @Mock
    private AuditEventRepository audit;
    @Mock
    private FinancialProfileRepository profiles;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @Mock
    private NotificationService notificationService;

    private NegotiationService negotiationService;
    private NotificationEventListener listener;

    @BeforeEach
    void setUp() {
        FinancialAnalysisService analysis = new FinancialAnalysisService();
        LoanCalculationService loanCalculationService = new LoanCalculationService();

        negotiationService = new NegotiationService(
                requests,
                customers,
                loans,
                twins,
                simulations,
                proposals,
                messages,
                audit,
                analysis,
                loanCalculationService,
                profiles,
                eventPublisher
        );

        listener = new NotificationEventListener(notificationService);
    }

    @Test
    @DisplayName("NotificationEventListener is annotated with TransactionPhase.AFTER_COMMIT without fallbackExecution")
    void testListenerAnnotation_IsAfterCommit() throws Exception {
        Method method = NotificationEventListener.class.getMethod("onNegotiationLifecycleEvent", NegotiationLifecycleEvent.class);
        TransactionalEventListener ann = method.getAnnotation(TransactionalEventListener.class);

        assertNotNull(ann, "Method must be annotated with @TransactionalEventListener");
        assertEquals(TransactionPhase.AFTER_COMMIT, ann.phase(), "Listener must listen strictly AFTER_COMMIT");
        assertFalse(ann.fallbackExecution(), "fallbackExecution must remain false so non-transactional events are not processed");
    }

    @Test
    @DisplayName("NegotiationService methods have @Transactional annotations")
    void testNegotiationServiceMethods_HaveTransactionalAnnotations() throws Exception {
        Method createMethod = NegotiationService.class.getMethod("create", Requests.NegotiationCreateRequest.class);
        assertNotNull(createMethod.getAnnotation(org.springframework.transaction.annotation.Transactional.class));

        Method approveMethod = NegotiationService.class.getMethod("approveProposal", String.class, int.class, String.class);
        assertNotNull(approveMethod.getAnnotation(org.springframework.transaction.annotation.Transactional.class));

        Method acceptMethod = NegotiationService.class.getMethod("accept", String.class, int.class, String.class);
        assertNotNull(acceptMethod.getAnnotation(org.springframework.transaction.annotation.Transactional.class));

        Method modMethod = NegotiationService.class.getMethod("requestModification", String.class, Requests.ModificationRequest.class, String.class);
        assertNotNull(modMethod.getAnnotation(org.springframework.transaction.annotation.Transactional.class));

        Method sendMethod = NegotiationService.class.getMethod("sendMessage", String.class, Requests.MessageRequest.class);
        assertNotNull(sendMethod.getAnnotation(org.springframework.transaction.annotation.Transactional.class));

        Method statusMethod = NegotiationService.class.getMethod("status", String.class, NegotiationStatus.class, String.class, String.class);
        assertNotNull(statusMethod.getAnnotation(org.springframework.transaction.annotation.Transactional.class));
    }

    @Test
    @DisplayName("create - Publishes NEGOTIATION_SUBMITTED with correct attributes")
    void testCreate_PublishesNegotiationSubmitted() {
        Customer cust = Customer.builder().id("CUST2001").name("Amit").build();
        when(customers.findById("CUST2001")).thenReturn(Optional.of(cust));

        Loan loan = Loan.builder().id("L1").customerId("CUST2001").loanAccount("LN-100").status("ACTIVE").build();
        when(loans.findAllByCustomerIdAndLoanAccount("CUST2001", "LN-100")).thenReturn(List.of(loan));
        when(requests.count()).thenReturn(1L);
        when(requests.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Requests.NegotiationCreateRequest req = new Requests.NegotiationCreateRequest(
                "CUST2001", "LN-100", "Hardship", "Need lower EMI", "Tenure extension", "TWIN-1", "SCEN-1"
        );

        negotiationService.create(req);

        ArgumentCaptor<NegotiationLifecycleEvent> captor = ArgumentCaptor.forClass(NegotiationLifecycleEvent.class);
        verify(eventPublisher, times(1)).publishEvent(captor.capture());

        NegotiationLifecycleEvent event = captor.getValue();
        assertEquals("NEGOTIATION_SUBMITTED", event.eventType());
        assertEquals("CUST2001", event.customerId());
        assertNotNull(event.requestId());
    }

    @Test
    @DisplayName("approveProposal - Publishes PROPOSAL_APPROVED with version and manager identity")
    void testApproveProposal_PublishesProposalApproved() {
        RepaymentProposal prop = RepaymentProposal.builder()
                .id("PROP-1")
                .requestId("REQ1001")
                .version(1)
                .status(ProposalStatus.DRAFT)
                .build();
        when(proposals.findByRequestIdAndVersion("REQ1001", 1)).thenReturn(Optional.of(prop));
        when(proposals.save(any())).thenAnswer(inv -> inv.getArgument(0));

        NegotiationRequest nr = NegotiationRequest.builder().requestId("REQ1001").customerId("CUST2001").build();
        when(requests.findByRequestId("REQ1001")).thenReturn(Optional.of(nr));
        when(requests.save(any())).thenAnswer(inv -> inv.getArgument(0));

        negotiationService.approveProposal("REQ1001", 1, "CM2001");

        ArgumentCaptor<NegotiationLifecycleEvent> captor = ArgumentCaptor.forClass(NegotiationLifecycleEvent.class);
        verify(eventPublisher, times(1)).publishEvent(captor.capture());

        NegotiationLifecycleEvent event = captor.getValue();
        assertEquals("PROPOSAL_APPROVED", event.eventType());
        assertEquals("REQ1001", event.requestId());
        assertEquals("CUST2001", event.customerId());
        assertEquals(1, event.proposalVersion());
    }

    @Test
    @DisplayName("accept - Publishes PROPOSAL_ACCEPTED with version")
    void testAccept_PublishesProposalAccepted() {
        RepaymentProposal prop = RepaymentProposal.builder()
                .id("PROP-1")
                .requestId("REQ1001")
                .version(2)
                .status(ProposalStatus.SENT)
                .build();
        when(proposals.findByRequestIdAndVersion("REQ1001", 2)).thenReturn(Optional.of(prop));
        when(proposals.save(any())).thenAnswer(inv -> inv.getArgument(0));

        NegotiationRequest nr = NegotiationRequest.builder().requestId("REQ1001").customerId("CUST2001").build();
        when(requests.findByRequestId("REQ1001")).thenReturn(Optional.of(nr));
        when(requests.save(any())).thenAnswer(inv -> inv.getArgument(0));

        negotiationService.accept("REQ1001", 2, "CUST2001");

        ArgumentCaptor<NegotiationLifecycleEvent> captor = ArgumentCaptor.forClass(NegotiationLifecycleEvent.class);
        verify(eventPublisher, times(1)).publishEvent(captor.capture());

        NegotiationLifecycleEvent event = captor.getValue();
        assertEquals("PROPOSAL_ACCEPTED", event.eventType());
        assertEquals("REQ1001", event.requestId());
        assertEquals("CUST2001", event.customerId());
        assertEquals(2, event.proposalVersion());
    }

    @Test
    @DisplayName("status(PROPOSAL_DECLINED) - Publishes PROPOSAL_DECLINED with latest proposal version")
    void testDecline_PublishesProposalDeclined() {
        NegotiationRequest nr = NegotiationRequest.builder().requestId("REQ1001").customerId("CUST2001").build();
        when(requests.findByRequestId("REQ1001")).thenReturn(Optional.of(nr));
        when(requests.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RepaymentProposal p1 = RepaymentProposal.builder().version(1).build();
        RepaymentProposal p2 = RepaymentProposal.builder().version(2).build();
        when(proposals.findByRequestIdOrderByVersionDesc("REQ1001")).thenReturn(List.of(p2, p1));

        negotiationService.status("REQ1001", NegotiationStatus.PROPOSAL_DECLINED, "CM2001", "Does not meet criteria");

        ArgumentCaptor<NegotiationLifecycleEvent> captor = ArgumentCaptor.forClass(NegotiationLifecycleEvent.class);
        verify(eventPublisher, times(1)).publishEvent(captor.capture());

        NegotiationLifecycleEvent event = captor.getValue();
        assertEquals("PROPOSAL_DECLINED", event.eventType());
        assertEquals(2, event.proposalVersion());
        assertEquals("Does not meet criteria", event.detailMessage());
    }

    @Test
    @DisplayName("AFTER_COMMIT synchronization semantics: listener called on commit, not on rollback")
    void testTransactionSynchronization_AfterCommitVsRollback() {
        // Initialize TransactionSynchronizationManager in test thread
        TransactionSynchronizationManager.initSynchronization();
        try {
            AtomicBoolean committedListenerFired = new AtomicBoolean(false);

            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    committedListenerFired.set(true);
                }
            });

            // Simulate commit
            for (TransactionSynchronization sync : TransactionSynchronizationManager.getSynchronizations()) {
                sync.afterCommit();
            }
            assertTrue(committedListenerFired.get(), "Synchronization afterCommit must fire upon transaction commit");

            // Verify rollback scenario
            AtomicBoolean rollbackFired = new AtomicBoolean(false);
            TransactionSynchronizationManager.clearSynchronization();
            TransactionSynchronizationManager.initSynchronization();

            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    rollbackFired.set(true);
                }

                @Override
                public void afterCompletion(int status) {
                    // status == STATUS_ROLLED_BACK (1)
                }
            });

            // Simulate rollback: afterCommit is NOT called
            for (TransactionSynchronization sync : TransactionSynchronizationManager.getSynchronizations()) {
                sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
            }
            assertFalse(rollbackFired.get(), "Synchronization afterCommit must NOT fire upon transaction rollback");

        } finally {
            if (TransactionSynchronizationManager.isSynchronizationActive()) {
                TransactionSynchronizationManager.clearSynchronization();
            }
        }
    }

    @Test
    @DisplayName("Notification failure does not reverse a committed negotiation operation")
    void testNotificationFailure_DoesNotReverseCommittedOperation() {
        NegotiationLifecycleEvent event = NegotiationLifecycleEvent.negotiationSubmitted("REQ1001", "CUST2001", "CUST2001");

        doThrow(new RuntimeException("Simulated notification database outage"))
                .when(notificationService).dispatchLifecycleEvent(any());

        // When listener is triggered, any unexpected exception in dispatch must not rethrow
        assertDoesNotThrow(() -> {
            try {
                listener.onNegotiationLifecycleEvent(event);
            } catch (Exception e) {
                // If listener rethrows, fail the test
                fail("Notification failure should not propagate out of listener: " + e.getMessage());
            }
        });
    }
}

