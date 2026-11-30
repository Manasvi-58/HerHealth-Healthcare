package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;

import com.core2web.model.patient.ExerciseItem;
import com.core2web.model.patient.YogaPlan;
import com.google.gson.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class yogaGroqAIService {

    // ⚠️ REPLACE WITH YOUR ACTUAL GROQ API KEY
    private static final String GROQ_API_KEY = AppConfig.get("GROQ_API_KEY");
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL = "llama-3.3-70b-versatile";

    /**
     * Analyses user problem + conditions and returns a personalized YogaPlan
     */
    public static YogaPlan analyseAndGeneratePlan(String problemText,
                                                   Set<String> conditions,
                                                   String energyLevel,
                                                   String fitnessLevel,
                                                   String timeAvailable) {
        String prompt = buildPrompt(problemText, conditions, energyLevel, fitnessLevel, timeAvailable);

        try {
            String aiResponse = callGroqAPI(prompt);
            return parseAIResponse(aiResponse, problemText, conditions,
                                   energyLevel, fitnessLevel, timeAvailable);
        } catch (Exception e) {
            System.err.println("Groq AI Error: " + e.getMessage());
            e.printStackTrace();
            return getFallbackPlan(problemText, conditions, energyLevel,
                                   fitnessLevel, timeAvailable);
        }
    }

    /**
     * Generates YouTube search queries for each exercise
     */
    public static List<String> generateYouTubeQueries(List<ExerciseItem> exercises,
                                                       Set<String> conditions) {
        List<String> queries = new ArrayList<>();
        String conditionStr = String.join(" ", conditions);
        for (ExerciseItem ex : exercises) {
            String query = ex.getName() + " for " + conditionStr
                         + " " + ex.getCategory() + " tutorial";
            queries.add(query);
        }
        return queries;
    }

    // ========== PRIVATE METHODS ==========

    private static String buildPrompt(String problem, Set<String> conditions,
                                       String energy, String fitness, String time) {
        return "You are an expert AI yoga and fitness coach specializing in women's health conditions.\n\n"
             + "USER PROFILE:\n"
             + "- Main Problem: " + problem + "\n"
             + "- Medical Conditions: " + String.join(", ", conditions) + "\n"
             + "- Energy Level Today: " + energy + "\n"
             + "- Fitness Level: " + fitness + "\n"
             + "- Time Available: " + time + "\n\n"
             + "INSTRUCTIONS:\n"
             + "Create a personalized yoga and fitness plan. Return ONLY valid JSON in this exact format:\n"
             + "{\n"
             + "  \"summary\": \"Brief 2-line summary of the plan approach\",\n"
             + "  \"exercises\": [\n"
             + "    {\n"
             + "      \"name\": \"Exercise Name\",\n"
             + "      \"emoji\": \"single emoji\",\n"
             + "      \"description\": \"Why this helps + how to do it briefly\",\n"
             + "      \"duration\": \"X min or X sets × Y reps\",\n"
             + "      \"category\": \"yoga or gym or cardio or breathing\",\n"
             + "      \"targetArea\": \"what body part or condition it targets\"\n"
             + "    }\n"
             + "  ]\n"
             + "}\n\n"
             + "RULES:\n"
             + "- Include 5-7 exercises that fit within the time limit\n"
             + "- Match intensity to energy level and fitness level\n"
             + "- For low energy: gentle yoga, breathing, stretching\n"
             + "- For high energy: mix of yoga and strength exercises\n"
             + "- Always address the medical conditions safely\n"
             + "- Include warm-up and cool-down\n"
             + "- For PCOS/PCOD: focus on hormonal balance, hip openers, insulin sensitivity\n"
             + "- For Thyroid: neck exercises, shoulder stands alternatives, metabolism boost\n"
             + "- For Anemia: gentle exercises, avoid overexertion, breathing exercises\n"
             + "- Return ONLY the JSON, no markdown, no explanation outside JSON.";
    }

    private static String callGroqAPI(String prompt) throws Exception {
        URL url = new URL(GROQ_API_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + GROQ_API_KEY);
        conn.setDoOutput(true);
        conn.setConnectTimeout(30000);
        conn.setReadTimeout(60000);

        // Build request body
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", MODEL);
        requestBody.addProperty("temperature", 0.7);
        requestBody.addProperty("max_tokens", 2000);

        JsonArray messages = new JsonArray();
        JsonObject systemMsg = new JsonObject();
        systemMsg.addProperty("role", "system");
        systemMsg.addProperty("content",
            "You are an expert yoga and fitness coach. "
          + "Always respond with valid JSON only. No markdown.");
        messages.add(systemMsg);

        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", prompt);
        messages.add(userMsg);

        requestBody.add("messages", messages);

        // Send request
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = requestBody.toString().getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        int responseCode = conn.getResponseCode();
        InputStream is = (responseCode >= 200 && responseCode < 300)
                       ? conn.getInputStream()
                       : conn.getErrorStream();

        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "utf-8"))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line.trim());
            }
        }

        if (responseCode < 200 || responseCode >= 300) {
            throw new RuntimeException("Groq API Error " + responseCode + ": " + response);
        }

        // Extract content from response
        JsonObject responseJson = JsonParser.parseString(response.toString()).getAsJsonObject();
        JsonArray choices = responseJson.getAsJsonArray("choices");
        if (choices != null && choices.size() > 0) {
            JsonObject firstChoice = choices.get(0).getAsJsonObject();
            JsonObject message = firstChoice.getAsJsonObject("message");
            return message.get("content").getAsString();
        }

        throw new RuntimeException("No choices in Groq response");
    }

    private static YogaPlan parseAIResponse(String aiResponse, String problemText,
                                             Set<String> conditions, String energy,
                                             String fitness, String time) {
        YogaPlan plan = new YogaPlan();
        plan.setPlanId(UUID.randomUUID().toString());
        plan.setProblemText(problemText);
        plan.setConditions(conditions);
        plan.setEnergyLevel(energy);
        plan.setFitnessLevel(fitness);
        plan.setTimeAvailable(time);

        try {
            String cleaned = aiResponse.trim();
            if (cleaned.startsWith("```json")) {
                cleaned = cleaned.substring(7);
            }
            if (cleaned.startsWith("```")) {
                cleaned = cleaned.substring(3);
            }
            if (cleaned.endsWith("```")) {
                cleaned = cleaned.substring(0, cleaned.length() - 3);
            }
            cleaned = cleaned.trim();

            JsonObject json = JsonParser.parseString(cleaned).getAsJsonObject();

            if (json.has("summary")) {
                plan.setAiSummary(json.get("summary").getAsString());
            }

            if (json.has("exercises")) {
                JsonArray exercisesArr = json.getAsJsonArray("exercises");
                List<ExerciseItem> exercises = new ArrayList<>();

                for (JsonElement el : exercisesArr) {
                    JsonObject exObj = el.getAsJsonObject();
                    ExerciseItem item = new ExerciseItem();
                    item.setName(getJsonString(exObj, "name", "Exercise"));
                    item.setEmoji(getJsonString(exObj, "emoji", "🧘"));
                    item.setDescription(getJsonString(exObj, "description", ""));
                    item.setDuration(getJsonString(exObj, "duration", "3 min"));
                    item.setCategory(getJsonString(exObj, "category", "yoga"));
                    item.setTargetArea(getJsonString(exObj, "targetArea", "general"));
                    item.setYoutubeQuery(item.getName() + " for "
                        + String.join(" ", conditions) + " tutorial");
                    exercises.add(item);
                }
                plan.setExercises(exercises);
            }
        } catch (Exception e) {
            System.err.println("JSON Parse Error: " + e.getMessage());
            System.err.println("Raw AI Response: " + aiResponse);
            return getFallbackPlan(problemText, conditions, energy, fitness, time);
        }

        return plan;
    }

    private static String getJsonString(JsonObject obj, String key, String defaultVal) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsString();
        }
        return defaultVal;
    }

    /**
     * Fallback plan when AI is unavailable
     */
    private static YogaPlan getFallbackPlan(String problem, Set<String> conditions,
                                             String energy, String fitness, String time) {
        YogaPlan plan = new YogaPlan();
        plan.setPlanId(UUID.randomUUID().toString());
        plan.setProblemText(problem);
        plan.setConditions(conditions);
        plan.setEnergyLevel(energy);
        plan.setFitnessLevel(fitness);
        plan.setTimeAvailable(time);
        plan.setAiSummary("Personalized plan based on your conditions. "
            + "Gentle exercises matched to your energy level.");

        List<ExerciseItem> exercises = new ArrayList<>();

        exercises.add(new ExerciseItem("Gentle Warm-up Stretches", "🙆",
            "Light full-body stretches to prepare muscles",
            "3 min", "yoga", "full body"));

        if (conditions.contains("PCOS") || conditions.contains("PCOD")) {
            exercises.add(new ExerciseItem("Butterfly Pose (Baddha Konasana)", "🦋",
                "Opens hips, stimulates ovaries, helps hormonal balance",
                "3 min hold", "yoga", "hips / hormones"));
            exercises.add(new ExerciseItem("Bodyweight Squats", "🏋️",
                "Improves insulin sensitivity, strengthens lower body",
                "3 sets × 12 reps", "gym", "legs / insulin"));
        }

        if (conditions.contains("Thyroid")) {
            exercises.add(new ExerciseItem("Neck Rolls & Stretches", "🔄",
                "Stimulates thyroid gland, relieves neck tension",
                "2 min", "yoga", "neck / thyroid"));
            exercises.add(new ExerciseItem("Cat-Cow Stretch", "🐱",
                "Massages spine, supports thyroid function",
                "2 min", "yoga", "spine / thyroid"));
        }

        if (conditions.contains("Anemia")) {
            exercises.add(new ExerciseItem("Deep Breathing (Pranayama)", "🌬️",
                "Increases oxygen flow, combats fatigue",
                "5 min", "breathing", "lungs / energy"));
        }

        if (energy.contains("Low")) {
            exercises.add(new ExerciseItem("Legs Up The Wall", "🦵",
                "Restorative pose, improves circulation gently",
                "5 min", "yoga", "circulation / rest"));
        } else {
            exercises.add(new ExerciseItem("Brisk Walking in Place", "🚶",
                "Low impact cardio, burns calories safely",
                "10 min", "cardio", "full body / fat burn"));
        }

        exercises.add(new ExerciseItem("Savasana (Corpse Pose)", "🧘",
            "Deep relaxation, reduces cortisol, calms mind",
            "5 min", "yoga", "stress / recovery"));

        plan.setExercises(exercises);
        return plan;
    }
}
