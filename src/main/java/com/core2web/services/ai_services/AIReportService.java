
package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * AI Report Analyzer Service — Groq API Integration
 *
 * Supports:
 *  - JPG
 *  - JPEG
 *  - PNG
 *  - WEBP (mime detection only)
 *  - PDF text extraction
 *
 * Groq Vision:
 *  - qwen/qwen3.6-27b
 *  - qwen/qwen3.8-27b
 *
 * IMPORTANT:
 * API key is intentionally kept inside this class
 * because requested by project owner.
 */
public class AIReportService {

    /*
     * IMPORTANT:
     * Replace this with your NEW Groq API key.
     *
     * DO NOT use the key that was previously posted in chat.
     */
    private static final String GROQ_API_KEY =
            AppConfig.get("GROQ_API_KEY");

    private static final String GROQ_URL =
            "https://api.groq.com/openai/v1/chat/completions";

    /*
     * Current Groq multimodal models.
     *
     * qwen/qwen3.6-27b supports:
     * text + image
     *
     * qwen/qwen3.8-27b supports:
     * text + image
     */
    private static final String[] VISION_MODELS = {
            "qwen/qwen3.6-27b",
            "qwen/qwen3.8-27b"
    };

    /*
     * Text-only model for PDF extracted text.
     */
    private static final String[] TEXT_MODELS = {
            "llama-3.1-8b-instant",
            "llama-3.3-70b-versatile"
    };

    /*
     * Original image can be large in dimensions.
     *
     * We resize before sending to Groq because vision images
     * consume input tokens.
     */
    private static final int MAX_IMAGE_WIDTH = 1600;
    private static final int MAX_IMAGE_HEIGHT = 1600;

    /*
     * JPEG quality.
     *
     * 0.70 gives good readability for medical reports while
     * reducing request size.
     */
    private static final float JPEG_QUALITY = 0.70f;

    /*
     * Maximum number of retries for vision.
     */
    private static final int MAX_VISION_ATTEMPTS = 2;

    public static class ReportAnalysis {

        public String fileName;
        public String reportType;
        public String reportDate;
        public String summary;

        public int flaggedCount;

        public List<AbnormalValue> abnormalValues =
                new ArrayList<>();

        public List<MedicalTerm> medicalTerms =
                new ArrayList<>();

        public List<HealthInsight> healthInsights =
                new ArrayList<>();

        public List<NormalValue> normalValues =
                new ArrayList<>();

        public String rawAIResponse;
    }

    public static class AbnormalValue {

        public String parameterName;
        public String referenceRange;
        public String actualValue;
        public boolean isAbnormal;
        public String direction;

        public AbnormalValue(
                String name,
                String ref,
                String value,
                boolean abnormal,
                String dir) {

            this.parameterName = name;
            this.referenceRange = ref;
            this.actualValue = value;
            this.isAbnormal = abnormal;
            this.direction = dir;
        }
    }

    public static class NormalValue {

        public String parameterName;
        public String referenceRange;
        public String actualValue;

        public NormalValue(
                String name,
                String ref,
                String value) {

            this.parameterName = name;
            this.referenceRange = ref;
            this.actualValue = value;
        }
    }

    public static class MedicalTerm {

        public String term;
        public String explanation;

        public MedicalTerm(
                String term,
                String explanation) {

            this.term = term;
            this.explanation = explanation;
        }
    }

    public static class HealthInsight {

        public String title;
        public String description;
        public String priority;
        public String emoji;

        public HealthInsight(
                String title,
                String desc,
                String priority,
                String emoji) {

            this.title = title;
            this.description = desc;
            this.priority = priority;
            this.emoji = emoji;
        }
    }

    private static final List<ReportAnalysis> storedReports =
            new ArrayList<>();

    private static final List<AbnormalValue> allAbnormalValues =
            new ArrayList<>();

    private static final List<MedicalTerm> allMedicalTerms =
            new ArrayList<>();

    private static final List<HealthInsight> allHealthInsights =
            new ArrayList<>();

    public static List<ReportAnalysis> getStoredReports() {
        return new ArrayList<>(storedReports);
    }

    public static List<AbnormalValue> getAllAbnormalValues() {
        return new ArrayList<>(allAbnormalValues);
    }

    public static List<MedicalTerm> getAllMedicalTerms() {
        return new ArrayList<>(allMedicalTerms);
    }

    public static List<HealthInsight> getAllHealthInsights() {
        return new ArrayList<>(allHealthInsights);
    }

    public static int getTotalFlaggedCount() {
        return allAbnormalValues.size();
    }

    public static CompletableFuture<ReportAnalysis> analyzeReport(
            File file) {

        return CompletableFuture.supplyAsync(() -> {

            try {

                if (file == null) {
                    throw new IOException("File is null.");
                }

                String validationError = validateFile(file);

                if (validationError != null) {
                    throw new IOException(validationError);
                }

                byte[] fileBytes =
                        Files.readAllBytes(file.toPath());

                String mimeType =
                        detectMimeType(file.getName());

                boolean isImage =
                        mimeType.startsWith("image/");

                boolean isPdf =
                        mimeType.equals("application/pdf");

                System.out.println(
                        "📤 Uploading file: "
                                + file.getName()
                                + " ("
                                + (fileBytes.length / 1024)
                                + " KB, "
                                + mimeType
                                + ")"
                );

                String prompt =
                        buildAnalysisPrompt();

                String aiResponse;

                if (isImage) {

                    System.out.println(
                            "🖼 Image detected. Preparing optimized image..."
                    );

                    byte[] optimizedImage =
                            optimizeImage(fileBytes);

                    System.out.println(
                            "📦 Original size: "
                                    + fileBytes.length / 1024
                                    + " KB"
                    );

                    System.out.println(
                            "📦 Optimized size: "
                                    + optimizedImage.length / 1024
                                    + " KB"
                    );

                    String base64Data =
                            Base64.getEncoder()
                                    .encodeToString(optimizedImage);

                    /*
                     * We send JPEG because it is much smaller than
                     * a raw PNG in many cases.
                     */
                    aiResponse =
                            callGroqVision(
                                    prompt,
                                    base64Data,
                                    "image/jpeg"
                            );
                }

                else if (isPdf) {

                    String pdfText =
                            extractTextFromPdf(fileBytes);

                    if (pdfText == null ||
                            pdfText.isBlank()) {

                        throw new RuntimeException(
                                "Could not extract text from PDF. "
                                        + "Please upload a clear JPG/PNG image "
                                        + "or a text-based PDF."
                        );
                    }

                    System.out.println(
                            "📄 Extracted PDF text: "
                                    + pdfText.length()
                                    + " chars"
                    );

                    String fullPrompt =
                            prompt
                                    + "\n\n"
                                    + "--- MEDICAL REPORT CONTENT ---"
                                    + "\n"
                                    + pdfText;

                    aiResponse =
                            callGroqText(fullPrompt);
                }

                else {

                    throw new RuntimeException(
                            "Unsupported file type: "
                                    + mimeType
                    );
                }

                System.out.println(
                        "✅ AI response received ("
                                + aiResponse.length()
                                + " chars)"
                );

                ReportAnalysis analysis =
                        parseAIResponse(
                                aiResponse,
                                file.getName()
                        );

                analysis.rawAIResponse =
                        aiResponse;

                synchronized (storedReports) {

                    storedReports.add(0, analysis);

                    allAbnormalValues.addAll(
                            analysis.abnormalValues
                    );

                    allMedicalTerms.addAll(
                            analysis.medicalTerms
                    );

                    allHealthInsights.addAll(
                            analysis.healthInsights
                    );

                    removeDuplicateTerms();
                }

                return analysis;

            } catch (Exception e) {

                e.printStackTrace();

                throw new RuntimeException(
                        "Failed to analyze report: "
                                + e.getMessage()
                );
            }
        });
    }

    private static String buildAnalysisPrompt() {

        return """
            You are a medical report analyzer AI assistant for a women's health application.

            TASK:
            Analyze the uploaded medical report carefully.

            The report may be:
            - Blood test
            - Thyroid panel
            - CBC
            - Hormone report
            - Ultrasound
            - Prescription
            - Other medical document

            RULES:

            1. Extract ONLY parameters actually visible in the report.

            2. Never invent values.

            3. Extract actual values and reference ranges when visible.

            4. Flag values outside the reference range.

            5. Consider female reference ranges when applicable.

            6. Explain medical terminology in simple language.

            7. Give practical health insights.

            8. Do NOT provide a medical diagnosis.

            9. Do NOT claim that the patient definitely has a disease.

            10. Recommendations should be discussed with a qualified doctor.

            11. If the image is blurry or unreadable, clearly say so.

            12. If a value is borderline, mention it as borderline.

            13. For prescriptions, extract medicine names and dosages
                as medical terms or report information.

            14. Output ONLY valid JSON.

            JSON FORMAT:

            {
              "reportType": "Blood Report / Thyroid Panel / Ultrasound / Prescription / Other",
              "reportDate": "extracted date or Unknown",
              "summary": "One line summary",

              "flaggedCount": 0,

              "abnormalValues": [
                {
                  "parameterName": "TSH",
                  "referenceRange": "0.4 - 4.0 mIU/L",
                  "actualValue": "5.2 mIU/L",
                  "isAbnormal": true,
                  "direction": "HIGH"
                }
              ],

              "normalValues": [
                {
                  "parameterName": "Hemoglobin",
                  "referenceRange": "12 - 16 g/dL",
                  "actualValue": "13.5 g/dL"
                }
              ],

              "medicalTerms": [
                {
                  "term": "TSH",
                  "explanation": "A hormone used to assess thyroid function."
                }
              ],

              "healthInsights": [
                {
                  "title": "Thyroid follow-up",
                  "description": "Discuss the elevated TSH result with your doctor.",
                  "priority": "Medium Priority",
                  "emoji": "🩺"
                }
              ]
            }

            IMPORTANT:
            Return JSON only.
            No markdown.
            No ```json.
            No extra text.
            """;
    }

    private static String callGroqText(
            String prompt) throws IOException {

        IOException lastError = null;

        for (String model : TEXT_MODELS) {

            try {

                System.out.println(
                        "🔄 Trying Groq text model: "
                                + model
                );

                JSONObject requestBody =
                        new JSONObject();

                requestBody.put(
                        "model",
                        model
                );

                requestBody.put(
                        "temperature",
                        0.1
                );

                requestBody.put(
                        "max_tokens",
                        4000
                );

                /*
                 * JSON mode.
                 */
                JSONObject responseFormat =
                        new JSONObject();

                responseFormat.put(
                        "type",
                        "json_object"
                );

                requestBody.put(
                        "response_format",
                        responseFormat
                );

                JSONArray messages =
                        new JSONArray();

                JSONObject systemMsg =
                        new JSONObject();

                systemMsg.put(
                        "role",
                        "system"
                );

                systemMsg.put(
                        "content",
                        "You are a precise medical report analyzer. "
                                + "Return valid JSON only."
                );

                messages.put(systemMsg);

                JSONObject userMsg =
                        new JSONObject();

                userMsg.put(
                        "role",
                        "user"
                );

                userMsg.put(
                        "content",
                        prompt
                );

                messages.put(userMsg);

                requestBody.put(
                        "messages",
                        messages
                );

                String result =
                        executeGroqRequest(
                                requestBody
                        );

                System.out.println(
                        "✅ Text model success: "
                                + model
                );

                return result;

            } catch (IOException e) {

                lastError = e;

                System.err.println(
                        "❌ Text model "
                                + model
                                + " failed: "
                                + e.getMessage()
                );

                if (isModelError(e)) {
                    continue;
                }

                throw e;
            }
        }

        throw new IOException(
                "All Groq text models failed. Last error: "
                        + (lastError != null
                        ? lastError.getMessage()
                        : "unknown")
        );
    }

    private static String callGroqVision(
            String prompt,
            String base64Data,
            String mimeType) throws IOException {

        IOException lastError = null;

        String dataUrl =
                "data:"
                        + mimeType
                        + ";base64,"
                        + base64Data;

        int attempt = 0;

        for (String model : VISION_MODELS) {

            attempt++;

            if (attempt > MAX_VISION_ATTEMPTS) {
                break;
            }

            try {

                System.out.println(
                        "🔄 Trying Groq vision model: "
                                + model
                );

                JSONObject requestBody =
                        new JSONObject();

                requestBody.put(
                        "model",
                        model
                );

                /*
                 * Very important:
                 *
                 * Your old request used 8192.
                 * That can contribute to TPM pressure.
                 *
                 * 2500 is enough for our structured JSON.
                 */
                requestBody.put(
                        "max_tokens",
                        2500
                );

                requestBody.put(
                        "temperature",
                        0.1
                );

                /*
                 * JSON output.
                 */
                JSONObject responseFormat =
                        new JSONObject();

                responseFormat.put(
                        "type",
                        "json_object"
                );

                requestBody.put(
                        "response_format",
                        responseFormat
                );

                JSONArray messages =
                        new JSONArray();

                JSONObject userMsg =
                        new JSONObject();

                userMsg.put(
                        "role",
                        "user"
                );

                JSONArray contentParts =
                        new JSONArray();

                // ----------------------------------------------------
                // TEXT
                // ----------------------------------------------------

                JSONObject textPart =
                        new JSONObject();

                textPart.put(
                        "type",
                        "text"
                );

                textPart.put(
                        "text",
                        prompt
                                + "\n\n"
                                + "IMPORTANT: Read the uploaded "
                                + "medical report image carefully. "
                                + "Return ONLY JSON."
                );

                contentParts.put(
                        textPart
                );

                // ----------------------------------------------------
                // IMAGE
                // ----------------------------------------------------

                JSONObject imagePart =
                        new JSONObject();

                imagePart.put(
                        "type",
                        "image_url"
                );

                JSONObject imageUrl =
                        new JSONObject();

                imageUrl.put(
                        "url",
                        dataUrl
                );

                imagePart.put(
                        "image_url",
                        imageUrl
                );

                contentParts.put(
                        imagePart
                );

                userMsg.put(
                        "content",
                        contentParts
                );

                messages.put(
                        userMsg
                );

                requestBody.put(
                        "messages",
                        messages
                );

                String result =
                        executeGroqRequest(
                                requestBody
                        );

                System.out.println(
                        "✅ Vision model success: "
                                + model
                );

                return result;

            } catch (IOException e) {

                lastError = e;

                System.err.println(
                        "❌ Vision model "
                                + model
                                + " failed: "
                                + e.getMessage()
                );

                String message =
                        e.getMessage() != null
                                ? e.getMessage()
                                : "";

                /*
                 * 413 = request/token limit.
                 *
                 * Do not immediately fail if another
                 * vision model is available.
                 */
                if (message.contains("413")
                        || message.contains("rate_limit_exceeded")
                        || message.contains("tokens per minute")
                        || message.contains("Request too large")) {

                    System.err.println(
                            "⚠ Groq TPM limit reached. "
                                    + "Trying fallback vision model..."
                    );

                    continue;
                }

                if (isModelError(e)) {
                    continue;
                }

                throw e;
            }
        }

        throw new IOException(
                "All Groq vision models failed. "
                        + "Last error: "
                        + (lastError != null
                        ? lastError.getMessage()
                        : "unknown")
        );
    }

    /**
     * Resize and compress image before sending to Groq.
     *
     * This is important for vision requests because image input
     * contributes to input token usage.
     */
    private static byte[] optimizeImage(
            byte[] originalBytes) throws IOException {

        ByteArrayInputStream input =
                new ByteArrayInputStream(
                        originalBytes
                );

        BufferedImage original =
                ImageIO.read(input);

        /*
         * If Java cannot read the image,
         * use original bytes.
         */
        if (original == null) {

            System.out.println(
                    "⚠ Could not decode image. "
                            + "Sending original bytes."
            );

            return originalBytes;
        }

        int originalWidth =
                original.getWidth();

        int originalHeight =
                original.getHeight();

        System.out.println(
                "🖼 Original dimensions: "
                        + originalWidth
                        + "x"
                        + originalHeight
        );

        /*
         * Calculate resize ratio.
         */
        double scale =
                Math.min(
                        1.0,
                        Math.min(
                                (double) MAX_IMAGE_WIDTH
                                        / originalWidth,
                                (double) MAX_IMAGE_HEIGHT
                                        / originalHeight
                        )
                );

        int newWidth =
                Math.max(
                        1,
                        (int) (
                                originalWidth * scale
                        )
                );

        int newHeight =
                Math.max(
                        1,
                        (int) (
                                originalHeight * scale
                        )
                );

        BufferedImage resized =
                new BufferedImage(
                        newWidth,
                        newHeight,
                        BufferedImage.TYPE_INT_RGB
                );

        Graphics2D graphics =
                resized.createGraphics();

        graphics.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        graphics.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_SPEED
        );

        graphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        graphics.drawImage(
                original,
                0,
                0,
                newWidth,
                newHeight,
                null
        );

        graphics.dispose();

        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        /*
         * Write JPEG.
         *
         * ImageIO's standard JPEG writer does not provide
         * direct quality control without ImageWriteParam.
         *
         * This simple conversion is already useful for
         * reducing PNG size.
         */
        javax.imageio.ImageWriter writer =
                ImageIO.getImageWritersByFormatName(
                        "jpg"
                ).next();

        javax.imageio.stream.ImageOutputStream ios =
                ImageIO.createImageOutputStream(
                        output
                );

        writer.setOutput(ios);

        javax.imageio.ImageWriteParam param =
                writer.getDefaultWriteParam();

        if (param.canWriteCompressed()) {

            param.setCompressionMode(
                    javax.imageio.ImageWriteParam.MODE_EXPLICIT
            );

            param.setCompressionQuality(
                    JPEG_QUALITY
            );
        }

        writer.write(
                null,
                new javax.imageio.IIOImage(
                        resized,
                        null,
                        null
                ),
                param
        );

        ios.close();
        writer.dispose();

        byte[] result =
                output.toByteArray();

        System.out.println(
                "🖼 Optimized dimensions: "
                        + newWidth
                        + "x"
                        + newHeight
        );

        return result;
    }

    private static String executeGroqRequest(
            JSONObject requestBody)
            throws IOException {

        if (GROQ_API_KEY == null
                || GROQ_API_KEY.isBlank()
                || GROQ_API_KEY.startsWith(
                        "PASTE_YOUR_NEW")) {

            throw new IOException(
                    "Groq API key is not configured. "
                            + "Put your new Groq API key "
                            + "inside GROQ_API_KEY."
            );
        }

        URL url =
                new URL(GROQ_URL);

        HttpURLConnection conn =
                (HttpURLConnection)
                        url.openConnection();

        conn.setRequestMethod(
                "POST"
        );

        conn.setRequestProperty(
                "Content-Type",
                "application/json"
        );

        conn.setRequestProperty(
                "Authorization",
                "Bearer " + GROQ_API_KEY
        );

        conn.setDoOutput(true);

        conn.setConnectTimeout(
                60000
        );

        conn.setReadTimeout(
                180000
        );

        byte[] body =
                requestBody
                        .toString()
                        .getBytes(
                                StandardCharsets.UTF_8
                        );

        System.out.println(
                "📡 Groq request size: "
                        + body.length / 1024
                        + " KB"
        );

        try (OutputStream os =
                     conn.getOutputStream()) {

            os.write(body);
        }

        int responseCode =
                conn.getResponseCode();

        InputStream is;

        if (responseCode >= 200
                && responseCode < 300) {

            is = conn.getInputStream();

        } else {

            is = conn.getErrorStream();
        }

        StringBuilder response =
                new StringBuilder();

        if (is != null) {

            try (BufferedReader br =
                         new BufferedReader(
                                 new InputStreamReader(
                                         is,
                                         StandardCharsets.UTF_8
                                 )
                         )) {

                String line;

                while ((line = br.readLine())
                        != null) {

                    response.append(line);
                }
            }
        }

        if (responseCode < 200
                || responseCode >= 300) {

            throw new IOException(
                    "Groq API error ("
                            + responseCode
                            + "): "
                            + response
            );
        }

        JSONObject json =
                new JSONObject(
                        response.toString()
                );

        if (!json.has("choices")
                || json.getJSONArray(
                "choices"
        ).length() == 0) {

            throw new IOException(
                    "Empty response from Groq: "
                            + response
            );
        }

        JSONObject choice =
                json.getJSONArray(
                                "choices"
                        )
                        .getJSONObject(0);

        JSONObject message =
                choice.getJSONObject(
                        "message"
                );

        return message.getString(
                "content"
        );
    }

    private static boolean isModelError(
            IOException e) {

        String msg =
                e.getMessage() != null
                        ? e.getMessage()
                        : "";

        return msg.contains("404")
                || msg.contains("model_not_found")
                || msg.contains("does not exist")
                || msg.contains("decommissioned")
                || msg.contains("not found");
    }

    private static String extractTextFromPdf(
            byte[] pdfBytes) {

        try {

            String raw =
                    new String(
                            pdfBytes,
                            StandardCharsets.ISO_8859_1
                    );

            StringBuilder text =
                    new StringBuilder();

            int pos = 0;

            while (pos < raw.length()) {

                int bt =
                        raw.indexOf(
                                "BT",
                                pos
                        );

                if (bt < 0) {
                    break;
                }

                int et =
                        raw.indexOf(
                                "ET",
                                bt
                        );

                if (et < 0) {
                    break;
                }

                String block =
                        raw.substring(
                                bt,
                                et
                        );

                extractPdfStrings(
                        block,
                        text
                );

                pos = et + 2;
            }

            if (text.length() < 50) {

                text.setLength(0);

                StringBuilder run =
                        new StringBuilder();

                for (byte b : pdfBytes) {

                    int ch =
                            b & 0xFF;

                    if (ch >= 32
                            && ch <= 126) {

                        run.append(
                                (char) ch
                        );

                    } else {

                        if (run.length() >= 4) {

                            text.append(
                                    run
                            ).append(' ');
                        }

                        run.setLength(0);
                    }
                }

                if (run.length() >= 4) {
                    text.append(run);
                }
            }

            String result =
                    text.toString()
                            .replaceAll(
                                    "[ \\t]{2,}",
                                    " "
                            )
                            .replaceAll(
                                    "(\\r?\\n){3,}",
                                    "\n\n"
                            )
                            .trim();

            if (result.length() < 30) {
                return null;
            }

            if (result.length() > 15000) {

                result =
                        result.substring(
                                0,
                                15000
                        )
                                + "\n...[truncated]";
            }

            return result;

        } catch (Exception e) {

            System.err.println(
                    "PDF extract error: "
                            + e.getMessage()
            );

            return null;
        }
    }

    private static void extractPdfStrings(
            String block,
            StringBuilder out) {

        int i = 0;

        while (i < block.length()) {

            char c =
                    block.charAt(i);

            if (c == '(') {

                StringBuilder s =
                        new StringBuilder();

                i++;

                int depth = 1;

                while (
                        i < block.length()
                                && depth > 0
                ) {

                    char ch =
                            block.charAt(i);

                    if (ch == '\\'
                            && i + 1
                            < block.length()) {

                        s.append(
                                block.charAt(
                                        i + 1
                                )
                        );

                        i += 2;

                        continue;
                    }

                    if (ch == '(') {

                        depth++;

                    } else if (ch == ')') {

                        depth--;

                        if (depth == 0) {

                            i++;

                            break;
                        }
                    }

                    if (depth > 0) {
                        s.append(ch);
                    }

                    i++;
                }

                if (s.length() > 0) {

                    out.append(
                            s
                    ).append(' ');
                }

            } else if (c == '[') {

                i++;

                while (
                        i < block.length()
                                && block.charAt(i)
                                != ']'
                ) {

                    if (block.charAt(i)
                            == '(') {

                        StringBuilder s =
                                new StringBuilder();

                        i++;

                        while (
                                i < block.length()
                                        && block.charAt(i)
                                        != ')'
                        ) {

                            if (
                                    block.charAt(i)
                                            == '\\'
                                            && i + 1
                                            < block.length()
                            ) {

                                s.append(
                                        block.charAt(
                                                i + 1
                                        )
                                );

                                i += 2;

                            } else {

                                s.append(
                                        block.charAt(i)
                                );

                                i++;
                            }
                        }

                        out.append(s);

                        i++;

                    } else {

                        i++;
                    }
                }

                out.append(' ');

            } else {

                i++;
            }
        }
    }

    private static ReportAnalysis parseAIResponse(
            String aiResponse,
            String fileName) {

        ReportAnalysis analysis =
                new ReportAnalysis();

        analysis.fileName =
                fileName;

        try {

            String cleaned =
                    aiResponse.trim();

            if (cleaned.startsWith(
                    "```json"
            )) {

                cleaned =
                        cleaned.substring(7);
            }

            if (cleaned.startsWith(
                    "```"
            )) {

                cleaned =
                        cleaned.substring(3);
            }

            if (cleaned.endsWith(
                    "```"
            )) {

                cleaned =
                        cleaned.substring(
                                0,
                                cleaned.length() - 3
                        );
            }

            cleaned =
                    cleaned.trim();

            int firstBrace =
                    cleaned.indexOf('{');

            int lastBrace =
                    cleaned.lastIndexOf('}');

            if (firstBrace >= 0
                    && lastBrace > firstBrace) {

                cleaned =
                        cleaned.substring(
                                firstBrace,
                                lastBrace + 1
                        );
            }

            JSONObject json =
                    new JSONObject(cleaned);

            analysis.reportType =
                    json.optString(
                            "reportType",
                            "Medical Report"
                    );

            analysis.reportDate =
                    json.optString(
                            "reportDate",
                            "Unknown"
                    );

            analysis.summary =
                    json.optString(
                            "summary",
                            "Report analyzed"
                    );

            analysis.flaggedCount =
                    json.optInt(
                            "flaggedCount",
                            0
                    );

            // --------------------------------------------------------
            // ABNORMAL VALUES
            // --------------------------------------------------------

            if (json.has(
                    "abnormalValues"
            )) {

                JSONArray arr =
                        json.getJSONArray(
                                "abnormalValues"
                        );

                for (int i = 0;
                     i < arr.length();
                     i++) {

                    JSONObject val =
                            arr.getJSONObject(i);

                    analysis.abnormalValues.add(
                            new AbnormalValue(
                                    val.optString(
                                            "parameterName",
                                            "Unknown"
                                    ),

                                    val.optString(
                                            "referenceRange",
                                            "N/A"
                                    ),

                                    val.optString(
                                            "actualValue",
                                            "N/A"
                                    ),

                                    val.optBoolean(
                                            "isAbnormal",
                                            true
                                    ),

                                    val.optString(
                                            "direction",
                                            ""
                                    )
                            )
                    );
                }
            }

            // --------------------------------------------------------
            // NORMAL VALUES
            // --------------------------------------------------------

            if (json.has(
                    "normalValues"
            )) {

                JSONArray arr =
                        json.getJSONArray(
                                "normalValues"
                        );

                for (int i = 0;
                     i < arr.length();
                     i++) {

                    JSONObject val =
                            arr.getJSONObject(i);

                    analysis.normalValues.add(
                            new NormalValue(
                                    val.optString(
                                            "parameterName",
                                            "Unknown"
                                    ),

                                    val.optString(
                                            "referenceRange",
                                            "N/A"
                                    ),

                                    val.optString(
                                            "actualValue",
                                            "N/A"
                                    )
                            )
                    );
                }
            }

            // --------------------------------------------------------
            // MEDICAL TERMS
            // --------------------------------------------------------

            if (json.has(
                    "medicalTerms"
            )) {

                JSONArray arr =
                        json.getJSONArray(
                                "medicalTerms"
                        );

                for (int i = 0;
                     i < arr.length();
                     i++) {

                    JSONObject term =
                            arr.getJSONObject(i);

                    analysis.medicalTerms.add(
                            new MedicalTerm(
                                    term.optString(
                                            "term",
                                            ""
                                    ),

                                    term.optString(
                                            "explanation",
                                            ""
                                    )
                            )
                    );
                }
            }

            // --------------------------------------------------------
            // HEALTH INSIGHTS
            // --------------------------------------------------------

            if (json.has(
                    "healthInsights"
            )) {

                JSONArray arr =
                        json.getJSONArray(
                                "healthInsights"
                        );

                for (int i = 0;
                     i < arr.length();
                     i++) {

                    JSONObject insight =
                            arr.getJSONObject(i);

                    analysis.healthInsights.add(
                            new HealthInsight(
                                    insight.optString(
                                            "title",
                                            ""
                                    ),

                                    insight.optString(
                                            "description",
                                            ""
                                    ),

                                    insight.optString(
                                            "priority",
                                            "Medium Priority"
                                    ),

                                    insight.optString(
                                            "emoji",
                                            "💡"
                                    )
                            )
                    );
                }
            }

            if (analysis.flaggedCount == 0
                    && !analysis.abnormalValues.isEmpty()) {

                analysis.flaggedCount =
                        analysis.abnormalValues.size();
            }

        } catch (Exception e) {

            e.printStackTrace();

            System.err.println(
                    "⚠ Parsing failed."
            );

            System.err.println(
                    "Raw AI response:"
            );

            System.err.println(
                    aiResponse
            );

            analysis.summary =
                    "Report uploaded but AI response "
                            + "parsing encountered issues.";

            analysis.flaggedCount = 0;
        }

        return analysis;
    }

    private static String detectMimeType(
            String fileName) {

        String lower =
                fileName.toLowerCase();

        if (lower.endsWith(".pdf")) {

            return "application/pdf";
        }

        if (lower.endsWith(".jpg")
                || lower.endsWith(".jpeg")) {

            return "image/jpeg";
        }

        if (lower.endsWith(".png")) {

            return "image/png";
        }

        if (lower.endsWith(".webp")) {

            return "image/webp";
        }

        if (lower.endsWith(".heic")) {

            return "image/heic";
        }

        return "application/octet-stream";
    }

    private static void removeDuplicateTerms() {

        Set<String> seen =
                new HashSet<>();

        allMedicalTerms.removeIf(
                term ->
                        !seen.add(
                                term.term
                                        .toLowerCase()
                        )
        );
    }

    public static void clearAllData() {

        storedReports.clear();

        allAbnormalValues.clear();

        allMedicalTerms.clear();

        allHealthInsights.clear();
    }

    public static String validateFile(
            File file) {

        if (file == null) {

            return "No file selected.";
        }

        String name =
                file.getName()
                        .toLowerCase();

        boolean validType =
                name.endsWith(".pdf")
                        || name.endsWith(".jpg")
                        || name.endsWith(".jpeg")
                        || name.endsWith(".png")
                        || name.endsWith(".webp");

        if (!validType) {

            return "Invalid file type. "
                    + "Please upload PDF, JPG, JPEG, PNG, or WEBP.";
        }

        long maxSize =
                20L * 1024L * 1024L;

        if (file.length() > maxSize) {

            return "File too large. "
                    + "Maximum size is 20MB.";
        }

        if (file.length() == 0) {

            return "File is empty.";
        }

        return null;
    }
}

