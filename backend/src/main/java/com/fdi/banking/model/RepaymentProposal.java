package com.fdi.banking.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "fdi_repayment_proposals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepaymentProposal {
    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    @Indexed
    private String requestId;
    private int version;
    private String planName;
    private double emi;
    private int tenure;
    private double estimatedTotalRepayment;
    private String estimatedStress;
    private String estimatedRisk;
    private String expectedRecovery;
    private String policyConstraintStatus;
    private Enums.ProposalStatus status;
    private String creditManagerMessage;
    private String createdBy;
    private Instant createdAt;
    private Instant updatedAt;
}
