package com.company.sms.platform.multitenancy;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

/**
 * Hibernate integration point for multi-tenancy.
 * Hibernate calls this resolver to get the current tenant ID whenever
 * it needs to apply the tenant filter to a query.
 * <p>
 * This bridges our TenantContextHolder with Hibernate's tenant-aware queries.
 */
@Component
public class CurrentTenantIdentifierResolverImpl implements CurrentTenantIdentifierResolver {

  /**
   * Called by Hibernate to determine the current tenant for query filtering.
   *
   * @return Current tenant ID from ThreadLocal context
   */
  @Override
  public String resolveCurrentTenantIdentifier() {
    String tenantId = TenantContextHolder.getTenantId();

    // Return a default value if no tenant is set (e.g., for system operations)
    // In production, you might want to throw an exception instead
    return tenantId != null ? tenantId : "SYSTEM";
  }

  /**
   * Indicates whether tenant identifier validation should be performed.
   * We return false to allow flexibility in system operations.
   *
   * @return false to skip validation
   */
  @Override
  public boolean validateExistingCurrentSessions() {
    return false;
  }
}