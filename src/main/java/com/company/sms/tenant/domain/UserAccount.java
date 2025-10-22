package com.company.sms.tenant.domain;

import com.company.sms.platform.domain.TenantAwareEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * UserAccount entity representing system users (authentication/authorization).
 *
 * This is separate from StaffMember and StudentEnrollment entities:
 * - UserAccount: Authentication (login credentials, roles)
 * - StaffMember: HR/profile data (salary, department, etc.)
 * - StudentEnrollment: Academic data (grades, attendance, etc.)
 *
 * Relationship:
 * - One UserAccount can link to one StaffMember OR one StudentEnrollment
 * - Not all users have extended profiles (e.g., guardians might only have UserAccount)
 */
@Entity
@Table(name = "user_accounts",
  indexes = {
    @Index(name = "idx_user_email", columnList = "email", unique = true),
    @Index(name = "idx_user_tenant", columnList = "tenant_id")
  },
  uniqueConstraints = {
    @UniqueConstraint(name = "uk_email_tenant", columnNames = {"email", "tenant_id"})
  }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserAccount extends TenantAwareEntity {

  /**
   * Email address - used as username for authentication.
   * Must be unique within a tenant (same email can exist in different tenants).
   */
  @Column(name = "email", nullable = false, length = 100)
  private String email;

  /**
   * BCrypt-hashed password.
   * Never store plain text passwords!
   */
  @Column(name = "password", nullable = false, length = 255)
  private String password;

  /**
   * Primary role of the user.
   * Determines base permissions and dashboard view.
   */
  @Enumerated(EnumType.STRING)
  @Column(name = "user_role", nullable = false, length = 30)
  private UserRole userRole;

  /**
   * First name for display purposes.
   */
  @Column(name = "first_name", length = 100)
  private String firstName;

  /**
   * Last name for display purposes.
   */
  @Column(name = "last_name", length = 100)
  private String lastName;

  /**
   * Account active status.
   * Inactive accounts cannot log in.
   */
  @Column(name = "is_active", nullable = false)
  private boolean isActive = true;

  /**
   * User roles enum.
   * Hierarchical permissions can be implemented based on these roles.
   */
  public enum UserRole {
    PLATFORM_ADMINISTRATOR,  // System-wide admin (manages all tenants)
    SCHOOL_ADMINISTRATOR,    // School admin (manages one tenant)
    INSTRUCTOR,              // Teacher/faculty
    STUDENT,                 // Student
    GUARDIAN,                // Parent/guardian
    STAFF                    // Non-teaching staff
  }
}