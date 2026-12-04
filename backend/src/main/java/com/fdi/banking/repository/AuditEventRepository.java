package com.fdi.banking.repository;

import com.fdi.banking.model.AuditEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AuditEventRepository extends MongoRepository<AuditEvent, String> {
    List<AuditEvent> findByRequestIdOrderByCreatedAtAsc(String requestId);
    List<AuditEvent> findByBankIdOrderByCreatedAtDesc(String bankId);
}
