
package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;

import com.core2web.view.patient.DietSharedState;
import com.core2web.view.patient.DietSharedState.MealData;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class DietPlanAIService {

    private static final String API_KEY = AppConfig.get("GROQ_API_KEY");
    private static final String CHAT_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    // Fixed model (JSON mode supported)
    private static final String MODEL = "openai/gpt-oss-20b";

    private final HttpClient client;

    public DietPlanAIService() {
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }

    public static class PlanResult {
        public List<MealData> meals = new ArrayList<>();
        public String planSummary = "";

        public int totalCalories;
        public int totalProtein;
        public int totalFibre;
        public int totalSugar;
        public double totalIron;

        public int targetCalories = 2080;
        public int targetProtein = 89;
        public int targetFibre = 32;
        public int targetSugar = 20;
        public double targetIron = 32.0;
    }

    public PlanResult generatePlan(DietSharedState state) throws Exception {
        if (state == null) {
            throw new IllegalArgumentException("Diet profile is missing.");
        }

        String prompt = buildPrompt(state);

        System.out.println("\n========== DIET AI REQUEST ==========");
        System.out.println("Model: " + MODEL);
        System.out.println("Prompt length: " + prompt.length());
        System.out.println("======================================\n");

        String aiJson = callGroqAPI(prompt);
        return parseAIResponse(aiJson);
    }

    private String buildPrompt(DietSharedState state) {
        String conditions = emptyToNone(state.getSelectedConditions());
        String cuisines = emptyToNone(state.getSelectedCuisines());
        if ("None".equalsIgnoreCase(cuisines)) {
            cuisines = "Mixed Indian";
        }

        String allergies = emptyToNone(state.getSelectedAllergies());
        String dislikes = (state.getDislikedFoods() == null || state.getDislikedFoods().isBlank())
                ? "None"
                : state.getDislikedFoods();

        int mealsCount = extractMealsCount(state.getMealsPerDay());
        String mealOrder = getMealOrder(mealsCount);

        return """
                You are an expert Indian dietitian specializing in women's health.

                Create a personalized ONE-DAY Indian diet plan.

                USER PROFILE:
                Name: %s
                Age: %s years
                Height: %s cm
                Weight: %s kg
                Activity Level: %s
                Health Conditions: %s
                Food Preference: %s
                Preferred Cuisines: %s
                Meals Per Day: %d
                Allergies: %s
                Disliked Foods: %s
                Goal: %s

                DIET RULES:
                1. Never include foods listed in Allergies.
                2. Never include foods listed in Disliked Foods.
                3. Strictly respect the Food Preference.
                4. Use realistic Indian foods.
                5. For PCOS or PCOD prefer high protein, high fibre and low GI foods.
                6. For anemia include iron-rich foods.
                7. For thyroid avoid excessive raw cruciferous vegetables and soy.
                8. Generate exactly %d meals.
                9. Follow this meal order: %s
                10. Every meal must have exactly two swap options.
                11. Give reasonable approximate nutritional values.
                12. Keep the plan practical and affordable.

                IMPORTANT:
                Return ONLY ONE VALID JSON OBJECT.
                Do not write markdown, explanations, comments, or text outside JSON.

                JSON STRUCTURE:
                {
                  "planSummary": "short summary",
                  "targetCalories": 2080,
                  "targetProtein": 89,
                  "targetFibre": 32,
                  "targetIron": 32,
                  "targetSugar": 20,
                  "totalSugar": 16,
                  "meals": [
                    {
                      "type": "Breakfast",
                      "emoji": "🍳",
                      "time": "8:00 AM",
                      "name": "Moong dal chilla",
                      "portion": "2 chillas",
                      "why": "High protein and fibre",
                      "calories": "300 kcal",
                      "protein": "18 g",
                      "fibre": "6 g",
                      "iron": "3 mg",
                      "swap": "Vegetable poha · Besan chilla"
                    }
                  ]
                }

                Generate exactly %d meal objects in the meals array.
                """.formatted(
                safe(state.getUserName()),
                safe(state.getUserAge()),
                safe(state.getUserHeight()),
                safe(state.getUserWeight()),
                safe(state.getActivityLevel()),
                conditions,
                safe(state.getFoodPreference()),
                cuisines,
                mealsCount,
                allergies,
                dislikes,
                safe(state.getUserGoal()),
                mealsCount,
                mealOrder,
                mealsCount);
    }

    private String callGroqAPI(String prompt) throws Exception {

        String key = AppConfig.get("GROQ_API_KEY");

        if (key == null || key.isBlank()) {
            key = API_KEY;
        }

        if (key == null || key.isBlank()) {
            throw new RuntimeException(
                    "GROQ_API_KEY is missing.\n" +
                            "Please set a valid Groq API key.");
        }

        JSONObject body = new JSONObject()
                .put("model", MODEL)
                .put("temperature", 0.5)
                .put("max_tokens", 3500)
                .put("response_format",
                        new JSONObject().put("type", "json_object"))
                .put("messages",
                        new JSONArray()
                                .put(new JSONObject()
                                        .put("role", "system")
                                        .put("content",
                                                "You are a dietitian API. " +
                                                        "Return valid JSON only."))
                                .put(new JSONObject()
                                        .put("role", "user")
                                        .put("content", prompt)));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(CHAT_API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + key)
                .timeout(Duration.ofSeconds(60))
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        System.out.println("➡️ Calling Groq...");
        System.out.println("Model: " + MODEL);

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString());

        System.out.println("⬅️ Groq Status: " + response.statusCode());

        if (response.statusCode() != 200) {

            System.err.println("========== GROQ ERROR ==========");
            System.err.println(response.body());
            System.err.println("================================");

            throw new RuntimeException(
                    "Groq API error " +
                            response.statusCode() +
                            ": " +
                            response.body());
        }

        JSONObject responseJson = new JSONObject(response.body());

        JSONArray choices = responseJson.optJSONArray("choices");

        if (choices == null || choices.isEmpty()) {
            throw new RuntimeException(
                    "Groq returned no choices.\n" +
                            response.body());
        }

        JSONObject message = choices.getJSONObject(0)
                .optJSONObject("message");

        if (message == null) {
            throw new RuntimeException(
                    "Groq response missing message.\n" +
                            response.body());
        }

        String content = message.optString("content", "").trim();

        if (content.isBlank()) {
            throw new RuntimeException(
                    "Groq returned empty content.\n" +
                            response.body());
        }

        System.out.println(
                "✅ Groq response received. Length = "
                        + content.length());

        return content;
    }

    private PlanResult parseAIResponse(String jsonText) {
        if (jsonText == null || jsonText.isBlank()) {
            throw new RuntimeException("AI returned an empty response.");
        }

        String cleaned = jsonText.trim();

        if (cleaned.startsWith("```json"))
            cleaned = cleaned.substring(7).trim();
        if (cleaned.startsWith("```"))
            cleaned = cleaned.substring(3).trim();
        if (cleaned.endsWith("```"))
            cleaned = cleaned.substring(0, cleaned.length() - 3).trim();

        int start = cleaned.indexOf('{');
        int end = cleaned.lastIndexOf('}');
        if (start < 0 || end < 0 || end <= start) {
            throw new RuntimeException("AI did not return a JSON object.\n\nAI Response:\n" + cleaned);
        }
        cleaned = cleaned.substring(start, end + 1);

        JSONObject json;
        try {
            json = new JSONObject(cleaned);
        } catch (Exception e) {
            throw new RuntimeException("AI returned invalid JSON.\n\n" + cleaned, e);
        }

        PlanResult result = new PlanResult();
        result.planSummary = json.optString("planSummary", "Personalised AI diet plan");
        result.targetCalories = json.optInt("targetCalories", 2080);
        result.targetProtein = json.optInt("targetProtein", 89);
        result.targetFibre = json.optInt("targetFibre", 32);
        result.targetIron = json.optDouble("targetIron", 32.0);
        result.targetSugar = json.optInt("targetSugar", 20);
        result.totalSugar = json.optInt("totalSugar", 16);

        JSONArray mealsArr = json.optJSONArray("meals");
        if (mealsArr == null || mealsArr.isEmpty()) {
            throw new RuntimeException("AI response does not contain meals.\n\n" + cleaned);
        }

        int totalCalories = 0;
        int totalProtein = 0;
        int totalFibre = 0;
        double totalIron = 0;

        for (int i = 0; i < mealsArr.length(); i++) {
            JSONObject mealJson = mealsArr.getJSONObject(i);

            String type = mealJson.optString("type", "Meal");
            String emoji = mealJson.optString("emoji", defaultEmoji(type));
            String time = mealJson.optString("time", "");
            String name = mealJson.optString("name", "");
            String portion = mealJson.optString("portion", "");
            String why = mealJson.optString("why", "");

            String calories = mealJson.optString("calories", "");
            if (calories.trim().isEmpty()) {
                calories = String.valueOf(mealJson.optInt("calories", 0));
            }

            String protein = mealJson.optString("protein", "0 g");
            String fibre = mealJson.optString("fibre", "0 g");
            String iron = mealJson.optString("iron", "0 mg");
            String swap = mealJson.optString("swap", "");

            // ✅ Clean passing using String calories parameter
            MealData meal = new MealData(
                    emoji, type, time, name, portion, why,
                    calories, protein, fibre, iron, swap);

            totalCalories += parseNumber(calories);
            totalProtein += parseNumber(protein);
            totalFibre += parseNumber(fibre);
            totalIron += parseDouble(iron);

            result.meals.add(meal);
        }

        result.totalCalories = totalCalories;
        result.totalProtein = totalProtein;
        result.totalFibre = totalFibre;
        result.totalIron = totalIron;

        return result;
    }

    private String emptyToNone(java.util.Set<String> set) {
        if (set == null || set.isEmpty())
            return "None";
        return String.join(", ", set);
    }

    private int extractMealsCount(String value) {
        if (value == null || value.isBlank())
            return 4;
        try {
            String number = value.replaceAll("[^0-9]", "").trim();
            if (number.isEmpty())
                return 4;
            int count = Integer.parseInt(number);
            if (count == 3 || count == 4 || count == 5)
                return count;
        } catch (Exception ignored) {
        }
        return 4;
    }

    private String getMealOrder(int count) {
        return switch (count) {
            case 3 -> "Breakfast, Lunch, Dinner";
            case 5 -> "Breakfast, Mid-Morning Snack, Lunch, Evening Snack, Dinner";
            default -> "Breakfast, Lunch, Snack, Dinner";
        };
    }

    private String safe(String value) {
        if (value == null || value.isBlank())
            return "Not specified";
        return value;
    }

    private String defaultEmoji(String type) {
        if (type == null)
            return "🍽";
        String value = type.toLowerCase();
        if (value.contains("breakfast"))
            return "🍳";
        if (value.contains("lunch"))
            return "🍱";
        if (value.contains("snack"))
            return "🍎";
        if (value.contains("dinner"))
            return "🍲";
        return "🍽";
    }

    private int parseNumber(String value) {
        if (value == null || value.isBlank())
            return 0;
        try {
            String number = value.replaceAll("[^0-9]", "");
            if (number.isEmpty())
                return 0;
            return Integer.parseInt(number);
        } catch (Exception e) {
            return 0;
        }
    }

    private double parseDouble(String value) {
        if (value == null || value.isBlank())
            return 0;
        try {
            String number = value.replaceAll("[^0-9.]", "");
            if (number.isEmpty())
                return 0;
            return Double.parseDouble(number);
        } catch (Exception e) {
            return 0;
        }
    }
}
