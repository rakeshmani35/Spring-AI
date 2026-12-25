package com.example.service;

import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImageOptions;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

@Service
public class MultiModalityService {


    // convert voice/ audio / speech -> text
    private final OpenAiAudioTranscriptionModel audioTranscriptionModel;

    // convert Text -> Audio
    private final OpenAiAudioSpeechModel audioSpeechModel;

    // convert Text -> Image
    private final ImageModel imageModel;

    public MultiModalityService(OpenAiAudioTranscriptionModel audioTranscriptionModel,
                                OpenAiAudioSpeechModel audioSpeechModel,
                                ImageModel imageModel) {
        this.audioTranscriptionModel = audioTranscriptionModel;
        this.audioSpeechModel = audioSpeechModel;
        this.imageModel = imageModel;
    }

    // convert voice/ audio / speech -> text

    public String convertAudioToText(Resource audioFile){
        return audioTranscriptionModel.call(audioFile);
    }

    // convert Text -> Audio

    public String convertTextToAudio(String textInput) throws IOException {
        OpenAiAudioSpeechOptions options=OpenAiAudioSpeechOptions
                .builder()
                .voice(OpenAiAudioApi.SpeechRequest.Voice.SHIMMER)
                .build();
        byte[] audioContentBytes = audioSpeechModel
                .call(new TextToSpeechPrompt(textInput, options))
                .getResult().getOutput();
        Path audioPath= Path.of("Spring-AI-Multimodality/src/main/resources/ai_generated_audio.mp3");
        Files.write(audioPath, audioContentBytes);
        return "Audio generated and saved to: " + audioPath.toAbsolutePath();
    }

    // convert Text -> Image
//    public String generateImageFromText(String input){
//        ImageOptions options= OpenAiImageOptions.builder()
//                .quality("hd")
//                .style("natural")
//                .height(1024)
//                .width(1024)
//                .user("basant")
//                .responseFormat("url")
//                .build();
//
//         return imageModel.call(new ImagePrompt(input,options))
//                 .getResult()
//                 .getOutput()
//                 .getUrl();
//    }

    public String generateImageFromText(String input) throws IOException {

        ImageOptions options = OpenAiImageOptions.builder()
                .model("gpt-image-2.5-flare")
                .quality("high")
                .height(1024)
                .width(1024)
                .build();

        // Generate image
        String base64Image = imageModel
                .call(new ImagePrompt(input, options))
                .getResult()
                .getOutput()
                .getB64Json();

        // Convert Base64 into byte array
        byte[] imageBytes = Base64.getDecoder().decode(base64Image);

        // Define image path
        Path imagePath = Path.of(
                "Spring-AI-Multimodality/src/main/resources/ai_generated_image.png"
        );

        // Create directory if it does not exist
        Files.createDirectories(imagePath.getParent());

        // Save image
        Files.write(imagePath, imageBytes);

        return "Image generated and saved to: "
                + imagePath.toAbsolutePath();
    }
}
