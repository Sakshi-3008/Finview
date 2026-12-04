package com.fdi.banking.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "fdi_financial_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialProfile {
    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    @Indexed(unique = true)
    private String customerId;

    private double monthlyIncome;
    private double monthlyExpenses;
    private double otherObligations;
    private double savings;
    private double emergencyReserve;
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
