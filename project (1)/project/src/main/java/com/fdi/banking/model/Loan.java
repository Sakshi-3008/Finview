package com.fdi.banking.model;
import jakarta.persistence.*; import lombok.*;
@Entity @Table(name="loans") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Loan {
 @Id @Column(length=50) private String id;
 @Column(nullable=false) private String customerId;
 @Column(nullable=false) private String loanAccount;
 private double outstanding; private double emi; private double interestRate; private int remainingTenure;
 private String productType; private String status;
}
