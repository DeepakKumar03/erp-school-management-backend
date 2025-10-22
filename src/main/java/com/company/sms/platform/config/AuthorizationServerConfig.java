package com.company.sms.platform.config;

import com.company.sms.platform.security.JwtCustomizer;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.web.SecurityFilterChain;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.util.UUID;

/**
 * Spring Authorization Server configuration.
 *
 * This class sets up the OAuth 2.1 / OIDC provider that:
 * 1. Issues JWTs with custom claims (tenant_id, user_role)
 * 2. Manages client registrations
 * 3. Provides token endpoints (/oauth2/token)
 * 4. Exposes JWKS endpoint for public key retrieval
 *
 * Security Flow:
 * Client -> /oauth2/token (with credentials) -> JWT (with tenant_id) -> Resource endpoints
 */
@Configuration
public class AuthorizationServerConfig {

  /**
   * Security filter chain specifically for the Authorization Server endpoints.
   *
   * Order(1) ensures this is processed before the main security config.
   * Handles: /oauth2/**, /.well-known/**, /login
   */
  @Bean
  @Order(1)
  public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http)
    throws Exception {

    // Apply default OAuth2 Authorization Server security configuration
    OAuth2AuthorizationServerConfiguration.applyDefaultSecurity(http);

    // Enable OpenID Connect 1.0 support
    http.getConfigurer(OAuth2AuthorizationServerConfigurer.class)
      .oidc(Customizer.withDefaults());

    return http.build();
  }

  /**
   * Register OAuth2 clients that can request tokens.
   *
   * In production, this should be replaced with a database-backed repository.
   * For now, we use an in-memory store with a single client.
   */
  @Bean
  public RegisteredClientRepository registeredClientRepository() {
    RegisteredClient smsClient = RegisteredClient.withId(UUID.randomUUID().toString())
      .clientId("sms-client")
      .clientSecret("{noop}sms-secret") // {noop} = no password encoding for demo

      // Authentication method: client_secret_basic (HTTP Basic Auth)
      .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)

      // Supported grant types
      .authorizationGrantType(AuthorizationGrantType.PASSWORD)
      .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
      .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)

      // Redirect URIs (required even if not using authorization code flow)
      .redirectUri("http://localhost:4200/callback")

      // OAuth2 scopes
      .scope("openid")
      .scope("profile")
      .scope("email")

      // Token settings: 1 hour access token, 30 day refresh token
      .tokenSettings(TokenSettings.builder()
        .accessTokenTimeToLive(Duration.ofHours(1))
        .refreshTokenTimeToLive(Duration.ofDays(30))
        .build())

      // Client settings
      .clientSettings(ClientSettings.builder()
        .requireAuthorizationConsent(false) // No consent screen
        .build())

      .build();

    return new InMemoryRegisteredClientRepository(smsClient);
  }

  /**
   * JWT customizer bean - adds custom claims to issued tokens.
   *
   * This is where we inject tenant_id and user_role into the JWT.
   * See JwtCustomizer class for implementation details.
   */
  @Bean
  public OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer(JwtCustomizer customizer) {
    return customizer;
  }

  /**
   * JWK (JSON Web Key) source for JWT signing.
   *
   * Generates an RSA key pair for signing JWTs.
   * In production, use externally managed keys (e.g., AWS KMS, HashiCorp Vault).
   */
  @Bean
  public JWKSource<SecurityContext> jwkSource() {
    KeyPair keyPair = generateRsaKey();
    RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
    RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();

    RSAKey rsaKey = new RSAKey.Builder(publicKey)
      .privateKey(privateKey)
      .keyID(UUID.randomUUID().toString())
      .build();

    JWKSet jwkSet = new JWKSet(rsaKey);
    return new ImmutableJWKSet<>(jwkSet);
  }

  /**
   * Generate RSA key pair for JWT signing.
   *
   * @return 2048-bit RSA key pair
   */
  private static KeyPair generateRsaKey() {
    KeyPair keyPair;
    try {
      KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
      keyPairGenerator.initialize(2048);
      keyPair = keyPairGenerator.generateKeyPair();
    } catch (Exception ex) {
      throw new IllegalStateException("Failed to generate RSA key pair", ex);
    }
    return keyPair;
  }

  /**
   * JWT decoder for validating tokens.
   * Used by the Resource Server to verify incoming JWTs.
   */
  @Bean
  public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
    return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
  }

  /**
   * Authorization Server settings.
   * Configures the issuer URI and endpoint paths.
   */
  @Bean
  public AuthorizationServerSettings authorizationServerSettings() {
    return AuthorizationServerSettings.builder()
      .issuer("http://localhost:8080") // Must match application.yml
      .build();
  }
}
