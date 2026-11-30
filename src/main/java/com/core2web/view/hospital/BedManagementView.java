package com.core2web.view.hospital;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.core2web.view.ScreenSize;
import com.core2web.model.user.UserSession;
import com.core2web.model.hospital.HospitalBedManagementModel;
import com.core2web.dao.hospitaldao.HospitalBedManagementDao;
import com.core2web.view.hospital.TopBarOverlays;

public class BedManagementView {

    private Runnable backToDashboardCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    // Firebase DAO & State
    private HospitalBedManagementDao bedDao = new HospitalBedManagementDao();
    private String currentHospitalEmail;
    private List<HospitalBedManagementModel> bedList = new ArrayList<>();

    // Stat Cards Labels
    private Label totalBedsLabel;
    private Label availableBedsLabel;
    private Label occupiedBedsLabel;
    private Label cleaningBedsLabel;

    // Search and Filter States
    private TextField searchField;
    private String selectedCategory = "All";
    private VBox tableRowsContainer;
    private List<Button> filterButtons = new ArrayList<>();

    public Scene getBedManagementScene(Runnable callBackAction) {
        this.backToDashboardCallback = callBackAction;
        
        currentHospitalEmail = UserSession.getLoggedInEmail();

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        // ✅ Common Sidebar 
        sidebarContainer = HospitalSidebar.build(
            HospitalSidebar.ActivePage.BED_MANAGEMENT,
            backToDashboardCallback,
            this::showLogoutConfirmOverlay
        );
        mainRoot.setLeft(sidebarContainer);

        VBox rightContainer = new VBox();
        rightContainer.setStyle("-fx-background-color: #f8dbe3;");

        HBox topBar = createTopBar();
        ScrollPane scrollContent = createMainContent();
        VBox.setVgrow(scrollContent, Priority.ALWAYS);

        rightContainer.getChildren().addAll(topBar, scrollContent);
        mainRoot.setCenter(rightContainer);

        startFetchingData();

        return new Scene(mainRoot, ScreenSize.getWidth(), ScreenSize.getHeight());
    }

    private void startFetchingData() {
        if (currentHospitalEmail == null || currentHospitalEmail.isEmpty()) {
            System.err.println("No hospital email found in session!");
            return;
        }

        bedDao.listenToBeds(currentHospitalEmail, fetchedBeds -> {
            Platform.runLater(() -> {
                this.bedList = fetchedBeds;
                updateStats();
                renderTableRows();
            });
        });
    }

    private HBox createTopBar() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18, 32, 18, 32));
        header.setStyle("-fx-background-color: #ffffff;-fx-border-color: transparent transparent #EDE0E3 transparent;-fx-border-width: 0 0 1 0;");

        Button menuBtn = new Button("☰");
        menuBtn.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        menuBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #b7135b; -fx-cursor: hand; -fx-padding: 0 8 0 0;");
        menuBtn.setOnAction(e -> {
            if (mainRoot.getLeft() != null) mainRoot.setLeft(null);
            else mainRoot.setLeft(sidebarContainer);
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
            new TopBarOverlays(mainRoot).showNotificationsOverlay();
        });

        StackPane profileCircle = new StackPane();
        profileCircle.setStyle("-fx-cursor: hand;");
        Circle profileBg = new Circle(20);
        profileBg.setFill(Color.web("#4A1C24"));
        Label initials = new Label("AH");
        initials.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");
        profileCircle.getChildren().addAll(profileBg, initials);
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
                createFilterAndSearchSection(),
                createTableCard());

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
        Label title = new Label("Bed Management");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Real-time bed allocation and status tracking");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBedBtn = new Button("+ Add Bed");
        addBedBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        addBedBtn.setStyle("-fx-background-color: #b7135b; -fx-text-fill: #ffffff; -fx-padding: 10 22 10 22; -fx-background-radius: 25; -fx-cursor: hand;");
        addBedBtn.setOnAction(e -> openAddBedDialog());

        header.getChildren().addAll(titleBox, spacer, addBedBtn);
        return header;
    }

    private GridPane createStatsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);

        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(25);
        grid.getColumnConstraints().addAll(c, c, c, c);

        totalBedsLabel = new Label("0");
        availableBedsLabel = new Label("0");
        occupiedBedsLabel = new Label("0");
        cleaningBedsLabel = new Label("0");

        grid.add(createStatCard("TOTAL BEDS", totalBedsLabel, "#ffffff", "#b7135b"), 0, 0);
        grid.add(createStatCard("AVAILABLE", availableBedsLabel, "#ecfcfa", "#008577"), 1, 0);
        grid.add(createStatCard("OCCUPIED", occupiedBedsLabel, "#fdf0ed", "#d32f2f"), 2, 0);
        grid.add(createStatCard("CLEANING", cleaningBedsLabel, "#fff8ee", "#d35d22"), 3, 0);

        return grid;
    }

    private VBox createStatCard(String title, Label valueLabel, String background, String textColor) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(18));
        card.setPrefHeight(105);
        card.setStyle("-fx-background-color: " + background + "; -fx-background-radius: 18; -fx-border-color: #f3c2cd; -fx-border-radius: 18; -fx-border-width: 1; -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 8, 0, 0, 3);");

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        titleLabel.setStyle("-fx-text-fill: " + textColor + ";");

        valueLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        valueLabel.setStyle("-fx-text-fill: " + textColor + ";");

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    private HBox createFilterAndSearchSection() {
        HBox container = new HBox();
        container.setAlignment(Pos.CENTER_LEFT);

        HBox filterBox = new HBox(8);
        filterBox.setAlignment(Pos.CENTER_LEFT);

        String[] categories = { "All", "ICU", "Emergency", "General", "Private" };
        for (String cat : categories) {
            Button pill = new Button(cat);
            pill.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
            pill.setPadding(new Insets(7, 18, 7, 18));

            if (cat.equals(selectedCategory)) {
                pill.setStyle("-fx-background-color: #b7135b; -fx-text-fill: #ffffff; -fx-background-radius: 20; -fx-font-weight: bold; -fx-cursor: hand;");
            } else {
                pill.setStyle("-fx-background-color: #f2e1e6; -fx-text-fill: #613045; -fx-background-radius: 20; -fx-cursor: hand;");
            }

            pill.setOnAction(e -> {
                selectedCategory = cat;
                for (Button b : filterButtons) {
                    b.setStyle("-fx-background-color: #f2e1e6; -fx-text-fill: #613045; -fx-background-radius: 20; -fx-cursor: hand;");
                }
                pill.setStyle("-fx-background-color: #b7135b; -fx-text-fill: #ffffff; -fx-background-radius: 20; -fx-font-weight: bold; -fx-cursor: hand;");
                renderTableRows();
            });

            filterButtons.add(pill);
            filterBox.getChildren().add(pill);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox searchBox = new HBox(8);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(6, 16, 6, 16));
        searchBox.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 25; -fx-border-color: #f3c2cd; -fx-border-radius: 25; -fx-border-width: 1;");

        Label searchIcon = new Label("🔍");
        searchIcon.setStyle("-fx-text-fill: #855065; -fx-font-size: 13px;");

        searchField = new TextField();
        searchField.setPromptText("Search bed number...");
        searchField.setPrefWidth(220);
        searchField.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-font-size: 13.5px; -fx-prompt-text-fill: #a87d90;");
        searchField.textProperty().addListener((obs, oldV, newV) -> renderTableRows());

        searchBox.getChildren().addAll(searchIcon, searchField);
        container.getChildren().addAll(filterBox, spacer, searchBox);
        return container;
    }

    private VBox createTableCard() {
        VBox card = new VBox();
        card.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 18; -fx-border-color: #f3c2cd; -fx-border-radius: 18; -fx-border-width: 1; -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);");

        HBox headerRow = new HBox();
        headerRow.setPadding(new Insets(15, 20, 15, 20));
        headerRow.setStyle("-fx-border-color: transparent transparent #f5d0da transparent; -fx-border-width: 0 0 1 0;");

        headerRow.getChildren().addAll(
                createHeaderLabel("BED NO.", 110),
                createHeaderLabel("TYPE", 130),
                createHeaderLabel("FLOOR", 110),
                createHeaderLabel("STATUS", 130),
                createHeaderLabel("PATIENT", 180),
                createHeaderLabel("ADMITTED", 140),
                createHeaderLabel("ACTIONS", 150));

        tableRowsContainer = new VBox();
        card.getChildren().addAll(headerRow, tableRowsContainer);
        return card;
    }

    private Label createHeaderLabel(String text, double width) {
        Label label = new Label(text);
        label.setPrefWidth(width);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        label.setStyle("-fx-text-fill: #855065;");
        return label;
    }

    private void renderTableRows() {
        if (tableRowsContainer == null) return;
        tableRowsContainer.getChildren().clear();

        String query = searchField != null ? searchField.getText().toLowerCase().trim() : "";

        List<HospitalBedManagementModel> filtered = bedList.stream()
                .filter(b -> selectedCategory.equals("All") || b.getType().equalsIgnoreCase(selectedCategory))
                .filter(b -> query.isEmpty() ||
                        b.getBedNo().toLowerCase().contains(query) ||
                        b.getPatient().toLowerCase().contains(query) ||
                        b.getType().toLowerCase().contains(query))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            HBox emptyRow = new HBox();
            emptyRow.setAlignment(Pos.CENTER);
            emptyRow.setPadding(new Insets(30));
            Label emptyText = new Label("No beds found matching search query or category.");
            emptyText.setFont(Font.font("Arial", 14));
            emptyText.setStyle("-fx-text-fill: #855065;");
            emptyRow.getChildren().add(emptyText);
            tableRowsContainer.getChildren().add(emptyRow);
            return;
        }

        for (int i = 0; i < filtered.size(); i++) {
            HospitalBedManagementModel data = filtered.get(i);
            HBox row = createRow(data, i == filtered.size() - 1);
            tableRowsContainer.getChildren().add(row);
        }
    }

    private HBox createRow(HospitalBedManagementModel data, boolean isLast) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 20, 14, 20));

        if (!isLast) {
            row.setStyle("-fx-border-color: transparent transparent #f7e2e8 transparent; -fx-border-width: 0 0 1 0;");
        }

        Label bedNo = new Label(data.getBedNo());
        bedNo.setPrefWidth(110);
        bedNo.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        bedNo.setStyle("-fx-text-fill: #170b23;");

        Label type = new Label(data.getType());
        type.setPrefWidth(130);
        type.setFont(Font.font("Arial", 14));
        type.setStyle("-fx-text-fill: #170b23;");

        Label floor = new Label(data.getFloor());
        floor.setPrefWidth(110);
        floor.setFont(Font.font("Arial", 14));
        floor.setStyle("-fx-text-fill: #613045;");

        Label statusBadge = new Label(data.getStatus());
        statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        statusBadge.setPadding(new Insets(4, 12, 4, 12));

        if (data.getStatus().equalsIgnoreCase("Occupied")) {
            statusBadge.setStyle("-fx-background-color: #fdeced; -fx-text-fill: #d32f2f; -fx-background-radius: 15;");
        } else if (data.getStatus().equalsIgnoreCase("Cleaning")) {
            statusBadge.setStyle("-fx-background-color: #fff3e0; -fx-text-fill: #e65100; -fx-background-radius: 15;");
        } else {
            statusBadge.setStyle("-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15;");
        }

        HBox statusBox = new HBox(statusBadge);
        statusBox.setPrefWidth(130);
        statusBox.setAlignment(Pos.CENTER_LEFT);

        Label patient = new Label(data.getPatient());
        patient.setPrefWidth(180);
        patient.setFont(Font.font("Arial", 14));
        patient.setStyle("-fx-text-fill: #170b23;");

        Label admitted = new Label(data.getAdmittedDate());
        admitted.setPrefWidth(140);
        admitted.setFont(Font.font("Arial", 13.5));
        admitted.setStyle("-fx-text-fill: #855065;");

        HBox actionsBox = new HBox(8);
        actionsBox.setPrefWidth(150);
        actionsBox.setAlignment(Pos.CENTER_LEFT);

        Label editIcon = new Label("✎");
        editIcon.setFont(Font.font("Arial", 14));
        editIcon.setStyle("-fx-text-fill: #855065; -fx-cursor: hand;");
        editIcon.setOnMouseClicked(e -> openEditDialog(data));

        actionsBox.getChildren().add(editIcon);

        if (data.getStatus().equalsIgnoreCase("Occupied")) {
            Button dischargeBtn = new Button("Discharge");
            dischargeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            dischargeBtn.setStyle("-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15; -fx-padding: 4 12 4 12; -fx-cursor: hand;");
            
            // ✅ Firebase Data Update on Discharge
            dischargeBtn.setOnAction(e -> {
                data.setStatus("Cleaning");
                data.setPatient("—");
                data.setAdmittedDate("—");
                bedDao.addOrUpdateBed(currentHospitalEmail, data, null);
            });
            actionsBox.getChildren().add(dischargeBtn);

        } else if (data.getStatus().equalsIgnoreCase("Available")) {
            Button assignBtn = new Button("Assign");
            assignBtn.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            assignBtn.setStyle("-fx-background-color: #fdeced; -fx-text-fill: #b7135b; -fx-background-radius: 15; -fx-padding: 4 12 4 12; -fx-cursor: hand;");
            assignBtn.setOnAction(e -> openAssignDialog(data));
            actionsBox.getChildren().add(assignBtn);
        }

        row.getChildren().addAll(bedNo, type, floor, statusBox, patient, admitted, actionsBox);
        return row;
    }

    private void updateStats() {
        if (totalBedsLabel == null) return;

        long available = bedList.stream().filter(b -> b.getStatus().equalsIgnoreCase("Available")).count();
        long occupied = bedList.stream().filter(b -> b.getStatus().equalsIgnoreCase("Occupied")).count();
        long cleaning = bedList.stream().filter(b -> b.getStatus().equalsIgnoreCase("Cleaning")).count();

        totalBedsLabel.setText(String.valueOf(bedList.size()));
        availableBedsLabel.setText(String.valueOf(available));
        occupiedBedsLabel.setText(String.valueOf(occupied));
        cleaningBedsLabel.setText(String.valueOf(cleaning));
    }

    private void openAddBedDialog() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(400);
        formBox.setMaxHeight(500);
        formBox.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);");

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Add New Bed");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label bedLbl = new Label("Bed Number:");
        bedLbl.setStyle("-fx-text-fill: #613045; -fx-font-weight: bold; -fx-font-size: 12.5px;");
        TextField bedNoInput = new TextField();
        bedNoInput.setPromptText("e.g. ICU-04");
        bedNoInput.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-border-color: #f3c2cd; -fx-border-radius: 10; -fx-border-width: 1; -fx-padding: 10 15 10 15; -fx-font-size: 13.5px;");

        Label typeLbl = new Label("Type:");
        typeLbl.setStyle("-fx-text-fill: #613045; -fx-font-weight: bold; -fx-font-size: 12.5px;");
        ComboBox<String> typeInput = new ComboBox<>();
        typeInput.getItems().addAll("ICU", "Emergency", "General", "Private");
        typeInput.setValue("ICU");
        typeInput.setMaxWidth(Double.MAX_VALUE);
        typeInput.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-font-size: 13.5px;");

        Label floorLbl = new Label("Floor:");
        floorLbl.setStyle("-fx-text-fill: #613045; -fx-font-weight: bold; -fx-font-size: 12.5px;");
        TextField floorInput = new TextField();
        floorInput.setPromptText("e.g. 2nd");
        floorInput.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-border-color: #f3c2cd; -fx-border-radius: 10; -fx-border-width: 1; -fx-padding: 10 15 10 15; -fx-font-size: 13.5px;");

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #613045; -fx-border-color: #f3c2cd; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold;");
        cancelBtn.setOnAction(e -> removeOverlay(overlay));

        Button saveBtn = new Button("Save Bed");
        saveBtn.setStyle("-fx-background-color: #b7135b; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold;");
        
        // ✅ Firebase Data Update on Add Bed
        saveBtn.setOnAction(e -> {
            if (!bedNoInput.getText().trim().isEmpty()) {
                HospitalBedManagementModel newBed = new HospitalBedManagementModel(
                    bedNoInput.getText().trim(), typeInput.getValue(), floorInput.getText().trim(),
                    "Available", "—", "—"
                );
                bedDao.addOrUpdateBed(currentHospitalEmail, newBed, () -> {
                    Platform.runLater(() -> removeOverlay(overlay));
                });
            }
        });

        btnRow.getChildren().addAll(cancelBtn, saveBtn);
        formBox.getChildren().addAll(headerRow, bedLbl, bedNoInput, typeLbl, typeInput, floorLbl, floorInput, btnRow);
        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private void openAssignDialog(HospitalBedManagementModel data) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(400);
        formBox.setMaxHeight(450);
        formBox.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);");

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Assign Patient to " + data.getBedNo());
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label patLbl = new Label("Patient Name:");
        patLbl.setStyle("-fx-text-fill: #613045; -fx-font-weight: bold; -fx-font-size: 12.5px;");
        TextField patientInput = new TextField();
        patientInput.setPromptText("Patient Full Name");
        patientInput.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-border-color: #f3c2cd; -fx-border-radius: 10; -fx-border-width: 1; -fx-padding: 10 15 10 15; -fx-font-size: 13.5px;");

        Label dateLbl = new Label("Admitted Date:");
        dateLbl.setStyle("-fx-text-fill: #613045; -fx-font-weight: bold; -fx-font-size: 12.5px;");
        DatePicker dateInput = new DatePicker();
        dateInput.setPromptText("Select Date");
        dateInput.setMaxWidth(Double.MAX_VALUE);
        dateInput.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-font-size: 13.5px;");

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #613045; -fx-border-color: #f3c2cd; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold;");
        cancelBtn.setOnAction(e -> removeOverlay(overlay));

        Button assignBtn = new Button("Confirm Assignment");
        assignBtn.setStyle("-fx-background-color: #b7135b; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold;");
        
        // ✅ Firebase Data Update on Assign
        assignBtn.setOnAction(e -> {
            if (!patientInput.getText().trim().isEmpty()) {
                data.setPatient(patientInput.getText().trim());
                data.setAdmittedDate(dateInput.getValue() != null ? dateInput.getValue().toString() : "2026-08-13");
                data.setStatus("Occupied");
                
                bedDao.addOrUpdateBed(currentHospitalEmail, data, () -> {
                    Platform.runLater(() -> removeOverlay(overlay));
                });
            }
        });

        btnRow.getChildren().addAll(cancelBtn, assignBtn);
        formBox.getChildren().addAll(headerRow, patLbl, patientInput, dateLbl, dateInput, btnRow);
        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private void openEditDialog(HospitalBedManagementModel data) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(380);
        formBox.setMaxHeight(320);
        formBox.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);");

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Edit Bed " + data.getBedNo());
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label statusLbl = new Label("Status for " + data.getBedNo() + ":");
        statusLbl.setStyle("-fx-text-fill: #613045; -fx-font-weight: bold; -fx-font-size: 12.5px;");

        ComboBox<String> statusInput = new ComboBox<>();
        statusInput.getItems().addAll("Available", "Occupied", "Cleaning");
        statusInput.setValue(data.getStatus());
        statusInput.setMaxWidth(Double.MAX_VALUE);
        statusInput.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-font-size: 13.5px;");

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #613045; -fx-border-color: #f3c2cd; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold;");
        cancelBtn.setOnAction(e -> removeOverlay(overlay));

        Button saveBtn = new Button("Update Status");
        saveBtn.setStyle("-fx-background-color: #b7135b; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold;");
        
        // ✅ Firebase Data Update on Status Edit
        saveBtn.setOnAction(e -> {
            data.setStatus(statusInput.getValue());
            if (data.getStatus().equals("Cleaning") || data.getStatus().equals("Available")) {
                data.setPatient("—");
                data.setAdmittedDate("—");
            }
            bedDao.addOrUpdateBed(currentHospitalEmail, data, () -> {
                Platform.runLater(() -> removeOverlay(overlay));
            });
        });

        btnRow.getChildren().addAll(cancelBtn, saveBtn);
        formBox.getChildren().addAll(headerRow, statusLbl, statusInput, btnRow);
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
        formBox.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);");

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
        contentCard.setStyle("-fx-background-color: #fdf5f7; -fx-background-radius: 15; -fx-border-color: #f3c2cd; -fx-border-radius: 15; -fx-border-width: 1;");

        Label contentLbl = new Label("You will be redirected to the login page. Any unsaved changes will be lost.");
        contentLbl.setFont(Font.font("Arial", 13.5));
        contentLbl.setStyle("-fx-text-fill: #170b23;");
        contentLbl.setWrapText(true);

        contentCard.getChildren().add(contentLbl);

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #613045; -fx-border-color: #f3c2cd; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold;");
        cancelBtn.setOnAction(e -> removeOverlay(overlay));

        Button confirmBtn = new Button("↪  Logout");
        confirmBtn.setStyle("-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold;");
        confirmBtn.setOnAction(e -> {
            removeOverlay(overlay);
            UserSession.clearSession();
            com.core2web.view.SplachScreen.openLoginPage(); 
        });

        btnRow.getChildren().addAll(cancelBtn, confirmBtn);
        formBox.getChildren().addAll(headerRow, iconRow, contentCard, btnRow);
        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }
}
