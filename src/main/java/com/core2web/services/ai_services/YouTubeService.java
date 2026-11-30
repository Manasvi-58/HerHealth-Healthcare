package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import com.google.gson.*;

public class YouTubeService {

    // ============ YOUTUBE API CONFIG ============
    private static final String YOUTUBE_API_URL = "https://www.googleapis.com/youtube/v3/search";
    private static final String YOUTUBE_API_KEY = AppConfig.get("YOUTUBE_API_KEY"); // <-- Replace
    private static final int MAX_RESULTS = 6;

    private static final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    // ============ SEARCH VIDEOS ============
    public static CompletableFuture<List<YouTubeVideo>> searchVideos(String query) {
        return searchVideos(query, MAX_RESULTS);
    }

    public static CompletableFuture<List<YouTubeVideo>> searchVideos(String query, int maxResults) {
        String encodedQuery = URLEncoder.encode(query + " yoga fitness tutorial", StandardCharsets.UTF_8);

        String url = YOUTUBE_API_URL
                + "?part=snippet"
                + "&q=" + encodedQuery
                + "&type=video"
                + "&videoCategoryId=17"  // Sports category
                + "&maxResults=" + maxResults
                + "&order=relevance"
                + "&safeSearch=strict"
                + "&relevanceLanguage=en"
                + "&key=" + YOUTUBE_API_KEY;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .timeout(Duration.ofSeconds(15))
                .build();

        return httpClient.sendAsync(request, BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        System.err.println("YouTube API Error [" + response.statusCode() + "]: " + response.body());
                        return Collections.<YouTubeVideo>emptyList();
                    }
                    return parseYouTubeResponse(response.body());
                })
                .exceptionally(ex -> {
                    System.err.println("YouTube API call failed: " + ex.getMessage());
                    return Collections.emptyList();
                });
    }

    // ============ SEARCH MULTIPLE TERMS (from AI) ============
    public static CompletableFuture<List<YouTubeVideo>> searchMultipleTerms(List<String> searchTerms) {
        List<CompletableFuture<List<YouTubeVideo>>> futures = new ArrayList<>();

        for (String term : searchTerms) {
            futures.add(searchVideos(term, 3));
        }

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> {
                    List<YouTubeVideo> allVideos = new ArrayList<>();
                    Set<String> seenIds = new HashSet<>();
                    for (CompletableFuture<List<YouTubeVideo>> f : futures) {
                        try {
                            for (YouTubeVideo video : f.get()) {
                                if (seenIds.add(video.videoId)) {
                                    allVideos.add(video);
                                }
                            }
                        } catch (Exception ignored) {}
                    }
                    return allVideos;
                });
    }

    // ============ SEARCH FROM AI EXERCISE LIST ============
    public static CompletableFuture<List<YouTubeVideo>> searchFromExercises(
            List<AIService.ExerciseItem> exercises) {
        List<String> terms = new ArrayList<>();
        for (AIService.ExerciseItem ex : exercises) {
            terms.add(ex.name + " " + ex.type + " tutorial how to");
        }
        // Limit to first 5 exercises max
        if (terms.size() > 5) {
            terms = terms.subList(0, 5);
        }
        return searchMultipleTerms(terms);
    }

    // ============ PARSE RESPONSE ============
    private static List<YouTubeVideo> parseYouTubeResponse(String jsonBody) {
        List<YouTubeVideo> videos = new ArrayList<>();
        try {
            JsonObject root = JsonParser.parseString(jsonBody).getAsJsonObject();

            if (!root.has("items")) return videos;

            JsonArray items = root.getAsJsonArray("items");
            for (JsonElement el : items) {
                JsonObject item = el.getAsJsonObject();
                JsonObject idObj = item.getAsJsonObject("id");
                JsonObject snippet = item.getAsJsonObject("snippet");

                if (idObj == null || snippet == null) continue;

                YouTubeVideo video = new YouTubeVideo();
                video.videoId = idObj.has("videoId") ? idObj.get("videoId").getAsString() : "";
                video.title = snippet.has("title") ? snippet.get("title").getAsString() : "Untitled";
                video.description = snippet.has("description") ? snippet.get("description").getAsString() : "";
                video.channelTitle = snippet.has("channelTitle") ? snippet.get("channelTitle").getAsString() : "";
                video.publishedAt = snippet.has("publishedAt") ? snippet.get("publishedAt").getAsString() : "";

                // Thumbnail
                if (snippet.has("thumbnails")) {
                    JsonObject thumbs = snippet.getAsJsonObject("thumbnails");
                    if (thumbs.has("high")) {
                        video.thumbnailUrl = thumbs.getAsJsonObject("high").get("url").getAsString();
                    } else if (thumbs.has("medium")) {
                        video.thumbnailUrl = thumbs.getAsJsonObject("medium").get("url").getAsString();
                    } else if (thumbs.has("default")) {
                        video.thumbnailUrl = thumbs.getAsJsonObject("default").get("url").getAsString();
                    }
                }

                video.videoUrl = "https://www.youtube.com/watch?v=" + video.videoId;
                video.embedUrl = "https://www.youtube.com/embed/" + video.videoId;

                if (!video.videoId.isEmpty()) {
                    videos.add(video);
                }
            }
        } catch (Exception e) {
            System.err.println("YouTube response parse error: " + e.getMessage());
        }
        return videos;
    }

    // ============ DATA CLASS ============
    public static class YouTubeVideo {
        public String videoId = "";
        public String title = "";
        public String description = "";
        public String channelTitle = "";
        public String publishedAt = "";
        public String thumbnailUrl = "";
        public String videoUrl = "";
        public String embedUrl = "";

        @Override
        public String toString() {
            return title + " (" + channelTitle + ")";
        }
    }
}
