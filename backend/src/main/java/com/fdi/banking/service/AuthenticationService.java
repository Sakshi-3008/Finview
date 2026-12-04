package com.fdi.banking.service;

import com.fdi.banking.dto.Requests;
import com.fdi.banking.dto.Responses;
import com.fdi.banking.model.Customer;
import com.fdi.banking.model.Enums;
import com.fdi.banking.model.FinancialProfile;
import com.fdi.banking.model.Loan;
import com.fdi.banking.model.User;
import com.fdi.banking.repository.CustomerRepository;
import com.fdi.banking.repository.FinancialProfileRepository;
import com.fdi.banking.repository.LoanRepository;
import com.fdi.banking.repository.UserRepository;
import com.fdi.banking.security.JwtTokenProvider;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthenticationService {
    private final UserRepository users;
    private final CustomerRepository customers;
    private final FinancialProfileRepository profiles;
    private final LoanRepository loans;
    private final JwtTokenProvider tokenProvider;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthenticationService(
            UserRepository u,
            CustomerRepository c,
            FinancialProfileRepository p,
            LoanRepository l,
            JwtTokenProvider tokenProvider) {
        this.users = u;
        this.customers = c;
        this.profiles = p;
        this.loans = l;
        this.tokenProvider = tokenProvider;
    }

    public Responses.LoginResponse login(Requests.LoginRequest r) {
        if (r.userId() == null || r.userId().isBlank() || r.password() == null || r.role() == null) {
            throw new AuthException("Invalid user ID, role, or password");
        }

        String userId = r.userId().trim();
        User u = users.findById(userId)
                .orElseThrow(() -> new AuthException("Invalid user ID, role, or password"));

        if (!u.isActive()) {
            throw new AuthException("Account is disabled. Please contact administrator.");
        }

        if (u.getRole() != r.role()) {
            throw new AuthException("Invalid role for user");
        }

        if (!encoder.matches(r.password(), u.getPasswordHash())) {
            throw new AuthException("Invalid user ID, role, or password");
        }

        String token = tokenProvider.generateToken(
                u.getUserId(),
                u.getRole().name(),
                u.getCustomerId(),
                u.getDisplayName());

        return new Responses.LoginResponse(
                token,
                u.getUserId(),
                u.getRole().name(),
                u.getDisplayName(),
                u.getCustomerId());
    }

    @Transactional
    public User create(String id, String raw, Enums.Role role, String name, String customerId) {
        var existing = users.findById(id).orElse(null);
        if (existing != null) {
            return existing;
        }
        Instant now = Instant.now();
        return users.save(User.builder()
                .userId(id)
                .passwordHash(encoder.encode(raw))
                .role(role)
                .displayName(name)
                .customerId(customerId)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build());
    }

    @Transactional
    public Responses.LoginResponse registerCustomer(Requests.RegisterCustomerRequest r) {
        String customerId = r.customerId() != null ? r.customerId().trim().toUpperCase() : "";
        if (customerId.isEmpty()) {
            throw new RegistrationException("Customer ID is required");
        }

        if (!r.password().equals(r.confirmPassword())) {
            throw new RegistrationException("Passwords do not match");
        }

        if (users.existsById(customerId)) {
            throw new DuplicateResourceException("An account with Customer ID '" + customerId + "' already exists");
        }

        if (customers.existsById(customerId)) {
            throw new DuplicateResourceException("A customer record with ID '" + customerId + "' already exists");
        }

        String email = r.email().trim();
        if (customers.existsByEmail(email)) {
            throw new DuplicateResourceException("An account with email '" + email + "' already exists");
        }

        Instant now = Instant.now();

        String bankId = com.finview.platform.security.BankContext.resolveBankIdOrDefault("BANK-A");

        Customer customer = Customer.builder()
                .id(customerId)
                .bankId(bankId)
                .name(r.fullName().trim())
                .contact(r.contact().trim())
                .email(email)
                .status("ACTIVE")
                .build();
        customers.save(customer);

        profiles.save(FinancialProfile.builder()
                .id("PROFILE-" + customerId)
                .bankId(bankId)
                .customerId(customerId)
                .monthlyIncome(0)
                .monthlyExpenses(0)
                .otherObligations(0)
                .savings(0)
                .emergencyReserve(0)
                .otherIncome(0)
                .build());

        loans.save(Loan.builder()
                .id("LOAN-" + customerId)
                .bankId(bankId)
                .customerId(customerId)
                .loanAccount("NO-LOAN-" + customerId)
                .outstanding(0)
                .emi(0)
                .interestRate(0)
                .remainingTenure(1)
                .productType("Not Assigned")
                .status("NO_ACTIVE_LOAN")
                .build());

        User account = User.builder()
                .userId(customerId)
                .passwordHash(encoder.encode(r.password()))
                .role(Enums.Role.CUSTOMER)
                .displayName(customer.getName())
                .customerId(customerId)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
        users.save(account);

        String token = tokenProvider.generateToken(
                account.getUserId(),
                account.getRole().name(),
                account.getCustomerId(),
                account.getDisplayName());

        return new Responses.LoginResponse(
                token,
                account.getUserId(),
                account.getRole().name(),
                account.getDisplayName(),
                account.getCustomerId());
    }

    @Transactional
    public Responses.LoginResponse registerCreditManager(Requests.RegisterManagerRequest r) {
        String managerId = r.managerId() != null ? r.managerId().trim().toUpperCase() : "";
        if (managerId.isEmpty()) {
            throw new RegistrationException("Manager ID is required");
        }

        if (!r.password().equals(r.confirmPassword())) {
            throw new RegistrationException("Passwords do not match");
        }

        if (users.existsById(managerId)) {
            throw new DuplicateResourceException("An account with Manager ID '" + managerId + "' already exists");
        }

        Instant now = Instant.now();

        User account = User.builder()
                .userId(managerId)
                .passwordHash(encoder.encode(r.password()))
                .role(Enums.Role.CREDIT_MANAGER)
                .displayName(r.fullName().trim())
                .customerId(null)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
        users.save(account);

        String managerToken = tokenProvider.generateToken(
                account.getUserId(),
                account.getRole().name(),
                account.getCustomerId(),
                account.getDisplayName());

        return new Responses.LoginResponse(
                managerToken,
                account.getUserId(),
                account.getRole().name(),
                account.getDisplayName(),
                account.getCustomerId());
    }
}
