package com.fdi.banking.repository;

import com.fdi.banking.model.NegotiationRequest;
import com.fdi.banking.model.Enums.NegotiationStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface NegotiationRequestRepository extends MongoRepository<NegotiationRequest, String> {
    Optional<NegotiationRequest> findByRequestId(String requestId);
    List<NegotiationRequest> findByCustomerIdOrderByCreatedAtDesc(String customerId);
    List<NegotiationRequest> findAllByOrderByCreatedAtDesc();
    List<NegotiationRequest> findByStatusOrderByCreatedAtDesc(NegotiationStatus status);
    List<NegotiationRequest> findByBankIdOrderByCreatedAtDesc(String bankId);
    List<NegotiationRequest> findByBankIdAndStatusOrderByCreatedAtDesc(String bankId, NegotiationStatus status);
}
