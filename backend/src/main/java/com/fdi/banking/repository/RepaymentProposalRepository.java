package com.fdi.banking.repository;

import com.fdi.banking.model.RepaymentProposal;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface RepaymentProposalRepository extends MongoRepository<RepaymentProposal, String> {
    List<RepaymentProposal> findByRequestIdOrderByVersionDesc(String requestId);
    Optional<RepaymentProposal> findByRequestIdAndVersion(String requestId, int version);
}
