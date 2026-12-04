package bank_decision_engine_backend.repository;

import bank_decision_engine_backend.model.entity.PaymentRouteEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRouteRepository extends MongoRepository<PaymentRouteEntity, String> {

    Optional<PaymentRouteEntity> findByRouteId(String routeId);

    List<PaymentRouteEntity> findByAvailableTrue();
}
