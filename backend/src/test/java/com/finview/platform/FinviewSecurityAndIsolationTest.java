package com.finview.platform;

import com.finview.platform.controller.FinviewAuthController;
import com.finview.platform.controller.FinviewPlatformController;
import com.finview.platform.model.BankDocument;
import com.finview.platform.model.FinviewRole;
import com.finview.platform.model.FinviewUserDocument;
import com.finview.platform.model.RecommendationApprovalDocument;
import com.finview.platform.repository.BankRepository;
import com.finview.platform.repository.FinviewAuditLogRepository;
import com.finview.platform.repository.FinviewUserRepository;
import com.finview.platform.security.BankContext;
import com.finview.platform.security.FinviewJwtAuthenticationFilter;
import com.finview.platform.security.FinviewJwtService;
import com.finview.platform.security.FinviewPrincipal;
import com.finview.platform.security.FinviewSecurityConfig;
import com.finview.platform.service.FinviewAuditService;
import com.finview.platform.service.FinviewAuthService;
import com.finview.platform.service.FinviewRecommendationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = { FinviewAuthController.class, FinviewPlatformController.class },
        properties = {
                "finview.jwt.secret=FinView-Test-Secret-Key-At-Least-256-Bits-For-Security-Isolation"
        }
)
@Import({
        FinviewSecurityConfig.class,
        FinviewJwtAuthenticationFilter.class,
        FinviewJwtService.class
})
public class FinviewSecurityAndIsolationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FinviewJwtService jwtService;

    @MockitoBean
    private FinviewAuthService authService;

    @MockitoBean
    private FinviewRecommendationService recommendationService;

    @MockitoBean
    private FinviewAuditLogRepository auditLogRepository;

    @MockitoBean
    private FinviewUserRepository userRepository;

    @MockitoBean
    private BankRepository bankRepository;

    @MockitoBean
    private FinviewAuditService auditService;

    @MockitoBean
    private MongoTemplate mongoTemplate;

    private String adminToken;
    private String fraudBankAToken;
    private String treasuryBankAToken;
    private String auditorBankAToken;
    private String customerToken;

    @BeforeEach
    void setUp() {
        adminToken = tokenFor("USR-ADM", "admin@finview.io", FinviewRole.ADMIN, BankContext.SYSTEM_BANK_ID, "Platform");
        fraudBankAToken = tokenFor("USR-FA", "fraud.a@finview.io", FinviewRole.FRAUD_ANALYST, "BANK-A", "First National Bank");
        treasuryBankAToken = tokenFor("USR-TA", "treasury.a@finview.io", FinviewRole.TREASURY_OFFICER, "BANK-A", "First National Bank");
        auditorBankAToken = tokenFor("USR-AU", "auditor.a@finview.io", FinviewRole.AUDITOR, "BANK-A", "First National Bank");
        customerToken = tokenFor("USR-CU", "amit@example.com", FinviewRole.CUSTOMER, "BANK-A", "First National Bank");
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private String tokenFor(String id, String email, FinviewRole role, String bankId, String bankName) {
        return jwtService.generateToken(FinviewUserDocument.builder()
                .id(id).email(email).displayName(email).role(role)
                .bankId(bankId).bankName(bankName).active(true).build());
    }

    @Test
    @DisplayName("GET /api/auth/banks is public and returns registered banks")
    void testBanksEndpointPublic() throws Exception {
        when(authService.listBanks()).thenReturn(List.of(
                BankDocument.builder().id("BANK-A").name("First National Bank").code("BANK-A").build(),
                BankDocument.builder().id("BANK-B").name("Metro Commercial Bank").code("BANK-B").build()
        ));

        mockMvc.perform(get("/api/auth/banks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("BANK-A"))
                .andExpect(jsonPath("$[1].name").value("Metro Commercial Bank"));
    }

    @Test
    @DisplayName("Admin is allowed /api/finview/admin/dashboard but strictly blocked (403) from confidential /api/finview/dashboard")
    void testAdminCannotAccessConfidentialBankDashboard() throws Exception {
        when(bankRepository.findAll()).thenReturn(List.of());
        when(userRepository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/finview/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.scope").value("PLATFORM_AGGREGATE_NON_CONFIDENTIAL"));

        mockMvc.perform(get("/api/finview/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/finview/recommendations")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Non-admin roles cannot access /api/finview/admin/dashboard (403 Forbidden)")
    void testBankUserCannotAccessAdminDashboard() throws Exception {
        mockMvc.perform(get("/api/finview/admin/dashboard")
                        .header("Authorization", "Bearer " + fraudBankAToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/finview/admin/dashboard")
                        .header("Authorization", "Bearer " + treasuryBankAToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Auditor can read recommendations and audit logs but is forbidden from approving/rejecting decisions (403)")
    void testAuditorReadOnlyOnDecisions() throws Exception {
        when(recommendationService.listRecommendations()).thenReturn(List.of());
        when(auditLogRepository.findTop100ByBankIdOrderByTimestampDesc("BANK-A")).thenReturn(List.of());

        mockMvc.perform(get("/api/finview/recommendations")
                        .header("Authorization", "Bearer " + auditorBankAToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/finview/audit")
                        .header("Authorization", "Bearer " + auditorBankAToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/finview/recommendations/LIQ-BR-1/decide")
                        .header("Authorization", "Bearer " + auditorBankAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"APPROVED\",\"notes\":\"Audit attempt\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Treasury Officer can decide recommendation with audit trail; Customer cannot")
    void testRecommendationDecisionRbac() throws Exception {
        RecommendationApprovalDocument saved = RecommendationApprovalDocument.builder()
                .recommendationKey("LIQ-BR-1")
                .bankId("BANK-A")
                .module("LIQUIDITY")
                .status("APPROVED")
                .reviewerEmail("treasury.a@finview.io")
                .updatedAt(Instant.now())
                .build();
        when(recommendationService.decideRecommendation(eq("LIQ-BR-1"), any(), any())).thenReturn(saved);

        mockMvc.perform(post("/api/finview/recommendations/LIQ-BR-1/decide")
                        .header("Authorization", "Bearer " + treasuryBankAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"APPROVED\",\"notes\":\"Verified reserve ratio\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(post("/api/finview/recommendations/LIQ-BR-1/decide")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"APPROVED\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("FinviewAuthService binds new users to custom 'Other' bank and rejects cross-bank login on subsequent attempts")
    void testCustomOtherBankCreationAndPersistentLock() {
        FinviewUserRepository localUserRepo = mock(FinviewUserRepository.class);
        BankRepository localBankRepo = mock(BankRepository.class);
        FinviewAuditService localAudit = mock(FinviewAuditService.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder();

        FinviewAuthService realAuthService = new FinviewAuthService(
                localUserRepo, localBankRepo, encoder, jwtService, localAudit);

        when(localUserRepo.findByEmailIgnoreCase("officer@custombank.io")).thenReturn(Optional.empty());
        when(localBankRepo.findByNameIgnoreCase("Apex Meridian Bank")).thenReturn(Optional.empty());
        when(localBankRepo.existsById(anyString())).thenReturn(false);
        when(localBankRepo.save(any(BankDocument.class))).thenAnswer(inv -> inv.getArgument(0));
        when(localUserRepo.save(any(FinviewUserDocument.class))).thenAnswer(inv -> inv.getArgument(0));

        FinviewAuthService.AuthResponse reg = realAuthService.register(new FinviewAuthService.RegisterRequest(
                "officer@custombank.io", "Password@123", "Custom Officer",
                "Treasury Officer", "OTHER", "Apex Meridian Bank"
        ));
        assertNotNull(reg.bankId());
        assertEquals("Apex Meridian Bank", reg.bankName());
        assertEquals("TREASURY_OFFICER", reg.role());

        FinviewUserDocument storedUser = FinviewUserDocument.builder()
                .id(reg.userId())
                .email("officer@custombank.io")
                .passwordHash(encoder.encode("Password@123"))
                .displayName("Custom Officer")
                .role(FinviewRole.TREASURY_OFFICER)
                .bankId(reg.bankId())
                .bankName("Apex Meridian Bank")
                .active(true)
                .build();
        when(localUserRepo.findByEmailIgnoreCase("officer@custombank.io")).thenReturn(Optional.of(storedUser));

        // Login with matching bank succeeds
        FinviewAuthService.AuthResponse loginOk = realAuthService.login(new FinviewAuthService.LoginRequest(
                "officer@custombank.io", "Password@123", "Treasury Officer", reg.bankId(), null
        ));
        assertEquals(reg.bankId(), loginOk.bankId());

        // Login attempting different bank is blocked with AccessDeniedException (HTTP 403)
        assertThrows(AccessDeniedException.class, () -> realAuthService.login(new FinviewAuthService.LoginRequest(
                "officer@custombank.io", "Password@123", "Treasury Officer", "BANK-A", null
        )));
    }

    @Test
    @DisplayName("BankContext strictly isolates Bank A from Bank B resources and blocks Admin")
    void testBankContextIsolationAndAdminBlock() {
        FinviewPrincipal bankAPrincipal = FinviewPrincipal.builder()
                .userId("U1").email("fraud.a@finview.io").role(FinviewRole.FRAUD_ANALYST)
                .bankId("BANK-A").bankName("First National Bank").build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(bankAPrincipal, null, List.of())
        );

        assertTrue(BankContext.matchesCurrentBank("BANK-A"));
        assertFalse(BankContext.matchesCurrentBank("BANK-B"));
        assertThrows(AccessDeniedException.class,
                () -> BankContext.assertResourceBelongsToCurrentBank("BANK-B", "assessment"));

        FinviewPrincipal adminPrincipal = FinviewPrincipal.builder()
                .userId("ADM").email("admin@finview.io").role(FinviewRole.ADMIN)
                .bankId(BankContext.SYSTEM_BANK_ID).bankName("Platform").build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(adminPrincipal, null, List.of())
        );

        assertFalse(BankContext.matchesCurrentBank("BANK-A"));
        assertThrows(AccessDeniedException.class, BankContext::requireBankIdForConfidentialAccess);
    }
}

