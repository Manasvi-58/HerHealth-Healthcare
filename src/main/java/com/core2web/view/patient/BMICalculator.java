
package com.core2web.view.patient;
import com.core2web.controller.patient.BodyParametersController;
import com.core2web.services.ai_services.bmiCalculator;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class BMICalculator {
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

    private Label resultBMI;
    private Label resultCategory;
    private Label resultMessage;
    private VBox tipsBox;
    private Button getAITipsBtn;
    private Button saveLocalBtn;

    private String generatedAITips = "No tips generated.";

    private int currentAge = 0;
    private String currentGender = "";
    private double currentHeight = 0;
    private double currentWeight = 0;
    private double currentBMI = 0;
    private String currentCategory = "";

    private final BodyParametersController controller = new BodyParametersController();

    public BMICalculator(Runnable onBack, PatientDashboard dashboard) {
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
        Label title = new Label("⚖ BMI Calculator");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label subtitle = new Label("Calculate your Body Mass Index");
        subtitle.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(title, subtitle);
        view.getChildren().add(titleBox);

        HBox mainContent = new HBox(30);

        // ── Input Card ──
        VBox inputCard = new VBox(20);
        inputCard.setStyle(COMMON_CARD_STYLE);
        inputCard.setPadding(new Insets(30));
        inputCard.setMinWidth(480);

        Label genderLabel = new Label("Gender");
        genderLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        HBox genderBox = new HBox(15);
        ToggleGroup genderGroup = new ToggleGroup();
        RadioButton femaleRb = new RadioButton("Female");
        femaleRb.setToggleGroup(genderGroup);
        femaleRb.setSelected(true);
        RadioButton maleRb = new RadioButton("Male");
        maleRb.setToggleGroup(genderGroup);
        genderBox.getChildren().addAll(femaleRb, maleRb);

        TextField ageField = createStyledTextField("Enter your age");
        TextField heightField = createStyledTextField("Enter height in cm");
        TextField weightField = createStyledTextField("Enter weight in kg");

        Button calculateBtn = new Button("Calculate BMI →");
        calculateBtn.setMaxWidth(Double.MAX_VALUE);
        calculateBtn.setStyle("-fx-background-color: " + DARK_BG + "; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 25; -fx-padding: 14 0; -fx-cursor: hand;");

        Button clearBtn = new Button("Clear All");
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + SECTION_HEADER + "; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 25; -fx-background-radius: 25; -fx-padding: 12 0; -fx-cursor: hand;");

        inputCard.getChildren().addAll(
            new Label("Enter Your Details"),
            genderLabel, genderBox,
            new Label("Age"), ageField,
            new Label("Height (cm)"), heightField,
            new Label("Weight (kg)"), weightField,
            calculateBtn, clearBtn
        );

        // ── Result Card ──
        VBox resultCard = new VBox(18);
        resultCard.setStyle(COMMON_CARD_STYLE);
        resultCard.setPadding(new Insets(30));
        resultCard.setMinWidth(480);
        resultCard.setAlignment(Pos.TOP_CENTER);

        resultBMI = new Label("--");
        resultBMI.setStyle("-fx-font-size: 42px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        resultCategory = new Label("Enter your details to calculate");
        resultMessage = new Label("Fill in your height and weight to get your BMI analysis.");

        getAITipsBtn = new Button("🤖 Get AI Personalized Tips");
        getAITipsBtn.setMaxWidth(Double.MAX_VALUE);
        getAITipsBtn.setStyle("-fx-background-color: " + ACCENT_PINK + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 10 0; -fx-cursor: hand;");
        getAITipsBtn.setVisible(false);
        getAITipsBtn.setManaged(false);

        saveLocalBtn = new Button("💾 Save BMI to Database");
        saveLocalBtn.setMaxWidth(Double.MAX_VALUE);
        saveLocalBtn.setStyle("-fx-background-color: #00796b; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 10 0; -fx-cursor: hand;");
        saveLocalBtn.setVisible(false);
        saveLocalBtn.setManaged(false);

        tipsBox = new VBox(10);
        tipsBox.setVisible(false);
        tipsBox.setManaged(false);

        resultCard.getChildren().addAll(
            new Label("Your BMI Result"),
            resultBMI, resultCategory, resultMessage,
            getAITipsBtn, saveLocalBtn, tipsBox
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
                currentAge = Integer.parseInt(ageField.getText().trim());
                currentHeight = Double.parseDouble(heightField.getText().trim());
                currentWeight = Double.parseDouble(weightField.getText().trim());
                currentGender = femaleRb.isSelected() ? "Female" : "Male";

                if (currentAge <= 0 || currentHeight <= 0 || currentWeight <= 0) {
                    showAlert(Alert.AlertType.WARNING, "Validation Error", "Age, Height and Weight must be greater than zero!");
                    return;
                }

                double heightInMeters = currentHeight / 100.0;
                currentBMI = Math.round((currentWeight / (heightInMeters * heightInMeters)) * 10.0) / 10.0;

                displayBMIResult();

                saveLocalBtn.setVisible(true);
                saveLocalBtn.setManaged(true);

            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Invalid Input", "Please enter valid numbers!");
            }
        });

        // ══════════════════════════════════════════
        //  AI Tips Button
        // ══════════════════════════════════════════
        getAITipsBtn.setOnAction(e -> {
            getAITipsBtn.setDisable(true);
            getAITipsBtn.setText("⏳ Fetching Tips...");
            tipsBox.setVisible(true);
            tipsBox.setManaged(true);

            new Thread(() -> {
                bmiCalculator aiService = new bmiCalculator();
                String[] aiTips = aiService.getBMITips(
                    currentAge, currentGender, currentHeight, currentWeight, currentBMI, currentCategory
                );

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

            LocalBodyMetricsStore.age = currentAge;
            LocalBodyMetricsStore.gender = currentGender;
            LocalBodyMetricsStore.height = currentHeight;
            LocalBodyMetricsStore.weight = currentWeight;
            LocalBodyMetricsStore.bmiValue = currentBMI;
            LocalBodyMetricsStore.bmiCategory = currentCategory;
            LocalBodyMetricsStore.bmiAITips = generatedAITips;
            LocalBodyMetricsStore.isBmiSavedLocally = true;

            new Thread(() -> {
                boolean isSavedToFirebase = controller.saveBMIData(
                    currentAge,
                    currentGender,
                    currentHeight,
                    currentWeight,
                    currentBMI,
                    currentCategory,
                    generatedAITips
                );

                Platform.runLater(() -> {
                    saveLocalBtn.setDisable(false);
                    saveLocalBtn.setText("💾 Save BMI to Database");

                    if (isSavedToFirebase) {
                        showAlert(Alert.AlertType.INFORMATION, "Save Status",
                            "✅ BMI saved successfully!\n\n" +
                            "Age: " + currentAge + "\n" +
                            "Gender: " + currentGender + "\n" +
                            "Height: " + currentHeight + " cm\n" +
                            "Weight: " + currentWeight + " kg\n" +
                            "BMI: " + currentBMI + " (" + currentCategory + ")\n\n" +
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
            ageField.clear();
            heightField.clear();
            weightField.clear();
            femaleRb.setSelected(true);

            currentAge = 0;
            currentGender = "";
            currentHeight = 0;
            currentWeight = 0;
            currentBMI = 0;
            currentCategory = "";
            generatedAITips = "No tips generated.";

            resultBMI.setText("--");
            resultCategory.setText("Enter your details to calculate");
            resultMessage.setText("Fill in your height and weight to get your BMI analysis.");

            saveLocalBtn.setVisible(false);
            saveLocalBtn.setManaged(false);
            getAITipsBtn.setVisible(false);
            getAITipsBtn.setManaged(false);
            tipsBox.setVisible(false);
            tipsBox.setManaged(false);
            tipsBox.getChildren().clear();
        });
    }

    private void displayBMIResult() {
        resultBMI.setText(String.valueOf(currentBMI));

        if (currentBMI < 18.5) {
            currentCategory = "Underweight";
        } else if (currentBMI < 25.0) {
            currentCategory = "Normal Weight";
        } else if (currentBMI < 30.0) {
            currentCategory = "Overweight";
        } else {
            currentCategory = "Obese";
        }

        resultCategory.setText(currentCategory);
        resultMessage.setText("Your calculated BMI is " + currentBMI + " which falls under " + currentCategory + ".");

        getAITipsBtn.setVisible(true);
        getAITipsBtn.setManaged(true);
    }

    private void updateUIWithAITips(String[] tips) {
        tipsBox.getChildren().clear();
        StringBuilder tipsBuilder = new StringBuilder();

        if (tips == null || tips.length == 0) {
            generatedAITips = "Drink water, eat healthy, exercise daily.";
            tipsBox.getChildren().add(new Label(generatedAITips));
            return;
        }

        int count = 0;
        for (String tip : tips) {
            String cleanTip = tip
                .replaceAll("(?i)^(tip\\s*\\d*\\s*:?\\s*)", "")
                .replaceAll("^[0-9]+[\\.)]\\s*", "")
                .replaceAll("^[*\\-_•✔✓]+\\s*", "")
                .replaceAll("\\*\\*", "")
                .trim();

            if (cleanTip.isEmpty() || cleanTip.toLowerCase().contains("think")) continue;

            Label tipLabel = new Label("✔  " + cleanTip);
            tipLabel.setStyle("-fx-text-fill: #170b23; -fx-font-size: 13px; -fx-padding: 5;");
            tipLabel.setWrapText(true);
            tipLabel.setMaxWidth(400);
            tipsBox.getChildren().add(tipLabel);

            tipsBuilder.append("✔ ").append(cleanTip).append("\n");

            count++;
            if (count == 3) break;
        }

        generatedAITips = tipsBuilder.toString();
    }

    private TextField createStyledTextField(String placeholder) {
        TextField field = new TextField();
        field.setPromptText(placeholder);
        field.setPrefHeight(45);
        field.setStyle(
            "-fx-background-color: " + LIGHT_BG + ";" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 10 15;" +
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + TEXT_DARK + ";"
        );
        return field;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public VBox getView() {
        return view;
    }
}
