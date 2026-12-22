package com.example.springAI.mcp.client.config;

import org.springframework.ai.mcp.customizer.McpSyncClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class McpClientConfig {

    @Bean
    public McpSyncClientCustomizer mcpSyncClientCustomizer() {

        return (name, spec) -> spec
                .initializationTimeout(Duration.ofMinutes(10));
    }
}