package com.fdi.banking.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialMetrics {
    private double disposableIncome;
    private double availableBalance;
    private String repaymentCapacity;
    private String financialStress;
    private String repaymentRisk;
}
