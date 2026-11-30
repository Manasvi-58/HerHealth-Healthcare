package com.core2web.view.admin;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.InputStream;

import com.core2web.view.ScreenSize;

public class AdminDashboardView extends Application {

    public static Stage mainStage;
    private Scene dashboardScene;
    private BorderPane root;
    private VBox sidebar;

    // Stat Labels
    private Label totalPatientsValue;
    private Label verifiedDoctorsValue;
    private Label partnerHospitalsValue;
    private Label monthlyActiveValue;

    @Override
    public void start(Stage stage) throws Exception {
        mainStage = stage;

        root = new BorderPane();
        root.setStyle("-fx-background-color: #f8dbe3;");

        // ✅ Pass root (mainRoot) to createSidebar
        sidebar = createSidebar("Dashboard", root);
        root.setLeft(sidebar);

        VBox rightContainer = new VBox();
        rightContainer.setStyle("-fx-background-color: #f8dbe3;");

        HBox topBar = createTopBar();
        ScrollPane contentScroll = createDashboardContent();
        VBox.setVgrow(contentScroll, Priority.ALWAYS);

        rightContainer.getChildren().addAll(topBar, contentScroll);
        root.setCenter(rightContainer);

        dashboardScene = new Scene(
                root,
                ScreenSize.getWidth(),
                ScreenSize.getHeight());

        mainStage.setTitle("HerHealth - Admin Console");
        mainStage.setScene(dashboardScene);

        if (!mainStage.isShowing()) {
            mainStage.setMaximized(true);
            mainStage.show();
        }
    }

    public void back() {
        if (mainStage != null && dashboardScene != null) {
            mainStage.setScene(dashboardScene);
        }
    }

    private void toggleSidebar() {
        if (root.getLeft() != null) {
            root.setLeft(null);
        } else {
            root.setLeft(sidebar);
        }
    }

    // =========================================================
    // =========================================================
    public static VBox createSidebar(String activeTab, BorderPane mainRoot) {
        VBox sidebarContainer = new VBox();
        sidebarContainer.setPrefWidth(280);
        sidebarContainer.setMinWidth(280);
        sidebarContainer.setStyle("""
            -fx-background-color: #3C2A2E;
            -fx-border-color: #2a1520;
            -fx-border-width: 0 1 0 0;
        """);

        VBox logoSection = createLogoSection();

        Label platformLabel = new Label("Platform");
        platformLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        platformLabel.setStyle("-fx-text-fill: #d4a5b3;");
        platformLabel.setPadding(new Insets(15, 0, 5, 20));

        VBox menuBox = new VBox(3);
        menuBox.setPadding(new Insets(0, 10, 12, 10));

        Button dashboardBtn = createSidebarNavButton("⊞", "Dashboard", activeTab.equals("Dashboard"));
        dashboardBtn.setOnAction(e -> navigateTo("Dashboard"));

        Button userMgmtBtn = createSidebarNavButton("👥", "User Management", activeTab.equals("User Management"));
        userMgmtBtn.setOnAction(e -> navigateTo("User Management"));

        Button doctorVerifyBtn = createSidebarNavButton("◎", "Doctor Verification", activeTab.equals("Doctor Verification"));
        doctorVerifyBtn.setOnAction(e -> navigateTo("Doctor Verification"));

        Button hospitalVerifyBtn = createSidebarNavButton("🏥", "Hospital Verification", activeTab.equals("Hospital Verification"));
        hospitalVerifyBtn.setOnAction(e -> navigateTo("Hospital Verification"));

        Button analyticsBtn = createSidebarNavButton("📊", "Analytics", activeTab.equals("Analytics"));
        analyticsBtn.setOnAction(e -> navigateTo("Analytics"));

        Button notificationBtn = createSidebarNavButton("🔔", "Notification Center", activeTab.equals("Notification Center"));
        notificationBtn.setOnAction(e -> navigateTo("Notification Center"));

        Button feedbackBtn = createSidebarNavButton("💬", "Feedback Management", activeTab.equals("Feedback Management"));
        feedbackBtn.setOnAction(e -> navigateTo("Feedback Management"));

        Button reportsBtn = createSidebarNavButton("📋", "Reports", activeTab.equals("Reports"));
        reportsBtn.setOnAction(e -> navigateTo("Reports"));

        Button settingsBtn = createSidebarNavButton("⚙", "System Settings", activeTab.equals("System Settings"));
        settingsBtn.setOnAction(e -> navigateTo("System Settings"));

        menuBox.getChildren().addAll(
            dashboardBtn, userMgmtBtn, doctorVerifyBtn,
            hospitalVerifyBtn, analyticsBtn, notificationBtn,
            feedbackBtn, reportsBtn, settingsBtn
        );

        ScrollPane sidebarScroll = new ScrollPane(menuBox);
        sidebarScroll.setFitToWidth(true);
        sidebarScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // ✅ Logout Button with Confirmation Overlay
        Button signOutBtn = createSidebarNavButton("↪", "Logout", false);
        signOutBtn.setOnAction(e -> showLogoutConfirmOverlay(mainRoot));

        VBox signOutBox = new VBox(signOutBtn);
        signOutBox.setPadding(new Insets(10, 10, 15, 10));
        signOutBox.setStyle("-fx-border-color: #5c3040 transparent transparent transparent; -fx-border-width: 1 0 0 0;");

        sidebarContainer.getChildren().addAll(logoSection, platformLabel, sidebarScroll, spacer, signOutBox);
        VBox.setVgrow(sidebarScroll, Priority.ALWAYS);

        return sidebarContainer;
    }

    // ✅ Overload for backward compatibility (in case old code calls without mainRoot)
    public static VBox createSidebar(String activeTab) {
        return createSidebar(activeTab, null);
    }

    // =========================================================
    // =========================================================
    public static void showLogoutConfirmOverlay(BorderPane mainRoot) {
        if (mainRoot == null) {
            System.out.println("⚠ mainRoot is null - cannot show overlay");
            return;
        }

        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(420);
        formBox.setMaxHeight(320);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        // Header
        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Logout");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeAdminLogoutOverlay(mainRoot, overlay));

        headerRow.getChildren().addAll(title, headerSpacer, closeBtn);

        // Icon + Heading
        HBox iconRow = new HBox(12);
        iconRow.setAlignment(Pos.CENTER_LEFT);

        Label iconLbl = new Label("↪");
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(50, 50);
        iconLbl.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        iconLbl.setStyle("-fx-background-color: #fdecee; -fx-text-fill: #d32f2f; -fx-background-radius: 50%;");

        Label headingLbl = new Label("Are you sure you want to log out?");
        headingLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        headingLbl.setStyle("-fx-text-fill: #170b23;");
        headingLbl.setWrapText(true);

        iconRow.getChildren().addAll(iconLbl, headingLbl);

        // Content Card
        VBox contentCard = new VBox();
        contentCard.setPadding(new Insets(18));
        contentCard.setStyle("""
                    -fx-background-color: #fdf5f7;
                    -fx-background-radius: 15;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                """);

        Label contentLbl = new Label("You will be redirected to the login page. Any unsaved changes will be lost.");
        contentLbl.setFont(Font.font("Arial", 13.5));
        contentLbl.setStyle("-fx-text-fill: #170b23;");
        contentLbl.setWrapText(true);

        contentCard.getChildren().add(contentLbl);

        // Buttons Row
        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #613045;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 20;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                    -fx-font-size: 13px;
                """);
        cancelBtn.setOnAction(e -> removeAdminLogoutOverlay(mainRoot, overlay));

        Button confirmBtn = new Button("↪  Logout");
        confirmBtn.setStyle("""
                    -fx-background-color: #d32f2f;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                    -fx-font-size: 13px;
                """);
        confirmBtn.setOnAction(e -> {
            removeAdminLogoutOverlay(mainRoot, overlay);
            System.out.println("✅ Admin logged out successfully!");
            com.core2web.view.SplachScreen.openLoginPage(); 
        });

        btnRow.getChildren().addAll(cancelBtn, confirmBtn);

        formBox.getChildren().addAll(headerRow, iconRow, contentCard, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addAdminLogoutOverlay(mainRoot, overlay);
    }

    private static void addAdminLogoutOverlay(BorderPane mainRoot, StackPane overlay) {
        javafx.scene.Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().add(overlay);
        } else {
            StackPane wrappedCenter = new StackPane(currentCenter, overlay);
            mainRoot.setCenter(wrappedCenter);
        }
    }

    private static void removeAdminLogoutOverlay(BorderPane mainRoot, StackPane overlay) {
        javafx.scene.Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().remove(overlay);
        }
    }

    // ── Logo Section ──
    private static VBox createLogoSection() {
        VBox logoSection = new VBox(8);
        logoSection.setAlignment(Pos.CENTER_LEFT);
        logoSection.setPadding(new Insets(20, 15, 20, 15));
        logoSection.setStyle("-fx-border-color: transparent transparent #5c3040 transparent; -fx-border-width: 0 0 1 0;");

        HBox logoRow = new HBox(12);
        logoRow.setAlignment(Pos.CENTER_LEFT);

        Label fallbackIcon = new Label("♡");
        fallbackIcon.setAlignment(Pos.CENTER);
        fallbackIcon.setPrefSize(55, 55);
        fallbackIcon.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        fallbackIcon.setStyle("-fx-background-color: #f8dbe3; -fx-text-fill: #7a1a2f; -fx-background-radius: 50%;");

        try {
            InputStream logoStream = AdminDashboardView.class.getResourceAsStream("/assets/images/logo.png");
            if (logoStream != null) {
                Image logoImage = new Image(logoStream);
                ImageView logoView = new ImageView(logoImage);
                logoView.setFitWidth(55);
                logoView.setFitHeight(55);
                logoView.setPreserveRatio(true);
                logoView.setSmooth(true);
                logoRow.getChildren().add(logoView);
            } else {
                logoRow.getChildren().add(fallbackIcon);
            }
        } catch (Exception e) {
            logoRow.getChildren().add(fallbackIcon);
        }

        VBox textBox = new VBox(4);
        textBox.setAlignment(Pos.CENTER_LEFT);

        Label brandName = new Label("HerHealth");
        brandName.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        brandName.setStyle("-fx-text-fill: #ffffff;");

        Label taglineText = new Label("Admin Console");
        taglineText.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        taglineText.setStyle("-fx-text-fill: #d4a5b3;");

        textBox.getChildren().addAll(brandName, taglineText);
        logoRow.getChildren().add(textBox);
        logoSection.getChildren().add(logoRow);

        return logoSection;
    }

    // ── Sidebar Nav Button ──
    public static Button createSidebarNavButton(String icon, String text, boolean active) {
        Button button = new Button(icon + "   " + text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(42);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
        button.setPadding(new Insets(0, 15, 0, 15));

        if (active) {
            button.setStyle("""
                -fx-background-color: #d5a6bb;
                -fx-text-fill: #ffffff;
                -fx-background-radius: 20;
                -fx-cursor: hand;
                -fx-font-weight: bold;
            """);
        } else {
            button.setStyle("-fx-background-color: transparent; -fx-text-fill: #e8d4dc; -fx-background-radius: 20; -fx-cursor: hand;");
            button.setOnMouseEntered(e -> button.setStyle(
                "-fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: #ffffff; -fx-background-radius: 20; -fx-cursor: hand;"));
            button.setOnMouseExited(e -> button.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #e8d4dc; -fx-background-radius: 20; -fx-cursor: hand;"));
        }
        return button;
    }

    // ── Navigation Router ──
    private static void navigateTo(String pageName) {
        if (mainStage == null) return;

        switch (pageName) {
            case "Dashboard" -> {
                try {
                    AdminDashboardView dashboard = new AdminDashboardView();
                    dashboard.start(mainStage);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            case "User Management" -> {
                AdminUserManagementView userPage = new AdminUserManagementView();
                mainStage.setScene(userPage.getUserManagementScene(() -> navigateTo("Dashboard")));
            }
            case "Doctor Verification" -> {
                AdminDoctorVerificationView doctorPage = new AdminDoctorVerificationView();
                mainStage.setScene(doctorPage.getDoctorVerificationScene(() -> navigateTo("Dashboard")));
            }
            case "Hospital Verification" -> {
                AdminHospitalVerificationView hospitalPage = new AdminHospitalVerificationView();
                mainStage.setScene(hospitalPage.getHospitalVerificationScene(() -> navigateTo("Dashboard")));
            }
            case "Analytics" -> {
                AdminAnalyticsView analyticsPage = new AdminAnalyticsView();
                mainStage.setScene(analyticsPage.getAnalyticsScene(() -> navigateTo("Dashboard")));
            }
            case "Notification Center" -> {
                AdminNotificationCenterView notifPage = new AdminNotificationCenterView();
                mainStage.setScene(notifPage.getNotificationCenterScene(() -> navigateTo("Dashboard")));
            }
            case "Feedback Management" -> {
                AdminFeedbackManagementView feedbackPage = new AdminFeedbackManagementView();
                mainStage.setScene(feedbackPage.getFeedbackManagementScene(() -> navigateTo("Dashboard")));
            }
            case "Reports" -> {
                AdminReportsView reportsPage = new AdminReportsView();
                mainStage.setScene(reportsPage.getReportsScene(() -> navigateTo("Dashboard")));
            }
            case "System Settings" -> {
                AdminSystemSettingsView settingsPage = new AdminSystemSettingsView();
                mainStage.setScene(settingsPage.getSystemSettingsScene(() -> navigateTo("Dashboard")));
            }
        }
    }

    public static HBox createTopBar(Runnable toggleAction, BorderPane mainRoot) {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18, 32, 18, 32));
        header.setStyle(
            "-fx-background-color: #ffffff;" +
            "-fx-border-color: transparent transparent #EDE0E3 transparent;" +
            "-fx-border-width: 0 0 1 0;"
        );

        Button menuBtn = new Button("☰");
        menuBtn.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        menuBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #b7135b; -fx-cursor: hand; -fx-padding: 0 8 0 0;");
        menuBtn.setOnAction(e -> toggleAction.run());

        VBox welcomeBox = new VBox(2);
        Label welcomeLabel = new Label("Welcome back");
        welcomeLabel.setStyle("-fx-text-fill: #855065; -fx-font-size: 13px;");
        Label nameLabel = new Label("HerHealth Admin Console");
        nameLabel.setStyle("-fx-text-fill: #170b23; -fx-font-size: 20px; -fx-font-weight: bold; -fx-font-family: 'Georgia', serif;");
        welcomeBox.getChildren().addAll(welcomeLabel, nameLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane bellContainer = new StackPane();
        bellContainer.setStyle("-fx-cursor: hand;");
        Label bellIcon = new Label("🔔");
        bellIcon.setStyle("-fx-font-size: 18px;");
        bellContainer.getChildren().add(bellIcon);
        bellContainer.setOnMouseClicked(e -> {
            AdminTopBarOverlays overlays = new AdminTopBarOverlays(mainRoot);
            overlays.showNotificationsOverlay();
        });

        StackPane profileCircle = new StackPane();
        profileCircle.setStyle("-fx-cursor: hand;");
        Circle profileBg = new Circle(20);
        profileBg.setFill(Color.web("#fdebd3"));
        Label initials = new Label("SA");
        initials.setStyle("-fx-text-fill: #d35d22; -fx-font-weight: bold; -fx-font-size: 13px;");
        profileCircle.getChildren().addAll(profileBg, initials);
        profileCircle.setOnMouseClicked(e -> {
            AdminTopBarOverlays overlays = new AdminTopBarOverlays(mainRoot);
            overlays.showProfileOverlay();
        });

        header.getChildren().addAll(menuBtn, welcomeBox, spacer, bellContainer, profileCircle);
        return header;
    }

    private HBox createTopBar() {
        return createTopBar(() -> toggleSidebar(), root);
    }

    private ScrollPane createDashboardContent() {
        VBox contentBox = new VBox(24);
        contentBox.setPadding(new Insets(25, 30, 35, 30));
        contentBox.setStyle("-fx-background-color: transparent;");

        contentBox.getChildren().addAll(
            createAdminHeader(),
            createStatsGrid(),
            createChartsRow(),
            createBottomRow()
        );

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        scrollPane.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            for (javafx.scene.Node node : scrollPane.lookupAll(".scroll-bar")) {
                node.setStyle("-fx-opacity: 0; -fx-pref-width: 0; -fx-pref-height: 0;");
            }
        });

        return scrollPane;
    }

    private VBox createAdminHeader() {
        VBox header = new VBox(4);

        Label smallTitle = new Label("Administration");
        smallTitle.setFont(Font.font("Arial", 15));
        smallTitle.setStyle("-fx-text-fill: #835e6f;");

        Label adminTitle = new Label("HerHealth Admin ✦");
        adminTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 32));
        adminTitle.setStyle("-fx-text-fill: #170b23;");

        Label overviewText = new Label("Platform overview — July 2026");
        overviewText.setFont(Font.font("Arial", 15));
        overviewText.setStyle("-fx-text-fill: #835e6f;");

        header.getChildren().addAll(smallTitle, adminTitle, overviewText);
        return header;
    }

    private GridPane createStatsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);

        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(25);
        grid.getColumnConstraints().addAll(c, c, c, c);

        totalPatientsValue = new Label("12,480");
        verifiedDoctorsValue = new Label("286");
        partnerHospitalsValue = new Label("54");
        monthlyActiveValue = new Label("8,920");

        grid.add(createStatCard("TOTAL PATIENTS", totalPatientsValue, "+340 this month", "👥", "#ffffff", "#b7135b"), 0, 0);
        grid.add(createStatCard("VERIFIED DOCTORS", verifiedDoctorsValue, "18 pending", "🩺", "#ffffff", "#008577"), 1, 0);
        grid.add(createStatCard("PARTNER HOSPITALS", partnerHospitalsValue, "3 pending review", "🏥", "#ffffff", "#7b1fa2"), 2, 0);
        grid.add(createStatCard("MONTHLY ACTIVE", monthlyActiveValue, "71% of total", "📈", "#ffffff", "#d35d22"), 3, 0);

        return grid;
    }

    private VBox createStatCard(String title, Label valueLabel, String subtitle, String icon, String background, String accentColor) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(18));
        card.setPrefHeight(130);
        card.setStyle("""
            -fx-background-color: %s;
            -fx-background-radius: 20;
            -fx-border-color: #f3c2cd;
            -fx-border-radius: 20;
            -fx-border-width: 1;
            -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.06), 10, 0, 0, 3);
        """.formatted(background));

        HBox titleRow = new HBox();
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        titleLabel.setStyle("-fx-text-fill: " + accentColor + ";");

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        titleRow.getChildren().addAll(titleLabel, space, iconLabel);

        valueLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        valueLabel.setStyle("-fx-text-fill: " + accentColor + ";");

        Label subLabel = new Label(subtitle);
        subLabel.setFont(Font.font("Arial", 13));
        subLabel.setStyle("-fx-text-fill: #855065;");

        card.getChildren().addAll(titleRow, valueLabel, subLabel);
        return card;
    }

    private HBox createChartsRow() {
        HBox chartsRow = new HBox(20);

        VBox userGrowthCard = createUserGrowthChart();
        VBox diseaseCard = createDiseaseDistributionChart();

        HBox.setHgrow(userGrowthCard, Priority.ALWAYS);
        HBox.setHgrow(diseaseCard, Priority.ALWAYS);

        chartsRow.getChildren().addAll(userGrowthCard, diseaseCard);
        return chartsRow;
    }

    private VBox createUserGrowthChart() {
        VBox card = createWhiteCard();
        card.setPrefHeight(350);

        Label title = createSectionTitle("User Growth");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setStyle("-fx-tick-label-fill: #613045; -fx-font-size: 11px;");

        NumberAxis yAxis = new NumberAxis(0, 600, 150);
        yAxis.setStyle("-fx-tick-label-fill: #613045; -fx-font-size: 11px;");

        AreaChart<String, Number> areaChart = new AreaChart<>(xAxis, yAxis);
        areaChart.setLegendVisible(false);
        areaChart.setCreateSymbols(true);
        areaChart.setAnimated(true);
        areaChart.setPrefHeight(270);
        areaChart.setStyle("-fx-background-color: transparent;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Jan", 120));
        series.getData().add(new XYChart.Data<>("Feb", 160));
        series.getData().add(new XYChart.Data<>("Mar", 210));
        series.getData().add(new XYChart.Data<>("Apr", 310));
        series.getData().add(new XYChart.Data<>("May", 420));
        series.getData().add(new XYChart.Data<>("Jun", 530));

        areaChart.getData().add(series);

        areaChart.applyCss();
        areaChart.layout();

        if (series.getNode() != null) {
            if (series.getNode().lookup(".chart-series-area-line") != null)
                series.getNode().lookup(".chart-series-area-line").setStyle("-fx-stroke: #b7135b; -fx-stroke-width: 3px;");
            if (series.getNode().lookup(".chart-series-area-fill") != null)
                series.getNode().lookup(".chart-series-area-fill").setStyle("-fx-fill: rgba(183,19,91,0.10);");
        }

        card.getChildren().addAll(title, areaChart);
        return card;
    }

    private VBox createDiseaseDistributionChart() {
        VBox card = createWhiteCard();
        card.setPrefHeight(350);

        Label title = createSectionTitle("Disease Distribution");

        HBox chartContent = new HBox(30);
        chartContent.setAlignment(Pos.CENTER);
        chartContent.setPadding(new Insets(10, 0, 10, 0));

        PieChart pieChart = new PieChart();
        pieChart.setPrefSize(220, 220);
        pieChart.setMaxSize(220, 220);
        pieChart.setLabelsVisible(false);
        pieChart.setLegendVisible(false);
        pieChart.setAnimated(true);
        pieChart.setStyle("-fx-background-color: transparent;");

        PieChart.Data pcosData = new PieChart.Data("PCOS", 34);
        PieChart.Data thyroidData = new PieChart.Data("Thyroid", 28);
        PieChart.Data anemiaData = new PieChart.Data("Anemia", 22);
        PieChart.Data pcodData = new PieChart.Data("PCOD", 16);

        pieChart.getData().addAll(pcosData, thyroidData, anemiaData, pcodData);

        pieChart.applyCss();
        pieChart.layout();

        String[] colors = {"#b7135b", "#00796b", "#7b1fa2", "#e65100"};
        for (int i = 0; i < pieChart.getData().size(); i++) {
            if (pieChart.getData().get(i).getNode() != null)
                pieChart.getData().get(i).getNode().setStyle("-fx-pie-color: " + colors[i] + ";");
        }

        StackPane donutPane = new StackPane();
        Circle centerCircle = new Circle(55);
        centerCircle.setFill(Color.web("#ffffff"));
        donutPane.getChildren().addAll(pieChart, centerCircle);

        VBox legendBox = new VBox(16);
        legendBox.setAlignment(Pos.CENTER_LEFT);
        legendBox.getChildren().addAll(
            createLegendItem("#b7135b", "PCOS", "34%"),
            createLegendItem("#00796b", "Thyroid", "28%"),
            createLegendItem("#7b1fa2", "Anemia", "22%"),
            createLegendItem("#e65100", "PCOD", "16%")
        );

        chartContent.getChildren().addAll(donutPane, legendBox);
        card.getChildren().addAll(title, chartContent);
        return card;
    }

    private HBox createLegendItem(String color, String name, String pct) {
        HBox item = new HBox(10);
        item.setAlignment(Pos.CENTER_LEFT);

        Circle dot = new Circle(7);
        dot.setFill(Color.web(color));

        Label nameLabel = new Label(name);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Label pctLabel = new Label(pct);
        pctLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        pctLabel.setStyle("-fx-text-fill: #855065;");

        item.getChildren().addAll(dot, nameLabel, pctLabel);
        return item;
    }

    private HBox createBottomRow() {
        HBox bottomRow = new HBox(20);

        VBox recentActivity = createRecentActivityCard();
        VBox quickActions = createQuickActionsCard();

        HBox.setHgrow(recentActivity, Priority.ALWAYS);
        HBox.setHgrow(quickActions, Priority.ALWAYS);

        bottomRow.getChildren().addAll(recentActivity, quickActions);
        return bottomRow;
    }

    private VBox createRecentActivityCard() {
        VBox card = createWhiteCard();
        card.setPrefHeight(380);
        card.setSpacing(12);

        Label title = createSectionTitle("RECENT ACTIVITY");

        card.getChildren().addAll(title,
            createNotification("⊙", "New hospital registration — City Care Hospital, Mumbai", "5 min ago", "#fff0f0", "#ff1717"),
            createNotification("⊙", "Dr. Priya Sharma verified — Gynecologist, Pune", "12 min ago", "#ecfcfa", "#008577"),
            createNotification("⊙", "User complaint #4521 — Appointment cancellation issue", "28 min ago", "#fff7ea", "#fa6900"),
            createNotification("⊙", "Platform update v2.4 deployed successfully", "1 hr ago", "#eef5ff", "#1967ff"),
            createNotification("⊙", "Monthly analytics report generated — June 2026", "2 hr ago", "#ecfcfa", "#008577")
        );
        return card;
    }

    private VBox createNotification(String icon, String message, String time, String bgColor, String iconColor) {
        VBox notification = new VBox(4);
        notification.setPadding(new Insets(10, 15, 10, 15));
        notification.setStyle("-fx-background-color: %s; -fx-background-radius: 16;".formatted(bgColor));

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        iconLabel.setStyle("-fx-text-fill: " + iconColor + ";");

        VBox textBox = new VBox(2);
        Label messageLabel = new Label(message);
        messageLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        messageLabel.setStyle("-fx-text-fill: #170b23;");
        messageLabel.setWrapText(true);

        Label timeLabel = new Label(time);
        timeLabel.setFont(Font.font("Arial", 12));
        timeLabel.setStyle("-fx-text-fill: #855065;");

        textBox.getChildren().addAll(messageLabel, timeLabel);
        row.getChildren().addAll(iconLabel, textBox);
        notification.getChildren().add(row);
        return notification;
    }

    private VBox createQuickActionsCard() {
        VBox card = createWhiteCard();
        card.setPrefHeight(380);
        card.setSpacing(14);

        Label title = createSectionTitle("QUICK ACTIONS");

        card.getChildren().addAll(title,
            createActionButton("🩺", "Verify Pending Doctors", "18 pending", "#b7135b", () -> navigateTo("Doctor Verification")),
            createActionButton("🏥", "Review Hospital Applications", "3 pending", "#7b1fa2", () -> navigateTo("Hospital Verification")),
            createActionButton("👥", "Manage Users", "12,480 total", "#008577", () -> navigateTo("User Management")),
            createActionButton("📊", "View Full Analytics", "Updated today", "#d35d22", () -> navigateTo("Analytics")),
            createActionButton("⚙", "Platform Settings", "Last updated 3d ago", "#613045", () -> navigateTo("System Settings"))
        );
        return card;
    }

    private Button createActionButton(String icon, String text, String subtext, String accentColor, Runnable action) {
        Button btn = new Button();
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPadding(new Insets(14, 18, 14, 18));
        btn.setStyle("""
            -fx-background-color: #ffffff;
            -fx-background-radius: 16;
            -fx-border-color: #f3c2cd;
            -fx-border-radius: 16;
            -fx-border-width: 1;
            -fx-cursor: hand;
        """);

        HBox content = new HBox(12);
        content.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Arial", 20));
        iconLabel.setPrefSize(40, 40);
        iconLabel.setAlignment(Pos.CENTER);
        iconLabel.setStyle("-fx-background-color: #f8dbe3; -fx-background-radius: 12;");

        VBox textBox = new VBox(2);
        Label textLabel = new Label(text);
        textLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        textLabel.setStyle("-fx-text-fill: #170b23;");

        Label subLabel = new Label(subtext);
        subLabel.setFont(Font.font("Arial", 12));
        subLabel.setStyle("-fx-text-fill: " + accentColor + ";");

        textBox.getChildren().addAll(textLabel, subLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label arrow = new Label("→");
        arrow.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        arrow.setStyle("-fx-text-fill: #b7135b;");

        content.getChildren().addAll(iconLabel, textBox, spacer, arrow);
        btn.setGraphic(content);

        btn.setOnMouseEntered(e -> btn.setStyle("""
            -fx-background-color: #fef5f8;
            -fx-background-radius: 16;
            -fx-border-color: #b7135b;
            -fx-border-radius: 16;
            -fx-border-width: 1;
            -fx-cursor: hand;
            -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.10), 8, 0, 0, 3);
        """));
        btn.setOnMouseExited(e -> btn.setStyle("""
            -fx-background-color: #ffffff;
            -fx-background-radius: 16;
            -fx-border-color: #f3c2cd;
            -fx-border-radius: 16;
            -fx-border-width: 1;
            -fx-cursor: hand;
        """));
        btn.setOnAction(e -> action.run());

        return btn;
    }

    public static VBox createWhiteCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(22));
        card.setStyle("""
            -fx-background-color: #ffffff;
            -fx-background-radius: 20;
            -fx-border-color: #f3c2cd;
            -fx-border-radius: 20;
            -fx-border-width: 1;
            -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
        """);
        return card;
    }

    public static Label createSectionTitle(String text) {
        Label title = new Label(text);
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill: #170b23;");
        return title;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
