package com.intentsecurity.repository;

import com.intentsecurity.model.Outcome;
import com.intentsecurity.model.OutcomeLabel;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface OutcomeRepository extends MongoRepository<Outcome, String> {

    Optional<Outcome> findByOutcomeId(String outcomeId);

    Optional<Outcome> findByAssessmentId(String assessmentId);

    Optional<Outcome> findByTransactionId(String transactionId);

    List<Outcome> findByOutcomeLabel(OutcomeLabel outcomeLabel);

    List<Outcome> findByRecordedAtBetween(Instant start, Instant end);

    long countByOutcomeLabelAndRecordedAtBetween(OutcomeLabel outcomeLabel, Instant from, Instant to);

    boolean existsByAssessmentId(String assessmentId);
}
