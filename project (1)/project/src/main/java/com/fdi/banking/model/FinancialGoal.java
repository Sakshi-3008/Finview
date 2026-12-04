package com.fdi.banking.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "financial_goals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialGoal {
    @Id
    @Column(length = 50)
    private String id;

    @Column(nullable = false, length = 50)
    private String customerId;

    @Column(nullable = false)
    private String goalType;

    private double targetAmount;
    private String targetDate;
    private double monthlyContribution;
}
