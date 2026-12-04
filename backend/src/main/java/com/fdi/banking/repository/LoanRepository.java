package com.fdi.banking.repository;

import com.fdi.banking.model.Loan;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends MongoRepository<Loan, String> {
    Optional<Loan> findByCustomerId(String customerId);
    List<Loan> findAllByCustomerIdAndLoanAccount(String customerId, String loanAccount);
    List<Loan> findByBankId(String bankId);
}
