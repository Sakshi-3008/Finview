package com.fdi.banking.model;
import jakarta.persistence.*; import lombok.*;
@Entity @Table(name="financial_profiles") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FinancialProfile {
 @Id @Column(length=50) private String id;
 @Column(nullable=false,unique=true) private String customerId;
 private double monthlyIncome; private double monthlyExpenses; private double otherObligations;
 private double savings; private double emergencyReserve;
 private double otherIncome;

 private double primaryIncome;
 private String incomeFrequency;
 private String incomeStability;

 private double rentExpenses;
 private double foodExpenses;
 private double utilitiesExpenses;
 private double transportExpenses;
 private double healthcareExpenses;
 private double educationExpenses;
 private double entertainmentExpenses;
 private double otherExpenses;

 private double familySupportObligation;
 private double insuranceObligation;
 private double educationObligation;
 private double otherObligationsBreakdown;

 private double availableBalance;
 private double investments;
}
