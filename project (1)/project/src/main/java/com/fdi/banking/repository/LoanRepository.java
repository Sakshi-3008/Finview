package com.fdi.banking.repository;

import com.fdi.banking.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, String> {
    Optional<Loan> findByCustomerId(String customerId);

    List<Loan> findAllByCustomerIdAndLoanAccount(String customerId, String loanAccount);
}
