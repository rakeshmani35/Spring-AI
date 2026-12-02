package com.example.Spring_AI_LLM_OpenAI.controller;

import com.example.Spring_AI_LLM_OpenAI.service.MultiModelChatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/multi-model/api")
public class MultiModelChatController {

    private final MultiModelChatService multiModelChatService;

    public MultiModelChatController(MultiModelChatService multiModelChatService) {
        this.multiModelChatService = multiModelChatService;
    }

    @GetMapping("/chat/openai")
    public String chatWithOpenAI(@RequestParam("message") String message) {
        System.out.println("Received message for OpenAI: " + message);
        return multiModelChatService.chatWithOpenAI(message);
    }

    @GetMapping("/chat/ollama")
    public String chatWithOllama(@RequestParam("message") String message) {
        System.out.println("Received message for Ollama: " + message);
        return multiModelChatService.chatWithOllama(message);
    }
}
