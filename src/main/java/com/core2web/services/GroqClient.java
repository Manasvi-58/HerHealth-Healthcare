package com.core2web.services;

import com.core2web.config.AppConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GroqClient {

    private static final String GROQ_API_KEY =
            AppConfig.get("GROQ_API_KEY");

    private static final String ENDPOINT =
            "https://api.groq.com/openai/v1/chat/completions";

    private static final String[] MODELS = {
            "openai/gpt-oss-20b",
            "openai/gpt-oss-120b"
    };

    private final HttpClient http =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(15))
                    .build();

    /**
     * Sends a system prompt + user prompt to Groq.
     *
     * This method is BLOCKING.
     *
     * Therefore it must be called from a background thread,
     * NOT directly from the JavaFX Application Thread.
     *
     * @param systemPrompt instructions for the AI
     * @param userPrompt actual patient/consultation data
     *
     * @return AI response text, or null if the request fails
     */
    public String chat(
            String systemPrompt,
            String userPrompt
    ) {

        // -----------------------------------------------------
        // Check API key
        // -----------------------------------------------------

        {

           System.out.println(
                  "❌ Groq API key is missing.");

           return null;
       }

        // -----------------------------------------------------
        // Try available models
        // -----------------------------------------------------

        // ---------------------------------------------------------
        // No model worked
        // ---------------------------------------------------------

    }

    /**
     * Escapes a Java String so it can safely be inserted
     * into a JSON string.
     */
    static String jsonEscape(String s) {

        if (s == null) {
            return "";
        }

        StringBuilder sb =
                new StringBuilder();

        for (int i = 0;
                i < s.length();
                i++) {

            char c = s.charAt(i);

            switch (c) {

                case '"':
                    sb.append("\\\"");
                    break;

                case '\\':
                    sb.append("\\\\");
                    break;

                case '\n':
                    sb.append("\\n");
                    break;

                case '\r':
                    sb.append("\\r");
                    break;

                case '\t':
                    sb.append("\\t");
                    break;

                case '\b':
                    sb.append("\\b");
                    break;

                case '\f':
                    sb.append("\\f");
                    break;

                default:

                    if (c < 0x20) {

                        sb.append(
                                String.format(
                                        "\\u%04x",
                                        (int) c));
                    } else {

                        sb.append(c);
                    }
            }
        }

        return sb.toString();
    }

    /**
     * Extracts:
     *
     * choices[0].message.content
     *
     * from the Groq/OpenAI-compatible JSON response.
     *
     * No external JSON dependency is required.
     */
    static String extractContent(String json) {

        if (json == null
                || json.trim().isEmpty()) {

            return null;
        }

        // -----------------------------------------------------
        // Find "content"
        // -----------------------------------------------------

        int i =
                json.indexOf("\"content\"");

        if (i < 0) {

            System.out.println(
                    "⚠️ Could not find content "
                    + "in Groq response.");

            return null;
        }

        // -----------------------------------------------------
        // Find colon
        // -----------------------------------------------------

        int colon =
                json.indexOf(':', i);

        if (colon < 0) {
            return null;
        }

        // -----------------------------------------------------
        // Move to value
        // -----------------------------------------------------

        int p =
                colon + 1;

        while (p < json.length()
                && Character.isWhitespace(
                        json.charAt(p))) {

            p++;
        }

        // -----------------------------------------------------
        // Content must start with "
        // -----------------------------------------------------

        if (p >= json.length()
                || json.charAt(p) != '"') {

            return null;
        }

        p++;

        StringBuilder sb =
                new StringBuilder();

        // -----------------------------------------------------
        // Parse JSON string
        // -----------------------------------------------------

        while (p < json.length()) {

            char ch =
                    json.charAt(p);

            // -------------------------------------------------
            // Escape sequence
            // -------------------------------------------------

            if (ch == '\\'
                    && p + 1 < json.length()) {

                char next =
                        json.charAt(p + 1);

                switch (next) {

                    case 'n':
                        sb.append('\n');
                        break;

                    case 't':
                        sb.append('\t');
                        break;

                    case 'r':
                        sb.append('\r');
                        break;

                    case 'b':
                        sb.append('\b');
                        break;

                    case 'f':
                        sb.append('\f');
                        break;

                    case '"':
                        sb.append('"');
                        break;

                    case '\\':
                        sb.append('\\');
                        break;

                    case '/':
                        sb.append('/');
                        break;

                    case 'u':

                        if (p + 5 < json.length()) {

                            try {

                                String hex =
                                        json.substring(
                                                p + 2,
                                                p + 6);

                                sb.append(
                                        (char) Integer.parseInt(
                                                hex,
                                                16));

                                p += 4;

                            } catch (
                                    NumberFormatException ignored) {

                                // Ignore invalid unicode
                            }
                        }

                        break;

                    default:
                        sb.append(next);
                }

                p += 2;

            }

            // -------------------------------------------------
            // End of JSON string
            // -------------------------------------------------

            else if (ch == '"') {

                break;

            }

            // -------------------------------------------------
            // Normal character
            // -------------------------------------------------

            else {

                sb.append(ch);
                p++;
            }
        }

        return sb.toString();
    }
}
