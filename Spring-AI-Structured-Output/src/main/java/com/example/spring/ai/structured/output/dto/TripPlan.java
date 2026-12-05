package com.example.spring.ai.structured.output.dto;

import java.util.List;

public record TripPlan(String destination,
                       String totalDays,
                       List<Plan> plans) {
}
