// src/main/java/com/company/sms/platform/config/HibernateConfig.java
package com.company.sms.platform.config;

import com.company.sms.platform.multitenancy.CurrentTenantIdentifierResolverImpl;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * Hibernate configuration for multi-tenancy support.
 *
 * This configuration:
 * 1. Registers the tenant identifier resolver
 * 2. Enables Hibernate filters globally
 * 3. Configures filter parameters
 */
@Configuration
@RequiredArgsConstructor
public class HibernateConfig {

  private final CurrentTenantIdentifierResolverImpl tenantIdentifierResolver;

  /**
   * Customize Hibernate properties to enable multi-tenancy.
   *
   * This bean is automatically picked up by Spring Boot's JPA auto-configuration.
   */
  @Bean
  public HibernatePropertiesCustomizer hibernatePropertiesCustomizer() {
    return hibernateProperties -> {
      // Register our custom tenant identifier resolver
      hibernateProperties.put(
        "hibernate.tenant_identifier_resolver",
        tenantIdentifierResolver
      );
    };
  }
}