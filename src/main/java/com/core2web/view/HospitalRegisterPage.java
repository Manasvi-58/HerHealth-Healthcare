package com.core2web.view;

import com.core2web.controller.hospital.HospitalController;
import com.core2web.dao.user.UserDao;
import com.core2web.model.hospital.HospitalDB;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class HospitalRegisterPage {

    // === Theme Colors ===
    private static final String DARK = "#681F35";
    private static final String TEXT = "#3D1F26";
    private static final String WHITE = "#FFFFFF";
    private static final String LIGHT_PINK = "#FBE5E8";
    private static final String BORDER = "#F1D7DC";
    private static final String CARD = "#FFFDFC";
    private static final String INPUT_BG = "#FFF8FA";
    private static final String INPUT_BORDER = "#E8C5CD";

    private Runnable backToLogin;
    private Runnable onRegisterSuccess;

    private final HospitalController hospitalController = new HospitalController();

    public Scene getScene(Runnable backToLogin, Runnable onRegisterSuccess) {
        this.backToLogin = backToLogin;
        this.onRegisterSuccess = onRegisterSuccess;

        BorderPane root = new BorderPane();
        root.setPrefSize(1600, 900);
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #FFFDFC 0%, #FFF0F2 25%, #F8DDE3 50%, #EDBFB6 75%, #D9A5AE 100%);");

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox mainContainer = new VBox(20);
        mainContainer.setAlignment(Pos.TOP_CENTER);
        mainContainer.setPadding(new Insets(30, 50, 80, 50));

        // --- Header ---
        HBox headerBox = createHeader();
        mainContainer.getChildren().add(headerBox);

        // --- Form Card ---
        VBox formCard = createFormCard();
        mainContainer.getChildren().add(formCard);

        scrollPane.setContent(mainContainer);
        root.setCenter(scrollPane);

        return new Scene(root, 1600, 900);
    }

    private HBox createHeader() {
        Button backBtn = new Button("← Back to Login");
        backBtn.setCursor(Cursor.HAND);
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + DARK + ";" +
                "-fx-font-size: 16px; -fx-font-weight: bold; -fx-border-color: " + DARK + ";" +
                "-fx-border-radius: 20; -fx-padding: 8 20;");
        backBtn.setOnAction(e -> {
            if (backToLogin != null) backToLogin.run();
        });
        backBtn.setOnMouseEntered(e -> backBtn.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-border-radius: 20; -fx-padding: 8 20;"));
        backBtn.setOnMouseExited(e -> backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + DARK + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-border-color: " + DARK + "; -fx-border-radius: 20; -fx-padding: 8 20;"));

        VBox titleBox = new VBox(5);
        titleBox.setAlignment(Pos.CENTER);
        Label title = new Label("Hospital Registration");
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        Label subTitle = new Label("Register your Hospital/Clinic on HerHealth Platform");
        subTitle.setStyle("-fx-font-size: 16px; -fx-text-fill: " + TEXT + ";");
        titleBox.getChildren().addAll(title, subTitle);

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        
        titleBox.translateXProperty().bind(header.widthProperty().divide(2).subtract(titleBox.widthProperty().divide(2)).subtract(backBtn.widthProperty()));

        header.getChildren().addAll(backBtn, titleBox);
        return header;
    }

    private VBox createFormCard() {
        VBox card = new VBox(30);
        card.setPadding(new Insets(40, 60, 40, 60));
        card.setMaxWidth(1000);
        card.setStyle("-fx-background-color: " + CARD + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + BORDER + "; -fx-border-radius: 20; -fx-border-width: 1.5;" +
                "-fx-effect: dropshadow(gaussian, rgba(104,31,53,0.15), 30, 0.1, 0, 10);");

        // === Section 1: Basic Information ===
        GridPane basicInfo = new GridPane();
        basicInfo.setHgap(40); basicInfo.setVgap(20);
        TextField hospitalName = createTextField("e.g. City Care Hospital");
        TextField email = createTextField("hospital@email.com");
        TextField contactNo = createTextField("+91 98765 43210");
        TextField emergencyNo = createTextField("e.g. 108 / Ambulance No");
        
        basicInfo.add(createLabeledField("Hospital Name *", hospitalName), 0, 0);
        basicInfo.add(createLabeledField("Email Address *", email), 1, 0);
        basicInfo.add(createLabeledField("Contact Number *", contactNo), 0, 1);
        basicInfo.add(createLabeledField("Emergency Number", emergencyNo), 1, 1);
        
        // === Section 2: Legal & Operational ===
        GridPane legalInfo = new GridPane();
        legalInfo.setHgap(40); legalInfo.setVgap(20);
        TextField regNo = createTextField("e.g. REG-12345");
        TextField licenseNo = createTextField("e.g. LIC-98765");
        TextField workingHr = createTextField("e.g. 24/7 or 9 AM - 9 PM");
        PasswordField password = createPasswordField("Create Password");
        PasswordField confirmPassword = createPasswordField("Confirm Password");

        legalInfo.add(createLabeledField("Registration No *", regNo), 0, 0);
        legalInfo.add(createLabeledField("License No *", licenseNo), 1, 0);
        legalInfo.add(createLabeledField("Working Hours", workingHr), 0, 1);
        legalInfo.add(createLabeledField("Password *", password), 0, 2);
        legalInfo.add(createLabeledField("Confirm Password *", confirmPassword), 1, 2);

        // === Section 3: Location & About ===
        GridPane locationInfo = new GridPane();
        locationInfo.setHgap(40); locationInfo.setVgap(20);
        TextField address = createTextField("Enter full hospital address");
        TextArea about = new TextArea();
        about.setPromptText("Briefly describe hospital facilities & specialties...");
        about.setPrefRowCount(3);
        about.setStyle("-fx-background-color: " + INPUT_BG + "; -fx-border-color: " + INPUT_BORDER + "; -fx-border-radius: 15; -fx-background-radius: 15; -fx-font-size: 14px; -fx-padding: 5;");
        about.focusedProperty().addListener((o, ov, nv) -> {
            if (nv) about.setStyle("-fx-background-color: " + WHITE + "; -fx-border-color: " + DARK + "; -fx-border-width: 2; -fx-border-radius: 15; -fx-background-radius: 15; -fx-font-size: 14px; -fx-padding: 5;");
            else about.setStyle("-fx-background-color: " + INPUT_BG + "; -fx-border-color: " + INPUT_BORDER + "; -fx-border-radius: 15; -fx-background-radius: 15; -fx-font-size: 14px; -fx-padding: 5;");
        });

        locationInfo.add(createLabeledField("Address *", address), 0, 0, 2, 1);
        locationInfo.add(createLabeledField("About Hospital", about), 0, 1, 2, 1);

        card.getChildren().addAll(
            createSectionBox("🏥 Basic Information", basicInfo),
            createSectionBox("🛡 Legal & Operational Details", legalInfo),
            createSectionBox("📍 Location & About", locationInfo)
        );

        // === Submit Button ===
        Button submitBtn = new Button("Register Hospital");
        submitBtn.setPrefSize(300, 50);
        submitBtn.setCursor(Cursor.HAND);
        submitBtn.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 25; -fx-effect: dropshadow(gaussian, rgba(104,31,53,0.4), 10, 0, 0, 4);");
        
        submitBtn.setOnMouseEntered(e -> submitBtn.setStyle("-fx-background-color: #8B2A46; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 25; -fx-effect: dropshadow(gaussian, rgba(104,31,53,0.5), 15, 0, 0, 6);"));
        submitBtn.setOnMouseExited(e -> submitBtn.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 25; -fx-effect: dropshadow(gaussian, rgba(104,31,53,0.4), 10, 0, 0, 4);"));

        submitBtn.setOnAction(e -> {
            String hName = hospitalName.getText().trim();
            String hEmail = email.getText().trim();
            String hContact = contactNo.getText().trim();
            String hEmergency = emergencyNo.getText().trim();
            String hRegNo = regNo.getText().trim();
            String hLicense = licenseNo.getText().trim();
            String hWorkHr = workingHr.getText().trim();
            String hPass = password.getText();
            String hConfirmPass = confirmPassword.getText();
            String hAddress = address.getText().trim();
            String hAbout = about.getText().trim();

            if (hName.isEmpty() || hEmail.isEmpty() || hContact.isEmpty() || 
                hRegNo.isEmpty() || hLicense.isEmpty() || hPass.isEmpty() || hAddress.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill all required fields (*)!");
                return;
            }

            if (!hEmail.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Please enter a valid Email Address!");
                return;
            }

            if (!hPass.equals(hConfirmPass)) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Passwords do not match!");
                return;
            }

            if (hPass.length() < 6) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Password must be at least 6 characters long!");
                return;
            }

            submitBtn.setDisable(true);
            submitBtn.setText("Registering Hospital...");

            HospitalDB hospitalDB = new HospitalDB();
            hospitalDB.setHospitalName(hName);
            hospitalDB.setEmail(hEmail);
            hospitalDB.setContactNo(hContact);
            hospitalDB.setEmergencyNo(hEmergency);
            hospitalDB.setRegistrationNo(hRegNo);
            hospitalDB.setLicenseNo(hLicense);
            hospitalDB.setWorkingHr(hWorkHr);
            hospitalDB.setAddress(hAddress);
            hospitalDB.setAbout(hAbout);

                        new Thread(() -> {
                boolean isSuccess = hospitalController.registerHospitalInFirebase(hospitalDB, hPass);

                if (isSuccess) {
                    new UserDao().saveUser(hEmail.trim().toLowerCase(), "Hospital", hName.trim());
                }

                Platform.runLater(() -> {
                    submitBtn.setDisable(false);
                    submitBtn.setText("Register Hospital");

                    if (isSuccess) {
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Hospital registered successfully!\nPlease login to continue.");
                        if (onRegisterSuccess != null) {
                            onRegisterSuccess.run(); 
                        }
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Registration Failed", "Failed to register hospital. Email might already exist or internet issue.");
                    }
                });
            }).start();

        });

        HBox btnBox = new HBox(submitBtn);
        btnBox.setAlignment(Pos.CENTER);
        btnBox.setPadding(new Insets(20, 0, 0, 0));
        
        card.getChildren().add(btnBox);
        return card;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // --- UI Helper Methods ---
    private VBox createSectionBox(String title, GridPane content) {
        VBox section = new VBox(15);
        section.setStyle("-fx-background-color: " + LIGHT_PINK + "; -fx-background-radius: 15; -fx-padding: 25; -fx-border-color: " + BORDER + "; -fx-border-radius: 15;");
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        content.getColumnConstraints().setAll(col1, col2);

        section.getChildren().addAll(titleLabel, content);
        return section;
    }

    private VBox createLabeledField(String labelText, Control field) {
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        VBox box = new VBox(8, lbl, field);
        VBox.setVgrow(box, Priority.ALWAYS);
        return box;
    }

    private TextField createTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefHeight(45);
        applyInputStyle(tf);
        return tf;
    }

    private PasswordField createPasswordField(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.setPrefHeight(45);
        applyInputStyle(pf);
        return pf;
    }

    private void applyInputStyle(TextField tf) {
        String normal = "-fx-background-color: " + INPUT_BG + "; -fx-border-color: " + INPUT_BORDER + "; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 0 15; -fx-font-size: 14px;";
        String focus = "-fx-background-color: " + WHITE + "; -fx-border-color: " + DARK + "; -fx-border-width: 2; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 0 15; -fx-font-size: 14px;";
        tf.setStyle(normal);
        tf.focusedProperty().addListener((o, ov, nv) -> tf.setStyle(nv ? focus : normal));
    }
}
