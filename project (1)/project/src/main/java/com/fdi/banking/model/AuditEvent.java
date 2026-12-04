package com.fdi.banking.model;
import jakarta.persistence.*; import lombok.*; import java.time.Instant;
@Entity @Table(name="audit_events") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditEvent {
 @Id private String id; private String requestId; private String actorId;
 @Enumerated(EnumType.STRING) private Enums.Role actorRole; private String eventType; private String fromStatus; private String toStatus;
 @Column(length=2000) private String message; private Instant createdAt;
}
