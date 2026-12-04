package com.intentsecurity.config;

import com.intentsecurity.middleware.ApiKeyAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

@Configuration
public class SecurityConfig {

    @Bean
    public FilterRegistrationBean<ApiKeyAuthFilter> apiKeyAuthFilterRegistration(ApiKeyAuthFilter filter) {
        FilterRegistrationBean<ApiKeyAuthFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(filter);
        // Apply to all URLs; filter itself excludes health, actuator, swagger, etc.
        registration.addUrlPatterns("/*");
        registration.setOrder(1); // ensure early in chain
        return registration;
    }
}
