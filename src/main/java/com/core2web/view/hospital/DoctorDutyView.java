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
import javafx.application.Platform;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.core2web.view.ScreenSize;
import com.core2web.model.user.UserSession;
import com.core2web.view.hospital.TopBarOverlays;

public class DoctorDutyView {

    private Runnable backToDashboardCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    // Stat Labels
    private Label onDutyLabel;
    private Label emergencyLabel;
    private Label onLeaveLabel;
    private Label totalDoctorsLabel;

    // Search & Filter states
    private TextField searchField;
    private String selectedFilter = "Today";
    private VBox doctorRowsContainer;

    private List<DoctorData> doctorList = new ArrayList<>();
    private List<Button> filterButtons = new ArrayList<>();

    public DoctorDutyView() {
        initSampleData();
    }

    private void initSampleData() {
        doctorList.add(new DoctorData("Dr. Ananya Reddy", "Gynaecology", "OPD", 12, "Morning 7-3", "+91 98400 77001", "On Duty"));
        doctorList.add(new DoctorData("Dr. Preethi Shetty", "Emergency Medicine", "ER", 9, "Morning 7-3", "+91 98400 77002", "Emergency"));
        doctorList.add(new DoctorData("Dr. Sanya Kapoor", "Endocrinology", "OPD", 7, "Afternoon 3-11", "+91 98400 77003", "Off Duty"));
        doctorList.add(new DoctorData("Dr. Lakshmi Varma", "Obstetrics", "Labour", 15, "Night 11-7", "+91 98400 77004", "On Leave"));
        doctorList.add(new DoctorData("Dr. Meghna Iyer", "Internal Medicine", "General", 6, "Morning 7-3", "+91 98400 77005", "On Duty"));
    }

    public Scene getDoctorDutyScene(Runnable callBackAction) {
        this.backToDashboardCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        // ✅ 1. Common Sidebar Navigation
        sidebarContainer = HospitalSidebar.build(
            HospitalSidebar.ActivePage.DOCTOR_DUTY,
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

        return new Scene(mainRoot, ScreenSize.getWidth(), ScreenSize.getHeight());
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
                createDoctorsListCard());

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
        Label title = new Label("Doctor Duty Management");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Shifts, availability, and scheduling");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addDoctorBtn = new Button("+ Add Doctor");
        addDoctorBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        addDoctorBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-padding: 10 22 10 22;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """);
        addDoctorBtn.setOnAction(e -> openAddDoctorDialog());

        header.getChildren().addAll(titleBox, spacer, addDoctorBtn);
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

        onDutyLabel = new Label("12");
        emergencyLabel = new Label("4");
        onLeaveLabel = new Label("3");
        totalDoctorsLabel = new Label("28");

        grid.add(createStatCard("ON DUTY NOW", onDutyLabel, "#ecfcfa", "#008577"), 0, 0);
        grid.add(createStatCard("EMERGENCY DUTY", emergencyLabel, "#fdf0ed", "#d32f2f"), 1, 0);
        grid.add(createStatCard("ON LEAVE", onLeaveLabel, "#fff8ee", "#d35d22"), 2, 0);
        grid.add(createStatCard("TOTAL DOCTORS", totalDoctorsLabel, "#fce4ec", "#b7135b"), 3, 0);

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

    private VBox createDoctorsListCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(22));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        HBox filterSearchRow = new HBox();
        filterSearchRow.setAlignment(Pos.CENTER_LEFT);

        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);
        String[] filters = { "Today", "This Week", "OPD Schedule" };
        for (String f : filters) {
            Button pill = new Button(f);
            pill.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
            pill.setPadding(new Insets(7, 18, 7, 18));

            if (f.equals(selectedFilter)) {
                pill.setStyle("-fx-background-color: #b7135b; -fx-text-fill: #ffffff; -fx-background-radius: 20; -fx-font-weight: bold; -fx-cursor: hand;");
            } else {
                pill.setStyle("-fx-background-color: #f2e1e6; -fx-text-fill: #613045; -fx-background-radius: 20; -fx-cursor: hand;");
            }

            pill.setOnAction(e -> {
                selectedFilter = f;
                for (Button b : filterButtons) {
                    b.setStyle("-fx-background-color: #f2e1e6; -fx-text-fill: #613045; -fx-background-radius: 20; -fx-cursor: hand;");
                }
                pill.setStyle("-fx-background-color: #b7135b; -fx-text-fill: #ffffff; -fx-background-radius: 20; -fx-font-weight: bold; -fx-cursor: hand;");
                renderDoctorRows();
            });

            filterButtons.add(pill);
            filterBox.getChildren().add(pill);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox searchBox = new HBox(8);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(6, 16, 6, 16));
        searchBox.setStyle("""
                    -fx-background-color: #f7f2f4;
                    -fx-background-radius: 25;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                """);

        Label searchIcon = new Label("🔍");
        searchIcon.setStyle("-fx-text-fill: #855065; -fx-font-size: 13px;");

        searchField = new TextField();
        searchField.setPromptText("Search doctor...");
        searchField.setPrefWidth(240);
        searchField.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-font-size: 13.5px; -fx-prompt-text-fill: #a87d90;");

        searchField.textProperty().addListener((obs, oldV, newV) -> renderDoctorRows());

        searchBox.getChildren().addAll(searchIcon, searchField);

        filterSearchRow.getChildren().addAll(filterBox, spacer, searchBox);

        doctorRowsContainer = new VBox();
        renderDoctorRows();

        card.getChildren().addAll(filterSearchRow, doctorRowsContainer);
        return card;
    }

    private void renderDoctorRows() {
        if (doctorRowsContainer == null)
            return;
        doctorRowsContainer.getChildren().clear();

        String query = searchField != null ? searchField.getText().toLowerCase().trim() : "";

        List<DoctorData> filtered = doctorList.stream()
                .filter(d -> query.isEmpty() ||
                        d.name.toLowerCase().contains(query) ||
                        d.department.toLowerCase().contains(query) ||
                        d.ward.toLowerCase().contains(query))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            Label empty = new Label("No doctors match the current filter.");
            empty.setPadding(new Insets(20));
            empty.setStyle("-fx-text-fill: #855065;");
            doctorRowsContainer.getChildren().add(empty);
            return;
        }

        for (int i = 0; i < filtered.size(); i++) {
            HBox row = createDoctorRow(filtered.get(i), i == filtered.size() - 1);
            doctorRowsContainer.getChildren().add(row);
        }

        updateStats();
    }

    private HBox createDoctorRow(DoctorData d, boolean isLast) {
        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 5, 14, 5));

        if (!isLast) {
            row.setStyle("-fx-border-color: transparent transparent #f7e2e8 transparent; -fx-border-width: 0 0 1 0;");
        }

        String firstLetter = d.name.replace("Dr. ", "").substring(0, 1).toUpperCase();
        Label avatar = new Label(firstLetter);
        avatar.setAlignment(Pos.CENTER);
        avatar.setPrefSize(45, 45);
        avatar.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        avatar.setStyle("-fx-background-color: #fce4ec; -fx-text-fill: #b7135b; -fx-background-radius: 50%;");

        VBox infoBox = new VBox(3);
        Label nameLabel = new Label(d.name);
        nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Label detailsLabel = new Label(d.department + " · " + d.ward + " · " + d.years + " yrs");
        detailsLabel.setFont(Font.font("Arial", 13));
        detailsLabel.setStyle("-fx-text-fill: #855065;");

        infoBox.getChildren().addAll(nameLabel, detailsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox shiftBox = new VBox(3);
        shiftBox.setAlignment(Pos.CENTER_RIGHT);

        Label shiftLabel = new Label(d.shift);
        shiftLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        shiftLabel.setStyle("-fx-text-fill: #170b23;");

        Label phoneLabel = new Label(d.phone);
        phoneLabel.setFont(Font.font("Arial", 12.5));
        phoneLabel.setStyle("-fx-text-fill: #855065;");

        shiftBox.getChildren().addAll(shiftLabel, phoneLabel);

        Label statusBadge = new Label(d.status);
        statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        statusBadge.setPadding(new Insets(5, 15, 5, 15));

        switch (d.status) {
            case "On Duty":
                statusBadge.setStyle("-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15;");
                break;
            case "Emergency":
                statusBadge.setStyle("-fx-background-color: #fdecee; -fx-text-fill: #d32f2f; -fx-background-radius: 15;");
                break;
            case "Off Duty":
                statusBadge.setStyle("-fx-background-color: #fce4ec; -fx-text-fill: #b7135b; -fx-background-radius: 15;");
                break;
            case "On Leave":
                statusBadge.setStyle("-fx-background-color: #fff3e0; -fx-text-fill: #e65100; -fx-background-radius: 15;");
                break;
        }

        Label editIcon = new Label("✎");
        editIcon.setFont(Font.font("Arial", 15));
        editIcon.setStyle("-fx-text-fill: #855065; -fx-cursor: hand; -fx-padding: 0 5 0 15;");
        editIcon.setOnMouseClicked(e -> openEditDoctorDialog(d));

        Label callIcon = new Label("📞");
        callIcon.setFont(Font.font("Arial", 15));
        callIcon.setStyle("-fx-text-fill: #855065; -fx-cursor: hand; -fx-padding: 0 5 0 8;");
        callIcon.setOnMouseClicked(e -> showCallDialog(d));

        row.getChildren().addAll(avatar, infoBox, spacer, shiftBox, statusBadge, editIcon, callIcon);
        return row;
    }

    private void updateStats() {
        if (onDutyLabel == null)
            return;

        long onDuty = doctorList.stream().filter(d -> d.status.equalsIgnoreCase("On Duty")).count();
        long emergency = doctorList.stream().filter(d -> d.status.equalsIgnoreCase("Emergency")).count();
        long onLeave = doctorList.stream().filter(d -> d.status.equalsIgnoreCase("On Leave")).count();

        onDutyLabel.setText(String.valueOf(onDuty));
        emergencyLabel.setText(String.valueOf(emergency));
        onLeaveLabel.setText(String.valueOf(onLeave));
        totalDoctorsLabel.setText(String.valueOf(doctorList.size() + 23));
    }

    private void openAddDoctorDialog() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(12);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(420);
        formBox.setMaxHeight(680);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Add Doctor");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label subtitle = new Label("Fill in doctor details below");
        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setStyle("-fx-text-fill: #855065;");

        String fieldStyle = """
                    -fx-background-color: #fafafa;
                    -fx-background-radius: 10;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 10;
                    -fx-border-width: 1;
                    -fx-padding: 10 15 10 15;
                    -fx-font-size: 13.5px;
                """;

        Label nameLbl = createFieldLabel("Doctor Name:");
        TextField nameInput = new TextField();
        nameInput.setPromptText("e.g. Dr. Riya");
        nameInput.setStyle(fieldStyle);

        Label deptLbl = createFieldLabel("Department:");
        TextField deptInput = new TextField();
        deptInput.setPromptText("e.g. Cardiology");
        deptInput.setStyle(fieldStyle);

        Label wardLbl = createFieldLabel("Ward:");
        TextField wardInput = new TextField();
        wardInput.setPromptText("e.g. OPD");
        wardInput.setStyle(fieldStyle);

        Label yearsLbl = createFieldLabel("Experience (Years):");
        TextField yearsInput = new TextField();
        yearsInput.setPromptText("e.g. 5");
        yearsInput.setStyle(fieldStyle);

        Label shiftLbl = createFieldLabel("Shift:");
        TextField shiftInput = new TextField();
        shiftInput.setPromptText("e.g. Morning 7-3");
        shiftInput.setStyle(fieldStyle);

        Label phoneLbl = createFieldLabel("Phone Number:");
        TextField phoneInput = new TextField();
        phoneInput.setPromptText("+91 98400 XXXXX");
        phoneInput.setStyle(fieldStyle);

        Label statusLbl = createFieldLabel("Status:");
        ComboBox<String> statusInput = new ComboBox<>();
        statusInput.getItems().addAll("On Duty", "Emergency", "Off Duty", "On Leave");
        statusInput.setValue("On Duty");
        statusInput.setMaxWidth(Double.MAX_VALUE);
        statusInput.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-font-size: 13.5px;");

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #613045; -fx-border-color: #f3c2cd; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 13px;");
        cancelBtn.setOnAction(e -> removeOverlay(overlay));

        Button saveBtn = new Button("Add Doctor");
        saveBtn.setStyle("-fx-background-color: #b7135b; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 13px;");
        saveBtn.setOnAction(e -> {
            try {
                doctorList.add(new DoctorData(
                        nameInput.getText().trim().isEmpty() ? "Dr. Unknown" : nameInput.getText().trim(),
                        deptInput.getText().trim(),
                        wardInput.getText().trim(),
                        Integer.parseInt(yearsInput.getText().trim().isEmpty() ? "0" : yearsInput.getText().trim()),
                        shiftInput.getText().trim(),
                        phoneInput.getText().trim(),
                        statusInput.getValue()));
                renderDoctorRows();
                removeOverlay(overlay);
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Please fill valid data").showAndWait();
            }
        });

        btnRow.getChildren().addAll(cancelBtn, saveBtn);

        formBox.getChildren().addAll(
                headerRow, subtitle,
                nameLbl, nameInput,
                deptLbl, deptInput,
                wardLbl, wardInput,
                yearsLbl, yearsInput,
                shiftLbl, shiftInput,
                phoneLbl, phoneInput,
                statusLbl, statusInput,
                btnRow);

        ScrollPane scrollPane = new ScrollPane(formBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setMaxWidth(440);
        scrollPane.setMaxHeight(680);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        scrollPane.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            for (Node node : scrollPane.lookupAll(".scroll-bar")) {
                node.setStyle("-fx-opacity: 0; -fx-pref-width: 0; -fx-pref-height: 0;");
            }
        });

        StackPane.setAlignment(scrollPane, Pos.CENTER);
        overlay.getChildren().add(scrollPane);

        addOverlay(overlay);
    }

    private void openEditDoctorDialog(DoctorData d) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(420);
        formBox.setMaxHeight(450);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Update Duty Status");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        VBox infoCard = new VBox(6);
        infoCard.setPadding(new Insets(15));
        infoCard.setStyle("""
                    -fx-background-color: #fdf5f7;
                    -fx-background-radius: 12;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 12;
                    -fx-border-width: 1;
                """);

        Label nameInfo = new Label(d.name);
        nameInfo.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        nameInfo.setStyle("-fx-text-fill: #170b23;");

        Label deptInfo = new Label("📍 " + d.department + " • " + d.ward);
        deptInfo.setFont(Font.font("Arial", 13));
        deptInfo.setStyle("-fx-text-fill: #855065;");

        infoCard.getChildren().addAll(nameInfo, deptInfo);

        Label statusLbl = createFieldLabel("Status:");

        ComboBox<String> statusInput = new ComboBox<>();
        statusInput.getItems().addAll("On Duty", "Emergency", "Off Duty", "On Leave");
        statusInput.setValue(d.status);
        statusInput.setMaxWidth(Double.MAX_VALUE);
        statusInput.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-font-size: 13.5px;");

        Label shiftLbl = createFieldLabel("Shift:");
        TextField shiftInput = new TextField(d.shift);
        shiftInput.setPromptText("Shift Timing");
        shiftInput.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-border-color: #f3c2cd; -fx-border-radius: 10; -fx-border-width: 1; -fx-padding: 10 15 10 15; -fx-font-size: 13.5px;");

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #613045; -fx-border-color: #f3c2cd; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold;");
        cancelBtn.setOnAction(e -> removeOverlay(overlay));

        Button saveBtn = new Button("Update");
        saveBtn.setStyle("-fx-background-color: #b7135b; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold;");
        saveBtn.setOnAction(e -> {
            d.status = statusInput.getValue();
            d.shift = shiftInput.getText().trim();
            renderDoctorRows();
            removeOverlay(overlay);
        });

        btnRow.getChildren().addAll(cancelBtn, saveBtn);

        formBox.getChildren().addAll(headerRow, infoCard, statusLbl, statusInput, shiftLbl, shiftInput, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);

        addOverlay(overlay);
    }

    private void showCallDialog(DoctorData d) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(380);
        formBox.setMaxHeight(320);
        formBox.setAlignment(Pos.CENTER);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        Label phoneIcon = new Label("📞");
        phoneIcon.setFont(Font.font("Arial", FontWeight.BOLD, 40));

        Label title = new Label("Calling Doctor");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #b7135b;");

        Label doctorName = new Label(d.name);
        doctorName.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        doctorName.setStyle("-fx-text-fill: #170b23;");

        Label phoneNum = new Label("Dialing " + d.phone + "...");
        phoneNum.setFont(Font.font("Arial", 14));
        phoneNum.setStyle("-fx-text-fill: #855065;");

        Button okBtn = new Button("End Call");
        okBtn.setStyle("""
                    -fx-background-color: #d32f2f;
                    -fx-text-fill: white;
                    -fx-background-radius: 25;
                    -fx-padding: 12 40 12 40;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                    -fx-font-size: 14px;
                """);
        okBtn.setOnAction(e -> removeOverlay(overlay));

        formBox.getChildren().addAll(phoneIcon, title, doctorName, phoneNum, okBtn);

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
        cancelBtn.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #613045; -fx-border-color: #f3c2cd; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 13px;");
        cancelBtn.setOnAction(e -> removeLogoutOverlay(overlay));

        Button confirmBtn = new Button("↪  Logout");
        confirmBtn.setStyle("-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 13px;");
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

    private void removeOverlay(StackPane overlay) {
        Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().remove(overlay);
        }
    }

    private Label createFieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-text-fill: #613045; -fx-font-weight: bold; -fx-font-size: 12.5px;");
        return lbl;
    }

    private static class DoctorData {
        String name;
        String department;
        String ward;
        int years;
        String shift;
        String phone;
        String status;

        public DoctorData(String name, String department, String ward, int years, String shift, String phone, String status) {
            this.name = name;
            this.department = department;
            this.ward = ward;
            this.years = years;
            this.shift = shift;
            this.phone = phone;
            this.status = status;
        }
    }
}
