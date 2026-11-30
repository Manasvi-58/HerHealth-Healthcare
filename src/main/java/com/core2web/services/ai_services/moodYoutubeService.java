
package com.core2web.services.ai_services;
import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class moodYoutubeService {

    private static final String YT_SEARCH_URL = "https://www.youtube.com/results?search_query=";

    public static String buildSearchUrl(String query) {
        if (query == null || query.trim().isEmpty()) {
            return YT_SEARCH_URL;
        }
        String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        return YT_SEARCH_URL + encoded;
    }

    public static String buildSongUrl(String songTitle, String artist) {
        String query = songTitle;
        if (artist != null && !artist.isEmpty()) {
            query += " " + artist;
        }
        query += " official audio";
        return buildSearchUrl(query);
    }

    public static String buildMovieUrl(String movieTitle) {
        return buildSearchUrl(movieTitle + " official trailer");
    }

    public static String buildMoodVideoUrl(String mood) {
        String query;
        switch (mood.toLowerCase()) {
            case "happy":
                query = "happy uplifting music playlist women wellness";
                break;
            case "calm":
                query = "calm meditation music relaxing";
                break;
            case "tired":
                query = "energy boost music workout motivation";
                break;
            case "stressed":
                query = "stress relief meditation yoga guided";
                break;
            case "anxious":
                query = "anxiety relief calming music breathing";
                break;
            case "sad":
                query = "healing music comfort self care";
                break;
            case "angry":
                query = "anger management calming meditation";
                break;
            default:
                query = mood + " mood wellness music";
        }
        return buildSearchUrl(query);
    }

    public static void openInBrowser(String url) {
        try {
            if (url == null || url.isEmpty()) return;

            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
                System.out.println("✅ Opened in browser: " + url);
            } else {
                String os = System.getProperty("os.name").toLowerCase();
                Runtime rt = Runtime.getRuntime();
                if (os.contains("win")) {
                    rt.exec(new String[]{"rundll32", "url.dll,FileProtocolHandler", url});
                } else if (os.contains("mac")) {
                    rt.exec(new String[]{"open", url});
                } else {
                    rt.exec(new String[]{"xdg-open", url});
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Could not open browser: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void openSong(String title, String artist) {
        openInBrowser(buildSongUrl(title, artist));
    }

    public static void openMovie(String title) {
        openInBrowser(buildMovieUrl(title));
    }

    public static void openMoodVideos(String mood) {
        openInBrowser(buildMoodVideoUrl(mood));
    }
}
