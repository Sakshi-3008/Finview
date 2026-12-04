package com.fdi.banking.controller;

import com.fdi.banking.dto.*;
import com.fdi.banking.dto.RepaymentHistoryDTO;
import com.fdi.banking.model.*;
import com.fdi.banking.security.UserPrincipal;
import com.fdi.banking.service.*;
import com.fdi.banking.repository.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerRepository customers;
    private final LoanRepository loans;
    private final FinancialProfileRepository profiles;
    private final RepaymentHistoryRepository history;
    private final DigitalTwinService twin;
    private final RepaymentHistoryService repaymentHistoryService;

    public CustomerController(
            CustomerRepository c,
            LoanRepository l,
            FinancialProfileRepository p,
            RepaymentHistoryRepository h,
            DigitalTwinService t) {
        this(c, l, p, h, t, null);
    }

    @Autowired
    public CustomerController(
            CustomerRepository c,
            LoanRepository l,
            FinancialProfileRepository p,
            RepaymentHistoryRepository h,
            DigitalTwinService t,
            @Autowired(required = false) RepaymentHistoryService repaymentHistoryService) {
        this.customers = c;
        this.loans = l;
        this.profiles = p;
        this.history = h;
        this.twin = t;
        this.repaymentHistoryService = repaymentHistoryService;
    }

    @PreAuthorize("@authz.canAccessCustomer(#id)")
    @GetMapping("/{id}")
    public Customer customer(@PathVariable String id) {
        return customers.findById(id).orElseThrow();
    }

    @PreAuthorize("@authz.canAccessCustomer(#id)")
    @GetMapping("/{id}/loan")
    public Loan loan(@PathVariable String id) {
        return loans.findByCustomerId(id).orElse(null);
    }

    @PreAuthorize("@authz.canAccessCustomer(#id)")
    @GetMapping("/{id}/financial-profile")
    public FinancialProfile profile(@PathVariable String id) {
        return profiles.findByCustomerId(id).orElseThrow();
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/{id}/repayment-history")
    public RepaymentHistoryDTO.RepaymentHistoryPageResponse repaymentHistory(
            @PathVariable String id,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size,
            @RequestParam(required = false) String loanAccount,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String source,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (repaymentHistoryService != null) {
            UserPrincipal resolved = principal != null ? principal : UserPrincipal.resolveCurrent();
            return repaymentHistoryService.getRepaymentHistoryForCustomer(id, resolved, page, size, loanAccount,
                    status, source);
        }
        return null;
    }

    @PreAuthorize("@authz.canAccessCustomer(#id)")
    @PostMapping("/{id}/onboarding")
    public FinancialTwin onboarding(@PathVariable String id, @Valid @RequestBody Requests.OnboardingRequest req) {
        return twin.saveOnboarding(id, req);
    }

    @PreAuthorize("@authz.canAccessCustomer(#id)")
    @GetMapping("/{id}/goals")
    public List<FinancialGoal> goals(@PathVariable String id) {
        return twin.getGoals(id);
    }

    @PreAuthorize("@authz.canAccessCustomer(#id)")
    @GetMapping("/{id}/onboarding-status")
    public Map<String, Object> onboardingStatus(@PathVariable String id) {
        Customer c = customers.findById(id).orElseThrow();
        return Map.of(
                "customerId", id,
                "onboardingCompleted", c.isOnboardingCompleted());
    }
}
