package ng.clinicnow.backend.assistant;

import ng.clinicnow.backend.assistant.dto.ChatRequest;
import ng.clinicnow.backend.assistant.dto.ChatResponse;
import ng.clinicnow.backend.assistant.dto.HistoryItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AssistantService {

    @Value("${gemini.api-key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-2.0-flash}")
    private String model;

    @Value("${gemini.url:https://generativelanguage.googleapis.com/v1beta/models}")
    private String baseUrl;

    private String systemPrompt = "";
    private final RestClient restClient = RestClient.create();

    @PostConstruct
    public void init() {
        try {
            var resource = new ClassPathResource("ada_system_prompt.txt");
            systemPrompt = resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            systemPrompt = "You are Nurse Ada, a friendly Nigerian clinic assistant. Help patients with health questions and triage guidance.";
        }
    }

    public ChatResponse chat(ChatRequest request) {
        if (apiKey == null || apiKey.isBlank()) {
            return new ChatResponse(offlineFallback(request.message()), true);
        }
        try {
            return callGemini(request);
        } catch (Exception e) {
            return new ChatResponse(offlineFallback(request.message()), true);
        }
    }

    @SuppressWarnings("unchecked")
    private ChatResponse callGemini(ChatRequest request) {
        String url = baseUrl + "/" + model + ":generateContent?key=" + apiKey;

        List<Map<String, Object>> contents = new ArrayList<>();
        if (request.history() != null) {
            for (HistoryItem item : request.history()) {
                contents.add(Map.of(
                        "role", item.role(),
                        "parts", List.of(Map.of("text", item.content()))));
            }
        }
        contents.add(Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", request.message()))));

        Map<String, Object> body = Map.of(
                "system_instruction", Map.of(
                        "parts", List.of(Map.of("text", systemPrompt))),
                "contents", contents,
                "generationConfig", Map.of(
                        "maxOutputTokens", 300,
                        "temperature", 0.7));

        Map<String, Object> response = restClient.post()
                .uri(url)
                .header("Content-Type", "application/json")
                .body(body)
                .retrieve()
                .body(Map.class);

        var candidates = (List<Map<String, Object>>) response.get("candidates");
        var content = (Map<String, Object>) candidates.get(0).get("content");
        var parts = (List<Map<String, Object>>) content.get("parts");
        String reply = (String) parts.get(0).get("text");
        return new ChatResponse(reply.trim(), false);
    }

    private String offlineFallback(String message) {
        String lower = message.toLowerCase();

        if (containsAny(lower, "breathe", "breathing", "breath", "chest pain", "unconscious",
                "fitting", "seizure", "convulsion", "heavy bleeding", "stroke",
                "face drop", "can't speak", "stiff neck", "meningitis", "poison", "overdose")) {
            return "🔴 This sounds like an emergency. Abeg call 112 (Nigeria emergency) or Lagos 767 immediately. No wait — go now.\n\n"
                    + "This na guide only. If you no sure, abeg go hospital.";
        }

        if (containsAny(lower, "fever", "malaria", "vomit", "diarrhea", "diarrhoea", "pain",
                "infection", "wound", "swelling", "rash", "yellow eyes", "jaundice")) {
            return "🟡 This sounds like something that needs attention today. Please visit a clinic or join the ClinicNow queue — tap 'Join Queue' on your home screen.\n\n"
                    + "This na guide only. If you no sure, abeg go hospital.";
        }

        if (containsAny(lower, "pregnant", "antenatal", "baby", "kick", "labour", "contraction")) {
            return "🟡 For pregnancy concerns, abeg don't wait. Book an antenatal appointment or go to your nearest clinic today.\n\nThis na guide only. If you no sure, abeg go hospital.";
        }

        if (containsAny(lower, "queue", "join", "appointment", "book", "how", "login",
                "register", "payment", "pay", "video", "consult")) {
            return "I can help with that! Here's how:\n• Join queue → tap 'Join Queue' on the home screen\n• Book appointment → tap 'Appointments'\n• Video consult → tap 'Video Consult'\n\nAbeg let me know if you need more help.";
        }

        if (containsAny(lower, "hi", "hello", "hey", "good morning", "good afternoon", "how are you")) {
            return "Hello! I'm Nurse Ada 👋 I'm here to help with health questions and ClinicNow app guidance. How can I help you today?";
        }

        return "I'm Nurse Ada, your ClinicNow health assistant. I'm currently in offline mode so my answers are limited.\n\n"
                + "For health concerns, please tap 'Join Queue' to see a doctor. For emergencies, call 112.";
    }

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) return true;
        }
        return false;
    }
}