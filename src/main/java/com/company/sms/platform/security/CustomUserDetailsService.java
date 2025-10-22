// src/main/java/com/company/sms/platform/security/CustomUserDetailsService.java
package com.company.sms.platform.security;

import com.company.sms.tenant.domain.UserAccount;
import com.company.sms.tenant.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Custom UserDetailsService implementation for loading user-specific data.
 *
 * Called by Spring Security during authentication to:
 * 1. Load user from database by email/username
 * 2. Convert to CustomUserDetails with tenant information
 * 3. Verify password (handled by Spring Security)
 *
 * This is a critical component in the authentication flow.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

  private final UserAccountRepository userAccountRepository;

  /**
   * Load user by username (email in our case).
   *
   * @param username The email address of the user
   * @return CustomUserDetails with user and tenant information
   * @throws UsernameNotFoundException if user not found
   */
  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    UserAccount user = userAccountRepository.findByEmail(username)
      .orElseThrow(() -> new UsernameNotFoundException(
        "User not found with email: " + username
      ));

    return new CustomUserDetails(
      user.getId(),
      user.getEmail(),
      user.getPassword(),
      user.getTenantId(),
      user.getUserRole().name(),
      user.isActive()
    );
  }
}