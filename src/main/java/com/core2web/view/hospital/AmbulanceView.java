package com.core2web.view.hospital;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import com.core2web.view.ScreenSize;
import com.core2web.model.user.UserSession;
import com.core2web.view.hospital.TopBarOverlays;

public class AmbulanceView {
    private Runnable backToDashboardCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    // Stat Cards Labels
    private Label totalFleetLabel;
    private Label availableLabel;
    private Label onDutyLabel;
    private Label maintenanceLabel;

    // Containers for Live Updates
    private VBox emergencyRequestsContainer;
    private GridPane fleetGrid;

    // Sample Data Lists
    private List<AmbulanceData> fleetList = new ArrayList<>();
    private List<PickupRequestData> requestList = new ArrayList<>();

    public AmbulanceView() {
        initSampleData();
    }

    private void initSampleData() {
        requestList.add(new PickupRequestData("REQ-001", "Priya S.", "Koramangala 5th Block", "09:12 AM", "Assigned"));
        requestList.add(new PickupRequestData("REQ-002", "Divya M.", "Indiranagar 12th Main", "09:34 AM", "Pending"));

        fleetList.add(new AmbulanceData("KA-01-9234", "Rajan Menon", "+91 98400 11234", "En Route", 0.78, "78%", "ETA: 8 min"));
        fleetList.add(new AmbulanceData("KA-01-8821", "Suresh Kumar", "+91 98400 22345", "Available", 0.92, "92%", null));
        fleetList.add(new AmbulanceData("KA-01-7743", "Arjun Das", "+91 98400 33456", "At Hospital", 0.65, "65%", null));
        fleetList.add(new AmbulanceData("KA-01-6652", "Mohan Rao", "+91 98400 44567", "En Route", 0.54, "54%", "ETA: 14 min"));
        fleetList.add(new AmbulanceData("KA-01-5531", "Vijay Pillai", "+91 98400 55678", "Maintenance", 0.30, "30%", null));
        fleetList.add(new AmbulanceData("KA-01-4420", "Ramesh Iyer", "+91 98400 66789", "Available", 0.88, "88%", null));
    }

    public Scene getAmbulanceScene(Runnable callBackAction) {
        this.backToDashboardCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        // ✅ 1. Use Common HospitalSidebar
        sidebarContainer = HospitalSidebar.build(
            HospitalSidebar.ActivePage.AMBULANCE,
            backToDashboardCallback,
            this::showLogoutConfirmOverlay
        );
        mainRoot.setLeft(sidebarContainer);

        // Right Content Area
        VBox rightContainer = new VBox();
        rightContainer.setStyle("-fx-background-color: #f8dbe3;");

        HBox topBar = createTopBar();
        ScrollPane scrollContent = createMainContent();
        VBox.setVgrow(scrollContent, Priority.ALWAYS);

        rightContainer.getChildren().addAll(topBar, scrollContent);
        mainRoot.setCenter(rightContainer);

        return new Scene(
                mainRoot,
                ScreenSize.getWidth(),
                ScreenSize.getHeight());
    }

    private HBox createTopBar() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18, 32, 18, 32));
        header.setStyle(
                "-fx-background-color: #ffffff;" +
                "-fx-border-color: transparent transparent #EDE0E3 transparent;" +
                "-fx-border-width: 0 0 1 0;");

        Button menuBtn = new Button("☰");
        menuBtn.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        menuBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #b7135b; -fx-cursor: hand; -fx-padding: 0 8 0 0;");
        menuBtn.setOnAction(e -> {
            if (mainRoot.getLeft() != null)
                mainRoot.setLeft(null);
            else
                mainRoot.setLeft(sidebarContainer);
        });

        VBox welcomeBox = new VBox(2);
        Label welcomeLabel = new Label("Welcome back");
        welcomeLabel.setStyle("-fx-text-fill: #855065; -fx-font-size: 13px;");
        Label nameLabel = new Label("Apollo Women's Hospital");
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
            TopBarOverlays overlays = new TopBarOverlays(mainRoot);
            overlays.showNotificationsOverlay();
        });

        StackPane profileCircle = new StackPane();
        profileCircle.setStyle("-fx-cursor: hand;");
        Circle profileBg = new Circle(20);
        profileBg.setFill(Color.web("#4A1C24"));
        Label initials = new Label("AH");
        initials.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");
        profileCircle.getChildren().addAll(profileBg, initials);
        
        // ✅ 2. TopBar Profile Click -> Opens HospitalProfileView Scene
        profileCircle.setOnMouseClicked(e -> {
            HospitalProfileView profilePage = new HospitalProfileView();
            DashboardView.mainStage.setScene(profilePage.getHospitalProfileScene(backToDashboardCallback));
        });

        header.getChildren().addAll(menuBtn, welcomeBox, spacer, bellContainer, profileCircle);
        return header;
    }

    private ScrollPane createMainContent() {
        VBox contentBox = new VBox(22);
        contentBox.setPadding(new Insets(25, 30, 35, 30));
        contentBox.setStyle("-fx-background-color: transparent;");

        contentBox.getChildren().addAll(
                createHeaderSection(),
                createStatsGrid(),
                createEmergencyRequestsCard(),
                createFleetGridSection());

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        scrollPane.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            for (Node node : scrollPane.lookupAll(".scroll-bar")) {
                node.setStyle("-fx-opacity: 0; -fx-pref-width: 0; -fx-pref-height: 0;");
            }
        });

        return scrollPane;
    }

    private HBox createHeaderSection() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("Ambulance Management");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Fleet tracking and emergency dispatch");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button registerBtn = new Button("+ Register Ambulance");
        registerBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        registerBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-padding: 10 22 10 22;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """);
        registerBtn.setOnAction(e -> openRegisterAmbulanceDialog());

        header.getChildren().addAll(titleBox, spacer, registerBtn);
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

        totalFleetLabel = new Label("12");
        availableLabel = new Label("6");
        onDutyLabel = new Label("4");
        maintenanceLabel = new Label("2");

        grid.add(createStatCard("TOTAL FLEET", totalFleetLabel, "#ffffff", "#b7135b"), 0, 0);
        grid.add(createStatCard("AVAILABLE", availableLabel, "#ecfcfa", "#008577"), 1, 0);
        grid.add(createStatCard("ON DUTY", onDutyLabel, "#fff8ee", "#d35d22"), 2, 0);
        grid.add(createStatCard("MAINTENANCE", maintenanceLabel, "#fdf0ed", "#d32f2f"), 3, 0);

        updateStats();
        return grid;
    }

    private VBox createStatCard(String title, Label valueLabel, String background, String textColor) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(18));
        card.setPrefHeight(105);
        card.setStyle("""
                    -fx-background-color: %s;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 8, 0, 0, 3);
                """.formatted(background));

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        titleLabel.setStyle("-fx-text-fill: " + textColor + ";");

        valueLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        valueLabel.setStyle("-fx-text-fill: " + textColor + ";");

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    private VBox createEmergencyRequestsCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(20, 22, 20, 22));
        card.setStyle("""
                    -fx-background-color: #fff8ee;
                    -fx-background-radius: 20;
                    -fx-border-color: #ffe2cc;
                    -fx-border-radius: 20;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(230,81,0,0.05), 10, 0, 0, 3);
                """);

        HBox titleRow = new HBox(8);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label("⚡");
        icon.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        icon.setStyle("-fx-text-fill: #d35d22;");

        Label title = new Label("Emergency Pickup Requests");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill: #873e13;");

        titleRow.getChildren().addAll(icon, title);

        emergencyRequestsContainer = new VBox(10);
        renderEmergencyRequests();

        card.getChildren().addAll(titleRow, emergencyRequestsContainer);
        return card;
    }

    private void renderEmergencyRequests() {
        if (emergencyRequestsContainer == null)
            return;
        emergencyRequestsContainer.getChildren().clear();

        for (PickupRequestData req : requestList) {
            HBox row = new HBox();
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(14, 20, 14, 20));
            row.setStyle("""
                        -fx-background-color: #ffffff;
                        -fx-background-radius: 16;
                        -fx-border-color: #f7e0d3;
                        -fx-border-radius: 16;
                        -fx-border-width: 1;
                    """);

            VBox infoBox = new VBox(4);
            HBox nameRow = new HBox(8);
            nameRow.setAlignment(Pos.CENTER_LEFT);

            Label nameLabel = new Label(req.patientName);
            nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
            nameLabel.setStyle("-fx-text-fill: #170b23;");

            Label idLabel = new Label(req.reqId);
            idLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11.5));
            idLabel.setStyle("-fx-text-fill: #855065;");

            nameRow.getChildren().addAll(nameLabel, idLabel);

            Label locLabel = new Label("📍 " + req.location);
            locLabel.setFont(Font.font("Arial", 13.5));
            locLabel.setStyle("-fx-text-fill: #613045;");

            infoBox.getChildren().addAll(nameRow, locLabel);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label timeLabel = new Label(req.time);
            timeLabel.setFont(Font.font("Arial", 13));
            timeLabel.setStyle("-fx-text-fill: #855065;");

            HBox actionsBox = new HBox(10);
            actionsBox.setAlignment(Pos.CENTER_RIGHT);

            Label statusBadge = new Label(req.status);
            statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            statusBadge.setPadding(new Insets(5, 14, 5, 14));

            if (req.status.equalsIgnoreCase("Assigned")) {
                statusBadge.setStyle("-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15;");
                actionsBox.getChildren().addAll(timeLabel, statusBadge);
            } else {
                statusBadge.setStyle("-fx-background-color: #fff3e0; -fx-text-fill: #e65100; -fx-background-radius: 15;");

                Button dispatchBtn = new Button("🚚 Dispatch");
                dispatchBtn.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
                dispatchBtn.setStyle("""
                            -fx-background-color: #b7135b;
                            -fx-text-fill: #ffffff;
                            -fx-background-radius: 15;
                            -fx-padding: 6 16 6 16;
                            -fx-cursor: hand;
                        """);
                dispatchBtn.setOnAction(e -> {
                    req.status = "Assigned";
                    for (AmbulanceData amb : fleetList) {
                        if (amb.status.equalsIgnoreCase("Available")) {
                            amb.status = "En Route";
                            amb.eta = "ETA: 10 min";
                            break;
                        }
                    }
                    updateStats();
                    renderEmergencyRequests();
                    renderFleetGrid();
                });

                actionsBox.getChildren().addAll(timeLabel, statusBadge, dispatchBtn);
            }

            row.getChildren().addAll(infoBox, spacer, actionsBox);
            emergencyRequestsContainer.getChildren().add(row);
        }
    }

    private VBox createFleetGridSection() {
        VBox section = new VBox(15);

        fleetGrid = new GridPane();
        fleetGrid.setHgap(18);
        fleetGrid.setVgap(18);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(33.33);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(33.33);
        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(33.33);
        fleetGrid.getColumnConstraints().addAll(col1, col2, col3);

        renderFleetGrid();

        section.getChildren().add(fleetGrid);
        return section;
    }

    private void renderFleetGrid() {
        if (fleetGrid == null)
            return;
        fleetGrid.getChildren().clear();

        for (int i = 0; i < fleetList.size(); i++) {
            AmbulanceData data = fleetList.get(i);
            VBox card = createAmbulanceCard(data);

            int col = i % 3;
            int row = i / 3;
            fleetGrid.add(card, col, row);
        }
    }

    private VBox createAmbulanceCard(AmbulanceData data) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 20;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label regNo = new Label(data.vehicleNumber);
        regNo.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        regNo.setStyle("-fx-text-fill: #170b23;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(data.status);
        statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        statusBadge.setPadding(new Insets(4, 12, 4, 12));

        if (data.status.equalsIgnoreCase("En Route")) {
            statusBadge.setStyle("-fx-background-color: #fff3e0; -fx-text-fill: #e65100; -fx-background-radius: 15;");
        } else if (data.status.equalsIgnoreCase("Available")) {
            statusBadge.setStyle("-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15;");
        } else if (data.status.equalsIgnoreCase("At Hospital")) {
            statusBadge.setStyle("-fx-background-color: #fce4ec; -fx-text-fill: #880e4f; -fx-background-radius: 15;");
        } else {
            statusBadge.setStyle("-fx-background-color: #ffebee; -fx-text-fill: #c62828; -fx-background-radius: 15;");
        }
        topRow.getChildren().addAll(regNo, spacer, statusBadge);

        VBox driverBox = new VBox(2);
        Label driverName = new Label(data.driverName);
        driverName.setFont(Font.font("Arial", 14));
        driverName.setStyle("-fx-text-fill: #613045;");

        Label driverPhone = new Label(data.driverPhone);
        driverPhone.setFont(Font.font("Arial", 13.5));
        driverPhone.setStyle("-fx-text-fill: #855065;");

        driverBox.getChildren().addAll(driverName, driverPhone);

        VBox fuelBox = new VBox(5);
        HBox fuelTextRow = new HBox();
        fuelTextRow.setAlignment(Pos.CENTER_LEFT);

        Label fuelLabel = new Label("🗲 Fuel");
        fuelLabel.setFont(Font.font("Arial", 13));
        fuelLabel.setStyle("-fx-text-fill: #855065;");

        Region fuelSpacer = new Region();
        HBox.setHgrow(fuelSpacer, Priority.ALWAYS);

        Label fuelPercentLabel = new Label(data.fuelPercentText);
        fuelPercentLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        fuelPercentLabel.setStyle("-fx-text-fill: #170b23;");

        fuelTextRow.getChildren().addAll(fuelLabel, fuelSpacer, fuelPercentLabel);

        ProgressBar fuelBar = new ProgressBar(data.fuelProgress);
        fuelBar.setPrefWidth(500);
        fuelBar.setPrefHeight(8);

        String barColor = data.fuelProgress < 0.35 ? "#d32f2f" : "#008577";
        fuelBar.setStyle("-fx-accent: %s; -fx-background-radius: 10;".formatted(barColor));

        fuelBox.getChildren().addAll(fuelTextRow, fuelBar);

        Label etaLabel = null;
        if (data.eta != null) {
            etaLabel = new Label("🕒 " + data.eta);
            etaLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
            etaLabel.setStyle("-fx-text-fill: #d35d22;");
        }

        HBox actionsRow = new HBox(12);
        actionsRow.setPadding(new Insets(5, 0, 0, 0));

        Button trackBtn = new Button("Track");
        trackBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(trackBtn, Priority.ALWAYS);
        trackBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        trackBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #613045;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-background-radius: 18;
                    -fx-padding: 8 0 8 0;
                    -fx-cursor: hand;
                """);
        trackBtn.setOnAction(e -> showTrackDialog(data));

        Button assignBtn = new Button("Assign");
        assignBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(assignBtn, Priority.ALWAYS);
        assignBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        assignBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #613045;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-background-radius: 18;
                    -fx-padding: 8 0 8 0;
                    -fx-cursor: hand;
                """);
        assignBtn.setOnAction(e -> showAssignDialog(data));

        actionsRow.getChildren().addAll(trackBtn, assignBtn);

        card.getChildren().addAll(topRow, driverBox, fuelBox);
        if (etaLabel != null) {
            card.getChildren().add(etaLabel);
        }
        card.getChildren().add(actionsRow);

        return card;
    }

    private void updateStats() {
        if (totalFleetLabel == null)
            return;

        long available = fleetList.stream().filter(a -> a.status.equalsIgnoreCase("Available")).count();
        long onDuty = fleetList.stream()
                .filter(a -> a.status.equalsIgnoreCase("En Route") || a.status.equalsIgnoreCase("On Duty")).count();
        long maintenance = fleetList.stream().filter(a -> a.status.equalsIgnoreCase("Maintenance")).count();

        totalFleetLabel.setText(String.valueOf(fleetList.size()));
        availableLabel.setText(String.valueOf(available));
        onDutyLabel.setText(String.valueOf(onDuty));
        maintenanceLabel.setText(String.valueOf(maintenance));
    }

    private void openRegisterAmbulanceDialog() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(400);
        formBox.setMaxHeight(500);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Register Ambulance");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label vehicleLbl = new Label("Vehicle Number:");
        vehicleLbl.setStyle("-fx-text-fill: #613045; -fx-font-weight: bold; -fx-font-size: 12.5px;");

        TextField vehicleNoInput = new TextField();
        vehicleNoInput.setPromptText("e.g. KA-01-9999");
        vehicleNoInput.setStyle("""
                    -fx-background-color: #fafafa;
                    -fx-background-radius: 10;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 10;
                    -fx-border-width: 1;
                    -fx-padding: 10 15 10 15;
                    -fx-font-size: 13.5px;
                """);

        Label driverNameLbl = new Label("Driver Name:");
        driverNameLbl.setStyle("-fx-text-fill: #613045; -fx-font-weight: bold; -fx-font-size: 12.5px;");

        TextField driverNameInput = new TextField();
        driverNameInput.setPromptText("Driver Full Name");
        driverNameInput.setStyle("""
                    -fx-background-color: #fafafa;
                    -fx-background-radius: 10;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 10;
                    -fx-border-width: 1;
                    -fx-padding: 10 15 10 15;
                    -fx-font-size: 13.5px;
                """);

        Label phoneLbl = new Label("Phone:");
        phoneLbl.setStyle("-fx-text-fill: #613045; -fx-font-weight: bold; -fx-font-size: 12.5px;");

        TextField driverPhoneInput = new TextField();
        driverPhoneInput.setPromptText("Driver Contact Number");
        driverPhoneInput.setStyle("""
                    -fx-background-color: #fafafa;
                    -fx-background-radius: 10;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 10;
                    -fx-border-width: 1;
                    -fx-padding: 10 15 10 15;
                    -fx-font-size: 13.5px;
                """);

        HBox buttonsRow = new HBox(12);
        buttonsRow.setAlignment(Pos.CENTER_RIGHT);
        buttonsRow.setPadding(new Insets(10, 0, 0, 0));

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
                """);
        cancelBtn.setOnAction(e -> removeOverlay(overlay));

        Button saveBtn = new Button("Register Vehicle");
        saveBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                """);
        saveBtn.setOnAction(e -> {
            if (!vehicleNoInput.getText().trim().isEmpty()) {
                fleetList.add(new AmbulanceData(
                        vehicleNoInput.getText().trim(),
                        driverNameInput.getText().trim().isEmpty() ? "Unassigned" : driverNameInput.getText().trim(),
                        driverPhoneInput.getText().trim().isEmpty() ? "+91 98400 00000"
                                : driverPhoneInput.getText().trim(),
                        "Available",
                        1.0,
                        "100%",
                        null));
                updateStats();
                renderFleetGrid();
                removeOverlay(overlay);
            }
        });

        buttonsRow.getChildren().addAll(cancelBtn, saveBtn);

        formBox.getChildren().addAll(
                headerRow,
                vehicleLbl, vehicleNoInput,
                driverNameLbl, driverNameInput,
                phoneLbl, driverPhoneInput,
                buttonsRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private void showTrackDialog(AmbulanceData data) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(420);
        formBox.setMaxHeight(500);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Live Tracking");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label vehicleTitle = new Label("Tracking Ambulance " + data.vehicleNumber);
        vehicleTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        vehicleTitle.setStyle("-fx-text-fill: #170b23;");

        VBox infoCard = new VBox(10);
        infoCard.setPadding(new Insets(20));
        infoCard.setStyle("""
                    -fx-background-color: #fdf5f7;
                    -fx-background-radius: 15;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                """);

        Label driverInfo = new Label("🧑‍✈️  Driver: " + data.driverName);
        driverInfo.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        driverInfo.setStyle("-fx-text-fill: #170b23;");

        Label statusInfo = new Label("📍  Status: " + data.status);
        statusInfo.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        statusInfo.setStyle("-fx-text-fill: #170b23;");

        Label fuelInfo = new Label("⛽  Fuel: " + data.fuelPercentText);
        fuelInfo.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        fuelInfo.setStyle("-fx-text-fill: #170b23;");

        infoCard.getChildren().addAll(driverInfo, statusInfo, fuelInfo);

        if (data.eta != null) {
            Label etaInfo = new Label("⏱️  " + data.eta);
            etaInfo.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            etaInfo.setStyle("-fx-text-fill: #e65100;");
            infoCard.getChildren().add(etaInfo);
        }

        Label phoneInfo = new Label("📞  Driver Phone: " + data.driverPhone);
        phoneInfo.setFont(Font.font("Arial", 13));
        phoneInfo.setStyle("-fx-text-fill: #855065;");

        HBox btnRow = new HBox();
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(15, 0, 0, 0));

        Button okBtn = new Button("Close");
        okBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 30 10 30;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                """);
        okBtn.setOnAction(e -> removeOverlay(overlay));

        btnRow.getChildren().add(okBtn);

        formBox.getChildren().addAll(headerRow, vehicleTitle, infoCard, phoneInfo, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private void showAssignDialog(AmbulanceData data) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(400);
        formBox.setMaxHeight(350);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Assign " + data.vehicleNumber);
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label subLbl = new Label("Change ambulance duty status");
        subLbl.setFont(Font.font("Arial", 13));
        subLbl.setStyle("-fx-text-fill: #855065;");

        Label statusLbl = new Label("Set Status:");
        statusLbl.setStyle("-fx-text-fill: #613045; -fx-font-weight: bold; -fx-font-size: 12.5px;");

        ComboBox<String> statusInput = new ComboBox<>();
        statusInput.getItems().addAll("Available", "En Route", "At Hospital", "Maintenance");
        statusInput.setValue(data.status);
        statusInput.setMaxWidth(Double.MAX_VALUE);
        statusInput.setStyle("""
                    -fx-background-color: #fafafa;
                    -fx-background-radius: 10;
                    -fx-font-size: 13.5px;
                """);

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
                """);
        cancelBtn.setOnAction(e -> removeOverlay(overlay));

        Button saveBtn = new Button("Update Status");
        saveBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                """);
        saveBtn.setOnAction(e -> {
            data.status = statusInput.getValue();
            if (data.status.equalsIgnoreCase("En Route")) {
                data.eta = "ETA: 12 min";
            } else {
                data.eta = null;
            }
            updateStats();
            renderFleetGrid();
            removeOverlay(overlay);
        });

        btnRow.getChildren().addAll(cancelBtn, saveBtn);

        formBox.getChildren().addAll(headerRow, subLbl, statusLbl, statusInput, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private void addOverlay(StackPane overlay) {
        Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().add(overlay);
        } else {
            StackPane wrappedCenter = new StackPane(currentCenter, overlay);
            mainRoot.setCenter(wrappedCenter);
        }
    }

    private void removeOverlay(StackPane overlay) {
        Node currentCenter = mainRoot.getCenter();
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
        closeBtn.setOnAction(e -> removeLogoutOverlay(overlay));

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
        cancelBtn.setOnAction(e -> removeLogoutOverlay(overlay));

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
            removeLogoutOverlay(overlay);
            UserSession.clearSession();
            System.out.println("✅ User logged out successfully!");
            com.core2web.view.SplachScreen.openLoginPage();
        });

        btnRow.getChildren().addAll(cancelBtn, confirmBtn);

        formBox.getChildren().addAll(headerRow, iconRow, contentCard, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addLogoutOverlay(overlay);
    }

    private void addLogoutOverlay(StackPane overlay) {
        Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().add(overlay);
        } else {
            StackPane wrappedCenter = new StackPane(currentCenter, overlay);
            mainRoot.setCenter(wrappedCenter);
        }
    }

    private void removeLogoutOverlay(StackPane overlay) {
        Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().remove(overlay);
        }
    }

    private static class AmbulanceData {
        String vehicleNumber;
        String driverName;
        String driverPhone;
        String status;
        double fuelProgress;
        String fuelPercentText;
        String eta;

        public AmbulanceData(String vehicleNumber, String driverName, String driverPhone, String status,
                double fuelProgress, String fuelPercentText, String eta) {
            this.vehicleNumber = vehicleNumber;
            this.driverName = driverName;
            this.driverPhone = driverPhone;
            this.status = status;
            this.fuelProgress = fuelProgress;
            this.fuelPercentText = fuelPercentText;
            this.eta = eta;
        }
    }

    private static class PickupRequestData {
        String reqId;
        String patientName;
        String location;
        String time;
        String status;

        public PickupRequestData(String reqId, String patientName, String location, String time, String status) {
            this.reqId = reqId;
            this.patientName = patientName;
            this.location = location;
            this.time = time;
            this.status = status;
        }
    }
}
