package com.example.transactionmcp.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class OAuth2DiscoveryController {

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUri;

    @Value("${app.mcp.resource-uri}")
    private String resourceUri;

    @GetMapping(
            value = {
                    "/.well-known/oauth-protected-resource",
                    "/.well-known/oauth-protected-resource/mcp"
            },
            produces = "application/json"
    )
    public Map<String, Object> protectedResourceMetadata() {

        return Map.of(
                "resource", resourceUri,
                "authorization_servers", List.of(issuerUri),
                "scopes_supported", List.of(
                        "mcp.read",
                        "transaction.read"
                ),
                "bearer_methods_supported", List.of("header")
        );
    }
}