package com.fdi.banking.controller;

import com.fdi.banking.dto.*;
import com.fdi.banking.model.*;
import com.fdi.banking.model.Enums.*;
import com.fdi.banking.service.NegotiationService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/negotiations")
public class NegotiationController {
    private final NegotiationService s;

    public NegotiationController(NegotiationService s) {
        this.s = s;
    }

    @PreAuthorize("@authz.canAccessCustomer(#r.customerId())")
    @PostMapping
    public NegotiationRequest create(@Valid @RequestBody Requests.NegotiationCreateRequest r) {
        return s.create(r);
    }

    @PreAuthorize("@authz.canAccessCustomer(#customerId)")
    @GetMapping("/my-requests")
    public List<NegotiationRequest> mine(@RequestParam String customerId) {
        return s.mine(customerId);
    }

    @PreAuthorize("@authz.canAccessNegotiation(#id)")
    @GetMapping("/{id}")
    public Responses.NegotiationCase get(@PathVariable String id) {
        return s.getCase(id);
    }

    @PreAuthorize("@authz.canAccessNegotiation(#id)")
    @GetMapping("/{id}/messages")
    public List<NegotiationMessage> messages(@PathVariable String id) {
        return s.getCase(id).messages();
    }

    @PreAuthorize("@authz.canAccessNegotiation(#id)")
    @PostMapping("/{id}/messages")
    public NegotiationMessage message(@PathVariable String id, @Valid @RequestBody Requests.MessageRequest r) {
        return s.sendMessage(id, r);
    }

    @PreAuthorize("@authz.canAccessCustomer(#customerId) and @authz.canAccessNegotiation(#id)")
    @PostMapping("/{id}/modification")
    public NegotiationRequest modification(
            @PathVariable String id,
            @Valid @RequestBody Requests.ModificationRequest r,
            @RequestParam String customerId) {
        return s.requestModification(id, r, customerId);
    }

    @PreAuthorize("@authz.canAccessNegotiation(#id)")
    @GetMapping("/{id}/proposals")
    public List<RepaymentProposal> proposals(@PathVariable String id) {
        return s.getCase(id).proposals();
    }

    @PreAuthorize("@authz.canAccessCustomer(#customerId) and @authz.canAccessNegotiation(#id)")
    @PostMapping("/{id}/proposals/{version}/accept")
    public RepaymentProposal accept(
            @PathVariable String id,
            @PathVariable int version,
            @RequestParam String customerId) {
        return s.accept(id, version, customerId);
    }
}
