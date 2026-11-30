package com.core2web.services.ai_services;

import com.core2web.config.AppConfig;

import com.google.gson.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class YouTubeSearchService {

    // ⚠️ YOUR YOUTUBE DATA API v3 KEY
    private static final String YOUTUBE_API_KEY = AppConfig.get("YOUTUBE_API_KEY");
    private static final String SEARCH_URL =
        "https://www.googleapis.com/youtube/v3/search";

    // ============ VIDEO RESULT HOLDER ============
    public static class VideoResult {
        public String title = "";
        public String videoId = "";
        public String url = "";
        public String thumbnailUrl = "";
        public String channelName = "";
        public String condition = "";

        public VideoResult() {}

        public VideoResult(String title, String videoId,
                           String channelName, String condition) {
            this.title = title;
            this.videoId = videoId;
            this.url = "https://www.youtube.com/watch?v=" + videoId;
            this.thumbnailUrl =
                "https://img.youtube.com/vi/" + videoId + "/mqdefault.jpg";
            this.channelName = channelName;
            this.condition = condition;
        }
    }

    // ============ SEARCH ============
    public static List<VideoResult> searchVideos(String query,
                                                  String condition,
                                                  int maxResults) {
        List<VideoResult> results = new ArrayList<>();

        try {
            String searchQuery = query + " yoga fitness workout tutorial";
            String encoded = URLEncoder.encode(searchQuery, "UTF-8");

            String urlStr = SEARCH_URL
                + "?part=snippet"
                + "&q=" + encoded
                + "&type=video"
                + "&videoDuration=medium"
                + "&relevanceLanguage=en"
                + "&safeSearch=strict"
                + "&maxResults=" + maxResults
                + "&key=" + YOUTUBE_API_KEY;

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);

            int code = conn.getResponseCode();
            if (code >= 200 && code < 300) {
                StringBuilder response = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), "utf-8"))) {
                    String line;
                    while ((line = br.readLine()) != null) response.append(line);
                }

                JsonObject json = JsonParser.parseString(
                    response.toString()).getAsJsonObject();
                JsonArray items = json.getAsJsonArray("items");

                if (items != null) {
                    for (JsonElement item : items) {
                        JsonObject obj = item.getAsJsonObject();
                        JsonObject idObj = obj.getAsJsonObject("id");
                        JsonObject snippet = obj.getAsJsonObject("snippet");

                        String videoId = idObj.get("videoId").getAsString();
                        String title = snippet.get("title").getAsString();
                        String channel = snippet.get("channelTitle").getAsString();

                        results.add(new VideoResult(title, videoId,
                                                     channel, condition));
                    }
                }
            } else {
                System.err.println("YouTube API Error: " + code);
            }
        } catch (Exception e) {
            System.err.println("YouTube Error: " + e.getMessage());
        }

        return results;
    }

    // ============ BROWSER REDIRECT ============
    public static void openInBrowser(String youtubeUrl) {
        try {
            java.awt.Desktop.getDesktop().browse(new URI(youtubeUrl));
        } catch (Exception e) {
            try {
                String os = System.getProperty("os.name").toLowerCase();
                ProcessBuilder pb;
                if (os.contains("win"))
                    pb = new ProcessBuilder("rundll32",
                        "url.dll,FileProtocolHandler", youtubeUrl);
                else if (os.contains("mac"))
                    pb = new ProcessBuilder("open", youtubeUrl);
                else
                    pb = new ProcessBuilder("xdg-open", youtubeUrl);
                pb.start();
            } catch (Exception ex) {
                System.err.println("Cannot open URL: " + ex.getMessage());
            }
        }
    }
    // ============ BUILD SEARCH URL ============
    public static String buildSearchUrl(String query) {
        try {
            return "https://www.youtube.com/results?search_query="
                 + URLEncoder.encode(query + " yoga fitness", "UTF-8");
        } catch (Exception e) {
            return "https://www.youtube.com/results?search_query=yoga+fitness";
        }
    }
}
