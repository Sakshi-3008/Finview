package com.finview.platform.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Objects;

public final class BankContext {

    public static final String DEFAULT_BANK_ID = "BANK-A";
    public static final String SYSTEM_BANK_ID = "SYSTEM";

    private BankContext() {
    }

    public static FinviewPrincipal getCurrentPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof FinviewPrincipal principal) {
            return principal;
        }
        return null;
    }

    public static FinviewPrincipal requirePrincipal() {
        FinviewPrincipal principal = getCurrentPrincipal();
        if (principal == null) {
            throw new AccessDeniedException("Authentication required.");
        }
        return principal;
    }

    public static String requireBankIdForConfidentialAccess() {
        FinviewPrincipal principal = requirePrincipal();
        if (principal.isAdmin()) {
            throw new AccessDeniedException("Administrators cannot access confidential bank-specific financial data.");
        }
        if (principal.getBankId() == null || principal.getBankId().isBlank()) {
            throw new AccessDeniedException("Authenticated user is not associated with any bank.");
        }
        return principal.getBankId();
    }

    public static String resolveBankIdOrDefault(String fallbackBankId) {
        FinviewPrincipal principal = getCurrentPrincipal();
        if (principal != null && principal.getBankId() != null && !principal.getBankId().isBlank()) {
            if (principal.isAdmin()) {
                throw new AccessDeniedException("Administrators cannot access bank-specific confidential operations.");
            }
            return principal.getBankId();
        }
        return fallbackBankId != null ? fallbackBankId : DEFAULT_BANK_ID;
    }

    public static void assertResourceBelongsToCurrentBank(String resourceBankId, String resourceLabel) {
        FinviewPrincipal principal = getCurrentPrincipal();
        if (principal == null) {
            return; // unit test or internal system call without HTTP SecurityContext
        }
        if (principal.isAdmin()) {
            throw new AccessDeniedException("Administrators cannot access confidential bank-specific " + resourceLabel + ".");
        }
        String effectiveResourceBank = (resourceBankId == null || resourceBankId.isBlank())
                ? DEFAULT_BANK_ID
                : resourceBankId;
        if (!Objects.equals(principal.getBankId(), effectiveResourceBank)) {
            throw new AccessDeniedException("Cross-bank access denied for " + resourceLabel + ".");
        }
    }

    public static boolean matchesCurrentBank(String resourceBankId) {
        FinviewPrincipal principal = getCurrentPrincipal();
        if (principal == null) {
            return true;
        }
        if (principal.isAdmin()) {
            return false;
        }
        String effectiveResourceBank = (resourceBankId == null || resourceBankId.isBlank())
                ? DEFAULT_BANK_ID
                : resourceBankId;
        return Objects.equals(principal.getBankId(), effectiveResourceBank);
    }
}

