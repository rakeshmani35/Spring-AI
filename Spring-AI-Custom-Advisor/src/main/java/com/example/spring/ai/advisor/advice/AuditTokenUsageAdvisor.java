package com.example.spring.ai.advisor.advice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;


public class AuditTokenUsageAdvisor implements CallAdvisor {

    Logger logger = LoggerFactory.getLogger(AuditTokenUsageAdvisor.class);

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        // call the next advisor/LLM in the chain
        ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(chatClientRequest);

        ChatResponse chatResponse = chatClientResponse.chatResponse();
        if (chatResponse != null) {
            ChatResponseMetadata metadata = chatResponse.getMetadata();
            Usage usage = metadata.getUsage();

            //Audit the token usage here
            if (usage != null) {

                // extract(i/p, o/p, total token) log/store as per needs
                int promptTokens = usage.getPromptTokens();
                int outputTokens = usage.getCompletionTokens();
                int totalTokens = usage.getTotalTokens();

                // log those details
                logger.info("Token Usage - Prompt Tokens: {}, Output Tokens: {}, Total Tokens: {}",
                        promptTokens, outputTokens, totalTokens);
            }
        }

        return chatClientResponse;
    }

    @Override
    public String getName() {
        return "AuditTokenUsageAdvisor";
    }

    @Override
    public int getOrder() {
        return 1;
    }
}
