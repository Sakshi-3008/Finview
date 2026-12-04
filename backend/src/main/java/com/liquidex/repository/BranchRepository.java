package com.liquidex.repository;

import com.liquidex.model.BranchDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BranchRepository extends MongoRepository<BranchDocument, String> {
    Optional<BranchDocument> findByName(String name);
}
