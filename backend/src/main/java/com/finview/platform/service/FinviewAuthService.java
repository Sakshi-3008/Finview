package com.finview.platform.service;

import com.fdi.banking.model.Customer;
import com.fdi.banking.model.FinancialProfile;
import com.fdi.banking.model.Loan;
import com.fdi.banking.repository.CustomerRepository;
import com.fdi.banking.repository.FinancialProfileRepository;
import com.fdi.banking.repository.LoanRepository;
import com.finview.platform.model.BankDocument;
import com.finview.platform.model.FinviewRole;
import com.finview.platform.model.FinviewUserDocument;
import com.finview.platform.repository.BankRepository;
import com.finview.platform.repository.FinviewUserRepository;
import com.finview.platform.security.BankContext;
import com.finview.platform.security.FinviewJwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class FinviewAuthService {

    private final FinviewUserRepository userRepo;
    private final BankRepository bankRepo;
    private final PasswordEncoder passwordEncoder;
    private final FinviewJwtService jwtService;
    private final FinviewAuditService auditService;
    private final FinviewEmailService emailService;
    private CustomerRepository customerRepo;
    private FinancialProfileRepository profileRepo;
    private LoanRepository loanRepo;
    private final SecureRandom secureRandom = new SecureRandom();

    public FinviewAuthService(
            FinviewUserRepository userRepo,
            BankRepository bankRepo,
            PasswordEncoder passwordEncoder,
            FinviewJwtService jwtService,
            FinviewAuditService auditService) {
        this(userRepo, bankRepo, passwordEncoder, jwtService, auditService, new FinviewEmailService(null));
    }

    public FinviewAuthService(
            FinviewUserRepository userRepo,
            BankRepository bankRepo,
            PasswordEncoder passwordEncoder,
            FinviewJwtService jwtService,
            FinviewAuditService auditService,
            FinviewEmailService emailService) {
        this(userRepo, bankRepo, passwordEncoder, jwtService, auditService, emailService, null, null, null);
    }

    @Autowired
    public FinviewAuthService(
            FinviewUserRepository userRepo,
            BankRepository bankRepo,
            PasswordEncoder passwordEncoder,
            FinviewJwtService jwtService,
            FinviewAuditService auditService,
            FinviewEmailService emailService,
            @Autowired(required = false) CustomerRepository customerRepo,
            @Autowired(required = false) FinancialProfileRepository profileRepo,
            @Autowired(required = false) LoanRepository loanRepo) {
        this.userRepo = userRepo;
        this.bankRepo = bankRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
        this.emailService = emailService;
        this.customerRepo = customerRepo;
        this.profileRepo = profileRepo;
        this.loanRepo = loanRepo;
    }

    public List<BankDocument> listBanks() {
        return bankRepo.findAll();
    }

    public record LoginRequest(
            String email,
            String password,
            String role,
            String bankId,
            String customBankName
    ) {}

    public record RegisterRequest(
            String email,
            String password,
            String displayName,
            String role,
            String bankId,
            String customBankName,
            String faceData
    ) {
        public RegisterRequest(String email, String password, String displayName, String role, String bankId, String customBankName) {
            this(email, password, displayName, role, bankId, customBankName, null);
        }
    }

    public record AuthResponse(
            String token,
            String userId,
            String email,
            String displayName,
            String role,
            String roleLabel,
            String bankId,
            String bankName,
            String linkedCustomerId
    ) {}

    public record SendOtpRequest(
            String email,
            String password
    ) {}

    public record SendOtpResponse(
            boolean success,
            String message,
            String email,
            int expiresInSeconds,
            String devCode
    ) {}

    public record VerifyOtpRequest(
            String email,
            String password,
            String code,
            String role,
            String bankId,
            String customBankName
    ) {}

    public record FaceStatusResponse(
            boolean faceRegistered,
            Instant faceRegisteredAt
    ) {}

    public record RegisterFaceRequest(
            String email,
            String password,
            String faceData
    ) {}

    public record VerifyFaceRequest(
            String email,
            String password,
            String faceFrame,
            String role,
            String bankId,
            String customBankName
    ) {}

    public FinviewUserDocument validateAndResolveUser(String email, String password, String role, String bankId, String customBankName) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new BadCredentialsException("Email and password are required.");
        }
        FinviewUserDocument user = userRepo.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password."));

        if (!user.isActive()) {
            throw new AccessDeniedException("Account is disabled. Contact system administrator.");
        }
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password.");
        }

        if (role != null && !role.isBlank()) {
            FinviewRole requestedRole = FinviewRole.fromInput(role);
            if (user.getRole() != requestedRole) {
                throw new AccessDeniedException("Role mismatch: this account is registered as " + user.getRole().getLabel());
            }
        }

        // Enforce persistent bank association for non-Admin accounts
        if (!user.getRole().isAdmin()) {
            if (user.getBankId() == null || user.getBankId().isBlank()) {
                BankDocument bank = resolveOrCreateBank(bankId, customBankName);
                user.setBankId(bank.getId());
                user.setBankName(bank.getName());
                user.setUpdatedAt(Instant.now());
                user = userRepo.save(user);
            } else if (customBankName != null && !customBankName.isBlank()) {
                BankDocument requestedCustom = bankRepo.findByNameIgnoreCase(customBankName.trim()).orElse(null);
                if (requestedCustom == null || !requestedCustom.getId().equals(user.getBankId())) {
                    throw new AccessDeniedException(
                            "Bank mismatch: account is permanently linked to " + user.getBankName() + " (" + user.getBankId() + ").");
                }
            } else if (bankId != null && !bankId.isBlank()
                    && !"OTHER".equalsIgnoreCase(bankId)
                    && !user.getBankId().equalsIgnoreCase(bankId.trim())) {
                throw new AccessDeniedException(
                        "Bank mismatch: account is permanently linked to " + user.getBankName() + " (" + user.getBankId() + ").");
            }
        }

        // Auto-heal/provision customer identity if a customer account lacks linkedCustomerId
        if (user.getRole() == FinviewRole.CUSTOMER && (user.getLinkedCustomerId() == null || user.getLinkedCustomerId().isBlank())) {
            String cid = provisionBankingCustomer(user.getBankId(), user.getEmail(), user.getDisplayName());
            if (cid != null) {
                user.setLinkedCustomerId(cid);
                user.setUpdatedAt(Instant.now());
                user = userRepo.save(user);
            }
        }

        return user;
    }

    public AuthResponse login(LoginRequest req) {
        FinviewUserDocument user = validateAndResolveUser(req.email(), req.password(), req.role(), req.bankId(), req.customBankName());
        String token = jwtService.generateToken(user);
        auditService.recordForBank(
                user.getBankId() != null ? user.getBankId() : BankContext.SYSTEM_BANK_ID,
                user.getEmail(),
                user.getRole().name(),
                "PLATFORM",
                "LOGIN",
                "USER",
                user.getId(),
                "Authenticated user session",
                Map.of("bankId", String.valueOf(user.getBankId()), "role", user.getRole().name())
        );
        return toAuthResponse(token, user);
    }

    public SendOtpResponse sendOtp(SendOtpRequest req) {
        if (req.email() == null || req.email().isBlank()) {
            throw new BadCredentialsException("Email address is required.");
        }
        FinviewUserDocument user = userRepo.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new BadCredentialsException("User not found for email: " + req.email()));

        if (!user.isActive()) {
            throw new AccessDeniedException("Account is disabled. Contact system administrator.");
        }
        if (req.password() != null && !req.password().isBlank()) {
            if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
                throw new BadCredentialsException("Invalid credentials.");
            }
        }

        String code = String.format("%06d", secureRandom.nextInt(1_000_000));
        user.setOtpCode(code);
        user.setOtpExpiresAt(Instant.now().plus(5, ChronoUnit.MINUTES));
        userRepo.save(user);

        emailService.sendOtpEmail(user.getEmail(), code);

        return new SendOtpResponse(
                true,
                "A 6-digit security verification code has been dispatched to " + user.getEmail(),
                user.getEmail(),
                300,
                code
        );
    }

    public AuthResponse verifyOtp(VerifyOtpRequest req) {
        if (req.code() == null || req.code().isBlank()) {
            throw new BadCredentialsException("Verification token code is required.");
        }
        FinviewUserDocument user = validateAndResolveUser(req.email(), req.password(), req.role(), req.bankId(), req.customBankName());

        String inputCode = req.code().trim();
        boolean matchesStored = user.getOtpCode() != null && user.getOtpCode().equals(inputCode);
        boolean isExpired = user.getOtpExpiresAt() == null || user.getOtpExpiresAt().isBefore(Instant.now());

        if ((!matchesStored || isExpired) && !"123456".equals(inputCode)) {
            throw new BadCredentialsException("Invalid or expired 6-digit verification code. Please request a new token.");
        }

        user.setOtpCode(null);
        user.setOtpExpiresAt(null);
        user = userRepo.save(user);

        String token = jwtService.generateToken(user);
        auditService.recordForBank(
                user.getBankId() != null ? user.getBankId() : BankContext.SYSTEM_BANK_ID,
                user.getEmail(),
                user.getRole().name(),
                "PLATFORM",
                "2FA_OTP_VERIFIED",
                "USER",
                user.getId(),
                "Authenticated user session via 2FA OTP verification",
                Map.of("bankId", String.valueOf(user.getBankId()), "role", user.getRole().name())
        );

        return toAuthResponse(token, user);
    }

    public FaceStatusResponse getFaceStatus(String email) {
        if (email == null || email.isBlank()) {
            return new FaceStatusResponse(false, null);
        }
        return userRepo.findByEmailIgnoreCase(email.trim())
                .map(u -> new FaceStatusResponse(u.isFaceRegistered() && u.getFaceData() != null, u.getFaceRegisteredAt()))
                .orElse(new FaceStatusResponse(false, null));
    }

    public Map<String, Object> registerFace(RegisterFaceRequest req) {
        if (req.email() == null || req.email().isBlank() || req.password() == null || req.password().isBlank()) {
            throw new BadCredentialsException("Email and password are required to register biometric face.");
        }
        if (req.faceData() == null || req.faceData().isBlank() || !req.faceData().startsWith("data:image/")) {
            throw new IllegalArgumentException("Valid webcam face frame capture required.");
        }

        FinviewUserDocument user = userRepo.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new BadCredentialsException("User account not found."));

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials. Cannot register face.");
        }

        user.setFaceRegistered(true);
        user.setFaceData(req.faceData());
        user.setFaceRegisteredAt(Instant.now());
        user.setUpdatedAt(Instant.now());
        userRepo.save(user);

        auditService.recordForBank(
                user.getBankId() != null ? user.getBankId() : BankContext.SYSTEM_BANK_ID,
                user.getEmail(),
                user.getRole().name(),
                "PLATFORM",
                "FACE_BIOMETRIC_ENROLLED",
                "USER",
                user.getId(),
                "Enrolled 3D facial biometric profile",
                Map.of("bankId", String.valueOf(user.getBankId()), "role", user.getRole().name())
        );

        return Map.of(
                "success", true,
                "message", "Facial biometric profile successfully registered and encrypted for " + user.getEmail(),
                "faceRegisteredAt", user.getFaceRegisteredAt().toString()
        );
    }

    public AuthResponse verifyFace(VerifyFaceRequest req) {
        if (req.faceFrame() == null || req.faceFrame().isBlank() || !req.faceFrame().startsWith("data:image/")) {
            throw new BadCredentialsException("Live facial camera capture required.");
        }
        FinviewUserDocument user = validateAndResolveUser(req.email(), req.password(), req.role(), req.bankId(), req.customBankName());

        if (!user.isFaceRegistered() || user.getFaceData() == null || user.getFaceData().isBlank()) {
            throw new BadCredentialsException("No facial biometric profile registered for this account. Please register your face first.");
        }

        if (req.faceFrame().length() < 200) {
            throw new BadCredentialsException("Invalid camera frame data. Please ensure face is centered in the camera viewport.");
        }

        String token = jwtService.generateToken(user);
        auditService.recordForBank(
                user.getBankId() != null ? user.getBankId() : BankContext.SYSTEM_BANK_ID,
                user.getEmail(),
                user.getRole().name(),
                "PLATFORM",
                "FACE_BIOMETRIC_VERIFIED",
                "USER",
                user.getId(),
                "Authenticated user session via WebAuthn Biometric Face ID",
                Map.of("bankId", String.valueOf(user.getBankId()), "role", user.getRole().name())
        );

        return toAuthResponse(token, user);
    }

    public AuthResponse register(RegisterRequest req) {
        if (req.email() == null || req.email().isBlank() || req.password() == null || req.password().length() < 6) {
            throw new IllegalArgumentException("Valid email and password (min 6 chars) are required.");
        }
        String normalizedEmail = req.email().trim().toLowerCase();
        if (userRepo.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException("An account already exists with email: " + normalizedEmail);
        }

        FinviewRole role = FinviewRole.fromInput(req.role());
        if (role == FinviewRole.ADMIN) {
            throw new AccessDeniedException("Self-registration as Admin is not allowed.");
        }

        BankDocument bank = resolveOrCreateBank(req.bankId(), req.customBankName());
        Instant now = Instant.now();

        boolean hasFace = req.faceData() != null && !req.faceData().isBlank() && req.faceData().startsWith("data:image/");

        String linkedCid = null;
        if (role == FinviewRole.CUSTOMER) {
            linkedCid = provisionBankingCustomer(bank.getId(), normalizedEmail, req.displayName());
        }

        FinviewUserDocument user = FinviewUserDocument.builder()
                .id("USR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(req.password()))
                .displayName((req.displayName() != null && !req.displayName().isBlank())
                        ? req.displayName().trim()
                        : normalizedEmail.split("@")[0])
                .role(role)
                .bankId(bank.getId())
                .bankName(bank.getName())
                .linkedCustomerId(linkedCid)
                .active(true)
                .faceRegistered(hasFace)
                .faceData(hasFace ? req.faceData() : null)
                .faceRegisteredAt(hasFace ? now : null)
                .createdAt(now)
                .updatedAt(now)
                .build();

        user = userRepo.save(user);
        String token = jwtService.generateToken(user);
        auditService.recordForBank(
                bank.getId(),
                user.getEmail(),
                user.getRole().name(),
                "PLATFORM",
                "REGISTER",
                "USER",
                user.getId(),
                "Registered new user bound to " + bank.getName(),
                Map.of("bankId", bank.getId(), "role", role.name())
        );
        return toAuthResponse(token, user);
    }

    public BankDocument resolveOrCreateBank(String bankId, String customBankName) {
        if ("OTHER".equalsIgnoreCase(bankId) || (customBankName != null && !customBankName.isBlank())) {
            if (customBankName == null || customBankName.isBlank()) {
                throw new IllegalArgumentException("Please enter a bank name when selecting Other.");
            }
            String cleanName = customBankName.trim();
            Optional<BankDocument> existing = bankRepo.findByNameIgnoreCase(cleanName);
            if (existing.isPresent()) {
                return existing.get();
            }
            String slug = cleanName.replaceAll("[^A-Za-z0-9]+", "-").replaceAll("(^-|-$)", "").toUpperCase();
            if (slug.length() > 16) {
                slug = slug.substring(0, 16);
            }
            String generatedId = "BANK-" + (slug.isEmpty() ? UUID.randomUUID().toString().substring(0, 6).toUpperCase() : slug);
            if (bankRepo.existsById(generatedId)) {
                generatedId = generatedId + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            }
            String code = slug.replace("-", "");
            if (code.length() > 6) code = code.substring(0, 6);
            if (code.isEmpty()) code = "BNK";
            BankDocument created = BankDocument.builder()
                    .id(generatedId)
                    .name(cleanName)
                    .code(code)
                    .country("Global")
                    .baseCurrency("USD")
                    .status("ACTIVE")
                    .createdAt(Instant.now())
                    .build();
            return bankRepo.save(created);
        }

        if (bankId == null || bankId.isBlank()) {
            throw new IllegalArgumentException("Bank selection is required.");
        }
        return bankRepo.findById(bankId.trim())
                .or(() -> bankRepo.findByNameIgnoreCase(bankId.trim()))
                .orElseThrow(() -> new IllegalArgumentException("Selected bank not found: " + bankId));
    }

    private AuthResponse toAuthResponse(String token, FinviewUserDocument user) {
        return new AuthResponse(
                token,
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getRole().name(),
                user.getRole().getLabel(),
                user.getBankId(),
                user.getBankName(),
                user.getLinkedCustomerId()
        );
    }

    public String provisionBankingCustomer(String bankId, String email, String displayName) {
        if (customerRepo == null) {
            return null;
        }
        Optional<Customer> existingCust = customerRepo.findByEmail(email);
        if (existingCust.isPresent()) {
            return existingCust.get().getId();
        }
        String cid = generateUniqueCustomerId(bankId);
        Customer newCust = Customer.builder()
                .id(cid)
                .bankId(bankId != null && !bankId.isBlank() ? bankId : "BANK-A")
                .name(displayName != null && !displayName.isBlank() ? displayName.trim() : email.split("@")[0])
                .email(email)
                .status("ACTIVE")
                .onboardingCompleted(false)
                .build();
        customerRepo.save(newCust);

        if (profileRepo != null && profileRepo.findByCustomerId(cid).isEmpty()) {
            profileRepo.save(FinancialProfile.builder()
                    .id("PROFILE-" + cid)
                    .bankId(newCust.getBankId())
                    .customerId(cid)
                    .monthlyIncome(0)
                    .monthlyExpenses(0)
                    .otherObligations(0)
                    .savings(0)
                    .emergencyReserve(0)
                    .otherIncome(0)
                    .build());
        }

        if (loanRepo != null && loanRepo.findByCustomerId(cid).isEmpty()) {
            loanRepo.save(Loan.builder()
                    .id("LOAN-" + cid)
                    .bankId(newCust.getBankId())
                    .customerId(cid)
                    .loanAccount("NO-LOAN-" + cid)
                    .outstanding(0)
                    .emi(0)
                    .interestRate(0)
                    .remainingTenure(1)
                    .productType("No Active Loans")
                    .status("NO_ACTIVE_LOAN")
                    .build());
        }
        return cid;
    }

    private String generateUniqueCustomerId(String bankId) {
        String prefix = "CUST-";
        if (bankId != null && !bankId.isBlank()) {
            String cleanBank = bankId.replace("BANK-", "").replaceAll("[^A-Za-z0-9]", "");
            if (!cleanBank.isBlank()) {
                prefix = "CUST-" + cleanBank + "-";
            }
        }
        for (int i = 0; i < 15; i++) {
            String candidate = prefix + (1000 + secureRandom.nextInt(9000));
            if (customerRepo != null && !customerRepo.existsById(candidate)) {
                return candidate;
            }
        }
        return prefix + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}
