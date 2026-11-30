
package com.core2web.view.patient;

import com.core2web.controller.patient.BodyParametersController;
import com.core2web.services.ai_services.whrCalculatorAI;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;

public class WaistHipRatioCalculator {
    private VBox view;
    private Runnable onBack;
    private PatientDashboard dashboard;

    private final String LIGHT_BG = "#f8dbe3";
    private final String CARD_BG = "#FFFFFF";
    private final String DARK_BG = "#3d1f2b";
    private final String TEXT_DARK = "#170b23";
    private final String SECTION_HEADER = "#855065";
    private final String ACCENT_PINK = "#b7135b";
    private final String BORDER_COLOR = "#f3c2cd";
    private final String TAKEN_GREEN = "#00796b";
    private final String WARNING_ORANGE = "#e65100";
    private final String DUE_RED = "#d32f2f";

    private final String COMMON_CARD_STYLE =
        "-fx-background-color: #FFFFFF;" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: #f3c2cd;" +
        "-fx-border-width: 1.5;" +
        "-fx-border-radius: 18;" +
        "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.05), 15, 0.1, 0, 4);";

    private Label resultWHR;
    private Label resultCategory;
    private Label resultMessage;
    private VBox tipsBox;
    private Button getAITipsBtn;
    private Button saveLocalBtn;

    private String generatedAITips = "No tips generated.";

    private String currentGender = "";
    private double currentWaist = 0;
    private double currentHip = 0;
    private double currentWHR = 0;
    private String currentCategory = "";

    private final BodyParametersController controller = new BodyParametersController();

    public WaistHipRatioCalculator(Runnable onBack, PatientDashboard dashboard) {
        this.onBack = onBack;
        this.dashboard = dashboard;
        createView();
    }

    private Button createClearBackButton() {
        Button backBtn = new Button("⟵  Back to Body Metrics");
        backBtn.setStyle(
            "-fx-background-color: #ffffff; -fx-text-fill: " + ACCENT_PINK + ";" +
            "-fx-font-family: 'Arial'; -fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-background-radius: 25; -fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 1.5; -fx-border-radius: 25; -fx-padding: 10 22 10 18;" +
            "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(183,19,91,0.1), 8, 0.1, 0, 2);"
        );
        return backBtn;
    }

    private void createView() {
        view = new VBox(20);
        view.setPadding(new Insets(35, 40, 40, 40));
        view.setStyle("-fx-background-color: " + LIGHT_BG + ";");

        Button backBtn = createClearBackButton();
        backBtn.setOnAction(e -> onBack.run());

        HBox backRow = new HBox(backBtn);
        backRow.setAlignment(Pos.CENTER_LEFT);
        view.getChildren().add(backRow);

        VBox titleBox = new VBox(5);
        Label title = new Label("📏 Waist-Hip Ratio Calculator");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label subtitle = new Label("Assess your body fat distribution");
        subtitle.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(title, subtitle);
        view.getChildren().add(titleBox);

        HBox mainContent = new HBox(30);

        // ── Input Card ──
        VBox inputCard = new VBox(20);
        inputCard.setStyle(COMMON_CARD_STYLE);
        inputCard.setPadding(new Insets(30));
        inputCard.setMinWidth(480);

        Label inputTitle = new Label("Enter Your Measurements");
        inputTitle.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label genderLabel = new Label("Gender");
        genderLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        HBox genderBox = new HBox(15);
        ToggleGroup genderGroup = new ToggleGroup();
        RadioButton femaleRb = new RadioButton("Female");
        femaleRb.setToggleGroup(genderGroup);
        femaleRb.setSelected(true);
        femaleRb.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px;");
        RadioButton maleRb = new RadioButton("Male");
        maleRb.setToggleGroup(genderGroup);
        maleRb.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px;");
        genderBox.getChildren().addAll(femaleRb, maleRb);

        Label waistLabel = new Label("Waist Circumference (cm)");
        waistLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        TextField waistField = createStyledTextField("Measure at narrowest point");

        Label hipLabel = new Label("Hip Circumference (cm)");
        hipLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        TextField hipField = createStyledTextField("Measure at widest point");

        Button calculateBtn = new Button("Calculate WHR →");
        calculateBtn.setMaxWidth(Double.MAX_VALUE);
        calculateBtn.setStyle(
            "-fx-background-color: " + DARK_BG + "; -fx-text-fill: white;" +
            "-fx-font-family: 'Arial'; -fx-font-size: 16px; -fx-font-weight: bold;" +
            "-fx-background-radius: 25; -fx-padding: 14 0; -fx-cursor: hand;"
        );

        Button clearBtn = new Button("Clear All");
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + SECTION_HEADER + ";" +
            "-fx-font-family: 'Arial'; -fx-font-size: 14px;" +
            "-fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 25;" +
            "-fx-background-radius: 25; -fx-padding: 12 0; -fx-cursor: hand;"
        );

        inputCard.getChildren().addAll(
            inputTitle, genderLabel, genderBox,
            waistLabel, waistField,
            hipLabel, hipField,
            calculateBtn, clearBtn
        );

        // ── Result Card ──
        VBox resultCard = new VBox(18);
        resultCard.setStyle(COMMON_CARD_STYLE);
        resultCard.setPadding(new Insets(30));
        resultCard.setMinWidth(480);
        resultCard.setAlignment(Pos.TOP_CENTER);

        Label resultTitle = new Label("Your WHR Result");
        resultTitle.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        resultWHR = new Label("--");
        resultWHR.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 42px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        resultCategory = new Label("Enter measurements");
        resultCategory.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 16px; -fx-font-weight: bold;");

        resultMessage = new Label("Enter your waist and hip circumference.");
        resultMessage.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        resultMessage.setWrapText(true);
        resultMessage.setTextAlignment(TextAlignment.CENTER);
        resultMessage.setMaxWidth(400);

        VBox categoriesBox = new VBox(8);
        categoriesBox.setStyle("-fx-background-color: " + LIGHT_BG + "; -fx-background-radius: 12; -fx-padding: 15;");
        Label catTitle = new Label("WHR Categories (Female):");
        catTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        categoriesBox.getChildren().addAll(
            catTitle,
            createCategoryRow("Low Risk", "≤ 0.80", TAKEN_GREEN),
            createCategoryRow("Moderate Risk", "0.81 - 0.85", WARNING_ORANGE),
            createCategoryRow("High Risk", "> 0.85", DUE_RED)
        );

        getAITipsBtn = new Button("🤖 Get AI Personalized Tips");
        getAITipsBtn.setMaxWidth(Double.MAX_VALUE);
        getAITipsBtn.setStyle(
            "-fx-background-color: " + ACCENT_PINK + "; -fx-text-fill: white;" +
            "-fx-font-family: 'Arial'; -fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-background-radius: 20; -fx-padding: 10 0; -fx-cursor: hand;"
        );
        getAITipsBtn.setVisible(false);
        getAITipsBtn.setManaged(false);

        saveLocalBtn = new Button("💾 Save WHR to Database");
        saveLocalBtn.setMaxWidth(Double.MAX_VALUE);
        saveLocalBtn.setStyle(
            "-fx-background-color: #00796b; -fx-text-fill: white;" +
            "-fx-font-family: 'Arial'; -fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-background-radius: 20; -fx-padding: 10 0; -fx-cursor: hand;"
        );
        saveLocalBtn.setVisible(false);
        saveLocalBtn.setManaged(false);

        tipsBox = new VBox(10);
        tipsBox.setVisible(false);
        tipsBox.setManaged(false);

        resultCard.getChildren().addAll(
            resultTitle, resultWHR, resultCategory, resultMessage,
            categoriesBox, getAITipsBtn, saveLocalBtn, tipsBox
        );

        HBox.setHgrow(inputCard, Priority.ALWAYS);
        HBox.setHgrow(resultCard, Priority.ALWAYS);
        mainContent.getChildren().addAll(inputCard, resultCard);
        view.getChildren().add(mainContent);

        // ══════════════════════════════════════════
        //  Calculate Button
        // ══════════════════════════════════════════
        calculateBtn.setOnAction(e -> {
            try {
                String waistText = waistField.getText().trim();
                String hipText = hipField.getText().trim();
                currentGender = femaleRb.isSelected() ? "Female" : "Male";

                if (waistText.isEmpty() || hipText.isEmpty()) {
                    showError("Please enter both measurements!");
                    return;
                }

                currentWaist = Double.parseDouble(waistText);
                currentHip = Double.parseDouble(hipText);

                if (currentWaist <= 0 || currentHip <= 0) {
                    showError("Values must be positive!");
                    return;
                }

                currentWHR = currentWaist / currentHip;
                currentWHR = Math.round(currentWHR * 100.0) / 100.0;

                displayWHRResult();

                saveLocalBtn.setVisible(true);
                saveLocalBtn.setManaged(true);

            } catch (NumberFormatException ex) {
                showError("Please enter valid numbers!");
            }
        });

        // ══════════════════════════════════════════
        //  AI Tips Button
        // ══════════════════════════════════════════
        getAITipsBtn.setOnAction(e -> {
            getAITipsBtn.setDisable(true);
            getAITipsBtn.setText("⏳ Analyzing WHR and fetching AI Tips...");

            tipsBox.getChildren().clear();
            tipsBox.setVisible(true);
            tipsBox.setManaged(true);

            Label loadingLabel = new Label("Communicating with AI Model. Please wait...");
            loadingLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px; -fx-font-style: italic;");
            tipsBox.getChildren().add(loadingLabel);

            new Thread(() -> {
                whrCalculatorAI aiService = new whrCalculatorAI();
                String[] aiTips = aiService.getWHRTips(currentWHR, currentCategory);

                Platform.runLater(() -> {
                    updateUIWithAITips(aiTips);
                    getAITipsBtn.setDisable(false);
                    getAITipsBtn.setText("🤖 Refresh AI Tips");
                });
            }).start();
        });

        // ══════════════════════════════════════════
        //  Save Button → Local Store + Firebase
        // ══════════════════════════════════════════
        saveLocalBtn.setOnAction(e -> {
            saveLocalBtn.setDisable(true);
            saveLocalBtn.setText("⏳ Saving Data...");

            LocalBodyMetricsStore.waist = currentWaist;
            LocalBodyMetricsStore.hip = currentHip;
            LocalBodyMetricsStore.gender = currentGender;
            LocalBodyMetricsStore.whrValue = currentWHR;
            LocalBodyMetricsStore.whrCategory = currentCategory;
            LocalBodyMetricsStore.whrAITips = generatedAITips;
            LocalBodyMetricsStore.isWhrSavedLocally = true;

            new Thread(() -> {
                boolean isSavedToFirebase = controller.saveWHRData(
                    currentWaist,
                    currentHip,
                    currentWHR,
                    currentCategory,
                    generatedAITips
                );

                Platform.runLater(() -> {
                    saveLocalBtn.setDisable(false);
                    saveLocalBtn.setText("💾 Save WHR to Database");

                    if (isSavedToFirebase) {
                        showAlert(Alert.AlertType.INFORMATION, "Save Status",
                            "✅ WHR saved successfully!\n\n" +
                            "Gender: " + currentGender + "\n" +
                            "Waist: " + currentWaist + " cm\n" +
                            "Hip: " + currentHip + " cm\n" +
                            "WHR: " + currentWHR + " (" + currentCategory + ")\n\n" +
                            "All data pushed to Firebase cloud.");
                    } else {
                        showAlert(Alert.AlertType.WARNING, "Save Status",
                            "⚠️ Saved locally, but failed to sync with Firebase.\nPlease check your internet connection.");
                    }
                });
            }).start();
        });

        // ══════════════════════════════════════════
        //  Clear Button
        // ══════════════════════════════════════════
        clearBtn.setOnAction(e -> {
            waistField.clear();
            hipField.clear();
            femaleRb.setSelected(true);

            currentGender = "";
            currentWaist = 0;
            currentHip = 0;
            currentWHR = 0;
            currentCategory = "";
            generatedAITips = "No tips generated.";

            resetResult();

            saveLocalBtn.setVisible(false);
            saveLocalBtn.setManaged(false);
            getAITipsBtn.setVisible(false);
            getAITipsBtn.setManaged(false);
            tipsBox.setVisible(false);
            tipsBox.setManaged(false);
            tipsBox.getChildren().clear();
        });
    }

    private void displayWHRResult() {
        resultWHR.setText(String.valueOf(currentWHR));

        String color, message;
        boolean isFemale = currentGender.equals("Female");

        double lowThreshold = isFemale ? 0.80 : 0.90;
        double modThreshold = isFemale ? 0.85 : 0.99;

        if (currentWHR <= lowThreshold) {
            currentCategory = "Low Risk ✓";
            color = TAKEN_GREEN;
            message = "Excellent! Your WHR indicates a healthy fat distribution.";
        } else if (currentWHR <= modThreshold) {
            currentCategory = "Moderate Risk ⚠";
            color = WARNING_ORANGE;
            message = "Your WHR indicates moderate health risk.";
        } else {
            currentCategory = "High Risk ⚠";
            color = DUE_RED;
            message = "Your WHR indicates high health risk. Consult a doctor.";
        }

        resultCategory.setText(currentCategory);
        resultCategory.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 18px; -fx-font-weight: bold;");
        resultWHR.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 42px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        resultMessage.setText(message);

        getAITipsBtn.setVisible(true);
        getAITipsBtn.setManaged(true);
        getAITipsBtn.setText("🤖 Get AI Personalized Tips");
    }

    private void updateUIWithAITips(String[] tips) {
        tipsBox.getChildren().clear();
        StringBuilder tipsBuilder = new StringBuilder();

        Label tipsTitle = new Label("💡 AI Personalized Health Tips:");
        tipsTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        tipsBox.getChildren().add(tipsTitle);

        if (tips == null || tips.length == 0) {
            generatedAITips = "Maintain a healthy diet and stay active.";
            tipsBox.getChildren().add(new Label(generatedAITips));
            return;
        }

        for (String tip : tips) {
            String cleanTip = tip.replaceAll("^[0-9-.*)]+\\s*", "").trim();
            if (!cleanTip.isEmpty()) {
                Label tipLabel = new Label("✔ " + cleanTip);
                tipLabel.setStyle(
                    "-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;" +
                    "-fx-background-color: " + LIGHT_BG + "; -fx-padding: 8 15;" +
                    "-fx-background-radius: 10;"
                );
                tipLabel.setMaxWidth(Double.MAX_VALUE);
                tipLabel.setWrapText(true);
                tipsBox.getChildren().add(tipLabel);

                tipsBuilder.append("✔ ").append(cleanTip).append("\n");
            }
        }

        generatedAITips = tipsBuilder.toString();
    }

    private void resetResult() {
        resultWHR.setText("--");
        resultWHR.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 42px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        resultCategory.setText("Enter measurements");
        resultCategory.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 16px; -fx-font-weight: bold;");
        resultMessage.setText("Enter your waist and hip circumference.");
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Invalid Input");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private HBox createCategoryRow(String category, String range, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Region colorDot = new Region();
        colorDot.setMinSize(12, 12);
        colorDot.setMaxSize(12, 12);
        colorDot.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 50;");

        Label catLabel = new Label(category);
        catLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 12px;");
        catLabel.setMinWidth(120);

        Label rangeLabel = new Label(range);
        rangeLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");

        row.getChildren().addAll(colorDot, catLabel, rangeLabel);
        return row;
    }

    private TextField createStyledTextField(String placeholder) {
        TextField field = new TextField();
        field.setPromptText(placeholder);
        field.setPrefHeight(45);
        field.setStyle(
            "-fx-background-color: " + LIGHT_BG + ";" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-radius: 12;" +
            "-fx-padding: 10 15;" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + TEXT_DARK + ";"
        );
        return field;
    }

    public VBox getView() {
        return view;
    }
}
