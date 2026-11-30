
package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Groq AI service for Not-Diagnosed symptom analysis.
 * Same pattern as diagnosisGroqAIService.
 */
public class SymptomAIService {

    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    // Put key here OR better: read from env — do NOT commit real keys to git
    private static final String GROQ_API_KEY = AppConfig.get("GROQ_API_KEY");
    private static final String MODEL = "openai/gpt-oss-20b";

    // ================= DATA MODELS =================

    public static class ConditionMatch implements Comparable<ConditionMatch> {
        public String name;
        public int percent;
        public String symptoms;

        public ConditionMatch(String name, int percent, String symptoms) {
            this.name = name;
            this.percent = percent;
            this.symptoms = symptoms == null ? "" : symptoms;
        }

        @Override
        public int compareTo(ConditionMatch o) {
            return Integer.compare(o.percent, this.percent); // highest first
        }
    }

    public static class SymptomAnalysisResult {
        public String overallRisk = "Low Risk";
        public int pcosPct = 0;
        public String pcosSym = "";
        public int pcodPct = 0;
        public String pcodSym = "";
        public int thyroidPct = 0;
        public String thyroidSym = "";
        public int anemiaPct = 0;
        public String anemiaSym = "";
        public List<String> nextSteps = new ArrayList<>();
        public List<String> specialists = new ArrayList<>();
        public boolean fromFallback = false;
    }

    // ================= PUBLIC API =================

    public static SymptomAnalysisResult analyzeSymptoms(List<String> symptoms) {
        if (symptoms == null || symptoms.isEmpty()) {
            SymptomAnalysisResult empty = new SymptomAnalysisResult();
            loadFallbackData(empty);
            return empty;
        }

        String prompt = buildPrompt(symptoms);
        String aiRaw = callGroqAPI(prompt);

        SymptomAnalysisResult result = new SymptomAnalysisResult();
        if (aiRaw == null || aiRaw.trim().isEmpty()) {
            System.err.println("⚠ Symptom AI empty/failed — using fallback");
            loadFallbackData(result);
            return result;
        }

        System.out.println("✅ Symptom AI raw response:\n" + aiRaw);
        parseResponse(aiRaw, result);
        return result;
    }

    // ================= PROMPT =================

    private static String buildPrompt(List<String> symptoms) {
        String symptomStr = String.join(", ", symptoms);

        return "You are a women's health AI risk analyzer for HerHealth app.\n"
            + "Patient selected symptoms: " + symptomStr + "\n\n"
            + "STRICT RULES:\n"
            + "- This is NOT a medical diagnosis.\n"
            + "- Only score these 4 conditions: PCOS, PCOD, Thyroid disorder, Anemia.\n"
            + "- Percentages are 0-100 match likelihood based on symptoms only.\n"
            + "- SYM must list only symptoms from the patient's list that match that condition.\n"
            + "- If no symptoms match a condition, use PCT:0 and SYM:None\n"
            + "- overall risk: Low Risk if top match < 35, Moderate Risk if 35-64, High Risk if >= 65\n"
            + "- Suggest 3 practical next steps (no medicine dosages).\n"
            + "- Suggest 2 relevant specialists.\n\n"
            + "RESPOND EXACTLY in this format (no markdown, no extra text, no asterisks):\n\n"
            + "===RISK===\n"
            + "Low Risk\n"
            + "===PCOS===\n"
            + "PCT:40\n"
            + "SYM:Irregular periods, Acne or oily skin\n"
            + "===PCOD===\n"
            + "PCT:30\n"
            + "SYM:Irregular periods\n"
            + "===THYROID===\n"
            + "PCT:20\n"
            + "SYM:Fatigue most days\n"
            + "===ANEMIA===\n"
            + "PCT:10\n"
            + "SYM:Weakness\n"
            + "===STEPS===\n"
            + "- Keep logging symptoms weekly\n"
            + "- Re-run analysis if new symptoms appear\n"
            + "- Consult a specialist for proper evaluation\n"
            + "===SPECIALISTS===\n"
            + "- Gynecologist\n"
            + "- Endocrinologist\n";
    }

    // ================= GROQ CALL (same style as diagnosis service) =================

    private static String callGroqAPI(String prompt) {
        HttpURLConnection conn = null;
        try {
            if (GROQ_API_KEY == null || GROQ_API_KEY.contains("YOUR_GROQ") || GROQ_API_KEY.isBlank()) {
                System.err.println("❌ Groq API key not set");
                return null;
            }

            URL url = new URL(GROQ_API_URL);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + GROQ_API_KEY);
            conn.setDoOutput(true);
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(60000);

            String systemMsg = "You are a compassionate women's health AI assistant specializing in PCOS, PCOD, Thyroid and Anemia risk patterning. "
                + "Never prescribe medications. Always remind this is not a diagnosis. "
                + "Follow the user's output format exactly.";

            String jsonBody = "{"
                + "\"model\":\"" + MODEL + "\","
                + "\"messages\":["
                + "{\"role\":\"system\",\"content\":\"" + escapeJson(systemMsg) + "\"},"
                + "{\"role\":\"user\",\"content\":\"" + escapeJson(prompt) + "\"}"
                + "],"
                + "\"temperature\":0.3,"
                + "\"max_tokens\":1200,"
                + "\"top_p\":0.9"
                + "}";

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int code = conn.getResponseCode();
            System.out.println("🌐 Groq Symptom API status: " + code);

            if (code == 200) {
                String body = readStream(conn.getInputStream());
                return extractContent(body);
            }

            String err = readStream(conn.getErrorStream());
            System.err.println("Groq API Error [" + code + "]: " + err);

            if (code == 404) {
                System.err.println("⚠ Model 404 — retrying with llama-3.1-8b-instant");
                return callGroqAPIWithModel(prompt, "llama-3.1-8b-instant");
            }
            return null;

        } catch (Exception e) {
            System.err.println("Groq API Exception: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String callGroqAPIWithModel(String prompt, String model) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(GROQ_API_URL);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + GROQ_API_KEY);
            conn.setDoOutput(true);
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(60000);

            String systemMsg = "Follow the output format exactly. Women's health symptom risk analyzer.";
            String jsonBody = "{"
                + "\"model\":\"" + model + "\","
                + "\"messages\":["
                + "{\"role\":\"system\",\"content\":\"" + escapeJson(systemMsg) + "\"},"
                + "{\"role\":\"user\",\"content\":\"" + escapeJson(prompt) + "\"}"
                + "],"
                + "\"temperature\":0.3,"
                + "\"max_tokens\":1200"
                + "}";

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            System.out.println("🌐 Groq fallback model status: " + code + " model=" + model);

            if (code == 200) {
                return extractContent(readStream(conn.getInputStream()));
            }
            System.err.println("Fallback error [" + code + "]: " + readStream(conn.getErrorStream()));
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String readStream(java.io.InputStream stream) {
        if (stream == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    // ================= PARSE =================

    private static void parseResponse(String rawText, SymptomAnalysisResult result) {
        if (rawText == null || rawText.isEmpty()) {
            loadFallbackData(result);
            return;
        }

        String currentSection = "";
        for (String line : rawText.split("\n")) {
            String trimmed = line.trim().replace("**", "").replace("```", "");
            if (trimmed.isEmpty()) continue;

            if (trimmed.contains("===RISK===")) { currentSection = "RISK"; continue; }
            if (trimmed.contains("===PCOS===")) { currentSection = "PCOS"; continue; }
            if (trimmed.contains("===PCOD===")) { currentSection = "PCOD"; continue; }
            if (trimmed.contains("===THYROID===")) { currentSection = "THYROID"; continue; }
            if (trimmed.contains("===ANEMIA===")) { currentSection = "ANEMIA"; continue; }
            if (trimmed.contains("===STEPS===")) { currentSection = "STEPS"; continue; }
            if (trimmed.contains("===SPECIALISTS===")) { currentSection = "SPECIALISTS"; continue; }

            switch (currentSection) {
                case "RISK":
                    if (!trimmed.startsWith("PCT:") && !trimmed.startsWith("SYM:")) {
                        result.overallRisk = trimmed.replace("[", "").replace("]", "").trim();
                    }
                    break;
                case "PCOS":
                    if (trimmed.startsWith("PCT:")) result.pcosPct = parsePct(trimmed);
                    else if (trimmed.startsWith("SYM:")) result.pcosSym = cleanSym(trimmed.substring(4));
                    break;
                case "PCOD":
                    if (trimmed.startsWith("PCT:")) result.pcodPct = parsePct(trimmed);
                    else if (trimmed.startsWith("SYM:")) result.pcodSym = cleanSym(trimmed.substring(4));
                    break;
                case "THYROID":
                    if (trimmed.startsWith("PCT:")) result.thyroidPct = parsePct(trimmed);
                    else if (trimmed.startsWith("SYM:")) result.thyroidSym = cleanSym(trimmed.substring(4));
                    break;
                case "ANEMIA":
                    if (trimmed.startsWith("PCT:")) result.anemiaPct = parsePct(trimmed);
                    else if (trimmed.startsWith("SYM:")) result.anemiaSym = cleanSym(trimmed.substring(4));
                    break;
                case "STEPS":
                    result.nextSteps.add(cleanBullet(trimmed));
                    break;
                case "SPECIALISTS":
                    result.specialists.add(cleanBullet(trimmed));
                    break;
            }
        }

        if (result.nextSteps.isEmpty()) {
            result.nextSteps.add("Keep logging symptoms weekly");
            result.nextSteps.add("Re-run this analysis if new symptoms appear");
            result.nextSteps.add("Consult a doctor for proper evaluation");
        }
        if (result.specialists.isEmpty()) {
            result.specialists.add("Gynecologist");
            result.specialists.add("General Physician");
        }

        // If everything stayed 0, treat as failed parse
        if (result.pcosPct == 0 && result.pcodPct == 0 && result.thyroidPct == 0 && result.anemiaPct == 0) {
            System.err.println("⚠ All percentages 0 after parse — fallback");
            loadFallbackData(result);
        }
    }

    private static String cleanSym(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.equalsIgnoreCase("None") || s.equals("-")) return "";
        return s;
    }

    private static String cleanBullet(String line) {
        String s = line.trim();
        if (s.startsWith("- ")) s = s.substring(2);
        else if (s.startsWith("• ")) s = s.substring(2);
        else if (s.startsWith("* ")) s = s.substring(2);
        if (s.matches("^\\d+\\.\\s.*")) s = s.replaceFirst("^\\d+\\.\\s", "");
        return s.trim();
    }

    private static int parsePct(String line) {
        try {
            String num = line.substring(4).replaceAll("[^0-9]", "");
            if (num.isEmpty()) return 0;
            int v = Integer.parseInt(num);
            if (v < 0) return 0;
            if (v > 100) return 100;
            return v;
        } catch (Exception e) {
            return 0;
        }
    }

    private static String extractContent(String jsonResponse) {
        try {
            // Prefer message content inside choices
            String searchKey = "\"content\"";
            int contentIndex = jsonResponse.lastIndexOf(searchKey);
            if (contentIndex == -1) return null;

            int colonIndex = jsonResponse.indexOf(':', contentIndex);
            if (colonIndex == -1) return null;

            int startQuote = jsonResponse.indexOf('"', colonIndex + 1);
            if (startQuote == -1) return null;

            StringBuilder content = new StringBuilder();
            int i = startQuote + 1;
            while (i < jsonResponse.length()) {
                char c = jsonResponse.charAt(i);
                if (c == '\\' && i + 1 < jsonResponse.length()) {
                    char next = jsonResponse.charAt(i + 1);
                    switch (next) {
                        case 'n': content.append('\n'); break;
                        case 'r': content.append('\r'); break;
                        case 't': content.append('\t'); break;
                        case '"': content.append('"'); break;
                        case '\\': content.append('\\'); break;
                        default: content.append(next); break;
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
            System.err.println("JSON parse error: " + e.getMessage());
            return null;
        }
    }

    private static String escapeJson(String text) {
        if (text == null) return "";
        return text
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }

    private static void loadFallbackData(SymptomAnalysisResult result) {
        result.fromFallback = true;
        result.overallRisk = "Moderate Risk";
        result.pcosPct = 45;
        result.pcosSym = "Irregular periods, Weight gain";
        result.pcodPct = 30;
        result.pcodSym = "Irregular periods";
        result.thyroidPct = 25;
        result.thyroidSym = "Fatigue, Weight gain";
        result.anemiaPct = 15;
        result.anemiaSym = "Fatigue, Pale skin";
        result.nextSteps.clear();
        result.nextSteps.add("Keep logging symptoms weekly");
        result.nextSteps.add("Re-run this analysis if new symptoms appear");
        result.nextSteps.add("Maintain balanced meals and daily movement");
        result.specialists.clear();
        result.specialists.add("Gynecologist");
        result.specialists.add("Endocrinologist");
    }
}
