package bank_decision_engine_backend.repository;

import bank_decision_engine_backend.model.TransactionDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * MongoDB repository for cross-border payment transaction history.
 * Stores all simulated treasury transactions and parameters in 'finview_transactions' collection.
 */
@Repository("crossBorderLegacyTransactionRepository")
public interface TransactionRepository extends MongoRepository<TransactionDocument, String> {

    List<TransactionDocument> findAllByOrderByTransactionDateDesc();

    java.util.Optional<TransactionDocument> findByPaymentReference(String paymentReference);

    java.util.Optional<TransactionDocument> findByTransactionId(String transactionId);

}
