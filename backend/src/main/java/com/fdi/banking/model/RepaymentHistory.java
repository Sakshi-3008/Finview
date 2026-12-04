package com.fdi.banking.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "fdi_repayment_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepaymentHistory {

    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    @Indexed
    private String customerId;
    private String loanAccount;
    private String month;
    private double paid;
    private double balance;
    private String status;
    private Instant recordedAt;
    private String source;
}
