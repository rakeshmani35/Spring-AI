package com.example.transactionmcp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.expression.WebExpressionAuthorizationManager;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

//    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
//    private String issuerUri;
//
//    @Value("${app.mcp.resource-uri}")
//    private String resourceUri;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/mcp", "/mcp/**", "/api/**")
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // Swagger endpoints
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // MCP endpoints
                        .requestMatchers("/mcp", "/mcp/**")
                        .access(new WebExpressionAuthorizationManager(
                                "hasAuthority('SCOPE_mcp.read') and " +
                                        "hasAuthority('SCOPE_transaction.read')"
                        ))

                        .requestMatchers(
                                "/.well-known/oauth-protected-resource",
                                "/.well-known/oauth-protected-resource/**"
                        ).permitAll()

                        // Transaction REST endpoints
                        .requestMatchers("/api/**")
                        .hasAuthority("SCOPE_transaction.read")

                        // Deny all other endpoints
                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(Customizer.withDefaults())
                );

        // Spring Security 7 OAuth2 Resource Server and Discovery
        // for this need to update spring boot 4.x.x
//                .oauth2ResourceServer(oauth2 -> oauth2
//                .jwt(Customizer.withDefaults())
//                .protectedResourceMetadata(metadata -> metadata
//                        .protectedResourceMetadataCustomizer(builder -> builder
//                                .resource(resourceUri)
//                                .authorizationServer(issuerUri)
//                                .scope("mcp.read")
//                                .scope("transaction.read")
//                                .bearerMethod("header")
//                        )
//                )
//        );


        return http.build();
    }
}
