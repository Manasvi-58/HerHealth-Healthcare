package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class diagnosisGroqAIService {

    // Groq API Configuration
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String GROQ_API_KEY = AppConfig.get("GROQ_API_KEY"); // Replace with your key
    private static final String MODEL = "openai/gpt-oss-20b";

    /**
     * Generate AI Care Plan for diagnosed condition
     */
    public static String generateCarePlan(String condition, String userContext) {
        String prompt = buildCarePlanPrompt(condition, userContext);
        return callGroqAPI(prompt);
    }

    /**
     * Generate Lifestyle Guidance
     */
    public static String generateLifestyleGuidance(String condition) {
        String prompt = buildLifestylePrompt(condition);
        return callGroqAPI(prompt);
    }

    /**
     * Generate Test Recommendations
     */
    public static String generateTestRecommendations(String condition) {
        String prompt = buildTestPrompt(condition);
        return callGroqAPI(prompt);
    }

    /**
     * Generate complete personalized plan (all-in-one)
     */
    public static String generateCompletePlan(String condition) {
        String prompt = buildCompletePrompt(condition);
        return callGroqAPI(prompt);
    }

    // ================== PROMPT BUILDERS ==================

    private static String buildCompletePrompt(String condition) {
        return "You are a certified women's health AI assistant specializing in " + condition + ".\n\n"
            + "STRICT RULES:\n"
            + "- You are NOT a doctor. Always recommend consulting a real doctor.\n"
            + "- Do NOT prescribe medications or dosages.\n"
            + "- Focus on lifestyle, diet, tracking, and awareness.\n"
            + "- Be empathetic, supportive, and culturally sensitive.\n"
            + "- Give practical, actionable advice.\n"
            + "- Keep language simple and supportive.\n\n"
            + "Generate a PERSONALIZED care plan for a woman diagnosed with " + condition + ".\n\n"
            + "RESPOND EXACTLY in this format (use these exact section headers with ===):\n\n"
            + "===DESCRIPTION===\n"
            + "Write 2-3 sentences explaining what this condition means and how this care plan helps. Be warm and supportive.\n\n"
            + "===STEPS===\n"
            + "- Step 1 description\n"
            + "- Step 2 description\n"
            + "- Step 3 description\n"
            + "- Step 4 description\n"
            + "- Step 5 description\n"
            + "- Step 6 description\n\n"
            + "===TESTS===\n"
            + "- Test name 1\n"
            + "- Test name 2\n"
            + "- Test name 3\n"
            + "- Test name 4\n"
            + "- Test name 5\n\n"
            + "===MODULES===\n"
            + "- Module name 1\n"
            + "- Module name 2\n"
            + "- Module name 3\n"
            + "- Module name 4\n\n"
            + "===LIFESTYLE===\n"
            + "- Lifestyle tip 1\n"
            + "- Lifestyle tip 2\n"
            + "- Lifestyle tip 3\n"
            + "- Lifestyle tip 4\n"
            + "- Lifestyle tip 5\n\n"
            + "===DIET===\n"
            + "- Diet recommendation 1\n"
            + "- Diet recommendation 2\n"
            + "- Diet recommendation 3\n"
            + "- Diet recommendation 4\n\n"
            + "===WARNING===\n"
            + "Write a single line medical disclaimer reminding user this is not a diagnosis.\n\n"
            + "IMPORTANT: Use exactly the === section headers shown above. Each item must start with '- '. "
            + "Do not add extra formatting, numbering, or markdown. Keep each item concise (under 15 words).";
    }

    private static String buildCarePlanPrompt(String condition, String userContext) {
        return "You are a women's health AI assistant.\n"
            + "Patient is diagnosed with: " + condition + "\n"
            + "Context: " + userContext + "\n\n"
            + "RULES: No medication prescriptions. Recommend doctor visits. Be supportive.\n\n"
            + "Give 6 actionable next steps for managing " + condition + ".\n"
            + "Format: each step on new line starting with '- '";
    }

    private static String buildLifestylePrompt(String condition) {
        return "You are a women's health AI assistant.\n"
            + "Give 5 lifestyle tips for a woman diagnosed with " + condition + ".\n"
            + "Include: exercise, sleep, stress management, daily habits.\n"
            + "RULES: No medication. Be practical and empathetic.\n"
            + "Format: each tip on new line starting with '- '";
    }

    private static String buildTestPrompt(String condition) {
        return "You are a women's health AI assistant.\n"
            + "List 5 important medical tests a woman with " + condition + " should get regularly.\n"
            + "Include frequency recommendation.\n"
            + "Format: each test on new line starting with '- '";
    }

    // ================== API CALL ==================

    private static String callGroqAPI(String prompt) {
        try {
            URL url = new URL(GROQ_API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + GROQ_API_KEY);
            conn.setDoOutput(true);
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(60000);

            // Build JSON request body
            String escapedPrompt = escapeJson(prompt);
            String jsonBody = "{"
                + "\"model\": \"" + MODEL + "\","
                + "\"messages\": ["
                + "  {\"role\": \"system\", \"content\": \"You are a compassionate, knowledgeable women's health AI assistant. You specialize in PCOS, PCOD, Thyroid disorders, and Anemia. Never prescribe medications. Always recommend consulting doctors. Be warm, supportive, and practical.\"},"
                + "  {\"role\": \"user\", \"content\": \"" + escapedPrompt + "\"}"
                + "],"
                + "\"temperature\": 0.7,"
                + "\"max_tokens\": 1500,"
                + "\"top_p\": 0.9"
                + "}";

            // Send request
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();

            if (responseCode == 200) {
                // Read response
                StringBuilder response = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line);
                    }
                }
                return extractContent(response.toString());
            } else {
                // Read error
                StringBuilder error = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        error.append(line);
                    }
                }
                System.err.println("Groq API Error [" + responseCode + "]: " + error.toString());
                return null;
            }

        } catch (Exception e) {
            System.err.println("Groq API Exception: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Extract content from Groq API JSON response without external library
     */
    private static String extractContent(String jsonResponse) {
        try {
            // Find "content" field in the response
            String searchKey = "\"content\"";
            int contentIndex = jsonResponse.lastIndexOf(searchKey);
            if (contentIndex == -1) return null;

            // Move past "content":
            int colonIndex = jsonResponse.indexOf(':', contentIndex);
            if (colonIndex == -1) return null;

            // Find the opening quote of the value
            int startQuote = jsonResponse.indexOf('"', colonIndex + 1);
            if (startQuote == -1) return null;

            // Find the closing quote (handle escaped quotes)
            StringBuilder content = new StringBuilder();
            int i = startQuote + 1;
            while (i < jsonResponse.length()) {
                char c = jsonResponse.charAt(i);
                if (c == '\\' && i + 1 < jsonResponse.length()) {
                    char next = jsonResponse.charAt(i + 1);
                    switch (next) {
                        case '"': content.append('"'); break;
                        case '\\': content.append('\\'); break;
                        case 'n': content.append('\n'); break;
                        case 'r': content.append('\r'); break;
                        case 't': content.append('\t'); break;
                        default: content.append('\\').append(next); break;
                    }
                    i += 2;
                } else if (c == '"') {
                    break;
                } else {
                    content.append(c);
                    i++;
                }
            }

            return content.toString();
        } catch (Exception e) {
            System.err.println("JSON Parse Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Escape special characters for JSON string
     */
    private static String escapeJson(String text) {
        if (text == null) return "";
        return text
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }
}
