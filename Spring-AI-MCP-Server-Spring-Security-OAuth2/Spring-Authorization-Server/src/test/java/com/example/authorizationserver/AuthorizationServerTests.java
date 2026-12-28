package com.example.authorizationserver;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthorizationServerTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JwtDecoder decoder;
    @Value("${app.security.client-secret}") String secret;
    @Value("${app.security.mcp-audience}") String audience;
    @Value("${app.security.issuer}") String issuer;

    @Test
    void issuesSignedJwtForMcpAudience() throws Exception {
        String response = mvc.perform(post("/oauth2/token")
                        .with(httpBasic("mcp-test-client", secret))
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("grant_type", "client_credentials")
                        .param("scope", "mcp.read transaction.read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token_type").value("Bearer"))
                .andExpect(jsonPath("$.access_token").isString())
                .andExpect(jsonPath("$.refresh_token").doesNotExist())
                .andReturn().getResponse().getContentAsString();

        Jwt jwt = decoder.decode(mapper.readTree(response).get("access_token").asText());
        assertThat(jwt.getIssuer().toString()).isEqualTo(issuer);
        assertThat(jwt.getSubject()).isEqualTo("mcp-test-client");
        assertThat(jwt.getAudience()).containsExactly(audience);
        assertThat(jwt.getClaimAsStringList("scope"))
                .containsExactlyInAnyOrder("mcp.read", "transaction.read");
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt()))
                .isEqualTo(Duration.ofMinutes(10));
        assertThat(jwt.getHeaders().get("alg")).isEqualTo("RS256");
    }

    @Test
    void rejectsInvalidSecret() throws Exception {
        mvc.perform(post("/oauth2/token")
                        .with(httpBasic("mcp-test-client", "wrong-secret"))
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("grant_type", "client_credentials"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("invalid_client"));
    }

    @Test
    void rejectsUnregisteredScope() throws Exception {
        mvc.perform(post("/oauth2/token")
                        .with(httpBasic("mcp-test-client", secret))
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("grant_type", "client_credentials")
                        .param("scope", "transaction.write"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("invalid_scope"));
    }

    @Test
    void exposesMetadataAndPublicKeyWithoutAuthentication() throws Exception {
        mvc.perform(get("/.well-known/oauth-authorization-server"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.issuer").value(issuer))
                .andExpect(jsonPath("$.token_endpoint").value(issuer + "/oauth2/token"))
                .andExpect(jsonPath("$.jwks_uri").value(issuer + "/oauth2/jwks"));
        mvc.perform(get("/oauth2/jwks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keys[0].kty").value("RSA"))
                .andExpect(jsonPath("$.keys[0].n").isString())
                .andExpect(jsonPath("$.keys[0].d").doesNotExist());
    }
}
