package com.company.sms.platform.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

import com.company.sms.platform.multitenancy.TenantContextHolder;

/**
 * Abstract base class for all tenant-aware entities in the system.
 *
 * Key features:
 * 1. Automatic tenant_id injection via @PrePersist
 * 2. Hibernate filter for automatic query filtering
 * 3. JPA auditing for createdAt/updatedAt timestamps
 * 4. Common ID field for all entities
 *
 * All domain entities (Student, Staff, Course, etc.) should extend this class.
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = String.class))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
@Getter
@Setter
public abstract class TenantAwareEntity {

  /**
   * Primary key for all entities.
   * Uses UUID strategy for distributed system compatibility.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id", updatable = false, nullable = false)
  private String id;

  /**
   * Tenant identifier - links this record to a specific school.
   *
   * CRITICAL FIELD: This is what enables multi-tenancy.
   * - Non-nullable: Every record MUST belong to a tenant
   * - Non-updatable: Records cannot be moved between tenants
   * - Indexed: For query performance
   */
  @Column(name = "tenant_id", nullable = false, updatable = false, length = 100)
  private String tenantId;

  /**
   * Timestamp of record creation.
   * Automatically populated by Spring Data JPA auditing.
   */
  @CreatedDate
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  /**
   * Timestamp of last update.
   * Automatically updated by Spring Data JPA auditing.
   */
  @LastModifiedDate
  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  /**
   * Lifecycle callback: Automatically set tenant_id before persisting.
   *
   * This ensures that even if application code forgets to set tenant_id,
   * it will be automatically populated from the current context.
   *
   * Called by JPA before INSERT operations.
   */
  @PrePersist
  public void setTenantIdFromContext() {
    if (this.tenantId == null) {
      this.tenantId = TenantContextHolder.getTenantId();

      if (this.tenantId == null) {
        throw new IllegalStateException(
          "Cannot persist entity without tenant context. " +
            "Ensure user is authenticated and tenant_id is in JWT."
        );
      }
    }
  }
}