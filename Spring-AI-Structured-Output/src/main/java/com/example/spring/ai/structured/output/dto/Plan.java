package com.example.spring.ai.structured.output.dto;

public record Plan(String from,
                   String to,
                   String transport,
                   String activities) {
}
