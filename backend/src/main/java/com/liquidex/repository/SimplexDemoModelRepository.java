package com.liquidex.repository;

import com.liquidex.model.SimplexDemoModelDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SimplexDemoModelRepository extends MongoRepository<SimplexDemoModelDocument, String> {
}
