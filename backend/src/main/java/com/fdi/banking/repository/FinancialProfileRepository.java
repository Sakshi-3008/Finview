package com.fdi.banking.repository;

import com.fdi.banking.model.FinancialProfile;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface FinancialProfileRepository extends MongoRepository<FinancialProfile, String> {
    Optional<FinancialProfile> findByCustomerId(String customerId);
    List<FinancialProfile> findByBankId(String bankId);
}
