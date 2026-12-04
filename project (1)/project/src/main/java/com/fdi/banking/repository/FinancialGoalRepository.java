package com.fdi.banking.repository;

import com.fdi.banking.model.FinancialGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FinancialGoalRepository extends JpaRepository<FinancialGoal, String> {
    List<FinancialGoal> findByCustomerId(String customerId);
    void deleteByCustomerId(String customerId);
}
