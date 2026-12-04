package com.fdi.banking.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "fdi_notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    @Indexed
    private String recipientId;

    private Enums.Role recipientRole;

    private String title;

    private String message;

    private NotificationType type;

    private String targetPath;

    @Builder.Default
    private boolean read = false;

    private Instant readAt;

    @Indexed(unique = true, sparse = true)
    private String deduplicationKey;

    private Instant createdAt;
}
