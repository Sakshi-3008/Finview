package com.fdi.banking.repository;
import com.fdi.banking.model.*; import com.fdi.banking.model.Enums.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface FinancialTwinRepository extends JpaRepository<FinancialTwin,String> { Optional<FinancialTwin> findTopByCustomerIdOrderByVersionDesc(String customerId); List<FinancialTwin> findByCustomerIdOrderByVersionDesc(String customerId); }
