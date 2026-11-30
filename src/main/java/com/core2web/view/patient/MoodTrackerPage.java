
package com.core2web.view.patient;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.core2web.services.ai_services.AiServicemood;
import com.core2web.services.ai_services.AiServicemood.MoodAIResult;
import com.core2web.services.ai_services.AiServicemood.MovieSuggestion;
import com.core2web.services.ai_services.AiServicemood.SongSuggestion;
import com.core2web.services.ai_services.AiServicemood.YoutubeSuggestion;
import com.core2web.services.ai_services.moodYoutubeService;

public class MoodTrackerPage {

    private static final String PRIMARY_PINK = "#b7135b";
    private static final String DARK_BG = "#3d1f2b";
    private static final String LIGHT_BG = "#f8dbe3";
    private static final String CARD_BG = "#FFFFFF";
    private static final String ACCENT_PINK = "#b7135b";
    private static final String TEXT_DARK = "#170b23";
    private static final String SECTION_HEADER = "#855065";
    private static final String BORDER_COLOR = "#f3c2cd";

    private static final String HAPPY_BG = "#DFF3EC";   private static final String HAPPY_TEXT = "#1E7A63";
    private static final String CALM_BG = "#DFF3EC";    private static final String CALM_TEXT = "#1E7A63";
    private static final String TIRED_BG = "#F5E6D0";   private static final String TIRED_TEXT = "#8A6A2A";
    private static final String STRESSED_BG = "#FCE4E4";private static final String STRESSED_TEXT = "#B03A3A";
    private static final String ANXIOUS_BG = "#F5E6D0"; private static final String ANXIOUS_TEXT = "#8A6A2A";
    private static final String SAD_BG = "#E4EAF5";     private static final String SAD_TEXT = "#3A5A8A";
    private static final String ANGRY_BG = "#FCE4E4";   private static final String ANGRY_TEXT = "#B03A3A";
    private static final String CUSTOM_BG = "#F3E4F5";  private static final String CUSTOM_TEXT = "#7A2A8A";

    private static final String SPOTIFY_GREEN = "#1DB954";
    private static final String MOVIE_ORANGE = "#E50914";
    private static final String YT_RED = "#FF0000";

    private String selectedMood = "Happy";
    private final Map<String, MoodBadgeStyle> badgeStyles = new HashMap<>();
    private final List<Button> moodButtons = new ArrayList<>();

    private Label todayScoreLabel;
    private Label todayMoodBadge;
    private Label aiSummaryLabel;
    private VBox suggestionsList;
    private VBox songsList;
    private VBox moviesList;
    private VBox youtubeList;
    private ProgressIndicator loadingIndicator;
    private TextField customMoodField;

    private final AiServicemood aiService;

    public MoodTrackerPage() {
        this.aiService = new AiServicemood();
        initBadgeStyles();
    }

    private void initBadgeStyles() {
        badgeStyles.put("Happy",    new MoodBadgeStyle(HAPPY_BG, HAPPY_TEXT));
        badgeStyles.put("Calm",     new MoodBadgeStyle(CALM_BG, CALM_TEXT));
        badgeStyles.put("Tired",    new MoodBadgeStyle(TIRED_BG, TIRED_TEXT));
        badgeStyles.put("Stressed", new MoodBadgeStyle(STRESSED_BG, STRESSED_TEXT));
        badgeStyles.put("Anxious",  new MoodBadgeStyle(ANXIOUS_BG, ANXIOUS_TEXT));
        badgeStyles.put("Sad",      new MoodBadgeStyle(SAD_BG, SAD_TEXT));
        badgeStyles.put("Angry",    new MoodBadgeStyle(ANGRY_BG, ANGRY_TEXT));
    }

    public VBox getView() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(22, 36, 40, 36));
        page.setFillWidth(true);
        page.setMaxWidth(Double.MAX_VALUE);
        page.setMinWidth(0);
        page.setStyle("-fx-background-color: " + LIGHT_BG + ";");

        page.getChildren().add(createHeader());
        page.getChildren().add(createMoodCard());
        page.getChildren().add(createSuggestionsCard());
        page.getChildren().add(createEntertainmentRow());
        page.getChildren().add(createYoutubeCard());

        Platform.runLater(() -> loadAISuggestions(selectedMood));
        return page;
    }

    private HBox createHeader() {
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("Mood Tracker");
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 30px; -fx-font-weight: bold; -fx-font-family: 'Georgia';");
        Label subtitle = new Label("AI-powered mood insights for thyroid and PCOS care.");
        subtitle.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(title, subtitle);

        loadingIndicator = new ProgressIndicator();
        loadingIndicator.setPrefSize(28, 28);
        loadingIndicator.setVisible(false);
        loadingIndicator.setStyle("-fx-accent: " + PRIMARY_PINK + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(titleBox, spacer, loadingIndicator);
        return header;
    }

    private VBox createMoodCard() {
        VBox card = createBaseCard();
        card.setSpacing(18);

        Label title = new Label("How do you feel today?");
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 18px; -fx-font-weight: bold;");
        Label subtitle = new Label("One tap logs your mood — AI will personalize your day.");
        subtitle.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");

        FlowPane moodFlow = new FlowPane(10, 10);
        String[] moods = {"Happy", "Calm", "Tired", "Stressed", "Anxious", "Sad", "Angry"};
        moodButtons.clear();
        for (String mood : moods) {
            Button btn = createMoodPill(mood);
            moodButtons.add(btn);
            moodFlow.getChildren().add(btn);
        }

        HBox customRow = new HBox(10);
        customRow.setAlignment(Pos.CENTER_LEFT);

        Label orLabel = new Label("Or type your own mood:");
        orLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px; -fx-font-weight: bold;");

        customMoodField = new TextField();
        customMoodField.setPromptText("e.g., Overwhelmed, Grateful, Frustrated...");
        customMoodField.setPrefHeight(38);
        customMoodField.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 22;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 1.5; -fx-border-radius: 22;" +
            "-fx-font-size: 13px; -fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-padding: 5 16;"
        );
        HBox.setHgrow(customMoodField, Priority.ALWAYS);

        Button applyBtn = new Button("✨ Analyze");
        applyBtn.setStyle(
            "-fx-background-color: " + DARK_BG + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 22;" +
            "-fx-padding: 9 20; -fx-cursor: hand;"
        );
        applyBtn.setOnAction(e -> {
            String customMood = customMoodField.getText().trim();
            if (customMood.isEmpty()) return;
            String moodCapitalized = customMood.substring(0, 1).toUpperCase() +
                    (customMood.length() > 1 ? customMood.substring(1) : "");
            selectedMood = moodCapitalized;

            if (!badgeStyles.containsKey(selectedMood)) {
                badgeStyles.put(selectedMood, new MoodBadgeStyle(CUSTOM_BG, CUSTOM_TEXT));
            }
            refreshMoodButtons();
            loadAISuggestions(selectedMood);
        });

        customMoodField.setOnAction(e -> applyBtn.fire());

        customRow.getChildren().addAll(orLabel, customMoodField, applyBtn);

        VBox todayCard = createTodayScoreCard();
        todayCard.setMaxWidth(Double.MAX_VALUE);

        card.getChildren().addAll(title, subtitle, moodFlow, customRow, todayCard);
        refreshMoodButtons();
        return card;
    }

    private Button createMoodPill(String mood) {
        Button btn = new Button(mood);
        btn.setFocusTraversable(false);
        btn.setStyle(getPillStyle(false));
        btn.setOnAction(e -> {
            selectedMood = mood;
            if (customMoodField != null) customMoodField.clear();
            refreshMoodButtons();
            loadAISuggestions(mood);
        });
        return btn;
    }

    private String getPillStyle(boolean active) {
        if (active) {
            return "-fx-background-color: " + PRIMARY_PINK + "; -fx-text-fill: white; "
                    + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 9 20; "
                    + "-fx-background-radius: 22; -fx-cursor: hand;";
        } else {
            return "-fx-background-color: white; -fx-text-fill: " + TEXT_DARK + "; "
                    + "-fx-font-size: 13px; -fx-padding: 9 20; -fx-background-radius: 22; "
                    + "-fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 22; -fx-cursor: hand;";
        }
    }

    private void refreshMoodButtons() {
        for (Button btn : moodButtons) {
            btn.setStyle(getPillStyle(btn.getText().equals(selectedMood)));
        }
    }

    private VBox createTodayScoreCard() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(18, 22, 18, 22));
        box.setStyle("-fx-background-color: " + LIGHT_BG + "; -fx-background-radius: 16;");

        Label lbl = new Label("TODAY'S MOOD SCORE");
        lbl.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px; -fx-font-weight: bold;");

        HBox scoreRow = new HBox(14);
        scoreRow.setAlignment(Pos.CENTER_LEFT);

        todayScoreLabel = new Label("9/10");
        todayScoreLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 32px; -fx-font-weight: bold; -fx-font-family: 'Georgia';");

        todayMoodBadge = new Label("Happy");
        todayMoodBadge.setStyle("-fx-background-color: " + HAPPY_BG + "; -fx-text-fill: " + HAPPY_TEXT
                + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 5 14; -fx-background-radius: 12;");

        scoreRow.getChildren().addAll(todayScoreLabel, todayMoodBadge);

        aiSummaryLabel = new Label("AI is analyzing your mood...");
        aiSummaryLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px; -fx-font-style: italic;");
        aiSummaryLabel.setWrapText(true);

        box.getChildren().addAll(lbl, scoreRow, aiSummaryLabel);
        return box;
    }

    private VBox createSuggestionsCard() {
        VBox card = createBaseCard();
        card.setSpacing(14);

        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("AI Suggestions for this mood");
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 18px; -fx-font-weight: bold;");

        Label aiBadge = new Label("✨ AI");
        aiBadge.setStyle("-fx-background-color: " + ACCENT_PINK + "; -fx-text-fill: white; "
                + "-fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 10; -fx-background-radius: 10;");

        titleRow.getChildren().addAll(title, aiBadge);

        suggestionsList = new VBox(10);
        suggestionsList.setPadding(new Insets(6, 0, 0, 0));

        card.getChildren().addAll(titleRow, suggestionsList);
        return card;
    }

    private HBox createEntertainmentRow() {
        HBox row = new HBox(20);
        row.setAlignment(Pos.TOP_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);

        VBox songsCard = createSongsCard();
        VBox moviesCard = createMoviesCard();

        songsCard.setMinWidth(0);
        moviesCard.setMinWidth(0);

        songsCard.prefWidthProperty().bind(row.widthProperty().multiply(0.49));
        moviesCard.prefWidthProperty().bind(row.widthProperty().multiply(0.49));

        row.getChildren().addAll(songsCard, moviesCard);
        return row;
    }

    private VBox createSongsCard() {
        VBox card = createBaseCard();
        card.setSpacing(12);

        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Label icon = new Label("🎵");
        icon.setStyle("-fx-font-size: 20px;");
        Label title = new Label("Music for your mood");
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 17px; -fx-font-weight: bold;");
        Label badge = new Label("YouTube Music");
        badge.setStyle("-fx-background-color: " + SPOTIFY_GREEN + "; -fx-text-fill: white; "
                + "-fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 10; -fx-background-radius: 10;");
        titleRow.getChildren().addAll(icon, title, badge);

        Label sub = new Label("Click any song to open on YouTube.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");

        songsList = new VBox(8);
        card.getChildren().addAll(titleRow, sub, songsList);
        return card;
    }

    private VBox createMoviesCard() {
        VBox card = createBaseCard();
        card.setSpacing(12);

        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Label icon = new Label("🎬");
        icon.setStyle("-fx-font-size: 20px;");
        Label title = new Label("Movies for you");
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 17px; -fx-font-weight: bold;");
        Label badge = new Label("Trailers");
        badge.setStyle("-fx-background-color: " + MOVIE_ORANGE + "; -fx-text-fill: white; "
                + "-fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 10; -fx-background-radius: 10;");
        titleRow.getChildren().addAll(icon, title, badge);

        Label sub = new Label("Click any movie to watch trailer on YouTube.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");

        moviesList = new VBox(8);
        card.getChildren().addAll(titleRow, sub, moviesList);
        return card;
    }

    private VBox createYoutubeCard() {
        VBox card = createBaseCard();
        card.setSpacing(12);

        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Label icon = new Label("▶");
        icon.setStyle("-fx-font-size: 20px; -fx-text-fill: " + YT_RED + ";");
        Label title = new Label("YouTube wellness videos");
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 17px; -fx-font-weight: bold;");
        Label badge = new Label("YouTube");
        badge.setStyle("-fx-background-color: " + YT_RED + "; -fx-text-fill: white; "
                + "-fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 10; -fx-background-radius: 10;");
        titleRow.getChildren().addAll(icon, title, badge);

        Label sub = new Label("Yoga, meditation & wellness — curated for your mood. Click to watch.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");

        youtubeList = new VBox(8);

        Button openAllBtn = new Button("▶ Explore mood playlist on YouTube");
        openAllBtn.setStyle(
            "-fx-background-color: " + YT_RED + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-background-radius: 20; -fx-padding: 8 18;" +
            "-fx-cursor: hand;"
        );
        openAllBtn.setOnAction(e -> moodYoutubeService.openMoodVideos(selectedMood));

        HBox btnBox = new HBox(openAllBtn);
        btnBox.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(titleRow, sub, youtubeList, btnBox);
        return card;
    }

    private void loadAISuggestions(String mood) {
        loadingIndicator.setVisible(true);
        aiSummaryLabel.setText("✨ AI is personalizing suggestions for you...");
        suggestionsList.getChildren().clear();
        songsList.getChildren().clear();
        moviesList.getChildren().clear();
        youtubeList.getChildren().clear();

        suggestionsList.getChildren().add(loadingLabel("Loading AI wellness tips..."));
        songsList.getChildren().add(loadingLabel("Fetching songs..."));
        moviesList.getChildren().add(loadingLabel("Fetching movies..."));
        youtubeList.getChildren().add(loadingLabel("Finding YouTube videos..."));

        Task<MoodAIResult> task = new Task<>() {
            @Override
            protected MoodAIResult call() {
                return aiService.getSuggestionsForMood(mood, "Patient dealing with thyroid/PCOS");
            }
        };

        task.setOnSucceeded(e -> {
            applyAIResult(mood, task.getValue());
            loadingIndicator.setVisible(false);
        });

        task.setOnFailed(e -> {
            System.err.println("❌ AI Task failed: " + task.getException());
            loadingIndicator.setVisible(false);
            aiSummaryLabel.setText("Could not connect to AI. Showing default suggestions.");
            MoodAIResult r = new MoodAIResult();
            r.score = 6;
            r.moodSummary = "Showing default suggestions.";
            applyAIResult(mood, r);
        });

        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    private Label loadingLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px; -fx-font-style: italic;");
        return l;
    }

    private void applyAIResult(String mood, MoodAIResult result) {
        MoodBadgeStyle style = badgeStyles.getOrDefault(mood, new MoodBadgeStyle(CUSTOM_BG, CUSTOM_TEXT));
        todayScoreLabel.setText(result.score + "/10");
        todayMoodBadge.setText(mood);
        todayMoodBadge.setStyle("-fx-background-color: " + style.bg + "; -fx-text-fill: " + style.text
                + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 5 14; -fx-background-radius: 12;");

        aiSummaryLabel.setText("✨ " + (result.moodSummary != null ? result.moodSummary : ""));

        suggestionsList.getChildren().clear();
        if (result.wellnessTips.isEmpty()) {
            suggestionsList.getChildren().add(loadingLabel("No suggestions available."));
        } else {
            for (String tip : result.wellnessTips) {
                suggestionsList.getChildren().add(createTipRow(tip));
            }
        }

        songsList.getChildren().clear();
        if (result.songs.isEmpty()) {
            songsList.getChildren().add(loadingLabel("No songs available."));
        } else {
            for (SongSuggestion song : result.songs) {
                songsList.getChildren().add(createSongRow(song));
            }
        }

        moviesList.getChildren().clear();
        if (result.movies.isEmpty()) {
            moviesList.getChildren().add(loadingLabel("No movies available."));
        } else {
            for (MovieSuggestion movie : result.movies) {
                moviesList.getChildren().add(createMovieRow(movie));
            }
        }

        youtubeList.getChildren().clear();
        if (result.youtubeVideos.isEmpty()) {
            youtubeList.getChildren().add(loadingLabel("No videos available."));
        } else {
            for (YoutubeSuggestion yt : result.youtubeVideos) {
                youtubeList.getChildren().add(createYoutubeRow(yt));
            }
        }
    }

    private HBox createTipRow(String tip) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + PRIMARY_PINK + "; -fx-font-size: 10px; -fx-min-width: 15;");
        Label text = new Label(tip);
        text.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px;");
        text.setWrapText(true);
        HBox.setHgrow(text, Priority.ALWAYS);
        row.getChildren().addAll(dot, text);
        return row;
    }

    private VBox createSongRow(SongSuggestion song) {
        VBox box = new VBox(4);
        box.setPadding(new Insets(10, 12, 10, 12));
        box.setStyle("-fx-background-color: " + LIGHT_BG + "; -fx-background-radius: 10; -fx-cursor: hand;");
        box.setCursor(Cursor.HAND);

        HBox top = new HBox(8);
        top.setAlignment(Pos.CENTER_LEFT);
        Label playIcon = new Label("▶");
        playIcon.setStyle("-fx-text-fill: " + YT_RED + "; -fx-font-size: 13px;");
        Label title = new Label(song.title);
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label artist = new Label(" • " + song.artist);
        artist.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Label openIcon = new Label("↗");
        openIcon.setStyle("-fx-text-fill: " + PRIMARY_PINK + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        top.getChildren().addAll(playIcon, title, artist, sp, openIcon);

        Label reason = new Label(song.reason);
        reason.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px;");
        reason.setWrapText(true);

        box.getChildren().addAll(top, reason);

        box.setOnMouseClicked(e -> moodYoutubeService.openSong(song.title, song.artist));
        box.setOnMouseEntered(e -> box.setStyle(
            "-fx-background-color: #fce6ee; -fx-background-radius: 10; -fx-cursor: hand;" +
            "-fx-border-color: " + PRIMARY_PINK + "; -fx-border-width: 1; -fx-border-radius: 10;"));
        box.setOnMouseExited(e -> box.setStyle(
            "-fx-background-color: " + LIGHT_BG + "; -fx-background-radius: 10; -fx-cursor: hand;"));
        return box;
    }

    private VBox createMovieRow(MovieSuggestion movie) {
        VBox box = new VBox(4);
        box.setPadding(new Insets(10, 12, 10, 12));
        box.setStyle("-fx-background-color: " + LIGHT_BG + "; -fx-background-radius: 10; -fx-cursor: hand;");
        box.setCursor(Cursor.HAND);

        HBox top = new HBox(8);
        top.setAlignment(Pos.CENTER_LEFT);
        Label icon = new Label("🎥");
        icon.setStyle("-fx-font-size: 13px;");
        Label title = new Label(movie.title);
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label genre = new Label(" • " + movie.genre);
        genre.setStyle("-fx-text-fill: " + MOVIE_ORANGE + "; -fx-font-size: 11px; -fx-font-weight: bold;");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Label openIcon = new Label("↗");
        openIcon.setStyle("-fx-text-fill: " + PRIMARY_PINK + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        top.getChildren().addAll(icon, title, genre, sp, openIcon);

        Label reason = new Label(movie.reason);
        reason.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px;");
        reason.setWrapText(true);

        box.getChildren().addAll(top, reason);

        box.setOnMouseClicked(e -> moodYoutubeService.openMovie(movie.title));
        box.setOnMouseEntered(e -> box.setStyle(
            "-fx-background-color: #fce6ee; -fx-background-radius: 10; -fx-cursor: hand;" +
            "-fx-border-color: " + PRIMARY_PINK + "; -fx-border-width: 1; -fx-border-radius: 10;"));
        box.setOnMouseExited(e -> box.setStyle(
            "-fx-background-color: " + LIGHT_BG + "; -fx-background-radius: 10; -fx-cursor: hand;"));
        return box;
    }

    private VBox createYoutubeRow(YoutubeSuggestion yt) {
        VBox box = new VBox(4);
        box.setPadding(new Insets(10, 12, 10, 12));
        box.setStyle("-fx-background-color: " + LIGHT_BG + "; -fx-background-radius: 10; -fx-cursor: hand;");
        box.setCursor(Cursor.HAND);

        HBox top = new HBox(8);
        top.setAlignment(Pos.CENTER_LEFT);
        Label playIcon = new Label("▶");
        playIcon.setStyle("-fx-text-fill: " + YT_RED + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        Label title = new Label(yt.title);
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label category = new Label(" • " + yt.category);
        category.setStyle("-fx-text-fill: " + YT_RED + "; -fx-font-size: 11px; -fx-font-weight: bold;");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Label openIcon = new Label("↗");
        openIcon.setStyle("-fx-text-fill: " + PRIMARY_PINK + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        top.getChildren().addAll(playIcon, title, category, sp, openIcon);

        Label reason = new Label(yt.reason);
        reason.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px;");
        reason.setWrapText(true);

        box.getChildren().addAll(top, reason);

        box.setOnMouseClicked(e -> moodYoutubeService.openInBrowser(moodYoutubeService.buildSearchUrl(yt.title)));
        box.setOnMouseEntered(e -> box.setStyle(
            "-fx-background-color: #fce6ee; -fx-background-radius: 10; -fx-cursor: hand;" +
            "-fx-border-color: " + PRIMARY_PINK + "; -fx-border-width: 1; -fx-border-radius: 10;"));
        box.setOnMouseExited(e -> box.setStyle(
            "-fx-background-color: " + LIGHT_BG + "; -fx-background-radius: 10; -fx-cursor: hand;"));
        return box;
    }

    private VBox createBaseCard() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(22));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-background-color: " + CARD_BG + "; -fx-background-radius: 18; -fx-border-color: "
                + BORDER_COLOR + "; -fx-border-width: 1; -fx-border-radius: 18; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 3);");
        return card;
    }

    private static class MoodBadgeStyle {
        String bg, text;
        MoodBadgeStyle(String bg, String text) { this.bg = bg; this.text = text; }
    }
}
