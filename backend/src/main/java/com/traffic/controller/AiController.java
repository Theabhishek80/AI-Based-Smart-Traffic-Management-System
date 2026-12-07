package com.traffic.controller;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/ai")
public class AiController {
    private final ObjectProvider<ChatClient.Builder> builderProvider;
    @Value("${app.openai-api-key:}") private String apiKey;
    public AiController(ObjectProvider<ChatClient.Builder> p){this.builderProvider=p;}
    @PostMapping("/ask") public Map<String,String> ask(@RequestBody Map<String,String> body) {
        String question=body.getOrDefault("question","");
        if(question.isBlank()) return Map.of("answer","Please enter a question.");
        if(apiKey.isBlank()) return Map.of("answer","AI assistant is not configured. Add OPENAI_API_KEY to the backend environment and restart the service. Traffic monitoring and signal simulation work without AI.");
        try {
            ChatClient client=builderProvider.getObject().build();
            String answer=client.prompt()
                .system("You are an educational smart traffic management assistant. Explain traffic analytics and signal recommendations. Never claim to control real traffic lights. Keep answers concise.")
                .user(question).call().content();
            return Map.of("answer",answer==null?"No response received.":answer);
        } catch(Exception ex) {
            return Map.of("answer","AI service error: "+ex.getMessage());
        }
    }
}
