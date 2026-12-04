package com.intentsecurity.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Immutable record of a bank-submitted payment transaction.
 *
 * <p>This service <strong>never</strong> executes, blocks, or modifies payments.
 * A Transaction document is the raw evidence anchor for one Assessment.
 *
 * <p>Privacy constraint: only pseudonymous IDs and non-secret financial
 * metadata are stored.  No account numbers, sort-codes, or IBAN in plain text.
 *
 * Collection: transactions
 */
@Document(collection = "transactions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    private String id;

    @Indexed
    @Builder.Default
    private String bankId = "BANK-A";

    /**
     * Bank-assigned transaction identifier (e.g., "TXN-10001").
     * Globally unique within the bank's ledger; used as correlation key.
     */
    @Indexed(unique = true)
    private String transactionId;

    /**
     * Bank-assigned pseudonymous customer identifier.
     * Indexed for efficient history look-up during baseline computation.
     */
    @Indexed
    private String customerId;

    /**
     * Bank-assigned pseudonymous beneficiary identifier.
     * Indexed for efficient beneficiary intelligence look-up.
     */
    @Indexed
    private String beneficiaryId;

    /**
     * Requested payment amount in {@code currency}.
     * Must be a positive finite number; validated at the API layer.
     */
    private Double amount;

    /**
     * ISO 4217 currency code, e.g., "INR", "GBP".
     * All deviation calculations assume a consistent currency per customer;
     * multi-currency normalisation is a future concern.
     */
    private String currency;

    /**
     * Customer's available balance at the moment the payment was initiated.
     * Used to compute {@code balanceTransferRatio} — a high ratio is a
     * risk signal (customer potentially moving all funds).
     */
    private Double availableBalance;

    /**
     * ISO-8601 timestamp of when the bank received / authenticated the
     * payment initiation.  Pre-payment features MUST only use data with
     * timestamps ≤ this value (data-leakage guard).
     */
    private Instant timestamp;
}
