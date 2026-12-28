package com.example.transactionmcp.config;

import com.example.transactionmcp.tool.TransactionTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpToolConfig {
    @Bean
    public ToolCallbackProvider transactionToolProvider(TransactionTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
