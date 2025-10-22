package com.company.sms.tenant.controller;

import com.company.sms.tenant.dto.TenantRequest;
import com.company.sms.tenant.dto.TenantResponse;
import com.company.sms.tenant.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for tenant management endpoints.
 *
 * Base path: /api/v1/tenants
 *
 * Security: Only PLATFORM_ADMINISTRATOR can manage tenants.
 */
@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
public class TenantController {

  private final TenantService tenantService;

  /**
   * Provision a new tenant (school).
   *
   * POST /api/v1/tenants
   *
   * Authorization: Requires PLATFORM_ADMINISTRATOR role
   *
   * @param request Tenant creation request
   * @return Created tenant details with 201 CREATED status
   */
  @PostMapping
  @PreAuthorize("hasRole('PLATFORM_ADMINISTRATOR')")
  public ResponseEntity<TenantResponse> provisionTenant(
    @Valid @RequestBody TenantRequest request) {

    TenantResponse response = tenantService.provisionTenant(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }
}
