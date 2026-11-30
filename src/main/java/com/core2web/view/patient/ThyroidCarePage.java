
package com.core2web.view.patient;
import javafx.animation.PauseTransition;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import com.core2web.services.ai_services.GroqThyroidService;
import com.core2web.controller.patient.ThyroidController;
import com.core2web.model.user.UserSession;

public class ThyroidCarePage {

    // ============ THEME COLORS ============
    private static final String PAGE_BG = "#f8dbe3";
    private static final String CARD_BG = "#FFFFFF";
    private static final String TEXT_DARK = "#170b23";
    private static final String TEXT_MUTED = "#855065";
    private static final String ACCENT_PINK = "#b7135b";
    private static final String BORDER_COLOR = "#f3c2cd";
    private static final String LIGHT_PINK = "#fdecee";
    private static final String INPUT_BG = "#FDF7F9";

    private static final String NORMAL_GREEN_BG = "#e0f2f1";
    private static final String NORMAL_GREEN_TEXT = "#00796b";
    private static final String LOW_ORANGE_BG = "#fff3e0";
    private static final String LOW_ORANGE_TEXT = "#e65100";
    private static final String HIGH_RED_BG = "#fdecee";
    private static final String HIGH_RED_TEXT = "#d32f2f";
    private static final String EUTHYROID_BG = "#e0f2f1";
    private static final String EUTHYROID_TEXT = "#00796b";

    private static final String WARNING_BG = "#fff3e0";
    private static final String WARNING_TEXT = "#e65100";

    private static final String LINE_TSH = "#b7135b";
    private static final String LINE_T3 = "#00796b";
    private static final String LINE_T4 = "#e65100";

    // Maroon tooltip theme
    private static final String TOOLTIP_BG = "#5E1230";
    private static final String TOOLTIP_TEXT = "#FFFFFF";
    private static final String TOOLTIP_SUBTEXT = "#F3C2CD";

    // ============ STATE ============
    private final Runnable backCallback;
    private TextField tshField, t3Field, t4Field;
    private Label tshValueLabel, t3ValueLabel, t4ValueLabel;
    private Label tshBadge, t3Badge, t4Badge;
    private Canvas trendCanvas;
    private Pane trendChartContainer;
    private VBox trendTooltipBox;

    // AI-driven data holders (start empty)
    private double[] tshTrend = {0, 0, 0, 0, 0, 0, 0, 0, 0};
    private double[] t3Trend = {0, 0, 0, 0, 0, 0, 0, 0, 0};
    private double[] t4Trend = {0, 0, 0, 0, 0, 0, 0, 0, 0};
    private String[] trendMonths = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep"};

    private Label panelStatusBadge;
    private Label panelTrendSubtitle;

    // AI Insights card
    private VBox problemsBox, solutionsBox, lifestyleBox, dietBox;
    private ProgressIndicator insightsLoader;

    // Symptom watchlist
    private final String[] symptomNames = {"Fatigue", "Hair fall", "Cold intolerance", "Weight change", "Constipation", "Mood dips"};
    private final List<SymptomTile> symptomTiles = new ArrayList<>();
    private ProgressIndicator symptomLoader;

    // Debounce timer
    private final PauseTransition apiDebounceTimer = new PauseTransition(Duration.millis(900));

    // ✅ Debounce timer for Firebase save (avoids too many writes while typing)
    private final PauseTransition firebaseSaveTimer = new PauseTransition(Duration.millis(1500));

    // Track user interaction
    private boolean userHasInteracted = false;

    // ✅ Firebase Controller
    private final ThyroidController thyroidController = new ThyroidController();

    public ThyroidCarePage(Runnable backCallback) {
        this.backCallback = backCallback;
        this.apiDebounceTimer.setOnFinished(e -> triggerAIFetches());
        this.firebaseSaveTimer.setOnFinished(e -> saveThyroidToFirebase());
    }

    // ============ MAIN VIEW ============
    public VBox getView() {
        VBox page = new VBox(25);
        page.setPadding(new Insets(32, 35, 45, 35));
        page.setFillWidth(true);
        page.setMaxWidth(Double.MAX_VALUE);
        page.setStyle("-fx-background-color: " + PAGE_BG + ";");

        page.getChildren().add(createHeader());
        page.getChildren().add(createLatestLabCard());
        page.getChildren().add(createPanelTrendCard());
        page.getChildren().add(createSymptomWatchlistCard());
        page.getChildren().add(createAIInsightsCard());
        page.getChildren().add(createDisclaimerBar());

        Platform.runLater(() -> {
            refreshLabValues();
            drawTrendChart();
        });
        return page;
    }

    // ============ HEADER (Log button REMOVED) ============
    private HBox createHeader() {
        HBox header = new HBox(18);
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane iconContainer = new StackPane();
        iconContainer.setMinSize(60, 60);
        iconContainer.setPrefSize(60, 60);
        Circle iconBg = new Circle(30);
        iconBg.setFill(Color.web(LIGHT_PINK));
        iconBg.setStroke(Color.web(BORDER_COLOR));
        Label icon = new Label("🩺");
        icon.setStyle("-fx-font-size: 26px;");
        iconContainer.getChildren().addAll(iconBg, icon);

        VBox titleBox = new VBox(4);
        Label tag = new Label("WOMEN'S WELLNESS");
        tag.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label title = new Label("Thyroid Tracker");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 32px; -fx-font-weight: bold;");
        Label subtitle = new Label("Keep hormone panels, symptoms and AI-personalized care insights in one place between endocrinology visits.");
        subtitle.setWrapText(true);
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(tag, title, subtitle);
        HBox.setHgrow(titleBox, Priority.ALWAYS);

        header.getChildren().addAll(iconContainer, titleBox);
        return header;
    }

    // ============ LATEST LAB CARD ============
    private VBox createLatestLabCard() {
        VBox card = createBaseCard();

        Label title = new Label("Latest lab entry");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");

        Label subtitle = new Label("Enter your lab values below. AI insights will update automatically.");
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
        subtitle.setWrapText(true);

        HBox inputRow = new HBox(16);

        VBox tshBox = createInputField("TSH (mIU/L)", "");
        tshField = (TextField) tshBox.getChildren().get(1);
        tshField.setPromptText("e.g. 2.4");

        VBox t3Box = createInputField("Free T3 (pg/mL)", "");
        t3Field = (TextField) t3Box.getChildren().get(1);
        t3Field.setPromptText("e.g. 3.2");

        VBox t4Box = createInputField("Free T4 (ng/dL)", "");
        t4Field = (TextField) t4Box.getChildren().get(1);
        t4Field.setPromptText("e.g. 1.3");

        HBox.setHgrow(tshBox, Priority.ALWAYS);
        HBox.setHgrow(t3Box, Priority.ALWAYS);
        HBox.setHgrow(t4Box, Priority.ALWAYS);

        inputRow.getChildren().addAll(tshBox, t3Box, t4Box);

        tshField.textProperty().addListener((o, a, b) -> onLabChange());
        t3Field.textProperty().addListener((o, a, b) -> onLabChange());
        t4Field.textProperty().addListener((o, a, b) -> onLabChange());

        VBox refBox = new VBox(10);
        tshValueLabel = new Label("-- mIU/L");
        t3ValueLabel = new Label("-- pg/mL");
        t4ValueLabel = new Label("-- ng/dL");
        tshBadge = createStatusBadge("--", "#f0f0f0", "#888888");
        t3Badge = createStatusBadge("--", "#f0f0f0", "#888888");
        t4Badge = createStatusBadge("--", "#f0f0f0", "#888888");

        refBox.getChildren().addAll(
                createRefRow("TSH reference 0.4 – 4.0", tshValueLabel, tshBadge),
                createRefRow("Free T3 reference 2.0 – 4.4", t3ValueLabel, t3Badge),
                createRefRow("Free T4 reference 0.8 – 1.8", t4ValueLabel, t4Badge)
        );

        card.getChildren().addAll(title, subtitle, inputRow, refBox);
        return card;
    }

    private VBox createInputField(String label, String defaultVal) {
        VBox box = new VBox(6);
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        TextField tf = new TextField(defaultVal);
        tf.setPrefHeight(42);
        tf.setStyle("-fx-background-color: white; -fx-background-radius: 15; "
                + "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1.5; -fx-border-radius: 15; "
                + "-fx-padding: 0 16; -fx-font-size: 14px; -fx-text-fill: " + TEXT_DARK + ";");
        box.getChildren().addAll(l, tf);
        return box;
    }

    private HBox createRefRow(String labelText, Label valueLabel, Label badge) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 18, 12, 18));
        row.setStyle("-fx-background-color: " + INPUT_BG + "; -fx-background-radius: 22; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 22; -fx-border-width: 1;");
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        valueLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        row.getChildren().addAll(lbl, spacer, valueLabel, badge);
        return row;
    }

    private Label createStatusBadge(String text, String bg, String fg) {
        Label badge = new Label(text);
        badge.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg
                + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 12;");
        return badge;
    }

    // ============ PANEL TREND CARD WITH TOOLTIP ============
    private VBox createPanelTrendCard() {
        VBox card = createBaseCard();
        card.setMinHeight(360);
        card.setPrefHeight(360);
        card.setMaxHeight(360);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(3);
        Label title = new Label("Panel trend");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        panelTrendSubtitle = new Label("Enter lab values to see your thyroid trend.");
        panelTrendSubtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
        panelTrendSubtitle.setWrapText(true);
        titleBox.getChildren().addAll(title, panelTrendSubtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        panelStatusBadge = new Label("No Data");
        updatePanelBadge("No Data");

        headerRow.getChildren().addAll(titleBox, spacer, panelStatusBadge);

        HBox legend = new HBox(20);
        legend.setAlignment(Pos.CENTER_LEFT);
        legend.getChildren().addAll(
            createLegendItem("TSH", LINE_TSH),
            createLegendItem("Free T3", LINE_T3),
            createLegendItem("Free T4", LINE_T4)
        );

        trendChartContainer = new Pane();
        trendChartContainer.setPrefHeight(230);
        trendChartContainer.setMinHeight(230);
        trendChartContainer.setMaxHeight(230);

        trendCanvas = new Canvas();
        trendCanvas.setHeight(230);
        trendCanvas.widthProperty().bind(trendChartContainer.widthProperty());
        trendCanvas.widthProperty().addListener((obs, o, n) -> drawTrendChart());

        trendTooltipBox = buildTrendTooltip();
        trendTooltipBox.setVisible(false);
        trendTooltipBox.setMouseTransparent(true);

        trendChartContainer.getChildren().addAll(trendCanvas, trendTooltipBox);

        trendChartContainer.setOnMouseMoved(e -> handleTrendHover(e.getX(), e.getY()));
        trendChartContainer.setOnMouseExited(e -> {
            FadeTransition ft = new FadeTransition(Duration.millis(120), trendTooltipBox);
            ft.setFromValue(1);
            ft.setToValue(0);
            ft.setOnFinished(ev -> trendTooltipBox.setVisible(false));
            ft.play();
        });

        VBox.setVgrow(trendChartContainer, Priority.NEVER);

        card.getChildren().addAll(headerRow, legend, trendChartContainer);
        return card;
    }

    private VBox buildTrendTooltip() {
        VBox box = new VBox(4);
        box.setPadding(new Insets(10, 14, 10, 14));
        box.setMaxWidth(200);
        box.setStyle(
            "-fx-background-color: " + TOOLTIP_BG + ";" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + ACCENT_PINK + ";" +
            "-fx-border-width: 1.5;" +
            "-fx-border-radius: 12;" +
            "-fx-effect: dropshadow(gaussian, rgba(94,18,48,0.45), 16, 0.2, 0, 5);"
        );
        return box;
    }

    private void handleTrendHover(double mx, double my) {
        double w = trendCanvas.getWidth(), h = trendCanvas.getHeight();
        if (w < 100 || h < 50) return;

        boolean allZero = true;
        for (double v : tshTrend) {
            if (v > 0) { allZero = false; break; }
        }
        if (allZero) {
            trendTooltipBox.setVisible(false);
            return;
        }

        double left = 45, right = 25;
        double plotW = w - left - right;
        int n = trendMonths.length;

        for (int i = 0; i < n; i++) {
            double px = left + (plotW * i / (n - 1));
            if (Math.abs(mx - px) < 25) {
                String month = trendMonths[i];
                double tshVal = (i < tshTrend.length) ? tshTrend[i] : 0;
                double t3Val = (i < t3Trend.length) ? t3Trend[i] : 0;
                double t4Val = (i < t4Trend.length) ? t4Trend[i] : 0;

                String now = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
                String time = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));

                trendTooltipBox.getChildren().clear();

                Label ttTitle = new Label("📈 " + month + " Panel");
                ttTitle.setStyle("-fx-text-fill: " + TOOLTIP_TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");

                Region sep = new Region();
                sep.setMinHeight(1);
                sep.setMaxHeight(1);
                sep.setStyle("-fx-background-color: rgba(255,255,255,0.15);");

                Label dateLabel = new Label("📅 " + now + " • " + time);
                dateLabel.setStyle("-fx-text-fill: " + TOOLTIP_SUBTEXT + "; -fx-font-size: 10px;");

                Label tshLabel = new Label("● TSH: " + String.format("%.2f", tshVal) + " mIU/L");
                tshLabel.setStyle("-fx-text-fill: #FF80AB; -fx-font-size: 11.5px; -fx-font-weight: bold;");

                Label t3Label = new Label("● Free T3: " + String.format("%.2f", t3Val) + " pg/mL");
                t3Label.setStyle("-fx-text-fill: #4DB6AC; -fx-font-size: 11.5px; -fx-font-weight: bold;");

                Label t4Label = new Label("● Free T4: " + String.format("%.2f", t4Val) + " ng/dL");
                t4Label.setStyle("-fx-text-fill: #FFB74D; -fx-font-size: 11.5px; -fx-font-weight: bold;");

                trendTooltipBox.getChildren().addAll(ttTitle, sep, dateLabel, tshLabel, t3Label, t4Label);

                double tooltipX = Math.min(mx + 15, w - 215);
                double tooltipY = Math.max(my - 130, 5);
                trendTooltipBox.setLayoutX(tooltipX);
                trendTooltipBox.setLayoutY(tooltipY);

                if (!trendTooltipBox.isVisible()) {
                    trendTooltipBox.setVisible(true);
                    FadeTransition ft = new FadeTransition(Duration.millis(180), trendTooltipBox);
                    ft.setFromValue(0);
                    ft.setToValue(1);
                    ft.play();
                }
                return;
            }
        }
        trendTooltipBox.setVisible(false);
    }

    private HBox createLegendItem(String label, String color) {
        HBox item = new HBox(6);
        item.setAlignment(Pos.CENTER_LEFT);
        Circle dot = new Circle(5);
        dot.setFill(Color.web(color));
        Label text = new Label(label);
        text.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        item.getChildren().addAll(dot, text);
        return item;
    }

    private void updatePanelBadge(String status) {
        String bg, fg;
        switch (status) {
            case "Hypothyroid":
                bg = LOW_ORANGE_BG; fg = LOW_ORANGE_TEXT; break;
            case "Hyperthyroid":
                bg = HIGH_RED_BG; fg = HIGH_RED_TEXT; break;
            case "Subclinical":
                bg = "#e3f2fd"; fg = "#1565c0"; break;
            case "No Data":
                bg = "#f0f0f0"; fg = "#888888"; break;
            default:
                bg = EUTHYROID_BG; fg = EUTHYROID_TEXT; break;
        }
        panelStatusBadge.setText(status);
        panelStatusBadge.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg
                + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 6 15; -fx-background-radius: 20;");
    }

    // ============ SYMPTOM WATCHLIST ============
    private VBox createSymptomWatchlistCard() {
        VBox card = createBaseCard();

        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Symptom watchlist");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        symptomLoader = createSmallLoader();
        headerRow.getChildren().addAll(title, symptomLoader);

        Label subtitle = new Label("Tap symptoms you feel today. AI updates severity and suggestion based on your lab values.");
        subtitle.setWrapText(true);
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);

        for (int i = 0; i < 3; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(33.33);
            cc.setHgrow(Priority.ALWAYS);
            cc.setFillWidth(true);
            grid.getColumnConstraints().add(cc);
        }

        symptomTiles.clear();
        for (int i = 0; i < symptomNames.length; i++) {
            SymptomTile tile = new SymptomTile(symptomNames[i]);
            tile.setOnToggle(this::onSymptomToggle);
            symptomTiles.add(tile);
            grid.add(tile.getNode(), i % 3, i / 3);
            GridPane.setHgrow(tile.getNode(), Priority.ALWAYS);
            GridPane.setFillWidth(tile.getNode(), true);
        }

        card.getChildren().addAll(headerRow, subtitle, grid);
        return card;
    }

    // ============ AI INSIGHTS CARD ============
    private VBox createAIInsightsCard() {
        VBox card = createBaseCard();

        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("AI care insights");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        insightsLoader = createSmallLoader();
        headerRow.getChildren().addAll(title, insightsLoader);

        Label subtitle = new Label("Personalized problems, solutions, lifestyle and diet based on your lab values and symptoms.");
        subtitle.setWrapText(true);
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(14);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(50);
            cc.setHgrow(Priority.ALWAYS);
            cc.setFillWidth(true);
            grid.getColumnConstraints().add(cc);
        }

        VBox problemsCard = createInsightSubCard("Detected concerns", "⚠", HIGH_RED_TEXT);
        problemsBox = (VBox) problemsCard.getChildren().get(1);

        VBox solutionsCard = createInsightSubCard("Doctor-aligned actions", "✔", NORMAL_GREEN_TEXT);
        solutionsBox = (VBox) solutionsCard.getChildren().get(1);

        VBox lifestyleCard = createInsightSubCard("Lifestyle guidance", "✦", ACCENT_PINK);
        lifestyleBox = (VBox) lifestyleCard.getChildren().get(1);

        VBox dietCard = createInsightSubCard("Diet guidance", "🌿", NORMAL_GREEN_TEXT);
        dietBox = (VBox) dietCard.getChildren().get(1);

        grid.add(problemsCard, 0, 0);
        grid.add(solutionsCard, 1, 0);
        grid.add(lifestyleCard, 0, 1);
        grid.add(dietCard, 1, 1);

        GridPane.setHgrow(problemsCard, Priority.ALWAYS);
        GridPane.setHgrow(solutionsCard, Priority.ALWAYS);
        GridPane.setHgrow(lifestyleCard, Priority.ALWAYS);
        GridPane.setHgrow(dietCard, Priority.ALWAYS);
        GridPane.setFillWidth(problemsCard, true);
        GridPane.setFillWidth(solutionsCard, true);
        GridPane.setFillWidth(lifestyleCard, true);
        GridPane.setFillWidth(dietCard, true);

        problemsBox.getChildren().add(createPlaceholderMsg("Enter lab values to see detected concerns."));
        solutionsBox.getChildren().add(createPlaceholderMsg("AI actions will appear after lab entry."));
        lifestyleBox.getChildren().add(createPlaceholderMsg("Lifestyle tips will show after analysis."));
        dietBox.getChildren().add(createPlaceholderMsg("Diet plan will show after analysis."));

        card.getChildren().addAll(headerRow, subtitle, grid);
        return card;
    }

    private VBox createPlaceholderMsg(String message) {
        VBox box = new VBox(8);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(15, 10, 15, 10));

        Label iconLabel = new Label("🤖");
        iconLabel.setStyle("-fx-font-size: 22px;");

        Label msgLabel = new Label(message);
        msgLabel.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px; -fx-text-alignment: center;");
        msgLabel.setWrapText(true);
        msgLabel.setTextAlignment(TextAlignment.CENTER);
        msgLabel.setMaxWidth(Double.MAX_VALUE);
        msgLabel.setAlignment(Pos.CENTER);

        box.getChildren().addAll(iconLabel, msgLabel);
        return box;
    }

    private VBox createInsightSubCard(String title, String iconEmoji, String iconColor) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(16, 18, 16, 18));
        box.setStyle("-fx-background-color: " + INPUT_BG + "; -fx-background-radius: 15; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 15; -fx-border-width: 1;");

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        Label icon = new Label(iconEmoji);
        icon.setStyle("-fx-text-fill: " + iconColor + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        Label t = new Label(title);
        t.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        header.getChildren().addAll(icon, t);

        VBox list = new VBox(8);
        box.getChildren().addAll(header, list);
        return box;
    }

    private HBox bulletLine(String icon, String text, String iconColor) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.TOP_LEFT);
        Label ic = new Label(icon);
        ic.setStyle("-fx-text-fill: " + iconColor + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-min-width: 18;");
        Label tx = new Label(text);
        tx.setWrapText(true);
        tx.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12.5px;");
        HBox.setHgrow(tx, Priority.ALWAYS);
        row.getChildren().addAll(ic, tx);
        return row;
    }

    // ============ DISCLAIMER ============
    private HBox createDisclaimerBar() {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(14, 20, 14, 20));
        bar.setStyle("-fx-background-color: " + WARNING_BG + "; -fx-background-radius: 12;");
        Label text = new Label("Never adjust thyroid medication doses from tracker trends alone "
                + "— dose changes need a lab-confirmed prescription from your doctor.");
        text.setStyle("-fx-text-fill: " + WARNING_TEXT + "; -fx-font-size: 12px;");
        text.setWrapText(true);
        HBox.setHgrow(text, Priority.ALWAYS);
        bar.getChildren().add(text);
        return bar;
    }

    // ============ ACTIONS ============
    private void onLabChange() {
        userHasInteracted = true;
        refreshLabValues();
        apiDebounceTimer.playFromStart();
        firebaseSaveTimer.playFromStart(); // ✅ Trigger Firebase save
    }

    private void onSymptomToggle() {
        userHasInteracted = true;
        apiDebounceTimer.playFromStart();
    }

    private boolean hasValidLabInput() {
        double tsh = parseDouble(tshField.getText());
        double t3 = parseDouble(t3Field.getText());
        double t4 = parseDouble(t4Field.getText());
        return tsh > 0 || t3 > 0 || t4 > 0;
    }

    // ✅ Save thyroid data to Firebase
    private void saveThyroidToFirebase() {
        if (!hasValidLabInput()) {
            System.out.println("⚠ No valid lab input to save");
            return;
        }

        String email = UserSession.getLoggedInEmail();
        if (email == null || email.trim().isEmpty()) {
            System.err.println("⚠ No logged-in patient email found. Cannot save thyroid data.");
            return;
        }

        double tsh = parseDouble(tshField.getText());
        double t3 = parseDouble(t3Field.getText());
        double t4 = parseDouble(t4Field.getText());

        String tshStr = tsh > 0 ? String.format("%.2f", tsh) : "";
        String t3Str = t3 > 0 ? String.format("%.2f", t3) : "";
        String t4Str = t4 > 0 ? String.format("%.2f", t4) : "";

        String tshStatus = getStatus(tsh, 0.4, 4.0);
        String t3Status = getStatus(t3, 2.0, 4.4);
        String t4Status = getStatus(t4, 0.8, 1.8);

        // Run in background thread to avoid blocking UI
        new Thread(() -> {
            boolean success = thyroidController.saveThyroidData(
                    email, tshStr, t3Str, t4Str, tshStatus, t3Status, t4Status
            );
            Platform.runLater(() -> {
                if (success) {
                    System.out.println("✓ Thyroid data synced to Firebase for: " + email);
                } else {
                    System.err.println("✗ Failed to sync thyroid data to Firebase");
                }
            });
        }).start();
    }

    private String getStatus(double value, double min, double max) {
        if (value <= 0) return "--";
        if (value < min) return "Low";
        if (value > max) return "High";
        return "Normal";
    }

    private void triggerAIFetches() {
        if (!userHasInteracted) return;

        if (!hasValidLabInput()) {
            Platform.runLater(() -> {
                problemsBox.getChildren().clear();
                problemsBox.getChildren().add(createPlaceholderMsg("Enter lab values to see detected concerns."));
                solutionsBox.getChildren().clear();
                solutionsBox.getChildren().add(createPlaceholderMsg("AI actions will appear after lab entry."));
                lifestyleBox.getChildren().clear();
                lifestyleBox.getChildren().add(createPlaceholderMsg("Lifestyle tips will show after analysis."));
                dietBox.getChildren().clear();
                dietBox.getChildren().add(createPlaceholderMsg("Diet plan will show after analysis."));

                tshTrend = new double[]{0, 0, 0, 0, 0, 0, 0, 0, 0};
                t3Trend = new double[]{0, 0, 0, 0, 0, 0, 0, 0, 0};
                t4Trend = new double[]{0, 0, 0, 0, 0, 0, 0, 0, 0};
                updatePanelBadge("No Data");
                panelTrendSubtitle.setText("Enter lab values to see your thyroid trend.");
                drawTrendChart();
            });
            return;
        }

        double tsh = parseDouble(tshField.getText());
        double t3 = parseDouble(t3Field.getText());
        double t4 = parseDouble(t4Field.getText());
        List<String> active = symptomTiles.stream()
                .filter(SymptomTile::isSelected)
                .map(t -> t.name)
                .collect(Collectors.toList());

        fetchInsights(tsh, t3, t4, active);
        fetchTrend(tsh, t3, t4);
        fetchSymptomAnalysis(tsh, t3, t4, active);
    }

    private void fetchInsights(double tsh, double t3, double t4, List<String> active) {
        Platform.runLater(() -> insightsLoader.setVisible(true));
        GroqThyroidService.getInsights(tsh, t3, t4, active)
            .thenAccept(ins -> Platform.runLater(() -> {
                problemsBox.getChildren().clear();
                for (String s : ins.problems) problemsBox.getChildren().add(bulletLine("⚠", s, HIGH_RED_TEXT));

                solutionsBox.getChildren().clear();
                for (String s : ins.solutions) solutionsBox.getChildren().add(bulletLine("✔", s, NORMAL_GREEN_TEXT));

                lifestyleBox.getChildren().clear();
                for (String s : ins.lifestyleTips) lifestyleBox.getChildren().add(bulletLine("✦", s, ACCENT_PINK));

                dietBox.getChildren().clear();
                for (String s : ins.dietTips) dietBox.getChildren().add(bulletLine("🌿", s, NORMAL_GREEN_TEXT));

                insightsLoader.setVisible(false);
            }))
            .exceptionally(ex -> {
                Platform.runLater(() -> insightsLoader.setVisible(false));
                return null;
            });
    }

    private void fetchTrend(double tsh, double t3, double t4) {
        GroqThyroidService.getTrend(tsh, t3, t4)
            .thenAccept(trend -> Platform.runLater(() -> {
                tshTrend = trend.tsh;
                t3Trend = trend.t3;
                t4Trend = trend.t4;
                trendMonths = trend.months;
                updatePanelBadge(trend.panelStatus);
                if (trend.panelNote != null && !trend.panelNote.isEmpty()) {
                    panelTrendSubtitle.setText(trend.panelNote);
                }
                drawTrendChart();
            }))
            .exceptionally(ex -> {
                Platform.runLater(this::drawTrendChart);
                return null;
            });
    }

    private void fetchSymptomAnalysis(double tsh, double t3, double t4, List<String> active) {
        Platform.runLater(() -> symptomLoader.setVisible(true));
        GroqThyroidService.analyzeSymptoms(tsh, t3, t4, active)
            .thenAccept(map -> Platform.runLater(() -> {
                for (SymptomTile tile : symptomTiles) {
                    GroqThyroidService.SymptomAnalysis sa = map.get(tile.name);
                    if (sa != null) {
                        tile.updateAnalysis(sa.severity, sa.suggestion);
                    }
                }
                symptomLoader.setVisible(false);
            }))
            .exceptionally(ex -> {
                Platform.runLater(() -> symptomLoader.setVisible(false));
                return null;
            });
    }

    private void refreshLabValues() {
        try {
            double tsh = parseDouble(tshField.getText());
            double t3 = parseDouble(t3Field.getText());
            double t4 = parseDouble(t4Field.getText());

            if (tsh > 0) {
                tshValueLabel.setText(String.format("%.1f mIU/L", tsh));
                updateBadge(tshBadge, tsh, 0.4, 4.0);
            } else {
                tshValueLabel.setText("-- mIU/L");
                setPlaceholderBadge(tshBadge);
            }

            if (t3 > 0) {
                t3ValueLabel.setText(String.format("%.1f pg/mL", t3));
                updateBadge(t3Badge, t3, 2.0, 4.4);
            } else {
                t3ValueLabel.setText("-- pg/mL");
                setPlaceholderBadge(t3Badge);
            }

            if (t4 > 0) {
                t4ValueLabel.setText(String.format("%.1f ng/dL", t4));
                updateBadge(t4Badge, t4, 0.8, 1.8);
            } else {
                t4ValueLabel.setText("-- ng/dL");
                setPlaceholderBadge(t4Badge);
            }
        } catch (Exception ignored) {}
    }

    private void setPlaceholderBadge(Label badge) {
        badge.setText("--");
        badge.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #888888"
                + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 12;");
    }

    private double parseDouble(String s) {
        try { return Double.parseDouble(s); } catch (Exception e) { return 0; }
    }

    private void updateBadge(Label badge, double value, double min, double max) {
        if (value < min) {
            badge.setText("Low");
            badge.setStyle("-fx-background-color: " + LOW_ORANGE_BG + "; -fx-text-fill: " + LOW_ORANGE_TEXT
                    + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 12;");
        } else if (value > max) {
            badge.setText("High");
            badge.setStyle("-fx-background-color: " + HIGH_RED_BG + "; -fx-text-fill: " + HIGH_RED_TEXT
                    + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 12;");
        } else {
            badge.setText("Normal");
            badge.setStyle("-fx-background-color: " + NORMAL_GREEN_BG + "; -fx-text-fill: " + NORMAL_GREEN_TEXT
                    + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 12;");
        }
    }

    // ============ TREND CHART ============
    private void drawTrendChart() {
        if (trendCanvas == null) return;
        double w = trendCanvas.getWidth();
        double h = trendCanvas.getHeight();
        if (w < 100 || h < 50) return;

        GraphicsContext gc = trendCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);

        boolean allZero = true;
        for (double v : tshTrend) {
            if (v > 0) { allZero = false; break; }
        }

        if (allZero) {
            gc.setFill(Color.web(TEXT_MUTED, 0.6));
            gc.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
            gc.fillText("No trend data yet. Enter lab values above to see your thyroid panel trend.", 45, h / 2);
            return;
        }

        double left = 45, right = 25, top = 20, bottom = 40;
        double plotW = w - left - right;
        double plotH = h - top - bottom;

        double maxV = 0;
        for (double v : tshTrend) if (v > maxV) maxV = v;
        for (double v : t3Trend) if (v > maxV) maxV = v;
        for (double v : t4Trend) if (v > maxV) maxV = v;
        if (maxV < 6) maxV = 6;
        maxV = Math.ceil(maxV);
        double minV = 0;

        gc.setFont(Font.font("Arial", 11));
        int steps = 4;
        for (int i = 0; i <= steps; i++) {
            double frac = (double) i / steps;
            double y = top + plotH * frac;
            double val = maxV - frac * (maxV - minV);
            gc.setStroke(Color.web(BORDER_COLOR));
            gc.setLineWidth(1);
            gc.setLineDashes(4, 4);
            gc.strokeLine(left, y, w - right, y);
            gc.setFill(Color.web(TEXT_MUTED));
            gc.fillText(String.valueOf((int) Math.round(val)), 15, y + 4);
        }
        gc.setLineDashes();

        int n = trendMonths.length;
        double[] xs = new double[n];
        for (int i = 0; i < n; i++) {
            xs[i] = left + (plotW * i / (n - 1));
            if (i == 0 || i == n / 4 || i == n / 2 || i == 3 * n / 4 || i == n - 1) {
                gc.setFill(Color.web(TEXT_MUTED));
                gc.fillText(trendMonths[i], xs[i] - 10, h - 12);
            }
        }

        drawLineWithPoints(gc, xs, tshTrend, minV, maxV, top, plotH, LINE_TSH);
        drawLineWithPoints(gc, xs, t3Trend, minV, maxV, top, plotH, LINE_T3);
        drawLineWithPoints(gc, xs, t4Trend, minV, maxV, top, plotH, LINE_T4);
    }

    private void drawLineWithPoints(GraphicsContext gc, double[] xs, double[] values,
                                     double minV, double maxV, double top, double plotH, String color) {
        int len = Math.min(xs.length, values.length);
        double[] ys = new double[len];
        for (int i = 0; i < len; i++) {
            double norm = (values[i] - minV) / (maxV - minV);
            ys[i] = top + plotH * (1 - norm);
        }
        gc.setStroke(Color.web(color));
        gc.setLineWidth(2.5);
        gc.beginPath();
        gc.moveTo(xs[0], ys[0]);
        for (int i = 1; i < len; i++) gc.lineTo(xs[i], ys[i]);
        gc.stroke();

        for (int i = 0; i < len; i++) {
            gc.setFill(Color.web(color));
            gc.fillOval(xs[i] - 4, ys[i] - 4, 8, 8);
            gc.setFill(Color.WHITE);
            gc.fillOval(xs[i] - 2, ys[i] - 2, 4, 4);
        }
    }

    // ============ BASE CARD ============
    private VBox createBaseCard() {
        VBox card = new VBox(16);
        card.setPadding(new Insets(28));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
            "-fx-background-color: " + CARD_BG + ";" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 1.5;" +
            "-fx-border-radius: 18;" +
            "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.05), 15, 0.1, 0, 4);"
        );
        return card;
    }

    private ProgressIndicator createSmallLoader() {
        ProgressIndicator pi = new ProgressIndicator();
        pi.setPrefSize(16, 16);
        pi.setMaxSize(16, 16);
        pi.setVisible(false);
        pi.setStyle("-fx-accent: " + ACCENT_PINK + ";");
        return pi;
    }

    // ============ SYMPTOM TILE ============
    private class SymptomTile {
        final String name;
        private boolean selected = false;
        private VBox node;
        private Label nameLabel, statusLabel, severityBadge;
        private Runnable onToggle;

        SymptomTile(String name) {
            this.name = name;
            build();
        }

        private void build() {
            node = new VBox(6);
            node.setPadding(new Insets(14, 18, 14, 18));
            node.setMaxWidth(Double.MAX_VALUE);
            node.setMinHeight(78);

            HBox topRow = new HBox(8);
            topRow.setAlignment(Pos.CENTER_LEFT);
            nameLabel = new Label(name);
            nameLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            severityBadge = new Label("--");
            severityBadge.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #888888"
                    + "; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 10; -fx-background-radius: 10;");

            topRow.getChildren().addAll(nameLabel, spacer, severityBadge);

            statusLabel = new Label("Tap to log this symptom.");
            statusLabel.setWrapText(true);
            statusLabel.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");

            node.getChildren().addAll(topRow, statusLabel);
            applyStyle();

            node.setOnMouseClicked(e -> {
                selected = !selected;
                applyStyle();
                if (onToggle != null) onToggle.run();
            });
        }

        private void applyStyle() {
            if (selected) {
                node.setStyle("-fx-background-color: " + LIGHT_PINK + "; -fx-background-radius: 15; "
                        + "-fx-border-color: " + ACCENT_PINK + "; -fx-border-radius: 15; -fx-border-width: 1.5; -fx-cursor: hand;");
            } else {
                node.setStyle("-fx-background-color: " + INPUT_BG + "; -fx-background-radius: 15; "
                        + "-fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 15; -fx-border-width: 1; -fx-cursor: hand;");
            }
        }

        void updateAnalysis(String severity, String suggestion) {
            severityBadge.setText(severity);
            String bg, fg;
            switch (severity) {
                case "Severe":
                    bg = HIGH_RED_BG; fg = HIGH_RED_TEXT; break;
                case "Moderate":
                    bg = LOW_ORANGE_BG; fg = LOW_ORANGE_TEXT; break;
                case "Mild":
                    bg = "#fff8e1"; fg = "#f57f17"; break;
                default:
                    bg = NORMAL_GREEN_BG; fg = NORMAL_GREEN_TEXT; break;
            }
            severityBadge.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg
                    + "; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 10; -fx-background-radius: 10;");
            statusLabel.setText(suggestion);
        }

        boolean isSelected() { return selected; }
        void setOnToggle(Runnable r) { this.onToggle = r; }
        VBox getNode() { return node; }
    }
}
