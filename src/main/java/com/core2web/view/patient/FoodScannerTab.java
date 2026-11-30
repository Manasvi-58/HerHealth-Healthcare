
package com.core2web.view.patient;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.imageio.ImageIO;
import com.core2web.services.ai_services.FoodScannerAIService;
import com.core2web.services.ai_services.FoodScannerAIService.ScanResult;
import com.github.sarxos.webcam.Webcam;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public class FoodScannerTab {

    private DietSharedState state;
    private FoodScannerAIService aiService;

    private VBox rootContent;
    private StackPane previewArea;
    private ImageView previewView;
    private VBox placeholderLbl;
    private VBox resultBox;

    private Button liveBtn, uploadBtn, actionBtn;
    private boolean liveMode = true;

    // Webcam state
    private Webcam webcam;
    private Thread webcamThread;
    private final AtomicBoolean streaming = new AtomicBoolean(false);
    private BufferedImage lastFrame;

    // Uploaded image bytes (for AI)
    private byte[] uploadedImageBytes;

    public FoodScannerTab(DietSharedState state) {
        this.state = state;
        this.aiService = new FoodScannerAIService();
    }

    public VBox getContent() {
        rootContent = new VBox(20);
        rootContent.setFillWidth(true);
        rootContent.getChildren().add(buildScannerCard());
        return rootContent;
    }

    // ============ MAIN CARD ============
    private VBox buildScannerCard() {
        VBox card = HealthyDietPage.createCard();

        // ---- Header ----
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        VBox headText = new VBox(3);
        Label title = new Label("Food scanner");
        title.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        Label sub = new Label("Scan live with your camera or upload a photo — we check it against today's plan.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");
        headText.getChildren().addAll(title, sub);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        // Toggle: Live scan / Upload photo
        liveBtn = makeToggle("Live scan", true);
        uploadBtn = makeToggle("Upload photo", false);
        liveBtn.setOnAction(e -> switchMode(true));
        uploadBtn.setOnAction(e -> switchMode(false));

        HBox toggleBox = new HBox(0, liveBtn, uploadBtn);
        toggleBox.setAlignment(Pos.CENTER_RIGHT);

        header.getChildren().addAll(headText, sp, toggleBox);

        // ---- Preview area ----
        previewArea = new StackPane();
        previewArea.setMinHeight(360);
        previewArea.setPrefHeight(400);
        previewArea.setStyle(
            "-fx-background-color: " + HealthyDietPage.TAG_BG +
            "; -fx-background-radius: 12; -fx-border-color: " + HealthyDietPage.BORDER_COLOR +
            "; -fx-border-radius: 12; -fx-border-width: 1;"
        );

        previewView = new ImageView();
        previewView.setPreserveRatio(true);
        previewView.setFitHeight(380);

        placeholderLbl = buildPlaceholder("📷", "Point your camera at the food",
                "Works on phone and laptop; nothing is stored.");
        previewArea.getChildren().add(placeholderLbl);

        // ---- Action button (Start camera / Scan now / Choose file) ----
        actionBtn = new Button("Start camera");
        styleDarkButton(actionBtn);
        actionBtn.setOnAction(e -> handleAction());

        HBox actionBox = new HBox(actionBtn);
        actionBox.setPadding(new Insets(10, 0, 0, 0));

        // ---- Result box ----
        resultBox = new VBox(15);

        card.getChildren().addAll(header, previewArea, actionBox, resultBox);
        return card;
    }

    // ============ MODE SWITCH ============
    private void switchMode(boolean live) {
        liveMode = live;
        styleToggle(liveBtn, live);
        styleToggle(uploadBtn, !live);
        stopWebcam();
        uploadedImageBytes = null;
        previewView.setImage(null);
        previewArea.getChildren().setAll(
            buildPlaceholder(live ? "📷" : "🖼",
                live ? "Point your camera at the food" : "Upload a food photo to analyse",
                live ? "Works on phone and laptop; nothing is stored." : "PNG or JPG — analysed by AI, not stored."
            )
        );
        actionBtn.setText(live ? "Start camera" : "Choose photo");
        resultBox.getChildren().clear();
    }

    // ============ ACTION HANDLER ============
    private void handleAction() {
        String txt = actionBtn.getText();
        if (liveMode) {
            if ("Start camera".equals(txt))       startWebcam();
            else if ("Scan now".equals(txt))      captureAndAnalyze();
            else if ("Stop camera".equals(txt))   stopWebcam();
        } else {
            if ("Choose photo".equals(txt))       chooseFile();
            else if ("Analyse photo".equals(txt)) analyzeUploaded();
        }
    }

    // ============ WEBCAM ============
    private void startWebcam() {
        try {
            webcam = Webcam.getDefault();
            if (webcam == null) {
                showAlert("No camera detected. Please plug in a webcam or use 'Upload photo'.");
                return;
            }
            webcam.setViewSize(webcam.getViewSizes()[webcam.getViewSizes().length - 1]);
            webcam.open();
            streaming.set(true);

            previewArea.getChildren().setAll(previewView);
            actionBtn.setText("Scan now");

            // Second button — stop
            // (keep it simple: single toggle button after scanning)

            webcamThread = new Thread(() -> {
                while (streaming.get()) {
                    BufferedImage img = webcam.getImage();
                    if (img != null) {
                        lastFrame = img;
                        javafx.scene.image.Image fx = SwingFXUtils.toFXImage(img, null);
                        Platform.runLater(() -> previewView.setImage(fx));
                    }
                    try { Thread.sleep(66); } catch (InterruptedException ignored) {}
                }
            }, "Webcam-Stream");
            webcamThread.setDaemon(true);
            webcamThread.start();

        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert("Failed to start camera: " + ex.getMessage());
        }
    }

    private void stopWebcam() {
        streaming.set(false);
        if (webcam != null && webcam.isOpen()) {
            try { webcam.close(); } catch (Exception ignored) {}
        }
        webcam = null;
        webcamThread = null;
    }

    private void captureAndAnalyze() {
        if (lastFrame == null) {
            showAlert("No frame captured yet. Wait a moment and try again.");
            return;
        }
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(lastFrame, "jpg", bos);
            byte[] bytes = bos.toByteArray();

            // Freeze frame preview, stop stream
            stopWebcam();
            actionBtn.setText("Start camera");

            runAIAnalysis(bytes);
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert("Capture failed: " + ex.getMessage());
        }
    }

    // ============ FILE UPLOAD ============
    private void chooseFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choose a food photo");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png")
        );
        File f = fc.showOpenDialog(rootContent.getScene().getWindow());
        if (f == null) return;

        try {
            uploadedImageBytes = Files.readAllBytes(f.toPath());
            javafx.scene.image.Image img = new javafx.scene.image.Image(f.toURI().toString());
            previewView.setImage(img);
            previewArea.getChildren().setAll(previewView);
            actionBtn.setText("Analyse photo");
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert("Cannot read image: " + ex.getMessage());
        }
    }

    private void analyzeUploaded() {
        if (uploadedImageBytes == null) {
            showAlert("Please choose a photo first.");
            return;
        }
        runAIAnalysis(uploadedImageBytes);
    }

    // ============ AI ANALYSIS ============
    private void runAIAnalysis(byte[] imageBytes) {
        showAnalyzingCard();
        actionBtn.setDisable(true);

        Task<ScanResult> task = new Task<>() {
            @Override
            protected ScanResult call() {
                return aiService.analyzeAsync(imageBytes, state).join();
            }
        };
        task.setOnSucceeded(e -> Platform.runLater(() -> {
            actionBtn.setDisable(false);
            renderResult(task.getValue());
        }));
        task.setOnFailed(e -> Platform.runLater(() -> {
            actionBtn.setDisable(false);
            ScanResult err = new ScanResult();
            err.error = task.getException().getMessage();
            renderResult(err);
        }));
        new Thread(task, "FoodScanner-AI").start();
    }

    // ============ RESULT UI ============
    private void showAnalyzingCard() {
        resultBox.getChildren().clear();
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));
        box.setStyle(
            "-fx-background-color: " + HealthyDietPage.TAG_BG + "; -fx-background-radius: 12;"
        );
        ProgressIndicator pi = new ProgressIndicator();
        pi.setPrefSize(36, 36);
        Label l = new Label("🤖 AI is analysing your food against your health profile...");
        l.setStyle("-fx-font-size: 13px; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";");
        box.getChildren().addAll(pi, l);
        resultBox.getChildren().add(box);
    }

    private void renderResult(ScanResult r) {
        resultBox.getChildren().clear();

        if (r.error != null) {
            VBox errCard = new VBox(new Label("⚠ " + r.error));
            errCard.setPadding(new Insets(15));
            errCard.setStyle("-fx-background-color: #FDECEA; -fx-background-radius: 12;");
            resultBox.getChildren().add(errCard);
            return;
        }

        // ---- Verdict banner ----
        String bannerBg = "#E8F5E9";
        String bannerColor = "#2E7D32";
        String icon = "✅";
        switch (r.verdict.toUpperCase()) {
            case "AVOID":
                bannerBg = "#FDECEA"; bannerColor = "#C62828"; icon = "⛔";
                break;
            case "MODERATE":
                bannerBg = "#FFF8E1"; bannerColor = "#EF6C00"; icon = "⚠";
                break;
        }

        VBox verdictCard = new VBox(6);
        verdictCard.setPadding(new Insets(15));
        verdictCard.setStyle(
            "-fx-background-color: " + bannerBg + "; -fx-background-radius: 12;"
        );

        Label vTitle = new Label(icon + "  " + r.foodName + "  —  " + r.verdict);
        vTitle.setStyle(
            "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + bannerColor + ";"
        );
        vTitle.setWrapText(true);

        Label reason = new Label(r.reasonForUser);
        reason.setStyle("-fx-font-size: 12px; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";");
        reason.setWrapText(true);

        verdictCard.getChildren().addAll(vTitle, reason);

        // ---- Nutrition grid ----
        VBox nutriCard = new VBox(10);
        nutriCard.setPadding(new Insets(15));
        nutriCard.setStyle(
            "-fx-background-color: " + HealthyDietPage.TAG_BG + "; -fx-background-radius: 12;"
        );

        Label nTitle = new Label("Nutrition (per visible portion)");
        nTitle.setStyle(
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );

        GridPane nGrid = new GridPane();
        nGrid.setHgap(15);
        nGrid.setVgap(10);
        ColumnConstraints cc = new ColumnConstraints();
        cc.setPercentWidth(25);
        nGrid.getColumnConstraints().addAll(cc, cc, cc, cc);

        addNutriCell(nGrid, 0, 0, "CALORIES", r.calories + " kcal");
        addNutriCell(nGrid, 1, 0, "PROTEIN",  fmt(r.protein) + " g");
        addNutriCell(nGrid, 2, 0, "CARBS",    fmt(r.carbs) + " g");
        addNutriCell(nGrid, 3, 0, "FAT",      fmt(r.fat) + " g");
        addNutriCell(nGrid, 0, 1, "FIBRE",    fmt(r.fibre) + " g");
        addNutriCell(nGrid, 1, 1, "SUGAR",    fmt(r.sugar) + " g");
        addNutriCell(nGrid, 2, 1, "IRON",     fmt(r.iron) + " mg");
        addNutriCell(nGrid, 3, 1, "CALCIUM",  fmt(r.calcium) + " mg");

        // GI + category pills
        FlowPane pills = new FlowPane(6, 6);
        if (!r.glycemicIndex.isEmpty())
            pills.getChildren().add(HealthyDietPage.createGiPill(r.glycemicIndex + " GI"));
        if (!r.category.isEmpty())
            pills.getChildren().add(HealthyDietPage.createNutrientPill(r.category));
        if (!r.portionAdvice.isEmpty())
            pills.getChildren().add(HealthyDietPage.createNutrientPill("Portion: " + r.portionAdvice));

        nutriCard.getChildren().addAll(nTitle, nGrid, pills);

        // ---- Health impact ----
        VBox impactCard = null;
        if (r.healthImpact != null && !r.healthImpact.isEmpty()) {
            impactCard = new VBox(6);
            impactCard.setPadding(new Insets(15));
            impactCard.setStyle(
                "-fx-background-color: white; -fx-background-radius: 12;" +
                " -fx-border-color: " + HealthyDietPage.BORDER_COLOR +
                "; -fx-border-width: 1; -fx-border-radius: 12;"
            );
            Label t = new Label("Impact on your health conditions");
            t.setStyle(
                "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
            );
            impactCard.getChildren().add(t);
            for (String imp : r.healthImpact) {
                HBox row = new HBox(8, dot(), wrap(imp));
                impactCard.getChildren().add(row);
            }
        }

        // ---- Better alternatives ----
        VBox altCard = null;
        if (r.betterAlternatives != null && !r.betterAlternatives.isEmpty()) {
            altCard = new VBox(6);
            altCard.setPadding(new Insets(15));
            altCard.setStyle(
                "-fx-background-color: white; -fx-background-radius: 12;" +
                " -fx-border-color: " + HealthyDietPage.BORDER_COLOR +
                "; -fx-border-width: 1; -fx-border-radius: 12;"
            );
            Label t = new Label("Better alternatives for you");
            t.setStyle(
                "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
            );
            altCard.getChildren().add(t);
            FlowPane fp = new FlowPane(8, 8);
            for (String a : r.betterAlternatives) {
                fp.getChildren().add(HealthyDietPage.createNutrientPill(a));
            }
            altCard.getChildren().add(fp);
        }

        // Disclaimer
        HBox disclaimer = HealthyDietPage.createDisclaimer();

        resultBox.getChildren().addAll(verdictCard, nutriCard);
        if (impactCard != null) resultBox.getChildren().add(impactCard);
        if (altCard != null)    resultBox.getChildren().add(altCard);
        resultBox.getChildren().add(disclaimer);
    }

    // ============ HELPERS ============
    private void addNutriCell(GridPane g, int col, int row, String label, String value) {
        VBox cell = new VBox(2);
        Label l = new Label(label);
        l.setStyle("-fx-font-size: 10px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + "; -fx-font-weight: bold;");
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";");
        cell.getChildren().addAll(l, v);
        g.add(cell, col, row);
    }

    private Label dot() {
        Label d = new Label("•");
        d.setStyle("-fx-text-fill: " + HealthyDietPage.ACCENT_PINK + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        return d;
    }

    private Label wrap(String s) {
        Label l = new Label(s);
        l.setStyle("-fx-font-size: 12px; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";");
        l.setWrapText(true);
        return l;
    }

    private String fmt(double d) {
        if (d == 0) return "0";
        return String.format("%.1f", d);
    }

    private VBox buildPlaceholder(String emoji, String title, String subtitle) {
        VBox p = new VBox(10);
        p.setAlignment(Pos.CENTER);
        Label ico = new Label(emoji);
        ico.setStyle("-fx-font-size: 48px;");
        Label t = new Label(title);
        t.setStyle(
            "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        Label s = new Label(subtitle);
        s.setStyle("-fx-font-size: 12px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");
        p.getChildren().addAll(ico, t, s);
        return p;
    }

    private Button makeToggle(String txt, boolean active) {
        Button b = new Button(txt);
        styleToggle(b, active);
        return b;
    }
    private void styleToggle(Button b, boolean active) {
        if (active) {
            b.setStyle(
                "-fx-background-color: " + HealthyDietPage.ACCENT_PINK +
                "; -fx-text-fill: white; -fx-background-radius: 6;" +
                " -fx-padding: 8 16; -fx-cursor: hand; -fx-font-size: 12px; -fx-font-weight: bold;"
            );
        } else {
            b.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: " + HealthyDietPage.TEXT_DARK +
                "; -fx-padding: 8 16; -fx-cursor: hand; -fx-font-size: 12px;"
            );
        }
    }

    private void styleDarkButton(Button b) {
        b.setStyle(
            "-fx-background-color: #2b1a20; -fx-text-fill: white;" +
            " -fx-background-radius: 24; -fx-padding: 10 26;" +
            " -fx-font-size: 13px; -fx-font-weight: bold; -fx-cursor: hand;"
        );
    }

    private void showAlert(String msg) {
        javafx.scene.control.Alert a = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.INFORMATION
        );
        a.setHeaderText("Camera");
        a.setContentText(msg);
        a.showAndWait();
    }

    /** Call this when tab is closed/switched to release camera */
    public void dispose() {
        stopWebcam();
    }
}

