package com.fdi.banking.security;

import com.fdi.banking.model.User;
import com.fdi.banking.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, UserRepository userRepository) {
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();
            if (!token.isEmpty()) {
                try {
                    Claims claims = tokenProvider.parseAndValidateToken(token);
                    String userId = claims.getSubject();
                    String roleStr = claims.get("role", String.class);

                    if (userId != null && roleStr != null) {
                        // Rule 7: Verify the user's active status and current role when authenticating requests
                        User user = userRepository.findById(userId).orElse(null);
                        if (user != null && user.isActive() && user.getRole().name().equals(roleStr)) {
                            UserPrincipal principal = new UserPrincipal(
                                    user.getUserId(),
                                    user.getPasswordHash(),
                                    user.getRole(),
                                    user.getCustomerId(),
                                    user.getDisplayName(),
                                    user.isActive()
                            );
                            UsernamePasswordAuthenticationToken authentication =
                                    new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
                            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                        }
                    }
                } catch (JwtException | IllegalArgumentException e) {
                    // Invalid, expired, or tampered token: clear context to ensure request is unauthenticated
                    SecurityContextHolder.clearContext();
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}

