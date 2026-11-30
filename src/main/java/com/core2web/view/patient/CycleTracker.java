
package com.core2web.view.patient;
import com.core2web.controller.patient.MenstrualCycleController;
import com.core2web.model.user.UserSession;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Popup;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CycleTracker {

    // ============ THEME COLORS (Dashboard) ============
    private static final String PAGE_BG = "#f8dbe3";
    private static final String CARD_BG = "#FFFFFF";
    private static final String TEXT_DARK = "#170b23";
    private static final String TEXT_MUTED = "#855065";
    private static final String ACCENT_PINK = "#b7135b";
    private static final String DARK_BG = "#3d1f2b";
    private static final String BORDER_COLOR = "#f3c2cd";
    private static final String LIGHT_PINK = "#fdecee";
    private static final String INPUT_BG = "#FDF7F9";
    private static final String IRREGULAR_BG = "#fff3e0";
    private static final String IRREGULAR_TEXT = "#e65100";
    private static final String NORMAL_BG = "#e0f2f1";
    private static final String NORMAL_TEXT = "#00796b";
    private static final String ESTIMATE_BG = "#fdecee";
    private static final String ESTIMATE_TEXT = "#b7135b";
    private static final String DANGER_RED = "#d32f2f";

    private static final String CARD_STYLE =
        "-fx-background-color: #FFFFFF;" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: #f3c2cd;" +
        "-fx-border-width: 1.5;" +
        "-fx-border-radius: 18;" +
        "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.05), 15, 0.1, 0, 4);";

    private final Runnable backCallback;
    private final List<PeriodEntry> periodHistory = new ArrayList<>();
    private final List<ToggleButton> symptomButtons = new ArrayList<>();
    private final List<ToggleButton> moodButtons = new ArrayList<>();

    private Label averageCycleLabel, variationLabel, lastPeriodLabel, nextPeriodLabel;
    private Canvas cycleChartCanvas;
    private VBox historyListBox;
    private Label saveMessageLabel;

    // Custom date pickers
    private CustomDatePicker startDatePicker;
    private CustomDatePicker endDatePicker;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // ✅ Firebase Controller
    private final MenstrualCycleController cycleController = new MenstrualCycleController();

    public CycleTracker(Runnable backCallback) {
        this.backCallback = backCallback;
        loadDefaultHistory();
    }

    public VBox getView() {
        VBox pageContent = new VBox(25);
        pageContent.setPadding(new Insets(32, 35, 45, 35));
        pageContent.setFillWidth(true);
        pageContent.setMaxWidth(Double.MAX_VALUE);
        pageContent.setStyle("-fx-background-color: " + PAGE_BG + ";");

        pageContent.getChildren().add(createHeader());
        pageContent.getChildren().add(createStatsRow());
        pageContent.getChildren().add(createLogAndChartRow());
        pageContent.getChildren().add(createSymptomsAndMoodRow());
        pageContent.getChildren().add(createHistoryCard());

        Platform.runLater(this::refreshAll);
        return pageContent;
    }

    private HBox createHeader() {
        HBox header = new HBox(18);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("Menstrual Cycle Tracker");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 32px; -fx-font-weight: bold;");
        Label subtitle = new Label("Cycle behaviour is one of the clearest signals in PCOS, PCOD, thyroid and anemia care.");
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 14px;");
        subtitle.setWrapText(true);
        titleBox.getChildren().addAll(title, subtitle);

        header.getChildren().add(titleBox);
        return header;
    }

    private HBox createStatsRow() {
        HBox row = new HBox(20);
        row.setMaxWidth(Double.MAX_VALUE);

        averageCycleLabel = new Label("--");
        variationLabel = new Label("--");
        lastPeriodLabel = new Label("--");
        nextPeriodLabel = new Label("--");

        VBox avgCard = createStatCard("AVERAGE CYCLE", averageCycleLabel, "days", null);
        VBox varCard = createStatCard("VARIATION", variationLabel, "days", "Irregular");
        VBox lastCard = createStatCard("LAST PERIOD START", lastPeriodLabel, "", null);
        VBox nextCard = createStatCard("NEXT PERIOD PREDICTED", nextPeriodLabel, "", "Estimate");

        HBox.setHgrow(avgCard, Priority.ALWAYS);
        HBox.setHgrow(varCard, Priority.ALWAYS);
        HBox.setHgrow(lastCard, Priority.ALWAYS);
        HBox.setHgrow(nextCard, Priority.ALWAYS);

        row.getChildren().addAll(avgCard, varCard, lastCard, nextCard);
        return row;
    }

    private VBox createStatCard(String heading, Label valueLabel, String unit, String badgeText) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(22));
        card.setMinHeight(160);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(CARD_STYLE);

        Label headingLabel = new Label(heading);
        headingLabel.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 11px; -fx-font-weight: bold;");

        HBox valueRow = new HBox(6);
        valueRow.setAlignment(Pos.BASELINE_LEFT);
        valueLabel.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 30px; -fx-font-weight: bold;");
        Label unitLabel = new Label(unit);
        unitLabel.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
        valueRow.getChildren().addAll(valueLabel, unitLabel);

        card.getChildren().addAll(headingLabel, valueRow);

        if (badgeText != null) {
            Label badge = new Label(badgeText);
            String bg = badgeText.equals("Irregular") ? IRREGULAR_BG : ESTIMATE_BG;
            String fg = badgeText.equals("Irregular") ? IRREGULAR_TEXT : ESTIMATE_TEXT;
            badge.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg
                    + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 12;");
            card.getChildren().add(badge);
        }

        return card;
    }

    private HBox createLogAndChartRow() {
        HBox row = new HBox(24);
        row.setAlignment(Pos.TOP_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);

        VBox logCard = createLogPeriodCard();
        VBox chartCard = createChartCard();

        logCard.setMinWidth(0);
        logCard.setPrefWidth(1);
        chartCard.setMinWidth(0);
        chartCard.setPrefWidth(1);

        HBox.setHgrow(logCard, Priority.ALWAYS);
        HBox.setHgrow(chartCard, Priority.ALWAYS);

        row.getChildren().addAll(logCard, chartCard);
        return row;
    }

    private VBox createLogPeriodCard() {
        VBox card = createBaseCard();
        card.setMinHeight(400);
        card.setSpacing(18);

        Label title = new Label("Log a period");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");

        Label subtitle = new Label("Start and end dates keep predictions accurate.");
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");

        Label startLabel = new Label("Period start date");
        startLabel.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        startDatePicker = new CustomDatePicker(LocalDate.now());

        Label endLabel = new Label("Period end date");
        endLabel.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        endDatePicker = new CustomDatePicker(LocalDate.now().plusDays(5));

        HBox dateRow = new HBox(20);
        VBox startBox = new VBox(6, startLabel, startDatePicker.getNode());
        VBox endBox = new VBox(6, endLabel, endDatePicker.getNode());
        HBox.setHgrow(startBox, Priority.ALWAYS);
        HBox.setHgrow(endBox, Priority.ALWAYS);
        dateRow.getChildren().addAll(startBox, endBox);

        Button saveBtn = new Button("Save cycle entry");
        saveBtn.setPrefHeight(48);
        saveBtn.setStyle( "-fx-background-color: #3d1f2b;" + "; -fx-text-fill: white; "
                + "-fx-font-family: 'Arial'; -fx-font-size: 14px; -fx-font-weight: bold; "
                + "-fx-background-radius: 25; -fx-padding: 12 28; -fx-cursor: hand;");
        saveBtn.setOnAction(e -> savePeriodEntry());

        Button clearBtn = new Button("Clear cycle entry");
        clearBtn.setPrefHeight(48);
        clearBtn.setStyle("-fx-background-color: white; -fx-text-fill: " + ACCENT_PINK + "; "
                + "-fx-font-family: 'Arial'; -fx-font-size: 14px; -fx-font-weight: bold; "
                + "-fx-background-radius: 25; -fx-padding: 12 28; -fx-cursor: hand; "
                + "-fx-border-color: " + ACCENT_PINK + "; -fx-border-radius: 25; -fx-border-width: 1.5;");
        clearBtn.setOnAction(e -> clearCycleEntry());

        saveMessageLabel = new Label();
        saveMessageLabel.setStyle("-fx-text-fill: " + NORMAL_TEXT + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        saveMessageLabel.setVisible(false);

        HBox actionRow = new HBox(12, saveBtn, clearBtn);
        actionRow.setAlignment(Pos.CENTER_LEFT);
        actionRow.setPadding(new Insets(15, 0, 0, 0));

        VBox buttonSection = new VBox(10, actionRow, saveMessageLabel);

        card.getChildren().addAll(title, subtitle, dateRow, buttonSection);
        return card;
    }

    private VBox createChartCard() {
        VBox card = createBaseCard();
        card.setMinHeight(400);
        card.setPrefHeight(400);
        card.setMaxHeight(400);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("Cycle length history");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        Label subtitle = new Label("A spread above 7 days is flagged as irregular.");
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badge = new Label("Irregularity detected");
        badge.setStyle("-fx-background-color: " + IRREGULAR_BG + "; -fx-text-fill: " + IRREGULAR_TEXT
                + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 5 14; -fx-background-radius: 12;");

        headerRow.getChildren().addAll(titleBox, spacer, badge);

        Pane chartContainer = new Pane();
        chartContainer.setPrefHeight(260);
        chartContainer.setMinHeight(260);
        chartContainer.setMaxHeight(260);

        cycleChartCanvas = new Canvas();
        cycleChartCanvas.setHeight(260);
        cycleChartCanvas.widthProperty().bind(chartContainer.widthProperty());
        cycleChartCanvas.widthProperty().addListener((obs, o, n) -> drawCycleChart());

        chartContainer.getChildren().add(cycleChartCanvas);
        VBox.setVgrow(chartContainer, Priority.NEVER);

        card.getChildren().addAll(headerRow, chartContainer);
        return card;
    }

    private HBox createSymptomsAndMoodRow() {
        HBox row = new HBox(24);
        row.setAlignment(Pos.TOP_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);

        VBox symptomsCard = createSymptomsCard();
        VBox moodCard = createMoodCard();

        symptomsCard.setMinWidth(0);
        symptomsCard.setPrefWidth(1);
        moodCard.setMinWidth(0);
        moodCard.setPrefWidth(1);

        HBox.setHgrow(symptomsCard, Priority.ALWAYS);
        HBox.setHgrow(moodCard, Priority.ALWAYS);

        row.getChildren().addAll(symptomsCard, moodCard);
        return row;
    }

    private VBox createSymptomsCard() {
        VBox card = createBaseCard();

        Label title = new Label("Period symptoms");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        Label subtitle = new Label("Tap what you felt this cycle.");
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");

        FlowPane symptomFlow = new FlowPane(10, 10);
        String[] symptoms = {"Cramps", "Bloating", "Heavy flow", "Spotting",
                "Breast tenderness", "Headache", "Back pain", "Low mood"};
        for (String s : symptoms) {
            ToggleButton btn = createPillToggle(s);
            symptomButtons.add(btn);
            symptomFlow.getChildren().add(btn);
        }

        Label footer = new Label("Tap the symptoms you are experiencing today.");
        footer.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");

        card.getChildren().addAll(title, subtitle, symptomFlow, footer);
        return card;
    }

    private VBox createMoodCard() {
        VBox card = createBaseCard();

        Label title = new Label("Cycle-related mood");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        Label subtitle = new Label("Mood logged against the current phase.");
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");

        FlowPane moodFlow = new FlowPane(10, 10);
        String[] moods = {"Happy", "Calm", "Tired", "Stressed", "Anxious", "Sad", "Angry"};
        for (String m : moods) {
            ToggleButton btn = createPillToggle(m);
            moodButtons.add(btn);
            moodFlow.getChildren().add(btn);
        }

        Label footer = new Label("Mood entries appear in your Mood Tracker weekly trend as well.");
        footer.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");

        card.getChildren().addAll(title, subtitle, moodFlow, footer);
        return card;
    }

    private ToggleButton createPillToggle(String text) {
        ToggleButton btn = new ToggleButton(text);
        btn.setFocusTraversable(false);

        String idle = "-fx-background-color: white; -fx-text-fill: " + TEXT_DARK
                + "; -fx-font-size: 13px; -fx-padding: 9 20; -fx-background-radius: 22; -fx-border-color: "
                + BORDER_COLOR + "; -fx-border-radius: 22; -fx-cursor: hand;";
        String selected = "-fx-background-color: " + LIGHT_PINK + "; -fx-text-fill: " + ACCENT_PINK
                + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 9 20; -fx-background-radius: 22; -fx-border-color: "
                + ACCENT_PINK + "; -fx-border-radius: 22; -fx-cursor: hand;";

        btn.setStyle(idle);
        btn.selectedProperty().addListener((obs, o, n) -> btn.setStyle(n ? selected : idle));
        return btn;
    }

    private VBox createHistoryCard() {
        VBox card = createBaseCard();

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(3);
        Label title = new Label("Period history");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        Label subtitle = new Label("Showing your last 7 cycles.");
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button clearHistoryBtn = new Button("🗑  Clear period history");
        clearHistoryBtn.setStyle("-fx-background-color: white; -fx-text-fill: " + DANGER_RED + "; "
                + "-fx-font-family: 'Arial'; -fx-font-size: 12px; -fx-font-weight: bold; "
                + "-fx-background-radius: 20; -fx-padding: 8 18; -fx-cursor: hand; "
                + "-fx-border-color: " + DANGER_RED + "; -fx-border-radius: 20; -fx-border-width: 1.2;");
        clearHistoryBtn.setOnAction(e -> clearAllHistory());

        headerRow.getChildren().addAll(titleBox, spacer, clearHistoryBtn);

        historyListBox = new VBox(12);
        historyListBox.setPadding(new Insets(10, 0, 0, 0));

        card.getChildren().addAll(headerRow, historyListBox);
        return card;
    }

    private HBox createHistoryRow(PeriodEntry entry) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 18, 14, 18));
        row.setStyle("-fx-background-color: " + INPUT_BG + "; -fx-background-radius: 15; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 15; -fx-border-width: 1;");

        String dateRange = entry.startDate.format(dateFormatter) + "  →  " + entry.endDate.format(dateFormatter);
        Label dateLabel = new Label(dateRange);
        dateLabel.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label cycleBadge = new Label(entry.cycleDays + " day cycle");
        cycleBadge.setStyle("-fx-background-color: " + NORMAL_BG + "; -fx-text-fill: " + NORMAL_TEXT
                + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 5 14; -fx-background-radius: 12;");

        row.getChildren().addAll(dateLabel, spacer, cycleBadge);
        return row;
    }

    private void savePeriodEntry() {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();

        if (start == null || end == null) {
            showSaveMessage("⚠ Please select both dates", DANGER_RED);
            return;
        }

        if (end.isBefore(start)) {
            showSaveMessage("⚠ End date must be after start date", DANGER_RED);
            return;
        }

        int cycleDays = 28;
        if (!periodHistory.isEmpty()) {
            LocalDate previousStart = periodHistory.get(0).startDate;
            cycleDays = (int) ChronoUnit.DAYS.between(previousStart, start);
            if (cycleDays <= 0) cycleDays = 28;
        }

        PeriodEntry entry = new PeriodEntry(start, end, cycleDays);
        periodHistory.add(0, entry);

        showSaveMessage("✓ Cycle entry saved successfully", NORMAL_TEXT);
        refreshAll();
    }

    private void clearCycleEntry() {
        startDatePicker.setValue(LocalDate.now());
        endDatePicker.setValue(LocalDate.now().plusDays(5));
        showSaveMessage("✓ Cycle entry cleared", NORMAL_TEXT);
    }

    private void clearAllHistory() {
        if (periodHistory.isEmpty()) {
            showSaveMessage("⚠ History is already empty", DANGER_RED);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Clear Period History");
        confirm.setHeaderText("Are you sure?");
        confirm.setContentText("This will delete all " + periodHistory.size()
                + " period entries. This action cannot be undone.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                periodHistory.clear();
                refreshAll();
                showSaveMessage("✓ All period history cleared", NORMAL_TEXT);
            }
        });
    }

    private void showSaveMessage(String message, String color) {
        saveMessageLabel.setText(message);
        saveMessageLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        saveMessageLabel.setVisible(true);
    }

    private void refreshAll() {
        refreshStats();
        refreshHistory();
        drawCycleChart();
    }

    private void refreshStats() {
        if (periodHistory.isEmpty()) {
            averageCycleLabel.setText("--");
            variationLabel.setText("--");
            lastPeriodLabel.setText("--");
            nextPeriodLabel.setText("--");
            return;
        }

        int sum = 0;
        for (PeriodEntry e : periodHistory) sum += e.cycleDays;
        int avg = sum / periodHistory.size();
        averageCycleLabel.setText(String.valueOf(avg));

        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        for (PeriodEntry e : periodHistory) {
            if (e.cycleDays < min) min = e.cycleDays;
            if (e.cycleDays > max) max = e.cycleDays;
        }
        int variation = (max - min) / 2;
        variationLabel.setText("±" + variation);

        PeriodEntry latest = periodHistory.get(0);
        lastPeriodLabel.setText(latest.startDate.format(dateFormatter));

        LocalDate nextPredicted = latest.startDate.plusDays(avg);
        nextPeriodLabel.setText(nextPredicted.format(dateFormatter));

        // ✅ Save stats to Firebase automatically
        saveStatsToFirebase(
            String.valueOf(avg),
            "±" + variation,
            latest.startDate.format(dateFormatter),
            nextPredicted.format(dateFormatter)
        );
    }

    // ✅ Firebase sync method
    private void saveStatsToFirebase(String avg, String variation, String lastStart, String nextPredicted) {
        String email = UserSession.getLoggedInEmail();

        if (email == null || email.trim().isEmpty()) {
            System.err.println("⚠ No logged-in patient email found. Cannot save to Firebase.");
            return;
        }

        // Run in background thread to avoid blocking UI
        new Thread(() -> {
            boolean success = cycleController.saveCycleData(email, avg, variation, lastStart, nextPredicted);
            Platform.runLater(() -> {
                if (success) {
                    System.out.println("✓ Cycle stats synced to Firebase for: " + email);
                } else {
                    System.err.println("✗ Failed to sync cycle stats to Firebase");
                }
            });
        }).start();
    }

    private void refreshHistory() {
        historyListBox.getChildren().clear();

        if (periodHistory.isEmpty()) {
            Label empty = new Label("No period history yet. Save your first cycle above.");
            empty.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px; -fx-padding: 20 0;");
            historyListBox.getChildren().add(empty);
            return;
        }

        int limit = Math.min(7, periodHistory.size());
        for (int i = 0; i < limit; i++) {
            historyListBox.getChildren().add(createHistoryRow(periodHistory.get(i)));
        }
    }

    private void drawCycleChart() {
        if (cycleChartCanvas == null) return;
        double w = cycleChartCanvas.getWidth();
        double h = cycleChartCanvas.getHeight();
        if (w < 100 || h < 50) return;

        GraphicsContext gc = cycleChartCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);

        if (periodHistory.isEmpty()) return;

        double left = 55, right = 25, top = 25, bottom = 40;
        double plotW = w - left - right;
        double plotH = h - top - bottom;

        List<PeriodEntry> chartData = new ArrayList<>(periodHistory);
        Collections.reverse(chartData);
        if (chartData.size() > 5) chartData = chartData.subList(chartData.size() - 5, chartData.size());

        int maxC = 0, minC = Integer.MAX_VALUE;
        for (PeriodEntry e : chartData) {
            if (e.cycleDays > maxC) maxC = e.cycleDays;
            if (e.cycleDays < minC) minC = e.cycleDays;
        }
        maxC += 6;
        minC = Math.max(0, minC - 6);
        if (maxC == minC) maxC = minC + 10;

        gc.setFont(Font.font("Arial", 11));

        for (int i = 0; i <= 4; i++) {
            double val = minC + (maxC - minC) * (4 - i) / 4.0;
            double y = top + (plotH * i / 4);
            gc.setStroke(Color.web(BORDER_COLOR));
            gc.setLineWidth(1);
            gc.setLineDashes(4, 4);
            gc.strokeLine(left, y, w - right, y);
            gc.setFill(Color.web(TEXT_MUTED));
            gc.fillText(String.format("%.2f", val), 10, y + 4);
        }
        gc.setLineDashes();

        double[] xs = new double[chartData.size()];
        double[] ys = new double[chartData.size()];
        for (int i = 0; i < chartData.size(); i++) {
            xs[i] = left + (plotW * i / Math.max(1, chartData.size() - 1));
            double norm = (chartData.get(i).cycleDays - minC) / (double) (maxC - minC);
            ys[i] = top + plotH * (1 - norm);
            String label = chartData.get(i).startDate.format(DateTimeFormatter.ofPattern("MM-dd"));
            gc.setFill(Color.web(TEXT_MUTED));
            gc.fillText(label, xs[i] - 15, h - 12);
        }

        gc.setFill(Color.web(ACCENT_PINK, 0.15));
        gc.beginPath();
        gc.moveTo(xs[0], top + plotH);
        for (int i = 0; i < xs.length; i++) gc.lineTo(xs[i], ys[i]);
        gc.lineTo(xs[xs.length - 1], top + plotH);
        gc.closePath();
        gc.fill();

        gc.setStroke(Color.web(ACCENT_PINK));
        gc.setLineWidth(2.5);
        gc.beginPath();
        gc.moveTo(xs[0], ys[0]);
        for (int i = 1; i < xs.length; i++) gc.lineTo(xs[i], ys[i]);
        gc.stroke();

        for (int i = 0; i < xs.length; i++) {
            gc.setFill(Color.web(ACCENT_PINK));
            gc.fillOval(xs[i] - 5, ys[i] - 5, 10, 10);
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(2);
            gc.strokeOval(xs[i] - 5, ys[i] - 5, 10, 10);
        }
    }

    private void loadDefaultHistory() {
        periodHistory.add(new PeriodEntry(LocalDate.parse("2026-04-17"), LocalDate.parse("2026-04-22"), 29));
        periodHistory.add(new PeriodEntry(LocalDate.parse("2026-03-10"), LocalDate.parse("2026-03-14"), 38));
        periodHistory.add(new PeriodEntry(LocalDate.parse("2026-02-07"), LocalDate.parse("2026-02-12"), 31));
        periodHistory.add(new PeriodEntry(LocalDate.parse("2026-01-04"), LocalDate.parse("2026-01-09"), 34));
    }

    private VBox createBaseCard() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(24));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(CARD_STYLE);
        return card;
    }

    private static class PeriodEntry {
        LocalDate startDate;
        LocalDate endDate;
        int cycleDays;

        PeriodEntry(LocalDate startDate, LocalDate endDate, int cycleDays) {
            this.startDate = startDate;
            this.endDate = endDate;
            this.cycleDays = cycleDays;
        }
    }

    private static class CustomDatePicker {
        private LocalDate value;
        private YearMonth currentMonth;
        private final HBox rootNode;
        private final Label displayLabel;
        private final Popup popup;
        private VBox calendarBox;
        private Label monthYearLabel;
        private GridPane daysGrid;

        private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        public CustomDatePicker(LocalDate initialDate) {
            this.value = initialDate;
            this.currentMonth = YearMonth.from(initialDate);

            // Main input node
            rootNode = new HBox();
            rootNode.setAlignment(Pos.CENTER_LEFT);
            rootNode.setPrefHeight(48);
            rootNode.setMaxWidth(Double.MAX_VALUE);
            rootNode.setCursor(Cursor.HAND);
            rootNode.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 15;" +
                "-fx-border-color: " + BORDER_COLOR + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 15;"
            );

            displayLabel = new Label(initialDate.format(formatter));
            displayLabel.setStyle("-fx-font-family: 'Arial'; -fx-font-size: 14px; -fx-text-fill: " + TEXT_DARK + "; -fx-padding: 0 15;");
            displayLabel.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(displayLabel, Priority.ALWAYS);

            Label calIcon = new Label("📅");
            calIcon.setStyle("-fx-font-size: 16px; -fx-padding: 0 15 0 0;");

            rootNode.getChildren().addAll(displayLabel, calIcon);

            // Popup
            popup = new Popup();
            popup.setAutoHide(true);
            buildCalendar();
            popup.getContent().add(calendarBox);

            rootNode.setOnMouseClicked(e -> {
                if (popup.isShowing()) {
                    popup.hide();
                } else {
                    javafx.geometry.Bounds bounds = rootNode.localToScreen(rootNode.getBoundsInLocal());
                    popup.show(rootNode, bounds.getMinX(), bounds.getMaxY() + 5);
                }
            });
        }

        private void buildCalendar() {
            calendarBox = new VBox(10);
            calendarBox.setPadding(new Insets(15));
            calendarBox.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 15;" +
                "-fx-border-color: " + ACCENT_PINK + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 15;" +
                "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.2), 15, 0.1, 0, 5);"
            );
            calendarBox.setPrefWidth(320);

            // Header with month navigation
            HBox header = new HBox(10);
            header.setAlignment(Pos.CENTER);

            Button prevBtn = new Button("◀");
            prevBtn.setStyle("-fx-background-color: " + LIGHT_PINK + "; -fx-text-fill: " + ACCENT_PINK
                    + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-cursor: hand; "
                    + "-fx-background-radius: 20; -fx-padding: 6 12;");
            prevBtn.setOnAction(e -> {
                currentMonth = currentMonth.minusMonths(1);
                refreshCalendar();
            });

            monthYearLabel = new Label();
            monthYearLabel.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
            monthYearLabel.setMaxWidth(Double.MAX_VALUE);
            monthYearLabel.setAlignment(Pos.CENTER);
            HBox.setHgrow(monthYearLabel, Priority.ALWAYS);

            Button nextBtn = new Button("▶");
            nextBtn.setStyle("-fx-background-color: " + LIGHT_PINK + "; -fx-text-fill: " + ACCENT_PINK
                    + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-cursor: hand; "
                    + "-fx-background-radius: 20; -fx-padding: 6 12;");
            nextBtn.setOnAction(e -> {
                currentMonth = currentMonth.plusMonths(1);
                refreshCalendar();
            });

            header.getChildren().addAll(prevBtn, monthYearLabel, nextBtn);

            // Day headers (Sun, Mon...)
            HBox dayHeaders = new HBox();
            dayHeaders.setAlignment(Pos.CENTER);
            String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
            for (String d : days) {
                Label dl = new Label(d);
                dl.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-alignment: center;");
                dl.setPrefWidth(40);
                dl.setAlignment(Pos.CENTER);
                dayHeaders.getChildren().add(dl);
            }

            // Days grid
            daysGrid = new GridPane();
            daysGrid.setAlignment(Pos.CENTER);
            daysGrid.setHgap(2);
            daysGrid.setVgap(2);

            // Bottom actions
            HBox bottomRow = new HBox();
            bottomRow.setAlignment(Pos.CENTER);
            bottomRow.setPadding(new Insets(8, 0, 0, 0));

            Button todayBtn = new Button("Today");
            todayBtn.setStyle("-fx-background-color: " + ACCENT_PINK + "; -fx-text-fill: white; "
                    + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-cursor: hand; "
                    + "-fx-background-radius: 15; -fx-padding: 6 18;");
            todayBtn.setOnAction(e -> {
                value = LocalDate.now();
                currentMonth = YearMonth.from(value);
                displayLabel.setText(value.format(formatter));
                refreshCalendar();
                popup.hide();
            });

            bottomRow.getChildren().add(todayBtn);

            calendarBox.getChildren().addAll(header, dayHeaders, daysGrid, bottomRow);
            refreshCalendar();
        }

        private void refreshCalendar() {
            monthYearLabel.setText(currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
            daysGrid.getChildren().clear();

            LocalDate firstDay = currentMonth.atDay(1);
            int startCol = firstDay.getDayOfWeek().getValue() % 7; // Sunday = 0
            int daysInMonth = currentMonth.lengthOfMonth();

            YearMonth prevMonth = currentMonth.minusMonths(1);
            int prevMonthDays = prevMonth.lengthOfMonth();

            int row = 0, col = 0;

            // Previous month faded days
            for (int i = startCol - 1; i >= 0; i--) {
                Label lbl = createDayCell(String.valueOf(prevMonthDays - i), true, false, false);
                daysGrid.add(lbl, col, row);
                col++;
            }

            // Current month days
            for (int d = 1; d <= daysInMonth; d++) {
                LocalDate date = currentMonth.atDay(d);
                boolean isToday = date.equals(LocalDate.now());
                boolean isSelected = date.equals(value);
                Label lbl = createDayCell(String.valueOf(d), false, isToday, isSelected);
                final int dayNum = d;
                lbl.setOnMouseClicked(e -> {
                    value = currentMonth.atDay(dayNum);
                    displayLabel.setText(value.format(formatter));
                    refreshCalendar();
                    popup.hide();
                });
                daysGrid.add(lbl, col, row);
                col++;
                if (col == 7) {
                    col = 0;
                    row++;
                }
            }

            // Next month faded days
            int nextDay = 1;
            while (row < 6) {
                Label lbl = createDayCell(String.valueOf(nextDay), true, false, false);
                daysGrid.add(lbl, col, row);
                col++;
                nextDay++;
                if (col == 7) {
                    col = 0;
                    row++;
                }
            }
        }
        private Label createDayCell(String day, boolean faded, boolean isToday, boolean isSelected) {
            Label lbl = new Label(day);
            lbl.setPrefSize(40, 36);
            lbl.setAlignment(Pos.CENTER);
            lbl.setCursor(Cursor.HAND);

            String textColor, bgColor, weight = "normal";

            if (isSelected) {
                textColor = "white";
                bgColor = ACCENT_PINK;
                weight = "bold";
            } else if (isToday) {
                textColor = ACCENT_PINK;
                bgColor = LIGHT_PINK;
                weight = "bold";
            } else if (faded) {
                textColor = "#C9B0B5";
                bgColor = "transparent";
            } else {
                textColor = TEXT_DARK;
                bgColor = "transparent";
            }
            lbl.setStyle(
                "-fx-text-fill: " + textColor + ";" +
                "-fx-background-color: " + bgColor + ";" +
                "-fx-background-radius: 18;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: " + weight + ";"
            );

            if (!faded && !isSelected) {
                lbl.setOnMouseEntered(e -> {
                    if (!isToday) {
                        lbl.setStyle(
                            "-fx-text-fill: " + ACCENT_PINK + ";" +
                            "-fx-background-color: " + LIGHT_PINK + ";" +
                            "-fx-background-radius: 18;" +
                            "-fx-font-size: 13px;" +
                            "-fx-cursor: hand;"
                        );
                    }
                });
                lbl.setOnMouseExited(e -> {
                    if (!isToday) {
                        lbl.setStyle(
                            "-fx-text-fill: " + TEXT_DARK + ";" +
                            "-fx-background-color: transparent;" +
                            "-fx-background-radius: 18;" +
                            "-fx-font-size: 13px;"
                        );
                    }
                });
            }

            return lbl;
        }
        public LocalDate getValue() { return value; }
        public void setValue(LocalDate d) {
            this.value = d;
            this.currentMonth = YearMonth.from(d);
            displayLabel.setText(d.format(formatter));
            refreshCalendar();
        }
        public HBox getNode() { return rootNode; }
    }
}
