package com.fdi.banking.security;

import com.fdi.banking.model.NegotiationRequest;
import com.fdi.banking.repository.NegotiationRequestRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service("authz")
public class SecurityAuthorizationService {

    private final NegotiationRequestRepository negotiationRequests;

    public SecurityAuthorizationService(NegotiationRequestRepository negotiationRequests) {
        this.negotiationRequests = negotiationRequests;
    }

    public boolean canAccessCustomer(String customerId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            return false;
        }
        if (principal.isCreditManager()) {
            return true;
        }
        return principal.isCustomer() && Objects.equals(principal.getCustomerId(), customerId);
    }

    public boolean canAccessNegotiation(String requestIdOrId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            return false;
        }
        if (principal.isCreditManager()) {
            return true;
        }
        if (!principal.isCustomer() || principal.getCustomerId() == null) {
            return false;
        }

        NegotiationRequest req = negotiationRequests.findById(requestIdOrId)
                .or(() -> negotiationRequests.findByRequestId(requestIdOrId))
                .orElse(null);
        if (req == null) {
            return true; // Let controller handle 404
        }
        return Objects.equals(principal.getCustomerId(), req.getCustomerId());
    }
}

