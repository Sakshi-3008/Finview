package com.fdi.banking.repository;

import com.fdi.banking.model.NegotiationMessage;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NegotiationMessageRepository extends MongoRepository<NegotiationMessage, String> {
    List<NegotiationMessage> findByRequestIdOrderByCreatedAtAsc(String requestId);
}
