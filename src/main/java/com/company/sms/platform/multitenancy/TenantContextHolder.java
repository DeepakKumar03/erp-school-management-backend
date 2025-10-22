package com.company.sms.platform.multitenancy;

/**
 * Thread-safe holder for the current tenant ID.
 * Uses ThreadLocal to ensure tenant isolation across concurrent requests.
 * <p>
 * This is the cornerstone of our multi-tenancy implementation - every database
 * query will be filtered based on the tenant ID stored here.
 */
public class TenantContextHolder {

  // ThreadLocal ensures each thread (request) has its own tenant ID
  private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

  /**
   * Set the tenant ID for the current request thread.
   * Called by TenantFilter after extracting tenant from JWT.
   *
   * @param tenantId The unique identifier for the school/tenant
   */
  public static void setTenantId(String tenantId) {
    CURRENT_TENANT.set(tenantId);
  }

  /**
   * Retrieve the current tenant ID for this request.
   * Used by Hibernate filters to add WHERE tenant_id = ? to all queries.
   *
   * @return Current tenant ID, or null if not set
   */
  public static String getTenantId() {
    return CURRENT_TENANT.get();
  }

  /**
   * Clear the tenant context after request completion.
   * CRITICAL: Must be called in a finally block to prevent tenant leakage
   * between requests in thread pools.
   */
  public static void clear() {
    CURRENT_TENANT.remove();
  }
}
