package com.fdi.banking.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "fdi_financial_twins")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialTwin {
    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    @Indexed
    private String customerId;
    private double income;
    private double expenses;
    private double otherObligations;
    private double savings;
    private double emergencyReserve;
    private LoanSnapshot loan;
    private FinancialMetrics financialMetrics;
    private int version;
    private String state;
    private Instant createdAt;
    private Instant updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LoanSnapshot {
        private String loanAccount;
        private double outstanding;
        private double emi;
        private double interestRate;
        private int remainingTenure;
    }
}
