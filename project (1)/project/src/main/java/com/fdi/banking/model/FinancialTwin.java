package com.fdi.banking.model;
import jakarta.persistence.*; import lombok.*; import java.time.Instant;
@Entity @Table(name="financial_twins") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FinancialTwin {
 @Id @Column(length=50) private String id;
 @Column(nullable=false) private String customerId;
 private double income; private double expenses; private double otherObligations; private double savings; private double emergencyReserve;
 @Embedded private LoanSnapshot loan;
 @Embedded private FinancialMetrics financialMetrics;
 private int version; private String state; private Instant createdAt; private Instant updatedAt;
 @Embeddable @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
 public static class LoanSnapshot {
  private String loanAccount; private double outstanding; private double emi; private double interestRate; private int remainingTenure;
 }
}
