package com.liquidex.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Authorization foundation service designed for expansion to support
 * approximately 5-6 roles (SUPER_ADMIN, TREASURY_MANAGER, and future roles).
 */
@Service
public class RoleAuthorizationService {

    public Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        Set<GrantedAuthority> authorities = new HashSet<>();

        // Default authenticated user role
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        Map<String, Object> claims = jwt.getClaims();

        // Check if Clerk metadata contains roles
        if (claims.containsKey("roles") && claims.get("roles") instanceof List<?>) {
            List<?> roles = (List<?>) claims.get("roles");
            for (Object role : roles) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toString().toUpperCase()));
            }
        }

        // Check for org_role claim if using Clerk Organizations
        if (claims.containsKey("org_role") && claims.get("org_role") != null) {
            String orgRole = claims.get("org_role").toString().replace("org:", "").toUpperCase();
            authorities.add(new SimpleGrantedAuthority("ROLE_" + orgRole));
        }

        return authorities;
    }
}
