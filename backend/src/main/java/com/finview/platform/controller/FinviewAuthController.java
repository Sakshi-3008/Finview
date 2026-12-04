package com.finview.platform.controller;

import com.finview.platform.model.BankDocument;
import com.finview.platform.security.FinviewPrincipal;
import com.finview.platform.service.FinviewAuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class FinviewAuthController {

    private static final Logger log = LoggerFactory.getLogger(FinviewAuthController.class);

    private final FinviewAuthService authService;

    public FinviewAuthController(FinviewAuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/banks")
    public List<BankDocument> listBanks() {
        return authService.listBanks();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody FinviewAuthService.LoginRequest request) {
        log.info("FinView login request received for email='{}', role='{}', bankId='{}'", request.email(),
                request.role(), request.bankId());
        try {
            var response = authService.login(request);
            log.info("FinView login successful for email='{}', assignedRole='{}', bank='{}'", request.email(),
                    response.role(), response.bankId());
            return ResponseEntity.ok(response);
        } catch (BadCredentialsException ex) {
            log.warn("FinView login bad credentials for email='{}': {}", request.email(), ex.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized", "message", ex.getMessage()));
        } catch (AccessDeniedException ex) {
            log.warn("FinView login access denied for email='{}': {}", request.email(), ex.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Forbidden", "message", ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            log.warn("FinView login bad request for email='{}': {}", request.email(), ex.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Bad Request", "message", ex.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody FinviewAuthService.RegisterRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Forbidden", "message", ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Bad Request", "message", ex.getMessage()));
        }
    }

    // ══════════════════ 2FA OTP ENDPOINTS ══════════════════

    @PostMapping("/otp/send")
    public ResponseEntity<?> sendOtp(@RequestBody FinviewAuthService.SendOtpRequest request) {
        try {
            var result = authService.sendOtp(request);
            return ResponseEntity.ok(result);
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized", "message", ex.getMessage()));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Forbidden", "message", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Bad Request", "message", ex.getMessage()));
        }
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<?> verifyOtp(@RequestBody FinviewAuthService.VerifyOtpRequest request) {
        try {
            var response = authService.verifyOtp(request);
            return ResponseEntity.ok(response);
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized", "message", ex.getMessage()));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Forbidden", "message", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Bad Request", "message", ex.getMessage()));
        }
    }

    // ══════════════════ 2FA BIOMETRIC FACE ID ENDPOINTS ══════════════════

    @GetMapping("/face/status")
    public ResponseEntity<?> getFaceStatus(@RequestParam String email) {
        try {
            return ResponseEntity.ok(authService.getFaceStatus(email));
        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Bad Request", "message", ex.getMessage()));
        }
    }

    @PostMapping("/face/register")
    public ResponseEntity<?> registerFace(@RequestBody FinviewAuthService.RegisterFaceRequest request) {
        try {
            return ResponseEntity.ok(authService.registerFace(request));
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized", "message", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Bad Request", "message", ex.getMessage()));
        }
    }

    @PostMapping("/face/verify")
    public ResponseEntity<?> verifyFace(@RequestBody FinviewAuthService.VerifyFaceRequest request) {
        try {
            var response = authService.verifyFace(request);
            return ResponseEntity.ok(response);
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized", "message", ex.getMessage()));
        } catch (AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Forbidden", "message", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Bad Request", "message", ex.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal FinviewPrincipal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized", "message", "No active session"));
        }
        return ResponseEntity.ok(Map.of(
                "userId", principal.getUserId(),
                "email", principal.getEmail(),
                "displayName", principal.getDisplayName(),
                "role", principal.getRole().name(),
                "roleLabel", principal.getRole().getLabel(),
                "bankId", principal.getBankId() != null ? principal.getBankId() : "",
                "bankName", principal.getBankName() != null ? principal.getBankName() : "",
                "linkedCustomerId", principal.getLinkedCustomerId() != null ? principal.getLinkedCustomerId() : ""));
    }
}
