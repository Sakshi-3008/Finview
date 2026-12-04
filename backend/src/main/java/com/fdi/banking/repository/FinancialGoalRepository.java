package com.fdi.banking.repository;

import com.fdi.banking.model.FinancialGoal;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface FinancialGoalRepository extends MongoRepository<FinancialGoal, String> {
    List<FinancialGoal> findByCustomerId(String customerId);
    void deleteByCustomerId(String customerId);
}
