package com.fdi.banking.security;

import com.fdi.banking.controller.CreditManagerController;
import com.fdi.banking.controller.DigitalTwinController;
import com.fdi.banking.dto.Responses.FinancialTwinState;
import com.fdi.banking.dto.Responses.SimulationImpact;
import com.fdi.banking.dto.Responses.SimulationResponse;
import com.fdi.banking.model.FinancialTwin;
import com.fdi.banking.model.Simulation;
import com.fdi.banking.repository.NegotiationRequestRepository;
import com.fdi.banking.service.DigitalTwinService;
import com.fdi.banking.service.NegotiationService;
import com.finview.platform.model.FinviewRole;
import com.finview.platform.model.FinviewUserDocument;
import com.finview.platform.security.FinviewJwtAuthenticationFilter;
import com.finview.platform.security.FinviewJwtService;
import com.finview.platform.security.FinviewSecurityConfig;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = { DigitalTwinController.class, CreditManagerController.class },
        properties = {
                "finview.jwt.secret=test_jwt_secret_key_minimum_256_bits_for_spring_security_and_jjwt_fdi_platform"
        }
)
@Import({
        FinviewSecurityConfig.class,
        FinviewJwtAuthenticationFilter.class,
        FinviewJwtService.class,
        SecurityAuthorizationService.class,
        RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class
})
public class DigitalTwinSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FinviewJwtService jwtService;

    @MockitoBean
    private NegotiationRequestRepository negotiationRequestRepository;

    @MockitoBean
    private DigitalTwinService digitalTwinService;

    @MockitoBean
    private NegotiationService negotiationService;

    private String customerToken;
    private String managerToken;

    @BeforeEach
    void setUp() {
        customerToken = jwtService.generateToken(FinviewUserDocument.builder()
                .id("CUST2001").email("amit@example.com").displayName("Amit Sharma")
                .role(FinviewRole.CUSTOMER).bankId("BANK-A").bankName("First National Bank")
                .linkedCustomerId("CUST2001").build());

        managerToken = jwtService.generateToken(FinviewUserDocument.builder()
                .id("CM2001").email("analyst.a@finview.io").displayName("Priya Deshmukh")
                .role(FinviewRole.FINANCIAL_ANALYST).bankId("BANK-A").bankName("First National Bank")
                .build());

        FinancialTwin sampleTwin = FinancialTwin.builder()
                .id("TWIN-1")
                .bankId("BANK-A")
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
                new FinancialTwinState(75000, 32000, 8000, 100000, 50000, 22000, 380000, 11.5, 20, null),
                new FinancialTwinState(82500, 32000, 8000, 100000, 50000, 22000, 380000, 11.5, 20, null),
                new SimulationImpact(7500, 0, 0, 0, 0, 7500, "Unchanged", "Unchanged"),
                Simulation.builder().id("SIM-101").customerId("CUST2001").build());
        when(digitalTwinService.simulate(eq("CUST2001"), any())).thenReturn(sampleSimResponse);
    }

    @Test
    @DisplayName("Unauthenticated request to Digital Twin endpoint must return 401")
    void testUnauthenticatedDigitalTwinAccess() throws Exception {
        mockMvc.perform(get("/api/digital-twins/CUST2001"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Unauthenticated request to simulate endpoint must return 401")
    void testUnauthenticatedSimulateAccess() throws Exception {
        mockMvc.perform(post("/api/digital-twins/CUST2001/simulate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"scenarioType\":\"INCOME_CHANGE\",\"incomeChangePercent\":10.0}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Unauthenticated request to delete simulation must return 401")
    void testUnauthenticatedDeleteSimulationAccess() throws Exception {
        mockMvc.perform(delete("/api/digital-twins/CUST2001/simulations/SIM-1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Customer accessing their own Digital Twin must return 200 OK")
    void testCustomerAccessOwnDigitalTwin() throws Exception {
        mockMvc.perform(get("/api/digital-twins/CUST2001")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value("CUST2001"))
                .andExpect(jsonPath("$.income").value(75000.0));
    }

    @Test
    @DisplayName("Customer simulating on their own Digital Twin must return 200 OK")
    void testCustomerSimulateOwnDigitalTwin() throws Exception {
        mockMvc.perform(post("/api/digital-twins/CUST2001/simulate")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"scenarioType\":\"INCOME_CHANGE\",\"incomeChangePercent\":10.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.simulationId").value("SIM-101"));
    }

    @Test
    @DisplayName("Customer accessing another customer's Digital Twin must return 403 Forbidden")
    void testCustomerAccessOtherCustomerDigitalTwinForbidden() throws Exception {
        mockMvc.perform(get("/api/digital-twins/CUST2002")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Customer attempting simulation under another customer ID must return 403 Forbidden")
    void testCustomerSimulateOtherCustomerForbidden() throws Exception {
        mockMvc.perform(post("/api/digital-twins/CUST2002/simulate")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"scenarioType\":\"INCOME_CHANGE\",\"incomeChangePercent\":10.0}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Customer attempting to delete another customer's simulation must return 403 Forbidden")
    void testCustomerDeleteOtherCustomerSimulationForbidden() throws Exception {
        mockMvc.perform(delete("/api/digital-twins/CUST2002/simulations/SIM-2002")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Financial Analyst / Credit Manager accessing customer digital twin must return 200 OK")
    void testCreditManagerAccessCustomerDigitalTwin() throws Exception {
        mockMvc.perform(get("/api/digital-twins/CUST2001")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value("CUST2001"));
    }

    @Test
    @DisplayName("Financial Analyst / Credit Manager accessing negotiations queue must return 200 OK")
    void testCreditManagerAccessNegotiations() throws Exception {
        when(negotiationService.all()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/credit-manager/negotiations")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Customer attempting credit manager operations must return 403 Forbidden")
    void testCustomerAttemptManagerOperationsForbidden() throws Exception {
        mockMvc.perform(get("/api/credit-manager/negotiations")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Tampered token signature must return 401 Unauthorized")
    void testTamperedTokenReturnsUnauthorized() throws Exception {
        String tamperedToken = customerToken + "tamperedExtraBytes";
        mockMvc.perform(get("/api/digital-twins/CUST2001")
                        .header("Authorization", "Bearer " + tamperedToken))
                .andExpect(status().isUnauthorized());
    }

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
                -1000,
                false);
        String expiredToken = shortLivedProvider.generateToken("CUST2001", "CUSTOMER", "CUST2001", "Amit Sharma");
        assertThrows(ExpiredJwtException.class, () -> shortLivedProvider.parseAndValidateToken(expiredToken));
    }
}
