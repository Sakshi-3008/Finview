package bank_decision_engine_backend.repository;

import bank_decision_engine_backend.model.entity.FxQuoteEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FxQuoteRepository extends MongoRepository<FxQuoteEntity, String> {

    Optional<FxQuoteEntity> findByQuoteId(String quoteId);

    List<FxQuoteEntity> findAllByOrderByCreatedAtDesc();

    List<FxQuoteEntity> findTop10ByOrderByCreatedAtDesc();
}
