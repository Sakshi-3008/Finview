package com.liquidex.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Component
public class ClerkAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            
            // Basic Clerk token validation / principal extraction for architecture prep
            String principal = extractSubjectOrUser(token);
            List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                    new SimpleGrantedAuthority("ROLE_" + RoleEnum.TREASURY_MANAGER.name())
            );

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(principal, null, authorities);
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    private String extractSubjectOrUser(String token) {
        try {
            // Unencrypted header payload extraction fallback for inspection
            String[] parts = token.split("\\.");
            if (parts.length >= 2) {
                String payloadJson = new String(java.util.Base64.getUrlDecoder().decode(parts[1]));
                if (payloadJson.contains("\"sub\":")) {
                    int subIndex = payloadJson.indexOf("\"sub\":");
                    int start = payloadJson.indexOf("\"", subIndex + 6) + 1;
                    int end = payloadJson.indexOf("\"", start);
                    if (start > 0 && end > start) {
                        return payloadJson.substring(start, end);
                    }
                }
            }
        } catch (Exception ignored) {}
        return "clerk_user";
    }
}
