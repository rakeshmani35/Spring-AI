package com.example.authorizationserver.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

/*
Purpose: Configure the cryptographic infrastructure required to sign and verify JWT tokens.

Generally, this class configures:
- RSA key pair
- Private key
- Public key
- JSON Web Key (JWK)
- JWK source
- JWT decoder
- Custom JWT claims, if required

Fundamental purpose: JWT signing and cryptographic key management.


Where are Header, Payload, Signature, Private Key and Public Key in your code?
==============================================================================
JWT component	   Your existing code
------------      ------------------
Public Key	        pair.getPublic()
Private Key	        pair.getPrivate()
Header	            Generated internally; your keyID() supplies the kid value
Payload	            Generated internally; your accessTokenCustomizer() customizes the aud claim
Signature	        Generated internally by the JWT encoder using the private key

 */

@Configuration(proxyBeanMethods = false)
public class JwtConfig {

    // jwkSource() generates the RSA key pair (public and private keys) and makes them available through JWKSource.
    // Spring Authorization Server uses the private key from JWKSource to sign (generate) the JWT inform of header, payload and signature.
    @Bean
    JWKSource<SecurityContext> jwkSource() throws GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA"); // RSA is an asymmetric cryptographic algorithm
        generator.initialize(2048); // 2048-bit key pair.
        KeyPair pair = generator.generateKeyPair(); // Generate the key pair (public & private keys).
        RSAKey key = new RSAKey.Builder((RSAPublicKey) pair.getPublic()) // RSA JSON Web Key
                .privateKey((RSAPrivateKey) pair.getPrivate())
                .keyID(UUID.randomUUID().toString())
                .build();
        return new ImmutableJWKSet<>(new JWKSet(key));
    }

    // The JWT decoder is used to validate incoming JWTs using public keys injected by JWKSource
    // from the Spring Authorization Server.
    @Bean
    JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
    }

    // Customize the JWT payload before the token is signed and returned to the client.
    @Bean
    OAuth2TokenCustomizer<JwtEncodingContext> accessTokenCustomizer(
            @Value("${app.security.mcp-audience}") String audience) {
        return context -> {
            if (OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
                context.getClaims().audience(List.of(audience));
            }
        };
    }
}
