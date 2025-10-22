package com.company.sms.tenant.service;

import com.company.sms.tenant.domain.Tenant;
import com.company.sms.tenant.dto.TenantRequest;
import com.company.sms.tenant.dto.TenantResponse;
import com.company.sms.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service layer for tenant management operations.
 *
 * Handles business logic for:
 * - Tenant provisioning
 * - Tenant updates
 * - Tenant activation/deactivation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TenantService {

  private final TenantRepository tenantRepository;

  /**
   * Provision a new tenant (school) in the system.
   *
   * This is a critical operation that:
   * 1. Creates tenant record
   * 2. Generates unique tenant ID
   * 3. Sets initial subscription status
   *
   * @param request Tenant creation request
   * @return Created tenant details
   */
  @Transactional
  public TenantResponse provisionTenant(TenantRequest request) {
    log.info("Provisioning new tenant: {}", request.getName());

    // Generate unique tenant ID (could use slug from name + UUID)
    String tenantId = generateTenantId(request.getName());

    // Create tenant entity
    Tenant tenant = new Tenant();
    tenant.setTenantId(tenantId);
    tenant.setName(request.getName());
    tenant.setAddress(request.getAddress());
    tenant.setContactEmail(request.getContactEmail());
    tenant.setSubscriptionStatus(
      request.getSubscriptionStatus() != null
        ? request.getSubscriptionStatus()
        : Tenant.SubscriptionStatus.TRIAL
    );
    tenant.setActive(true);

    // Save to database
    Tenant savedTenant = tenantRepository.save(tenant);

    log.info("Tenant provisioned successfully: {}", tenantId);

    // Convert to response DTO
    return mapToResponse(savedTenant);
  }

  /**
   * Generate a unique tenant ID from the school name.
   *
   * Format: lowercase-slug-uuid
   * Example: "springfield-elementary-a1b2c3d4"
   *
   * @param name School name
   * @return Unique tenant ID
   */
  private String generateTenantId(String name) {
    String slug = name.toLowerCase()
      .replaceAll("[^a-z0-9]+", "-")
      .replaceAll("^-|-$", "");

    String uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);

    return slug + "-" + uniqueSuffix;
  }

  /**
   * Map Tenant entity to TenantResponse DTO.
   *
   * @param tenant The tenant entity
   * @return Response DTO
   */
  private TenantResponse mapToResponse(Tenant tenant) {
    return TenantResponse.builder()
      .tenantId(tenant.getTenantId())
      .name(tenant.getName())
      .address(tenant.getAddress())
      .contactEmail(tenant.getContactEmail())
      .subscriptionStatus(tenant.getSubscriptionStatus())
      .isActive(tenant.isActive())
      .createdAt(tenant.getCreatedAt())
      .build();
  }
}
