
package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import com.core2web.view.patient.DietSharedState;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import javafx.scene.Node;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class FoodScannerAIService {
    private static final String API_KEY =
            AppConfig.get("GROQ_API_KEY");

    private static final String API_URL =
            "https://api.groq.com/openai/v1/chat/completions";

    /*
     * Fast vision model with JSON support.
     */
    private static final String MODEL =
            "qwen/qwen3.6-27b";

    private final OkHttpClient client =
            new OkHttpClient.Builder()
                    .connectTimeout(
                            30,
                            TimeUnit.SECONDS
                    )
                    .readTimeout(
                            90,
                            TimeUnit.SECONDS
                    )
                    .writeTimeout(
                            30,
                            TimeUnit.SECONDS
                    )
                    .build();

    private final Gson gson = new Gson();

    public static class ScanResult {

        public String foodName = "";

        public String category = "";

        public int calories = 0;

        public double protein = 0;

        public double carbs = 0;

        public double fat = 0;

        public double fibre = 0;

        public double sugar = 0;

        public double iron = 0;

        public double calcium = 0;

        public String glycemicIndex = "";

        public List<String> keyIngredients =
                new ArrayList<>();

        public String verdict = "";

        public String verdictColor = "";

        public String reasonForUser = "";

        public List<String> healthImpact =
                new ArrayList<>();

        public List<String> betterAlternatives =
                new ArrayList<>();

        public String portionAdvice = "";

        public String error = null;
    }

    public CompletableFuture<ScanResult> analyzeAsync(
            byte[] imageBytes,
            DietSharedState state) {

        return CompletableFuture.supplyAsync(
                () -> analyze(imageBytes, state)
        );
    }

    private ScanResult analyze(
            byte[] imageBytes,
            DietSharedState state) {

        ScanResult result =
                new ScanResult();

        try {

            // ----------------------------------------------------
            // API KEY CHECK
            // ----------------------------------------------------

            if (API_KEY == null ||
                    API_KEY.isBlank() ||
                    API_KEY.equals(
                            "PASTE_YOUR_NEW_GROQ_API_KEY_HERE")) {

                result.error =
                        "Groq API key is missing.";

                System.err.println(
                        result.error
                );

                return result;
            }

            // ----------------------------------------------------
            // IMAGE CHECK
            // ----------------------------------------------------

            if (imageBytes == null ||
                    imageBytes.length == 0) {

                result.error =
                        "Image data is empty.";

                return result;
            }

            // ----------------------------------------------------
            // COMPRESS IMAGE
            // ----------------------------------------------------

            byte[] compressedBytes =
                    compressAndResizeImage(
                            imageBytes
                    );

            String base64 =
                    Base64.getEncoder()
                            .encodeToString(
                                    compressedBytes
                            );

            String dataUri =
                    "data:image/jpeg;base64,"
                            + base64;

            // ----------------------------------------------------
            // PROMPTS
            // ----------------------------------------------------

            String systemPrompt =
                    buildSystemPrompt(state);

            String userPrompt =
                    buildUserPrompt(state);

            // ----------------------------------------------------
            // REQUEST BODY
            // ----------------------------------------------------

            JsonObject body =
                    buildRequestBody(
                            systemPrompt,
                            userPrompt,
                            dataUri
                    );

            System.out.println();
            System.out.println(
                    "========== FOOD SCANNER AI =========="
            );

            System.out.println(
                    "Model: " + MODEL
            );

            System.out.println(
                    "Image bytes: "
                            + compressedBytes.length
            );

            System.out.println(
                    "Prompt length: "
                            + userPrompt.length()
            );

            System.out.println(
                    "====================================="
            );

            // ----------------------------------------------------
            // HTTP REQUEST
            // ----------------------------------------------------

            RequestBody requestBody =
                    RequestBody.create(
                            body.toString(),
                            MediaType.parse(
                                    "application/json"
                            )
                    );

            Request request =
                    new Request.Builder()
                            .url(API_URL)

                            .header(
                                    "Authorization",
                                    "Bearer " + API_KEY
                            )

                            .header(
                                    "Content-Type",
                                    "application/json"
                            )

                            .post(requestBody)
                            .build();

            System.out.println(
                    "Calling Groq Vision..."
            );

            // ----------------------------------------------------
            // CALL GROQ
            // ----------------------------------------------------

            try (Response response =
                         client.newCall(request)
                                 .execute()) {

                String rawBody =
                        response.body() != null
                                ? response.body().string()
                                : "";

                System.out.println(
                        "Groq Status: "
                                + response.code()
                );

                // ------------------------------------------------
                // API ERROR
                // ------------------------------------------------

                if (!response.isSuccessful()) {

                    System.err.println(
                            "Groq Vision API Error:"
                    );

                    System.err.println(
                            rawBody
                    );

                    result.error =
                            "Groq API error: "
                                    + response.code()
                                    + " "
                                    + response.message();

                    return result;
                }

                // ------------------------------------------------
                // PARSE GROQ RESPONSE
                // ------------------------------------------------

                JsonObject root;

                try {

                    root =
                            JsonParser
                                    .parseString(rawBody)
                                    .getAsJsonObject();

                } catch (Exception e) {

                    System.err.println(
                            "Invalid Groq response:"
                    );

                    System.err.println(
                            rawBody
                    );

                    result.error =
                            "Invalid Groq API response.";

                    return result;
                }

                // ------------------------------------------------
                // CHOICES
                // ------------------------------------------------

                JsonArray choices =
                        root.getAsJsonArray(
                                "choices"
                        );

                if (choices == null ||
                        choices.size() == 0) {

                    result.error =
                            "Groq returned no choices.";

                    return result;
                }

                JsonObject choice =
                        choices
                                .get(0)
                                .getAsJsonObject();

                JsonObject message =
                        choice.getAsJsonObject(
                                "message"
                        );

                if (message == null) {

                    result.error =
                            "Groq response has no message.";

                    return result;
                }

                // ------------------------------------------------
                // CONTENT
                // ------------------------------------------------

                JsonElement contentElement =
                        message.get("content");

                if (contentElement == null ||
                        contentElement.isJsonNull()) {

                    result.error =
                            "Groq returned empty content.";

                    return result;
                }

                String content =
                        contentElement.getAsString();

                System.out.println(
                        "Groq content received. length="
                                + content.length()
                );

                System.out.println(
                        "========== RAW AI RESPONSE =========="
                );

                System.out.println(
                        content
                );

                System.out.println(
                        "====================================="
                );

                // ------------------------------------------------
                // PARSE AI RESPONSE
                // ------------------------------------------------

                return parseAIResponse(
                        content
                );
            }

        } catch (Exception ex) {

            ex.printStackTrace();

            result.error =
                    "Analysis failed: "
                            + ex.getMessage();

            return result;
        }
    }

    private byte[] compressAndResizeImage(
            byte[] originalBytes) {

        try {

            ByteArrayInputStream input =
                    new ByteArrayInputStream(
                            originalBytes
                    );

            BufferedImage img =
                    ImageIO.read(input);

            if (img == null) {

                return originalBytes;
            }

            int maxDim = 800;

            int width =
                    img.getWidth();

            int height =
                    img.getHeight();

            BufferedImage resized;

            // ----------------------------------------------------
            // IMAGE ALREADY SMALL
            // ----------------------------------------------------

            if (width <= maxDim &&
                    height <= maxDim) {

                resized =
                        new BufferedImage(
                                width,
                                height,
                                BufferedImage.TYPE_INT_RGB
                        );

                Graphics2D g =
                        resized.createGraphics();

                g.drawImage(
                        img,
                        0,
                        0,
                        null
                );

                g.dispose();

            } else {

                // ------------------------------------------------
                // RESIZE
                // ------------------------------------------------

                double scale =
                        Math.min(
                                (double) maxDim / width,
                                (double) maxDim / height
                        );

                int newW =
                        Math.max(
                                1,
                                (int) (width * scale)
                        );

                int newH =
                        Math.max(
                                1,
                                (int) (height * scale)
                        );

                resized =
                        new BufferedImage(
                                newW,
                                newH,
                                BufferedImage.TYPE_INT_RGB
                        );

                Graphics2D g =
                        resized.createGraphics();

                g.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR
                );

                g.setRenderingHint(
                        RenderingHints.KEY_RENDERING,
                        RenderingHints.VALUE_RENDER_SPEED
                );

                g.drawImage(
                        img,
                        0,
                        0,
                        newW,
                        newH,
                        null
                );

                g.dispose();
            }

            // ----------------------------------------------------
            // JPEG
            // ----------------------------------------------------

            ByteArrayOutputStream output =
                    new ByteArrayOutputStream();

            ImageIO.write(
                    resized,
                    "jpg",
                    output
            );

            return output.toByteArray();

        } catch (Exception e) {

            System.err.println(
                    "Image compression failed: "
                            + e.getMessage()
            );

            return originalBytes;
        }
    }

    private String buildSystemPrompt(
            DietSharedState state) {

        return

                "You are a clinical nutrition analysis AI "
                + "specialising in women's health, PCOS, PCOD, "
                + "thyroid health, anemia and hormone balance. "

                + "Analyze the food image carefully. "

                + "IMPORTANT: "
                + "Return ONLY one valid JSON object. "
                + "Do not use Markdown. "
                + "Do not use ```json. "
                + "Do not write any text outside JSON. "

                + "All numeric values must be JSON numbers. "

                + "Nutrition values should estimate the visible "
                + "portion in the image. "

                + "If the image does not contain food, return "
                + "foodName as 'Not a food item' and verdict "
                + "as 'AVOID'.";
    }

    private String buildUserPrompt(
            DietSharedState state) {

        StringBuilder profile =
                new StringBuilder();

        profile.append(
                "USER HEALTH PROFILE:\n"
        );

        profile.append(
                "- Conditions: PCOS / Hormonal Imbalance\n"
        );

        profile.append(
                "- Diet type: Vegetarian\n"
        );

        profile.append(
                "- Allergies: None\n"
        );

        profile.append(
                "- Goal: Balance hormones and maintain healthy weight\n"
        );

        return profile.toString()

                + "\n"

                + "TASK:\n"

                + "Analyze the food in the attached image. "
                + "Identify the dish, estimate nutrition for "
                + "the visible portion and judge whether it is "
                + "suitable for this user's health profile.\n\n"

                + "RETURN ONLY THIS JSON STRUCTURE:\n"

                + "{\n"
                + "  \"foodName\": \"string\",\n"
                + "  \"category\": \"veg | non-veg | mixed\",\n"
                + "  \"calories\": 0,\n"
                + "  \"protein\": 0,\n"
                + "  \"carbs\": 0,\n"
                + "  \"fat\": 0,\n"
                + "  \"fibre\": 0,\n"
                + "  \"sugar\": 0,\n"
                + "  \"iron\": 0,\n"
                + "  \"calcium\": 0,\n"
                + "  \"glycemicIndex\": \"Low | Medium | High\",\n"
                + "  \"keyIngredients\": [],\n"
                + "  \"verdict\": \"GOOD | MODERATE | AVOID\",\n"
                + "  \"verdictColor\": \"green | orange | red\",\n"
                + "  \"reasonForUser\": \"string\",\n"
                + "  \"healthImpact\": [],\n"
                + "  \"betterAlternatives\": [],\n"
                + "  \"portionAdvice\": \"string\"\n"
                + "}\n\n"

                + "STRICT RULES:\n"
                + "1. Return ONLY valid JSON.\n"
                + "2. Do not return Markdown.\n"
                + "3. Do not return ```json fences.\n"
                + "4. Do not write text before or after JSON.\n"
                + "5. Numeric values must be plain numbers.\n"
                + "6. Estimate nutrition for the visible portion.\n"
                + "7. Consider PCOS and hormonal health.\n"
                + "8. Deep-fried and highly refined foods should "
                + "normally be MODERATE or AVOID for PCOS.";
    }

    private JsonObject buildRequestBody(
            String systemPrompt,
            String userPrompt,
            String imageDataUri) {

        JsonObject root =
                new JsonObject();

        // --------------------------------------------------------
        // MODEL
        // --------------------------------------------------------

        root.addProperty(
                "model",
                MODEL
        );

        // --------------------------------------------------------
        // TEMPERATURE
        // --------------------------------------------------------

        root.addProperty(
                "temperature",
                0.2
        );

        // --------------------------------------------------------
        // OUTPUT TOKEN LIMIT
        // --------------------------------------------------------

        root.addProperty(
                "max_completion_tokens",
                1200
        );

        // --------------------------------------------------------
        // NO EXTRA REASONING
        // --------------------------------------------------------

        root.addProperty(
                "reasoning_effort",
                "none"
        );

        // --------------------------------------------------------
        // JSON OBJECT MODE
        // --------------------------------------------------------

        JsonObject responseFormat =
                new JsonObject();

        responseFormat.addProperty(
                "type",
                "json_object"
        );

        root.add(
                "response_format",
                responseFormat
        );

        // --------------------------------------------------------
        // MESSAGES
        // --------------------------------------------------------

        JsonArray messages =
                new JsonArray();

        // --------------------------------------------------------
        // SYSTEM MESSAGE
        // --------------------------------------------------------

        JsonObject systemMessage =
                new JsonObject();

        systemMessage.addProperty(
                "role",
                "system"
        );

        systemMessage.addProperty(
                "content",
                systemPrompt
        );

        messages.add(
                systemMessage
        );

        // --------------------------------------------------------
        // USER MESSAGE
        // --------------------------------------------------------

        JsonObject userMessage =
                new JsonObject();

        userMessage.addProperty(
                "role",
                "user"
        );

        JsonArray content =
                new JsonArray();

        // --------------------------------------------------------
        // TEXT
        // --------------------------------------------------------

        JsonObject textPart =
                new JsonObject();

        textPart.addProperty(
                "type",
                "text"
        );

        textPart.addProperty(
                "text",
                userPrompt
        );

        content.add(
                textPart
        );

        // --------------------------------------------------------
        // IMAGE
        // --------------------------------------------------------

        JsonObject imagePart =
                new JsonObject();

        imagePart.addProperty(
                "type",
                "image_url"
        );

        JsonObject imageUrl =
                new JsonObject();

        imageUrl.addProperty(
                "url",
                imageDataUri
        );

        imagePart.add(
                "image_url",
                imageUrl
        );

        content.add(
                imagePart
        );

        userMessage.add(
                "content",
                content
        );

        messages.add(
                userMessage
        );

        root.add(
                "messages",
                messages
        );

        return root;
    }

    private ScanResult parseAIResponse(
            String content) {

        ScanResult result =
                new ScanResult();

        try {

            if (content == null ||
                    content.isBlank()) {

                result.error =
                        "AI returned empty response.";

                return result;
            }

            // ----------------------------------------------------
            // CLEAN JSON
            // ----------------------------------------------------

            String clean =
                    cleanJsonResponse(
                            content
                    );

            System.out.println(
                    "========== CLEAN JSON ==============="
            );

            System.out.println(
                    clean
            );

            System.out.println(
                    "====================================="
            );

            // ----------------------------------------------------
            // FIRST PARSE ATTEMPT
            // ----------------------------------------------------

            JsonElement parsed;

            try {

                parsed =
                        JsonParser.parseString(
                                clean
                        );

            } catch (JsonSyntaxException firstError) {

                // ----------------------------------------------
                // FALLBACK EXTRACTION
                // ----------------------------------------------

                String extracted =
                        extractJsonObject(
                                clean
                        );

                if (extracted == null) {

                    throw new IllegalArgumentException(
                            "Could not extract valid JSON "
                                    + "object from AI response.",
                            firstError
                    );
                }

                parsed =
                        JsonParser.parseString(
                                extracted
                        );
            }

            // ----------------------------------------------------
            // ENSURE OBJECT
            // ----------------------------------------------------

            if (!parsed.isJsonObject()) {

                throw new IllegalArgumentException(
                        "AI response is not a JSON object."
                );
            }

            JsonObject o =
                    parsed.getAsJsonObject();

            // ----------------------------------------------------
            // READ FIELDS
            // ----------------------------------------------------

            result.foodName =
                    getStr(
                            o,
                            "foodName"
                    );

            result.category =
                    getStr(
                            o,
                            "category"
                    );

            result.calories =
                    getInt(
                            o,
                            "calories"
                    );

            result.protein =
                    getDouble(
                            o,
                            "protein"
                    );

            result.carbs =
                    getDouble(
                            o,
                            "carbs"
                    );

            result.fat =
                    getDouble(
                            o,
                            "fat"
                    );

            result.fibre =
                    getDouble(
                            o,
                            "fibre"
                    );

            result.sugar =
                    getDouble(
                            o,
                            "sugar"
                    );

            result.iron =
                    getDouble(
                            o,
                            "iron"
                    );

            result.calcium =
                    getDouble(
                            o,
                            "calcium"
                    );

            result.glycemicIndex =
                    getStr(
                            o,
                            "glycemicIndex"
                    );

            result.verdict =
                    getStr(
                            o,
                            "verdict"
                    );

            result.verdictColor =
                    getStr(
                            o,
                            "verdictColor"
                    );

            result.reasonForUser =
                    getStr(
                            o,
                            "reasonForUser"
                    );

            result.portionAdvice =
                    getStr(
                            o,
                            "portionAdvice"
                    );

            result.keyIngredients =
                    getStrList(
                            o,
                            "keyIngredients"
                    );

            result.healthImpact =
                    getStrList(
                            o,
                            "healthImpact"
                    );

            result.betterAlternatives =
                    getStrList(
                            o,
                            "betterAlternatives"
                    );

            // ----------------------------------------------------
            // SUCCESS
            // ----------------------------------------------------

            result.error = null;

            System.out.println(
                    "====================================="
            );

            System.out.println(
                    "AI JSON parsed successfully!"
            );

            System.out.println(
                    "Food: "
                            + result.foodName
            );

            System.out.println(
                    "Category: "
                            + result.category
            );

            System.out.println(
                    "Calories: "
                            + result.calories
            );

            System.out.println(
                    "Verdict: "
                            + result.verdict
            );

            System.out.println(
                    "====================================="
            );

            return result;

        } catch (Exception e) {

            e.printStackTrace();

            System.err.println(
                    "AI JSON parsing failed."
            );

            System.err.println(
                    "Original AI content:"
            );

            System.err.println(
                    content
            );

            result.error =
                    "Failed to parse AI response: "
                            + e.getMessage();

            return result;
        }
    }

    private String cleanJsonResponse(
            String content) {

        String clean =
                content.trim();

        // --------------------------------------------------------
        // Remove ```json
        // --------------------------------------------------------

        clean =
                clean.replaceFirst(
                        "^```\\s*json\\s*",
                        ""
                );

        // --------------------------------------------------------
        // Remove ```JSON
        // --------------------------------------------------------

        clean =
                clean.replaceFirst(
                        "^```\\s*JSON\\s*",
                        ""
                );

        // --------------------------------------------------------
        // Remove plain ```
        // --------------------------------------------------------

        clean =
                clean.replaceFirst(
                        "^```\\s*",
                        ""
                );

        // --------------------------------------------------------
        // Remove closing ```
        // --------------------------------------------------------

        clean =
                clean.replaceFirst(
                        "\\s*```\\s*$",
                        ""
                );

        clean =
                clean.trim();

        // --------------------------------------------------------
        // --------------------------------------------------------

        int start =
                clean.indexOf('{');

        int end =
                clean.lastIndexOf('}');

        if (start >= 0 &&
                end > start) {

            if (start > 0 ||
                    end < clean.length() - 1) {

                clean =
                        clean.substring(
                                start,
                                end + 1
                        );
            }
        }

        return clean.trim();
    }

    private String extractJsonObject(
            String text) {

        if (text == null ||
                text.isBlank()) {

            return null;
        }

        int start =
                text.indexOf('{');

        if (start == -1) {

            return null;
        }

        int depth = 0;

        boolean insideString = false;

        boolean escaped = false;

        for (int i = start;
             i < text.length();
             i++) {

            char c =
                    text.charAt(i);

            // ----------------------------------------------------
            // Escaped character
            // ----------------------------------------------------

            if (escaped) {

                escaped = false;

                continue;
            }

            if (c == '\\' &&
                    insideString) {

                escaped = true;

                continue;
            }

            if (c == '"') {

                insideString =
                        !insideString;

                continue;
            }

            if (insideString) {

                continue;
            }

            // ----------------------------------------------------
            // Object depth
            // ----------------------------------------------------

            if (c == '{') {

                depth++;

            } else if (c == '}') {

                depth--;

                if (depth == 0) {

                    return text.substring(
                            start,
                            i + 1
                    );
                }
            }
        }

        return null;
    }

    private String getStr(
            JsonObject object,
            String key) {

        try {

            if (!object.has(key) ||
                    object.get(key).isJsonNull()) {

                return "";
            }

            return object
                    .get(key)
                    .getAsString();

        } catch (Exception e) {

            return "";
        }
    }

    private int getInt(
            JsonObject object,
            String key) {

        try {

            if (!object.has(key) ||
                    object.get(key).isJsonNull()) {

                return 0;
            }

            return object
                    .get(key)
                    .getAsInt();

        } catch (Exception e) {

            return 0;
        }
    }

    private double getDouble(
            JsonObject object,
            String key) {

        try {

            if (!object.has(key) ||
                    object.get(key).isJsonNull()) {

                return 0.0;
            }

            return object
                    .get(key)
                    .getAsDouble();

        } catch (Exception e) {

            return 0.0;
        }
    }

    private List<String> getStrList(
            JsonObject object,
            String key) {

        List<String> list =
                new ArrayList<>();

        try {

            if (!object.has(key) ||
                    object.get(key).isJsonNull()) {

                return list;
            }

            JsonElement element =
                    object.get(key);

            if (!element.isJsonArray()) {

                return list;
            }

            JsonArray array =
                    element.getAsJsonArray();

            for (JsonElement item : array) {

                if (!item.isJsonNull()) {

                    list.add(
                            item.getAsString()
                    );
                }
            }

        } catch (Exception e) {

            System.err.println(
                    "Failed to parse list field "
                            + key
                            + ": "
                            + e.getMessage()
            );
        }

        return list;
    }

    public Node getContent() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getContent'");
    }
}

