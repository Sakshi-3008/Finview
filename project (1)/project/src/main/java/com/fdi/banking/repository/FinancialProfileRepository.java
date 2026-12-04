package com.fdi.banking.repository;
import com.fdi.banking.model.*; import com.fdi.banking.model.Enums.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface FinancialProfileRepository extends JpaRepository<FinancialProfile,String> { Optional<FinancialProfile> findByCustomerId(String customerId); }
