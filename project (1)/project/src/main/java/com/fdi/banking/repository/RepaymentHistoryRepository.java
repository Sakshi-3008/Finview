package com.fdi.banking.repository;

import com.fdi.banking.model.RepaymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepaymentHistoryRepository extends JpaRepository<RepaymentHistory, String>, JpaSpecificationExecutor<RepaymentHistory> {
    List<RepaymentHistory> findByCustomerIdOrderByRecordedAtAsc(String customerId);
    List<RepaymentHistory> findByCustomerIdOrderByRecordedAtDesc(String customerId);
}
