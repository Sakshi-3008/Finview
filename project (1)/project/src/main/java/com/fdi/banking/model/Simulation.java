package com.fdi.banking.model;
import jakarta.persistence.*; import lombok.*; import java.time.Instant;
@Entity @Table(name="simulations") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Simulation {
 @Id @Column(length=50) private String id;
 private String customerId; private String name; private String changeDescription;
 @Enumerated(EnumType.STRING) private Enums.ScenarioType scenarioType;
 private String baseTwinId; private int baseTwinVersion;
 @Embedded private SimulationState simulatedState;
 @Embedded private FinancialMetrics impact;
 private double estimatedTotalRepayment; private Instant createdAt;
 @Embeddable @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
 public static class SimulationState {
  private double income; private double expenses; private double obligations; private double emi; private int tenure; private double rate; private double balance;
 }
}
