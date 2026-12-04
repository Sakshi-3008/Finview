package com.fdi.banking.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "fdi_negotiation_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NegotiationRequest {
    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    @Indexed(unique = true)
    private String requestId;

    @Indexed
    private String customerId;
    private String creditManagerId;
    private String loanAccount;
    private String reason;
    private String customerMessage;
    private String requestedSupport;
    private String twinSnapshotId;
    private String scenarioId;
    private Enums.NegotiationStatus status;
    private String declineReason;
    private Instant createdAt;
    private Instant updatedAt;
}
