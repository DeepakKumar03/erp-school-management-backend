// src/main/java/com/company/sms/tenant/repository/TenantRepository.java
package com.company.sms.tenant.repository;

import com.company.sms.tenant.domain.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Tenant entity operations.
 *
 * Spring Data JPA automatically implements basic CRUD operations.
 * Custom query methods can be added using method naming conventions.
 */
@Repository
public interface TenantRepository extends JpaRepository<Tenant, String> {

  /**
   * Find tenant by its unique tenant ID.
   *
   * @param tenantId The tenant identifier
   * @return Optional containing tenant if found
   */
  Optional<Tenant> findByTenantId(String tenantId);

  /**
   * Check if a tenant exists with the given tenant ID.
   *
   * @param tenantId The tenant identifier
   * @return true if exists, false otherwise
   */
  boolean existsByTenantId(String tenantId);
}