package com.fdi.banking.controller;

import com.fdi.banking.dto.*;
import com.fdi.banking.dto.Responses.*;
import com.fdi.banking.model.*;
import com.fdi.banking.service.DigitalTwinService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/digital-twins")
public class DigitalTwinController {
    private final DigitalTwinService s;

    public DigitalTwinController(DigitalTwinService s) {
        this.s = s;
    }

    @PreAuthorize("@authz.canAccessCustomer(#customerId)")
    @GetMapping("/{customerId}")
    public FinancialTwin get(@PathVariable String customerId) {
        return s.get(customerId);
    }

    @PreAuthorize("@authz.canAccessCustomer(#customerId)")
    @GetMapping("/{customerId}/history")
    public List<FinancialTwin> history(@PathVariable String customerId) {
        return s.history(customerId);
    }

    @PreAuthorize("@authz.canAccessCustomer(#customerId)")
    @PostMapping("/{customerId}/simulate")
    public SimulationResponse simulate(@PathVariable String customerId,
            @Valid @RequestBody Requests.SimulationRequest r) {
        return s.simulate(customerId, r);
    }

    @PreAuthorize("@authz.canAccessCustomer(#customerId)")
    @GetMapping("/{customerId}/simulations")
    public List<Simulation> simulations(@PathVariable String customerId) {
        return s.simulations(customerId);
    }

    @PreAuthorize("@authz.canAccessCustomer(#customerId)")
    @DeleteMapping("/{customerId}/simulations/{simulationId}")
    public void deleteSimulation(@PathVariable String customerId, @PathVariable String simulationId) {
        s.deleteSimulation(customerId, simulationId);
    }
}
