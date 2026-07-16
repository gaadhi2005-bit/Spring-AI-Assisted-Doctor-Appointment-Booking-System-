package com.example.Firstproject.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class TriageAiService {

    @Value("${groq.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, String> analyzeSymptoms(String symptomText) {
        try {
            String prompt = "You are a medical triage assistant. Analyze the patient symptoms and respond ONLY in this exact JSON format with no extra text, no markdown, no backticks:\n" +
                    "{\"suggestedSpecialist\": \"General Physician\", \"urgency\": \"Routine\", \"aiSummary\": \"summary here\", \"isEmergency\": \"false\"}\n" +
                    "Rules:\n" +
                    "suggestedSpecialist must be one of: General Physician, ENT, Cardiologist, Dermatologist, Orthopedic, Neurologist, Gastroenterologist\n" +
                    "urgency must be one of: Routine, Urgent, Emergency\n" +
                    "isEmergency must be true only if chest pain or difficulty breathing or severe bleeding or unconscious\n" +
                    "Patient symptoms: " + symptomText;

            String url = "https://api.groq.com/openai/v1/chat/completions";

            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "llama-3.1-8b-instant");
            requestBody.put("messages", List.of(message));
            requestBody.put("temperature", 0.1);
            requestBody.put("max_tokens", 200);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
            Map<String, Object> choiceMessage = (Map<String, Object>) choices.get(0).get("message");
            String jsonText = (String) choiceMessage.get("content");

            jsonText = jsonText.replaceAll("```json", "").replaceAll("```", "").trim();

            Map<String, String> result = new HashMap<>();
            String cleaned = jsonText.replace("{", "").replace("}", "").trim();
            for (String line : cleaned.split(",")) {
                String[] keyValue = line.split(":", 2);
                if (keyValue.length == 2) {
                    String key = keyValue[0].trim().replace("\"", "").trim();
                    String value = keyValue[1].trim().replace("\"", "").trim();
                    result.put(key, value);
                }
            }

            if (!result.containsKey("suggestedSpecialist")) {
                return fallback();
            }
            return result;

        } catch (Exception e) {
            System.out.println("=== GROQ ERROR: " + e.getMessage() + " ===");
            return fallback();
        }
    }

    private Map<String, String> fallback() {
        Map<String, String> fallback = new HashMap<>();
        fallback.put("suggestedSpecialist", "General Physician");
        fallback.put("urgency", "Routine");
        fallback.put("aiSummary", "Patient reported symptoms. Please consult doctor for proper diagnosis.");
        fallback.put("isEmergency", "false");
        return fallback;
    }
}
