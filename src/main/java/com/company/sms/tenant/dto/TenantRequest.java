package com.company.sms.tenant.dto;

import com.company.sms.tenant.domain.Tenant.SubscriptionStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for creating/updating tenant information.
 *
 * Uses Jakarta Bean Validation for input validation.
 */
@Data
public class TenantRequest {

  @NotBlank(message = "School name is required")
  @Size(max = 200, message = "Name must not exceed 200 characters")
  private String name;

  @Size(max = 500, message = "Address must not exceed 500 characters")
  private String address;

  @Email(message = "Invalid email format")
  @Size(max = 100, message = "Email must not exceed 100 characters")
  private String contactEmail;

  private SubscriptionStatus subscriptionStatus;
}
