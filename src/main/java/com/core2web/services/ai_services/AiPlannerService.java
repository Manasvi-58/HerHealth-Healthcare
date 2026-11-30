package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Dedicated AI Planner Service using Groq API.
 * Handles prompt engineering, API call, response parsing.
 */
public class AiPlannerService {

    private static final String GROQ_API_KEY = AppConfig.get("GROQ_API_KEY");

    // ✅ Stable model that returns direct content (NOT reasoning-only)
    private static final String GROQ_MODEL = "openai/gpt-oss-20b";

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";

    /**
     * Generate personalized health checklist based on user's day description.
     * @param userPrompt user's day details
     * @return checklist plan or "Error: ..." message
     */
    public static String generatePlan(String userPrompt) {
        System.out.println("═══════════════════════════════════════");
        System.out.println("🤖 AI PLANNER SERVICE CALLED");
        System.out.println("💬 User Prompt: " + userPrompt);
        System.out.println("═══════════════════════════════════════");

        // Validation
        if (userPrompt == null || userPrompt.trim().isEmpty()) {
            return "Error: Please describe your day.";
        }

        if (GROQ_API_KEY == null || GROQ_API_KEY.isBlank() || GROQ_API_KEY.contains("YOUR_GROQ")) {
            System.err.println("❌ CRITICAL: Groq API Key not set!");
            return "Error: Groq API key missing. Set it in AiPlannerService.java";
        }

        try {
            String systemPrompt = buildSystemPrompt();
            String jsonPayload = buildPayload(systemPrompt, userPrompt.trim());

            System.out.println("🌐 Calling Groq API... Model: " + GROQ_MODEL);

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(java.time.Duration.ofSeconds(20))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(GROQ_URL))
                    .header("Authorization", "Bearer " + GROQ_API_KEY)
                    .header("Content-Type", "application/json")
                    .timeout(java.time.Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int statusCode = response.statusCode();
            String body = response.body();

            System.out.println("📥 Groq Response Status: " + statusCode);

            if (statusCode != 200) {
                System.err.println("❌ Groq Error Body: " + body);
                String errMsg = extractErrorMessage(body);
                return "Error from Groq (" + statusCode + "): " + errMsg;
            }

            // Parse the successful response
            String plan = parseResponse(body);

            if (plan == null || plan.isBlank()) {
                System.err.println("❌ Failed to parse content. Full body:");
                System.err.println(body);
                return "Error: AI returned empty response. Try again.";
            }

            System.out.println("✅ AI Plan Generated Successfully:");
            System.out.println(plan);
            System.out.println("═══════════════════════════════════════");
            return plan;

        } catch (Exception e) {
            System.err.println("❌ AI Service Exception: " + e.getMessage());
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }

    // ================= PROMPT ENGINEERING =================
    private static String buildSystemPrompt() {
        return "You are a specialized women's health daily planner AI. " +
                "You ONLY create personalized daily checklists for women managing PCOS, PCOD, thyroid disorders, anemia, and hormonal imbalances. " +
                "\n\n" +
                "STRICT RULES - YOU MUST FOLLOW:" +
                "\n1. Return EXACTLY 5 checklist items, no more no less." +
                "\n2. Each item MUST start with a relevant emoji (💊 💧 🧘 🍎 🌙 🏃 🥗 ❤️)" +
                "\n3. Each item MUST be a specific actionable task (max 15 words)." +
                "\n4. Cover at least: Medicine, Hydration, Nutrition, Movement, Sleep/Mind." +
                "\n5. Personalize based on user's condition mentioned in prompt." +
                "\n6. NO introduction, NO conclusion, NO explanations." +
                "\n7. NO markdown, NO code blocks, NO numbering." +
                "\n8. Just plain text with emoji + task, one per line." +
                "\n9. For PCOS/PCOD: focus on insulin, inositol, low-GI foods." +
                "\n10. For anemia: focus on iron-rich foods, vitamin C pairing." +
                "\n11. For thyroid: focus on selenium, iodine, timing of meds." +
                "\n\n" +
                "EXAMPLE OUTPUT FORMAT:" +
                "\n💊 Take Metformin 500mg with breakfast at 8 AM" +
                "\n💧 Drink 2.5L water throughout day, add lemon" +
                "\n🍎 Eat spinach dal with rice for iron and protein" +
                "\n🧘 Do 20 min yoga for hormonal balance evening" +
                "\n🌙 Sleep by 10:30 PM to reset cortisol levels";
    }

    private static String buildPayload(String systemPrompt, String userPrompt) {
        return "{"
                + "\"model\":\"" + GROQ_MODEL + "\","
                + "\"temperature\":0.5,"
                + "\"max_tokens\":400,"
                + "\"top_p\":0.9,"
                + "\"messages\":["
                + "{\"role\":\"system\",\"content\":\"" + escapeJson(systemPrompt) + "\"},"
                + "{\"role\":\"user\",\"content\":\"" + escapeJson(userPrompt) + "\"}"
                + "]}";
    }

    // ================= JSON PARSING =================
    private static String parseResponse(String jsonBody) {
        // Try 1: extract "content" from message
        String content = extractJsonField(jsonBody, "content");
        if (content != null && !content.isBlank()) {
            return cleanPlan(content);
        }

        // Try 2: extract "reasoning" (some models put text here)
        String reasoning = extractJsonField(jsonBody, "reasoning");
        if (reasoning != null && !reasoning.isBlank()) {
            String extracted = extractChecklistLines(reasoning);
            if (extracted != null && !extracted.isBlank()) return extracted;
        }

        // Try 3: scan whole body for emoji-line pattern
        return extractChecklistLines(jsonBody);
    }

    /**
     * Extract a JSON string field value by key name.
     * Handles escape sequences properly.
     */
    private static String extractJsonField(String json, String fieldName) {
        try {
            String key = "\"" + fieldName + "\"";
            int keyIdx = json.indexOf(key);
            if (keyIdx < 0) return null;

            int colonIdx = json.indexOf(':', keyIdx + key.length());
            if (colonIdx < 0) return null;

            // Skip whitespace
            int i = colonIdx + 1;
            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i >= json.length()) return null;

            // Handle null
            if (json.startsWith("null", i)) return null;

            // Must be a string
            if (json.charAt(i) != '"') return null;
            i++;

            StringBuilder sb = new StringBuilder();
            while (i < json.length()) {
                char c = json.charAt(i);
                if (c == '\\' && i + 1 < json.length()) {
                    char n = json.charAt(i + 1);
                    switch (n) {
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case '/': sb.append('/'); break;
                        case 'u':
                            if (i + 5 < json.length()) {
                                try {
                                    String hex = json.substring(i + 2, i + 6);
                                    sb.append((char) Integer.parseInt(hex, 16));
                                    i += 4;
                                } catch (Exception ignored) {
                                    sb.append(n);
                                }
                            }
                            break;
                        default: sb.append(n); break;
                    }
                    i += 2;
                    continue;
                }
                if (c == '"') break;
                sb.append(c);
                i++;
            }
            return sb.toString().trim();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extract emoji-based checklist lines from any text.
     */
    private static String extractChecklistLines(String text) {
        if (text == null || text.isBlank()) return null;

        // Unescape common sequences
        text = text.replace("\\n", "\n").replace("\\\"", "\"");

        StringBuilder result = new StringBuilder();
        int count = 0;

        // Split by line and look for emoji-starting lines
        String[] lines = text.split("\n");
        for (String line : lines) {
            if (count >= 5) break;
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;

            // Remove leading bullet markers
            trimmed = trimmed.replaceFirst("^[-*•]\\s*", "");
            trimmed = trimmed.replaceFirst("^\\d+[.):]\\s*", "");

            if (isEmojiStart(trimmed) && trimmed.length() > 5 && trimmed.length() < 200) {
                // Skip reasoning-like sentences
                String lower = trimmed.toLowerCase();
                if (lower.contains("we need") || lower.contains("i will") ||
                    lower.contains("let me") || lower.contains("here is")) continue;

                result.append(trimmed).append("\n");
                count++;
            }
        }

        if (count > 0) return result.toString().trim();

        // Last fallback: regex for common health emojis
        Pattern pattern = Pattern.compile("([💊💧🧘🍎🌙🏃🥗❤️🌸✨🔔📝☺🧠][^\\n]{10,150})");
        Matcher matcher = pattern.matcher(text);
        StringBuilder sb = new StringBuilder();
        int c = 0;
        while (matcher.find() && c < 5) {
            sb.append(matcher.group(1).trim()).append("\n");
            c++;
        }
        String finalResult = sb.toString().trim();
        return finalResult.isBlank() ? null : finalResult;
    }

    private static boolean isEmojiStart(String s) {
        if (s == null || s.isEmpty()) return false;
        int code = s.codePointAt(0);
        // Emoji ranges (simplified)
        return (code >= 0x1F300 && code <= 0x1FAFF) ||
                (code >= 0x2600 && code <= 0x27BF) ||
                (code >= 0x1F000 && code <= 0x1F9FF);
    }

    private static String extractErrorMessage(String body) {
        String msg = extractJsonField(body, "message");
        if (msg != null && !msg.isBlank()) return msg;
        return body.length() > 200 ? body.substring(0, 200) : body;
    }

    private static String cleanPlan(String plan) {
        if (plan == null) return "";
        plan = plan.replace("```", "").trim();
        plan = plan.replaceFirst("(?i)^(assistant|answer|response):\\s*", "");
        return plan.trim();
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
