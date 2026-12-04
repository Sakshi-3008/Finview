package com.finview.platform.repository;

import com.finview.platform.model.FinviewUserDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface FinviewUserRepository extends MongoRepository<FinviewUserDocument, String> {
    Optional<FinviewUserDocument> findByEmailIgnoreCase(String email);
    List<FinviewUserDocument> findByBankId(String bankId);
    long countByBankId(String bankId);
}

