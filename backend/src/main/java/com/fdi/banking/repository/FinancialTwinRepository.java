package com.fdi.banking.repository;

import com.fdi.banking.model.FinancialTwin;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface FinancialTwinRepository extends MongoRepository<FinancialTwin, String> {
    Optional<FinancialTwin> findTopByCustomerIdOrderByVersionDesc(String customerId);
    List<FinancialTwin> findByCustomerIdOrderByVersionDesc(String customerId);
    List<FinancialTwin> findByBankId(String bankId);
}
