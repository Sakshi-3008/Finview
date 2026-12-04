package com.fdi.banking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "repayment_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepaymentHistory {

    @Id
    private String id;
    private String customerId;
    private String loanAccount;
    private String month;
    private double paid;
    private double balance;
    private String status;
    private Instant recordedAt;

    @Column(name = "source", nullable = true)
    private String source;
}
