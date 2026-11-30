
package com.core2web.view.patient;
import javafx.animation.PauseTransition;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.core2web.services.ai_services.GroqPCOSService;
import com.core2web.services.ai_services.GroqPCOSService.MealItem;

public class PCOSCarePage {

    // ============ THEME COLORS ============
    private static final String PAGE_BG = "#f8dbe3";
    private static final String CARD_BG = "#FFFFFF";
    private static final String TEXT_DARK = "#170b23";
    private static final String TEXT_MUTED = "#855065";
    private static final String ACCENT_PINK = "#b7135b";
    private static final String BORDER_COLOR = "#f3c2cd";
    private static final String LIGHT_PINK = "#fdecee";
    private static final String LOW_RISK = "#00796b";
    private static final String MOD_RISK = "#e65100";
    private static final String HIGH_RISK = "#d32f2f";
    private static final String IMPROVING_BG = "#e0f2f1";
    private static final String STABLE_BG = "#e3f2fd";
    private static final String WORSENING_BG = "#fce4ec";
    private static final String WARNING_BG = "#fff3e0";
    private static final String WARNING_TEXT = "#e65100";

    // Maroon tooltip theme
    private static final String TOOLTIP_BG = "#5E1230";
    private static final String TOOLTIP_BG_DARK = "#3D0B1F";
    private static final String TOOLTIP_TEXT = "#FFFFFF";
    private static final String TOOLTIP_SUBTEXT = "#F3C2CD";

    private final Runnable backCallback;
    private final List<CheckItem> symptomChecks = new ArrayList<>();

    private final PauseTransition apiDebounceTimer = new PauseTransition(Duration.millis(800));

    // Risk meter
    private Label riskScoreLabel, riskLevelLabel, symptomCountLabel;
    private Canvas riskDonutCanvas;
    private StackPane donutStack;
    private VBox riskTooltipBox;

    // Trend chart
    private Canvas trendCanvas;
    private Pane trendChartContainer;
    private Label trendBadgeLabel;
    private VBox trendTooltipBox;
    private double[] trendScores = {0, 0, 0, 0, 0, 0};
    private String[] trendMonths = {"Apr", "May", "Jun", "Jul", "Aug", "Sep"};
    private String trendDirection = "No Data";

    // Bottom 3 cards
    private VBox lifestyleListBox;
    private VBox dietListBox;
    private VBox plateListBox;

    private VBox lifestylePlaceholder, dietPlaceholder, platePlaceholder;

    private ProgressIndicator lifestyleLoader, dietLoader, plateLoader;

    private boolean userHasInteracted = false;

    public PCOSCarePage(Runnable backCallback) {
        this.backCallback = backCallback;
        this.apiDebounceTimer.setOnFinished(event -> triggerAIFetches());
    }

    public VBox getView() {
        VBox page = new VBox(25);
        page.setPadding(new Insets(32, 35, 45, 35));
        page.setFillWidth(true);
        page.setMaxWidth(Double.MAX_VALUE);
        page.setStyle("-fx-background-color: " + PAGE_BG + ";");

        page.getChildren().add(createHeader());
        page.getChildren().add(createSymptomAndRiskRow());
        page.getChildren().add(createRiskTrendCard());
        page.getChildren().add(createBottomThreeCards());
        page.getChildren().add(createDisclaimerBar());

        Platform.runLater(() -> {
            refreshRisk();
            drawTrendChart();
        });
        return page;
    }

    // ============ HEADER ============
    private HBox createHeader() {
        HBox header = new HBox(18);
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane iconContainer = new StackPane();
        iconContainer.setMinSize(60, 60);
        iconContainer.setPrefSize(60, 60);
        Circle iconBg = new Circle(30);
        iconBg.setFill(Color.web(LIGHT_PINK));
        iconBg.setStroke(Color.web(BORDER_COLOR));
        Label icon = new Label("⌁");
        icon.setStyle("-fx-text-fill: " + ACCENT_PINK + "; -fx-font-size: 34px; -fx-font-weight: bold;");
        iconContainer.getChildren().addAll(iconBg, icon);

        VBox titleBox = new VBox(4);
        Label tag = new Label("WOMEN'S WELLNESS");
        tag.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label title = new Label("PMOS Tracker");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 32px; -fx-font-weight: bold;");
        Label subtitle = new Label("Track pmos symptoms, watch your risk trend, and follow AI-personalized lifestyle and diet guidance.");
        subtitle.setWrapText(true);
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(tag, title, subtitle);
        HBox.setHgrow(titleBox, Priority.ALWAYS);

        header.getChildren().addAll(iconContainer, titleBox);
        return header;
    }

    // ============ SYMPTOM + RISK ROW ============
    private HBox createSymptomAndRiskRow() {
        HBox row = new HBox(24);
        row.setAlignment(Pos.TOP_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);

        VBox symptomCard = createSymptomCard();
        VBox riskCard = createRiskMeterCard();

        symptomCard.setMinWidth(0);
        riskCard.setMinWidth(0);

        HBox.setHgrow(symptomCard, Priority.SOMETIMES);
        HBox.setHgrow(riskCard, Priority.SOMETIMES);

        symptomCard.prefWidthProperty().bind(row.widthProperty().multiply(0.63));
        riskCard.prefWidthProperty().bind(row.widthProperty().multiply(0.35));

        row.getChildren().addAll(symptomCard, riskCard);
        return row;
    }

    private VBox createSymptomCard() {
        VBox card = createBaseCard();

        Label title = new Label("Symptom check-in");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        Label subtitle = new Label("Tick what you felt today. AI suggestions update automatically after you select symptoms.");
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
        subtitle.setWrapText(true);
        VBox headingBox = new VBox(5, title, subtitle);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(11);
        grid.setMaxWidth(Double.MAX_VALUE);

        String[] symptoms = {
            "Irregular periods", "Acne or oily skin",
            "Hair thinning", "Excess facial hair",
            "Weight gain around waist", "Sugar cravings",
            "Fatigue", "Mood swings",
            "Dark skin patches"
        };

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c1.setHgrow(Priority.ALWAYS);
        c1.setFillWidth(true);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        c2.setHgrow(Priority.ALWAYS);
        c2.setFillWidth(true);
        grid.getColumnConstraints().addAll(c1, c2);

        symptomChecks.clear();
        for (int i = 0; i < symptoms.length; i++) {
            CheckItem item = new CheckItem(symptoms[i]);
            item.setOnToggle(this::onSymptomToggle);
            symptomChecks.add(item);
            grid.add(item.getNode(), i % 2, i / 2);
            GridPane.setHgrow(item.getNode(), Priority.ALWAYS);
            GridPane.setFillWidth(item.getNode(), true);
        }

        card.getChildren().addAll(headingBox, grid);
        return card;
    }

    // ============ RISK METER CARD WITH MAROON TOOLTIP ============
    private VBox createRiskMeterCard() {
        VBox card = createBaseCard();
        card.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Risk meter");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");

        donutStack = new StackPane();
        donutStack.setPrefHeight(250);
        donutStack.setAlignment(Pos.CENTER);

        riskDonutCanvas = new Canvas(230, 230);

        VBox centerBox = new VBox(2);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setMouseTransparent(true);

        riskScoreLabel = new Label("8");
        riskScoreLabel.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 44px; -fx-font-weight: bold;");

        riskLevelLabel = new Label("Low risk");
        riskLevelLabel.setStyle("-fx-text-fill: " + LOW_RISK + "; -fx-font-size: 14px; -fx-font-weight: bold;");

        centerBox.getChildren().addAll(riskScoreLabel, riskLevelLabel);

        // ---- MAROON TOOLTIP for Risk Meter ----
        riskTooltipBox = buildRiskTooltip();
        riskTooltipBox.setVisible(false);
        riskTooltipBox.setMouseTransparent(true);
        
        // IMPORTANT: prevent StackPane from stretching the tooltip vertically
        riskTooltipBox.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        StackPane.setAlignment(riskTooltipBox, Pos.TOP_CENTER);
        StackPane.setMargin(riskTooltipBox, new Insets(8, 0, 0, 0));

        donutStack.getChildren().addAll(riskDonutCanvas, centerBox, riskTooltipBox);

        // Hover events
        donutStack.setOnMouseEntered(e -> {
            updateRiskTooltipContent();
            riskTooltipBox.setVisible(true);

            FadeTransition ft = new FadeTransition(Duration.millis(200), riskTooltipBox);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();

            ScaleTransition st = new ScaleTransition(Duration.millis(250), riskDonutCanvas);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });
        donutStack.setOnMouseExited(e -> {
            FadeTransition ft = new FadeTransition(Duration.millis(150), riskTooltipBox);
            ft.setFromValue(1);
            ft.setToValue(0);
            ft.setOnFinished(ev -> riskTooltipBox.setVisible(false));
            ft.play();

            ScaleTransition st = new ScaleTransition(Duration.millis(250), riskDonutCanvas);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });

        symptomCountLabel = new Label("0 of 9 symptoms reported today.\nRisk is indicative, not a diagnosis.");
        symptomCountLabel.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12.5px; -fx-text-alignment: center;");
        symptomCountLabel.setWrapText(true);
        symptomCountLabel.setTextAlignment(TextAlignment.CENTER);
        symptomCountLabel.setAlignment(Pos.CENTER);
        symptomCountLabel.setMaxWidth(Double.MAX_VALUE);

        Label disclaimer = new Label("⚕ Consult a qualified doctor for medical diagnosis.");
        disclaimer.setWrapText(true);
        disclaimer.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 11px; -fx-text-alignment: center;");
        disclaimer.setAlignment(Pos.CENTER);
        disclaimer.setMaxWidth(Double.MAX_VALUE);

        card.getChildren().addAll(title, donutStack, symptomCountLabel, disclaimer);
        return card;
    }

    // Build maroon tooltip for risk meter
    private VBox buildRiskTooltip() {
        VBox box = new VBox(3);
        box.setPadding(new Insets(8, 12, 8, 12));
        box.setMaxWidth(170);
        box.setMinWidth(Region.USE_PREF_SIZE);
        box.setMaxHeight(Region.USE_PREF_SIZE);
        box.setPrefHeight(Region.USE_COMPUTED_SIZE);
        box.setStyle(
            "-fx-background-color: " + TOOLTIP_BG + ";" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: " + ACCENT_PINK + ";" +
            "-fx-border-width: 1.2;" +
            "-fx-border-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(94,18,48,0.35), 12, 0.15, 0, 4);"
        );
        return box;
    }

    // Update risk tooltip content dynamically
    private void updateRiskTooltipContent() {
        riskTooltipBox.getChildren().clear();

        int score = calculateRisk();
        String level = getRiskLevel(score);
        int checked = countChecked();
        List<String> active = getActiveSymptoms();
        String now = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM"));
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));

        Label titleLabel = new Label("📊 Risk Analysis");
        titleLabel.setStyle("-fx-text-fill: " + TOOLTIP_TEXT + "; -fx-font-size: 11px; -fx-font-weight: bold;");

        Region sep = new Region();
        sep.setMinHeight(1);
        sep.setMaxHeight(1);
        sep.setPrefWidth(140);
        sep.setStyle("-fx-background-color: rgba(255,255,255,0.15);");

        Label dateTimeLabel = new Label("📅 " + now + " • " + time);
        dateTimeLabel.setStyle("-fx-text-fill: " + TOOLTIP_SUBTEXT + "; -fx-font-size: 9.5px;");

        String riskColor = score <= 29 ? "#4DB6AC" : (score <= 59 ? "#FFB74D" : "#EF5350");
        Label scoreLabel = new Label("Risk: " + score + "%");
        scoreLabel.setStyle("-fx-text-fill: " + riskColor + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        Label levelLabel = new Label(level);
        levelLabel.setStyle("-fx-text-fill: " + TOOLTIP_TEXT + "; -fx-font-size: 10px;");

        Label countLabel = new Label(checked + "/" + symptomChecks.size() + " symptoms");
        countLabel.setStyle("-fx-text-fill: " + TOOLTIP_SUBTEXT + "; -fx-font-size: 9.5px;");

        riskTooltipBox.getChildren().addAll(titleLabel, sep, dateTimeLabel, scoreLabel, levelLabel, countLabel);

        if (!active.isEmpty()) {
            Region sep2 = new Region();
            sep2.setMinHeight(1);
            sep2.setMaxHeight(1);
            sep2.setStyle("-fx-background-color: rgba(255,255,255,0.1);");
            riskTooltipBox.getChildren().add(sep2);

            for (String s : active) {
                Label sympItem = new Label("• " + s);
                sympItem.setStyle("-fx-text-fill: " + TOOLTIP_TEXT + "; -fx-font-size: 9.5px;");
                riskTooltipBox.getChildren().add(sympItem);
            }
        }
    }

    // ============ RISK TREND CARD WITH MAROON TOOLTIP ============
    private VBox createRiskTrendCard() {
        VBox card = createBaseCard();
        card.setMinHeight(340);
        card.setPrefHeight(340);
        card.setMaxHeight(340);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(3);
        Label title = new Label("Risk trend");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        Label sub = new Label("Six-month movement based on your logs and AI analysis.");
        sub.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
        titleBox.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        trendBadgeLabel = new Label("No Data");
        updateTrendBadge("No Data");

        headerRow.getChildren().addAll(titleBox, spacer, trendBadgeLabel);

        trendChartContainer = new Pane();
        trendChartContainer.setPrefHeight(240);
        trendChartContainer.setMinHeight(240);
        trendChartContainer.setMaxHeight(240);

        trendCanvas = new Canvas();
        trendCanvas.setHeight(240);
        trendCanvas.widthProperty().bind(trendChartContainer.widthProperty());
        trendCanvas.widthProperty().addListener((obs, o, n) -> drawTrendChart());

        // ---- MAROON TOOLTIP for Trend ----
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

        card.getChildren().addAll(headerRow, trendChartContainer);
        return card;
    }

    private VBox buildTrendTooltip() {
        VBox box = new VBox(5);
        box.setPadding(new Insets(12, 16, 12, 16));
        box.setMaxWidth(220);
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

        double left = 55, right = 25, top = 25;
        double plotW = w - left - right;
        int n = trendScores.length;

        boolean allZero = true;
        for (double v : trendScores) {
            if (v > 0) { allZero = false; break; }
        }
        if (allZero) {
            trendTooltipBox.setVisible(false);
            return;
        }

        for (int i = 0; i < n; i++) {
            double px = left + (plotW * i / (n - 1));
            if (Math.abs(mx - px) < 28) {
                String month = (i < trendMonths.length) ? trendMonths[i] : "";
                double val = trendScores[i];
                String level = val <= 29 ? "Low" : (val <= 59 ? "Moderate" : "High");
                String riskColor = val <= 29 ? "#4DB6AC" : (val <= 59 ? "#FFB74D" : "#EF5350");

                String now = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
                String time = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));

                // Change in risk
                String changeText = "";
                if (i > 0 && trendScores[i - 1] > 0) {
                    double diff = val - trendScores[i - 1];
                    if (diff > 0) changeText = "▲ +" + String.format("%.0f", diff) + "% from " + trendMonths[i - 1];
                    else if (diff < 0) changeText = "▼ " + String.format("%.0f", diff) + "% from " + trendMonths[i - 1];
                    else changeText = "— No change from " + trendMonths[i - 1];
                }

                // Build tooltip content
                trendTooltipBox.getChildren().clear();

                Label ttTitle = new Label("📈 " + month + " Risk Data");
                ttTitle.setStyle("-fx-text-fill: " + TOOLTIP_TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");

                Region sep = new Region();
                sep.setMinHeight(1);
                sep.setMaxHeight(1);
                sep.setStyle("-fx-background-color: rgba(255,255,255,0.15);");

                Label dateLabel = new Label("📅 " + now + "  🕐 " + time);
                dateLabel.setStyle("-fx-text-fill: " + TOOLTIP_SUBTEXT + "; -fx-font-size: 10.5px;");

                Label scoreLabel = new Label("Risk: " + String.format("%.0f", val) + "%");
                scoreLabel.setStyle("-fx-text-fill: " + riskColor + "; -fx-font-size: 16px; -fx-font-weight: bold;");

                Label levelLabel = new Label("Level: " + level + " risk");
                levelLabel.setStyle("-fx-text-fill: " + TOOLTIP_TEXT + "; -fx-font-size: 11.5px;");

                trendTooltipBox.getChildren().addAll(ttTitle, sep, dateLabel, scoreLabel, levelLabel);

                if (!changeText.isEmpty()) {
                    String changeColor = changeText.startsWith("▲") ? "#EF5350" : (changeText.startsWith("▼") ? "#4DB6AC" : TOOLTIP_SUBTEXT);
                    Label changeLabel = new Label(changeText);
                    changeLabel.setStyle("-fx-text-fill: " + changeColor + "; -fx-font-size: 11px; -fx-font-weight: bold;");
                    trendTooltipBox.getChildren().add(changeLabel);
                }

                // Trend direction
                Label trendLabel = new Label("Trend: " + trendDirection);
                trendLabel.setStyle("-fx-text-fill: " + TOOLTIP_SUBTEXT + "; -fx-font-size: 10.5px;");
                trendTooltipBox.getChildren().add(trendLabel);

                // Position tooltip
                double tooltipX = Math.min(mx + 15, w - 235);
                double tooltipY = Math.max(my - 120, 5);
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

    // ============ BOTTOM 3 CARDS ============
    private HBox createBottomThreeCards() {
        HBox row = new HBox(24);
        row.setAlignment(Pos.TOP_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);

        VBox lifestyle = createLifestyleCard();
        VBox diet = createDietCard();
        VBox plate = createSamplePlateCard();

        lifestyle.setMinWidth(0);
        diet.setMinWidth(0);
        plate.setMinWidth(0);

        lifestyle.prefWidthProperty().bind(row.widthProperty().subtract(48).divide(3));
        diet.prefWidthProperty().bind(row.widthProperty().subtract(48).divide(3));
        plate.prefWidthProperty().bind(row.widthProperty().subtract(48).divide(3));

        HBox.setHgrow(lifestyle, Priority.ALWAYS);
        HBox.setHgrow(diet, Priority.ALWAYS);
        HBox.setHgrow(plate, Priority.ALWAYS);

        row.getChildren().addAll(lifestyle, diet, plate);
        return row;
    }

    private VBox createLifestyleCard() {
        VBox card = createBaseCard();
        card.setMinHeight(200);

        Label title = new Label("Lifestyle suggestions");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 18px; -fx-font-weight: bold;");

        lifestyleLoader = createSmallLoader();
        HBox titleRow = new HBox(10, title, lifestyleLoader);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        lifestyleListBox = new VBox(10);
        lifestylePlaceholder = createPlaceholderBox("Select symptoms above to get AI-powered lifestyle tips.");
        lifestyleListBox.getChildren().add(lifestylePlaceholder);

        card.getChildren().addAll(titleRow, lifestyleListBox);
        return card;
    }

    private VBox createDietCard() {
        VBox card = createBaseCard();
        card.setMinHeight(200);

        Label title = new Label("Diet guidance");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 18px; -fx-font-weight: bold;");

        dietLoader = createSmallLoader();
        HBox titleRow = new HBox(10, title, dietLoader);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        dietListBox = new VBox(10);
        dietPlaceholder = createPlaceholderBox("Select symptoms above to get AI-powered diet guidance.");
        dietListBox.getChildren().add(dietPlaceholder);

        card.getChildren().addAll(titleRow, dietListBox);
        return card;
    }

    private VBox createSamplePlateCard() {
        VBox card = createBaseCard();
        card.setMinHeight(200);

        Label title = new Label("Sample day plate");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 18px; -fx-font-weight: bold;");

        plateLoader = createSmallLoader();
        HBox titleRow = new HBox(10, title, plateLoader);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        plateListBox = new VBox(10);
        platePlaceholder = createPlaceholderBox("Select symptoms above to get a personalized meal plan.");
        plateListBox.getChildren().add(platePlaceholder);

        card.getChildren().addAll(titleRow, plateListBox);
        return card;
    }

    private VBox createPlaceholderBox(String message) {
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30, 15, 30, 15));
        box.setStyle("-fx-background-color: " + LIGHT_PINK + "; -fx-background-radius: 14;");

        Label iconLabel = new Label("🤖");
        iconLabel.setStyle("-fx-font-size: 32px;");

        Label msgLabel = new Label(message);
        msgLabel.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px; -fx-text-alignment: center;");
        msgLabel.setWrapText(true);
        msgLabel.setTextAlignment(TextAlignment.CENTER);
        msgLabel.setMaxWidth(Double.MAX_VALUE);
        msgLabel.setAlignment(Pos.CENTER);

        box.getChildren().addAll(iconLabel, msgLabel);
        return box;
    }

    private HBox createDisclaimerBar() {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(14, 20, 14, 20));
        bar.setStyle("-fx-background-color: " + WARNING_BG + "; -fx-background-radius: 12;");

        Label warnIcon = new Label("⚠");
        warnIcon.setStyle("-fx-font-size: 18px;");

        Label text = new Label("HerHealth risk scores are educational estimates from your own logs. "
                + "Always confirm with your gynecologist or endocrinologist before changing treatment.");
        text.setStyle("-fx-text-fill: " + WARNING_TEXT + "; -fx-font-size: 12px;");
        text.setWrapText(true);
        HBox.setHgrow(text, Priority.ALWAYS);
        bar.getChildren().addAll(warnIcon, text);
        return bar;
    }

    // ============ HELPERS ============
    private HBox createBulletItem(String icon, String text, String iconColor) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.TOP_LEFT);
        row.setPadding(new Insets(6, 10, 6, 10));
        row.setStyle("-fx-background-color: #FDFAFC; -fx-background-radius: 10;");

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-text-fill: " + iconColor + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-min-width: 22;");
        Label textLabel = new Label(text);
        textLabel.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
        textLabel.setWrapText(true);
        HBox.setHgrow(textLabel, Priority.ALWAYS);
        row.getChildren().addAll(iconLabel, textLabel);
        return row;
    }

    private HBox createMealItem(String type, String meal) {
        HBox row = new HBox(13);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(11, 14, 11, 14));
        row.setStyle("-fx-background-color: #FDF7F9; -fx-background-radius: 15; "
                + "-fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 15;");

        Label icon = new Label("🍴");
        icon.setStyle("-fx-font-size: 17px;");

        VBox txt = new VBox(2);
        Label typeLabel = new Label(type);
        typeLabel.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 11px;");
        Label mealLabel = new Label(meal);
        mealLabel.setWrapText(true);
        mealLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        txt.getChildren().addAll(typeLabel, mealLabel);
        HBox.setHgrow(txt, Priority.ALWAYS);
        row.getChildren().addAll(icon, txt);
        return row;
    }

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
            "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.06), 18, 0.12, 0, 5);"
        );
        return card;
    }

    private ProgressIndicator createSmallLoader() {
        ProgressIndicator pi = new ProgressIndicator();
        pi.setPrefSize(18, 18);
        pi.setMaxSize(18, 18);
        pi.setVisible(false);
        pi.setStyle("-fx-accent: " + ACCENT_PINK + ";");
        return pi;
    }

    private void updateTrendBadge(String direction) {
        String bg, fg;
        switch (direction) {
            case "Improving":
                bg = IMPROVING_BG; fg = LOW_RISK; break;
            case "Worsening":
                bg = WORSENING_BG; fg = HIGH_RISK; break;
            case "No Data":
                bg = "#f0f0f0"; fg = "#888888"; break;
            default:
                bg = STABLE_BG; fg = "#1565c0"; break;
        }
        trendBadgeLabel.setText(direction);
        trendBadgeLabel.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg
                + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 6 15; -fx-background-radius: 20;");
    }

    // ============ ACTIONS ============
    private void onSymptomToggle() {
        userHasInteracted = true;
        refreshRisk();
        apiDebounceTimer.playFromStart();
    }

    private void triggerAIFetches() {
        if (!userHasInteracted) return;
        if (countChecked() == 0) {
            Platform.runLater(() -> {
                lifestyleListBox.getChildren().clear();
                lifestyleListBox.getChildren().add(createPlaceholderBox("Select symptoms above to get AI-powered lifestyle tips."));
                dietListBox.getChildren().clear();
                dietListBox.getChildren().add(createPlaceholderBox("Select symptoms above to get AI-powered diet guidance."));
                plateListBox.getChildren().clear();
                plateListBox.getChildren().add(createPlaceholderBox("Select symptoms above to get a personalized meal plan."));
                trendScores = new double[]{0, 0, 0, 0, 0, 0};
                trendDirection = "No Data";
                updateTrendBadge("No Data");
                drawTrendChart();
            });
            return;
        }
        fetchAISuggestions();
        fetchAITrend();
    }

    private void refreshRisk() {
        int score = calculateRisk();
        String level = getRiskLevel(score);
        int checked = countChecked();
        String color = score <= 29 ? LOW_RISK : (score <= 59 ? MOD_RISK : HIGH_RISK);
        riskScoreLabel.setText(String.valueOf(score));
        riskLevelLabel.setText(level);
        riskLevelLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 15px; -fx-font-weight: bold;");
        symptomCountLabel.setText(checked + " of " + symptomChecks.size() + " symptoms reported today.\nRisk is indicative, not a diagnosis.");
        drawRiskDonut(score);
    }

    private int calculateRisk() {
        int total = 0;
        int[] weights = {18, 8, 10, 13, 15, 8, 8, 7, 13};
        for (int i = 0; i < symptomChecks.size(); i++) {
            if (symptomChecks.get(i).isChecked()) total += weights[i];
        }
        return Math.min(95, 8 + (int) Math.round(total * 0.87));
    }

    private String getRiskLevel(int score) {
        if (score <= 29) return "Low risk";
        if (score <= 59) return "Moderate risk";
        return "High risk";
    }

    private int countChecked() {
        int c = 0;
        for (CheckItem ci : symptomChecks) if (ci.isChecked()) c++;
        return c;
    }

    private List<String> getActiveSymptoms() {
        return symptomChecks.stream()
                .filter(CheckItem::isChecked)
                .map(ci -> ci.label)
                .collect(Collectors.toList());
    }

    // ============ AI FETCH - SUGGESTIONS ============
    private void fetchAISuggestions() {
        int score = calculateRisk();
        String level = getRiskLevel(score);
        List<String> active = getActiveSymptoms();

        Platform.runLater(() -> {
            lifestyleLoader.setVisible(true);
            dietLoader.setVisible(true);
            plateLoader.setVisible(true);
        });

        GroqPCOSService.getAISuggestions(active, score, level)
            .thenAccept(suggestions -> Platform.runLater(() -> {
                lifestyleListBox.getChildren().clear();
                for (String tip : suggestions.lifestyleTips) {
                    HBox item = createBulletItem("✦", tip, ACCENT_PINK);
                    FadeTransition ft = new FadeTransition(Duration.millis(400), item);
                    ft.setFromValue(0);
                    ft.setToValue(1);
                    ft.play();
                    lifestyleListBox.getChildren().add(item);
                }
                lifestyleLoader.setVisible(false);

                dietListBox.getChildren().clear();
                for (String tip : suggestions.dietTips) {
                    HBox item = createBulletItem("🌿", tip, LOW_RISK);
                    FadeTransition ft = new FadeTransition(Duration.millis(400), item);
                    ft.setFromValue(0);
                    ft.setToValue(1);
                    ft.play();
                    dietListBox.getChildren().add(item);
                }
                dietLoader.setVisible(false);

                plateListBox.getChildren().clear();
                for (MealItem meal : suggestions.plateSuggestions) {
                    HBox item = createMealItem(meal.mealType, meal.mealDesc);
                    FadeTransition ft = new FadeTransition(Duration.millis(400), item);
                    ft.setFromValue(0);
                    ft.setToValue(1);
                    ft.play();
                    plateListBox.getChildren().add(item);
                }
                plateLoader.setVisible(false);
            }))
            .exceptionally(ex -> {
                Platform.runLater(() -> {
                    lifestyleLoader.setVisible(false);
                    dietLoader.setVisible(false);
                    plateLoader.setVisible(false);
                });
                return null;
            });
    }

    // ============ AI FETCH - TREND ============
    private void fetchAITrend() {
        int score = calculateRisk();
        List<String> active = getActiveSymptoms();

        GroqPCOSService.getRiskTrend(active, score)
            .thenAccept(trend -> Platform.runLater(() -> {
                trendScores = trend.scores;
                trendMonths = trend.months;
                trendDirection = trend.trendDirection;
                updateTrendBadge(trendDirection);
                drawTrendChart();
            }))
            .exceptionally(ex -> {
                Platform.runLater(this::drawTrendChart);
                return null;
            });
    }

    // ============ CHARTS ============
    private void drawRiskDonut(int score) {
        if (riskDonutCanvas == null) return;
        GraphicsContext gc = riskDonutCanvas.getGraphicsContext2D();
        double w = riskDonutCanvas.getWidth(), h = riskDonutCanvas.getHeight();
        gc.clearRect(0, 0, w, h);

        double arcSize = 180, x = (w - arcSize) / 2, y = (h - arcSize) / 2;

        gc.setLineWidth(22);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setStroke(Color.web(BORDER_COLOR, 0.5));
        gc.strokeArc(x, y, arcSize, arcSize, 90, -360, ArcType.OPEN);

        String color = score <= 29 ? LOW_RISK : (score <= 59 ? MOD_RISK : HIGH_RISK);
        gc.setLineWidth(22);
        gc.setStroke(Color.web(color));
        gc.strokeArc(x, y, arcSize, arcSize, 90, -(score * 3.6), ArcType.OPEN);

        gc.setLineWidth(28);
        gc.setStroke(Color.web(color, 0.15));
        gc.strokeArc(x, y, arcSize, arcSize, 90, -(score * 3.6), ArcType.OPEN);

        gc.setStroke(Color.web("#FFFFFF", 0.7));
        gc.setLineWidth(2);
        double center = w / 2;
        double centerY = h / 2;
        double radius = arcSize / 2;
        for (int tick : new int[]{25, 50, 75}) {
            double angle = Math.toRadians(90 - tick * 3.6);
            double innerR = radius - 14;
            double outerR = radius + 14;
            gc.strokeLine(
                center + innerR * Math.cos(angle), centerY - innerR * Math.sin(angle),
                center + outerR * Math.cos(angle), centerY - outerR * Math.sin(angle)
            );
        }
    }

    private void drawTrendChart() {
        if (trendCanvas == null) return;
        double w = trendCanvas.getWidth(), h = trendCanvas.getHeight();
        if (w < 100 || h < 50) return;
        GraphicsContext gc = trendCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);

        double left = 55, right = 25, top = 25, bottom = 40;
        double plotW = w - left - right, plotH = h - top - bottom;

        boolean allZero = true;
        for (double v : trendScores) {
            if (v > 0) { allZero = false; break; }
        }

        if (allZero) {
            gc.setFill(Color.web(TEXT_MUTED, 0.6));
            gc.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
            gc.fillText("No trend data yet. Log symptoms to see your risk trend.", left + 40, h / 2);
            return;
        }

        double minVal = Double.MAX_VALUE, maxVal = Double.MIN_VALUE;
        for (double v : trendScores) {
            if (v < minVal) minVal = v;
            if (v > maxVal) maxVal = v;
        }
        double range = maxVal - minVal;
        if (range < 10) { range = 10; }
        double yMin = Math.max(0, minVal - range * 0.15);
        double yMax = Math.min(100, maxVal + range * 0.15);
        if (yMax - yMin < 10) { yMin = Math.max(0, yMax - 10); }

        gc.setFont(Font.font("Arial", 12));
        int yLabelCount = 5;
        for (int i = 0; i < yLabelCount; i++) {
            double frac = (double) i / (yLabelCount - 1);
            double y = top + plotH * frac;
            double val = yMax - frac * (yMax - yMin);
            gc.setStroke(Color.web(BORDER_COLOR, 0.5));
            gc.setLineWidth(1);
            gc.setLineDashes(4, 4);
            gc.strokeLine(left, y, w - right, y);
            gc.setFill(Color.web(TEXT_MUTED));
            gc.fillText(String.valueOf((int) Math.round(val)), 12, y + 4);
        }
        gc.setLineDashes();

        int n = trendScores.length;
        double[] xs = new double[n];
        double[] ys = new double[n];
        for (int i = 0; i < n; i++) {
            xs[i] = left + (plotW * i / (n - 1));
            double norm = (trendScores[i] - yMin) / (yMax - yMin);
            ys[i] = top + plotH * (1 - norm);
        }

        for (int i = 0; i < n && i < trendMonths.length; i++) {
            gc.setFill(Color.web(TEXT_MUTED));
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            gc.fillText(trendMonths[i], xs[i] - 14, h - 10);
        }

        gc.setFill(Color.web(ACCENT_PINK, 0.12));
        gc.beginPath();
        gc.moveTo(xs[0], top + plotH);
        for (int i = 0; i < n; i++) gc.lineTo(xs[i], ys[i]);
        gc.lineTo(xs[n - 1], top + plotH);
        gc.closePath();
        gc.fill();

        gc.setStroke(Color.web(ACCENT_PINK));
        gc.setLineWidth(3);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.beginPath();
        gc.moveTo(xs[0], ys[0]);
        for (int i = 1; i < n; i++) {
            double cpx = (xs[i - 1] + xs[i]) / 2;
            gc.bezierCurveTo(cpx, ys[i - 1], cpx, ys[i], xs[i], ys[i]);
        }
        gc.stroke();

        for (int i = 0; i < n; i++) {
            gc.setFill(Color.web(ACCENT_PINK, 0.2));
            gc.fillOval(xs[i] - 9, ys[i] - 9, 18, 18);
            gc.setFill(Color.web(ACCENT_PINK));
            gc.fillOval(xs[i] - 6, ys[i] - 6, 12, 12);
            gc.setFill(Color.WHITE);
            gc.fillOval(xs[i] - 3, ys[i] - 3, 6, 6);
        }
    }

    // ============ CHECK ITEM ============
    private static class CheckItem {
        String label;
        private boolean checked = false;
        private HBox node;
        private Circle outerCircle, innerCircle;
        private Label textLabel;
        private Runnable toggleCallback;

        CheckItem(String label) {
            this.label = label;
            build();
        }

        private void build() {
            node = new HBox(14);
            node.setAlignment(Pos.CENTER_LEFT);
            node.setMaxWidth(Double.MAX_VALUE);
            node.setMinHeight(52);
            node.setPrefHeight(52);
            node.setPadding(new Insets(10, 18, 10, 18));

            outerCircle = new Circle(10);
            outerCircle.setStrokeWidth(1.4);
            innerCircle = new Circle(5);
            innerCircle.setFill(Color.WHITE);
            innerCircle.setVisible(false);
            StackPane cc = new StackPane(outerCircle, innerCircle);
            cc.setMinSize(22, 22);

            textLabel = new Label(label);
            textLabel.setWrapText(true);
            HBox.setHgrow(textLabel, Priority.ALWAYS);
            node.getChildren().addAll(cc, textLabel);
            applyStyle(false);

            node.setOnMouseClicked(e -> {
                checked = !checked;
                applyStyle(checked);

                ScaleTransition st = new ScaleTransition(Duration.millis(150), node);
                st.setToX(checked ? 1.03 : 1.0);
                st.setToY(checked ? 1.03 : 1.0);
                st.setAutoReverse(true);
                st.setCycleCount(2);
                st.play();

                if (toggleCallback != null) toggleCallback.run();
            });

            node.setOnMouseEntered(e -> {
                if (!checked) {
                    node.setStyle("-fx-background-color: " + LIGHT_PINK + "; -fx-background-radius: 25; "
                            + "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1.2; -fx-border-radius: 25; "
                            + "-fx-padding: 10 18; -fx-cursor: hand;");
                }
            });
            node.setOnMouseExited(e -> applyStyle(checked));
        }

        private void applyStyle(boolean selected) {
            if (selected) {
                node.setStyle("-fx-background-color: " + LIGHT_PINK + "; -fx-background-radius: 25; "
                        + "-fx-border-color: " + ACCENT_PINK + "; -fx-border-width: 1.5; -fx-border-radius: 25; "
                        + "-fx-padding: 10 18; -fx-cursor: hand;");
                outerCircle.setFill(Color.web(ACCENT_PINK));
                outerCircle.setStroke(Color.web(ACCENT_PINK));
                innerCircle.setVisible(true);
                textLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;");
            } else {
                node.setStyle("-fx-background-color: #FDF7F9; -fx-background-radius: 25; "
                        + "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1; -fx-border-radius: 25; "
                        + "-fx-padding: 10 18; -fx-cursor: hand;");
                outerCircle.setFill(Color.TRANSPARENT);
                outerCircle.setStroke(Color.web(ACCENT_PINK));
                innerCircle.setVisible(false);
                textLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px;");
            }
        }

        boolean isChecked() { return checked; }
        void setOnToggle(Runnable r) { this.toggleCallback = r; }
        HBox getNode() { return node; }
    }
}
