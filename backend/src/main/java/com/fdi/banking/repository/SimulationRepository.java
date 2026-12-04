package com.fdi.banking.repository;

import com.fdi.banking.model.Simulation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SimulationRepository extends MongoRepository<Simulation, String> {
    List<Simulation> findByCustomerIdOrderByCreatedAtDesc(String customerId);
    List<Simulation> findByBankIdOrderByCreatedAtDesc(String bankId);
}
