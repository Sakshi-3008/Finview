package com.fdi.banking.security;

import com.fdi.banking.controller.CreditManagerController;
import com.fdi.banking.controller.DigitalTwinController;
import com.fdi.banking.dto.Requests;
import com.fdi.banking.dto.Responses.FinancialTwinState;
import com.fdi.banking.dto.Responses.SimulationImpact;
import com.fdi.banking.dto.Responses.SimulationResponse;
import com.fdi.banking.model.Enums.NegotiationStatus;
import com.fdi.banking.model.Enums.Role;
import com.fdi.banking.model.FinancialTwin;
import com.fdi.banking.model.NegotiationRequest;
import com.fdi.banking.model.Simulation;
import com.fdi.banking.model.User;
import com.fdi.banking.repository.NegotiationRequestRepository;
import com.fdi.banking.repository.UserRepository;
import com.fdi.banking.service.DigitalTwinService;
import com.fdi.banking.service.NegotiationService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = { DigitalTwinController.class, CreditManagerController.class })
@Import({
                SecurityConfig.class,
                JwtAuthenticationFilter.class,
                JwtTokenProvider.class,
                SecurityAuthorizationService.class,
                RestAuthenticationEntryPoint.class,
                RestAccessDeniedHandler.class,
                com.fdi.banking.config.CorsConfig.class
})
public class DigitalTwinSecurityTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JwtTokenProvider tokenProvider;

        @MockitoBean
        private UserRepository userRepository;

        @MockitoBean
        private NegotiationRequestRepository negotiationRequestRepository;

        @MockitoBean
        private DigitalTwinService digitalTwinService;

        @MockitoBean
        private NegotiationService negotiationService;

        private String customerToken;
        private String otherCustomerToken;
        private String managerToken;

        @BeforeEach
        void setUp() {
                // Customer 1: CUST2001 (Active)
                User cust1 = User.builder()
                                .userId("CUST2001")
                                .passwordHash("$2a$10$dummyHash")
                                .role(Role.CUSTOMER)
                                .customerId("CUST2001")
                                .displayName("Amit Sharma")
                                .active(true)
                                .build();
                when(userRepository.findById("CUST2001")).thenReturn(Optional.of(cust1));

                // Customer 2: CUST2002 (Active)
                User cust2 = User.builder()
                                .userId("CUST2002")
                                .passwordHash("$2a$10$dummyHash")
                                .role(Role.CUSTOMER)
                                .customerId("CUST2002")
                                .displayName("Rohit Verma")
                                .active(true)
                                .build();
                when(userRepository.findById("CUST2002")).thenReturn(Optional.of(cust2));

                // Disabled Customer: CUST_DISABLED
                User disabledCust = User.builder()
                                .userId("CUST_DISABLED")
                                .passwordHash("$2a$10$dummyHash")
                                .role(Role.CUSTOMER)
                                .customerId("CUST_DISABLED")
                                .displayName("Disabled User")
                                .active(false)
                                .build();
                when(userRepository.findById("CUST_DISABLED")).thenReturn(Optional.of(disabledCust));

                // Credit Manager: CM2001 (Active)
                User manager = User.builder()
                                .userId("CM2001")
                                .passwordHash("$2a$10$dummyHash")
                                .role(Role.CREDIT_MANAGER)
                                .customerId(null)
                                .displayName("Priya Deshmukh")
                                .active(true)
                                .build();
                when(userRepository.findById("CM2001")).thenReturn(Optional.of(manager));

                // Generate tokens
                customerToken = tokenProvider.generateToken("CUST2001", "CUSTOMER", "CUST2001", "Amit Sharma");
                otherCustomerToken = tokenProvider.generateToken("CUST2002", "CUSTOMER", "CUST2002", "Rohit Verma");
                managerToken = tokenProvider.generateToken("CM2001", "CREDIT_MANAGER", null, "Priya Deshmukh");

                // Mock Service responses
                FinancialTwin sampleTwin = FinancialTwin.builder()
                                .id("TWIN-1")
                                .customerId("CUST2001")
                                .income(75000)
                                .expenses(32000)
                                .otherObligations(8000)
                                .savings(100000)
                                .emergencyReserve(50000)
                                .build();
                when(digitalTwinService.get("CUST2001")).thenReturn(sampleTwin);

                SimulationResponse sampleSimResponse = new SimulationResponse(
                                "SIM-101",
                                "INCOME_CHANGE",
                                new FinancialTwinState(75000, 32000, 8000, 100000, 50000, 22000, 380000, 11.5, 20,
                                                null),
                                new FinancialTwinState(82500, 32000, 8000, 100000, 50000, 22000, 380000, 11.5, 20,
                                                null),
                                new SimulationImpact(7500, 0, 0, 0, 0, 7500, "Unchanged", "Unchanged"),
                                Simulation.builder().id("SIM-101").customerId("CUST2001").build());
                when(digitalTwinService.simulate(eq("CUST2001"), any())).thenReturn(sampleSimResponse);
        }

        // 1. Unauthenticated Requests
        @Test
        @DisplayName("Unauthenticated request to Digital Twin endpoint must return 401")
        void testUnauthenticatedDigitalTwinAccess() throws Exception {
                mockMvc.perform(get("/digital-twins/CUST2001"))
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.error").value("Authentication required"))
                                .andExpect(jsonPath("$.status").value(401));
        }

        @Test
        @DisplayName("Unauthenticated request to simulate endpoint must return 401")
        void testUnauthenticatedSimulateAccess() throws Exception {
                mockMvc.perform(post("/digital-twins/CUST2001/simulate")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"scenarioType\":\"INCOME_CHANGE\",\"incomeChangePercent\":10.0}"))
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.error").value("Authentication required"));
        }

        @Test
        @DisplayName("Unauthenticated request to delete simulation must return 401")
        void testUnauthenticatedDeleteSimulationAccess() throws Exception {
                mockMvc.perform(delete("/digital-twins/CUST2001/simulations/SIM-1"))
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.error").value("Authentication required"));
        }

        // 2. Customer Accessing Own Digital Twin
        @Test
        @DisplayName("Customer accessing their own Digital Twin must return 200 OK")
        void testCustomerAccessOwnDigitalTwin() throws Exception {
                mockMvc.perform(get("/digital-twins/CUST2001")
                                .header("Authorization", "Bearer " + customerToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.customerId").value("CUST2001"))
                                .andExpect(jsonPath("$.income").value(75000.0));
        }

        @Test
        @DisplayName("Customer simulating on their own Digital Twin must return 200 OK")
        void testCustomerSimulateOwnDigitalTwin() throws Exception {
                mockMvc.perform(post("/digital-twins/CUST2001/simulate")
                                .header("Authorization", "Bearer " + customerToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"scenarioType\":\"INCOME_CHANGE\",\"incomeChangePercent\":10.0}"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.simulationId").value("SIM-101"));
        }

        // 3. Customer Accessing Another Customer's Digital Twin (IDOR prevention)
        @Test
        @DisplayName("Customer accessing another customer's Digital Twin must return 403 Forbidden")
        void testCustomerAccessOtherCustomerDigitalTwinForbidden() throws Exception {
                mockMvc.perform(get("/digital-twins/CUST2002")
                                .header("Authorization", "Bearer " + customerToken))
                                .andExpect(status().isForbidden())
                                .andExpect(jsonPath("$.error").value("Access denied"))
                                .andExpect(jsonPath("$.status").value(403));
        }

        @Test
        @DisplayName("Customer attempting simulation under another customer ID must return 403 Forbidden")
        void testCustomerSimulateOtherCustomerForbidden() throws Exception {
                mockMvc.perform(post("/digital-twins/CUST2002/simulate")
                                .header("Authorization", "Bearer " + customerToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"scenarioType\":\"INCOME_CHANGE\",\"incomeChangePercent\":10.0}"))
                                .andExpect(status().isForbidden())
                                .andExpect(jsonPath("$.error").value("Access denied"));
        }

        // 4. Customer Deleting Another Customer's Simulation
        @Test
        @DisplayName("Customer attempting to delete another customer's simulation must return 403 Forbidden")
        void testCustomerDeleteOtherCustomerSimulationForbidden() throws Exception {
                mockMvc.perform(delete("/digital-twins/CUST2002/simulations/SIM-2002")
                                .header("Authorization", "Bearer " + customerToken))
                                .andExpect(status().isForbidden())
                                .andExpect(jsonPath("$.error").value("Access denied"));
        }

        // 5. Manager Accessing Authorized Operations
        @Test
        @DisplayName("Credit Manager accessing customer digital twin must return 200 OK (audit privilege)")
        void testCreditManagerAccessCustomerDigitalTwin() throws Exception {
                mockMvc.perform(get("/digital-twins/CUST2001")
                                .header("Authorization", "Bearer " + managerToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.customerId").value("CUST2001"));
        }

        @Test
        @DisplayName("Credit Manager accessing credit-manager negotiations queue must return 200 OK")
        void testCreditManagerAccessNegotiations() throws Exception {
                when(negotiationService.all()).thenReturn(Collections.emptyList());

                mockMvc.perform(get("/credit-manager/negotiations")
                                .header("Authorization", "Bearer " + managerToken))
                                .andExpect(status().isOk());
        }

        // 6. Customer Attempting Credit Manager Operations
        @Test
        @DisplayName("Customer attempting credit manager operations must return 403 Forbidden")
        void testCustomerAttemptManagerOperationsForbidden() throws Exception {
                mockMvc.perform(get("/credit-manager/negotiations")
                                .header("Authorization", "Bearer " + customerToken))
                                .andExpect(status().isForbidden())
                                .andExpect(jsonPath("$.error").value("Access denied"));
        }

        // 7. Expired or Invalid Authentication Credentials
        @Test
        @DisplayName("Tampered token signature must return 401 Unauthorized")
        void testTamperedTokenReturnsUnauthorized() throws Exception {
                String tamperedToken = customerToken + "tamperedExtraBytes";
                mockMvc.perform(get("/digital-twins/CUST2001")
                                .header("Authorization", "Bearer " + tamperedToken))
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.error").value("Authentication required"));
        }

        @Test
        @DisplayName("Disabled user account must return 401 Unauthorized even with valid token")
        void testDisabledAccountReturnsUnauthorized() throws Exception {
                String disabledToken = tokenProvider.generateToken("CUST_DISABLED", "CUSTOMER", "CUST_DISABLED",
                                "Disabled User");
                mockMvc.perform(get("/digital-twins/CUST_DISABLED")
                                .header("Authorization", "Bearer " + disabledToken))
                                .andExpect(status().isUnauthorized())
                                .andExpect(jsonPath("$.error").value("Authentication required"));
        }

        // 8. Cryptographic Secret and Expiry Unit Assertions
        @Test
        @DisplayName("Secret under 256 bits (32 bytes) must be rejected by JwtTokenProvider")
        void testShortSecretRejected() {
                assertThrows(IllegalStateException.class,
                                () -> new JwtTokenProvider("short-secret-less-than-32-bytes", 28800000, false));
        }

        @Test
        @DisplayName("Expired token must throw ExpiredJwtException on validation")
        void testExpiredTokenThrowsException() {
                JwtTokenProvider shortLivedProvider = new JwtTokenProvider(
                                "test_jwt_secret_key_minimum_256_bits_for_spring_security_and_jjwt_fdi_platform",
                                -1000, // Expired 1 second ago
                                false);
                String expiredToken = shortLivedProvider.generateToken("CUST2001", "CUSTOMER", "CUST2001",
                                "Amit Sharma");
                assertThrows(ExpiredJwtException.class, () -> shortLivedProvider.parseAndValidateToken(expiredToken));
        }
}
