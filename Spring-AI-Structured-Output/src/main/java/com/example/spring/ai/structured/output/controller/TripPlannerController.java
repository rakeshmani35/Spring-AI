package com.example.spring.ai.structured.output.controller;

import com.example.spring.ai.structured.output.dto.TripPlan;
import com.example.spring.ai.structured.output.service.TripPlannerService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trips")
public class TripPlannerController {


    private final TripPlannerService tripPlannerService;

    public TripPlannerController(TripPlannerService openAIChatService) {
        this.tripPlannerService = openAIChatService;
    }


    @GetMapping("/trip-plan")
    public TripPlan getTripPlan(@RequestParam String message) {
        return tripPlannerService.getTripPlan(message);
    }

    @GetMapping("/complete-trip-plan")
    public List<TripPlan> getCompleteTripPlan(@RequestParam String message) {
        return tripPlannerService.getCompleteTripPlan(message);
    }

    @GetMapping("/trip-spots")
    public List<String> getTripSpots(@RequestParam String message) {
        return tripPlannerService.getTripSpots(message);
    }

    @GetMapping("/trip-guide")
    public Map<String, Object> getTripGuide(@RequestParam String message) {
        return tripPlannerService.getTripGuide(message);
    }

}