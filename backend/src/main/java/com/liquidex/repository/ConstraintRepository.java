package com.liquidex.repository;

import com.liquidex.model.ConstraintDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConstraintRepository extends MongoRepository<ConstraintDocument, String> {
    Optional<ConstraintDocument> findByCode(String code);
    boolean existsByCode(String code);
    void deleteByCode(String code);
}
