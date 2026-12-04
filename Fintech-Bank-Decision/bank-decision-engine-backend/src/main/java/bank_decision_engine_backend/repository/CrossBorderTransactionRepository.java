package bank_decision_engine_backend.repository;

import bank_decision_engine_backend.model.entity.CrossBorderTransactionEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CrossBorderTransactionRepository extends MongoRepository<CrossBorderTransactionEntity, String> {

    Optional<CrossBorderTransactionEntity> findByPaymentReference(String paymentReference);

    Optional<CrossBorderTransactionEntity> findByTransactionId(String transactionId);

    List<CrossBorderTransactionEntity> findAllByOrderByCreatedAtDesc();

    List<CrossBorderTransactionEntity> findByEnvironmentModeOrderByCreatedAtDesc(String environmentMode);

    long countByPaymentStatus(String paymentStatus);

    long countByEnvironmentMode(String environmentMode);
}
