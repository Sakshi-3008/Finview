package com.fdi.banking.service;

import com.fdi.banking.dto.NotificationDTO.*;
import com.fdi.banking.event.NegotiationLifecycleEvent;
import com.fdi.banking.model.Enums.Role;
import com.fdi.banking.model.Notification;
import com.fdi.banking.model.NotificationType;
import com.fdi.banking.model.User;
import com.fdi.banking.repository.NotificationRepository;
import com.fdi.banking.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private static final Pattern CUSTOMER_PATH_PATTERN = Pattern.compile(
            "^/customer/(digital-twin|profile|history|requests/[A-Za-z0-9\\-_]+(/proposal|/conversation)?)$");

    private static final Pattern MANAGER_PATH_PATTERN = Pattern.compile(
            "^/credit-manager/(dashboard|requests|history|requests/[A-Za-z0-9\\-_]+(/digital-twin|/repayment-plans|/review|/conversation|/repayment-history|/scenarios|/simulation)?)$");

    private final NotificationRepository notifications;
    private final UserRepository users;
    private final NotificationPersistenceHelper persistenceHelper;

    public NotificationService(NotificationRepository notifications, UserRepository users) {
        this(notifications, users, new NotificationPersistenceHelper(notifications));
    }

    @Autowired
    public NotificationService(NotificationRepository notifications, UserRepository users,
            NotificationPersistenceHelper persistenceHelper) {
        this.notifications = notifications;
        this.users = users;
        this.persistenceHelper = persistenceHelper != null ? persistenceHelper
                : new NotificationPersistenceHelper(notifications);
    }

    public static void validateTargetPathForRole(String targetPath, Role role) {
        if (targetPath == null || targetPath.isBlank()) {
            throw new IllegalArgumentException("targetPath cannot be null or empty");
        }
        if (targetPath.contains("://") || targetPath.startsWith("//") || targetPath.contains("\\")
                || targetPath.contains("..") || targetPath.toLowerCase().contains("javascript:")
                || targetPath.toLowerCase().contains("data:")) {
            throw new IllegalArgumentException("Illegal characters or protocol scheme in targetPath: " + targetPath);
        }

        if (role == Role.CUSTOMER) {
            if (!CUSTOMER_PATH_PATTERN.matcher(targetPath).matches()) {
                throw new IllegalArgumentException("Invalid customer targetPath: " + targetPath);
            }
        } else if (role == Role.CREDIT_MANAGER) {
            if (!MANAGER_PATH_PATTERN.matcher(targetPath).matches()) {
                throw new IllegalArgumentException("Invalid credit manager targetPath: " + targetPath);
            }
        } else {
            throw new IllegalArgumentException("Unsupported recipient role: " + role);
        }
    }

    public Notification createNotification(
            String recipientId,
            Role recipientRole,
            String title,
            String message,
            NotificationType type,
            String targetPath,
            String deduplicationKey) {

        // 1. Recipient Role & Active User Validation
        User user = users.findByUserId(recipientId)
                .or(() -> users.findById(recipientId))
                .orElseThrow(() -> new IllegalArgumentException("Unknown notification recipient ID: " + recipientId));

        if (!user.isActive()) {
            log.warn("Suppressing notification: Recipient user {} is inactive", recipientId);
            return null;
        }

        if (user.getRole() != recipientRole) {
            throw new IllegalStateException("Recipient role mismatch: User " + recipientId + " has role "
                    + user.getRole() + " but notification specifies " + recipientRole);
        }

        // 2. Target Path Whitelist Validation
        validateTargetPathForRole(targetPath, recipientRole);

        // 3. Deduplication Pre-Check
        if (deduplicationKey != null && !deduplicationKey.isBlank()) {
            if (notifications.existsByDeduplicationKey(deduplicationKey)) {
                log.info("Notification with deduplicationKey [{}] already exists. Suppressing duplicate.",
                        deduplicationKey);
                return notifications.findByDeduplicationKey(deduplicationKey).orElse(null);
            }
        }

        Notification entity = Notification.builder()
                .id("NOTIF-" + UUID.randomUUID())
                .recipientId(recipientId)
                .recipientRole(recipientRole)
                .title(title)
                .message(message)
                .type(type)
                .targetPath(targetPath)
                .read(false)
                .deduplicationKey(deduplicationKey)
                .createdAt(Instant.now())
                .build();

        try {
            return persistenceHelper.insertInNewTransaction(entity);
        } catch (DataIntegrityViolationException e) {
            log.info("Concurrent insertion collision on deduplicationKey [{}]: {}", deduplicationKey, e.getMessage());
            if (deduplicationKey != null && !deduplicationKey.isBlank()) {
                Optional<Notification> existing = persistenceHelper
                        .findByDeduplicationKeyInNewTransaction(deduplicationKey);
                if (existing.isPresent()) {
                    log.info(
                            "Successfully resolved concurrent duplicate for key [{}]. Returning existing notification.",
                            deduplicationKey);
                    return existing.get();
                }
            }
            log.error(
                    "Database integrity violation during notification creation unrelated to duplicate suppression: {}",
                    e.getMessage(), e);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public NotificationPageResponse getNotifications(String userId, boolean unreadOnly, int page, int size) {
        int boundedPage = Math.max(page, 0);
        int boundedSize = Math.min(Math.max(size, 1), 100);

        Pageable pageable = PageRequest.of(boundedPage, boundedSize,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        Page<Notification> resultPage = unreadOnly
                ? notifications.findByRecipientIdAndReadFalseOrderByCreatedAtDesc(userId, pageable)
                : notifications.findByRecipientIdOrderByCreatedAtDesc(userId, pageable);

        long unreadCount = notifications.countByRecipientIdAndReadFalse(userId);
        List<NotificationResponse> content = resultPage.getContent().stream()
                .map(NotificationResponse::fromEntity)
                .toList();

        return new NotificationPageResponse(
                content,
                resultPage.getNumber(),
                resultPage.getSize(),
                resultPage.getTotalElements(),
                resultPage.getTotalPages(),
                unreadCount,
                resultPage.isFirst(),
                resultPage.isLast());
    }

    @Transactional(readOnly = true)
    public UnreadCountResponse getUnreadCount(String userId) {
        return new UnreadCountResponse(notifications.countByRecipientIdAndReadFalse(userId));
    }

    @Transactional
    public NotificationResponse markAsRead(String notificationId, String userId) {
        Notification n = notifications.findById(notificationId)
                .orElseThrow(() -> new NoSuchElementException("Notification not found: " + notificationId));

        if (!Objects.equals(n.getRecipientId(), userId)) {
            throw new AccessDeniedException("Access denied to notification " + notificationId);
        }

        if (!n.isRead()) {
            n.setRead(true);
            n.setReadAt(Instant.now());
            n = notifications.save(n);
        }
        return NotificationResponse.fromEntity(n);
    }

    public MarkAllReadResponse markAllAsRead(String userId) {
        List<Notification> unread = notifications.findByRecipientIdAndReadFalse(userId);
        Instant now = Instant.now();
        for (Notification n : unread) {
            n.setRead(true);
            n.setReadAt(now);
        }
        if (!unread.isEmpty()) {
            notifications.saveAll(unread);
        }
        return new MarkAllReadResponse(unread.size());
    }

    @Transactional
    public void deleteNotification(String notificationId, String userId) {
        Notification n = notifications.findById(notificationId)
                .orElseThrow(() -> new NoSuchElementException("Notification not found: " + notificationId));

        if (!Objects.equals(n.getRecipientId(), userId)) {
            throw new AccessDeniedException("Access denied to notification " + notificationId);
        }

        notifications.delete(n);
    }

    public void dispatchLifecycleEvent(NegotiationLifecycleEvent event) {
        try {
            switch (event.eventType()) {
                case "CUSTOMER_ONBOARDED" -> {
                    createNotification(
                            event.customerId(),
                            Role.CUSTOMER,
                            "Welcome to FDI Platform",
                            "Your financial profile is complete and your Financial Digital Twin has been generated.",
                            NotificationType.SUCCESS,
                            "/customer/digital-twin",
                            "ONBOARD_WELCOME:" + event.customerId());
                }
                case "CUSTOMER_PROFILE_UPDATED" -> {
                    String twinId = event.twinSnapshotId() != null ? event.twinSnapshotId()
                            : UUID.randomUUID().toString();
                    createNotification(
                            event.customerId(),
                            Role.CUSTOMER,
                            "Financial Profile Updated",
                            "Your financial profile has been updated and a new Digital Twin snapshot is active.",
                            NotificationType.INFO,
                            "/customer/digital-twin",
                            "PROFILE_UPDATE:" + twinId);
                }
                case "NEGOTIATION_SUBMITTED" -> {
                    // Notify Customer
                    createNotification(
                            event.customerId(),
                            Role.CUSTOMER,
                            "Repayment Request Submitted",
                            "Your repayment review request " + event.requestId() + " has been received.",
                            NotificationType.INFO,
                            "/customer/requests/" + event.requestId(),
                            "REQ_SUBMIT:" + event.requestId() + ":" + event.customerId());
                    // Notify all active Credit Managers in shared pool
                    List<User> managers = users.findByRoleAndActiveTrue(Role.CREDIT_MANAGER);
                    for (User m : managers) {
                        createNotification(
                                m.getUserId(),
                                Role.CREDIT_MANAGER,
                                "New Repayment Request",
                                "Customer " + event.customerId() + " submitted repayment review request "
                                        + event.requestId() + ".",
                                NotificationType.ACTION_REQUIRED,
                                "/credit-manager/requests/" + event.requestId(),
                                "REQ_SUBMIT:" + event.requestId() + ":" + m.getUserId());
                    }
                }
                case "PROPOSAL_APPROVED" -> {
                    int v = event.proposalVersion() != null ? event.proposalVersion() : 1;
                    createNotification(
                            event.customerId(),
                            Role.CUSTOMER,
                            "Restructuring Proposal Ready",
                            "Proposal V" + v
                                    + " has been approved by the credit committee and is ready for your review.",
                            NotificationType.ACTION_REQUIRED,
                            "/customer/requests/" + event.requestId() + "/proposal",
                            "PROP_APP:" + event.requestId() + ":V" + v);
                }
                case "MODIFICATION_REQUESTED" -> {
                    List<User> managers = users.findByRoleAndActiveTrue(Role.CREDIT_MANAGER);
                    String msgId = event.messageId() != null ? event.messageId() : UUID.randomUUID().toString();
                    for (User m : managers) {
                        createNotification(
                                m.getUserId(),
                                Role.CREDIT_MANAGER,
                                "Modification Requested",
                                "Customer " + event.customerId() + " requested changes on request " + event.requestId()
                                        + ".",
                                NotificationType.ACTION_REQUIRED,
                                "/credit-manager/requests/" + event.requestId() + "/conversation",
                                "REQ_MOD:" + msgId + ":" + m.getUserId());
                    }
                }
                case "PROPOSAL_ACCEPTED" -> {
                    int v = event.proposalVersion() != null ? event.proposalVersion() : 1;
                    List<User> managers = users.findByRoleAndActiveTrue(Role.CREDIT_MANAGER);
                    for (User m : managers) {
                        createNotification(
                                m.getUserId(),
                                Role.CREDIT_MANAGER,
                                "Proposal Accepted",
                                "Customer " + event.customerId() + " accepted proposal V" + v + " for request "
                                        + event.requestId() + ".",
                                NotificationType.SUCCESS,
                                "/credit-manager/requests/" + event.requestId() + "/review",
                                "PROP_ACC:" + event.requestId() + ":V" + v + ":" + m.getUserId());
                    }
                }
                case "PROPOSAL_DECLINED" -> {
                    int v = event.proposalVersion() != null ? event.proposalVersion() : 0;
                    createNotification(
                            event.customerId(),
                            Role.CUSTOMER,
                            "Repayment Request Update",
                            "Your repayment request " + event.requestId() + " was declined after review.",
                            NotificationType.WARNING,
                            "/customer/requests/" + event.requestId(),
                            "REQ_DECL:" + event.requestId() + ":V" + v);
                }
                case "RESTRUCTURING_FINALIZED" -> {
                    int v = event.proposalVersion() != null ? event.proposalVersion() : 1;
                    createNotification(
                            event.customerId(),
                            Role.CUSTOMER,
                            "Loan Restructuring Finalized",
                            "Your loan restructuring for request " + event.requestId()
                                    + " has been finalized by the bank. Your contractual repayment terms have been updated.",
                            NotificationType.SUCCESS,
                            "/customer/dashboard",
                            "RESTRUCT_DONE:" + event.requestId() + ":V" + v);
                }
                case "CHAT_MESSAGE_SENT" -> {
                    String msgId = event.messageId() != null ? event.messageId() : UUID.randomUUID().toString();
                    if (event.actorRole() == Role.CUSTOMER) {
                        List<User> managers = users.findByRoleAndActiveTrue(Role.CREDIT_MANAGER);
                        for (User m : managers) {
                            createNotification(
                                    m.getUserId(),
                                    Role.CREDIT_MANAGER,
                                    "New Message from Customer",
                                    "Customer " + event.customerId() + " sent a message on request " + event.requestId()
                                            + ".",
                                    NotificationType.INFO,
                                    "/credit-manager/requests/" + event.requestId() + "/conversation",
                                    "CHAT_MSG:" + msgId + ":" + m.getUserId());
                        }
                    } else if (event.actorRole() == Role.CREDIT_MANAGER) {
                        createNotification(
                                event.customerId(),
                                Role.CUSTOMER,
                                "New Message from Credit Manager",
                                "Credit Manager sent a message on your request " + event.requestId() + ".",
                                NotificationType.INFO,
                                "/customer/requests/" + event.requestId() + "/conversation",
                                "CHAT_MSG:" + msgId + ":" + event.customerId());
                    }
                }
                default -> log.debug("Unhandled notification lifecycle event: {}", event.eventType());
            }
        } catch (Exception e) {
            log.error("Best-effort notification dispatch failed for event [{}]: {}", event.eventType(), e.getMessage(),
                    e);
        }
    }
}
