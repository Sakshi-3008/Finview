package bank_decision_engine_backend.repository;

import bank_decision_engine_backend.model.entity.SettlementOptionEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SettlementOptionRepository extends MongoRepository<SettlementOptionEntity, String> {

    Optional<SettlementOptionEntity> findBySettlementNameIgnoreCase(String settlementName);

    List<SettlementOptionEntity> findByEnabledTrue();
}
