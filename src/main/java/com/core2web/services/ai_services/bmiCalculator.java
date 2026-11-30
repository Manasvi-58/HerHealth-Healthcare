
package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class bmiCalculator {

    private static final String GROQ_API_KEY = AppConfig.get("GROQ_API_KEY");
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";

    // ✅ Quick & Direct (Non-Reasoning) Models
    private static final String[] FAST_DIRECT_MODELS = {
            "openai/gpt-oss-20b",
          //  "llama-3.1-8b-instant"
    };

    public String[] getBMITips(int age, String gender, double height, double weight, double bmi, String category) {
        if (GROQ_API_KEY.contains("YOUR_KEY") || GROQ_API_KEY.isBlank()) {
            return getFallbackTips(category);
        }

        for (String model : FAST_DIRECT_MODELS) {
            String[] tips = callGroqAPI(model, age, gender, height, weight, bmi, category);
            if (tips != null && tips.length >= 2) {
                System.out.println("⚡ Direct AI response received from: " + model);
                return tips;
            }
        }

        System.err.println("❌ All models failed. Showing fallback tips.");
        return getFallbackTips(category);
    }

    private String[] callGroqAPI(String modelName, int age, String gender, double height, double weight, double bmi, String category) {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

            // Direct instruction for concise output
            String userPrompt = String.format(
                    "Patient: Age %d, %s, Height %.1f cm, Weight %.1f kg, BMI %.1f (%s). " +
                    "Give EXACTLY 3 short health/diet tips. " +
                    "STRICT RULES: Output ONLY 3 lines. Do NOT write thinking, introductions, numbers, bullet points, or extra words.",
                    age, gender, height, weight, bmi, category
            );

            String escaped = userPrompt
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", " ")
                    .replace("\r", " ");

            // Using system message to enforce direct, no-thinking output
            String jsonPayload = "{"
                    + "\"model\":\"" + modelName + "\","
                    + "\"messages\":["
                    + "{\"role\":\"system\",\"content\":\"You are a direct medical assistant. Reply ONLY with 3 plain tip lines. No thinking, no markdown, no headers.\"},"
                    + "{\"role\":\"user\",\"content\":\"" + escaped + "\"}"
                    + "],"
                    + "\"temperature\":0.3,"
                    + "\"max_tokens\":200"
                    + "}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Authorization", "Bearer " + GROQ_API_KEY)
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(15))
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("📡 Model: " + modelName + " | Status: " + response.statusCode());

            if (response.statusCode() == 200) {
                String content = extractContent(response.body());
                return parseDirectTips(content);
            }

        } catch (Exception e) {
            System.err.println("❌ Exception [" + modelName + "]: " + e.getMessage());
        }
        return null;
    }

    private String extractContent(String json) {
        try {
            int key = json.indexOf("\"content\":\"");
            if (key < 0) return "";

            int start = key + 11;
            int end = json.indexOf("\"", start);

            while (end > 0 && json.charAt(end - 1) == '\\') {
                end = json.indexOf("\"", end + 1);
            }

            String content = json.substring(start, end);
            return content.replace("\\n", "\n")
                          .replace("\\\"", "\"")
                          .replace("\\u003c", "<")
                          .replace("\\u003e", ">");
        } catch (Exception e) {
            return "";
        }
    }

    private String[] parseDirectTips(String content) {
        if (content == null || content.isBlank()) return null;

        // Clean any residual markdown or symbols
        content = content.replace("*", "").replace("`", "");

        String[] lines = content.split("\\r?\\n");
        List<String> tips = new ArrayList<>();

        for (String line : lines) {
            String t = line.trim();
            
            t = t.replaceAll("^[\\-•\\d\\)\\.\\s]+", "").trim();

            if (t.length() >= 10 && !t.toLowerCase().startsWith("here are")) {
                tips.add(t);
                if (tips.size() == 3) break;
            }
        }

        if (tips.size() >= 2) {
            return tips.toArray(new String[0]);
        }
        return null;
    }

    private String[] getFallbackTips(String category) {
        if (category == null) category = "";
        category = category.toLowerCase();

        if (category.contains("under")) {
            return new String[]{
                    "Add calorie-dense healthy foods like nuts, dairy, and banana shakes.",
                    "Do light strength training 3 times a week to build healthy mass.",
                    "Eat 4-5 small meals daily instead of skipping meals."
            };
        } else if (category.contains("over") || category.contains("obese")) {
            return new String[]{
                    "Reduce sugary drinks and fried snacks; choose home-cooked meals.",
                    "Walk briskly for 30-40 minutes daily to support fat loss.",
                    "Use smaller plates and stop eating when 80% full."
            };
        } else {
            return new String[]{
                    "Maintain balanced meals with whole grains, protein, and veggies.",
                    "Stay hydrated with 2.5 to 3 liters of water every day.",
                    "Keep 30 minutes of daily activity to protect your healthy BMI."
            };
        }
    }
}
