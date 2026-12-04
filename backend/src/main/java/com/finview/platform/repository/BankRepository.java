package com.finview.platform.repository;

import com.finview.platform.model.BankDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BankRepository extends MongoRepository<BankDocument, String> {
    Optional<BankDocument> findByNameIgnoreCase(String name);
    Optional<BankDocument> findByCodeIgnoreCase(String code);
}

