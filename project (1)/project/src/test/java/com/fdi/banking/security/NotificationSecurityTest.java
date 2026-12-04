package com.fdi.banking.security;

import com.fdi.banking.controller.NotificationController;
import com.fdi.banking.dto.NotificationDTO.*;
import com.fdi.banking.model.Enums.Role;
import com.fdi.banking.model.NotificationType;
import com.fdi.banking.model.User;
import com.fdi.banking.repository.NegotiationRequestRepository;
import com.fdi.banking.repository.UserRepository;
import com.fdi.banking.service.NotificationService;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = { NotificationController.class })
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtTokenProvider.class,
        SecurityAuthorizationService.class,
        RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class,
        com.fdi.banking.config.CorsConfig.class
})
public class NotificationSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private NegotiationRequestRepository negotiationRequestRepository;

    @MockitoBean
    private NotificationService notificationService;

    private String customer1Token;
    private String customer2Token;
    private String managerToken;

    @BeforeEach
    void setUp() {
        // Customer 1
        User cust1 = User.builder()
                .userId("CUST2001")
                .passwordHash("$2a$10$dummyHash")
                .role(Role.CUSTOMER)
                .customerId("CUST2001")
                .displayName("Amit Sharma")
                .active(true)
                .build();
        when(userRepository.findById("CUST2001")).thenReturn(Optional.of(cust1));

        // Customer 2
        User cust2 = User.builder()
                .userId("CUST2002")
                .passwordHash("$2a$10$dummyHash")
                .role(Role.CUSTOMER)
                .customerId("CUST2002")
                .displayName("Rohit Verma")
                .active(true)
                .build();
        when(userRepository.findById("CUST2002")).thenReturn(Optional.of(cust2));

        // Credit Manager
        User manager = User.builder()
                .userId("CM2001")
                .passwordHash("$2a$10$dummyHash")
                .role(Role.CREDIT_MANAGER)
                .displayName("Priya Deshmukh")
                .active(true)
                .build();
        when(userRepository.findById("CM2001")).thenReturn(Optional.of(manager));

        // Generate tokens
        customer1Token = tokenProvider.generateToken("CUST2001", "CUSTOMER", "CUST2001", "Amit Sharma");
        customer2Token = tokenProvider.generateToken("CUST2002", "CUSTOMER", "CUST2002", "Rohit Verma");
        managerToken = tokenProvider.generateToken("CM2001", "CREDIT_MANAGER", null, "Priya Deshmukh");
    }

    @Test
    @DisplayName("GET /notifications - 401 Unauthorized without Bearer token")
    void testGetNotifications_Unauthorized() throws Exception {
        mockMvc.perform(get("/notifications"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /notifications - 200 OK with valid Customer token and isolates by userId")
    void testGetNotifications_CustomerSuccess() throws Exception {
        NotificationResponse item = new NotificationResponse(
                "NOTIF-1",
                "CUST2001",
                "CUSTOMER",
                "Welcome",
                "Welcome to FDI",
                NotificationType.SUCCESS,
                "/customer/digital-twin",
                false,
                null,
                Instant.now()
        );
        NotificationPageResponse page = new NotificationPageResponse(
                List.of(item), 0, 20, 1L, 1, 1L, true, true
        );

        when(notificationService.getNotifications(eq("CUST2001"), eq(false), eq(0), eq(20)))
                .thenReturn(page);

        mockMvc.perform(get("/notifications")
                        .header("Authorization", "Bearer " + customer1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("NOTIF-1"))
                .andExpect(jsonPath("$.content[0].recipientId").value("CUST2001"))
                .andExpect(jsonPath("$.unreadCount").value(1));
    }

    @Test
    @DisplayName("GET /notifications/unread-count - 200 OK returns unread count")
    void testGetUnreadCount_Success() throws Exception {
        when(notificationService.getUnreadCount("CUST2001"))
                .thenReturn(new UnreadCountResponse(5L));

        mockMvc.perform(get("/notifications/unread-count")
                        .header("Authorization", "Bearer " + customer1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(5));
    }

    @Test
    @DisplayName("PATCH /notifications/{id}/read - 403 Forbidden when Customer B tries to read Customer A's notification")
    void testMarkAsRead_ForbiddenForOtherCustomer() throws Exception {
        when(notificationService.markAsRead("NOTIF-CUST1", "CUST2002"))
                .thenThrow(new AccessDeniedException("Access denied: You do not own this notification"));

        mockMvc.perform(patch("/notifications/NOTIF-CUST1/read")
                        .header("Authorization", "Bearer " + customer2Token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /notifications/{id} - 403 Forbidden when Customer B tries to delete Customer A's notification")
    void testDeleteNotification_ForbiddenForOtherCustomer() throws Exception {
        doThrow(new AccessDeniedException("Access denied: You do not own this notification"))
                .when(notificationService).deleteNotification("NOTIF-CUST1", "CUST2002");

        mockMvc.perform(delete("/notifications/NOTIF-CUST1")
                        .header("Authorization", "Bearer " + customer2Token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /notifications/read-all - 200 OK marks all caller's notifications as read")
    void testMarkAllRead_Success() throws Exception {
        when(notificationService.markAllAsRead("CUST2001"))
                .thenReturn(new MarkAllReadResponse(3));

        mockMvc.perform(post("/notifications/read-all")
                        .header("Authorization", "Bearer " + customer1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.markedCount").value(3));
    }

    @Test
    @DisplayName("GET /notifications - Credit Manager can access notifications filtered by CM userId")
    void testCreditManager_AccessNotifications() throws Exception {
        NotificationResponse item = new NotificationResponse(
                "NOTIF-CM1",
                "CM2001",
                "CREDIT_MANAGER",
                "New Request",
                "Request REQ1001 submitted",
                NotificationType.ACTION_REQUIRED,
                "/credit-manager/requests/REQ1001",
                false,
                null,
                Instant.now()
        );
        NotificationPageResponse page = new NotificationPageResponse(
                List.of(item), 0, 20, 1L, 1, 1L, true, true
        );

        when(notificationService.getNotifications(eq("CM2001"), eq(false), eq(0), eq(20)))
                .thenReturn(page);

        mockMvc.perform(get("/notifications")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].recipientId").value("CM2001"));
    }
}

