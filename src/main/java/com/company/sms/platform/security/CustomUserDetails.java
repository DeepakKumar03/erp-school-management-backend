package com.company.sms.platform.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Custom implementation of Spring Security's UserDetails interface.
 *
 * Extends the standard user details with SMS-specific fields:
 * - userId: Unique user identifier
 * - tenantId: School/organization identifier
 * - userRole: Primary role (SCHOOL_ADMIN, INSTRUCTOR, STUDENT, etc.)
 *
 * This class bridges our domain model (UserAccount entity) with Spring Security.
 */
@Getter
public class CustomUserDetails implements UserDetails {

  private final String userId;
  private final String username;
  private final String password;
  private final String tenantId;
  private final String userRole;
  private final boolean enabled;
  private final Collection<? extends GrantedAuthority> authorities;

  /**
   * Constructor for building CustomUserDetails from UserAccount entity.
   */
  public CustomUserDetails(String userId, String username, String password,
                           String tenantId, String userRole, boolean enabled) {
    this.userId = userId;
    this.username = username;
    this.password = password;
    this.tenantId = tenantId;
    this.userRole = userRole;
    this.enabled = enabled;

    // Convert role to Spring Security authority format
    this.authorities = Collections.singletonList(
      new SimpleGrantedAuthority("ROLE_" + userRole)
    );
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return authorities;
  }

  @Override
  public String getPassword() {
    return password;
  }

  @Override
  public String getUsername() {
    return username;
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return true;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return enabled;
  }
}
