package bank_decision_engine_backend.repository;

import bank_decision_engine_backend.model.entity.PaymentRiskAssessmentEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRiskAssessmentRepository extends MongoRepository<PaymentRiskAssessmentEntity, String> {

    Optional<PaymentRiskAssessmentEntity> findByAssessmentId(String assessmentId);

    List<PaymentRiskAssessmentEntity> findByTransactionReference(String transactionReference);

    List<PaymentRiskAssessmentEntity> findAllByOrderByAssessmentTimestampDesc();

    List<PaymentRiskAssessmentEntity> findByResolutionStatusIgnoreCase(String resolutionStatus);

    long countBySeverityIgnoreCaseAndResolutionStatusIgnoreCase(String severity, String resolutionStatus);

    List<PaymentRiskAssessmentEntity> findByTransactionReferenceAndResolutionStatusIgnoreCase(
            String transactionReference, String resolutionStatus);

    boolean existsByTransactionReferenceAndDecisionIgnoreCaseAndResolutionStatusIgnoreCase(
            String transactionReference, String decision, String resolutionStatus);
}
