package com.company.sms.tenant.repository;

import com.company.sms.tenant.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for UserAccount entity operations.
 */
@Repository
public interface UserAccountRepository extends JpaRepository<UserAccount, String> {

  /**
   * Find user by email address.
   * Used by CustomUserDetailsService during authentication.
   *
   * @param email The user's email
   * @return Optional containing user if found
   */
  Optional<UserAccount> findByEmail(String email);

  /**
   * Check if email exists within a tenant.
   * Used for validation during user creation.
   *
   * @param email The email to check
   * @param tenantId The tenant context
   * @return true if exists, false otherwise
   */
  boolean existsByEmailAndTenantId(String email, String tenantId);
}
