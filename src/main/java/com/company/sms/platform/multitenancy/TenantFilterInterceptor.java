// src/main/java/com/company/sms/platform/multitenancy/TenantFilterInterceptor.java
package com.company.sms.platform.multitenancy;

import jakarta.persistence.EntityManager;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Servlet filter that:
 * 1. Extracts tenant ID from JWT
 * 2. Sets it in TenantContextHolder
 * 3. Enables Hibernate filter with the tenant ID
 * 4. Clears context after request
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TenantFilterInterceptor implements Filter {

  private final EntityManager entityManager;

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
    throws IOException, ServletException {

    HttpServletRequest httpRequest = (HttpServletRequest) request;

    try {
      // Extract tenant ID from JWT
      String tenantId = extractTenantFromAuthentication();

      if (tenantId != null) {
        log.debug("Setting tenant context: {}", tenantId);

        // Set in ThreadLocal context
        TenantContextHolder.setTenantId(tenantId);

        // Enable Hibernate filter for this request
        enableTenantFilter(tenantId);
      } else {
        log.warn("No tenant ID found for request: {}", httpRequest.getRequestURI());
      }

      // Continue with request processing
      chain.doFilter(request, response);

    } finally {
      // CRITICAL: Always clear context
      disableTenantFilter();
      TenantContextHolder.clear();
      log.debug("Cleared tenant context");
    }
  }

  /**
   * Enable Hibernate filter with current tenant ID.
   *
   * @param tenantId The tenant identifier
   */
  private void enableTenantFilter(String tenantId) {
    Session session = entityManager.unwrap(Session.class);

    // Enable the filter defined in @FilterDef on TenantAwareEntity
    org.hibernate.Filter filter = session.enableFilter("tenantFilter");

    // Set the parameter value
    filter.setParameter("tenantId", tenantId);

    log.debug("Enabled Hibernate tenant filter with tenantId: {}", tenantId);
  }

  /**
   * Disable Hibernate filter after request.
   */
  private void disableTenantFilter() {
    try {
      Session session = entityManager.unwrap(Session.class);
      session.disableFilter("tenantFilter");
      log.debug("Disabled Hibernate tenant filter");
    } catch (Exception e) {
      log.warn("Error disabling tenant filter: {}", e.getMessage());
    }
  }

  /**
   * Extract tenant_id claim from JWT.
   *
   * @return Tenant ID or null
   */
  private String extractTenantFromAuthentication() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    if (authentication != null && authentication.getPrincipal() instanceof Jwt) {
      Jwt jwt = (Jwt) authentication.getPrincipal();
      return jwt.getClaimAsString("tenant_id");
    }

    return null;
  }
}