package com.fdi.banking.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "fdi_negotiation_messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NegotiationMessage {
    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    @Indexed
    private String requestId;
    private Enums.Role senderRole;
    private String senderId;
    private String message;
    private String proposalId;
    private Instant createdAt;
}
