package bank_decision_engine_backend.repository;

import bank_decision_engine_backend.model.entity.PaymentStatusEventEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentStatusEventRepository extends MongoRepository<PaymentStatusEventEntity, String> {

    List<PaymentStatusEventEntity> findByTransactionReferenceOrderByTimestampAsc(String transactionReference);

    List<PaymentStatusEventEntity> findTop15ByOrderByTimestampDesc();
}
