package com.fdi.banking.security;

import com.fdi.banking.model.Customer;
import com.fdi.banking.model.NegotiationRequest;
import com.fdi.banking.repository.CustomerRepository;
import com.fdi.banking.repository.NegotiationRequestRepository;
import com.finview.platform.security.BankContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service("authz")
public class SecurityAuthorizationService {

    private final NegotiationRequestRepository negotiationRequests;
    private CustomerRepository customers;

    public SecurityAuthorizationService(NegotiationRequestRepository negotiationRequests) {
        this.negotiationRequests = negotiationRequests;
    }

    @Autowired(required = false)
    public void setCustomers(CustomerRepository customers) {
        this.customers = customers;
    }

    public boolean canAccessCustomer(String customerId) {
        UserPrincipal principal = UserPrincipal.resolveCurrent();
        if (principal == null) {
            return false;
        }
        if (BankContext.getCurrentPrincipal() != null && BankContext.getCurrentPrincipal().isAdmin()) {
            return false;
        }
        if (customers != null) {
            Customer c = customers.findById(customerId).orElse(null);
            if (c != null && !BankContext.matchesCurrentBank(c.getBankId())) {
                return false;
            }
        }
        if (principal.isCreditManager()) {
            return true;
        }
        return principal.isCustomer() && Objects.equals(principal.getCustomerId(), customerId);
    }

    public boolean canAccessNegotiation(String requestIdOrId) {
        UserPrincipal principal = UserPrincipal.resolveCurrent();
        if (principal == null) {
            return false;
        }
        if (BankContext.getCurrentPrincipal() != null && BankContext.getCurrentPrincipal().isAdmin()) {
            return false;
        }
        NegotiationRequest req = negotiationRequests.findById(requestIdOrId)
                .or(() -> negotiationRequests.findByRequestId(requestIdOrId))
                .orElse(null);
        if (req != null && !BankContext.matchesCurrentBank(req.getBankId())) {
            return false;
        }
        if (principal.isCreditManager()) {
            return true;
        }
        if (!principal.isCustomer() || principal.getCustomerId() == null) {
            return false;
        }
        if (req == null) {
            return true;
        }
        return Objects.equals(principal.getCustomerId(), req.getCustomerId());
    }
}
