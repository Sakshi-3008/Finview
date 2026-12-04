package com.fdi.banking.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "fdi_simulations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Simulation {
    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    @Indexed
    private String customerId;
    private String name;
    private String changeDescription;
    private Enums.ScenarioType scenarioType;
    private String baseTwinId;
    private int baseTwinVersion;
    private SimulationState simulatedState;
    private FinancialMetrics impact;
    private double estimatedTotalRepayment;
    private Instant createdAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SimulationState {
        private double income;
        private double expenses;
        private double obligations;
        private double emi;
        private int tenure;
        private double rate;
        private double balance;
    }
}
