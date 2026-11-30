
package com.core2web.view.patient;
import com.core2web.controller.patient.BodyParametersController;
import com.core2web.controller.patient.PatientHistoryController;
import com.core2web.model.patient.BodyParametersDB;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.TextAlignment;

import java.util.Map;

public class BodyMatricesButton {

    private VBox view;
    private Runnable back;
    private ScrollPane contentScrollPane;
    private PatientDashboard dashboard;

    // Controllers
    private final BodyParametersController bodyController = new BodyParametersController();
    private final PatientHistoryController patientHistoryController = new PatientHistoryController();

    private Button saveAllBtn;

    // COLORS
    private final String LIGHT_BG = "#f8dbe3";
    private final String CARD_BG = "#FFFFFF";
    private final String DARK_BG = "#3d1f2b";
    private final String TEXT_DARK = "#170b23";
    private final String SECTION_HEADER = "#855065";
    private final String ACCENT_PINK = "#b7135b";
    private final String BORDER_COLOR = "#f3c2cd";
    private final String SUCCESS_GREEN = "#27AE60";
    private final String DANGER_RED = "#E74C3C";

    private final String COMMON_CARD_STYLE = "-fx-background-color: #FFFFFF;" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: #f3c2cd;" +
            "-fx-border-width: 1.5;" +
            "-fx-border-radius: 18;" +
            "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.05), 15, 0.1, 0, 4);";

    public BodyMatricesButton(
            Runnable back,
            ScrollPane contentScrollPane,
            PatientDashboard dashboard) {

        this.back = back;
        this.contentScrollPane = contentScrollPane;
        this.dashboard = dashboard;

        createView();
    }

    private void createView() {
        view = new VBox(30);
        view.setPadding(new Insets(35, 40, 40, 40));
        view.setStyle("-fx-background-color: " + LIGHT_BG + ";");

        // Header
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);
        Label title = new Label("〰 Body Metrics");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: "
                + TEXT_DARK + ";");
        Label subtitle = new Label("Track and calculate your body measurements for better health insights");
        subtitle.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        saveAllBtn = new Button("☁️ Save All data");
        saveAllBtn.setStyle(
                "-fx-background-color: " + ACCENT_PINK + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-family: 'Arial';" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 25;" +
                "-fx-padding: 12 24;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.3), 10, 0.1, 0, 3);"
        );
        saveAllBtn.setOnAction(e -> handleSaveAllToFirebase());

        header.getChildren().addAll(titleBox, spacer, saveAllBtn);
        view.getChildren().add(header);

        // Cards Row
        HBox cardsRow = new HBox(30);
        cardsRow.setAlignment(Pos.CENTER);

        VBox bmiCard = createCalculatorCard("⚖", "BMI Calculator", "Body Mass Index",
                "Calculate your BMI to check if your weight is healthy for your height.",
                "Underweight · Normal · Overweight · Obese", ACCENT_PINK);

        Button bmiBtn = (Button) bmiCard.getChildren().get(bmiCard.getChildren().size() - 1);
        bmiBtn.setOnAction(e -> {
            try {
                Runnable callBack = () -> {
                    contentScrollPane.setContent(view);
                    contentScrollPane.setVvalue(0);
                };
                BMICalculator bmiPage = new BMICalculator(callBack, dashboard);
                contentScrollPane.setContent(bmiPage.getView());
                contentScrollPane.setVvalue(0);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox whrCard = createCalculatorCard("📏", "Waist-Hip Ratio Calculator", "WHR Analysis",
                "Calculate your Waist-to-Hip ratio to assess fat distribution and health risks.",
                "Low Risk · Moderate Risk · High Risk", "#e65100");

        Button whrBtn = (Button) whrCard.getChildren().get(whrCard.getChildren().size() - 1);
        whrBtn.setOnAction(e -> {
            try {
                Runnable callBack = () -> {
                    contentScrollPane.setContent(view);
                    contentScrollPane.setVvalue(0);
                };
                WaistHipRatioCalculator whrPage = new WaistHipRatioCalculator(callBack, dashboard);
                contentScrollPane.setContent(whrPage.getView());
                contentScrollPane.setVvalue(0);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        cardsRow.getChildren().addAll(bmiCard, whrCard);
        view.getChildren().add(cardsRow);

        Label infoTitle = new Label("💡 Why Body Metrics Matter");
        infoTitle.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: "
                + TEXT_DARK + ";");
        view.getChildren().add(infoTitle);

        HBox infoCards = new HBox(20);
        infoCards.getChildren().addAll(
                createInfoCard("🫀", "Heart Health", "Regular tracking helps monitor cardiovascular risk."),
                createInfoCard("🧬", "Hormonal Balance", "BMI and WHR impact hormonal balance in women."),
                createInfoCard("💪", "Fitness Goals", "Understanding metrics helps set realistic fitness goals."),
                createInfoCard("🛡", "Disease Prevention", "Early detection prevents diabetes, PCOD, and more."));
        view.getChildren().add(infoCards);
    }

    private void handleSaveAllToFirebase() {
        
        if (!LocalBodyMetricsStore.isBmiSavedLocally && !LocalBodyMetricsStore.isWhrSavedLocally) {
            showCustomAlert(false, "No Data Found", 
                "Please calculate and save BMI or WHR locally first from their respective pages.");
            return;
        }

        saveAllBtn.setDisable(true);
        saveAllBtn.setText("⏳ Saving to Cloud...");

        new Thread(() -> {
            try {
                String patientEmail = dashboard.getLoggedInEmail(); 
                
                if (patientEmail == null || patientEmail.trim().isEmpty()) {
                    Platform.runLater(() -> {
                        showCustomAlert(false, "Login Error", "Patient email not found. Please login again.");
                        resetSaveButton();
                    });
                    return;
                }

                Map<String, Object> patientData = patientHistoryController.getPatientDetails(patientEmail);
                
                if (patientData == null || patientData.isEmpty() || patientData.get("patientId") == null) {
                    Platform.runLater(() -> {
                        showCustomAlert(false, "ID Missing", "Patient ID not found in database for: " + patientEmail);
                        resetSaveButton();
                    });
                    return;
                }

                String patientId = patientData.get("patientId").toString();

                BodyParametersDB model = new BodyParametersDB();
                model.setPatientId(patientId);
                model.setPatientEmail(patientEmail);

                if (LocalBodyMetricsStore.isBmiSavedLocally) {
                    model.setBmiValue(LocalBodyMetricsStore.bmiValue);
                    model.setBmiCategory(LocalBodyMetricsStore.bmiCategory);
                    model.setBmiAITips(LocalBodyMetricsStore.bmiAITips);
                }

                if (LocalBodyMetricsStore.isWhrSavedLocally) {
                    model.setWhrValue(LocalBodyMetricsStore.whrValue);
                    model.setWhrCategory(LocalBodyMetricsStore.whrCategory);
                    model.setWhrAITips(LocalBodyMetricsStore.whrAITips);
                }

                boolean success = bodyController.saveAllData(model);

                Platform.runLater(() -> {
                    if (success) {
                        StringBuilder msg = new StringBuilder("Data successfully saved to Firebase!\n\n");
                        if (LocalBodyMetricsStore.isBmiSavedLocally) {
                            msg.append("✔ BMI: ").append(LocalBodyMetricsStore.bmiValue)
                               .append(" (").append(LocalBodyMetricsStore.bmiCategory).append(")\n");
                        }
                        if (LocalBodyMetricsStore.isWhrSavedLocally) {
                            msg.append("✔ WHR: ").append(LocalBodyMetricsStore.whrValue)
                               .append(" (").append(LocalBodyMetricsStore.whrCategory).append(")");
                        }
                        
                        showCustomAlert(true, "Success! ✅", msg.toString());
                        
                        LocalBodyMetricsStore.clearAll();
                    } else {
                        showCustomAlert(false, "Save Failed", "Could not save data to Firebase. Please try again.");
                    }
                    resetSaveButton();
                });

            } catch (Exception ex) {
                ex.printStackTrace();
                Platform.runLater(() -> {
                    showCustomAlert(false, "Error", "Error: " + ex.getMessage());
                    resetSaveButton();
                });
            }
        }).start();
    }

    private void resetSaveButton() {
        saveAllBtn.setDisable(false);
        saveAllBtn.setText("☁️ Save All to Firebase");
    }

    private void showCustomAlert(boolean isSuccess, String title, String message) {
        Alert alert = new Alert(isSuccess ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private VBox createCalculatorCard(String icon, String title, String subtitle,
            String description, String categories, String accentColor) {
        VBox card = new VBox(18);
        card.setStyle(COMMON_CARD_STYLE);
        card.setPadding(new Insets(35));
        card.setMinWidth(450);
        card.setMinHeight(380);
        card.setAlignment(Pos.TOP_CENTER);

        StackPane iconCircle = new StackPane();
        Circle circle = new Circle(40);
        circle.setFill(Color.web(accentColor, 0.12));
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 40px;");
        iconCircle.getChildren().addAll(circle, iconLabel);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: "
                + TEXT_DARK + ";");

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setStyle("-fx-text-fill: " + accentColor + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        descLabel.setWrapText(true);
        descLabel.setTextAlignment(TextAlignment.CENTER);
        descLabel.setMaxWidth(380);

        Label catLabel = new Label(categories);
        catLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px; -fx-background-color: "
                + LIGHT_BG + "; -fx-padding: 6 16; -fx-background-radius: 15;");

        Button calcBtn = new Button("Calculate Now →");
        calcBtn.setMaxWidth(Double.MAX_VALUE);
        calcBtn.setStyle(
                "-fx-background-color: " + DARK_BG + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-family: 'Arial';" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-padding: 14 0;" +
                        "-fx-cursor: hand;");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(iconCircle, titleLabel, subtitleLabel, descLabel, catLabel, spacer, calcBtn);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private VBox createInfoCard(String icon, String title, String desc) {
        VBox card = new VBox(10);
        card.setStyle(COMMON_CARD_STYLE);
        card.setPadding(new Insets(20));
        card.setMinHeight(150);
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 28px;");
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: "
                + TEXT_DARK + ";");
        Label descLabel = new Label(desc);
        descLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");
        descLabel.setWrapText(true);
        card.getChildren().addAll(iconLabel, titleLabel, descLabel);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    public VBox getView() {
        return view;
    }
}
