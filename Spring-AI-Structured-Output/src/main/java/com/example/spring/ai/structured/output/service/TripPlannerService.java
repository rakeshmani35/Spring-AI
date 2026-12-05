package com.example.spring.ai.structured.output.service;

import com.example.spring.ai.structured.output.dto.TripPlan;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.converter.MapOutputConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Service
public class TripPlannerService {

    private final ChatClient chatClient;

    @Value("classpath:prompt/trip-guide-template.st")
    private Resource tripGuideTemplate;

    public TripPlannerService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }


    // Synchronous response from the AI model
    // This method sends a message to the AI model and returns the response as a String.
    // It uses the ChatOptions to specify the model, temperature, and max tokens for the response.
    public TripPlan getTripPlan(String message) {
        return chatClient
                .prompt()// or if use prompt(message), then user(message) not needed
                .system(tripGuideTemplate) // Use the system message to provide the trip guide template
                .user(message)
                .call()
//                .entity(new BeanOutputConverter<>(TripPlan.class)); // this is also works, but the below is more concise
                .entity(TripPlan.class);
    }

    public List<String> getTripSpots(String message) {
        return chatClient
                .prompt()// or if use prompt(message), then user(message) not needed
                .user(message)
                .call()
                .entity(new ListOutputConverter());
    }

    public Map<String, Object> getTripGuide(String message) {
        return chatClient
                .prompt()// or if use prompt(message), then user(message) not needed
                .user(message)
                .call()
                .entity(new MapOutputConverter());
    }

    public List<TripPlan> getCompleteTripPlan(String message) {
        return chatClient
                .prompt()// or if use prompt(message), then user(message) not needed
                .user(message)
                .call()
                .entity(new ParameterizedTypeReference<List<TripPlan>>() {});
    }

}