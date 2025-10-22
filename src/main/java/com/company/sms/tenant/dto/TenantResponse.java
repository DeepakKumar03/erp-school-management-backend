package com.company.sms.tenant.dto;

import com.company.sms.tenant.domain.Tenant.SubscriptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for tenant information responses.
 *
 * Never expose internal IDs or sensitive data in API responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantResponse {

  private String tenantId;
  private String name;
  private String address;
  private String contactEmail;
  private SubscriptionStatus subscriptionStatus;
  private boolean isActive;
  private LocalDateTime createdAt;
}
