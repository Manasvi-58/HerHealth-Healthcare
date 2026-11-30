
package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import org.json.JSONArray;
import org.json.JSONObject;

import com.core2web.view.patient.DietSharedState;

public class GroqAIService {
    private static final String API_KEY = AppConfig.get("GROQ_API_KEY");
    private static final String CHAT_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    // Updated valid Groq model names
    private static final String DIET_MODEL = "openai/gpt-oss-20b"; 
    private static final String WORKOUT_MODEL = "openai/gpt-oss-20b"; // Fixed 400 error model

    private final HttpClient client;

    public GroqAIService() {
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }

    public static class AIResponse {
        public String title;
        public List<String> bullets = new ArrayList<>();
        public List<Suggestion> suggestions = new ArrayList<>();
        public String error;

        public static class Suggestion {
            public String emoji;
            public String name;
            public String info;

            public Suggestion(String emoji, String name, String info) {
                this.emoji = emoji;
                this.name = name;
                this.info = info;
            }
        }
    }

    public CompletableFuture<AIResponse> askAsync(String userQuestion, DietSharedState state) {
        return CompletableFuture.supplyAsync(() -> ask(userQuestion, state));
    }

    public AIResponse ask(String userQuestion, DietSharedState state) {
        AIResponse response = new AIResponse();
        try {
            String systemPrompt = buildSystemPrompt(state);
            String userPrompt = buildUserPrompt(userQuestion, state);

            JSONObject requestBody = new JSONObject();
            requestBody.put("model", DIET_MODEL);
            requestBody.put("temperature", 0.5);
            requestBody.put("max_tokens", 2000);
            
            JSONObject responseFormat = new JSONObject();
            responseFormat.put("type", "json_object");
            requestBody.put("response_format", responseFormat);

            JSONArray messages = new JSONArray();
            messages.put(new JSONObject().put("role", "system").put("content", systemPrompt));
            messages.put(new JSONObject().put("role", "user").put("content", userPrompt));
            requestBody.put("messages", messages);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(CHAT_API_URL))
                    .timeout(Duration.ofSeconds(45))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + API_KEY)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                    .build();

            HttpResponse<String> httpResponse = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (httpResponse.statusCode() != 200) {
                response.error = "API Error " + httpResponse.statusCode() + ": " + httpResponse.body();
                return response;
            }

            JSONObject json = new JSONObject(httpResponse.body());
            String content = json.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

            parseAIContent(content, response);

        } catch (Exception e) {
            response.error = "Failed to get AI response: " + e.getMessage();
            e.printStackTrace();
        }
        return response;
    }

    private void parseAIContent(String content, AIResponse response) {
        try {
            JSONObject obj = new JSONObject(content);
            response.title = obj.optString("title", "AI Recommendation");

            JSONArray bulletsArr = obj.optJSONArray("bullets");
            if (bulletsArr != null) {
                for (int i = 0; i < bulletsArr.length(); i++) {
                    response.bullets.add(bulletsArr.getString(i));
                }
            }

            JSONArray suggArr = obj.optJSONArray("suggestions");
            if (suggArr != null) {
                for (int i = 0; i < suggArr.length(); i++) {
                    JSONObject s = suggArr.getJSONObject(i);
                    response.suggestions.add(new AIResponse.Suggestion(
                            s.optString("emoji", "🍽"),
                            s.optString("name", ""),
                            s.optString("info", "")
                    ));
                }
            }
        } catch (Exception e) {
            response.error = "Failed to parse AI JSON: " + e.getMessage();
        }
    }

    private String buildSystemPrompt(DietSharedState state) {
        return "You are HerHealth AI, a certified women's nutrition and diet coach specializing in " +
                "Indian diets and women's health conditions (PCOS, PCOD, Thyroid, Anemia, hormonal balance). " +
                "\n\nSTRICT RULES:\n" +
                "1. ALWAYS respond in valid JSON only. Do not output reasoning or markdown.\n" +
                "2. Personalize every answer to the user's diet profile provided below.\n" +
                "3. Suggest healthy Indian foods (Indian names, Indian cuisine).\n" +
                "4. Keep bullets short (max 15 words each), actionable, and clear.\n" +
                "5. Never prescribe medicine. Educational tone only.\n" +
                "6. Respect dietary restrictions strictly (veg/vegan/allergies/dislikes).\n" +
                "7. Provide EXACTLY 4 food suggestions with realistic macros.\n" +
                "8. Provide 3-4 bullet points with practical tips.\n" +
                "\nOUTPUT JSON SCHEMA (exact format):\n" +
                "{\n" +
                "  \"title\": \"short response title (max 10 words)\",\n" +
                "  \"bullets\": [\"tip 1\", \"tip 2\", \"tip 3\"],\n" +
                "  \"suggestions\": [\n" +
                "    {\"emoji\": \"🥘\", \"name\": \"Food name\", \"info\": \"XXX kcal · XX g protein · key nutrient\"},\n" +
                "    {\"emoji\": \"🥗\", \"name\": \"Food name\", \"info\": \"XXX kcal · XX g protein · key nutrient\"},\n" +
                "    {\"emoji\": \"🍲\", \"name\": \"Food name\", \"info\": \"XXX kcal · XX g protein · key nutrient\"},\n" +
                "    {\"emoji\": \"🥣\", \"name\": \"Food name\", \"info\": \"XXX kcal · XX g protein · key nutrient\"}\n" +
                "  ]\n" +
                "}";
    }

    private String buildUserPrompt(String question, DietSharedState state) {
        StringBuilder profile = new StringBuilder();
        profile.append("USER DIET PROFILE:\n");
        profile.append("- Name: ").append(safeGet(state, "getName", "Ananya Sharma")).append("\n");
        profile.append("- Age: ").append(safeGet(state, "getAge", "26")).append("\n");
        profile.append("- Health Conditions: ").append(safeGet(state, "getConditions", "PCOS, Thyroid disorder")).append("\n");
        profile.append("- Goal: ").append(safeGet(state, "getGoal", "Balance hormones (PCOS/PCOD)")).append("\n");
        profile.append("- Diet Type: ").append(safeGet(state, "getDietType", "Vegetarian")).append("\n");
        profile.append("- Allergies/Restrictions: ").append(safeGet(state, "getRestrictions", "None")).append("\n");
        profile.append("- Activity Level: ").append(safeGet(state, "getActivityLevel", "Moderate")).append("\n");
        profile.append("- Preferred Cuisine: Indian\n");
        
        profile.append("\nUSER QUESTION: ").append(question).append("\n");
        profile.append("Respond immediately with JSON matching the schema.");
        
        return profile.toString();
    }

    private String safeGet(DietSharedState state, String getterName, String defaultVal) {
        if (state == null) return defaultVal;
        try {
            var method = state.getClass().getMethod(getterName);
            Object val = method.invoke(state);
            if (val != null && !val.toString().isBlank()) {
                return val.toString();
            }
        } catch (Exception ignored) {}
        return defaultVal;
    }

    public static AIPlan analyseAndGeneratePlan(String problem, Set<String> conditions, String energy, String fitnessLevel, String time) {
        AIPlan plan = new AIPlan();
        try {
            String systemPrompt = "You are an expert female yoga therapist and personal fitness coach. " +
                    "Generate a personalized exercise plan. " +
                    "You MUST respond ONLY with a valid JSON object matching this schema:\n" +
                    "{\n" +
                    "  \"summary\": \"Direct physiological insight addressing their problem and conditions (max 30 words).\",\n" +
                    "  \"exercises\": [\n" +
                    "    {\n" +
                    "      \"emoji\": \"🧘‍♀️\",\n" +
                    "      \"name\": \"Name of Yoga Pose or Exercise\",\n" +
                    "      \"description\": \"Action step on how to perform it safely.\",\n" +
                    "      \"duration\": \"4 min\",\n" +
                    "      \"category\": \"Yoga\",\n" +
                    "      \"targetArea\": \"Pelvic Area\"\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}";

            String userPrompt = String.format(
                    "User Problem: %s\nConditions: %s\nEnergy Today: %s\nFitness Level: %s\nTime Available: %s\n" +
                    "Generate 4 safe, beneficial workout exercises tailored for women.",
                    problem, String.join(", ", conditions), energy, fitnessLevel, time
            );

            JSONObject requestBody = new JSONObject();
            requestBody.put("model", WORKOUT_MODEL);
            requestBody.put("temperature", 0.5);
            requestBody.put("max_tokens", 1000);
            
            JSONObject responseFormat = new JSONObject();
            responseFormat.put("type", "json_object");
            requestBody.put("response_format", responseFormat);

            JSONArray messages = new JSONArray();
            messages.put(new JSONObject().put("role", "system").put("content", systemPrompt));
            messages.put(new JSONObject().put("role", "user").put("content", userPrompt));
            requestBody.put("messages", messages);

            HttpClient httpClient = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(CHAT_API_URL))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + API_KEY)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JSONObject jsonResponse = new JSONObject(response.body());
                String rawContent = jsonResponse.getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content");

                JSONObject planJson = new JSONObject(rawContent);
                plan.summary = planJson.optString("summary", "Custom yoga and movement plan curated for your profile.");
                
                JSONArray exArray = planJson.getJSONArray("exercises");
                for (int i = 0; i < exArray.length(); i++) {
                    JSONObject exObj = exArray.getJSONObject(i);
                    AIPlan.Exercise exercise = new AIPlan.Exercise(
                            exObj.optString("emoji", "🧘‍♀️"),
                            exObj.optString("name", "Target Pose"),
                            exObj.optString("description", "Perform with deep regular breathing."),
                            exObj.optString("duration", "4 min"),
                            exObj.optString("category", "Yoga"),
                            exObj.optString("targetArea", "Full Body")
                    );
                    plan.exercises.add(exercise);
                }
            } else {
                System.err.println("Groq API returned HTTP " + response.statusCode() + " - " + response.body());
                return getFallbackPlan(problem);
            }
        } catch (Exception e) {
            System.err.println("Groq AI Error: " + e.getMessage());
            return getFallbackPlan(problem);
        }
        return plan;
    }

    private static AIPlan getFallbackPlan(String problem) {
        AIPlan plan = new AIPlan();
        plan.summary = "A gentle, restorative sequence curated for " + problem + " to balance energy and reduce stress.";
        plan.exercises.add(new AIPlan.Exercise("🧘‍♀️", "Supta Baddha Konasana", "Lie down, soles of feet together, knees open. Helps pelvic circulation.", "5 min", "Yoga", "Pelvic Area"));
        plan.exercises.add(new AIPlan.Exercise("🧘‍♀️", "Cat-Cow Stretch", "Inhale arching back, exhale rounding spine on all fours.", "5 min", "Yoga", "Spine & Neck"));
        plan.exercises.add(new AIPlan.Exercise("🧘‍♀️", "Balasana (Child's Pose)", "Kneel, sit back on heels, forehead to floor for relaxation.", "5 min", "Yoga", "Lower Back"));
        return plan;
    }
}
