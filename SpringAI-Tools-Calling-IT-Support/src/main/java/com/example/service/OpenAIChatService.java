package com.example.service;

import com.example.tools.ITSupportTicketTool;
import com.example.tools.RealtimeDataTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class OpenAIChatService {

    private final ChatClient chatClient;

    private final RealtimeDataTool realtimeDataTool;

    private final ITSupportTicketTool itSupportTicketTool;

    public OpenAIChatService(ChatClient chatClient,
                             RealtimeDataTool realtimeDataTool,
                             ITSupportTicketTool itSupportTicketTool) {
        this.chatClient = chatClient;
        this.realtimeDataTool = realtimeDataTool;
        this.itSupportTicketTool = itSupportTicketTool;
    }


    public String askToAI(String message) {
        return chatClient
                .prompt(message)
                .system("""
                        You are an IT support assistant.
                        Helps users create, update, and manage support tickets.
                        Extract details like email, issue and ticket id from user input.
                        """)
                .tools(realtimeDataTool, itSupportTicketTool) // for demo purposes, added this place or can add it in the ChatClientConfig.java as default tool
                .call()
                .content();
    }

}
