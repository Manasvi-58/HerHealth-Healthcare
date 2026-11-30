package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;

import java.net.URI;
import java.net.http.*;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import com.google.gson.*;

public class AIService {

    // ============ GROQ API CONFIG ============
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String GROQ_API_KEY = AppConfig.get("GROQ_API_KEY"); // <-- Replace
    private static final String GROQ_MODEL = "openai/gpt-oss-20b";

    private static final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    // ============ MAIN ANALYSE METHOD ============
    public static CompletableFuture<AIResponse> analyseAndSuggest(
            String userProblem,
            Set<String> conditions,
            String energyLevel,
            String fitnessLevel,
            int timeAvailableMinutes
    ) {
        String systemPrompt = buildSystemPrompt();
        String userPrompt = buildUserPrompt(userProblem, conditions, energyLevel, fitnessLevel, timeAvailableMinutes);

        return callGroqAPI(systemPrompt, userPrompt).thenApply(AIService::parseAIResponse);
    }

    // ============ SYSTEM PROMPT ============
    private static String buildSystemPrompt() {
        return """
            You are an expert AI Yoga & Fitness Coach specializing in women's health conditions 
            including PCOS, PCOD, Thyroid disorders, Anemia, and general wellness.
            
            STRICT RULES:
            1. Only suggest exercises that are SAFE for the user's conditions.
            2. Never suggest high-intensity exercises for low energy or beginner users.
            3. Always include warm-up and cool-down in the time allocation.
            4. For Anemia patients: avoid inversions and heavy exertion.
            5. For Thyroid patients: include neck-safe movements and stimulation poses.
            6. For PCOS/PCOD: focus on hormone-balancing, insulin-sensitivity exercises.
            7. Always add a medical disclaimer.
            8. Fit ALL exercises within the user's available time.
            9. Suggest a mix of yoga poses and gym/bodyweight exercises when appropriate.
            10. Each exercise must include: name, type (yoga/gym/breathing), duration or reps, 
                benefits specific to user's condition, difficulty level, and a detailed 
                description of how to perform it.
            
            RESPONSE FORMAT (strict JSON):
            {
              "summary": "Brief personalized analysis of user's situation",
              "totalDuration": <minutes as integer>,
              "exercises": [
                {
                  "name": "Exercise name",
                  "type": "yoga" | "gym" | "breathing" | "cardio" | "stretching",
                  "emoji": "relevant emoji",
                  "duration": "e.g. 3 min or 3 sets × 12 reps",
                  "benefits": "specific benefits for user's conditions",
                  "difficulty": "Beginner" | "Intermediate" | "Advanced",
                  "description": "Step by step how to perform",
                  "imageSearchTerm": "exact yoga pose or exercise name for image search"
                }
              ],
              "warnings": ["any condition-specific warnings"],
              "disclaimer": "Medical disclaimer text",
              "youtubeSearchTerms": ["search term 1", "search term 2", "search term 3"]
            }
            
            ONLY respond with valid JSON. No markdown, no extra text.
            """;
    }

    // ============ USER PROMPT ============
    private static String buildUserPrompt(
            String problem, Set<String> conditions,
            String energy, String fitness, int time
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append("USER PROFILE:\n");
        sb.append("- Main Problem: ").append(problem.isEmpty() ? "General fitness" : problem).append("\n");
        sb.append("- Medical Conditions: ").append(conditions.isEmpty() ? "None specified" : String.join(", ", conditions)).append("\n");
        sb.append("- Energy Level Today: ").append(energy).append("\n");
        sb.append("- Fitness Level: ").append(fitness).append("\n");
        sb.append("- Time Available: ").append(time).append(" minutes\n\n");
        sb.append("Please create a personalized yoga and fitness routine that fits within ");
        sb.append(time).append(" minutes, considering all my conditions and current energy level.");
        sb.append("\nProvide the response in the exact JSON format specified.");
        return sb.toString();
    }

    // ============ GROQ API CALL ============
    private static CompletableFuture<String> callGroqAPI(String systemPrompt, String userPrompt) {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", GROQ_MODEL);
        requestBody.addProperty("temperature", 0.7);
        requestBody.addProperty("max_tokens", 3000);

        JsonArray messages = new JsonArray();

        JsonObject sysMsg = new JsonObject();
        sysMsg.addProperty("role", "system");
        sysMsg.addProperty("content", systemPrompt);
        messages.add(sysMsg);

        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", userPrompt);
        messages.add(userMsg);

        requestBody.add("messages", messages);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GROQ_API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + GROQ_API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .timeout(Duration.ofSeconds(60))
                .build();

        return httpClient.sendAsync(request, BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new RuntimeException("Groq API Error [" + response.statusCode() + "]: " + response.body());
                    }
                    return response.body();
                });
    }

    // ============ PARSE AI RESPONSE ============
    private static AIResponse parseAIResponse(String rawResponse) {
        try {
            JsonObject root = JsonParser.parseString(rawResponse).getAsJsonObject();
            JsonArray choices = root.getAsJsonArray("choices");
            String content = choices.get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString();

            content = content.trim();
            if (content.startsWith("```json")) {
                content = content.substring(7);
            }
            if (content.startsWith("```")) {
                content = content.substring(3);
            }
            if (content.endsWith("```")) {
                content = content.substring(0, content.length() - 3);
            }
            content = content.trim();

            JsonObject data = JsonParser.parseString(content).getAsJsonObject();

            AIResponse response = new AIResponse();
            response.summary = getStringOrDefault(data, "summary", "Personalized routine generated.");
            response.totalDuration = data.has("totalDuration") ? data.get("totalDuration").getAsInt() : 20;
            response.disclaimer = getStringOrDefault(data, "disclaimer",
                    "Exercise guidance is educational. Consult your doctor before starting any new routine.");

            // Parse exercises
            if (data.has("exercises") && data.get("exercises").isJsonArray()) {
                JsonArray exArr = data.getAsJsonArray("exercises");
                for (JsonElement el : exArr) {
                    JsonObject exObj = el.getAsJsonObject();
                    ExerciseItem item = new ExerciseItem();
                    item.name = getStringOrDefault(exObj, "name", "Exercise");
                    item.type = getStringOrDefault(exObj, "type", "yoga");
                    item.emoji = getStringOrDefault(exObj, "emoji", "🧘");
                    item.duration = getStringOrDefault(exObj, "duration", "3 min");
                    item.benefits = getStringOrDefault(exObj, "benefits", "General wellness");
                    item.difficulty = getStringOrDefault(exObj, "difficulty", "Beginner");
                    item.description = getStringOrDefault(exObj, "description", "");
                    item.imageSearchTerm = getStringOrDefault(exObj, "imageSearchTerm", item.name);
                    response.exercises.add(item);
                }
            }

            // Parse warnings
            if (data.has("warnings") && data.get("warnings").isJsonArray()) {
                for (JsonElement w : data.getAsJsonArray("warnings")) {
                    response.warnings.add(w.getAsString());
                }
            }

            // Parse YouTube search terms
            if (data.has("youtubeSearchTerms") && data.get("youtubeSearchTerms").isJsonArray()) {
                for (JsonElement yt : data.getAsJsonArray("youtubeSearchTerms")) {
                    response.youtubeSearchTerms.add(yt.getAsString());
                }
            }

            return response;

        } catch (Exception e) {
            e.printStackTrace();
            AIResponse fallback = new AIResponse();
            fallback.summary = "Error parsing AI response. Please try again.";
            fallback.disclaimer = "⚠ Could not generate routine. Try again.";
            return fallback;
        }
    }

    private static String getStringOrDefault(JsonObject obj, String key, String defaultVal) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : defaultVal;
    }

    // ============ DATA CLASSES ============
    public static class AIResponse {
        public String summary = "";
        public int totalDuration = 0;
        public List<ExerciseItem> exercises = new ArrayList<>();
        public List<String> warnings = new ArrayList<>();
        public String disclaimer = "";
        public List<String> youtubeSearchTerms = new ArrayList<>();
    }

    public static class ExerciseItem {
        public String name = "";
        public String type = "";
        public String emoji = "";
        public String duration = "";
        public String benefits = "";
        public String difficulty = "";
        public String description = "";
        public String imageSearchTerm = "";
    }
}
