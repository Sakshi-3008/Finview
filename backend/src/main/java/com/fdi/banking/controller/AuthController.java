package com.fdi.banking.controller;

import com.fdi.banking.dto.Requests;
import com.fdi.banking.dto.Responses;
import com.fdi.banking.service.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/digital-twin/auth")
public class AuthController {
    private final AuthenticationService auth;

    public AuthController(AuthenticationService a) {
        this.auth = a;
    }

    @PostMapping("/login")
    public Responses.LoginResponse login(@Valid @RequestBody Requests.LoginRequest r) {
        return auth.login(r);
    }

    @PostMapping({"/register", "/register/customer"})
    public Responses.LoginResponse registerCustomer(@Valid @RequestBody Requests.RegisterCustomerRequest r) {
        return auth.registerCustomer(r);
    }
}
