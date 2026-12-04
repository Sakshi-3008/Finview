package com.intentsecurity.repository;

import com.intentsecurity.model.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data MongoDB repository for {@link Transaction}.
 *
 * <p><strong>Data-leakage rule (Section 24 of spec):</strong>
 * All history look-ups MUST use a {@code before} timestamp bound so that future
 * transactions are never used as pre-payment prediction features.  Every
 * query method in this repository that returns historical data includes a
 * {@code beforeTimestamp} parameter to enforce this constraint.
 */
@Repository("intentTransactionRepository")
public interface TransactionRepository extends MongoRepository<Transaction, String> {

    /**
     * Look up a single transaction by the bank-assigned transaction identifier.
     * Used to load the anchor transaction for a new assessment request.
     *
     * @param transactionId bank-assigned transaction identifier
     * @return the transaction if it has been stored, or {@code empty()}
     */
    Optional<Transaction> findByTransactionId(String transactionId);

    /**
     * Retrieve all historical transactions for a customer <em>strictly before</em>
     * a given timestamp.  Used by the feature builder and baseline service to
     * derive personalised deviation features.
     *
     * <p>Data-leakage guard: the {@code beforeTimestamp} is always set to the
     * current assessment's {@code transaction.timestamp}.
     *
     * @param customerId      bank-assigned, pseudonymous customer identifier
     * @param beforeTimestamp exclusive upper bound on transaction timestamp
     * @return chronologically ordered historical transactions for the customer
     */
    List<Transaction> findByCustomerIdAndTimestampBeforeOrderByTimestampDesc(
            String customerId,
            Instant beforeTimestamp
    );

    /**
     * Count transactions for a customer within a rolling window.
     * Used to compute the {@code transactionVelocity} feature  —
     * an elevated count relative to {@code typicalTransactionsPerDay} is a
     * risk signal.
     *
     * @param customerId      bank-assigned, pseudonymous customer identifier
     * @param windowStart     start of the rolling window (inclusive)
     * @param windowEnd       end of the rolling window (exclusive; typically assessment timestamp)
     * @return total number of transactions in the window
     */
    @Query(value = "{ 'customerId': ?0, 'timestamp': { $gte: ?1, $lt: ?2 } }",
            count = true)
    long countByCustomerIdAndTimestampBetween(
            String customerId,
            Instant windowStart,
            Instant windowEnd
    );

    /**
     * Retrieve all historical transactions for a given beneficiary received
     * <em>before</em> the assessment timestamp.  Used to compute
     * {@code previousBeneficiaryPayments} and {@code relationshipAge} features.
     *
     * @param customerId      bank-assigned, pseudonymous customer identifier
     * @param beneficiaryId   bank-assigned, pseudonymous beneficiary identifier
     * @param beforeTimestamp exclusive upper bound on transaction timestamp
     * @return chronologically ordered transactions from this customer to this beneficiary
     */
    List<Transaction> findByCustomerIdAndBeneficiaryIdAndTimestampBeforeOrderByTimestampAsc(
            String customerId,
            String beneficiaryId,
            Instant beforeTimestamp
    );

    /**
     * Retrieve the N most recent transactions for a customer before a given
     * timestamp.  Used to check for amount escalation patterns (consecutive
     * increasing payments to the same beneficiary).
     *
     * @param customerId      bank-assigned, pseudonymous customer identifier
     * @param beforeTimestamp exclusive upper bound
     * @param limit           maximum number of transactions to return
     * @return most recent N transactions in descending timestamp order
     */
    @Query(value = "{ 'customerId': ?0, 'timestamp': { $lt: ?1 } }",
            sort = "{ 'timestamp': -1 }")
    List<Transaction> findRecentByCustomerIdBefore(
            String customerId,
            Instant beforeTimestamp,
            org.springframework.data.domain.Pageable limit
    );

    /**
     * Count distinct beneficiaries a customer has paid before a timestamp.
     * Used to detect first-time-beneficiary events.
     *
     * @param customerId      bank-assigned, pseudonymous customer identifier
     * @param beforeTimestamp exclusive upper bound
     * @return list of prior transactions from which unique beneficiaryIds can be extracted
     */
    List<Transaction> findByCustomerIdAndTimestampBefore(
            String customerId,
            Instant beforeTimestamp
    );
}
