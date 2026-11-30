package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;

    import java.io.*;
    import java.net.HttpURLConnection;
    import java.net.URL;
    import java.util.*;
    import java.util.concurrent.CompletableFuture;
    import java.util.regex.Matcher;
    import java.util.regex.Pattern;
    
    public class GroqPCODService {
    
        
        private static final String API_KEY = AppConfig.get("GROQ_API_KEY");
        private static final String CHAT_API_URL = "https://api.groq.com/openai/v1/chat/completions";
        private static final String MODELS_API_URL = "https://api.groq.com/openai/v1/models";
    
        private static volatile String activeWorkingModel = null;
        private static final Object MODEL_LOCK = new Object();
    
        // ============ DATA CLASSES ============
        public static class PCODSuggestions {
            public List<String> lifestyleTips = new ArrayList<>();
            public List<String> dietTips = new ArrayList<>();
            public List<MealItem> plateSuggestions = new ArrayList<>();
        }
    
        public static class MealItem {
            public String mealType;
            public String mealDesc;
    
            public MealItem(String mealType, String mealDesc) {
                this.mealType = mealType;
                this.mealDesc = mealDesc;
            }
        }
    
        public static class RiskTrendData {
            public double[] scores;
            public String[] months;
            public String trendDirection;
    
            public RiskTrendData(double[] scores, String[] months, String trendDirection) {
                this.scores = scores;
                this.months = months;
                this.trendDirection = trendDirection;
            }
        }
    
        // ============ PUBLIC APIs ============
        public static CompletableFuture<PCODSuggestions> getAISuggestions(List<String> activeSymptoms, int riskScore, String riskLevel) {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    String prompt = buildSuggestionPrompt(activeSymptoms, riskScore, riskLevel);
                    String response = callGroqAPI(prompt);
                     System.out.print(response);
                    return parseSuggestions(response);
                    

                } catch (Exception e) {
                    System.err.println("PCOD Suggestions Error: " + e.getMessage());
                    return getDefaultSuggestions();
                }
            });
        }
    
        public static CompletableFuture<RiskTrendData> getRiskTrend(List<String> activeSymptoms, int currentRiskScore) {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    String prompt = buildTrendPrompt(activeSymptoms, currentRiskScore);
                    String response = callGroqAPI(prompt);
                    return parseTrendData(response, currentRiskScore);
                } catch (Exception e) {
                    System.err.println("PCOD Trend Error: " + e.getMessage());
                    return getDefaultTrend(currentRiskScore);
                }
            });
        }
    
        // ============ PROMPTS (PCOD-specific) ============
        private static String buildSuggestionPrompt(List<String> symptoms, int riskScore, String riskLevel) {
            String symptomList = symptoms.isEmpty() ? "No symptoms reported" : String.join(", ", symptoms);
    
            return "You are an expert women's health assistant specialized in PCOD (Polycystic Ovarian Disease) care. "
                    + "Patient PCOD symptoms: [" + symptomList + "]. "
                    + "Risk score: " + riskScore + "/100 (" + riskLevel + "). "
                    + "Give output EXACTLY in this format with no extra text, no headers, no markdown:\n\n"
                    + "LIFESTYLE:\n"
                    + "tip1 sentence here\n"
                    + "tip2 sentence here\n"
                    + "tip3 sentence here\n"
                    + "tip4 sentence here\n"
                    + "DIET:\n"
                    + "tip1 sentence here\n"
                    + "tip2 sentence here\n"
                    + "tip3 sentence here\n"
                    + "tip4 sentence here\n"
                    + "PLATE:\n"
                    + "Breakfast|meal description here\n"
                    + "Lunch|meal description here\n"
                    + "Snack|meal description here\n"
                    + "Dinner|meal description here\n\n"
                    + "Rules: Each tip must be exactly 1 short actionable sentence. "
                    + "Focus on Indian home meals, cycle regulation, hormonal balance, and menstrual comfort. "
                    + "Personalize strongly based on reported PCOD symptoms. "
                    + "Do not use asterisks, numbering or bold text.";
        }
    
        private static String buildTrendPrompt(List<String> symptoms, int currentScore) {
            String symptomList = symptoms.isEmpty() ? "No symptoms" : String.join(", ", symptoms);
    
            return "You are a PCOD risk trend analyzer. "
                    + "Current PCOD symptoms: [" + symptomList + "]. Current risk score: " + currentScore + "/100. "
                    + "Generate a realistic 6-month historical PCOD risk trend. "
                    + "Output EXACTLY in this format with no other text:\n\n"
                    + "TREND:\n"
                    + "month1_name|score1\n"
                    + "month2_name|score2\n"
                    + "month3_name|score3\n"
                    + "month4_name|score4\n"
                    + "month5_name|score5\n"
                    + "month6_name|score6\n"
                    + "DIRECTION|Improving or Stable or Worsening\n\n"
                    + "Rules: Last month score must equal " + currentScore + ". "
                    + "Scores must be integers between 5 and 95. Use 3-letter month abbreviations (e.g. Jan, Feb).";
        }
    
        // ============ AUTO DISCOVERY GROQ CALL ============
        private static String callGroqAPI(String prompt) throws Exception {
            String model = getOrDiscoverLiveModel();
            try {
                return executeChatCompletion(prompt, model);
            } catch (Exception e) {
                synchronized (MODEL_LOCK) {
                    activeWorkingModel = null;
                }
                String fallbackModel = getOrDiscoverLiveModel();
                return executeChatCompletion(prompt, fallbackModel);
            }
        }
    
        private static String getOrDiscoverLiveModel() {
            if (activeWorkingModel != null) return activeWorkingModel;
    
            synchronized (MODEL_LOCK) {
                if (activeWorkingModel != null) return activeWorkingModel;
    
                List<String> liveModels = fetchLiveModelsFromGroq();
                String[] preferred = {
                    "gemma2-9b-it",
                    "llama-3.3-70b-versatile",
                    "llama-3.1-8b-instant",
                    "qwen-2.5-32b",
                    "mixtral-8x7b-32768",
                    "deepseek-r1-distill-llama-70b"
                };
    
                for (String pref : preferred) {
                    for (String live : liveModels) {
                        if (live.equalsIgnoreCase(pref)) {
                            activeWorkingModel = live;
                            System.out.println("✅ PCOD Groq Model: " + activeWorkingModel);
                            return activeWorkingModel;
                        }
                    }
                }
    
                for (String live : liveModels) {
                    if (!live.contains("whisper") && !live.contains("guard") && !live.contains("vision") && !live.contains("tool")) {
                        activeWorkingModel = live;
                        System.out.println("✅ PCOD Groq Model: " + activeWorkingModel);
                        return activeWorkingModel;
                    }
                }
    
                activeWorkingModel = "gemma2-9b-it";
                return activeWorkingModel;
            }
        }
    
        private static List<String> fetchLiveModelsFromGroq() {
            List<String> models = new ArrayList<>();
            try {
                URL url = new URL(MODELS_API_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
    
                if (conn.getResponseCode() == 200) {
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                    }
    
                    Pattern pattern = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"");
                    Matcher matcher = pattern.matcher(sb.toString());
                    while (matcher.find()) {
                        models.add(matcher.group(1));
                    }
                }
            } catch (Exception e) {
                System.err.println("Could not fetch Groq models: " + e.getMessage());
            }
    
            if (models.isEmpty()) {
                models.addAll(Arrays.asList("gemma2-9b-it", "llama-3.3-70b-versatile", "llama-3.1-8b-instant"));
            }
            return models;
        }
    
        private static String executeChatCompletion(String prompt, String model) throws Exception {
            URL url = new URL(CHAT_API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(20000);
    
            String escapedPrompt = prompt.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    
            String jsonBody = "{"
                    + "\"model\": \"" + model + "\","
                    + "\"messages\": [{\"role\": \"user\", \"content\": \"" + escapedPrompt + "\"}],"
                    + "\"temperature\": 0.3,"
                    + "\"max_tokens\": 600"
                    + "}";
    
            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes("UTF-8"));
            }
    
            int responseCode = conn.getResponseCode();
            InputStream is = (responseCode >= 200 && responseCode < 300)
                    ? conn.getInputStream() : conn.getErrorStream();
    
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
    
            if (responseCode < 200 || responseCode >= 300) {
                throw new RuntimeException("HTTP " + responseCode + ": " + sb);
            }
    
            return extractContentFromJSON(sb.toString());
        }
    
        // ============ JSON EXTRACTOR ============
        private static String extractContentFromJSON(String json) {
            String key = "\"content\"";
            int idx = json.indexOf(key);
            if (idx == -1) throw new RuntimeException("No content field in response");
    
            int colonIdx = json.indexOf(":", idx + key.length());
            if (colonIdx == -1) throw new RuntimeException("Malformed JSON");
    
            int startQuote = json.indexOf("\"", colonIdx + 1);
            if (startQuote == -1) throw new RuntimeException("Malformed JSON content");
    
            StringBuilder result = new StringBuilder();
            int i = startQuote + 1;
            while (i < json.length()) {
                char c = json.charAt(i);
                if (c == '\\' && i + 1 < json.length()) {
                    char next = json.charAt(i + 1);
                    switch (next) {
                        case 'n': result.append('\n'); break;
                        case 'r': result.append('\r'); break;
                        case 't': result.append('\t'); break;
                        case '"': result.append('"'); break;
                        case '\\': result.append('\\'); break;
                        default: result.append(next);
                    }
                    i += 2;
                } else if (c == '"') {
                    break;
                } else {
                    result.append(c);
                    i++;
                }
            }
            return result.toString().trim();
        }
    
        // ============ PARSERS ============
        private static PCODSuggestions parseSuggestions(String raw) {
            PCODSuggestions s = new PCODSuggestions();
            try {
                String[] lines = raw.split("\n");
                String section = "";
    
                for (String line : lines) {
                    line = line.trim();
                    if (line.isEmpty()) continue;
    
                    line = line.replaceAll("^[\\d]+[.)\\-]\\s*", "");
                    line = line.replaceAll("^[-*•✦🌿]+\\s*", "");
                    line = line.replace("**", "").trim();
    
                    if (line.toUpperCase().startsWith("LIFESTYLE")) {
                        section = "LIFESTYLE";
                        continue;
                    } else if (line.toUpperCase().startsWith("DIET")) {
                        section = "DIET";
                        continue;
                    } else if (line.toUpperCase().startsWith("PLATE")) {
                        section = "PLATE";
                        continue;
                    }
    
                    if (line.isEmpty()) continue;
    
                    switch (section) {
                        case "LIFESTYLE":
                            if (s.lifestyleTips.size() < 4 && line.length() > 5) {
                                s.lifestyleTips.add(line);
                            }
                            break;
                        case "DIET":
                            if (s.dietTips.size() < 4 && line.length() > 5) {
                                s.dietTips.add(line);
                            }
                            break;
                        case "PLATE":
                            if (s.plateSuggestions.size() < 4 && line.contains("|")) {
                                String[] parts = line.split("\\|", 2);
                                if (parts.length == 2 && parts[0].trim().length() > 0 && parts[1].trim().length() > 0) {
                                    s.plateSuggestions.add(new MealItem(parts[0].trim(), parts[1].trim()));
                                }
                            }
                            break;
                    }
                }
            } catch (Exception e) {
                System.err.println("Parse error: " + e.getMessage());
            }
    
            fillDefaults(s);
            return s;
        }
    
        private static RiskTrendData parseTrendData(String raw, int currentScore) {
            try {
                String[] lines = raw.split("\n");
                List<String> months = new ArrayList<>();
                List<Double> scores = new ArrayList<>();
                String direction = "Stable";
                boolean inTrend = false;
    
                for (String line : lines) {
                    line = line.trim().replace("**", "");
                    if (line.isEmpty()) continue;
    
                    line = line.replaceAll("^[\\d]+[.)\\-]\\s*", "").trim();
    
                    if (line.toUpperCase().startsWith("TREND")) {
                        inTrend = true;
                        continue;
                    }
    
                    if (line.toUpperCase().startsWith("DIRECTION") && line.contains("|")) {
                        String[] parts = line.split("\\|", 2);
                        if (parts.length == 2) {
                            direction = parts[1].trim();
                        }
                        continue;
                    }
    
                    if (inTrend && line.contains("|")) {
                        String[] parts = line.split("\\|", 2);
                        if (parts.length == 2) {
                            try {
                                String month = parts[0].trim();
                                double score = Double.parseDouble(parts[1].trim());
                                if (month.length() >= 3 && score >= 5 && score <= 95) {
                                    months.add(month.substring(0, 3));
                                    scores.add(score);
                                }
                            } catch (NumberFormatException ignored) {}
                        }
                    }
                }
    
                if (months.size() >= 4) {
                    double[] scoreArr = scores.stream().mapToDouble(Double::doubleValue).toArray();
                    return new RiskTrendData(scoreArr, months.toArray(new String[0]), direction);
                }
            } catch (Exception e) {
                System.err.println("Trend parse error: " + e.getMessage());
            }
            return getDefaultTrend(currentScore);
        }
    
        // ============ DEFAULTS (PCOD-specific) ============
        private static void fillDefaults(PCODSuggestions s) {
            String[] defaultLifestyle = {
                "Do gentle cardio and yoga; avoid over-training during heavy flow days.",
                "Log ovulation signs to spot anovulatory cycles early.",
                "Keep body weight change within 5-7% for cycle recovery.",
                "Practice weekly stress audits through journaling or breathing."
            };
            String[] defaultDiet = {
                "Eat an anti-inflammatory plate with leafy greens, berries and olive oil.",
                "Pair iron-rich foods with vitamin C on heavy-flow days.",
                "Include two servings of omega-3 sources like walnuts or flaxseed weekly.",
                "Limit caffeine to one cup on cramp-heavy days."
            };
            MealItem[] defaultPlate = {
                new MealItem("Breakfast", "Moong chilla + curd"),
                new MealItem("Lunch", "Millet roti, dal, sautéed greens"),
                new MealItem("Snack", "Roasted chana + walnuts"),
                new MealItem("Dinner", "Paneer bhurji + salad")
            };
    
            while (s.lifestyleTips.size() < 4) s.lifestyleTips.add(defaultLifestyle[s.lifestyleTips.size()]);
            while (s.dietTips.size() < 4) s.dietTips.add(defaultDiet[s.dietTips.size()]);
            while (s.plateSuggestions.size() < 4) s.plateSuggestions.add(defaultPlate[s.plateSuggestions.size()]);
        }
    
        private static PCODSuggestions getDefaultSuggestions() {
            PCODSuggestions s = new PCODSuggestions();
            fillDefaults(s);
            return s;
        }
    
        private static RiskTrendData getDefaultTrend(int currentScore) {
            double base = Math.min(90, currentScore + 18);
            double[] scores = { base, base - 4, base - 8, base - 12, base - 15, currentScore };
            for (int i = 0; i < scores.length; i++) {
                scores[i] = Math.max(5, Math.min(95, scores[i]));
            }
            String[] months = generateLastSixMonths();
            String dir = currentScore < base ? "Improving" : (currentScore == base ? "Stable" : "Worsening");
            return new RiskTrendData(scores, months, dir);
        }
    
        private static String[] generateLastSixMonths() {
            String[] allMonths = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
            java.util.Calendar cal = java.util.Calendar.getInstance();
            String[] result = new String[6];
            for (int i = 5; i >= 0; i--) {
                result[i] = allMonths[cal.get(java.util.Calendar.MONTH)];
                cal.add(java.util.Calendar.MONTH, -1);
            }
            return result;
        }
    }
