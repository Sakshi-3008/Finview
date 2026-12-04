package com.finview.platform.repository;

import com.finview.platform.model.FinviewAuditLogDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface FinviewAuditLogRepository extends MongoRepository<FinviewAuditLogDocument, String> {
    List<FinviewAuditLogDocument> findByBankIdOrderByTimestampDesc(String bankId);
    List<FinviewAuditLogDocument> findTop100ByBankIdOrderByTimestampDesc(String bankId);
    List<FinviewAuditLogDocument> findByBankIdAndModuleOrderByTimestampDesc(String bankId, String module);
    List<FinviewAuditLogDocument> findTop100ByOrderByTimestampDesc();
}

