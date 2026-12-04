package com.fdi.banking.repository;

import com.fdi.banking.model.RepaymentHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepaymentHistoryRepository extends MongoRepository<RepaymentHistory, String> {
    List<RepaymentHistory> findByCustomerIdOrderByRecordedAtAsc(String customerId);
    List<RepaymentHistory> findByCustomerIdOrderByRecordedAtDesc(String customerId);
}
