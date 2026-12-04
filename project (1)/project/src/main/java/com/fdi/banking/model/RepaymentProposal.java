package com.fdi.banking.model;
import jakarta.persistence.*; import lombok.*; import java.time.Instant;
@Entity @Table(name="repayment_proposals") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RepaymentProposal {
 @Id private String id; private String requestId; private int version; private String planName; private double emi; private int tenure;
 private double estimatedTotalRepayment; private String estimatedStress; private String estimatedRisk; private String expectedRecovery;
 private String policyConstraintStatus; @Enumerated(EnumType.STRING) private Enums.ProposalStatus status;
 @Column(length=2000) private String creditManagerMessage; private String createdBy; private Instant createdAt; private Instant updatedAt;
}
