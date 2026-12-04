package com.fdi.banking.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "idx_notif_recipient", columnList = "recipient_id"),
        @Index(name = "idx_notif_unread", columnList = "recipient_id, is_read"),
        @Index(name = "idx_notif_dedup", columnList = "deduplication_key", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @Column(name = "id", length = 64)
    private String id;

    @Column(name = "recipient_id", length = 64, nullable = false)
    private String recipientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "recipient_role", length = 32, nullable = false)
    private Enums.Role recipientRole;

    @Column(name = "title", length = 160, nullable = false)
    private String title;

    @Column(name = "message", length = 1000, nullable = false)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 32, nullable = false)
    private NotificationType type;

    @Column(name = "target_path", length = 255, nullable = false)
    private String targetPath;

    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private boolean read = false;

    @Column(name = "read_at")
    private Instant readAt;

    @Column(name = "deduplication_key", length = 160, unique = true)
    private String deduplicationKey;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}

