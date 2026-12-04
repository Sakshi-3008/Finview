package com.fdi.banking.repository;
import com.fdi.banking.model.*; import com.fdi.banking.model.Enums.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface NegotiationRequestRepository extends JpaRepository<NegotiationRequest,String> { Optional<NegotiationRequest> findByRequestId(String requestId); List<NegotiationRequest> findByCustomerIdOrderByCreatedAtDesc(String customerId); List<NegotiationRequest> findAllByOrderByCreatedAtDesc(); List<NegotiationRequest> findByStatusOrderByCreatedAtDesc(NegotiationStatus status); }
