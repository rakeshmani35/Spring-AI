package com.example.authorizationserver.config;

import java.time.Duration;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

/*
Purpose: Define which client applications are allowed to communicate with the Authorization Server and under what conditions.

Fundamental purpose: Client registration and configuration.

Generally, this class configures:
- Client ID
- Client secret
- Client authentication method
- Authorization grant types
- Redirect URIs
- Scopes
- PKCE requirement
- Token expiration
- Consent requirement
 */

@Configuration(proxyBeanMethods = false)
public class OAuthClientConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // The user details service is used to authenticate users for the Authorization Code flow.
    @Bean
    UserDetailsService users(PasswordEncoder encoder,
                             @Value("${app.security.user-password}") String password) {
        return new InMemoryUserDetailsManager(User.withUsername("analyst")
                .password(encoder.encode(password))
                .roles("ANALYST")
                .build());
    }

    // The registered client repository is used to store and manage the registered OAuth2 clients.
    @Bean
    RegisteredClientRepository registeredClients(
            PasswordEncoder encoder,
            @Value("${app.security.client-secret}") String secret) {

        TokenSettings tokens = TokenSettings.builder()
                .accessTokenFormat(OAuth2TokenFormat.SELF_CONTAINED)
                .accessTokenTimeToLive(Duration.ofMinutes(10))
                .authorizationCodeTimeToLive(Duration.ofMinutes(5))
                .build();

        // Confidential client for Postman and machine-to-machine testing.
        RegisteredClient testClient = RegisteredClient.withId("mcp-test-client-registration")
                .clientId("mcp-test-client")
                .clientSecret(encoder.encode(secret))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .scope("mcp.read")
                .scope("transaction.read")
                .tokenSettings(tokens)
                .build();

        // OAuth2 authentication using postman for interactive testing.
        // Public client for interactive OAuth, with PKCE required.
        // Register only the exact callback URLs used in this Postman lab.
        RegisteredClient pkceClient = RegisteredClient.withId("mcp-postman-pkce-registration")

                // Autherization code grant type
                .clientId("mcp-postman-pkce")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("https://oauth.pstmn.io/v1/callback")
                .redirectUri("https://oauth.pstmn.io/v1/browser-callback")
                .scope("mcp.read")
                .scope("transaction.read")

                // PKCE is required for public clients, and consent is required for this lab.
                .clientSettings(ClientSettings.builder()
                        .requireProofKey(true)
                        .requireAuthorizationConsent(true)
                        .build())

                .tokenSettings(tokens)
                .build();

        // OAuth2 authentication using MCP Inspector
        RegisteredClient mcpInspectorClient =
                RegisteredClient.withId(UUID.randomUUID().toString())
                        .clientId("mcp-inspector-client")
                        .clientName("MCP Inspector")
                        .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                        .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
//                        .redirectUri("http://localhost:6274/oauth/callback")
                        .redirectUri("http://127.0.0.1:6274/oauth/callback")
                        .scope("mcp.read")
                        .scope("transaction.read")

                        .clientSettings(ClientSettings.builder()
                                .requireProofKey(true)
                                .requireAuthorizationConsent(true)
                                .build())
                        .tokenSettings(tokens)
                        .build();

        // OAuth2 authentication using IntelliJ IDE
        RegisteredClient intellijClient = RegisteredClient
                .withId(UUID.randomUUID().toString())
                .clientId("intellij-mcp-client")
                .clientName("IntelliJ MCP Client")
                .clientAuthenticationMethod(
                        ClientAuthenticationMethod.NONE)
                .authorizationGrantType(
                        AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("http://127.0.0.1:33428/callback")
                .redirectUri("http://127.0.0.1/callback")
                .scope("mcp.read")
                .scope("transaction.read")
                .clientSettings(ClientSettings.builder()
                        .requireProofKey(true)
                        .requireAuthorizationConsent(true)
                        .build())
                .tokenSettings(tokens)
                .build();

        return new InMemoryRegisteredClientRepository(testClient, pkceClient, mcpInspectorClient, intellijClient);
    }

    // The authorization server settings define the issuer URL and other metadata for the OAuth2 endpoints.
    @Bean
    AuthorizationServerSettings authorizationServerSettings(
            @Value("${app.security.issuer}") String issuer) {
        return AuthorizationServerSettings.builder().issuer(issuer).build();
    }
}
