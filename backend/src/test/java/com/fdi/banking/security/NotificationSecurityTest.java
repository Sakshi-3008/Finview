package com.fdi.banking.security;

import com.fdi.banking.controller.NotificationController;
import com.fdi.banking.dto.NotificationDTO.*;
import com.fdi.banking.model.NotificationType;
import com.fdi.banking.repository.NegotiationRequestRepository;
import com.fdi.banking.service.NotificationService;
import com.finview.platform.model.FinviewRole;
import com.finview.platform.model.FinviewUserDocument;
import com.finview.platform.security.FinviewJwtAuthenticationFilter;
import com.finview.platform.security.FinviewJwtService;
import com.finview.platform.security.FinviewSecurityConfig;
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

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = { NotificationController.class },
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
public class NotificationSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FinviewJwtService jwtService;

    @MockitoBean
    private NegotiationRequestRepository negotiationRequestRepository;

    @MockitoBean
    private NotificationService notificationService;

    private String customer1Token;
    private String customer2Token;
    private String managerToken;

    @BeforeEach
    void setUp() {
        customer1Token = jwtService.generateToken(FinviewUserDocument.builder()
                .id("CUST2001").email("amit@example.com").displayName("Amit Sharma")
                .role(FinviewRole.CUSTOMER).bankId("BANK-A").bankName("First National Bank")
                .linkedCustomerId("CUST2001").build());

        customer2Token = jwtService.generateToken(FinviewUserDocument.builder()
                .id("CUST2002").email("rohit@example.com").displayName("Rohit Verma")
                .role(FinviewRole.CUSTOMER).bankId("BANK-A").bankName("First National Bank")
                .linkedCustomerId("CUST2002").build());

        managerToken = jwtService.generateToken(FinviewUserDocument.builder()
                .id("CM2001").email("analyst.a@finview.io").displayName("Priya Deshmukh")
                .role(FinviewRole.FINANCIAL_ANALYST).bankId("BANK-A").bankName("First National Bank")
                .build());
    }

    @Test
    @DisplayName("GET /api/notifications - 401 Unauthorized without Bearer token")
    void testGetNotifications_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/notifications - 200 OK with valid Customer token and isolates by userId")
    void testGetNotifications_CustomerSuccess() throws Exception {
        NotificationResponse item = new NotificationResponse(
                "NOTIF-1", "CUST2001", "CUSTOMER", "Welcome", "Welcome to FDI",
                NotificationType.SUCCESS, "/customer/digital-twin", false, null, Instant.now());
        NotificationPageResponse page = new NotificationPageResponse(
                List.of(item), 0, 20, 1L, 1, 1L, true, true);

        when(notificationService.getNotifications(eq("CUST2001"), eq(false), eq(0), eq(20)))
                .thenReturn(page);

        mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + customer1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("NOTIF-1"))
                .andExpect(jsonPath("$.content[0].recipientId").value("CUST2001"))
                .andExpect(jsonPath("$.unreadCount").value(1));
    }

    @Test
    @DisplayName("GET /api/notifications/unread-count - 200 OK returns unread count")
    void testGetUnreadCount_Success() throws Exception {
        when(notificationService.getUnreadCount("CUST2001"))
                .thenReturn(new UnreadCountResponse(5L));

        mockMvc.perform(get("/api/notifications/unread-count")
                        .header("Authorization", "Bearer " + customer1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(5));
    }

    @Test
    @DisplayName("PATCH /api/notifications/{id}/read - 403 Forbidden when Customer B tries to read Customer A's notification")
    void testMarkAsRead_ForbiddenForOtherCustomer() throws Exception {
        when(notificationService.markAsRead("NOTIF-CUST1", "CUST2002"))
                .thenThrow(new AccessDeniedException("Access denied: You do not own this notification"));

        mockMvc.perform(patch("/api/notifications/NOTIF-CUST1/read")
                        .header("Authorization", "Bearer " + customer2Token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/notifications/{id} - 403 Forbidden when Customer B tries to delete Customer A's notification")
    void testDeleteNotification_ForbiddenForOtherCustomer() throws Exception {
        doThrow(new AccessDeniedException("Access denied: You do not own this notification"))
                .when(notificationService).deleteNotification("NOTIF-CUST1", "CUST2002");

        mockMvc.perform(delete("/api/notifications/NOTIF-CUST1")
                        .header("Authorization", "Bearer " + customer2Token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/notifications/read-all - 200 OK marks all caller's notifications as read")
    void testMarkAllRead_Success() throws Exception {
        when(notificationService.markAllAsRead("CUST2001"))
                .thenReturn(new MarkAllReadResponse(3));

        mockMvc.perform(post("/api/notifications/read-all")
                        .header("Authorization", "Bearer " + customer1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.markedCount").value(3));
    }

    @Test
    @DisplayName("GET /api/notifications - Financial Analyst / Credit Manager can access notifications filtered by userId")
    void testCreditManager_AccessNotifications() throws Exception {
        NotificationResponse item = new NotificationResponse(
                "NOTIF-CM1", "CM2001", "CREDIT_MANAGER", "New Request", "Request REQ1001 submitted",
                NotificationType.ACTION_REQUIRED, "/credit-manager/requests/REQ1001", false, null, Instant.now());
        NotificationPageResponse page = new NotificationPageResponse(
                List.of(item), 0, 20, 1L, 1, 1L, true, true);

        when(notificationService.getNotifications(eq("CM2001"), eq(false), eq(0), eq(20)))
                .thenReturn(page);

        mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].recipientId").value("CM2001"));
    }
}
