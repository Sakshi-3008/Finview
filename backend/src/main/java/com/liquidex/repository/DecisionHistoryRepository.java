package com.liquidex.repository;

import com.liquidex.model.DecisionHistoryDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DecisionHistoryRepository extends MongoRepository<DecisionHistoryDocument, String> {
    List<DecisionHistoryDocument> findTop20ByOrderByIdDesc();
}
