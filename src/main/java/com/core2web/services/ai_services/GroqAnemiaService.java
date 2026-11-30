package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
public class GroqAnemiaService {

    private static final String API_KEY = AppConfig.get("GROQ_API_KEY");
    private static final String CHAT_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODELS_API_URL = "https://api.groq.com/openai/v1/models";

    private static volatile String activeWorkingModel = null;
    private static final Object MODEL_LOCK = new Object();

    // ============ DATA CLASSES ============
    public static class AnemiaInsights {
        public String severity = "Unknown";
        public String severityNote = "Please enter values.";
        public String hbTarget = "Target ≥ 12.0";
        public String hbDelta = "--";
        public String ferTarget = "Target ≥ 30";
        public String ferDelta = "--";
        public List<RelatedLab> relatedLabs = new ArrayList<>();
        public List<String> nutritionTips = new ArrayList<>();
    }
    public static class RelatedLab {
        public String name;
        public String value;
        public String status; // Low, Normal, High
        public RelatedLab(String n, String v, String s) { name = n; value = v; status = s; }
    }

    public static class AnemiaTrendData {
        public double[] hb;
        public double[] ferritin;
        public String[] months;
    }

    // ============ PUBLIC APIs ============
    public static CompletableFuture<AnemiaInsights> getInsights(String hb, String ferritin, String ironSup) {
        return CompletableFuture.supplyAsync(() -> {
            if (!isApiKeyValid()) return getFallbackInsights(hb, ferritin);
            try {
                String prompt = buildInsightsPrompt(hb, ferritin, ironSup);
                String response = callGroqAPI(prompt);
                return parseInsights(response);
            } catch (Exception e) {
                return getFallbackInsights(hb, ferritin);
            }
        });
    }

    public static CompletableFuture<AnemiaTrendData> getTrend(String hb, String ferritin) {
        return CompletableFuture.supplyAsync(() -> {
            if (!isApiKeyValid()) return getFallbackTrend(hb, ferritin);
            try {
                String prompt = buildTrendPrompt(hb, ferritin);
                String response = callGroqAPI(prompt);
                return parseTrend(response, hb, ferritin);
            } catch (Exception e) {
                return getFallbackTrend(hb, ferritin);
            }
        });
    }

    private static boolean isApiKeyValid() {
        return API_KEY != null && !API_KEY.trim().isEmpty() && !API_KEY.contains("YOUR_GROQ_API_KEY");
    }

    // ============ PROMPTS ============
    private static String buildInsightsPrompt(String hb, String fer, String iron) {
        return "You are a clinical hematology AI. "
                + "Patient current data: Hemoglobin=" + hb + " g/dL, Ferritin=" + fer + " ng/mL, Iron Supplement=" + iron + ". "
                + "Analyze this and output EXACTLY in this format with NO markdown, NO bold, NO extra text:\n\n"
                + "SEVERITY|one word (Normal, Mild, Moderate, Severe)|Short note (e.g. Improving from last month)\n"
                + "HBTARGET|Target condition (e.g. Target >= 12.0)|Estimated recent change (e.g. +1.2)\n"
                + "FERTARGET|Target condition (e.g. Target >= 30)|Estimated recent change (e.g. +10)\n"
                + "LAB|MCV|estimated value fL|Low/Normal/High\n"
                + "LAB|RBC count|estimated value M/uL|Low/Normal/High\n"
                + "LAB|Transferrin saturation|estimated value %|Low/Normal/High\n"
                + "LAB|Vitamin B12|estimated value pg/mL|Low/Normal/High\n"
                + "NUTRITION|tip 1 (one short sentence)\n"
                + "NUTRITION|tip 2 (one short sentence)\n"
                + "NUTRITION|tip 3 (one short sentence)\n"
                + "NUTRITION|tip 4 (one short sentence)\n\n"
                + "Rules: Estimate realistic related labs based on the Hemoglobin and Ferritin provided. Nutrition tips must focus on Indian diet and iron absorption.";
    }

    private static String buildTrendPrompt(String hb, String fer) {
        return "You are an AI generating medical chart data. "
                + "Current Hemoglobin=" + hb + ", Ferritin=" + fer + ". "
                + "Generate a realistic 7-month historical recovery trend ending in the current values. "
                + "Format EXACTLY like this with no extra text:\n\n"
                + "month1|hb_val|fer_val\n"
                + "month2|hb_val|fer_val\n"
                + "month3|hb_val|fer_val\n"
                + "month4|hb_val|fer_val\n"
                + "month5|hb_val|fer_val\n"
                + "month6|hb_val|fer_val\n"
                + "month7|" + hb + "|" + fer + "\n\n"
                + "Rules: Values must be numbers. Month must be 3 letters (Jan, Feb). Show a gradual progression.";
    }

    // ============ AUTO DISCOVERY & API CALL ============
    private static String callGroqAPI(String prompt) throws Exception {
        String model = getOrDiscoverLiveModel();
        try {
            return executeChatCompletion(prompt, model);
        } catch (Exception e) {
            synchronized (MODEL_LOCK) { activeWorkingModel = null; }
            return executeChatCompletion(prompt, getOrDiscoverLiveModel());
        }
    }

    private static String getOrDiscoverLiveModel() {
        if (activeWorkingModel != null) return activeWorkingModel;
        synchronized (MODEL_LOCK) {
            if (activeWorkingModel != null) return activeWorkingModel;
            List<String> liveModels = fetchLiveModelsFromGroq();
            String[] preferred = {"gemma2-9b-it", "llama-3.3-70b-versatile", "llama-3.1-8b-instant"};
            for (String pref : preferred) {
                if (liveModels.contains(pref)) {
                    activeWorkingModel = pref;
                    return pref;
                }
            }
            activeWorkingModel = liveModels.isEmpty() ? "gemma2-9b-it" : liveModels.get(0);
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
            if (conn.getResponseCode() == 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line; while ((line = br.readLine()) != null) sb.append(line);
                Matcher m = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"").matcher(sb.toString());
                while (m.find()) models.add(m.group(1));
            }
        } catch (Exception ignored) {}
        return models;
    }

    private static String executeChatCompletion(String prompt, String model) throws Exception {
        URL url = new URL(CHAT_API_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
        conn.setDoOutput(true);
        
        String escaped = prompt.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
        String body = "{\"model\": \"" + model + "\", \"messages\": [{\"role\": \"user\", \"content\": \"" + escaped + "\"}], \"temperature\": 0.3}";
        
        try (OutputStream os = conn.getOutputStream()) { os.write(body.getBytes("UTF-8")); }
        int rc = conn.getResponseCode();
        InputStream is = (rc >= 200 && rc < 300) ? conn.getInputStream() : conn.getErrorStream();
        BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line; while ((line = br.readLine()) != null) sb.append(line);
        if (rc < 200 || rc >= 300) throw new RuntimeException("HTTP " + rc);
        
        String res = sb.toString();
        int contentIdx = res.indexOf("\"content\"");
        if (contentIdx == -1) return "";
        int start = res.indexOf("\"", res.indexOf(":", contentIdx)) + 1;
        StringBuilder result = new StringBuilder();
        for (int i = start; i < res.length(); i++) {
            char c = res.charAt(i);
            if (c == '\\') {
                char n = res.charAt(++i);
                if (n == 'n') result.append('\n');
                else if (n == '"') result.append('"');
            } else if (c == '"') break;
            else result.append(c);
        }
        return result.toString().trim();
    }

    // ============ PARSERS ============
    private static AnemiaInsights parseInsights(String raw) {
        AnemiaInsights ins = new AnemiaInsights();
        String[] lines = raw.split("\n");
        for (String line : lines) {
            String[] p = line.replace("**", "").split("\\|");
            if (p.length < 2) continue;
            String type = p[0].trim().toUpperCase();
            if (type.equals("SEVERITY") && p.length >= 3) { ins.severity = p[1].trim(); ins.severityNote = p[2].trim(); }
            if (type.equals("HBTARGET") && p.length >= 3) { ins.hbTarget = p[1].trim(); ins.hbDelta = p[2].trim(); }
            if (type.equals("FERTARGET") && p.length >= 3) { ins.ferTarget = p[1].trim(); ins.ferDelta = p[2].trim(); }
            if (type.equals("LAB") && p.length >= 4) { ins.relatedLabs.add(new RelatedLab(p[1].trim(), p[2].trim(), p[3].trim())); }
            if (type.equals("NUTRITION")) { ins.nutritionTips.add(p[1].trim()); }
        }
        return ins;
    }

    private static AnemiaTrendData parseTrend(String raw, String curHb, String curFer) {
        AnemiaTrendData data = new AnemiaTrendData();
        List<String> m = new ArrayList<>(); List<Double> h = new ArrayList<>(); List<Double> f = new ArrayList<>();
        for (String line : raw.split("\n")) {
            String[] p = line.replace("**", "").split("\\|");
            if (p.length >= 3) {
                try {
                    m.add(p[0].trim().substring(0, 3));
                    h.add(Double.parseDouble(p[1].trim()));
                    f.add(Double.parseDouble(p[2].trim()));
                } catch (Exception ignored) {}
            }
        }
        if (m.size() >= 4) {
            data.months = m.toArray(new String[0]);
            data.hb = h.stream().mapToDouble(Double::doubleValue).toArray();
            data.ferritin = f.stream().mapToDouble(Double::doubleValue).toArray();
            return data;
        }
        return getFallbackTrend(curHb, curFer);
    }

    // ============ FALLBACKS ============
    private static AnemiaInsights getFallbackInsights(String hbStr, String ferStr) {
        AnemiaInsights ins = new AnemiaInsights();
        double hb = 0; try { hb = Double.parseDouble(hbStr); } catch (Exception ignored) {}
        ins.severity = hb >= 12 ? "Normal" : (hb >= 10 ? "Mild" : "Moderate");
        ins.severityNote = "Based on basic threshold.";
        ins.hbDelta = "+0.5"; ins.ferDelta = "+5";
        ins.relatedLabs.add(new RelatedLab("MCV", "78 fL", "Low"));
        ins.relatedLabs.add(new RelatedLab("RBC count", "4.1 M/uL", "Normal"));
        ins.nutritionTips.add("Pair iron foods with vitamin C for better absorption.");
        ins.nutritionTips.add("Avoid tea/coffee immediately after meals.");
        return ins;
    }

    private static AnemiaTrendData getFallbackTrend(String hbStr, String ferStr) {
        AnemiaTrendData d = new AnemiaTrendData();
        double hb = 10.0, fer = 20.0;
        try { hb = Double.parseDouble(hbStr); fer = Double.parseDouble(ferStr); } catch (Exception ignored) {}
        d.months = new String[]{"Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct"};
        d.hb = new double[]{hb-1.5, hb-1.2, hb-0.9, hb-0.6, hb-0.3, hb-0.1, hb};
        d.ferritin = new double[]{Math.max(5, fer-15), Math.max(8, fer-10), fer-5, fer-3, fer-2, fer-1, fer};
        return d;
    }
}
