package com.fdi.banking.security;

import com.fdi.banking.model.Enums.Role;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

@Getter
public class UserPrincipal implements UserDetails {
    private final String userId;
    private final String passwordHash;
    private final Role role;
    private final String customerId;
    private final String displayName;
    private final boolean active;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(String userId, String passwordHash, Role role, String customerId, String displayName, boolean active) {
        this.userId = userId;
        this.passwordHash = passwordHash;
        this.role = role;
        this.customerId = customerId;
        this.displayName = displayName;
        this.active = active;
        this.authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return userId;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }

    public boolean isCreditManager() {
        return role == Role.CREDIT_MANAGER;
    }

    public boolean isCustomer() {
        return role == Role.CUSTOMER;
    }
}

