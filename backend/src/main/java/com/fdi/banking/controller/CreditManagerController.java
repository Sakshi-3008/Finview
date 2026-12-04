package com.fdi.banking.controller;

import com.fdi.banking.dto.*;
import com.fdi.banking.dto.RepaymentHistoryDTO;
import com.fdi.banking.model.*;
import com.fdi.banking.model.Enums.*;
import com.fdi.banking.service.*;
import com.fdi.banking.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/credit-manager")
@PreAuthorize("hasAnyRole('CREDIT_MANAGER','FINANCIAL_ANALYST','MANAGER','AUDITOR')")
public class CreditManagerController {
    private final NegotiationService s;
    private final DigitalTwinService twin;
    private final RepaymentHistoryService repaymentHistoryService;

    public CreditManagerController(NegotiationService s, DigitalTwinService t) {
        this(s, t, null);
    }

    @Autowired
    public CreditManagerController(
            NegotiationService s,
            DigitalTwinService t,
            @Autowired(required = false) RepaymentHistoryService repaymentHistoryService) {
        this.s = s;
        this.twin = t;
        this.repaymentHistoryService = repaymentHistoryService;
    }

    @GetMapping("/negotiations")
    public List<NegotiationRequest> all(@RequestParam(required = false) NegotiationStatus status) {
        List<NegotiationRequest> bankScoped = s.all().stream()
                .filter(x -> com.finview.platform.security.BankContext.matchesCurrentBank(x.getBankId()))
                .toList();
        return status == null ? bankScoped : bankScoped.stream().filter(x -> x.getStatus() == status).toList();
    }

    @PreAuthorize("@authz.canAccessNegotiation(#id)")
    @GetMapping("/negotiations/{id}")
    public Responses.NegotiationCase get(@PathVariable String id) {
        return s.getCase(id);
    }

    @PreAuthorize("hasAnyRole('CREDIT_MANAGER','FINANCIAL_ANALYST','MANAGER') and @authz.canAccessNegotiation(#id)")
    @PostMapping("/negotiations/{id}/simulate")
    public Responses.SimulationResponse simulate(@PathVariable String id,
            @Valid @RequestBody Requests.SimulationRequest r) {
        var c = s.getCase(id);
        return twin.simulate(c.request().getCustomerId(), r);
    }

    @PreAuthorize("hasAnyRole('CREDIT_MANAGER','FINANCIAL_ANALYST','MANAGER') and @authz.canAccessNegotiation(#id)")
    @PostMapping("/negotiations/{id}/proposals")
    public RepaymentProposal proposal(@PathVariable String id, @Valid @RequestBody Requests.ProposalRequest r) {
        return s.createProposal(id, r);
    }

    @PreAuthorize("hasAnyRole('CREDIT_MANAGER','FINANCIAL_ANALYST','MANAGER') and @authz.canAccessNegotiation(#id)")
    @PostMapping("/negotiations/{id}/proposals/{version}/approve")
    public RepaymentProposal approve(
            @PathVariable String id,
            @PathVariable int version,
            @RequestParam(required = false) String managerId,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal resolved = principal != null ? principal : UserPrincipal.resolveCurrent();
        String actingManagerId = resolved != null ? resolved.getUserId() : managerId;
        return s.approveProposal(id, version, actingManagerId);
    }

    @PreAuthorize("hasAnyRole('CREDIT_MANAGER','FINANCIAL_ANALYST','MANAGER') and @authz.canAccessNegotiation(#id)")
    @PostMapping("/negotiations/{id}/finalize")
    public NegotiationRequest finalize(
            @PathVariable String id,
            @RequestParam(required = false) String managerId,
            @RequestBody(required = false) Map<String, String> body,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal resolved = principal != null ? principal : UserPrincipal.resolveCurrent();
        String actingManagerId = resolved != null ? resolved.getUserId() : managerId;
        String notes = body != null ? body.get("notes") : null;
        return s.finalizeRestructuring(id, actingManagerId, notes);
    }

    @PreAuthorize("hasAnyRole('CREDIT_MANAGER','FINANCIAL_ANALYST','MANAGER') and @authz.canAccessNegotiation(#id)")
    @PostMapping("/negotiations/{id}/respond")
    public NegotiationRequest respond(
            @PathVariable String id,
            @Valid @RequestBody Requests.RespondRequest r,
            @RequestParam(required = false) String managerId,
            @AuthenticationPrincipal UserPrincipal principal) {
        UserPrincipal resolved = principal != null ? principal : UserPrincipal.resolveCurrent();
        String actingManagerId = resolved != null ? resolved.getUserId() : managerId;
        return s.status(id, r.action(), actingManagerId, r.message());
    }

    @PreAuthorize("@authz.canAccessNegotiation(#id)")
    @GetMapping("/negotiations/{id}/repayment-plans")
    public List<Responses.RepaymentPlanCandidate> repaymentPlans(
            @PathVariable String id,
            @RequestParam(required = false) Double targetEmi,
            @RequestParam(required = false) Integer targetTenure) {
        return s.generatePlanCandidates(id, targetEmi, targetTenure);
    }

    @PreAuthorize("@authz.canAccessNegotiation(#id)")
    @GetMapping("/negotiations/{id}/history")
    public List<AuditEvent> history(@PathVariable String id) {
        return s.getCase(id).audit();
    }

    @PreAuthorize("@authz.canAccessNegotiation(#id)")
    @GetMapping("/negotiations/{id}/repayment-history")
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
            return repaymentHistoryService.getRepaymentHistoryForManager(id, resolved, page, size, loanAccount, status,
                    source);
        }
        return null;
    }
}
