package com.traffic.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final ObjectProvider<ChatClient.Builder> builderProvider;

    // Match the property configured by Spring AI in application.yml.
    @Value("${spring.ai.openai.api-key:}")
    private String apiKey;

    public AiController(ObjectProvider<ChatClient.Builder> builderProvider) {
        this.builderProvider = builderProvider;
    }

    @PostMapping("/ask")
    public Map<String, String> ask(@RequestBody(required = false) Map<String, String> body) {
        String question = body == null ? "" : body.getOrDefault("question", "").trim();

        if (question.isBlank()) {
            return Map.of("answer", "Please enter a question.");
        }

        if (apiKey == null || apiKey.isBlank() || "not-configured".equals(apiKey)) {
            return Map.of("answer",
                    "AI assistant is not configured. Add OPENAI_API_KEY to the Render backend environment. "
                    + "Traffic monitoring and signal simulation work without the AI assistant.");
        }

        try {
            ChatClient.Builder builder = builderProvider.getIfAvailable();
            if (builder == null) {
                return Map.of("answer", "The Spring AI chat client is unavailable. Check the AI dependency and configuration.");
            }

            String answer = builder.build()
                    .prompt()
                    .system("You are an educational smart traffic management assistant. "
                            + "Explain traffic analytics and signal recommendations. "
                            + "Never claim to control real traffic lights. Keep answers concise.")
                    .user(question)
                    .call()
                    .content();

            return Map.of("answer", answer == null ? "No response received from the AI provider." : answer);
        } catch (Exception exception) {
            // Avoid returning provider details, request metadata or secrets to the browser.
            return Map.of("answer",
                    "The AI provider request failed. Check the OpenAI API key, model availability and Render logs.");
        }
    }
}
