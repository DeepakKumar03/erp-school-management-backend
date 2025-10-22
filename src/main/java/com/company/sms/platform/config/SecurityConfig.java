// src/main/java/com/company/sms/platform/config/SecurityConfig.java
package com.company.sms.platform.config;

import com.company.sms.platform.multitenancy.TenantFilterInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Main security configuration for the Resource Server (API endpoints).
 *
 * Key features:
 * 1. JWT-based authentication (stateless)
 * 2. Method-level security with @PreAuthorize
 * 3. Tenant filter integration
 * 4. CORS configuration for Angular frontend
 *
 * This configuration protects all /api/** endpoints.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true) // Enables @PreAuthorize annotations
@RequiredArgsConstructor
public class SecurityConfig {

    private final TenantFilterInterceptor tenantFilterInterceptor;

    /**
     * Main security filter chain for API endpoints.
     *
     * Order(2) ensures this runs after the Authorization Server filter chain.
     */
    @Bean
    @Order(2)
    public SecurityFilterChain resourceServerSecurityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // Disable CSRF for stateless API (using JWT)
                .csrf(csrf -> csrf.disable())

                // Configure authorization rules
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints (no authentication required)
                        .requestMatchers("/actuator/**", "/error").permitAll()

                        // All /api/** endpoints require authentication
                        .requestMatchers("/api/**").authenticated()

                        // Any other request requires authentication
                        .anyRequest().authenticated())

                // Configure as OAuth2 Resource Server with JWT
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> {
                            // Use default JWT authentication converter
                        }))

                // Stateless session management (no server-side sessions)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Add tenant filter before authentication
                .addFilterBefore(tenantFilterInterceptor,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Password encoder bean for hashing user passwords.
     * Uses BCrypt with strength 12 (2^12 = 4096 rounds).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}