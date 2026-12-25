package com.example.controller;

import com.example.service.MultiModalityService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/multimodality")
public class MultiModalityController {

    private final MultiModalityService multiModalityService;

    @Value("classpath:sample.mp3")
    private Resource audioFile;

    public MultiModalityController(MultiModalityService multiModalityService) {
        this.multiModalityService = multiModalityService;
    }

    @GetMapping("/audio-to-text")
    public String convertAudioToText() {
        return multiModalityService.convertAudioToText(audioFile);
    }

    @GetMapping("/text-to-audio")
    public String convertTextToAudio(@RequestParam String text) throws Exception {
        return multiModalityService.convertTextToAudio(text);
    }

    @GetMapping("/text-to-image")
    public String generateImageFromText(@RequestParam String prompt) throws IOException {
        return multiModalityService.generateImageFromText(prompt);
    }
}
