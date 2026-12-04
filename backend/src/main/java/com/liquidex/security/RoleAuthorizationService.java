package com.liquidex.security;

import com.finview.platform.security.FinviewPrincipal;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Authorization helper aligned with FinView's unified role model.
 */
@Service
public class RoleAuthorizationService {

    public Collection<GrantedAuthority> extractAuthorities(FinviewPrincipal principal) {
        Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        if (principal != null && principal.getRole() != null) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + principal.getRole().name()));
        }
        return authorities;
    }
}
