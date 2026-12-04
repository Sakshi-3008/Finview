package com.fdi.banking.service;

import com.fdi.banking.dto.NotificationDTO.*;
import com.fdi.banking.event.NegotiationLifecycleEvent;
import com.fdi.banking.model.Enums.Role;
import com.fdi.banking.model.Notification;
import com.fdi.banking.model.NotificationType;
import com.fdi.banking.model.User;
import com.fdi.banking.repository.NotificationRepository;
import com.fdi.banking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationPersistenceHelper persistenceHelper;

    @InjectMocks
    private NotificationService notificationService;

    private User activeCustomer;
    private User inactiveCustomer;
    private User creditManager;

    @BeforeEach
    void setUp() {
        activeCustomer = User.builder()
                .userId("CUST2001")
                .role(Role.CUSTOMER)
                .customerId("CUST2001")
                .displayName("Amit Sharma")
                .active(true)
                .build();

        inactiveCustomer = User.builder()
                .userId("CUST_INACTIVE")
                .role(Role.CUSTOMER)
                .customerId("CUST_INACTIVE")
                .displayName("Inactive User")
                .active(false)
                .build();

        creditManager = User.builder()
                .userId("CM2001")
                .role(Role.CREDIT_MANAGER)
                .displayName("Priya Deshmukh")
                .active(true)
                .build();
    }

    @Test
    @DisplayName("createNotification - Success when user is active and role matches")
    void testCreateNotification_Success() {
        when(userRepository.findById("CUST2001")).thenReturn(Optional.of(activeCustomer));
        when(notificationRepository.existsByDeduplicationKey("KEY-1")).thenReturn(false);

        Notification saved = Notification.builder()
                .id("NOTIF-1")
                .recipientId("CUST2001")
                .recipientRole(Role.CUSTOMER)
                .title("Test Title")
                .message("Test Message")
                .type(NotificationType.INFO)
                .targetPath("/customer/requests/REQ1001")
                .deduplicationKey("KEY-1")
                .createdAt(Instant.now())
                .build();

        when(persistenceHelper.insertInNewTransaction(any(Notification.class))).thenReturn(saved);

        Notification result = notificationService.createNotification(
                "CUST2001",
                Role.CUSTOMER,
                "Test Title",
                "Test Message",
                NotificationType.INFO,
                "/customer/requests/REQ1001",
                "KEY-1"
        );

        assertNotNull(result);
        assertEquals("NOTIF-1", result.getId());
        assertEquals("CUST2001", result.getRecipientId());
        verify(persistenceHelper, times(1)).insertInNewTransaction(any(Notification.class));
    }

    @Test
    @DisplayName("createNotification - Throws IllegalArgumentException if user does not exist")
    void testCreateNotification_UserNotFound() {
        when(userRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                notificationService.createNotification(
                        "UNKNOWN",
                        Role.CUSTOMER,
                        "Title",
                        "Message",
                        NotificationType.INFO,
                        "/customer/requests/REQ1001",
                        "KEY-UNKNOWN"
                )
        );
        verify(persistenceHelper, never()).insertInNewTransaction(any());
    }

    @Test
    @DisplayName("createNotification - Safely suppresses and returns null if recipient user is inactive")
    void testCreateNotification_InactiveUser() {
        when(userRepository.findById("CUST_INACTIVE")).thenReturn(Optional.of(inactiveCustomer));

        Notification result = notificationService.createNotification(
                "CUST_INACTIVE",
                Role.CUSTOMER,
                "Title",
                "Message",
                NotificationType.INFO,
                "/customer/requests/REQ1001",
                "KEY-INACTIVE"
        );

        assertNull(result);
        verify(persistenceHelper, never()).insertInNewTransaction(any());
    }

    @Test
    @DisplayName("createNotification - Throws IllegalStateException if recipient role mismatches user's actual role")
    void testCreateNotification_RoleMismatch() {
        when(userRepository.findById("CUST2001")).thenReturn(Optional.of(activeCustomer));

        assertThrows(IllegalStateException.class, () ->
                notificationService.createNotification(
                        "CUST2001",
                        Role.CREDIT_MANAGER, // Mismatch: activeCustomer is CUSTOMER
                        "Title",
                        "Message",
                        NotificationType.INFO,
                        "/credit-manager/requests/REQ1001",
                        "KEY-MISMATCH"
                )
        );
        verify(persistenceHelper, never()).insertInNewTransaction(any());
    }

    @Test
    @DisplayName("createNotification - Throws IllegalArgumentException on invalid targetPath")
    void testCreateNotification_InvalidTargetPath() {
        when(userRepository.findById("CUST2001")).thenReturn(Optional.of(activeCustomer));

        // javascript scheme
        assertThrows(IllegalArgumentException.class, () ->
                notificationService.createNotification("CUST2001", Role.CUSTOMER, "T", "M", NotificationType.INFO, "javascript:alert(1)", "K1")
        );

        // Disallowed customer navigating to credit-manager path
        assertThrows(IllegalArgumentException.class, () ->
                notificationService.createNotification("CUST2001", Role.CUSTOMER, "T", "M", NotificationType.INFO, "/credit-manager/requests/REQ1", "K2")
        );

        // Path traversal
        assertThrows(IllegalArgumentException.class, () ->
                notificationService.createNotification("CUST2001", Role.CUSTOMER, "T", "M", NotificationType.INFO, "/customer/../admin", "K3")
        );
    }

    @Test
    @DisplayName("createNotification - Suppresses duplicate when deduplicationKey already exists")
    void testCreateNotification_DuplicateSuppressed() {
        when(userRepository.findById("CUST2001")).thenReturn(Optional.of(activeCustomer));
        when(notificationRepository.existsByDeduplicationKey("KEY-DUP")).thenReturn(true);

        Notification existing = Notification.builder()
                .id("NOTIF-EXISTING")
                .recipientId("CUST2001")
                .deduplicationKey("KEY-DUP")
                .build();
        when(notificationRepository.findByDeduplicationKey("KEY-DUP")).thenReturn(Optional.of(existing));

        Notification result = notificationService.createNotification(
                "CUST2001",
                Role.CUSTOMER,
                "Title",
                "Msg",
                NotificationType.INFO,
                "/customer/requests/REQ1",
                "KEY-DUP"
        );

        assertEquals("NOTIF-EXISTING", result.getId());
        verify(persistenceHelper, never()).insertInNewTransaction(any());
    }

    @Test
    @DisplayName("createNotification - Safe recovery on concurrent DataIntegrityViolationException outside failed transaction")
    void testCreateNotification_ConcurrentRaceHandled() {
        when(userRepository.findById("CUST2001")).thenReturn(Optional.of(activeCustomer));
        when(notificationRepository.existsByDeduplicationKey("KEY-RACE")).thenReturn(false);

        when(persistenceHelper.insertInNewTransaction(any(Notification.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate key error on UK_notification_dedup"));

        Notification winner = Notification.builder()
                .id("NOTIF-WINNER")
                .recipientId("CUST2001")
                .deduplicationKey("KEY-RACE")
                .build();
        when(persistenceHelper.findByDeduplicationKeyInNewTransaction("KEY-RACE")).thenReturn(Optional.of(winner));

        Notification result = notificationService.createNotification(
                "CUST2001",
                Role.CUSTOMER,
                "Title",
                "Msg",
                NotificationType.INFO,
                "/customer/requests/REQ1",
                "KEY-RACE"
        );

        assertNotNull(result);
        assertEquals("NOTIF-WINNER", result.getId());
        verify(persistenceHelper, times(1)).findByDeduplicationKeyInNewTransaction("KEY-RACE");
    }

    @Test
    @DisplayName("createNotification - Rethrows DataIntegrityViolationException when failure is unrelated to deduplication collision")
    void testCreateNotification_UnrelatedIntegrityFailure_Rethrown() {
        when(userRepository.findById("CUST2001")).thenReturn(Optional.of(activeCustomer));
        when(notificationRepository.existsByDeduplicationKey("KEY-FAIL")).thenReturn(false);

        when(persistenceHelper.insertInNewTransaction(any(Notification.class)))
                .thenThrow(new DataIntegrityViolationException("Column 'title' cannot be null"));
        when(persistenceHelper.findByDeduplicationKeyInNewTransaction("KEY-FAIL")).thenReturn(Optional.empty());

        assertThrows(DataIntegrityViolationException.class, () ->
                notificationService.createNotification(
                        "CUST2001",
                        Role.CUSTOMER,
                        "Title",
                        "Msg",
                        NotificationType.INFO,
                        "/customer/requests/REQ1",
                        "KEY-FAIL"
                )
        );
    }

    @Test
    @DisplayName("dispatchLifecycleEvent - Best effort execution catches exceptions without rethrowing")
    void testDispatchLifecycleEvent_BestEffortDoesNotRethrow() {
        when(userRepository.findById("CUST2001")).thenReturn(Optional.of(activeCustomer));
        when(notificationRepository.existsByDeduplicationKey(anyString())).thenReturn(false);
        when(persistenceHelper.insertInNewTransaction(any(Notification.class)))
                .thenThrow(new RuntimeException("Database connection timeout"));

        NegotiationLifecycleEvent event = NegotiationLifecycleEvent.customerOnboarded("CUST2001", "TWIN-1");

        // Should not throw
        assertDoesNotThrow(() -> notificationService.dispatchLifecycleEvent(event));
    }

    @Test
    @DisplayName("getNotifications - Returns paginated notifications with bounded bounds")
    void testGetNotifications() {
        Notification n = Notification.builder()
                .id("N1")
                .recipientId("CUST2001")
                .recipientRole(Role.CUSTOMER)
                .title("T")
                .message("M")
                .type(NotificationType.INFO)
                .createdAt(Instant.now())
                .read(false)
                .build();

        Page<Notification> page = new PageImpl<>(List.of(n));
        when(notificationRepository.findByRecipientIdOrderByCreatedAtDesc(eq("CUST2001"), any(Pageable.class)))
                .thenReturn(page);
        when(notificationRepository.countByRecipientIdAndReadFalse("CUST2001")).thenReturn(1L);

        NotificationPageResponse response = notificationService.getNotifications("CUST2001", false, 0, 20);

        assertEquals(1, response.content().size());
        assertEquals("N1", response.content().get(0).id());
        assertEquals(1L, response.unreadCount());
    }

    @Test
    @DisplayName("markAsRead - Succeeds when caller is recipient")
    void testMarkAsRead_Success() {
        Notification n = Notification.builder()
                .id("N1")
                .recipientId("CUST2001")
                .read(false)
                .build();
        when(notificationRepository.findById("N1")).thenReturn(Optional.of(n));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        NotificationResponse response = notificationService.markAsRead("N1", "CUST2001");

        assertTrue(response.isRead());
        assertNotNull(response.readAt());
    }

    @Test
    @DisplayName("markAsRead - Throws AccessDeniedException when caller is not recipient")
    void testMarkAsRead_Forbidden() {
        Notification n = Notification.builder()
                .id("N1")
                .recipientId("CUST2001")
                .read(false)
                .build();
        when(notificationRepository.findById("N1")).thenReturn(Optional.of(n));

        assertThrows(AccessDeniedException.class, () ->
                notificationService.markAsRead("N1", "CUST2002")
        );
        verify(notificationRepository, never()).save(any());
    }

    @Test
    @DisplayName("deleteNotification - Succeeds when caller is recipient")
    void testDeleteNotification_Success() {
        Notification n = Notification.builder()
                .id("N1")
                .recipientId("CUST2001")
                .build();
        when(notificationRepository.findById("N1")).thenReturn(Optional.of(n));

        notificationService.deleteNotification("N1", "CUST2001");

        verify(notificationRepository, times(1)).delete(n);
    }

    @Test
    @DisplayName("deleteNotification - Throws AccessDeniedException when caller is not recipient")
    void testDeleteNotification_Forbidden() {
        Notification n = Notification.builder()
                .id("N1")
                .recipientId("CUST2001")
                .build();
        when(notificationRepository.findById("N1")).thenReturn(Optional.of(n));

        assertThrows(AccessDeniedException.class, () ->
                notificationService.deleteNotification("N1", "OTHER_USER")
        );
        verify(notificationRepository, never()).delete(any());
    }
}
