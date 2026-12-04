package com.finview.platform.repository;

import com.finview.platform.model.FinviewAlertDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface FinviewAlertRepository extends MongoRepository<FinviewAlertDocument, String> {
    List<FinviewAlertDocument> findTop100ByBankIdOrderByCreatedAtDesc(String bankId);
    long countByBankIdAndAcknowledgedFalse(String bankId);
}

