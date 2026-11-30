
package com.core2web.view.patient;
import com.core2web.services.ai_services.GroqAnemiaService;
import com.core2web.controller.patient.AnemiaController;
import com.core2web.model.user.UserSession;
import com.google.cloud.storage.Acl.User;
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
import javafx.util.Duration;

public class AnemiaCarePage {
    // ============ THEME COLORS ============
    private static final String PAGE_BG = "#f8dbe3";
    private static final String TEXT_DARK = "#170b23";
    private static final String TEXT_MUTED = "#855065";
    private static final String ACCENT_PINK = "#b7135b";
    private static final String BORDER_COLOR = "#f3c2cd";
    private static final String LIGHT_PINK = "#fdecee";
    private static final String INPUT_BG = "#FDF7F9";

    private static final String HB_RED = "#d32f2f";
    private static final String FERRITIN_GREEN = "#00796b";
    private static final String APPLE_ORANGE = "#e65100";
    private static final String SEVERITY_BLUE = "#4527a0";

    private static final String NORMAL_GREEN_BG = "#e0f2f1";
    private static final String NORMAL_GREEN_TEXT = "#00796b";
    private static final String LOW_ORANGE_BG = "#fff3e0";
    private static final String LOW_ORANGE_TEXT = "#e65100";
    private static final String HIGH_RED_BG = "#fdecee";
    private static final String HIGH_RED_TEXT = "#d32f2f";
    private static final String BADGE_BG_LIGHT = "#fdecee";

    private static final String WARNING_BG = "#fff3e0";
    private static final String WARNING_TEXT = "#e65100";

    private static final String LINE_FERRITIN = "#00796b";
    private static final String LINE_HB = "#b7135b";

    // Maroon tooltip theme
    private static final String TOOLTIP_BG = "#5E1230";
    private static final String TOOLTIP_TEXT = "#FFFFFF";
    private static final String TOOLTIP_SUBTEXT = "#F3C2CD";

    private static final String CARD_STYLE =
        "-fx-background-color: #FFFFFF;" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: #f3c2cd;" +
        "-fx-border-width: 1.5;" +
        "-fx-border-radius: 18;" +
        "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.05), 15, 0.1, 0, 4);";

    // ============ STATE ============
    private final Runnable backCallback;
    private TextField hbField, ferritinField, ironField;
    private Canvas trendCanvas;
    private Pane trendChartContainer;
    private VBox trendTooltipBox;
    private final PauseTransition debounceTimer = new PauseTransition(Duration.millis(800));

    // ✅ Debounce timer for Firebase save
    private final PauseTransition firebaseSaveTimer = new PauseTransition(Duration.millis(1500));

    // Dynamic UI Elements
    private Label topHbVal, topHbTarget, topHbDelta;
    private Label topFerVal, topFerTarget, topFerDelta;
    private Label topIronVal;
    private Label topSevVal, topSevNote;
    private VBox labsList, nutritionList;
    private ProgressIndicator labsLoader, nutritionLoader, chartLoader;

    // Chart Data
    private double[] chartHb = {};
    private double[] chartFer = {};
    private String[] chartMonths = {};

    // ✅ Firebase Controller
    private final AnemiaController anemiaController = new AnemiaController();

    public AnemiaCarePage(Runnable backCallback) {
        this.backCallback = backCallback;
        debounceTimer.setOnFinished(e -> fetchAIData());
        firebaseSaveTimer.setOnFinished(e -> saveAnemiaToFirebase());
    }

    public VBox getView() {
        VBox page = new VBox(25);
        page.setPadding(new Insets(32, 35, 45, 35));
        page.setFillWidth(true);
        page.setMaxWidth(Double.MAX_VALUE);
        page.setStyle("-fx-background-color: " + PAGE_BG + ";");

        page.getChildren().add(createHeader());
        page.getChildren().add(createTopStatsRow());
        page.getChildren().add(createTrendAndEntryRow());
        page.getChildren().add(createLabsAndNutritionRow());
        page.getChildren().add(createDisclaimerBar());

        // Initialize empty state
        Platform.runLater(this::clearToEmptyState);
        return page;
    }

    private HBox createHeader() {
        HBox header = new HBox(18);
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane iconContainer = new StackPane();
        iconContainer.setMinSize(60, 60);
        Circle iconBg = new Circle(30, Color.web(LIGHT_PINK));
        iconBg.setStroke(Color.web(BORDER_COLOR));
        Label icon = new Label("💧"); icon.setStyle("-fx-font-size: 26px;");
        iconContainer.getChildren().addAll(iconBg, icon);

        VBox titleBox = new VBox(4);
        Label tag = new Label("WOMEN'S WELLNESS");
        tag.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label title = new Label("Anemia Tracker");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 32px; -fx-font-weight: bold;");
        Label subtitle = new Label("AI-driven insights for hemoglobin, ferritin and dietary iron recovery.");
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(tag, title, subtitle);
        HBox.setHgrow(titleBox, Priority.ALWAYS);

        header.getChildren().addAll(iconContainer, titleBox);
        return header;
    }

    private HBox createTopStatsRow() {
        HBox row = new HBox(20);
        row.setMaxWidth(Double.MAX_VALUE);

        // Hb Card
        VBox hbCard = createBaseCard(); hbCard.setPrefHeight(150); hbCard.setPadding(new Insets(20));
        HBox hbTop = new HBox(); hbTop.setAlignment(Pos.CENTER_LEFT);
        Label hbIcon = new Label("💧"); hbIcon.setStyle("-fx-font-size: 22px; -fx-text-fill: " + HB_RED + ";");
        Region sp1 = new Region(); HBox.setHgrow(sp1, Priority.ALWAYS);
        topHbDelta = new Label("--"); topHbDelta.setStyle("-fx-background-color: " + BADGE_BG_LIGHT + "; -fx-text-fill: " + ACCENT_PINK + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 12;");
        hbTop.getChildren().addAll(hbIcon, sp1, topHbDelta);
        Label hbLbl = new Label("Hemoglobin"); hbLbl.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
        HBox hbValRow = new HBox(6); hbValRow.setAlignment(Pos.BASELINE_LEFT);
        topHbVal = new Label("--"); topHbVal.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 28px; -fx-font-weight: bold;");
        Label hbUnit = new Label("g/dL"); hbUnit.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        hbValRow.getChildren().addAll(topHbVal, hbUnit);
        topHbTarget = new Label("Target ≥ 12.0"); topHbTarget.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");
        hbCard.getChildren().addAll(hbTop, hbLbl, hbValRow, topHbTarget);

        // Ferritin Card
        VBox ferCard = createBaseCard(); ferCard.setPrefHeight(150); ferCard.setPadding(new Insets(20));
        HBox ferTop = new HBox(); ferTop.setAlignment(Pos.CENTER_LEFT);
        Label ferIcon = new Label("🌿"); ferIcon.setStyle("-fx-font-size: 22px; -fx-text-fill: " + FERRITIN_GREEN + ";");
        Region sp2 = new Region(); HBox.setHgrow(sp2, Priority.ALWAYS);
        topFerDelta = new Label("--"); topFerDelta.setStyle("-fx-background-color: " + BADGE_BG_LIGHT + "; -fx-text-fill: " + ACCENT_PINK + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 12;");
        ferTop.getChildren().addAll(ferIcon, sp2, topFerDelta);
        Label ferLbl = new Label("Ferritin"); ferLbl.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
        HBox ferValRow = new HBox(6); ferValRow.setAlignment(Pos.BASELINE_LEFT);
        topFerVal = new Label("--"); topFerVal.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 28px; -fx-font-weight: bold;");
        Label ferUnit = new Label("ng/mL"); ferUnit.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        ferValRow.getChildren().addAll(topFerVal, ferUnit);
        topFerTarget = new Label("Target ≥ 30"); topFerTarget.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");
        ferCard.getChildren().addAll(ferTop, ferLbl, ferValRow, topFerTarget);

        // Iron Card
        VBox ironCard = createBaseCard(); ironCard.setPrefHeight(150); ironCard.setPadding(new Insets(20));
        HBox ironTop = new HBox(); ironTop.setAlignment(Pos.CENTER_LEFT);
        Label ironIcon = new Label("🍎"); ironIcon.setStyle("-fx-font-size: 22px; -fx-text-fill: " + APPLE_ORANGE + ";");
        ironTop.getChildren().add(ironIcon);
        Label ironLbl = new Label("Iron Supplement"); ironLbl.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
        HBox ironValRow = new HBox(6); ironValRow.setAlignment(Pos.BASELINE_LEFT);
        topIronVal = new Label("--"); topIronVal.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 24px; -fx-font-weight: bold;");
        ironValRow.getChildren().add(topIronVal);
        Label ironSub = new Label("Based on your entry"); ironSub.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");
        ironCard.getChildren().addAll(ironTop, ironLbl, ironValRow, ironSub);

        // Severity Card
        VBox sevCard = createBaseCard(); sevCard.setPrefHeight(150); sevCard.setPadding(new Insets(20));
        HBox sevTop = new HBox(); sevTop.setAlignment(Pos.CENTER_LEFT);
        Label sevIcon = new Label("💧"); sevIcon.setStyle("-fx-font-size: 22px; -fx-text-fill: " + SEVERITY_BLUE + ";");
        sevTop.getChildren().add(sevIcon);
        Label sevLbl = new Label("Severity"); sevLbl.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
        HBox sevValRow = new HBox(6); sevValRow.setAlignment(Pos.BASELINE_LEFT);
        topSevVal = new Label("--"); topSevVal.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 28px; -fx-font-weight: bold;");
        sevValRow.getChildren().add(topSevVal);
        topSevNote = new Label("Awaiting input"); topSevNote.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");
        sevCard.getChildren().addAll(sevTop, sevLbl, sevValRow, topSevNote);

        HBox.setHgrow(hbCard, Priority.ALWAYS); HBox.setHgrow(ferCard, Priority.ALWAYS);
        HBox.setHgrow(ironCard, Priority.ALWAYS); HBox.setHgrow(sevCard, Priority.ALWAYS);
        row.getChildren().addAll(hbCard, ferCard, ironCard, sevCard);
        return row;
    }

    private HBox createTrendAndEntryRow() {
        HBox row = new HBox(24); row.setAlignment(Pos.TOP_LEFT); row.setMaxWidth(Double.MAX_VALUE);

        // Trend Card
        VBox trendCard = createBaseCard(); trendCard.setPrefHeight(400); trendCard.setMinHeight(400);
        HBox headerRow = new HBox(10); headerRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Recovery trend"); title.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        chartLoader = new ProgressIndicator(); chartLoader.setPrefSize(16,16); chartLoader.setVisible(false);
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox legend = new HBox(15); legend.setAlignment(Pos.CENTER_RIGHT);
        legend.getChildren().addAll(createLegendItem("Ferritin", LINE_FERRITIN), createLegendItem("Hemoglobin", LINE_HB));
        headerRow.getChildren().addAll(title, chartLoader, spacer, legend);

        // Chart Container with Tooltip
        trendChartContainer = new Pane();
        trendChartContainer.setPrefHeight(280);

        trendCanvas = new Canvas(); trendCanvas.setHeight(280);
        trendCanvas.widthProperty().bind(trendChartContainer.widthProperty());
        trendCanvas.widthProperty().addListener((o, old, nw) -> drawTrendChart());

        // Maroon Tooltip Box
        trendTooltipBox = buildTrendTooltip();
        trendTooltipBox.setVisible(false);
        trendTooltipBox.setMouseTransparent(true);
        trendTooltipBox.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        trendChartContainer.getChildren().addAll(trendCanvas, trendTooltipBox);

        // Hover events for Tooltip
        trendChartContainer.setOnMouseMoved(e -> handleTrendHover(e.getX(), e.getY()));
        trendChartContainer.setOnMouseExited(e -> {
            FadeTransition ft = new FadeTransition(Duration.millis(120), trendTooltipBox);
            ft.setFromValue(1);
            ft.setToValue(0);
            ft.setOnFinished(ev -> trendTooltipBox.setVisible(false));
            ft.play();
        });

        trendCard.getChildren().addAll(headerRow, trendChartContainer);

        // Entry Card
        VBox entryCard = createBaseCard(); entryCard.setSpacing(16);
        Label eTitle = new Label("Today's entry"); eTitle.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");

        VBox hbBox = createInputField("Hemoglobin (g/dL)", ""); hbField = (TextField) hbBox.getChildren().get(1);
        VBox ferritinBox = createInputField("Ferritin (ng/mL)", ""); ferritinField = (TextField) ferritinBox.getChildren().get(1);
        VBox ironBox = createInputField("Iron supplement details", ""); ironField = (TextField) ironBox.getChildren().get(1);

        hbField.textProperty().addListener((o,a,b) -> onInputChanged());
        ferritinField.textProperty().addListener((o,a,b) -> onInputChanged());
        ironField.textProperty().addListener((o,a,b) -> onInputChanged());

        entryCard.getChildren().addAll(eTitle, hbBox, ferritinBox, ironBox);

        trendCard.prefWidthProperty().bind(row.widthProperty().multiply(0.65));
        entryCard.prefWidthProperty().bind(row.widthProperty().multiply(0.33));
        row.getChildren().addAll(trendCard, entryCard);
        return row;
    }

    private VBox buildTrendTooltip() {
        VBox box = new VBox(3);
        box.setPadding(new Insets(8, 12, 8, 12));
        box.setMaxWidth(180);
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

    private void handleTrendHover(double mx, double my) {
        double w = trendCanvas.getWidth(), h = trendCanvas.getHeight();
        if (chartHb == null || chartHb.length == 0 || chartFer.length == 0) return;

        double left = 55, right = 25;
        double plotW = w - left - right;
        int n = chartMonths.length;

        for (int i = 0; i < n; i++) {
            double px = left + (plotW * i / (n - 1));
            if (Math.abs(mx - px) < 30) {
                String month = chartMonths[i];
                double hbVal = (i < chartHb.length) ? chartHb[i] : 0;
                double ferVal = (i < chartFer.length) ? chartFer[i] : 0;

                trendTooltipBox.getChildren().clear();

                Label title = new Label("📈 " + month + " Data");
                title.setStyle("-fx-text-fill: " + TOOLTIP_TEXT + "; -fx-font-size: 11px; -fx-font-weight: bold;");

                Region sep = new Region();
                sep.setMinHeight(1); sep.setMaxHeight(1);
                sep.setStyle("-fx-background-color: rgba(255,255,255,0.15);");

                Label hbLabel = new Label("● Hemoglobin: " + String.format("%.1f", hbVal) + " g/dL");
                hbLabel.setStyle("-fx-text-fill: #FF80AB; -fx-font-size: 11px; -fx-font-weight: bold;");

                Label ferLabel = new Label("● Ferritin: " + String.format("%.1f", ferVal) + " ng/mL");
                ferLabel.setStyle("-fx-text-fill: #4DB6AC; -fx-font-size: 11px; -fx-font-weight: bold;");

                trendTooltipBox.getChildren().addAll(title, sep, hbLabel, ferLabel);

                double tooltipX = Math.min(mx + 15, w - 180);
                double tooltipY = Math.max(my - 70, 5);
                trendTooltipBox.setLayoutX(tooltipX);
                trendTooltipBox.setLayoutY(tooltipY);

                if (!trendTooltipBox.isVisible()) {
                    trendTooltipBox.setVisible(true);
                    FadeTransition ft = new FadeTransition(Duration.millis(150), trendTooltipBox);
                    ft.setFromValue(0); ft.setToValue(1); ft.play();
                }
                return;
            }
        }
        trendTooltipBox.setVisible(false);
    }

    private VBox createInputField(String label, String defaultVal) {
        VBox box = new VBox(6);
        Label l = new Label(label); l.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        TextField tf = new TextField(defaultVal); tf.setPrefHeight(42);
        tf.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1.5; -fx-border-radius: 15; -fx-padding: 0 18; -fx-font-size: 14px; -fx-text-fill: " + TEXT_DARK + ";");
        box.getChildren().addAll(l, tf); return box;
    }

    private HBox createLegendItem(String label, String color) {
        HBox item = new HBox(6); item.setAlignment(Pos.CENTER_LEFT);
        Circle dot = new Circle(5, Color.web(color));
        Label text = new Label(label); text.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        item.getChildren().addAll(dot, text); return item;
    }

    private HBox createLabsAndNutritionRow() {
        HBox row = new HBox(24); row.setAlignment(Pos.TOP_LEFT); row.setMaxWidth(Double.MAX_VALUE);

        VBox labsCard = createBaseCard();
        HBox lh = new HBox(10); lh.setAlignment(Pos.CENTER_LEFT);
        Label lTitle = new Label("AI Related Labs"); lTitle.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        labsLoader = new ProgressIndicator(); labsLoader.setPrefSize(16,16); labsLoader.setVisible(false);
        lh.getChildren().addAll(lTitle, labsLoader);
        labsList = new VBox(10);
        labsCard.getChildren().addAll(lh, labsList);

        VBox nutCard = createBaseCard();
        HBox nh = new HBox(10); nh.setAlignment(Pos.CENTER_LEFT);
        Label nTitle = new Label("AI Nutrition Suggestions"); nTitle.setStyle("-fx-font-family: 'Georgia'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        nutritionLoader = new ProgressIndicator(); nutritionLoader.setPrefSize(16,16); nutritionLoader.setVisible(false);
        nh.getChildren().addAll(nTitle, nutritionLoader);
        nutritionList = new VBox(10);
        nutCard.getChildren().addAll(nh, nutritionList);

        HBox.setHgrow(labsCard, Priority.ALWAYS); HBox.setHgrow(nutCard, Priority.ALWAYS);

        labsCard.prefWidthProperty().bind(row.widthProperty().subtract(24).divide(2));
        nutCard.prefWidthProperty().bind(row.widthProperty().subtract(24).divide(2));

        row.getChildren().addAll(labsCard, nutCard);
        return row;
    }

    private HBox createLabRow(String name, String value, String status) {
        HBox row = new HBox(12); row.setAlignment(Pos.CENTER_LEFT); row.setPadding(new Insets(12, 18, 12, 18));
        row.setStyle("-fx-background-color: " + INPUT_BG + "; -fx-background-radius: 15; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 15; -fx-border-width: 1;");
        Label lbl = new Label(name); lbl.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Label val = new Label(value); val.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        String bg, fg;
        if (status.equalsIgnoreCase("Low")) { bg = LOW_ORANGE_BG; fg = LOW_ORANGE_TEXT; }
        else if (status.equalsIgnoreCase("High")) { bg = HIGH_RED_BG; fg = HIGH_RED_TEXT; }
        else { bg = NORMAL_GREEN_BG; fg = NORMAL_GREEN_TEXT; }

        Label badge = new Label(status);
        badge.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 12;");
        row.getChildren().addAll(lbl, spacer, val, badge); return row;
    }

    private HBox createDisclaimerBar() {
        HBox bar = new HBox(10); bar.setAlignment(Pos.CENTER_LEFT); bar.setPadding(new Insets(14, 20, 14, 20));
        bar.setStyle("-fx-background-color: " + WARNING_BG + "; -fx-background-radius: 12;");
        Label text = new Label("Heavy periods are the most common driver of iron loss in women. If hemoglobin stalls despite supplements, ask your doctor about flow assessment and celiac or GI screening.");
        text.setStyle("-fx-text-fill: " + WARNING_TEXT + "; -fx-font-size: 12px;"); text.setWrapText(true); HBox.setHgrow(text, Priority.ALWAYS);
        bar.getChildren().add(text); return bar;
    }

    private VBox createBaseCard() {
        VBox card = new VBox(16); card.setPadding(new Insets(24)); card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(CARD_STYLE); return card;
    }

    // ============ LOGIC & AI INTEGRATION ============
    private void onInputChanged() {
        debounceTimer.playFromStart();
        firebaseSaveTimer.playFromStart(); // ✅ Trigger Firebase save
    }

    // ✅ Save anemia data to Firebase
    private void saveAnemiaToFirebase() {
        String hb = hbField.getText().trim();
        String fer = ferritinField.getText().trim();
        String iron = ironField.getText().trim();

        if (hb.isEmpty() && fer.isEmpty() && iron.isEmpty()) {
            System.out.println("⚠ No anemia data to save (all fields empty)");
            return;
        }

        String email = UserSession.getLoggedInEmail();
        if (email == null || email.trim().isEmpty()) {
            System.err.println("⚠ No logged-in patient email found. Cannot save anemia data.");
            return;
        }

        // Determine statuses
        String hbStatus = getHbStatus(hb);
        String ferritinStatus = getFerritinStatus(fer);
        String severity = topSevVal.getText().equals("--") ? "Pending" : topSevVal.getText();

        // Run in background thread to avoid blocking UI
        new Thread(() -> {
            boolean success = anemiaController.saveAnemiaData(
                    email, hb, fer, iron, hbStatus, ferritinStatus, severity
            );
            Platform.runLater(() -> {
                if (success) {
                    System.out.println("✓ Anemia data synced to Firebase for: " + email);
                } else {
                    System.err.println("✗ Failed to sync anemia data to Firebase");
                }
            });
        }).start();
    }

    private String getHbStatus(String hb) {
        try {
            if (hb.isEmpty()) return "--";
            double val = Double.parseDouble(hb);
            if (val < 12.0) return "Low";
            if (val > 16.0) return "High";
            return "Normal";
        } catch (Exception e) {
            return "--";
        }
    }

    private String getFerritinStatus(String fer) {
        try {
            if (fer.isEmpty()) return "--";
            double val = Double.parseDouble(fer);
            if (val < 30) return "Low";
            if (val > 200) return "High";
            return "Normal";
        } catch (Exception e) {
            return "--";
        }
    }

    private void fetchAIData() {
        String hb = hbField.getText().trim();
        String fer = ferritinField.getText().trim();
        String iron = ironField.getText().trim();

        topHbVal.setText(hb.isEmpty() ? "--" : hb);
        topFerVal.setText(fer.isEmpty() ? "--" : fer);
        topIronVal.setText(iron.isEmpty() ? "--" : iron);

        if (hb.isEmpty() && fer.isEmpty()) {
            clearToEmptyState();
            return;
        }

        Platform.runLater(() -> {
            labsLoader.setVisible(true);
            nutritionLoader.setVisible(true);
            chartLoader.setVisible(true);
        });

        // Get Insights (AI Related Labs & Nutrition)
        GroqAnemiaService.getInsights(hb, fer, iron)
            .thenAccept(ins -> Platform.runLater(() -> {
                topSevVal.setText(ins.severity);
                topSevNote.setText(ins.severityNote);
                topHbTarget.setText(ins.hbTarget);
                topHbDelta.setText(ins.hbDelta);
                topFerTarget.setText(ins.ferTarget);
                topFerDelta.setText(ins.ferDelta);

                labsList.getChildren().clear();
                if(ins.relatedLabs.isEmpty()) {
                    Label l = new Label("No related labs generated. Try entering more detailed values.");
                    l.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
                    labsList.getChildren().add(l);
                } else {
                    for (GroqAnemiaService.RelatedLab rl : ins.relatedLabs) {
                        HBox row = createLabRow(rl.name, rl.value, rl.status);
                        FadeTransition ft = new FadeTransition(Duration.millis(400), row);
                        ft.setFromValue(0); ft.setToValue(1); ft.play();
                        labsList.getChildren().add(row);
                    }
                }

                nutritionList.getChildren().clear();
                if(ins.nutritionTips.isEmpty()) {
                    Label n = new Label("No nutrition suggestions available right now.");
                    n.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");
                    nutritionList.getChildren().add(n);
                } else {
                    for (String tip : ins.nutritionTips) {
                        HBox row = new HBox(12); row.setAlignment(Pos.TOP_LEFT);
                        row.setPadding(new Insets(6, 10, 6, 10));
                        row.setStyle("-fx-background-color: #FDFAFC; -fx-background-radius: 10;");
                        Label ic = new Label("🌿"); ic.setStyle("-fx-text-fill: " + FERRITIN_GREEN + "; -fx-font-size: 15px; -fx-min-width: 22;");
                        Label tx = new Label(tip); tx.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;"); tx.setWrapText(true); HBox.setHgrow(tx, Priority.ALWAYS);
                        row.getChildren().addAll(ic, tx);

                        FadeTransition ft = new FadeTransition(Duration.millis(400), row);
                        ft.setFromValue(0); ft.setToValue(1); ft.play();

                        nutritionList.getChildren().add(row);
                    }
                }
                labsLoader.setVisible(false);
                nutritionLoader.setVisible(false);
            }))
            .exceptionally(ex -> {
                Platform.runLater(() -> {
                    labsLoader.setVisible(false);
                    nutritionLoader.setVisible(false);
                    labsList.getChildren().clear();
                    Label errL = new Label("Error loading labs. Please check your internet or API key.");
                    errL.setStyle("-fx-text-fill: " + HB_RED + "; -fx-font-size: 13px;");
                    labsList.getChildren().add(errL);
                });
                return null;
            });

        // Get Chart Trend
        GroqAnemiaService.getTrend(hb, fer)
            .thenAccept(trend -> Platform.runLater(() -> {
                chartHb = trend.hb; chartFer = trend.ferritin; chartMonths = trend.months;
                chartLoader.setVisible(false);
                drawTrendChart();
            }))
            .exceptionally(ex -> {
                Platform.runLater(() -> chartLoader.setVisible(false));
                return null;
            });
    }

    private void clearToEmptyState() {
        topHbTarget.setText("Target ≥ 12.0"); topHbDelta.setText("--");
        topFerTarget.setText("Target ≥ 30"); topFerDelta.setText("--");
        topSevVal.setText("--"); topSevNote.setText("Enter values to see AI analysis.");

        labsList.getChildren().clear();
        Label empLab = new Label("Please enter Hemoglobin or Ferritin values to generate AI related lab estimates.");
        empLab.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px; -fx-padding: 10;");
        empLab.setWrapText(true);
        labsList.getChildren().add(empLab);

        nutritionList.getChildren().clear();
        Label empNut = new Label("Please enter values to get personalized AI diet and iron absorption suggestions.");
        empNut.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px; -fx-padding: 10;");
        empNut.setWrapText(true);
        nutritionList.getChildren().add(empNut);

        chartHb = new double[0]; chartFer = new double[0]; chartMonths = new String[0];
        drawTrendChart();
    }

    // ============ CHART ============
    private void drawTrendChart() {
        if (trendCanvas == null) return;
        double w = trendCanvas.getWidth(), h = trendCanvas.getHeight();
        if (w < 100 || h < 50) return;
        GraphicsContext gc = trendCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);

        if (chartHb == null || chartHb.length == 0 || chartFer == null || chartFer.length == 0) {
            gc.setFill(Color.web(TEXT_MUTED, 0.6)); gc.setFont(Font.font("Arial", 14));
            gc.fillText("Chart trend will appear when values are logged.", w/2 - 140, h/2);
            return;
        }

        double left = 55, right = 25, top = 25, bottom = 45;
        double plotW = w - left - right, plotH = h - top - bottom;

        double maxV = 20, minV = 0;
        for (double v : chartFer) if (v > maxV) maxV = v;
        for (double v : chartHb) if (v > maxV) maxV = v;
        maxV = Math.ceil(maxV + 5);

        gc.setFont(Font.font("Arial", 11));
        for (int i = 0; i <= 4; i++) {
            double frac = (double) i / 4;
            double y = top + plotH * (1 - frac);
            double val = minV + frac * (maxV - minV);
            gc.setStroke(Color.web(BORDER_COLOR)); gc.setLineWidth(1); gc.setLineDashes(4, 4);
            gc.strokeLine(left, y, w - right, y);
            gc.setFill(Color.web(TEXT_MUTED));
            gc.fillText(String.valueOf((int)val), 20, y + 4);
        }
        gc.setLineDashes();

        double[] xs = new double[chartMonths.length];
        for (int i = 0; i < chartMonths.length; i++) {
            xs[i] = left + (plotW * i / (chartMonths.length - 1));
            gc.setFill(Color.web(TEXT_MUTED));
            gc.fillText(chartMonths[i], xs[i] - 12, h - 15);
        }

        drawLineWithArea(gc, xs, chartFer, minV, maxV, top, plotH, LINE_FERRITIN, 0.18);
        drawLineWithArea(gc, xs, chartHb, minV, maxV, top, plotH, LINE_HB, 0.10);
    }

    private void drawLineWithArea(GraphicsContext gc, double[] xs, double[] values, double minV, double maxV, double top, double plotH, String color, double areaOpacity) {
        int len = Math.min(xs.length, values.length);
        double[] ys = new double[len];
        for (int i = 0; i < len; i++) ys[i] = top + plotH * (1 - (values[i] - minV) / (maxV - minV));

        gc.setFill(Color.web(color, areaOpacity)); gc.beginPath();
        gc.moveTo(xs[0], top + plotH);
        for (int i = 0; i < len; i++) gc.lineTo(xs[i], ys[i]);
        gc.lineTo(xs[len - 1], top + plotH); gc.closePath(); gc.fill();

        gc.setStroke(Color.web(color)); gc.setLineWidth(2.5); gc.beginPath();
        gc.moveTo(xs[0], ys[0]);
        for (int i = 1; i < len; i++) gc.lineTo(xs[i], ys[i]);
        gc.stroke();

        for (int i = 0; i < len; i++) {
            gc.setFill(Color.web(color)); gc.fillOval(xs[i] - 4, ys[i] - 4, 8, 8);
            gc.setStroke(Color.WHITE); gc.setLineWidth(2); gc.strokeOval(xs[i] - 4, ys[i] - 4, 8, 8);
        }
    }
}
