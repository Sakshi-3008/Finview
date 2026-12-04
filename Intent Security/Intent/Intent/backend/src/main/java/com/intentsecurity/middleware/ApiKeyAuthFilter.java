package com.intentsecurity.middleware;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    @Value("${security.api-key-enabled:false}")
    private boolean apiKeyEnabled;

    @Value("${security.api-key:}")
    private String expectedApiKey;

    private static final String API_KEY_HEADER = "X-API-KEY";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!apiKeyEnabled) {
            filterChain.doFilter(request, response);
            return;
        }
        String provided = request.getHeader(API_KEY_HEADER);
        if (expectedApiKey == null || expectedApiKey.isEmpty()) {
            log.warn("API key validation is enabled but no api-key configured");
            response.sendError(HttpStatus.INTERNAL_SERVER_ERROR.value(), "API key not configured");
            return;
        }
        if (expectedApiKey.equals(provided)) {
            filterChain.doFilter(request, response);
        } else {
            log.debug("Invalid API key: {}", provided);
            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Invalid API key");
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        // Exempt health, actuator, swagger, and OPTIONS preflight
        String path = request.getRequestURI();
        return path.startsWith("/api/health") ||
               path.startsWith("/actuator") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/v3/api-docs") ||
               "OPTIONS".equalsIgnoreCase(request.getMethod());
    }
}
