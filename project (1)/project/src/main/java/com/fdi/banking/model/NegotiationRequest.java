package com.fdi.banking.model;
import jakarta.persistence.*; import lombok.*; import java.time.Instant;
@Entity @Table(name="negotiation_requests") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NegotiationRequest {
 @Id private String id; @Column(unique=true,nullable=false) private String requestId;
 private String customerId; private String creditManagerId; private String loanAccount; private String reason; @Column(length=2000) private String customerMessage;
 private String requestedSupport; private String twinSnapshotId; private String scenarioId;
 @Enumerated(EnumType.STRING) private Enums.NegotiationStatus status;
 @Column(length=2000) private String declineReason; private Instant createdAt; private Instant updatedAt;
}
