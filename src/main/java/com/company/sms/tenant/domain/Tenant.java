package com.company.sms.tenant.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Tenant entity representing a school/organization in the system.
 *
 * NOTE: This entity does NOT extend TenantAwareEntity because tenants
 * themselves are not tenant-scoped (they define the tenants).
 *
 * Each tenant represents a completely isolated school with its own:
 * - Students, staff, courses
 * - Configuration and settings
 * - Subscription status
 */
@Entity
@Table(name = "tenants", indexes = {
  @Index(name = "idx_tenant_id", columnList = "tenant_id", unique = true)
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Tenant {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  /**
   * Unique tenant identifier used throughout the system.
   * This is the value stored in tenant_id columns of all other entities.
   */
  @Column(name = "tenant_id", nullable = false, unique = true, length = 100)
  private String tenantId;

  /**
   * Display name of the school/organization.
   */
  @Column(name = "name", nullable = false, length = 200)
  private String name;

  /**
   * Physical address of the school.
   */
  @Column(name = "address", length = 500)
  private String address;

  /**
   * Primary contact email for the school.
   */
  @Column(name = "contact_email", length = 100)
  private String contactEmail;

  /**
   * Subscription status enum.
   * Controls whether the tenant can access the system.
   */
  @Enumerated(EnumType.STRING)
  @Column(name = "subscription_status", nullable = false, length = 20)
  private SubscriptionStatus subscriptionStatus = SubscriptionStatus.TRIAL;

  /**
   * Soft delete flag.
   * Inactive tenants cannot log in but data is preserved.
   */
  @Column(name = "is_active", nullable = false)
  private boolean isActive = true;

  @CreatedDate
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @LastModifiedDate
  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  /**
   * Subscription status enum.
   */
  public enum SubscriptionStatus {
    TRIAL,      // Free trial period
    ACTIVE,     // Paid and active
    SUSPENDED,  // Payment issues
    CANCELLED   // Subscription cancelled
  }
}
