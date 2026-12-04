package com.fdi.banking.repository;
import com.fdi.banking.model.*; import com.fdi.banking.model.Enums.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface RepaymentProposalRepository extends JpaRepository<RepaymentProposal,String> { List<RepaymentProposal> findByRequestIdOrderByVersionDesc(String requestId); Optional<RepaymentProposal> findByRequestIdAndVersion(String requestId,int version); }
