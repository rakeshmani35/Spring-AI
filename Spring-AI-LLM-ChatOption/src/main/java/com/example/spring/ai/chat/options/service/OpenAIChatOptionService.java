package com.example.spring.ai.chat.options.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class OpenAIChatOptionService {

    private final ChatClient chatClient;

    public OpenAIChatOptionService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }


    // Synchronous response from the AI model
    // This method sends a message to the AI model and returns the response as a String.
    // It uses the ChatOptions to specify the model, temperature, and max tokens for the response.
    public String askToAI(String message) {
        ChatOptions chatOptions = ChatOptions.builder()
                .model("gpt-4o-mini")
                .temperature(0.3) // Set the temperature to control the randomness of the response
                .maxTokens(400) // Set the maximum number of tokens for the response
                .frequencyPenalty(0.7) // Set the frequency penalty to reduce repetition in the response
                .presencePenalty(0.7) // Set the presence penalty to reduce the likelihood of the model introducing new topics
                .stopSequences(List.of("}")) // Set the stop sequences to indicate when the model should stop generating text
//                .topK(50) // Set the top-k sampling to limit the number of tokens considered for each step of generation
                .topP(0.5) // Set the top-p sampling to limit the cumulative probability of tokens considered for each step of generation
                .build();
        return chatClient
                .prompt(message)
                .options(chatOptions)
                .call()
                .content();

    }

    // Streaming response from the AI model
    // This method sends a message to the AI model and returns a Flux<String> that emits the response as it is generated.
    public Flux<String> askToAIStream(String message) {
        return chatClient
                .prompt(message)
                .stream()
                .content();

    }
}