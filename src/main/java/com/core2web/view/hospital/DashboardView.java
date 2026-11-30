package com.core2web.view.hospital;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import com.core2web.view.ScreenSize;
import com.core2web.view.hospital.HospitalSidebar;
import com.core2web.view.hospital.TopBarOverlays;
import com.core2web.model.user.UserSession;

public class DashboardView extends Application {

    public static Stage mainStage;
    private Scene dashboardScene;
    private BorderPane root;
    private VBox sidebar;

    // Firestore Update Labels
    private Label patientsTodayValue;
    private Label availableBedsValue;
    private Label emergencyValue;
    private Label ambulancesValue;
    private Label doctorsValue;
    private Label bloodUnitsValue;
    private Label labPendingValue;
    private Label icuOccupancyValue;

    @Override
    public void start(Stage stage) throws Exception {
        mainStage = stage;
        dashboardScene = getHospitalDashboardScene(stage);

        mainStage.setTitle("HerHealth - Care. Track. Thrive.");
        mainStage.setScene(dashboardScene);
        mainStage.setMaximized(true);
        mainStage.show();
    }

    // ✅ Scene Helper Method for Navigation
    public Scene getHospitalDashboardScene(Stage stage) {
        mainStage = stage;

        root = new BorderPane();
        root.setStyle("-fx-background-color: #f8dbe3;");

        // ✅ 1. Use the Common HospitalSidebar
        sidebar = HospitalSidebar.build(
            HospitalSidebar.ActivePage.DASHBOARD,
            this::back,
            this::showLogoutConfirmOverlay
        );
        root.setLeft(sidebar);

        // Right side Container (TopBar + Dashboard Scroll Content)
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
        return dashboardScene;
    }

    // Back Callback Method for Sub-Pages
    public void back() {
        if (mainStage != null && dashboardScene != null) {
            mainStage.setScene(dashboardScene);
        }
    }

    private void toggleSidebar() {
        if (root.getLeft() != null) {
            root.setLeft(null); // Hide Sidebar
        } else {
            root.setLeft(sidebar); // Show Sidebar
        }
    }

    private HBox createTopBar() {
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
        menuBtn.setOnAction(e -> toggleSidebar());

        VBox welcomeBox = new VBox(2);
        Label welcomeLabel = new Label("Welcome back");
        welcomeLabel.setStyle("-fx-text-fill: #855065; -fx-font-size: 13px;");
        
        String hospNameText = "Apollo Women's Hospital"; 
        Label nameLabel = new Label(hospNameText);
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
            TopBarOverlays overlays = new TopBarOverlays(root);
            overlays.showNotificationsOverlay();
        });

        StackPane profileCircle = new StackPane();
        profileCircle.setStyle("-fx-cursor: hand;");
        Circle profileBg = new Circle(20);
        profileBg.setFill(Color.web("#4A1C24"));
        Label initials = new Label("AH");
        initials.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");
        profileCircle.getChildren().addAll(profileBg, initials);
        profileCircle.setOnMouseClicked(e -> {
            TopBarOverlays overlays = new TopBarOverlays(root);
            overlays.showProfileOverlay(); // Now calls full scene correctly
        });

        header.getChildren().addAll(menuBtn, welcomeBox, spacer, bellContainer, profileCircle);
        return header;
    }

    private void addOverlay(StackPane overlay) {
        javafx.scene.Node currentCenter = root.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().add(overlay);
        } else {
            StackPane wrappedCenter = new StackPane(currentCenter, overlay);
            root.setCenter(wrappedCenter);
        }
    }

    private void removeOverlay(StackPane overlay) {
        javafx.scene.Node currentCenter = root.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().remove(overlay);
        }
    }

    private void showLogoutConfirmOverlay() {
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
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, headerSpacer, closeBtn);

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
        cancelBtn.setOnAction(e -> removeOverlay(overlay));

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
            removeOverlay(overlay);
            UserSession.clearSession(); 
            System.out.println("✅ User logged out successfully!");
            
            // Uncomment to nav to login
        });

        btnRow.getChildren().addAll(cancelBtn, confirmBtn);

        formBox.getChildren().addAll(headerRow, iconRow, contentCard, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private ScrollPane createDashboardContent() {
        VBox contentBox = new VBox(24);
        contentBox.setPadding(new Insets(25, 30, 35, 30));
        contentBox.setStyle("-fx-background-color: transparent;");

        contentBox.getChildren().addAll(
                createHospitalHeader(),
                createStatsGrid(),
                createChartsRow(),
                createBottomRow());

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("""
            -fx-background: transparent;
            -fx-background-color: transparent;
            -fx-border-color: transparent;
            -fx-padding: 0;
        """);

        scrollPane.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            for (javafx.scene.Node node : scrollPane.lookupAll(".scroll-bar")) {
                node.setStyle("-fx-opacity: 0; -fx-pref-width: 0; -fx-pref-height: 0;");
            }
        });

        return scrollPane;
    }

    private VBox createHospitalHeader() {
        VBox header = new VBox(4);

        Label smallTitle = new Label("Hospital Dashboard");
        smallTitle.setFont(Font.font("Arial", 15));
        smallTitle.setStyle("-fx-text-fill: #835e6f;");

        Label hospitalName = new Label("Apollo Women's Hospital ✦");
        hospitalName.setFont(Font.font("Georgia", FontWeight.BOLD, 32));
        hospitalName.setStyle("-fx-text-fill: #170b23;");

        Label location = new Label("Bengaluru, Karnataka · NABH Accredited");
        location.setFont(Font.font("Arial", 15));
        location.setStyle("-fx-text-fill: #835e6f;");

        header.getChildren().addAll(smallTitle, hospitalName, location);
        return header;
    }

    private GridPane createStatsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(25);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(25);
        ColumnConstraints c3 = new ColumnConstraints();
        c3.setPercentWidth(25);
        ColumnConstraints c4 = new ColumnConstraints();
        c4.setPercentWidth(25);
        grid.getColumnConstraints().addAll(c1, c2, c3, c4);

        patientsTodayValue = new Label("127");
        availableBedsValue = new Label("34");
        emergencyValue = new Label("3");
        ambulancesValue = new Label("6 / 12");
        doctorsValue = new Label("18");
        bloodUnitsValue = new Label("24 units");
        labPendingValue = new Label("9 reports");
        icuOccupancyValue = new Label("83%");

        grid.add(createStatCard("PATIENTS TODAY", patientsTodayValue, "+18 vs yesterday", "👥", "#ffffff", "#b7135b"),
                0, 0);
        grid.add(createStatCard("AVAILABLE BEDS", availableBedsValue, "of 80 total", "🛏", "#ffffff", "#008577"), 1, 0);
        grid.add(createStatCard("ACTIVE EMERGENCY", emergencyValue, "Critical: 1", "⚠️", "#ffffff", "#d32f2f"), 2, 0);
        grid.add(createStatCard("AMBULANCES", ambulancesValue, "6 available", "🚑", "#ffffff", "#d35d22"), 3, 0);

        grid.add(createStatCard("DOCTORS ON DUTY", doctorsValue, "4 in emergency", "🩺", "#ffffff", "#7f25e8"), 0, 1);
        grid.add(createStatCard("BLOOD UNITS (O+)", bloodUnitsValue, "A+: 18 · B+: 12", "🩸", "#ffffff", "#d32f2f"), 1,
                1);
        grid.add(createStatCard("LAB PENDING", labPendingValue, "3 urgent", "🧪", "#ffffff", "#d35d22"), 2, 1);
        grid.add(createStatCard("ICU OCCUPANCY", icuOccupancyValue, "10 of 12 beds", "📈", "#ffffff", "#164fe2"), 3, 1);

        return grid;
    }

    private VBox createStatCard(String title, Label valueLabel, String subtitle, String icon, String background,
            String accentColor) {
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
        VBox patientChartCard = createPatientVisitsChart();
        VBox emergencyChartCard = createEmergencyChart();

        HBox.setHgrow(patientChartCard, Priority.ALWAYS);
        HBox.setHgrow(emergencyChartCard, Priority.ALWAYS);

        chartsRow.getChildren().addAll(patientChartCard, emergencyChartCard);
        return chartsRow;
    }

    private VBox createPatientVisitsChart() {
        VBox card = createWhiteCard();
        card.setPrefHeight(330);

        Label title = createSectionTitle("MONTHLY PATIENT VISITS");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Months");
        xAxis.setStyle("-fx-tick-label-fill: #613045; -fx-text-fill: #b7135b; -fx-font-size: 11px;");

        NumberAxis yAxis = new NumberAxis(0, 1400, 350);
        yAxis.setLabel("Visits");
        yAxis.setStyle("-fx-tick-label-fill: #613045; -fx-text-fill: #b7135b; -fx-font-size: 11px;");

        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setLegendVisible(false);
        lineChart.setCreateSymbols(true);
        lineChart.setAnimated(false);
        lineChart.setPrefHeight(250);
        lineChart.setStyle("-fx-background-color: transparent;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Jan", 820));
        series.getData().add(new XYChart.Data<>("Feb", 930));
        series.getData().add(new XYChart.Data<>("Mar", 1010));
        series.getData().add(new XYChart.Data<>("Apr", 970));
        series.getData().add(new XYChart.Data<>("May", 1120));
        series.getData().add(new XYChart.Data<>("Jun", 1280));
        series.getData().add(new XYChart.Data<>("Jul", 1190));

        lineChart.getData().add(series);

        lineChart.applyCss();
        lineChart.layout();

        if (series.getNode() != null) {
            series.getNode().setStyle("-fx-stroke: #b7135b; -fx-stroke-width: 3px;");
        }

        card.getChildren().addAll(title, lineChart);
        return card;
    }

    private VBox createEmergencyChart() {
        VBox card = createWhiteCard();
        card.setPrefHeight(330);

        Label title = createSectionTitle("EMERGENCY CASES — THIS WEEK");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Days");
        xAxis.setStyle("-fx-tick-label-fill: #613045; -fx-text-fill: #b7135b; -fx-font-size: 11px;");

        NumberAxis yAxis = new NumberAxis(0, 12, 3);
        yAxis.setLabel("Cases");
        yAxis.setStyle("-fx-tick-label-fill: #613045; -fx-text-fill: #b7135b; -fx-font-size: 11px;");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setLegendVisible(false);
        barChart.setAnimated(false);
        barChart.setCategoryGap(18);
        barChart.setPrefHeight(250);
        barChart.setStyle("-fx-background-color: transparent;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Mon", 4));
        series.getData().add(new XYChart.Data<>("Tue", 7));
        series.getData().add(new XYChart.Data<>("Wed", 3));
        series.getData().add(new XYChart.Data<>("Thu", 9));
        series.getData().add(new XYChart.Data<>("Fri", 6));
        series.getData().add(new XYChart.Data<>("Sat", 11));
        series.getData().add(new XYChart.Data<>("Sun", 5));

        barChart.getData().add(series);

        barChart.applyCss();
        barChart.layout();

        for (XYChart.Data<String, Number> data : series.getData()) {
            if (data.getNode() != null) {
                data.getNode().setStyle("-fx-bar-fill: #b7135b;");
            }
        }

        card.getChildren().addAll(title, barChart);
        return card;
    }

    private HBox createBottomRow() {
        HBox bottomRow = new HBox(20);
        VBox bedCard = createBedOccupancyCard();
        VBox notificationsCard = createNotificationsCard();

        HBox.setHgrow(bedCard, Priority.ALWAYS);
        HBox.setHgrow(notificationsCard, Priority.ALWAYS);

        bottomRow.getChildren().addAll(bedCard, notificationsCard);
        return bottomRow;
    }

    private VBox createBedOccupancyCard() {
        VBox card = createWhiteCard();
        card.setPrefHeight(380);
        card.setSpacing(16);

        Label title = createSectionTitle("BED OCCUPANCY BY WARD");

        VBox icu = createWardProgress("ICU", "10/12", 0.83, "#e65100");
        VBox emergency = createWardProgress("Emergency", "6/8", 0.75, "#e65100");
        VBox general = createWardProgress("General", "28/40", 0.70, "#008577");
        VBox privateWard = createWardProgress("Private", "14/20", 0.70, "#008577");

        card.getChildren().addAll(title, icu, emergency, general, privateWard);
        return card;
    }

    private VBox createWardProgress(String ward, String count, double progress, String color) {
        VBox box = new VBox(7);
        HBox top = new HBox();
        top.setAlignment(Pos.CENTER_LEFT);

        Label wardLabel = new Label(ward);
        wardLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        wardLabel.setStyle("-fx-text-fill: #170b23;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label countLabel = new Label(count);
        countLabel.setFont(Font.font("Arial", 15));
        countLabel.setStyle("-fx-text-fill: #855065;");

        top.getChildren().addAll(wardLabel, spacer, countLabel);

        ProgressBar progressBar = new ProgressBar(progress);
        progressBar.setPrefWidth(700);
        progressBar.setPrefHeight(10);
        progressBar.setStyle("-fx-accent: %s; -fx-background-radius: 10;".formatted(color));

        box.getChildren().addAll(top, progressBar);
        return box;
    }

    private VBox createNotificationsCard() {
        VBox card = createWhiteCard();
        card.setPrefHeight(380);
        card.setSpacing(12);

        Label title = createSectionTitle("RECENT NOTIFICATIONS");

        VBox n1 = createNotification("⊙", "Emergency case E-003 admitted — Sunita Rao", "2 min ago", "#fff0f0",
                "#ff1717");
        VBox n2 = createNotification("⊙", "Ambulance KA-01-9234 en route — ETA 8 min", "6 min ago", "#fff7ea",
                "#fa6900");
        VBox n3 = createNotification("⊙", "Blood bank: O− stock low (2 units remaining)", "14 min ago", "#fff7ea",
                "#fa6900");
        VBox n4 = createNotification("⊙", "Lab report ready — Divya Menon (CBC)", "31 min ago", "#ecfcfa", "#008577");
        VBox n5 = createNotification("⊙", "Dr. Sanya Kapoor checked in for morning shift", "1 hr ago", "#eef5ff",
                "#1967ff");

        card.getChildren().addAll(title, n1, n2, n3, n4, n5);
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

        Label timeLabel = new Label(time);
        timeLabel.setFont(Font.font("Arial", 12));
        timeLabel.setStyle("-fx-text-fill: #855065;");

        textBox.getChildren().addAll(messageLabel, timeLabel);
        row.getChildren().addAll(iconLabel, textBox);

        notification.getChildren().add(row);
        return notification;
    }

    private VBox createWhiteCard() {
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

    private Label createSectionTitle(String text) {
        Label title = new Label(text);
        title.setFont(Font.font("Arial", FontWeight.NORMAL, 17));
        title.setStyle("-fx-text-fill: #855065;");
        return title;
    }
}
