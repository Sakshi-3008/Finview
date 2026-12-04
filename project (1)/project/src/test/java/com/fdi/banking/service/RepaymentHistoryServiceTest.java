package com.fdi.banking.service;

import com.fdi.banking.dto.RepaymentHistoryDTO.*;
import com.fdi.banking.model.Enums.Role;
import com.fdi.banking.model.NegotiationRequest;
import com.fdi.banking.model.RepaymentHistory;
import com.fdi.banking.repository.NegotiationRequestRepository;
import com.fdi.banking.repository.RepaymentHistoryRepository;
import com.fdi.banking.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RepaymentHistoryServiceTest {

        @Mock
        private RepaymentHistoryRepository repaymentHistoryRepository;

        @Mock
        private NegotiationRequestRepository negotiationRequestRepository;

        @InjectMocks
        private RepaymentHistoryService repaymentHistoryService;

        private UserPrincipal customerPrincipal;
        private UserPrincipal otherCustomerPrincipal;
        private UserPrincipal managerPrincipal;
        private UserPrincipal secondManagerPrincipal;

        @BeforeEach
        void setUp() {
                customerPrincipal = new UserPrincipal("CUST2001", "$2a$10$dummyHash", Role.CUSTOMER, "CUST2001",
                                "Amit Sharma", true);
                otherCustomerPrincipal = new UserPrincipal("CUST2002", "$2a$10$dummyHash", Role.CUSTOMER, "CUST2002",
                                "Rohit Verma", true);
                managerPrincipal = new UserPrincipal("CM2001", "$2a$10$dummyHash", Role.CREDIT_MANAGER, null,
                                "Priya Deshmukh", true);
                secondManagerPrincipal = new UserPrincipal("CM2002", "$2a$10$dummyHash", Role.CREDIT_MANAGER, null,
                                "Rahul Nair", true);
        }

        @Test
        @DisplayName("getRepaymentHistoryForCustomer - Success for matching customer ownership")
        void testCustomerAccess_Success() {
                RepaymentHistory rh = RepaymentHistory.builder()
                                .id("RH2001")
                                .customerId("CUST2001")
                                .loanAccount("LN-4829107")
                                .month("Sep")
                                .paid(22000)
                                .balance(380000)
                                .status("Paid")
                                .recordedAt(Instant.now())
                                .source(null) // legacy NULL
                                .build();

                Page<RepaymentHistory> page = new PageImpl<>(List.of(rh));
                when(repaymentHistoryRepository.findAll(any(Specification.class), any(Pageable.class)))
                                .thenReturn(page);

                RepaymentHistoryPageResponse response = repaymentHistoryService.getRepaymentHistoryForCustomer(
                                "CUST2001", customerPrincipal, 0, 20, null, null, null);

                assertNotNull(response);
                assertEquals(1, response.content().size());
                RepaymentRecordResponse item = response.content().get(0);
                assertEquals("RH2001", item.id());
                assertEquals("CUST2001", item.customerId());
                assertEquals("IMPORTED_LEDGER", item.source());
                assertTrue(item.isLegacyRecord(), "Record with NULL source should be identified as legacy record");
        }

        @Test
        @DisplayName("getRepaymentHistoryForCustomer - Throws AccessDeniedException when Customer A requests Customer B")
        void testCustomerAccess_ForbiddenForOtherCustomer() {
                assertThrows(AccessDeniedException.class, () -> repaymentHistoryService.getRepaymentHistoryForCustomer(
                                "CUST2002", customerPrincipal, 0, 20, null, null, null));
                verify(repaymentHistoryRepository, never()).findAll(any(Specification.class), any(Pageable.class));
        }

        @Test
        @DisplayName("getRepaymentHistoryForCustomer - Throws AccessDeniedException when Credit Manager calls customer endpoint")
        void testCustomerAccess_ForbiddenForCreditManager() {
                assertThrows(AccessDeniedException.class, () -> repaymentHistoryService.getRepaymentHistoryForCustomer(
                                "CUST2001", managerPrincipal, 0, 20, null, null, null));
                verify(repaymentHistoryRepository, never()).findAll(any(Specification.class), any(Pageable.class));
        }

        @Test
        @DisplayName("getRepaymentHistoryForManager - Shared-pool authorization allows manager access to case assigned to another manager")
        void testManagerAccess_SharedPoolAccessAllowed() {
                // Case assigned to CM2002, accessed by CM2001
                NegotiationRequest request = NegotiationRequest.builder()
                                .id("REQDOC2001")
                                .requestId("REQ2001")
                                .customerId("CUST2001")
                                .creditManagerId("CM2002") // Assigned to another manager
                                .loanAccount("LN-4829107")
                                .build();
                when(negotiationRequestRepository.findByRequestId("REQ2001")).thenReturn(Optional.of(request));

                RepaymentHistory rh = RepaymentHistory.builder()
                                .id("RH2002")
                                .customerId("CUST2001")
                                .loanAccount("LN-4829107")
                                .month("Aug")
                                .paid(22000)
                                .balance(402000)
                                .status("Paid")
                                .recordedAt(Instant.now())
                                .source("IMPORTED_LEDGER")
                                .build();

                Page<RepaymentHistory> page = new PageImpl<>(List.of(rh));
                when(repaymentHistoryRepository.findAll(any(Specification.class), any(Pageable.class)))
                                .thenReturn(page);

                // CM2001 accesses the shared-pool case
                RepaymentHistoryPageResponse response = repaymentHistoryService.getRepaymentHistoryForManager(
                                "REQ2001", managerPrincipal, 0, 20, null, null, null);

                assertNotNull(response);
                assertEquals(1, response.content().size());
                assertEquals("CUST2001", response.content().get(0).customerId());
                assertFalse(response.content().get(0).isLegacyRecord(), "Record with explicit source is not legacy");
        }

        @Test
        @DisplayName("getRepaymentHistoryForManager - Shared-pool authorization allows manager access to unassigned case")
        void testManagerAccess_UnassignedCaseAllowed() {
                NegotiationRequest request = NegotiationRequest.builder()
                                .id("REQDOC2002")
                                .requestId("REQ2002")
                                .customerId("CUST2001")
                                .creditManagerId(null) // Unassigned pool case
                                .loanAccount("LN-4829107")
                                .build();
                when(negotiationRequestRepository.findByRequestId("REQ2002")).thenReturn(Optional.of(request));

                Page<RepaymentHistory> emptyPage = new PageImpl<>(Collections.emptyList());
                when(repaymentHistoryRepository.findAll(any(Specification.class), any(Pageable.class)))
                                .thenReturn(emptyPage);

                RepaymentHistoryPageResponse response = repaymentHistoryService.getRepaymentHistoryForManager(
                                "REQ2002", secondManagerPrincipal, 0, 20, null, null, null);

                assertNotNull(response);
                assertTrue(response.empty());
        }

        @Test
        @DisplayName("getRepaymentHistoryForManager - Throws AccessDeniedException when Customer calls manager endpoint")
        void testManagerAccess_ForbiddenForCustomer() {
                assertThrows(AccessDeniedException.class, () -> repaymentHistoryService.getRepaymentHistoryForManager(
                                "REQ2001", customerPrincipal, 0, 20, null, null, null));
                verify(negotiationRequestRepository, never()).findByRequestId(anyString());
        }

        @Test
        @DisplayName("getRepaymentHistoryForManager - Throws NoSuchElementException when negotiation case does not exist")
        void testManagerAccess_CaseNotFound() {
                when(negotiationRequestRepository.findByRequestId("REQ_NONEXISTENT")).thenReturn(Optional.empty());
                when(negotiationRequestRepository.findById("REQ_NONEXISTENT")).thenReturn(Optional.empty());

                assertThrows(NoSuchElementException.class, () -> repaymentHistoryService.getRepaymentHistoryForManager(
                                "REQ_NONEXISTENT", managerPrincipal, 0, 20, null, null, null));
        }

        @Test
        @DisplayName("Pagination Validation - Rejects negative page and size outside 1..100")
        void testPaginationValidation() {
                assertThrows(IllegalArgumentException.class,
                                () -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                                customerPrincipal, -1, 20, null, null, null));

                assertThrows(IllegalArgumentException.class, () -> repaymentHistoryService
                                .getRepaymentHistoryForCustomer("CUST2001", customerPrincipal, 0, 0, null, null, null));

                assertThrows(IllegalArgumentException.class,
                                () -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                                customerPrincipal, 0, 101, null, null, null));
        }

        @Test
        @DisplayName("Filter Validation - Status and Source Validation")
        void testStatusAndSourceValidation() {
                // Invalid status
                assertThrows(IllegalArgumentException.class,
                                () -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                                customerPrincipal, 0, 20, null, "INVALID_STATUS", null));

                // Blank status
                assertThrows(IllegalArgumentException.class,
                                () -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                                customerPrincipal, 0, 20, null, "   ", null));

                // Invalid source
                assertThrows(IllegalArgumentException.class,
                                () -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                                customerPrincipal, 0, 20, null, null, "FABRICATED_SOURCE"));

                // Blank source
                assertThrows(IllegalArgumentException.class,
                                () -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                                customerPrincipal, 0, 20, null, null, "   "));
        }

        @Test
        @DisplayName("LoanAccount Validation - Accepts legitimate formats")
        void testLoanAccountValidation_LegitimateFormatsAccepted() {
                Page<RepaymentHistory> page = new PageImpl<>(Collections.emptyList());
                when(repaymentHistoryRepository.findAll(any(Specification.class), any(Pageable.class)))
                                .thenReturn(page);

                // Standard seed data format
                assertDoesNotThrow(() -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                customerPrincipal, 0, 20, "LN-4829107", null, null));

                // Customer ID suffix format
                assertDoesNotThrow(() -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                customerPrincipal, 0, 20, "LN-CUST2001", null, null));

                // No-loan format
                assertDoesNotThrow(() -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                customerPrincipal, 0, 20, "NO-LOAN-CUST2001", null, null));

                // Short valid format (e.g. LN-1)
                assertDoesNotThrow(() -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                customerPrincipal, 0, 20, "LN-1", null, null));

                // Boundary length valid format (50 characters)
                String maxValidAccount = "LN-" + "A".repeat(47);
                assertDoesNotThrow(() -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                customerPrincipal, 0, 20, maxValidAccount, null, null));
        }

        @Test
        @DisplayName("LoanAccount Validation - Rejects blank, malformed, and boundary-length inputs")
        void testLoanAccountValidation_RejectsMalformedAndInvalid() {
                // Blank
                assertThrows(IllegalArgumentException.class,
                                () -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                                customerPrincipal, 0, 20, "   ", null, null));
                assertThrows(IllegalArgumentException.class, () -> repaymentHistoryService
                                .getRepaymentHistoryForCustomer("CUST2001", customerPrincipal, 0, 20, "", null, null));

                // Unsupported special characters / SQL syntax
                assertThrows(IllegalArgumentException.class,
                                () -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                                customerPrincipal, 0, 20, "!!@@##$$", null, null));
                assertThrows(IllegalArgumentException.class,
                                () -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                                customerPrincipal, 0, 20, "SELECT * FROM loans", null, null));
                assertThrows(IllegalArgumentException.class,
                                () -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                                customerPrincipal, 0, 20, "<script>alert(1)</script>", null, null));
                assertThrows(IllegalArgumentException.class,
                                () -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                                customerPrincipal, 0, 20, "LN 4829107", null, null));

                // Too short (less than 3 chars)
                assertThrows(IllegalArgumentException.class,
                                () -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                                customerPrincipal, 0, 20, "LN", null, null));

                // Exceeds max length (51 characters)
                String tooLongAccount = "LN-" + "A".repeat(48);
                assertThrows(IllegalArgumentException.class,
                                () -> repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001",
                                                customerPrincipal, 0, 20, tooLongAccount, null, null));
        }

        @Test
        @DisplayName("Stable Sorting - Uses recordedAt DESC, id DESC")
        void testStableSorting() {
                Page<RepaymentHistory> page = new PageImpl<>(Collections.emptyList());
                when(repaymentHistoryRepository.findAll(any(Specification.class), any(Pageable.class)))
                                .thenReturn(page);

                repaymentHistoryService.getRepaymentHistoryForCustomer("CUST2001", customerPrincipal, 0, 20, null, null,
                                null);

                ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
                verify(repaymentHistoryRepository).findAll(any(Specification.class), pageableCaptor.capture());

                Pageable usedPageable = pageableCaptor.getValue();
                Sort.Order orderRecordedAt = usedPageable.getSort().getOrderFor("recordedAt");
                Sort.Order orderId = usedPageable.getSort().getOrderFor("id");

                assertNotNull(orderRecordedAt);
                assertEquals(Sort.Direction.DESC, orderRecordedAt.getDirection());
                assertNotNull(orderId);
                assertEquals(Sort.Direction.DESC, orderId.getDirection());
        }

        @Test
        @DisplayName("Empty History - Returns empty response without errors")
        void testEmptyHistory() {
                Page<RepaymentHistory> emptyPage = new PageImpl<>(Collections.emptyList());
                when(repaymentHistoryRepository.findAll(any(Specification.class), any(Pageable.class)))
                                .thenReturn(emptyPage);

                RepaymentHistoryPageResponse response = repaymentHistoryService.getRepaymentHistoryForCustomer(
                                "CUST2001", customerPrincipal, 0, 20, null, null, null);

                assertNotNull(response);
                assertTrue(response.empty());
                assertEquals(0, response.totalElements());
                assertEquals(0, response.content().size());
        }
}
