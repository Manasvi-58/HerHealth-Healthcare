package com.core2web.view.patient;
import com.core2web.controller.admin.AdminController;
import com.core2web.controller.AuthController.AuthController;
import com.core2web.controller.patient.PatientController;
import com.core2web.dao.user.UserDao;
import com.core2web.model.user.UserSession;
import javafx.animation.Animation;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.Map;

public class LoginPage {
    private static final String DARK = "#681F35";
    private static final String TEXT = "#3D1F26";
    private static final String WHITE = "#FFFFFF";
    private static final String LIGHT_PINK = "#FBE5E8";
    private static final String BORDER = "#F1D7DC";
    private static final String CARD = "#FFFDFC";
    private static final String INPUT_BG = "#FFF8FA";
    private static final String INPUT_BORDER = "#E8C5CD";

    private String selectedRole = "Patient";
    private String selectedTab = "Login";

    private Button loginTab, registerTab, otpTab;
    private VBox formContainer;
    private Button signInButton;

    // Custom Overlay Container
    private StackPane overlayContainer;

    // Role buttons
    private Button patientBtn, doctorBtn, hospitalBtn, adminBtn;

    private Runnable onPatientLogin;
    private Runnable onDoctorLogin;
    private Runnable onHospitalLogin;
    private Runnable onAdminLogin;
    private Runnable onDoctorRegister;
    private Runnable onHospitalRegister;

    private final AuthController authController = new AuthController();
    private final UserDao userDao = new UserDao();

    public Scene loginScene(
            Runnable backToSplash,
            Runnable onPatientLogin,
            Runnable onDoctorLogin,
            Runnable onHospitalLogin,
            Runnable onAdminLogin,
            Runnable onDoctorRegister,
            Runnable onHospitalRegister) {
        this.onPatientLogin = onPatientLogin;
        this.onDoctorLogin = onDoctorLogin;
        this.onHospitalLogin = onHospitalLogin;
        this.onAdminLogin = onAdminLogin;
        this.onDoctorRegister = onDoctorRegister;
        this.onHospitalRegister = onHospitalRegister;

        StackPane page = getPage(backToSplash);
        return new Scene(page, 1600, 900);
    }

    public StackPane getPage(Runnable backToSplash) {
        overlayContainer = new StackPane();

        BorderPane root = new BorderPane();
        root.setPrefSize(1600, 900);
        root.setStyle(
                "-fx-background-color: linear-gradient(" +
                        "to bottom right, " +
                        "#FFFDFC 0%, #FFF0F2 25%, #F8DDE3 50%, " +
                        "#EDBFB6 75%, #D9A5AE 100%);");

        StackPane rootStack = new StackPane();
        setupAnimatedBackground(rootStack);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        Button backButton = new Button("←");
        backButton.setStyle(getBackButtonStyle(false));
        backButton.setOnMouseEntered(e -> backButton.setStyle(getBackButtonStyle(true)));
        backButton.setOnMouseExited(e -> backButton.setStyle(getBackButtonStyle(false)));
        backButton.setOnAction(e -> {
            if (backToSplash != null) backToSplash.run();
        });

        HBox topBar = new HBox(backButton);
        topBar.setPadding(new Insets(25, 0, 0, 40));
        topBar.setAlignment(Pos.CENTER_LEFT);

        HBox mainContentBox = new HBox(50);
        mainContentBox.setAlignment(Pos.CENTER);
        mainContentBox.setPadding(new Insets(10, 50, 80, 50));

        VBox leftLogoBox = createAnimatedLargeLogo();
        VBox rightFormCard = createLoginCard();

        mainContentBox.getChildren().addAll(leftLogoBox, rightFormCard);

        VBox fullLayout = new VBox(topBar, mainContentBox);
        VBox.setVgrow(mainContentBox, Priority.ALWAYS);

        rootStack.getChildren().add(fullLayout);
        scrollPane.setContent(rootStack);
        root.setCenter(scrollPane);

        overlayContainer.getChildren().add(root);
        return overlayContainer;
    }

    private void handleLogin(String email, String password) {

        if (email == null || email.trim().isEmpty()) {
            showAlert("Error", "Please enter your email!");
            return;
        }
        if (password == null || password.trim().isEmpty()) {
            showAlert("Error", "Please enter your password!");
            return;
        }

        final String loginEmail = email.trim().toLowerCase();
        System.out.println("🔐 Login Attempt: UI Role=" + selectedRole + ", Email=" + loginEmail);

        if (signInButton != null) {
            signInButton.setText("Signing in...");
            signInButton.setDisable(true);
        }

        Thread loginThread = new Thread(() -> {
            boolean authOk = authController.signIn(loginEmail, password);

            if (!authOk) {
                Platform.runLater(() -> {
                    if (signInButton != null) {
                        signInButton.setText("Sign in as " + selectedRole);
                        signInButton.setDisable(false);
                    }
                    showAlert("Login Failed", "Invalid email or password!\nPlease check credentials or Register first.");
                });
                return;
            }

            System.out.println("✅ Firebase Auth OK");

            String dbRole = null;
            try {
                dbRole = userDao.getRoleByEmail(loginEmail);
            } catch (Exception ex) {
                System.err.println("❌ User role fetch error: " + ex.getMessage());
            }

            if (dbRole == null || dbRole.trim().isEmpty()) {
                dbRole = fallbackRoleFromOldCollections(loginEmail);
            }

            final String finalDbRole = dbRole;

            if (finalDbRole == null || finalDbRole.trim().isEmpty()) {
                Platform.runLater(() -> {
                    if (signInButton != null) { signInButton.setText("Sign in as " + selectedRole); signInButton.setDisable(false); }
                    showAlert("Access Denied", "No role found for this account in User collection.\nPlease register again with the correct role.");
                });
                return;
            }

            if (!finalDbRole.equalsIgnoreCase(selectedRole)) {
                Platform.runLater(() -> {
                    if (signInButton != null) { signInButton.setText("Sign in as " + selectedRole); signInButton.setDisable(false); }
                    showAlert("Access Denied", "This email is registered as \"" + finalDbRole + "\".\nPlease select \"" + finalDbRole + "\" portal and login again.");
                });
                return;
            }

            String fetchedName = null;
            if ("Patient".equalsIgnoreCase(finalDbRole)) {
                try {
                    com.core2web.controller.patient.PatientHistoryController phc = new com.core2web.controller.patient.PatientHistoryController();
                    Map<String, Object> pdata = phc.getPatientDetails(loginEmail);
                    if (pdata != null && pdata.get("fullName") != null) {
                        fetchedName = pdata.get("fullName").toString().trim();
                    }
                } catch (Exception ignored) {}
            }
            final String finalName = fetchedName;

            Platform.runLater(() -> {
                if (signInButton != null) {
                    signInButton.setText("Sign in as " + selectedRole);
                    signInButton.setDisable(false);
                }

                System.out.println("✅ Role verified: " + finalDbRole);

                UserSession.clearSession();
                UserSession.setLoggedInUser(loginEmail, finalDbRole);

                if (finalName != null && !finalName.isEmpty()) {
                    UserSession.getInstance().setFullName(finalName);
                    System.out.println("✅ Patient session name set to: " + finalName);
                }

                navigateToRoleDashboard(finalDbRole);
            });
        });
        loginThread.setDaemon(true);
        loginThread.start();
    }

    private String fallbackRoleFromOldCollections(String email) {
        try {
            AdminController adminController = new AdminController();
            if (adminController.verifyAdmin(email)) {
                userDao.saveUser(email, "Admin", "");
                return "Admin";
            }
        } catch (Exception ignored) {}
        return null;
    }

    private void handleRegister(String name, String email,
            String phone, String password,
            String confirmPassword) {

        if (name == null || name.trim().isEmpty()) {
            showAlert("Error", "Please enter your full name!");
            return;
        }
        if (email == null || email.trim().isEmpty()) {
            showAlert("Error", "Please enter your email!");
            return;
        }
        if (phone == null || phone.trim().isEmpty()) {
            showAlert("Error", "Please enter your phone number!");
            return;
        }
        if (password == null || password.trim().isEmpty()) {
            showAlert("Error", "Please enter your password!");
            return;
        }
        if (!password.equals(confirmPassword)) {
            showAlert("Error", "Passwords do not match!");
            return;
        }
        if (password.length() < 6) {
            showAlert("Error", "Password must be at least 6 characters!");
            return;
        }
        final String regEmail = email.trim().toLowerCase();
        final String regName = name.trim();
        final String regPhone = phone.trim();
        final String roleToSave = selectedRole;

        System.out.println("📝 Register Attempt: Role=" + roleToSave + ", Email=" + regEmail);

        if (signInButton != null) {
            signInButton.setText("Registering...");
            signInButton.setDisable(true);
        }

        Thread registerThread = new Thread(() -> {
            boolean success = authController.signUp(regEmail, password);

            if (!success) {
                Platform.runLater(() -> {
                    if (signInButton != null) { signInButton.setText("Register as " + roleToSave); signInButton.setDisable(false); }
                    showAlert("Registration Failed", "Registration failed!\nEmail might already be registered.");
                });
                return;
            }

            // ✅ Database Saving in Background!
            try {
                if ("Patient".equals(roleToSave)) {
                    PatientController patientController = new PatientController();
                    patientController.saveData(regName, regEmail, regPhone);
                } else if ("Admin".equals(roleToSave)) {
                    AdminController adminController = new AdminController();
                    adminController.saveData(regName, regEmail, regPhone);
                }
                userDao.saveUser(regEmail, roleToSave, regName);
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            Platform.runLater(() -> {
                if (signInButton != null) {
                    signInButton.setText("Register as " + roleToSave);
                    signInButton.setDisable(false);
                }

                System.out.println("✅ Firebase Registration Successful!");
                
                showCustomAlert("Success", "Registration successful!\nWelcome " + regName + "!\nPlease login to continue.", true, () -> {
                    switchTab("Login");
                });
            });
        });
        registerThread.setDaemon(true);
        registerThread.start();
    }

    private void navigateToRoleDashboard(String role) {
        System.out.println("🔍 Opening dashboard for: " + role);

        switch (role) {
            case "Patient" -> {
                if (onPatientLogin != null) onPatientLogin.run();
                else showAlert("Info", "Patient Dashboard not connected!");
            }
            case "Doctor" -> {
                if (onDoctorLogin != null) onDoctorLogin.run();
                else showAlert("Info", "Doctor Dashboard not connected!");
            }
            case "Hospital" -> {
                if (onHospitalLogin != null) onHospitalLogin.run();
                else showAlert("Info", "Hospital Dashboard not connected!");
            }
            case "Admin" -> {
                if (onAdminLogin != null) onAdminLogin.run();
                else showAlert("Info", "Admin Dashboard not connected!");
            }
            default -> showAlert("Info", role + " Dashboard not connected yet!");
        }
    }

    // =========================================================
    // =========================================================
    private void showAlert(String title, String msg) {
        showCustomAlert(title, msg, false, null);
    }

    private void showCustomAlert(String title, String msg, boolean isSuccess, Runnable onOk) {
        if (overlayContainer == null) {
            Alert alert = new Alert(isSuccess ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(msg);
            alert.showAndWait();
            if (onOk != null) onOk.run();
            return;
        }

        VBox overlay = new VBox();
        overlay.setAlignment(Pos.CENTER);
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox alertCard = new VBox(15);
        alertCard.setMaxWidth(400);
        alertCard.setPadding(new Insets(25, 30, 25, 30));
        alertCard.setAlignment(Pos.CENTER);
        alertCard.setStyle(
                "-fx-background-color: " + CARD + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 20;" +
                "-fx-effect: dropshadow(gaussian, rgba(104,31,53,0.3), 25, 0, 0, 6);"
        );

        Label icon = new Label(isSuccess ? "✅" : "⚠️");
        icon.setStyle("-fx-font-size: 45px; -fx-text-fill: " + (isSuccess ? "#27AE60" : "#E74C3C") + ";");

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        Label msgLbl = new Label(msg);
        msgLbl.setWrapText(true);
        msgLbl.setTextAlignment(TextAlignment.CENTER);
        msgLbl.setStyle("-fx-font-size: 14.5px; -fx-text-fill: " + TEXT + ";");

        Button okBtn = new Button(isSuccess ? "Continue to Login" : "OK");
        okBtn.setPrefWidth(160);
        okBtn.setPrefHeight(40);
        okBtn.setCursor(Cursor.HAND);
        okBtn.setStyle(
                "-fx-background-color: " + DARK + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 25;"
        );
        okBtn.setOnMouseEntered(e -> okBtn.setStyle("-fx-background-color: #8B2A46; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 25;"));
        okBtn.setOnMouseExited(e -> okBtn.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 25;"));

        okBtn.setOnAction(e -> {
            overlayContainer.getChildren().remove(overlay);
            if (onOk != null) onOk.run();
        });

        alertCard.getChildren().addAll(icon, titleLbl, msgLbl, okBtn);
        overlay.getChildren().add(alertCard);

        Platform.runLater(() -> overlayContainer.getChildren().add(overlay));
    }

    private void setupAnimatedBackground(StackPane root) {
        Circle c1 = new Circle(200, Color.web("#FBE5E8", 0.4));
        c1.setTranslateX(-500);
        c1.setTranslateY(-250);
        Circle c2 = new Circle(250, Color.web("#681F35", 0.05));
        c2.setTranslateX(600);
        c2.setTranslateY(300);
        Circle c3 = new Circle(150, Color.web("#D95D7C", 0.08));
        c3.setTranslateX(-400);
        c3.setTranslateY(250);
        Rectangle r1 = new Rectangle(300, 300, Color.web("#FBE5E8", 0.3));
        r1.setArcWidth(80);
        r1.setArcHeight(80);
        r1.setRotate(25);
        r1.setTranslateX(500);
        r1.setTranslateY(-200);

        animateFloat(c1, 20, 4.0);
        animateFloat(c2, -25, 5.0);
        animateFloat(c3, 15, 3.5);
        animateFloat(r1, -20, 6.0);

        root.getChildren().addAll(c1, c2, c3, r1);
    }

    private void animateFloat(Node node, double dist, double dur) {
        TranslateTransition tt = new TranslateTransition(Duration.seconds(dur), node);
        tt.setByY(dist);
        tt.setAutoReverse(true);
        tt.setCycleCount(Animation.INDEFINITE);
        tt.play();
    }

    private VBox createAnimatedLargeLogo() {
        VBox box = new VBox();
        box.setAlignment(Pos.CENTER);
        ImageView logoView = new ImageView();
        try {
            Image img = new Image(getClass().getResourceAsStream("/assects/Images/herhealth_logo.png"));
            logoView.setImage(img);
            logoView.setFitWidth(350);
            logoView.setPreserveRatio(true);
            logoView.setSmooth(true);
            logoView.setStyle("-fx-effect: dropshadow(gaussian, rgba(104,31,53,0.3), 30, 0.2, 0, 15);");
            animateFloat(logoView, 15, 3.0);
        } catch (Exception e) {
            System.out.println("⚠ Logo not found!");
        }
        box.getChildren().add(logoView);
        return box;
    }

    private VBox createLoginCard() {
        VBox card = new VBox(15);
        card.setAlignment(Pos.TOP_LEFT);
        card.setPrefWidth(650);
        card.setMaxWidth(650);
        card.setPadding(new Insets(40, 45, 40, 45));
        card.setStyle(
                "-fx-background-color: " + CARD + ";" +
                        "-fx-background-radius: 30;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 30;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-effect: dropshadow(gaussian, rgba(104,31,53,0.25), 50, 0.2, 0, 15);");

        Label welcomeLabel = new Label("Welcome Back");
        welcomeLabel.setStyle("-fx-text-fill: " + DARK + "; -fx-font-size: 28px; -fx-font-weight: bold;");

        Label subtitleLabel = new Label("Sign in to continue to HerHealth");
        subtitleLabel.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 13px;");

        VBox headerBox = new VBox(3, welcomeLabel, subtitleLabel);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("CHOOSE YOUR PORTAL");
        title.setStyle("-fx-text-fill: " + DARK + "; -fx-font-size: 12px; -fx-font-weight: bold;");

        HBox roleBox = new HBox(12);
        roleBox.setAlignment(Pos.CENTER);
        patientBtn = createRoleButton("♡", "Patient", true);
        doctorBtn = createRoleButton("♧", "Doctor", false);
        hospitalBtn = createRoleButton("▣", "Hospital", false);
        adminBtn = createRoleButton("♙", "Admin", false);
        roleBox.getChildren().addAll(patientBtn, doctorBtn, hospitalBtn, adminBtn);

        patientBtn.setOnAction(e -> selectRole("Patient", patientBtn, doctorBtn, hospitalBtn, adminBtn));
        doctorBtn.setOnAction(e -> selectRole("Doctor", doctorBtn, patientBtn, hospitalBtn, adminBtn));
        hospitalBtn.setOnAction(e -> selectRole("Hospital", hospitalBtn, patientBtn, doctorBtn, adminBtn));
        adminBtn.setOnAction(e -> selectRole("Admin", adminBtn, patientBtn, doctorBtn, hospitalBtn));

        HBox tabBar = new HBox();
        tabBar.setAlignment(Pos.CENTER);
        tabBar.setPadding(new Insets(3));
        tabBar.setStyle("-fx-background-color: " + LIGHT_PINK + "; -fx-background-radius: 25;");
        loginTab = createTabButton("Login", true);
        registerTab = createTabButton("Register", false);
        otpTab = createTabButton("OTP", false);
        HBox.setHgrow(loginTab, Priority.ALWAYS);
        HBox.setHgrow(registerTab, Priority.ALWAYS);
        HBox.setHgrow(otpTab, Priority.ALWAYS);
        tabBar.getChildren().addAll(loginTab, registerTab, otpTab);

        loginTab.setOnAction(e -> handleTabClick("Login"));
        registerTab.setOnAction(e -> handleTabClick("Register"));
        otpTab.setOnAction(e -> handleTabClick("OTP"));

        formContainer = new VBox(15);
        formContainer.getChildren().add(createLoginForm());

        HBox orBox = new HBox(10);
        orBox.setAlignment(Pos.CENTER);
        orBox.setPadding(new Insets(5, 0, 5, 0));
        Line l1 = new Line(0, 0, 200, 0);
        l1.setStroke(Color.web(BORDER));
        Label orLabel = new Label("OR");
        orLabel.setStyle("-fx-text-fill: " + DARK + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        Line l2 = new Line(0, 0, 200, 0);
        l2.setStroke(Color.web(BORDER));
        orBox.getChildren().addAll(l1, orLabel, l2);

        Button googleBtn = new Button("Continue with Google");
        googleBtn.setMaxWidth(Double.MAX_VALUE);
        googleBtn.setPrefHeight(48);
        googleBtn.setCursor(Cursor.HAND);
        googleBtn.setStyle(
                "-fx-background-color: transparent; -fx-border-color: " + DARK +
                        "; -fx-border-width: 1.5; -fx-border-radius: 25; -fx-background-radius: 25;" +
                        " -fx-text-fill: " + DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        googleBtn.setOnMouseEntered(e -> googleBtn.setStyle(
                "-fx-background-color: " + LIGHT_PINK + "; -fx-border-color: " + DARK +
                        "; -fx-border-width: 1.5; -fx-border-radius: 25; -fx-background-radius: 25;" +
                        " -fx-text-fill: " + DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;"));
        googleBtn.setOnMouseExited(e -> googleBtn.setStyle(
                "-fx-background-color: transparent; -fx-border-color: " + DARK +
                        "; -fx-border-width: 1.5; -fx-border-radius: 25; -fx-background-radius: 25;" +
                        " -fx-text-fill: " + DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;"));
        googleBtn.setOnAction(e -> showAlert("Info", "Google Sign-In coming soon!"));

        Label footer = new Label("Protected by role-based access control • HerHealth");
        footer.setMaxWidth(Double.MAX_VALUE);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(5, 0, 0, 0));
        footer.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 11px; -fx-font-weight: bold;");

        card.getChildren().addAll(headerBox, title, roleBox, tabBar, formContainer, orBox, googleBtn, footer);
        return card;
    }

    private void handleTabClick(String tab) {
        if ("Register".equals(tab)) {
            openRegistrationForCurrentRole();
            return;
        }
        switchTab(tab);
    }

    private void openRegistrationForCurrentRole() {
        if ("Doctor".equals(selectedRole)) {
            System.out.println("🚀 Doctor Register → DoctorRegistrationPage");
            if (onDoctorRegister != null) {
                onDoctorRegister.run();
            } else {
                showAlert("Info", "Doctor Registration Page not connected yet!");
            }
            return;
        }

        if ("Hospital".equals(selectedRole)) {
            System.out.println("🚀 Hospital Register → HospitalRegisterPage");
            if (onHospitalRegister != null) {
                onHospitalRegister.run();
            } else {
                showAlert("Info", "Hospital Registration Page not connected yet!");
            }
            return;
        }

        switchTab("Register");
    }

    private VBox createLoginForm() {
        VBox form = new VBox(15);

        VBox emailGroup = createFieldGroup("Email", "you@email.com", false);
        VBox passGroup = createFieldGroup("Password", "••••••••", true);
        form.getChildren().addAll(emailGroup, passGroup);

        Label forgot = new Label("Forgot password?");
        forgot.setStyle("-fx-text-fill: " + DARK + "; -fx-font-size: 12px; -fx-font-weight: bold;" +
                " -fx-underline: true; -fx-cursor: hand;");
        forgot.setOnMouseClicked(e -> showAlert("Forgot Password", "Password reset email feature coming soon!"));

        HBox forgotBox = new HBox(forgot);
        forgotBox.setAlignment(Pos.CENTER_RIGHT);

        signInButton = createSubmitButton("Sign in as " + selectedRole);
        signInButton.setOnAction(e -> {
            TextField emailField = (TextField) emailGroup.getChildren().get(1);
            TextField passField = (TextField) passGroup.getChildren().get(1);
            handleLogin(emailField.getText(), passField.getText());
        });

        form.getChildren().addAll(forgotBox, signInButton);
        return form;
    }

    private VBox createRegisterForm() {
        VBox form = new VBox(12);

        VBox nameGroup = createFieldGroup("Full Name", "Enter your full name", false);
        VBox emailGroup = createFieldGroup("Email", "you@email.com", false);
        VBox phoneGroup = createFieldGroup("Phone Number", "+91 98765 43210", false);
        VBox passGroup = createFieldGroup("Password", "Create password", true);
        VBox confirmGroup = createFieldGroup("Confirm Password", "Re-enter password", true);

        form.getChildren().addAll(nameGroup, emailGroup, phoneGroup, passGroup, confirmGroup);

        signInButton = createSubmitButton("Register as " + selectedRole);
        signInButton.setOnAction(e -> {
            TextField nameField = (TextField) nameGroup.getChildren().get(1);
            TextField emailField = (TextField) emailGroup.getChildren().get(1);
            TextField phoneField = (TextField) phoneGroup.getChildren().get(1);
            TextField passField = (TextField) passGroup.getChildren().get(1);
            TextField confirmField = (TextField) confirmGroup.getChildren().get(1);

            handleRegister(
                    nameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    passField.getText(),
                    confirmField.getText());
        });

        form.getChildren().add(signInButton);
        return form;
    }

    private VBox createOtpForm() {
        VBox form = new VBox(15);

        Label info = new Label("🔐 Enter your registered mobile/email to receive OTP");
        info.setStyle("-fx-background-color: " + LIGHT_PINK +
                "; -fx-padding: 10; -fx-background-radius: 10;" +
                " -fx-text-fill: " + DARK + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        info.setWrapText(true);

        VBox mobileGroup = createFieldGroup("Mobile / Email", "Enter mobile or email", false);

        Button sendOtpBtn = createSubmitButton("Send OTP");
        sendOtpBtn.setOnAction(e -> {
            TextField mobileField = (TextField) mobileGroup.getChildren().get(1);
            if (mobileField.getText().trim().isEmpty()) {
                showAlert("Error", "Please enter your mobile or email!");
                return;
            }
            showCustomAlert("OTP Sent", "OTP sent successfully to " + mobileField.getText() + "!", true, null);
        });

        VBox otpGroup = createFieldGroup("Enter OTP", "6-digit OTP", false);

        Button verifyBtn = createSubmitButton("Verify & Login");
        verifyBtn.setOnAction(e -> {
            TextField otpField = (TextField) otpGroup.getChildren().get(1);
            if (otpField.getText().trim().isEmpty()) {
                showAlert("Error", "Please enter OTP!");
                return;
            }
            navigateToRoleDashboard(selectedRole);
        });

        Label resend = new Label("Didn't receive? Resend OTP");
        resend.setStyle("-fx-text-fill: " + DARK + "; -fx-font-size: 12px; -fx-font-weight: bold;" +
                " -fx-underline: true; -fx-cursor: hand;");
        resend.setOnMouseClicked(e -> showCustomAlert("Resend", "OTP resent successfully!", true, null));

        HBox resendBox = new HBox(resend);
        resendBox.setAlignment(Pos.CENTER);

        form.getChildren().addAll(info, mobileGroup, sendOtpBtn, otpGroup, verifyBtn, resendBox);
        return form;
    }

    private VBox createFieldGroup(String label, String prompt, boolean isPass) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        TextField field = isPass ? new PasswordField() : new TextField();
        field.setPromptText(prompt);
        field.setPrefHeight(50);

        String normal = "-fx-background-color: " + INPUT_BG +
                "; -fx-background-radius: 22; -fx-border-color: " + INPUT_BORDER +
                "; -fx-border-width: 1.5; -fx-border-radius: 22;" +
                " -fx-padding: 0 18; -fx-font-size: 14px; -fx-text-fill: " + TEXT + ";";
        String focus = "-fx-background-color: " + WHITE +
                "; -fx-background-radius: 22; -fx-border-color: " + DARK +
                "; -fx-border-width: 2; -fx-border-radius: 22;" +
                " -fx-padding: 0 18; -fx-font-size: 14px; -fx-text-fill: " + TEXT + ";";

        field.setStyle(normal);
        field.focusedProperty().addListener((o, ov, nv) -> field.setStyle(nv ? focus : normal));

        return new VBox(5, lbl, field);
    }

    private Button createSubmitButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(50);
        btn.setCursor(Cursor.HAND);

        String normalStyle = "-fx-background-color: " + DARK +
                "; -fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;" +
                " -fx-background-radius: 25;" +
                " -fx-effect: dropshadow(gaussian, rgba(104,31,53,0.4), 10, 0, 0, 4);";
        String hoverStyle = "-fx-background-color: #8B2A46" +
                "; -fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;" +
                " -fx-background-radius: 25;" +
                " -fx-effect: dropshadow(gaussian, rgba(104,31,53,0.5), 15, 0, 0, 6);";

        btn.setStyle(normalStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(normalStyle));

        return btn;
    }

    private String getBackButtonStyle(boolean hover) {
        return hover ? "-fx-background-color: " + DARK +
                "; -fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;" +
                " -fx-border-color: " + DARK +
                "; -fx-border-width: 1.5; -fx-border-radius: 50; -fx-background-radius: 50;" +
                " -fx-pref-width: 45; -fx-pref-height: 45; -fx-cursor: hand;"
                : "-fx-background-color: transparent; -fx-text-fill: " + DARK +
                        "; -fx-font-size: 20px; -fx-font-weight: bold; -fx-border-color: " + DARK +
                        "; -fx-border-width: 1.5; -fx-border-radius: 50; -fx-background-radius: 50;" +
                        " -fx-pref-width: 45; -fx-pref-height: 45; -fx-cursor: hand;";
    }

    private Button createRoleButton(String icon, String role, boolean sel) {
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 22px; -fx-text-fill: " + DARK + "; -fx-font-weight: bold;");
        Label roleLbl = new Label(role);
        roleLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT + "; -fx-font-weight: bold;");
        VBox content = new VBox(4, iconLbl, roleLbl);
        content.setAlignment(Pos.CENTER);
        Button btn = new Button();
        btn.setGraphic(content);
        btn.setPrefSize(125, 78);
        btn.setCursor(Cursor.HAND);
        setRoleStyle(btn, sel);
        return btn;
    }

    private void selectRole(String role, Button sel, Button b1, Button b2, Button b3) {
        selectedRole = role;
        setRoleStyle(sel, true);
        setRoleStyle(b1, false);
        setRoleStyle(b2, false);
        setRoleStyle(b3, false);

        if ("Register".equals(selectedTab)) {
            openRegistrationForCurrentRole();
            return;
        }

        if (signInButton != null) {
            if ("Login".equals(selectedTab)) {
                signInButton.setText("Sign in as " + role);
            } else if ("OTP".equals(selectedTab)) {
                signInButton.setText("Verify & Login");
            }
        }
    }

    private void setRoleStyle(Button btn, boolean sel) {
        btn.setStyle(sel ? "-fx-background-color: " + LIGHT_PINK +
                "; -fx-border-color: " + DARK +
                "; -fx-border-width: 1.5; -fx-border-radius: 40; -fx-background-radius: 40;" +
                " -fx-effect: dropshadow(gaussian, rgba(104,31,53,0.3), 10, 0, 0, 4);"
                : "-fx-background-color: " + WHITE +
                        "; -fx-border-color: " + BORDER +
                        "; -fx-border-width: 1; -fx-border-radius: 40; -fx-background-radius: 40;");
    }

    private Button createTabButton(String text, boolean sel) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(42);
        btn.setCursor(Cursor.HAND);
        btn.setStyle(sel ? "-fx-background-color: " + DARK +
                "; -fx-background-radius: 22; -fx-text-fill: white;" +
                " -fx-font-size: 14px; -fx-font-weight: bold;"
                : "-fx-background-color: transparent; -fx-text-fill: " + DARK +
                        "; -fx-font-size: 14px; -fx-font-weight: bold;");
        return btn;
    }

    private void switchTab(String tab) {
        selectedTab = tab;
        String inactive = "-fx-background-color: transparent; -fx-text-fill: " + DARK +
                "; -fx-font-size: 14px; -fx-font-weight: bold;";
        String active = "-fx-background-color: " + DARK +
                "; -fx-text-fill: white; -fx-background-radius: 22;" +
                " -fx-font-size: 14px; -fx-font-weight: bold;";

        loginTab.setStyle(inactive);
        registerTab.setStyle(inactive);
        otpTab.setStyle(inactive);

        if (tab.equals("Login")) loginTab.setStyle(active);
        if (tab.equals("Register")) registerTab.setStyle(active);
        if (tab.equals("OTP")) otpTab.setStyle(active);

        formContainer.getChildren().clear();
        switch (tab) {
            case "Login" -> formContainer.getChildren().add(createLoginForm());
            case "Register" -> formContainer.getChildren().add(createRegisterForm());
            case "OTP" -> formContainer.getChildren().add(createOtpForm());
        }
    }
}
