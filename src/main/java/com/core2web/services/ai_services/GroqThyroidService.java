
package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GroqThyroidService {

    private static final String API_KEY = AppConfig.get("GROQ_API_KEY");
    
    private static final String CHAT_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODELS_API_URL = "https://api.groq.com/openai/v1/models";

    private static volatile String activeWorkingModel = null;
    private static final Object MODEL_LOCK = new Object();
    private static boolean apiKeyWarningShown = false;

    // ============ DATA CLASSES ============
    public static class ThyroidInsights {
        public String overallStatus = "Euthyroid";
        public List<String> problems = new ArrayList<>();
        public List<String> solutions = new ArrayList<>();
        public List<String> lifestyleTips = new ArrayList<>();
        public List<String> dietTips = new ArrayList<>();
    }

    public static class ThyroidTrendData {
        public double[] tsh;
        public double[] t3;
        public double[] t4;
        public String[] months;
        public String panelStatus;
        public String panelNote;

        public ThyroidTrendData(double[] tsh, double[] t3, double[] t4, String[] months,
                                String panelStatus, String panelNote) {
            this.tsh = tsh;
            this.t3 = t3;
            this.t4 = t4;
            this.months = months;
            this.panelStatus = panelStatus;
            this.panelNote = panelNote;
        }
    }

    public static class SymptomAnalysis {
        public String severity;   
        public String suggestion; 
    }

    // ============ PUBLIC APIs ============
    public static CompletableFuture<ThyroidInsights> getInsights(double tsh, double t3, double t4,
                                                                  List<String> activeSymptoms) {
        return CompletableFuture.supplyAsync(() -> {
            if (!isApiKeyValid()) return getDefaultInsights(tsh, t3, t4);
            try {
                String prompt = buildInsightsPrompt(tsh, t3, t4, activeSymptoms);
                String response = callGroqAPI(prompt);
                return parseInsights(response);
            } catch (Exception e) {
                return getDefaultInsights(tsh, t3, t4);
            }
        });
    }

    public static CompletableFuture<ThyroidTrendData> getTrend(double tsh, double t3, double t4) {
        return CompletableFuture.supplyAsync(() -> {
            if (!isApiKeyValid()) return getDefaultTrend(tsh, t3, t4);
            try {
                String prompt = buildTrendPrompt(tsh, t3, t4);
                String response = callGroqAPI(prompt);
                return parseTrend(response, tsh, t3, t4);
            } catch (Exception e) {
                return getDefaultTrend(tsh, t3, t4);
            }
        });
    }

    public static CompletableFuture<Map<String, SymptomAnalysis>> analyzeSymptoms(
            double tsh, double t3, double t4, List<String> activeSymptoms) {
        return CompletableFuture.supplyAsync(() -> {
            if (!isApiKeyValid()) return getDefaultSymptomMap(activeSymptoms);
            try {
                String prompt = buildSymptomPrompt(tsh, t3, t4, activeSymptoms);
                String response = callGroqAPI(prompt);
                return parseSymptoms(response, activeSymptoms);
            } catch (Exception e) {
                return getDefaultSymptomMap(activeSymptoms);
            }
        });
    }

    private static boolean isApiKeyValid() {
        if (API_KEY == null || API_KEY.trim().isEmpty() || API_KEY.contains("YOUR_GROQ_API_KEY") || API_KEY.contains("XXXXXXXXXXXXXXXX")) {
            if (!apiKeyWarningShown) {
                System.out.println("⚠️ Groq API Key is not set in GroqThyroidService.java. Showing fallback medical guidance.");
                apiKeyWarningShown = true;
            }
            return false;
        }
        return true;
    }

    // ============ PROMPTS ============
    private static String buildInsightsPrompt(double tsh, double t3, double t4, List<String> symptoms) {
        String sList = symptoms.isEmpty() ? "None" : String.join(", ", symptoms);

        return "You are an expert thyroid endocrinology assistant. "
                + "Patient values: TSH=" + tsh + " mIU/L (ref 0.4-4.0), "
                + "Free T3=" + t3 + " pg/mL (ref 2.0-4.4), "
                + "Free T4=" + t4 + " ng/dL (ref 0.8-1.8). "
                + "Active symptoms user selected: [" + sList + "]. "
                + "Give output EXACTLY in this format with no markdown, no numbering, no bold:\n\n"
                + "STATUS:one word only from Euthyroid or Hypothyroid or Hyperthyroid or Subclinical\n"
                + "PROBLEMS:\n"
                + "problem1 short sentence\n"
                + "problem2 short sentence\n"
                + "problem3 short sentence\n"
                + "SOLUTIONS:\n"
                + "solution1 short sentence\n"
                + "solution2 short sentence\n"
                + "solution3 short sentence\n"
                + "LIFESTYLE:\n"
                + "lifestyle tip1 short sentence\n"
                + "lifestyle tip2 short sentence\n"
                + "lifestyle tip3 short sentence\n"
                + "DIET:\n"
                + "diet tip1 short sentence\n"
                + "diet tip2 short sentence\n"
                + "diet tip3 short sentence\n\n"
                + "Rules: Each item strictly 1 short sentence. Personalized for Indian patient. "
                + "No headers other than shown. No asterisks. No numbers.";
    }

    private static String buildTrendPrompt(double tsh, double t3, double t4) {
        return "You are a thyroid panel trend analyzer. "
                + "Current values: TSH=" + tsh + ", Free T3=" + t3 + ", Free T4=" + t4 + ". "
                + "Generate a realistic 9-month historical thyroid panel trend leading to current values. "
                + "Output EXACTLY in this format with no other text:\n\n"
                + "TREND:\n"
                + "month|tsh|t3|t4\n"
                + "month|tsh|t3|t4\n"
                + "month|tsh|t3|t4\n"
                + "month|tsh|t3|t4\n"
                + "month|tsh|t3|t4\n"
                + "month|tsh|t3|t4\n"
                + "month|tsh|t3|t4\n"
                + "month|tsh|t3|t4\n"
                + "month|tsh|t3|t4\n"
                + "STATUS|Euthyroid or Hypothyroid or Hyperthyroid or Subclinical\n"
                + "NOTE|one short sentence describing overall trend\n\n"
                + "Rules: Last month MUST have TSH=" + tsh + ", T3=" + t3 + ", T4=" + t4 + ". "
                + "TSH between 0.1 and 10.0. T3 between 0.5 and 5.0. T4 between 0.5 and 2.5. "
                + "Use 3-letter month names like Jan, Feb, Mar etc.";
    }

    private static String buildSymptomPrompt(double tsh, double t3, double t4, List<String> symptoms) {
        String sList = symptoms.isEmpty() ? "None" : String.join(", ", symptoms);
        return "You are a thyroid symptom analyzer. "
                + "Patient values: TSH=" + tsh + " mIU/L, Free T3=" + t3 + " pg/mL, Free T4=" + t4 + " ng/dL. "
                + "Currently reported symptoms: [" + sList + "]. "
                + "For EACH of these 6 symptoms output analysis in EXACT format below with no extra text:\n\n"
                + "Fatigue|severity|one short suggestion sentence\n"
                + "Hair fall|severity|one short suggestion sentence\n"
                + "Cold intolerance|severity|one short suggestion sentence\n"
                + "Weight change|severity|one short suggestion sentence\n"
                + "Constipation|severity|one short suggestion sentence\n"
                + "Mood dips|severity|one short suggestion sentence\n\n"
                + "Rules: severity must be one word only from Mild, Moderate, Severe, Resolved. "
                + "If a symptom is in the user's active list, mark it as Moderate or Severe based on lab values. "
                + "If NOT selected by user and labs are normal, mark it Resolved. "
                + "Suggestion must be exactly 1 short sentence. No markdown.";
    }

    // ============ AUTO DISCOVERY ============
    private static String callGroqAPI(String prompt) throws Exception {
        String model = getOrDiscoverLiveModel();
        try {
            return executeChatCompletion(prompt, model);
        } catch (Exception e) {
            synchronized (MODEL_LOCK) {
                activeWorkingModel = null;
            }
            String fallback = getOrDiscoverLiveModel();
            return executeChatCompletion(prompt, fallback);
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
                "mixtral-8x7b-32768"
            };

            for (String pref : preferred) {
                for (String live : liveModels) {
                    if (live.equalsIgnoreCase(pref)) {
                        activeWorkingModel = live;
                        System.out.println("✅ Thyroid Groq Connected with model: " + activeWorkingModel);
                        return activeWorkingModel;
                    }
                }
            }

            for (String live : liveModels) {
                if (!live.contains("whisper") && !live.contains("guard") && !live.contains("vision") && !live.contains("tool")) {
                    activeWorkingModel = live;
                    System.out.println("✅ Thyroid Groq Connected with model: " + activeWorkingModel);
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
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);

            if (conn.getResponseCode() == 200) {
                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                }
                Pattern p = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"");
                Matcher m = p.matcher(sb.toString());
                while (m.find()) models.add(m.group(1));
            }
        } catch (Exception ignored) {}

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
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(15000);

        String escaped = prompt.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");

        String body = "{"
                + "\"model\": \"" + model + "\","
                + "\"messages\": [{\"role\": \"user\", \"content\": \"" + escaped + "\"}],"
                + "\"temperature\": 0.3,"
                + "\"max_tokens\": 900"
                + "}";

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes("UTF-8"));
        }

        int rc = conn.getResponseCode();
        InputStream is = (rc >= 200 && rc < 300) ? conn.getInputStream() : conn.getErrorStream();
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        if (rc < 200 || rc >= 300) throw new RuntimeException("HTTP " + rc + ": " + sb);
        return extractContentFromJSON(sb.toString());
    }

    private static String extractContentFromJSON(String json) {
        String key = "\"content\"";
        int idx = json.indexOf(key);
        if (idx == -1) throw new RuntimeException("No content field");
        int colonIdx = json.indexOf(":", idx + key.length());
        int startQuote = json.indexOf("\"", colonIdx + 1);
        StringBuilder result = new StringBuilder();
        int i = startQuote + 1;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                char n = json.charAt(i + 1);
                switch (n) {
                    case 'n': result.append('\n'); break;
                    case 'r': result.append('\r'); break;
                    case 't': result.append('\t'); break;
                    case '"': result.append('"'); break;
                    case '\\': result.append('\\'); break;
                    default: result.append(n);
                }
                i += 2;
            } else if (c == '"') break;
            else { result.append(c); i++; }
        }
        return result.toString().trim();
    }

    // ============ PARSERS ============
    private static ThyroidInsights parseInsights(String raw) {
        ThyroidInsights ins = new ThyroidInsights();
        try {
            String[] lines = raw.split("\n");
            String section = "";
            for (String line : lines) {
                line = line.trim().replace("**", "");
                if (line.isEmpty()) continue;
                line = line.replaceAll("^[\\d]+[.)\\-]\\s*", "");
                line = line.replaceAll("^[-*•]+\\s*", "").trim();

                String upper = line.toUpperCase();
                if (upper.startsWith("STATUS")) {
                    if (line.contains(":")) {
                        String v = line.substring(line.indexOf(":") + 1).trim();
                        if (!v.isEmpty()) ins.overallStatus = capitalize(v.split("\\s+")[0]);
                    }
                    section = "";
                    continue;
                }
                if (upper.startsWith("PROBLEMS")) { section = "P"; continue; }
                if (upper.startsWith("SOLUTIONS")) { section = "S"; continue; }
                if (upper.startsWith("LIFESTYLE")) { section = "L"; continue; }
                if (upper.startsWith("DIET")) { section = "D"; continue; }

                if (line.length() < 5) continue;
                switch (section) {
                    case "P": if (ins.problems.size() < 3) ins.problems.add(line); break;
                    case "S": if (ins.solutions.size() < 3) ins.solutions.add(line); break;
                    case "L": if (ins.lifestyleTips.size() < 3) ins.lifestyleTips.add(line); break;
                    case "D": if (ins.dietTips.size() < 3) ins.dietTips.add(line); break;
                }
            }
        } catch (Exception ignored) {}

        fillDefaultInsights(ins);
        return ins;
    }

    private static ThyroidTrendData parseTrend(String raw, double curTsh, double curT3, double curT4) {
        try {
            String[] lines = raw.split("\n");
            List<String> months = new ArrayList<>();
            List<Double> tshList = new ArrayList<>();
            List<Double> t3List = new ArrayList<>();
            List<Double> t4List = new ArrayList<>();
            String status = "Euthyroid";
            String note = "Panel trending steady.";
            boolean inTrend = false;

            for (String line : lines) {
                line = line.trim().replace("**", "");
                if (line.isEmpty()) continue;
                line = line.replaceAll("^[\\d]+[.)\\-]\\s*", "").trim();

                String upper = line.toUpperCase();
                if (upper.startsWith("TREND")) { inTrend = true; continue; }
                if (upper.startsWith("STATUS") && line.contains("|")) {
                    String[] p = line.split("\\|", 2);
                    if (p.length == 2) status = capitalize(p[1].trim().split("\\s+")[0]);
                    continue;
                }
                if (upper.startsWith("NOTE") && line.contains("|")) {
                    String[] p = line.split("\\|", 2);
                    if (p.length == 2) note = p[1].trim();
                    continue;
                }

                if (inTrend && line.contains("|")) {
                    String[] parts = line.split("\\|");
                    if (parts.length >= 4) {
                        try {
                            String mo = parts[0].trim();
                            double th = Double.parseDouble(parts[1].trim());
                            double t3v = Double.parseDouble(parts[2].trim());
                            double t4v = Double.parseDouble(parts[3].trim());
                            if (mo.length() >= 3 && th >= 0.05 && th <= 15 && t3v >= 0.3 && t3v <= 6 && t4v >= 0.3 && t4v <= 3) {
                                months.add(mo.substring(0, 3));
                                tshList.add(th);
                                t3List.add(t3v);
                                t4List.add(t4v);
                            }
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }

            if (months.size() >= 5) {
                double[] tshArr = tshList.stream().mapToDouble(Double::doubleValue).toArray();
                double[] t3Arr = t3List.stream().mapToDouble(Double::doubleValue).toArray();
                double[] t4Arr = t4List.stream().mapToDouble(Double::doubleValue).toArray();
                return new ThyroidTrendData(tshArr, t3Arr, t4Arr, months.toArray(new String[0]), status, note);
            }
        } catch (Exception ignored) {}
        return getDefaultTrend(curTsh, curT3, curT4);
    }

    private static Map<String, SymptomAnalysis> parseSymptoms(String raw, List<String> active) {
        Map<String, SymptomAnalysis> map = new LinkedHashMap<>();
        try {
            String[] lines = raw.split("\n");
            for (String line : lines) {
                line = line.trim().replace("**", "");
                if (line.isEmpty() || !line.contains("|")) continue;
                line = line.replaceAll("^[\\d]+[.)\\-]\\s*", "").trim();
                String[] parts = line.split("\\|", 3);
                if (parts.length == 3) {
                    String name = parts[0].trim();
                    String severity = capitalize(parts[1].trim().split("\\s+")[0]);
                    String suggestion = parts[2].trim();
                    if (!name.isEmpty() && !severity.isEmpty() && !suggestion.isEmpty()) {
                        SymptomAnalysis sa = new SymptomAnalysis();
                        sa.severity = severity;
                        sa.suggestion = suggestion;
                        map.put(name, sa);
                    }
                }
            }
        } catch (Exception ignored) {}

        String[] all = {"Fatigue", "Hair fall", "Cold intolerance", "Weight change", "Constipation", "Mood dips"};
        for (String s : all) {
            if (!map.containsKey(s)) {
                SymptomAnalysis sa = new SymptomAnalysis();
                sa.severity = active.contains(s) ? "Moderate" : "Resolved";
                sa.suggestion = active.contains(s) ? "Discuss with doctor at next visit." : "No action needed.";
                map.put(s, sa);
            }
        }
        return map;
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        s = s.toLowerCase();
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ============ DEFAULTS ============
    private static void fillDefaultInsights(ThyroidInsights ins) {
        String[] p = {
            "TSH values require periodic monitoring with your doctor.",
            "Free T3 and T4 balance should be verified via laboratory testing.",
            "Report persistent fatigue or weight changes to your endocrinologist."
        };
        String[] s = {
            "Take thyroid medication on an empty stomach at the same time daily.",
            "Retest full thyroid panel after 6-8 weeks as advised by your physician.",
            "Avoid calcium, iron or antacids within 4 hours of thyroid medication."
        };
        String[] l = {
            "Maintain consistent sleep before 11 PM for hormone recovery.",
            "Perform 20-30 minutes of moderate walking 5 days a week.",
            "Practice daily stress reduction through pranayama or meditation."
        };
        String[] d = {
            "Include selenium sources like Brazil nuts, eggs and fish weekly.",
            "Add zinc-rich foods such as pumpkin seeds and legumes daily.",
            "Ensure adequate iodine intake through iodized salt and whole foods."
        };
        while (ins.problems.size() < 3) ins.problems.add(p[ins.problems.size()]);
        while (ins.solutions.size() < 3) ins.solutions.add(s[ins.solutions.size()]);
        while (ins.lifestyleTips.size() < 3) ins.lifestyleTips.add(l[ins.lifestyleTips.size()]);
        while (ins.dietTips.size() < 3) ins.dietTips.add(d[ins.dietTips.size()]);
    }

    private static ThyroidInsights getDefaultInsights(double tsh, double t3, double t4) {
        ThyroidInsights ins = new ThyroidInsights();
        if (tsh > 4.0) ins.overallStatus = "Hypothyroid";
        else if (tsh < 0.4) ins.overallStatus = "Hyperthyroid";
        else ins.overallStatus = "Euthyroid";
        fillDefaultInsights(ins);
        return ins;
    }

    private static ThyroidTrendData getDefaultTrend(double tsh, double t3, double t4) {
        String[] months = generateLast9Months();
        int n = 9;
        double[] tshArr = new double[n];
        double[] t3Arr = new double[n];
        double[] t4Arr = new double[n];
        double tshStart = Math.min(8.0, tsh + 3.5);
        double t3Start = Math.max(0.5, t3 - 0.4);
        double t4Start = Math.max(0.5, t4 - 0.4);
        for (int i = 0; i < n; i++) {
            double frac = (double) i / (n - 1);
            tshArr[i] = tshStart + frac * (tsh - tshStart);
            t3Arr[i] = t3Start + frac * (t3 - t3Start);
            t4Arr[i] = t4Start + frac * (t4 - t4Start);
        }
        String status = (tsh > 4.0) ? "Hypothyroid" : (tsh < 0.4 ? "Hyperthyroid" : "Euthyroid");
        String note = "TSH moving toward reference range while T3/T4 stabilize.";
        return new ThyroidTrendData(tshArr, t3Arr, t4Arr, months, status, note);
    }

    private static Map<String, SymptomAnalysis> getDefaultSymptomMap(List<String> active) {
        Map<String, SymptomAnalysis> map = new LinkedHashMap<>();
        String[] all = {"Fatigue", "Hair fall", "Cold intolerance", "Weight change", "Constipation", "Mood dips"};
        for (String s : all) {
            SymptomAnalysis sa = new SymptomAnalysis();
            sa.severity = active.contains(s) ? "Moderate" : "Resolved";
            sa.suggestion = active.contains(s) ? "Track weekly and inform doctor." : "No concern currently.";
            map.put(s, sa);
        }
        return map;
    }

    private static String[] generateLast9Months() {
        String[] all = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        Calendar cal = Calendar.getInstance();
        String[] r = new String[9];
        for (int i = 8; i >= 0; i--) {
            r[i] = all[cal.get(Calendar.MONTH)];
            cal.add(Calendar.MONTH, -1);
        }
        return r;
    }
}
