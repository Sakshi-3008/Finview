package com.fdi.banking.security;

import com.fdi.banking.controller.CreditManagerController;
import com.fdi.banking.controller.CustomerController;
import com.fdi.banking.dto.RepaymentHistoryDTO.*;
import com.fdi.banking.model.Enums.Role;
import com.fdi.banking.model.User;
import com.fdi.banking.repository.*;
import com.fdi.banking.service.DigitalTwinService;
import com.fdi.banking.service.NegotiationService;
import com.fdi.banking.service.RepaymentHistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = { CustomerController.class, CreditManagerController.class })
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtTokenProvider.class,
        SecurityAuthorizationService.class,
        RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class,
        com.fdi.banking.config.CorsConfig.class
})
public class RepaymentHistorySecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private NegotiationRequestRepository negotiationRequestRepository;

    @MockitoBean
    private RepaymentHistoryService repaymentHistoryService;

    @MockitoBean
    private CustomerRepository customerRepository;

    @MockitoBean
    private LoanRepository loanRepository;

    @MockitoBean
    private FinancialProfileRepository financialProfileRepository;

    @MockitoBean
    private RepaymentHistoryRepository repaymentHistoryRepository;

    @MockitoBean
    private DigitalTwinService digitalTwinService;

    @MockitoBean
    private NegotiationService negotiationService;

    private String customer1Token;
    private String customer2Token;
    private String managerToken;

    @BeforeEach
    void setUp() {
        User cust1 = User.builder()
                .userId("CUST2001")
                .passwordHash("$2a$10$dummyHash")
                .role(Role.CUSTOMER)
                .customerId("CUST2001")
                .displayName("Amit Sharma")
                .active(true)
                .build();
        when(userRepository.findById("CUST2001")).thenReturn(Optional.of(cust1));

        User cust2 = User.builder()
                .userId("CUST2002")
                .passwordHash("$2a$10$dummyHash")
                .role(Role.CUSTOMER)
                .customerId("CUST2002")
                .displayName("Rohit Verma")
                .active(true)
                .build();
        when(userRepository.findById("CUST2002")).thenReturn(Optional.of(cust2));

        User manager = User.builder()
                .userId("CM2001")
                .passwordHash("$2a$10$dummyHash")
                .role(Role.CREDIT_MANAGER)
                .displayName("Priya Deshmukh")
                .active(true)
                .build();
        when(userRepository.findById("CM2001")).thenReturn(Optional.of(manager));

        customer1Token = tokenProvider.generateToken("CUST2001", "CUSTOMER", "CUST2001", "Amit Sharma");
        customer2Token = tokenProvider.generateToken("CUST2002", "CUSTOMER", "CUST2002", "Rohit Verma");
        managerToken = tokenProvider.generateToken("CM2001", "CREDIT_MANAGER", null, "Priya Deshmukh");
    }

    @Test
    @DisplayName("GET /customers/{id}/repayment-history - 401 Unauthorized without token")
    void testCustomerEndpoint_UnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/customers/CUST2001/repayment-history"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /customers/{id}/repayment-history - 200 OK for Customer A accessing own history")
    void testCustomerEndpoint_CustomerOwnershipSuccess() throws Exception {
        RepaymentRecordResponse item = new RepaymentRecordResponse(
                "RH2001", "CUST2001", "LN-4829107", "Sep", 22000, 380000, "Paid", Instant.now(), "IMPORTED_LEDGER", true
        );
        RepaymentHistoryPageResponse pageResponse = new RepaymentHistoryPageResponse(
                List.of(item), 0, 20, 1L, 1, true, true, false
        );

        when(repaymentHistoryService.getRepaymentHistoryForCustomer(eq("CUST2001"), any(), eq(0), eq(20), isNull(), isNull(), isNull()))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/customers/CUST2001/repayment-history")
                        .header("Authorization", "Bearer " + customer1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("RH2001"))
                .andExpect(jsonPath("$.content[0].customerId").value("CUST2001"))
                .andExpect(jsonPath("$.content[0].source").value("IMPORTED_LEDGER"))
                .andExpect(jsonPath("$.content[0].isLegacyRecord").value(true));
    }

    @Test
    @DisplayName("GET /customers/{id}/repayment-history - 403 Forbidden when Customer B accesses Customer A")
    void testCustomerEndpoint_ForbiddenForOtherCustomer() throws Exception {
        when(repaymentHistoryService.getRepaymentHistoryForCustomer(eq("CUST2001"), any(), anyInt(), anyInt(), any(), any(), any()))
                .thenThrow(new AccessDeniedException("Access denied: You can only view your own repayment history"));

        mockMvc.perform(get("/customers/CUST2001/repayment-history")
                        .header("Authorization", "Bearer " + customer2Token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /customers/{id}/repayment-history - 403 Forbidden when Credit Manager calls customer endpoint directly")
    void testCustomerEndpoint_ForbiddenForCreditManager() throws Exception {
        mockMvc.perform(get("/customers/CUST2001/repayment-history")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /customers/{id}/repayment-history - 400 Bad Request on invalid status filter")
    void testCustomerEndpoint_BadRequestOnInvalidFilter() throws Exception {
        when(repaymentHistoryService.getRepaymentHistoryForCustomer(eq("CUST2001"), any(), anyInt(), anyInt(), any(), eq("INVALID_STATUS"), any()))
                .thenThrow(new IllegalArgumentException("Invalid payment status filter: INVALID_STATUS"));

        mockMvc.perform(get("/customers/CUST2001/repayment-history?status=INVALID_STATUS")
                        .header("Authorization", "Bearer " + customer1Token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid payment status filter: INVALID_STATUS"));
    }

    @Test
    @DisplayName("GET /credit-manager/negotiations/{id}/repayment-history - 401 Unauthorized without token")
    void testManagerEndpoint_UnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/credit-manager/negotiations/REQ2001/repayment-history"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /credit-manager/negotiations/{id}/repayment-history - 403 Forbidden for Customer")
    void testManagerEndpoint_ForbiddenForCustomer() throws Exception {
        mockMvc.perform(get("/credit-manager/negotiations/REQ2001/repayment-history")
                        .header("Authorization", "Bearer " + customer1Token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /credit-manager/negotiations/{id}/repayment-history - 200 OK for Credit Manager accessing authorized case")
    void testManagerEndpoint_SuccessDerivesCustomerId() throws Exception {
        RepaymentRecordResponse item = new RepaymentRecordResponse(
                "RH2002", "CUST2001", "LN-4829107", "Aug", 22000, 402000, "Paid", Instant.now(), "IMPORTED_LEDGER", false
        );
        RepaymentHistoryPageResponse pageResponse = new RepaymentHistoryPageResponse(
                List.of(item), 0, 20, 1L, 1, true, true, false
        );

        when(repaymentHistoryService.getRepaymentHistoryForManager(eq("REQ2001"), any(), eq(0), eq(20), isNull(), isNull(), isNull()))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/credit-manager/negotiations/REQ2001/repayment-history")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("RH2002"))
                .andExpect(jsonPath("$.content[0].customerId").value("CUST2001"))
                .andExpect(jsonPath("$.content[0].isLegacyRecord").value(false));
    }

    @Test
    @DisplayName("GET /credit-manager/negotiations/{id}/repayment-history - 404 Not Found when negotiation case does not exist")
    void testManagerEndpoint_NotFoundWhenCaseDoesNotExist() throws Exception {
        when(repaymentHistoryService.getRepaymentHistoryForManager(eq("REQ_UNKNOWN"), any(), anyInt(), anyInt(), any(), any(), any()))
                .thenThrow(new NoSuchElementException("Negotiation case not found: REQ_UNKNOWN"));

        mockMvc.perform(get("/credit-manager/negotiations/REQ_UNKNOWN/repayment-history")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /customers/{id}/repayment-history - 400 Bad Request on malformed loanAccount filter")
    void testCustomerEndpoint_BadRequestOnMalformedLoanAccount() throws Exception {
        when(repaymentHistoryService.getRepaymentHistoryForCustomer(eq("CUST2001"), any(), any(), any(), eq("!!@@##$$"), any(), any()))
                .thenThrow(new IllegalArgumentException("Invalid loan account format: !!@@##$$"));

        mockMvc.perform(get("/customers/CUST2001/repayment-history")
                        .param("loanAccount", "!!@@##$$")
                        .header("Authorization", "Bearer " + customer1Token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid loan account format: !!@@##$$"));
    }

    @Test
    @DisplayName("GET /credit-manager/negotiations/{id}/repayment-history - 200 OK for Credit Manager accessing shared-pool case")
    void testManagerEndpoint_SharedPoolCaseAccessSuccess() throws Exception {
        RepaymentRecordResponse item = new RepaymentRecordResponse(
                "RH2003", "CUST2001", "LN-4829107", "Jul", 22000, 424000, "Paid", Instant.now(), "IMPORTED_LEDGER", false
        );
        RepaymentHistoryPageResponse pageResponse = new RepaymentHistoryPageResponse(
                List.of(item), 0, 20, 1L, 1, true, true, false
        );

        when(repaymentHistoryService.getRepaymentHistoryForManager(eq("REQ_SHARED_POOL_CASE"), any(), eq(0), eq(20), isNull(), isNull(), isNull()))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/credit-manager/negotiations/REQ_SHARED_POOL_CASE/repayment-history")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("RH2003"));
    }
}

