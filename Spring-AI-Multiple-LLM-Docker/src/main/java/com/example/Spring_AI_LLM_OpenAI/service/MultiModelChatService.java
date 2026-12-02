package com.example.Spring_AI_LLM_OpenAI.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class MultiModelChatService {

    private final ChatClient openAIChatClient;
    private final ChatClient ollamaChatClient;

    public MultiModelChatService(ChatClient openAIChatClient,
                                 ChatClient ollamaChatClient) {
        this.openAIChatClient = openAIChatClient;
        this.ollamaChatClient = ollamaChatClient;
    }

    public String chatWithOpenAI(String message) {
        System.out.println("Chatting with OpenAI LLM: " + message);
        return openAIChatClient
                .prompt(message)
                .call()
                .content();
    }

    public String chatWithOllama(String message) {
        System.out.println("Chatting with Ollama LLM: " + message);
        return ollamaChatClient
                .prompt(message)
                .call()
                .content();
    }
}
