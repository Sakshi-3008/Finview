package com.fdi.banking.controller;

import com.fdi.banking.dto.Responses.FinancialProfileResponse;
import com.fdi.banking.service.DigitalTwinService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/financial-profiles")
public class FinancialProfileController {
    private final DigitalTwinService s;

    public FinancialProfileController(DigitalTwinService s) {
        this.s = s;
    }

    @PreAuthorize("@authz.canAccessCustomer(#customerId)")
    @GetMapping("/{customerId}")
    public FinancialProfileResponse get(@PathVariable String customerId) {
        return s.profile(customerId);
    }
}
