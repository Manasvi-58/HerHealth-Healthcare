
package com.core2web.view.patient;
import com.core2web.services.*;
import com.core2web.services.ai_services.AIPlan;
import com.core2web.services.ai_services.CloudflareImageService;
import com.core2web.services.ai_services.GroqAIService;
import com.core2web.services.ai_services.YouTubeSearchService;
import com.core2web.services.ai_services.YouTubeSearchService.VideoResult;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import java.util.*;

public class YogaFitnessPage {
    // ============ COLORS ============
    private final String LIGHT_BG     = "#FAF0F2";
    private final String TEXT_DARK    = "#1A0F12";
    private final String SECTION_HDR  = "#6B4A52";
    private final String BORDER       = "#F1D7DC";
    private final String LIGHT_PINK   = "#FBE5E8";
    private final String ACCENT       = "#681F35";
    private final String TAG_BG       = "#FDF7F9";
    private final String GREEN        = "#27AE60";

    private final String CARD =
        "-fx-background-color: #FFFFFF; -fx-background-radius: 18;"
      + "-fx-border-color: #F1D7DC; -fx-border-width: 1.5; -fx-border-radius: 18;"
      + "-fx-effect: dropshadow(gaussian, rgba(104,31,53,0.08), 15, 0.1, 0, 4);";

    // ============ STATE ============
    private Runnable backCallback;
    private VBox rootPage;
    private String activeTab      = "AI Yoga & Gym Coach";
    private String selectedEnergy = "Okay 😊";
    private String selectedFit    = "Beginner";
    private String selectedTime   = "20 min";
    private Set<String> selectedConds =
        new HashSet<>(Arrays.asList("PCOS", "PCOD", "Thyroid", "Anemia"));
    private String problemText = "";

    // AI data (in-memory)
    private AIPlan currentPlan;
    private Map<String, Image> exerciseImages  = new HashMap<>();
    private List<VideoResult> currentVideos    = new ArrayList<>();
    private List<ActivityEntry> activityHistory = new ArrayList<>();

    // Stats
    private int weeklyMinutes  = 0;
    private int weeklySessions = 0;

    // ============ SIMPLE ACTIVITY ENTRY ============
    public static class ActivityEntry {
        public String date;
        public String name;
        public String duration;
        public String status; // completed, partial
        public int completedEx;
        public int totalEx;

        public ActivityEntry(String date, String name, String duration,
                              String status, int completedEx, int totalEx) {
            this.date = date;
            this.name = name;
            this.duration = duration;
            this.status = status;
            this.completedEx = completedEx;
            this.totalEx = totalEx;
        }
    }

    // ============ CONSTRUCTOR ============
    public YogaFitnessPage(Runnable backCallback) {
        this.backCallback = backCallback;
    }

    // ============ MAIN PAGE ============
    public VBox getPage() {
        rootPage = new VBox(0);
        rootPage.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        rootPage.setFillWidth(true);

        ScrollPane sp = new ScrollPane();
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setStyle("-fx-background: " + LIGHT_BG
                  + "; -fx-background-color: " + LIGHT_BG + ";");

        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 40, 40));
        content.setFillWidth(true);
        content.getChildren().addAll(
            buildHeader(), buildStats(), buildTabs(), buildTabContent());

        sp.setContent(content);
        rootPage.getChildren().add(sp);
        VBox.setVgrow(sp, Priority.ALWAYS);
        return rootPage;
    }

    private void refresh() {
        rootPage.getChildren().clear();

        ScrollPane sp = new ScrollPane();
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setStyle("-fx-background: " + LIGHT_BG
                  + "; -fx-background-color: " + LIGHT_BG + ";");

        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 40, 40, 40));
        content.setFillWidth(true);
        content.getChildren().addAll(
            buildHeader(), buildStats(), buildTabs(), buildTabContent());

        sp.setContent(content);
        rootPage.getChildren().add(sp);
        VBox.setVgrow(sp, Priority.ALWAYS);
    }

    private HBox buildHeader() {
        HBox h = new HBox(15);
        h.setAlignment(Pos.CENTER_LEFT);

        Button back = new Button("←");
        back.setStyle(
            "-fx-background-color: white; -fx-text-fill: " + TEXT_DARK + ";"
          + "-fx-font-size: 20px; -fx-font-weight: bold;"
          + "-fx-background-radius: 50; -fx-border-color: " + BORDER + ";"
          + "-fx-border-width: 1.5; -fx-border-radius: 50;"
          + "-fx-min-width: 45; -fx-min-height: 45;"
          + "-fx-max-width: 45; -fx-max-height: 45; -fx-cursor: hand;");
        back.setOnAction(e -> { if (backCallback != null) backCallback.run(); });

        VBox tb = new VBox(5);
        Label t = new Label("Yoga & Fitness");
        t.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; "
                 + "-fx-text-fill: " + TEXT_DARK + ";");
        Label s = new Label("AI-powered movement plans matched to your "
                          + "condition, energy and time.");
        s.setStyle("-fx-text-fill: " + SECTION_HDR + "; -fx-font-size: 13px;");
        s.setWrapText(true);
        tb.getChildren().addAll(t, s);

        h.getChildren().addAll(back, tb);
        return h;
    }

    private HBox buildStats() {
        HBox row = new HBox(20);
        row.setFillHeight(true);

        VBox s1 = statCard("THIS WEEK",
            String.valueOf(weeklyMinutes), "min", "Goal 150 min", ACCENT);
        VBox s2 = statCard("SESSIONS",
            String.valueOf(weeklySessions), "",
            weeklySessions >= 3 ? "Consistent ✓" : "Keep going!", GREEN);
        VBox s3 = statCard("PREFERRED LEVEL",
            selectedFit, "", "", "");

        HBox.setHgrow(s1, Priority.ALWAYS);
        HBox.setHgrow(s2, Priority.ALWAYS);
        HBox.setHgrow(s3, Priority.ALWAYS);

        row.getChildren().addAll(s1, s2, s3);
        return row;
    }

    private VBox statCard(String label, String value, String unit,
                           String badge, String badgeColor) {
        VBox c = new VBox(8);
        c.setPadding(new Insets(20));
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle(CARD);

        Label l = new Label(label);
        l.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; "
                 + "-fx-text-fill: " + SECTION_HDR + ";");

        HBox vr = new HBox(4);
        vr.setAlignment(Pos.BASELINE_LEFT);
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; "
                 + "-fx-text-fill: " + TEXT_DARK + ";");
        if (!unit.isEmpty()) {
            Label u = new Label(unit);
            u.setStyle("-fx-font-size: 14px; -fx-text-fill: " + SECTION_HDR + ";");
            vr.getChildren().addAll(v, u);
        } else {
            vr.getChildren().add(v);
        }

        c.getChildren().addAll(l, vr);

        if (badge != null && !badge.isEmpty()) {
            Label b = new Label(badge);
            String bg = (badgeColor == null || badgeColor.isEmpty())
                      ? LIGHT_PINK : badgeColor + "22";
            String fg = (badgeColor == null || badgeColor.isEmpty())
                      ? ACCENT : badgeColor;
            b.setStyle(
                "-fx-background-color: " + bg + "; -fx-text-fill: " + fg + ";"
              + "-fx-padding: 3 10; -fx-background-radius: 12; "
              + "-fx-font-size: 10px; -fx-font-weight: bold;");
            c.getChildren().add(b);
        }

        return c;
    }

    private HBox buildTabs() {
        HBox nav = new HBox(0);
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setStyle("-fx-border-color: " + BORDER + "; -fx-border-width: 0 0 1.5 0;");

        String[] tabs = {"AI Yoga & Gym Coach", "Video Routines", "Activity History"};
        for (String tab : tabs) {
            Button btn = new Button(tab);
            boolean active = tab.equals(activeTab);
            btn.setStyle(active
                ? "-fx-background-color: transparent; -fx-text-fill: " + ACCENT
                + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;"
                + " -fx-border-color: " + ACCENT + "; -fx-border-width: 0 0 2.5 0;"
                + " -fx-padding: 12 20; -fx-background-radius: 0;"
                : "-fx-background-color: transparent; -fx-text-fill: " + SECTION_HDR
                + "; -fx-font-size: 14px; -fx-cursor: hand;"
                + " -fx-border-color: transparent; -fx-border-width: 0 0 2.5 0;"
                + " -fx-padding: 12 20; -fx-background-radius: 0;");
            btn.setOnAction(e -> { activeTab = tab; refresh(); });
            nav.getChildren().add(btn);
        }

        return nav;
    }

    private VBox buildTabContent() {
        VBox area = new VBox(20);
        area.setFillWidth(true);
        switch (activeTab) {
            case "AI Yoga & Gym Coach":  area.getChildren().add(tabCoach());   break;
            case "Video Routines":       area.getChildren().add(tabVideos());  break;
            case "Activity History":     area.getChildren().add(tabHistory()); break;
        }
        return area;
    }

    private VBox tabCoach() {
        VBox content = new VBox(20);
        content.setFillWidth(true);

        VBox card = card();

        Label title = new Label("Tell us your main problem");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; "
                     + "-fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("Type in your own words — AI analyses it with "
                            + "your condition, energy and time.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: " + SECTION_HDR + ";");

        // ---- Input row ----
        HBox inputRow = new HBox(10);
        TextField input = new TextField(problemText);
        input.setPromptText("e.g. weight gain and irregular periods");
        input.setPrefHeight(45);
        HBox.setHgrow(input, Priority.ALWAYS);
        input.setStyle(
            "-fx-background-color: white; -fx-border-color: " + BORDER + ";"
          + "-fx-border-radius: 8; -fx-background-radius: 8; "
          + "-fx-padding: 10 15; -fx-font-size: 13px;");
        input.textProperty().addListener((o, ov, nv) -> problemText = nv);

        Button analyseBtn = new Button("✦  Analyse & Suggest");
        analyseBtn.setPrefHeight(45);
        analyseBtn.setStyle(
            "-fx-background-color: " + ACCENT + "; -fx-text-fill: white;"
          + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 8;"
          + "-fx-padding: 10 20; -fx-cursor: hand;");
        analyseBtn.setOnAction(e -> handleAnalyse(content, analyseBtn));
        inputRow.getChildren().addAll(input, analyseBtn);

        // ---- Quick tags ----
        FlowPane tags = new FlowPane(8, 8);
        String[] quickTags = {"Irregular periods", "Weight gain", "Belly fat",
            "Fatigue / low energy", "Stress & anxiety", "Back pain",
            "Period cramps", "Poor sleep", "Weakness & dizziness",
            "Thyroid neck stiffness"};
        for (String t : quickTags) {
            tags.getChildren().add(chip(t, false, () -> {
                input.setText(t);
                problemText = t;
            }));
        }

        // ---- Conditions ----
        HBox row1 = new HBox(40);

        VBox condBox = new VBox(8);
        condBox.getChildren().add(sectionLabel("YOUR CONDITION"));
        FlowPane condFlow = new FlowPane(8, 8);
        for (String c : new String[]{"PCOS", "PCOD", "Thyroid", "Anemia", "Not diagnosed"}) {
            condFlow.getChildren().add(chip(c, selectedConds.contains(c), () -> {
                if (selectedConds.contains(c)) selectedConds.remove(c);
                else selectedConds.add(c);
                refresh();
            }));
        }
        condBox.getChildren().add(condFlow);

        VBox energyBox = new VBox(8);
        energyBox.getChildren().add(sectionLabel("ENERGY TODAY"));
        HBox eBtns = new HBox(8);
        for (String en : new String[]{"Low 😴", "Okay 😊", "High 💪"}) {
            eBtns.getChildren().add(chip(en, en.equals(selectedEnergy), () -> {
                selectedEnergy = en; refresh();
            }));
        }
        energyBox.getChildren().add(eBtns);

        row1.getChildren().addAll(condBox, energyBox);

        // ---- Fitness + Time ----
        HBox row2 = new HBox(40);

        VBox fitBox = new VBox(8);
        fitBox.getChildren().add(sectionLabel("FITNESS LEVEL"));
        HBox fBtns = new HBox(8);
        for (String lv : new String[]{"Beginner", "Intermediate", "Advanced"}) {
            fBtns.getChildren().add(chip(lv, lv.equals(selectedFit), () -> {
                selectedFit = lv; refresh();
            }));
        }
        fitBox.getChildren().add(fBtns);

        VBox timeBox = new VBox(8);
        timeBox.getChildren().add(sectionLabel("TIME AVAILABLE"));
        HBox tBtns = new HBox(8);
        for (String tm : new String[]{"10 min", "20 min", "30 min", "45 min"}) {
            tBtns.getChildren().add(chip(tm, tm.equals(selectedTime), () -> {
                selectedTime = tm; refresh();
            }));
        }
        timeBox.getChildren().add(tBtns);

        row2.getChildren().addAll(fitBox, timeBox);

        card.getChildren().addAll(title, sub, inputRow, tags, row1, row2);
        content.getChildren().add(card);

        // Show existing plan
        if (currentPlan != null) {
            content.getChildren().add(buildPlanCard());
        }

        return content;
    }

    // ============ AI ANALYSE HANDLER ============
    private void handleAnalyse(VBox container, Button btn) {
        if (problemText == null || problemText.trim().isEmpty()) {
            alert("Please enter your problem",
                "Type or select a health concern to get your personalised plan.");
            return;
        }

        btn.setText("⏳  Analysing with AI...");
        btn.setDisable(true);

        new Thread(() -> {
            try {
                // 1. Call Groq AI
                AIPlan plan = GroqAIService.analyseAndGeneratePlan(
                    problemText, selectedConds, selectedEnergy,
                    selectedFit, selectedTime);
                currentPlan = plan;

                Platform.runLater(() -> {
                    btn.setText("✦  Analyse & Suggest");
                    btn.setDisable(false);
                    container.getChildren().add(buildPlanCard());
                });

                // 2. Generate images in background (FIXED HERE with .get())
                for (AIPlan.Exercise ex : plan.exercises) {
                    try {
                        Image img = CloudflareImageService
                            .generateExerciseImage(ex.name, ex.category).get(); // <-- FIX
                        if (img != null) {
                            exerciseImages.put(ex.name, img);
                        }
                    } catch (Exception ie) {
                        System.err.println("Image error: " + ie.getMessage());
                    }
                }
                Platform.runLater(this::refresh);

                // 3. Fetch YouTube videos for Video Routines tab
                currentVideos.clear();
                for (AIPlan.Exercise ex : plan.exercises) {
                    String query = ex.name + " for "
                        + String.join(" ", selectedConds);
                    List<VideoResult> vids =
                        YouTubeSearchService.searchVideos(query,
                            String.join(", ", selectedConds), 2);
                    currentVideos.addAll(vids);
                }

            } catch (Exception e) {
                Platform.runLater(() -> {
                    btn.setText("✦  Analyse & Suggest");
                    btn.setDisable(false);
                    alert("Analysis Error",
                        "Could not generate plan: " + e.getMessage());
                });
            }
        }).start();
    }

    // ============ BUILD PLAN RESULT CARD ============
    private VBox buildPlanCard() {
        VBox rc = card();
        rc.setStyle(rc.getStyle() + "-fx-border-color: #A5D6A7;");

        Label t = new Label("✅ Your Personalised AI Plan");
        t.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; "
                 + "-fx-text-fill: " + TEXT_DARK + ";");

        Label info = new Label("Based on: "
            + String.join(", ", currentPlan.exercises.isEmpty()
                ? selectedConds : selectedConds)
            + " · " + selectedEnergy + " · " + selectedFit
            + " · " + selectedTime);
        info.setStyle("-fx-font-size: 12px; -fx-text-fill: " + SECTION_HDR + ";");
        info.setWrapText(true);

        rc.getChildren().addAll(t, info);

        // AI Summary
        if (currentPlan.summary != null && !currentPlan.summary.isEmpty()) {
            Label sum = new Label("💡 " + currentPlan.summary);
            sum.setStyle(
                "-fx-background-color: #E8F5E9; -fx-text-fill: #2E7D32;"
              + "-fx-padding: 10 14; -fx-background-radius: 10; -fx-font-size: 12px;");
            sum.setWrapText(true);
            rc.getChildren().add(sum);
        }

        // Exercise list
        VBox exList = new VBox(10);
        for (int i = 0; i < currentPlan.exercises.size(); i++) {
            exList.getChildren().add(buildExerciseRow(currentPlan.exercises.get(i), i));
        }
        rc.getChildren().add(exList);

        // ---- COMPLETE WORKOUT BUTTON ----
        boolean allDone = currentPlan.exercises.stream()
                                     .allMatch(ex -> ex.completed);

        Button completeBtn = new Button(allDone
            ? "✅ Workout Completed!" : "✓  Mark Workout as Complete");
        completeBtn.setMaxWidth(Double.MAX_VALUE);
        completeBtn.setPrefHeight(48);

        if (allDone) {
            completeBtn.setStyle(
                "-fx-background-color: " + GREEN + "; -fx-text-fill: white;"
              + "-fx-font-size: 14px; -fx-font-weight: bold; "
              + "-fx-background-radius: 12;");
            completeBtn.setDisable(true);
        } else {
            completeBtn.setStyle(
                "-fx-background-color: " + ACCENT + "; -fx-text-fill: white;"
              + "-fx-font-size: 14px; -fx-font-weight: bold; "
              + "-fx-background-radius: 12; -fx-cursor: hand;");
            completeBtn.setOnAction(e -> {
                // Mark all as completed
                currentPlan.exercises.forEach(ex -> ex.completed = true);

                // Add to activity history
                long done = currentPlan.exercises.stream()
                                .filter(ex -> ex.completed).count();
                String date = new java.text.SimpleDateFormat("MMM dd")
                                  .format(new java.util.Date());

                activityHistory.add(0, new ActivityEntry(
                    date,
                    "AI Plan: " + problemText,
                    selectedTime,
                    "completed",
                    (int) done,
                    currentPlan.exercises.size()));

                // Update stats
                try {
                    int mins = Integer.parseInt(
                        selectedTime.replaceAll("[^0-9]", ""));
                    weeklyMinutes += mins;
                } catch (Exception ex) {
                    weeklyMinutes += 20;
                }
                weeklySessions++;

                alert("Workout Saved! 🎉",
                    "Great job! Activity recorded in history.");
                refresh();
            });
        }

        // Disclaimer
        Label disc = new Label("⚠ Exercise guidance is educational. "
            + "Consult your doctor before starting any new routine.");
        disc.setStyle(
            "-fx-background-color: #FFF3CD; -fx-text-fill: #856404; "
          + "-fx-font-size: 11px; -fx-padding: 8 12; -fx-background-radius: 8;");
        disc.setWrapText(true);

        rc.getChildren().addAll(completeBtn, disc);
        return rc;
    }

    // ============ EXERCISE ROW WITH ACTIONS ============
    private HBox buildExerciseRow(AIPlan.Exercise ex, int index) {
        HBox row = new HBox(12);
        row.setPadding(new Insets(12));
        row.setAlignment(Pos.CENTER_LEFT);

        String bg = ex.completed ? "#F1F8E9" : TAG_BG;
        String bc = ex.completed ? "#A5D6A7" : BORDER;
        row.setStyle(
            "-fx-background-color: " + bg + "; -fx-background-radius: 12;"
          + "-fx-border-color: " + bc
          + "; -fx-border-width: 1.5; -fx-border-radius: 12;");

        // Emoji
        Label emoji = new Label(ex.emoji);
        emoji.setStyle("-fx-font-size: 22px;");

        // AI generated image
        VBox imgBox = new VBox();
        if (exerciseImages.containsKey(ex.name)) {
            ImageView iv = new ImageView(exerciseImages.get(ex.name));
            iv.setFitWidth(60);
            iv.setFitHeight(60);
            iv.setPreserveRatio(true);
            imgBox.getChildren().add(iv);
        }

        // Info
        VBox info = new VBox(2);
        Label name = new Label(ex.name);
        name.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; "
                    + "-fx-text-fill: " + TEXT_DARK + ";");

        Label desc = new Label(ex.description);
        desc.setStyle("-fx-font-size: 11px; -fx-text-fill: " + SECTION_HDR + ";");
        desc.setWrapText(true);

        HBox meta = new HBox(8);
        meta.setAlignment(Pos.CENTER_LEFT);
        Label dur = new Label("⏱ " + ex.duration);
        dur.setStyle("-fx-font-size: 10px; -fx-text-fill: " + SECTION_HDR + ";");
        Label cat = new Label("📂 " + ex.category);
        cat.setStyle("-fx-font-size: 10px; -fx-text-fill: " + SECTION_HDR + ";");
        Label target = new Label("🎯 " + ex.targetArea);
        target.setStyle("-fx-font-size: 10px; -fx-text-fill: " + SECTION_HDR + ";");
        meta.getChildren().addAll(dur, cat, target);

        info.getChildren().addAll(name, desc, meta);
        HBox.setHgrow(info, Priority.ALWAYS);

        // Actions
        VBox actions = new VBox(5);
        actions.setAlignment(Pos.CENTER);

        // Completion checkbox
        CheckBox check = new CheckBox();
        check.setSelected(ex.completed);
        check.setStyle("-fx-cursor: hand;");
        check.setOnAction(e -> {
            ex.completed = check.isSelected();
            refresh();
        });

        // YouTube button
        Button ytBtn = new Button("▶ YT");
        ytBtn.setStyle(
            "-fx-background-color: #FF0000; -fx-text-fill: white;"
          + "-fx-font-size: 9px; -fx-font-weight: bold; "
          + "-fx-background-radius: 6; -fx-padding: 4 8; -fx-cursor: hand;");
        ytBtn.setOnAction(e -> {
            String url = YouTubeSearchService.buildSearchUrl(
                ex.name + " " + String.join(" ", selectedConds));
            YouTubeSearchService.openInBrowser(url);
        });

        Label status = new Label(ex.completed ? "✅ Done" : "Pending");
        status.setStyle("-fx-font-size: 9px; -fx-text-fill: "
            + (ex.completed ? GREEN : SECTION_HDR) + "; -fx-font-weight: bold;");

        actions.getChildren().addAll(check, ytBtn, status);

        if (!imgBox.getChildren().isEmpty()) {
            row.getChildren().addAll(emoji, imgBox, info, actions);
        } else {
            row.getChildren().addAll(emoji, info, actions);
        }

        return row;
    }

    private VBox tabVideos() {
        VBox content = new VBox(20);
        content.setFillWidth(true);

        VBox card = card();

        Label title = new Label("Recommended Video Routines");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; "
                     + "-fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("Based on your AI plan and conditions. "
                            + "Click to watch on YouTube.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: " + SECTION_HDR + ";");

        // Search box
        HBox searchRow = new HBox(10);
        TextField searchInput = new TextField();
        searchInput.setPromptText("Search yoga/fitness videos...");
        searchInput.setPrefHeight(40);
        HBox.setHgrow(searchInput, Priority.ALWAYS);
        searchInput.setStyle(
            "-fx-background-color: white; -fx-border-color: " + BORDER + ";"
          + "-fx-border-radius: 8; -fx-background-radius: 8; "
          + "-fx-padding: 8 15; -fx-font-size: 13px;");

        Button searchBtn = new Button("🔍 Search YouTube");
        searchBtn.setPrefHeight(40);
        searchBtn.setStyle(
            "-fx-background-color: #FF0000; -fx-text-fill: white;"
          + "-fx-font-size: 12px; -fx-font-weight: bold; "
          + "-fx-background-radius: 8; -fx-padding: 8 16; -fx-cursor: hand;");
        searchBtn.setOnAction(e -> {
            String q = searchInput.getText().trim();
            if (!q.isEmpty()) {
                searchBtn.setText("⏳ Searching...");
                searchBtn.setDisable(true);
                new Thread(() -> {
                    List<VideoResult> results =
                        YouTubeSearchService.searchVideos(q,
                            String.join(", ", selectedConds), 6);
                    currentVideos = results;
                    Platform.runLater(() -> {
                        searchBtn.setText("🔍 Search YouTube");
                        searchBtn.setDisable(false);
                        refresh();
                    });
                }).start();
            }
        });
        searchRow.getChildren().addAll(searchInput, searchBtn);

        card.getChildren().addAll(title, sub, searchRow);

        // Video grid
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(10, 0, 0, 0));

        ColumnConstraints col = new ColumnConstraints();
        col.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col, col);

        if (!currentVideos.isEmpty()) {
            int r = 0, c = 0;
            for (VideoResult video : currentVideos) {
                grid.add(buildVideoCard(video), c, r);
                c++;
                if (c >= 2) { c = 0; r++; }
            }
        } else {
            // Suggestion cards
            String[] suggestions = {"PCOS yoga routine", "Thyroid exercise",
                "Anemia gentle yoga", "Hormone balance workout",
                "Stress relief yoga", "Beginner fitness"};
            int r = 0, c = 0;
            for (String sg : suggestions) {
                grid.add(buildSuggestionCard(sg), c, r);
                c++;
                if (c >= 2) { c = 0; r++; }
            }
        }

        card.getChildren().add(grid);
        content.getChildren().add(card);
        return content;
    }

    private VBox buildVideoCard(VideoResult video) {
        VBox vc = new VBox(10);
        vc.setPadding(new Insets(15));
        vc.setStyle(
            "-fx-background-color: " + TAG_BG + "; -fx-background-radius: 12;"
          + "-fx-border-color: " + BORDER
          + "; -fx-border-width: 1; -fx-border-radius: 12;");

        // Thumbnail
        if (video.thumbnailUrl != null && !video.thumbnailUrl.isEmpty()) {
            try {
                ImageView thumb = new ImageView(
                    new Image(video.thumbnailUrl, 280, 160, true, true, true));
                thumb.setFitWidth(280);
                thumb.setPreserveRatio(true);
                vc.getChildren().add(thumb);
            } catch (Exception ignored) {}
        }

        Label titleLbl = new Label(video.title);
        titleLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; "
                        + "-fx-text-fill: " + TEXT_DARK + ";");
        titleLbl.setWrapText(true);

        HBox metaRow = new HBox(8);
        if (video.channelName != null && !video.channelName.isEmpty()) {
            Label ch = new Label("📺 " + video.channelName);
            ch.setStyle("-fx-font-size: 10px; -fx-text-fill: " + SECTION_HDR + ";");
            metaRow.getChildren().add(ch);
        }
        if (video.condition != null && !video.condition.isEmpty()) {
            Label cond = new Label(video.condition);
            cond.setStyle(
                "-fx-background-color: #F5D7DE; -fx-text-fill: " + ACCENT + ";"
              + "-fx-font-size: 9px; -fx-font-weight: bold; "
              + "-fx-padding: 2 8; -fx-background-radius: 8;");
            metaRow.getChildren().add(cond);
        }

        // Watch button → opens YouTube in browser
        Button watchBtn = new Button("▶  Watch on YouTube");
        watchBtn.setMaxWidth(Double.MAX_VALUE);
        watchBtn.setStyle(
            "-fx-background-color: #FF0000; -fx-text-fill: white;"
          + "-fx-font-size: 12px; -fx-font-weight: bold; "
          + "-fx-background-radius: 8; -fx-padding: 8 0; -fx-cursor: hand;");
        watchBtn.setOnAction(e -> {
            YouTubeSearchService.openInBrowser(video.url);

            // Save to activity history
            String date = new java.text.SimpleDateFormat("MMM dd")
                              .format(new java.util.Date());
            activityHistory.add(0, new ActivityEntry(
                date, "Video: " + video.title,
                "~20 min", "completed", 0, 0));
            weeklySessions++;
            weeklyMinutes += 20;
        });

        vc.getChildren().addAll(titleLbl, metaRow, watchBtn);
        return vc;
    }

    private VBox buildSuggestionCard(String suggestion) {
        VBox sc = new VBox(10);
        sc.setPadding(new Insets(18));
        sc.setAlignment(Pos.CENTER);
        sc.setStyle(
            "-fx-background-color: " + TAG_BG + "; -fx-background-radius: 12;"
          + "-fx-border-color: " + BORDER
          + "; -fx-border-width: 1; -fx-border-radius: 12;");

        Label icon = new Label("🔍");
        icon.setStyle("-fx-font-size: 24px;");
        Label name = new Label(suggestion);
        name.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; "
                    + "-fx-text-fill: " + TEXT_DARK + ";");
        name.setWrapText(true);

        Button btn = new Button("Search YouTube →");
        btn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + ACCENT + ";"
          + "-fx-font-size: 11px; -fx-font-weight: bold; -fx-cursor: hand;");
        btn.setOnAction(e -> {
            String url = YouTubeSearchService.buildSearchUrl(suggestion);
            YouTubeSearchService.openInBrowser(url);
        });

        sc.getChildren().addAll(icon, name, btn);
        return sc;
    }

    private VBox tabHistory() {
        VBox content = new VBox(20);
        content.setFillWidth(true);

        VBox card = card();

        Label title = new Label("Activity History");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; "
                     + "-fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("Your completed workouts and video sessions.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: " + SECTION_HDR + ";");

        card.getChildren().addAll(title, sub);

        if (activityHistory.isEmpty()) {
            VBox emptyBox = new VBox(10);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(30));

            Label emptyIcon = new Label("🏃‍♀️");
            emptyIcon.setStyle("-fx-font-size: 40px;");
            Label emptyMsg = new Label("No activity recorded yet.");
            emptyMsg.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; "
                            + "-fx-text-fill: " + SECTION_HDR + ";");
            Label emptyHint = new Label("Complete a workout or watch a video "
                                      + "to see it here!");
            emptyHint.setStyle("-fx-font-size: 12px; -fx-text-fill: "
                             + SECTION_HDR + ";");

            emptyBox.getChildren().addAll(emptyIcon, emptyMsg, emptyHint);
            card.getChildren().add(emptyBox);
        } else {
            VBox list = new VBox(0);
            for (ActivityEntry entry : activityHistory) {
                list.getChildren().add(buildHistoryRow(entry));
            }
            card.getChildren().add(list);
        }

        content.getChildren().add(card);
        return content;
    }

    private HBox buildHistoryRow(ActivityEntry entry) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 5, 14, 5));
        row.setStyle("-fx-border-color: " + BORDER
                   + "; -fx-border-width: 0 0 1 0;");

        // Status icon
        String icon = "completed".equals(entry.status) ? "✅"
                    : "partial".equals(entry.status) ? "🟡" : "✅";
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 14px;");
        iconLbl.setMinWidth(30);

        Label dateLbl = new Label(entry.date);
        dateLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; "
                       + "-fx-text-fill: " + TEXT_DARK + ";");
        dateLbl.setMinWidth(70);

        VBox actInfo = new VBox(2);
        Label actName = new Label(entry.name);
        actName.setStyle("-fx-font-size: 13px; -fx-text-fill: "
                       + TEXT_DARK + ";");
        actName.setWrapText(true);
        actInfo.getChildren().add(actName);

        if (entry.totalEx > 0) {
            Label progress = new Label(entry.completedEx + "/"
                                     + entry.totalEx + " exercises");
            progress.setStyle("-fx-font-size: 10px; -fx-text-fill: "
                            + SECTION_HDR + ";");
            actInfo.getChildren().add(progress);
        }
        HBox.setHgrow(actInfo, Priority.ALWAYS);

        Label durLbl = new Label(entry.duration);
        durLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: " + SECTION_HDR + ";");

        // Status badge
        String badgeBg, badgeFg;
        if ("completed".equals(entry.status)) {
            badgeBg = GREEN + "22"; badgeFg = GREEN;
        } else {
            badgeBg = "#FF980022"; badgeFg = "#FF9800";
        }
        Label badge = new Label(entry.status != null
            ? entry.status.toUpperCase() : "DONE");
        badge.setStyle(
            "-fx-background-color: " + badgeBg + "; -fx-text-fill: " + badgeFg + ";"
          + "-fx-padding: 2 8; -fx-background-radius: 8; "
          + "-fx-font-size: 9px; -fx-font-weight: bold;");

        row.getChildren().addAll(iconLbl, dateLbl, actInfo, durLbl, badge);
        return row;
    }

    private VBox card() {
        VBox c = new VBox(12);
        c.setStyle(CARD);
        c.setPadding(new Insets(22));
        c.setFillWidth(true);
        c.setMaxWidth(Double.MAX_VALUE);
        return c;
    }

    private Button chip(String text, boolean selected, Runnable onClick) {
        Button btn = new Button(selected ? "✓ " + text : text);
        String bg = selected ? ACCENT : "white";
        String fg = selected ? "white" : TEXT_DARK;
        String bd = selected ? ACCENT : BORDER;
        btn.setStyle(
            "-fx-background-color: " + bg + "; -fx-text-fill: " + fg + ";"
          + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 20;"
          + "-fx-border-color: " + bd
          + "; -fx-border-width: 1; -fx-border-radius: 20;"
          + "-fx-padding: 6 14; -fx-cursor: hand;");
        btn.setOnAction(e -> onClick.run());
        return btn;
    }

    private Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; "
                 + "-fx-text-fill: " + SECTION_HDR + ";");
        return l;
    }

    private void alert(String header, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Yoga & Fitness");
        a.setHeaderText(header);
        a.setContentText(msg);
        a.showAndWait();
    }
}

