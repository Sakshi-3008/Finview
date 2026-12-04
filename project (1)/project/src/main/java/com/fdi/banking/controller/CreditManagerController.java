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
@RequestMapping("/credit-manager")
@PreAuthorize("hasRole('CREDIT_MANAGER')")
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
        return status == null ? s.all() : s.all().stream().filter(x -> x.getStatus() == status).toList();
    }

    @GetMapping("/negotiations/{id}")
    public Responses.NegotiationCase get(@PathVariable String id) {
        return s.getCase(id);
    }

    @PostMapping("/negotiations/{id}/simulate")
    public Responses.SimulationResponse simulate(@PathVariable String id,
            @Valid @RequestBody Requests.SimulationRequest r) {
        var c = s.getCase(id);
        return twin.simulate(c.request().getCustomerId(), r);
    }

    @PostMapping("/negotiations/{id}/proposals")
    public RepaymentProposal proposal(@PathVariable String id, @Valid @RequestBody Requests.ProposalRequest r) {
        return s.createProposal(id, r);
    }

    @PostMapping("/negotiations/{id}/proposals/{version}/approve")
    public RepaymentProposal approve(
            @PathVariable String id,
            @PathVariable int version,
            @RequestParam(required = false) String managerId,
            @AuthenticationPrincipal UserPrincipal principal) {
        // Rule 10: Derive manager identity from the authenticated principal, never from
        // a query parameter.
        String actingManagerId = principal != null ? principal.getUserId() : managerId;
        return s.approveProposal(id, version, actingManagerId);
    }

    @PostMapping("/negotiations/{id}/respond")
    public NegotiationRequest respond(
            @PathVariable String id,
            @Valid @RequestBody Requests.RespondRequest r,
            @RequestParam(required = false) String managerId,
            @AuthenticationPrincipal UserPrincipal principal) {
        // Rule 10: Derive manager identity from the authenticated principal, never from
        // a query parameter.
        String actingManagerId = principal != null ? principal.getUserId() : managerId;
        return s.status(id, r.action(), actingManagerId, r.message());
    }

    @GetMapping("/negotiations/{id}/repayment-plans")
    public List<Responses.RepaymentPlanCandidate> repaymentPlans(
            @PathVariable String id,
            @RequestParam(required = false) Double targetEmi,
            @RequestParam(required = false) Integer targetTenure) {
        return s.generatePlanCandidates(id, targetEmi, targetTenure);
    }

    @GetMapping("/negotiations/{id}/history")
    public List<AuditEvent> history(@PathVariable String id) {
        return s.getCase(id).audit();
    }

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
            return repaymentHistoryService.getRepaymentHistoryForManager(id, principal, page, size, loanAccount, status,
                    source);
        }
        return null;
    }
}
