package com.fdi.banking.dto;

import com.fdi.banking.model.Notification;
import com.fdi.banking.model.NotificationType;

import java.time.Instant;
import java.util.List;

public class NotificationDTO {

    public record NotificationResponse(
            String id,
            String recipientId,
            String recipientRole,
            String title,
            String message,
            NotificationType type,
            String targetPath,
            boolean isRead,
            Instant readAt,
            Instant createdAt
    ) {
        public static NotificationResponse fromEntity(Notification n) {
            return new NotificationResponse(
                    n.getId(),
                    n.getRecipientId(),
                    n.getRecipientRole() != null ? n.getRecipientRole().name() : null,
                    n.getTitle(),
                    n.getMessage(),
                    n.getType(),
                    n.getTargetPath(),
                    n.isRead(),
                    n.getReadAt(),
                    n.getCreatedAt()
            );
        }
    }

    public record NotificationPageResponse(
            List<NotificationResponse> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            long unreadCount,
            boolean isFirst,
            boolean isLast
    ) {}

    public record UnreadCountResponse(
            long unreadCount
    ) {}

    public record MarkAllReadResponse(
            int markedCount
    ) {}
}

