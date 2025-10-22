package com.company.sms.platform.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Customizes JWT tokens by adding application-specific claims.
 *
 * Custom claims added:
 * 1. tenant_id: The school/organization identifier
 * 2. user_role: Primary role for simplified authorization
 * 3. authorities: All granted authorities for fine-grained access control
 *
 * These claims are extracted by TenantFilterInterceptor and used throughout
 * the application for multi-tenancy and authorization.
 */
@Component
public class JwtCustomizer implements OAuth2TokenCustomizer<JwtEncodingContext> {

  @Override
  public void customize(JwtEncodingContext context) {
    Authentication authentication = context.getPrincipal();

    if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails) {
      CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

      // Add tenant_id claim - CRITICAL for multi-tenancy
      context.getClaims().claim("tenant_id", userDetails.getTenantId());

      // Add primary user role for simplified authorization checks
      context.getClaims().claim("user_role", userDetails.getUserRole());

      // Add all authorities for fine-grained permissions
      context.getClaims().claim("authorities",
        authentication.getAuthorities().stream()
          .map(GrantedAuthority::getAuthority)
          .collect(Collectors.toList())
      );

      // Add user ID for audit trails
      context.getClaims().claim("user_id", userDetails.getUserId());
    }
  }
}
