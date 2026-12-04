package com.fdi.banking.model;
import jakarta.persistence.*; import lombok.*; import java.time.Instant;
@Entity @Table(name="negotiation_messages") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NegotiationMessage {
 @Id private String id; private String requestId;
 @Enumerated(EnumType.STRING) private Enums.Role senderRole; private String senderId; @Column(length=4000) private String message;
 private String proposalId; private Instant createdAt;
}
