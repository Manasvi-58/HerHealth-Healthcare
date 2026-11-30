package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;

import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.*;
import javafx.scene.image.Image;

public class CloudflareImageService {

    // ============ CLOUDFLARE CONFIG ============
    private static final String CLOUDFLARE_ACCOUNT_ID = AppConfig.get("CLOUDFLARE_ACCOUNT_ID");  
    private static final String CLOUDFLARE_API_KEY = AppConfig.get("CLOUDFLARE_API_TOKEN");        
    private static final String MODEL = "@cf/stabilityai/stable-diffusion-xl-base-1.0";

    private static final String API_URL = "https://api.cloudflare.com/client/v4/accounts/"
            + CLOUDFLARE_ACCOUNT_ID + "/ai/run/" + MODEL;

    private static final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    // Image cache to avoid re-generating
    private static final ConcurrentHashMap<String, Image> imageCache = new ConcurrentHashMap<>();

    // ============ GENERATE IMAGE FOR EXERCISE ============
    public static CompletableFuture<Image> generateExerciseImage(String exerciseName, String exerciseType) {
        String cacheKey = (exerciseName + "_" + exerciseType).toLowerCase().replaceAll("\\s+", "_");

        // Check cache first
        if (imageCache.containsKey(cacheKey)) {
            return CompletableFuture.completedFuture(imageCache.get(cacheKey));
        }

        String prompt = buildImagePrompt(exerciseName, exerciseType);

        return callCloudflareAPI(prompt)
                .thenApply(imageBytes -> {
                    if (imageBytes != null && imageBytes.length > 0) {
                        Image image = new Image(new ByteArrayInputStream(imageBytes));
                        imageCache.put(cacheKey, image);
                        return image;
                    }
                    return null;
                })
                .exceptionally(ex -> {
                    System.err.println("Image generation failed for: " + exerciseName + " - " + ex.getMessage());
                    return null;
                });
    }

    // ============ GENERATE IMAGES FOR ALL EXERCISES ============
    public static CompletableFuture<Map<String, Image>> generateImagesForExercises(
            List<AIPlan.Exercise> exercises) {

        Map<String, CompletableFuture<Image>> futures = new LinkedHashMap<>();

        for (AIPlan.Exercise ex : exercises) {
            futures.put(ex.name, generateExerciseImage(ex.name, ex.category));
        }

        return CompletableFuture.allOf(futures.values().toArray(new CompletableFuture[0]))
                .thenApply(v -> {
                    Map<String, Image> result = new LinkedHashMap<>();
                    for (Map.Entry<String, CompletableFuture<Image>> entry : futures.entrySet()) {
                        try {
                            Image img = entry.getValue().get();
                            if (img != null) {
                                result.put(entry.getKey(), img);
                            }
                        } catch (Exception ignored) {}
                    }
                    return result;
                });
    }

    // ============ BUILD IMAGE PROMPT ============
    private static String buildImagePrompt(String exerciseName, String exerciseType) {
        String basePrompt;

        switch (exerciseType.toLowerCase()) {
            case "yoga":
                basePrompt = "Professional illustration of a person performing " + exerciseName
                        + " yoga pose. Clean white background, anatomically correct posture, "
                        + "fitness illustration style, warm soft colors, side view, "
                        + "clear demonstration of proper form. No text.";
                break;
            case "gym":
            case "cardio":
                basePrompt = "Professional fitness illustration of a person performing " + exerciseName
                        + " exercise. Clean studio background, proper form demonstration, "
                        + "athletic wear, warm lighting, instructional style. No text.";
                break;
            case "breathing":
                basePrompt = "Calming illustration of a person doing " + exerciseName
                        + " breathing exercise. Peaceful setting, meditation pose, "
                        + "soft pastel colors, serene atmosphere. No text.";
                break;
            case "stretching":
                basePrompt = "Professional illustration of a person performing " + exerciseName
                        + " stretch. Clean background, proper form, flexibility exercise, "
                        + "soft warm colors. No text.";
                break;
            default:
                basePrompt = "Professional fitness illustration of " + exerciseName
                        + ". Clean background, proper form, instructional style. No text.";
        }

        return basePrompt;
    }

    // ============ CLOUDFLARE API CALL ============
    private static CompletableFuture<byte[]> callCloudflareAPI(String prompt) {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("prompt", prompt);
        requestBody.addProperty("width", 512);
        requestBody.addProperty("height", 512);
        requestBody.addProperty("num_steps", 20);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + CLOUDFLARE_API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .timeout(Duration.ofSeconds(60))
                .build();

        return httpClient.sendAsync(request, BodyHandlers.ofByteArray())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        System.err.println("Cloudflare API Error [" + response.statusCode() + "]");
                        // Try to read error message
                        try {
                            String errorBody = new String(response.body());
                            System.err.println("Error: " + errorBody);
                        } catch (Exception ignored) {}
                        return null;
                    }

                    byte[] body = response.body();

                    if (body.length > 0 && body[0] == '{') {
                        // JSON response - might contain base64 image
                        try {
                            String jsonStr = new String(body);
                            JsonObject jsonResp = JsonParser.parseString(jsonStr).getAsJsonObject();

                            if (jsonResp.has("result")) {
                                JsonObject result = jsonResp.getAsJsonObject("result");
                                if (result.has("image")) {
                                    String base64 = result.get("image").getAsString();
                                    return Base64.getDecoder().decode(base64);
                                }
                            }
                        } catch (Exception e) {
                            System.err.println("Error parsing Cloudflare JSON response: " + e.getMessage());
                        }
                        return null;
                    }

                    // Binary PNG response
                    return body;
                });
    }

    public static void clearCache() {
        imageCache.clear();
    }

    public static int getCacheSize() {
        return imageCache.size();
    }
}
