package com.finview.platform.security;

import com.finview.platform.model.FinviewRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.security.Principal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinviewPrincipal implements Principal {
    private String userId;
    private String email;
    private String displayName;
    private FinviewRole role;
    private String bankId;
    private String bankName;
    private String linkedCustomerId;

    @Override
    public String getName() {
        return email != null ? email : (userId != null ? userId : "user");
    }

    public boolean isAdmin() {
        return role == FinviewRole.ADMIN;
    }

    public boolean isAuditor() {
        return role == FinviewRole.AUDITOR;
    }

    public boolean isManager() {
        return role == FinviewRole.MANAGER;
    }

    public boolean isCustomer() {
        return role == FinviewRole.CUSTOMER;
    }
}

