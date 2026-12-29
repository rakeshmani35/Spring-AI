package com.example.authorizationserver.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

/*
Purpose: Configure how the Authorization Server secures its endpoints and authenticates users.

Generally, this class configures:
- Security filter chains
- OAuth2 protocol endpoints
- User authentication
- Login page
- Password encoder
- Authentication and authorization rules
- OpenID Connect support

It also typically configures security rules for OAuth2 endpoints.
       Endpoint	                            Purpose
 ---------------------------             ----------------------
/oauth2/authorize	                     Authorization request
/oauth2/token	                         Access token request
/oauth2/jwks	                         Public signing keys
/oauth2/introspect	                     Token introspection
/oauth2/revoke	                         Token revocation
/login	                                 User login
/.well-known/openid-configuration	     OIDC discovery metadata
/.well-known/oauth-authorization-server	 OAuth2 discovery metadata

 */

@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

    // OAuth protocol endpoints, not the MCP resource server.
    @Bean
    @Order(1)
    SecurityFilterChain authorizationServerChain(HttpSecurity http) throws Exception {
        OAuth2AuthorizationServerConfigurer authorizationServer =
                OAuth2AuthorizationServerConfigurer.authorizationServer();

        http.securityMatcher(authorizationServer.getEndpointsMatcher())
                .with(authorizationServer, Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(
                        new LoginUrlAuthenticationEntryPoint("/login"),
                        new MediaTypeRequestMatcher(MediaType.TEXT_HTML)));

        return http.build();
    }

    // The browser login required by Authorization Code + PKCE.
    // Keep CSRF protection enabled for form login.
//    @Bean
//    @Order(2)
//    SecurityFilterChain loginChain(HttpSecurity http) throws Exception {
//        http.authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
//                .formLogin(Customizer.withDefaults());
//        return http.build();
//    }


    // The browser login required by Authorization Code + PKCE.
    // Keep CSRF protection enabled for form login.
    @Bean
    @Order(2)
    SecurityFilterChain loginChain(HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(DispatcherType.ERROR)
                        .permitAll()
                        .requestMatchers(
                                "/login",
                                "/error",
                                "/favicon.ico"
                        ).permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form.permitAll());

        return http.build();
    }
}
