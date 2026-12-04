package com.fdi.banking.repository;
import com.fdi.banking.model.*; import com.fdi.banking.model.Enums.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface SimulationRepository extends JpaRepository<Simulation,String> { List<Simulation> findByCustomerIdOrderByCreatedAtDesc(String customerId); }
