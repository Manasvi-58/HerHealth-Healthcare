
package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
public class whrCalculatorAI {

    /*
     *
     * Windows Environment Variable:
     *
     * GROQ_API_KEY=your_new_groq_api_key
     *
     */

private static final String GROQ_API_KEY =
        AppConfig.get("GROQ_API_KEY");

private static final String API_URL =
        "https://api.groq.com/openai/v1/chat/completions";

    private static final String[] WORKING_MODELS = {

         //   "llama-3.3-70b-versatile",

            "openai/gpt-oss-20b"
    };

    /*
     * IMPORTANT:
     *
     *      WHR
     *      Category
     *
     *
     */

//             double whr,

//                     "❌ GROQ_API_KEY environment variable not found."

        // Try available models

//                         "✅ AI WHR Tips generated using model: "
//                                 + model

//                 "❌ AI failed. Showing fallback WHR tips."

public String[] getWHRTips(double whr, String category) {

    if (GROQ_API_KEY == null || GROQ_API_KEY.isBlank()) {
        return getFallbackTips(category);
    }

    for (String model : WORKING_MODELS) {

        String[] tips = callGroqAPI(model, whr, category);

        if (tips != null && tips.length == 3) {
            return tips;
        }
    }

    return getFallbackTips(category);
}

    private String[] callGroqAPI(
            String modelName,
            double whr,
            String category) {

        try {

            HttpClient client =
                    HttpClient.newBuilder()
                            .connectTimeout(
                                    Duration.ofSeconds(15)
                            )
                            .build();

            /*
             * ONLY WHR + CATEGORY are given to AI.
             *
             * Waist and Hip values are NOT included.
             */

            String userPrompt = String.format(

                    "You are a health and wellness assistant.\n\n"

                    + "The user has calculated the following "
                    + "Waist-to-Hip Ratio (WHR):\n\n"

                    + "WHR: %.2f\n"
                    + "WHR Category: %s\n\n"

                    + "Based ONLY on this WHR result and category, "
                    + "provide exactly 3 practical lifestyle recommendations.\n\n"

                    + "Your recommendations should explain:\n"

                    + "1. Whether the person should maintain the "
                    + "current WHR or work on improving it.\n"

                    + "2. What lifestyle changes can help improve "
                    + "the WHR if the category is high.\n"

                    + "3. What diet and physical activity habits "
                    + "can help maintain or improve the WHR.\n\n"

                    + "STRICT RULES:\n"

                    + "- Do NOT mention waist circumference.\n"
                    + "- Do NOT mention hip circumference.\n"
                    + "- Do NOT display any measurement values.\n"
                    + "- Do NOT calculate WHR.\n"
                    + "- Do NOT mention BMI.\n"
                    + "- Do NOT diagnose any disease.\n"
                    + "- Do NOT recommend reducing a specific body part.\n"
                    + "- Do NOT give dangerous or extreme dieting advice.\n"
                    + "- If the category is healthy/normal/low, "
                    + "focus on maintaining the healthy result.\n"
                    + "- If the category is high, focus on gradual "
                    + "overall lifestyle improvement.\n"
                    + "- Recommendations should be practical and simple.\n"
                    + "- Give exactly 3 recommendations.\n"
                    + "- Each recommendation must be one or two short sentences.\n"
                    + "- Output ONLY the recommendations.\n"
                    + "- One recommendation per line.\n"
                    + "- Do not use numbering.\n"
                    + "- Do not use markdown.",

                    whr,
                    category
            );

            String escapedPrompt =
                    escapeJson(userPrompt);

            String systemPrompt =
                    "You are a concise health and wellness assistant. "
                    + "Use only the WHR result and category provided by "
                    + "the user. "
                    + "Return exactly 3 practical recommendations, "
                    + "one per line. "
                    + "Do not provide explanations or markdown.";

            String jsonPayload =

                    "{"

                    + "\"model\":\""
                    + modelName
                    + "\","

                    + "\"messages\":["

                    + "{"
                    + "\"role\":\"system\","
                    + "\"content\":\""
                    + escapeJson(systemPrompt)
                    + "\""
                    + "},"

                    + "{"
                    + "\"role\":\"user\","
                    + "\"content\":\""
                    + escapedPrompt
                    + "\""
                    + "}"

                    + "],"

                    + "\"temperature\":0.2,"

                    + "\"max_tokens\":300"

                    + "}";

            HttpRequest request =
                    HttpRequest.newBuilder()

                            .uri(
                                    URI.create(API_URL)
                            )

                            .header(
                                    "Authorization",
                                    "Bearer "
                                            + GROQ_API_KEY
                            )

                            .header(
                                    "Content-Type",
                                    "application/json"
                            )

                            .timeout(
                                    Duration.ofSeconds(30)
                            )

                            .POST(
                                    HttpRequest.BodyPublishers
                                            .ofString(
                                                    jsonPayload
                                            )
                            )

                            .build();

            HttpResponse<String> response =
                    client.send(
                            request,
                            HttpResponse.BodyHandlers
                                    .ofString()
                    );

            System.out.println(
                    "\n📡 WHR AI Model: "
                            + modelName
                            + " | Status: "
                            + response.statusCode()
            );

            if (response.statusCode() == 200) {

                String rawContent =
                        extractContentFromJSON(
                                response.body()
                        );

                System.out.println(
                        "================================================="
                );

                System.out.println(
                        "          🤖 RAW WHR AI RESPONSE"
                );

                System.out.println(
                        "================================================="
                );

                System.out.println(
                        rawContent
                );

                System.out.println(
                        "================================================="
                );

                return filterAndParseTips(
                        rawContent
                );
            }

            else {

                System.err.println(
                        "❌ Groq API Error: "
                                + response.statusCode()
                );

                System.err.println(
                        response.body()
                );
            }

        } catch (Exception e) {

            System.err.println(
                    "❌ Exception while calling "
                            + modelName
                            + ": "
                            + e.getMessage()
            );
        }

        return null;
    }

    private String escapeJson(
            String text) {

        if (text == null) {

            return "";
        }

        return text

                .replace(
                        "\\",
                        "\\\\"
                )

                .replace(
                        "\"",
                        "\\\""
                )

                .replace(
                        "\n",
                        "\\n"
                )

                .replace(
                        "\r",
                        "\\r"
                )

                .replace(
                        "\t",
                        "\\t"
                );
    }

    private String extractContentFromJSON(
            String json) {

        try {

            String marker =
                    "\"content\":\"";

            int startIndex =
                    json.indexOf(marker);

            if (startIndex == -1) {

                System.err.println(
                        "❌ AI content not found in JSON."
                );

                return "";
            }

            startIndex += marker.length();

            StringBuilder result =
                    new StringBuilder();

            boolean escaped = false;

            for (
                    int i = startIndex;
                    i < json.length();
                    i++
            ) {

                char c =
                        json.charAt(i);

                // --------------------------------------------
                // ESCAPED CHARACTER
                // --------------------------------------------

                if (escaped) {

                    switch (c) {

                        case 'n':

                            result.append(
                                    '\n'
                            );

                            break;

                        case 'r':

                            result.append(
                                    '\r'
                            );

                            break;

                        case 't':

                            result.append(
                                    '\t'
                            );

                            break;

                        case '"':

                            result.append(
                                    '"'
                            );

                            break;

                        case '\\':

                            result.append(
                                    '\\'
                            );

                            break;

                        case '/':

                            result.append(
                                    '/'
                            );

                            break;

                        default:

                            result.append(
                                    c
                            );

                            break;
                    }

                    escaped = false;
                }

                // --------------------------------------------
                // NORMAL CHARACTER
                // --------------------------------------------

                else {

                    if (c == '\\') {

                        escaped = true;
                    }

                    else if (c == '"') {

                        break;
                    }

                    else {

                        result.append(
                                c
                        );
                    }
                }
            }

            return result.toString().trim();

        } catch (Exception e) {

            System.err.println(
                    "❌ JSON extraction error: "
                            + e.getMessage()
            );

            return "";
        }
    }

    private String[] filterAndParseTips(
            String rawContent) {

        if (
                rawContent == null ||
                rawContent.isBlank()
        ) {

            return null;
        }

        String cleanText =
                rawContent;

        cleanText =
                cleanText.replaceAll(
                        "(?s)<think>.*?</think>",
                        ""
                );

        cleanText =
                cleanText.replaceAll(
                        "(?s)<thinking>.*?</thinking>",
                        ""
                );

        cleanText =
                cleanText
                        .replace(
                                "*",
                                ""
                        )
                        .replace(
                                "`",
                                ""
                        )
                        .trim();

        String[] lines =
                cleanText.split(
                        "\\r?\\n"
                );

        List<String> validTips =
                new ArrayList<>();

        for (String line : lines) {

            String tip =
                    line.trim();

            // --------------------------------------------
            // Remove numbering
            // --------------------------------------------

            tip =
                    tip.replaceFirst(
                            "^\\s*(?:\\d+\\.|\\d+\\)|[-•])\\s*",
                            ""
                    );

            // --------------------------------------------
            // Remove "Tip 1:"
            // --------------------------------------------

            tip =
                    tip.replaceFirst(
                            "(?i)^tip\\s*\\d*\\s*[:.-]?\\s*",
                            ""
                    );

            tip =
                    tip.trim();

            // --------------------------------------------
            // Ignore very short lines
            // --------------------------------------------

            if (tip.length() < 20) {

                continue;
            }

            String lower =
                    tip.toLowerCase();

            if (
                    lower.startsWith(
                            "here are"
                    )
            ) {

                continue;
            }

            if (
                    lower.startsWith(
                            "here is"
                    )
            ) {

                continue;
            }

            if (
                    lower.startsWith(
                            "sure"
                    )
            ) {

                continue;
            }

            if (
                    lower.contains(
                            "as an ai"
                    )
            ) {

                continue;
            }

            if (
                    lower.contains(
                            "thinking process"
                    )
            ) {

                continue;
            }

            if (
                    lower.contains(
                            "waist circumference"
                    )
            ) {

                continue;
            }

            if (
                    lower.contains(
                            "hip circumference"
                    )
            ) {

                continue;
            }

            validTips.add(
                    tip
            );

            if (
                    validTips.size() == 3
            ) {

                break;
            }
        }

        if (
                validTips.size() == 3
        ) {

            return validTips.toArray(
                    new String[0]
            );
        }

        return null;
    }

    /*
     */

    private String[] getFallbackTips(
            String category) {

        if (category == null) {

            category = "";
        }

        String lowerCategory =
                category.toLowerCase();

        if (
                lowerCategory.contains("healthy")
                ||
                lowerCategory.contains("normal")
                ||
                lowerCategory.contains("low")
        ) {

            return new String[] {

                    "Maintain your current healthy eating habits with vegetables, fruits, whole grains and adequate protein.",

                    "Continue regular physical activity such as walking, aerobic exercise and strength training.",

                    "Maintain a healthy lifestyle and monitor your WHR periodically."
            };
        }

        if (
                lowerCategory.contains(
                        "moderate"
                )
        ) {

            return new String[] {

                    "Choose more vegetables, fruits, legumes and whole grains while reducing highly processed foods.",

                    "Aim for regular physical activity such as brisk walking and include strength exercises during the week.",

                    "Limit sugary drinks, excess added sugar and frequent high-calorie processed foods."
            };
        }

        if (
                lowerCategory.contains(
                        "high"
                )
                ||
                lowerCategory.contains(
                        "very high"
                )
        ) {

            return new String[] {

                    "Focus on a balanced diet with plenty of vegetables, fruits, whole grains, lean protein and high-fiber foods.",

                    "Include regular brisk walking or other aerobic activity along with strength exercises to support gradual overall fat loss.",

                    "Reduce sugary drinks, highly processed foods and excess added sugar, and aim for consistent healthy lifestyle habits."
            };
        }

        return new String[] {

                "Maintain a balanced diet containing vegetables, fruits, whole grains and adequate protein.",

                "Stay physically active with regular walking, aerobic exercise and strength training.",

                "Continue healthy lifestyle habits and discuss your WHR result with a healthcare professional if you have concerns."
        };
    }
}

