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
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.core2web.view.ScreenSize;
import com.core2web.model.user.UserSession;
import com.core2web.view.hospital.TopBarOverlays;
import com.core2web.model.hospital.HospitalNetworkModel;
import com.core2web.dao.hospitaldao.HospitalNetworkDao;

public class HospitalListView {

    private Runnable backToDashboardCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    // Firebase DAO & State
    private HospitalNetworkDao networkDao = new HospitalNetworkDao();
    private String currentHospitalEmail;
    private List<HospitalNetworkModel> hospitalList = new ArrayList<>();

    private TextField searchField;
    private GridPane hospitalGrid;

    public Scene getHospitalListScene(Runnable callBackAction) {
        this.backToDashboardCallback = callBackAction;
        currentHospitalEmail = UserSession.getLoggedInEmail();

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        // ✅ 1. Common Sidebar Navigation
        sidebarContainer = HospitalSidebar.build(
            HospitalSidebar.ActivePage.HOSPITAL_NETWORK,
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

        // ✅ 2. Start fetching Firebase Real-Time Data
        startFetchingData();

        return new Scene(mainRoot, ScreenSize.getWidth(), ScreenSize.getHeight());
    }

    private void startFetchingData() {
        if (currentHospitalEmail == null || currentHospitalEmail.isEmpty()) return;

        networkDao.listenToNetwork(currentHospitalEmail, fetchedList -> {
            Platform.runLater(() -> {
                this.hospitalList = fetchedList;
                renderHospitalGrid();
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
        VBox contentBox = new VBox(20);
        contentBox.setPadding(new Insets(25, 30, 35, 30));
        contentBox.setStyle("-fx-background-color: transparent;");

        contentBox.getChildren().addAll(
                createHeaderSection(),
                createSearchBar(),
                createHospitalGrid());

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
        Label title = new Label("Hospital Network");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("HerHealth partner hospitals");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = new Button("+ Add Hospital");
        addBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        addBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-padding: 10 22 10 22;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """);
        addBtn.setOnAction(e -> openAddHospitalDialog());

        header.getChildren().addAll(titleBox, spacer, addBtn);
        return header;
    }

    private HBox createSearchBar() {
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(14, 22, 14, 22));
        searchBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 15;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                """);

        Label searchIcon = new Label("🔍");
        searchIcon.setStyle("-fx-text-fill: #855065; -fx-font-size: 14px;");

        searchField = new TextField();
        searchField.setPromptText("Search by hospital name, city...");
        searchField.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-font-size: 14px; -fx-prompt-text-fill: #a87d90;");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        searchField.textProperty().addListener((obs, oldV, newV) -> renderHospitalGrid());

        searchBox.getChildren().addAll(searchIcon, searchField);
        return searchBox;
    }

    private GridPane createHospitalGrid() {
        hospitalGrid = new GridPane();
        hospitalGrid.setHgap(20);
        hospitalGrid.setVgap(20);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        hospitalGrid.getColumnConstraints().addAll(c1, c2);

        renderHospitalGrid();
        return hospitalGrid;
    }

    private void renderHospitalGrid() {
        if (hospitalGrid == null) return;
        hospitalGrid.getChildren().clear();

        String query = searchField != null ? searchField.getText().toLowerCase().trim() : "";

        List<HospitalNetworkModel> filtered = hospitalList.stream()
                .filter(h -> query.isEmpty() ||
                        h.getName().toLowerCase().contains(query) ||
                        h.getCity().toLowerCase().contains(query))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            Label emptyLbl = new Label("No hospitals found matching the query.");
            emptyLbl.setPadding(new Insets(30));
            emptyLbl.setStyle("-fx-text-fill: #855065;");
            hospitalGrid.add(emptyLbl, 0, 0);
            return;
        }

        for (int i = 0; i < filtered.size(); i++) {
            HospitalNetworkModel hospital = filtered.get(i);
            VBox card = createHospitalCard(hospital);
            hospitalGrid.add(card, i % 2, i / 2);
        }
    }

    private VBox createHospitalCard(HospitalNetworkModel h) {
        VBox card = new VBox(14);
        card.setPadding(new Insets(20));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.TOP_LEFT);

        VBox nameBox = new VBox(3);
        Label nameLabel = new Label(h.getName());
        nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Label cityLabel = new Label("📍 " + h.getCity());
        cityLabel.setFont(Font.font("Arial", 13));
        cityLabel.setStyle("-fx-text-fill: #855065;");

        nameBox.getChildren().addAll(nameLabel, cityLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(h.getStatus());
        statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        statusBadge.setPadding(new Insets(5, 15, 5, 15));

        if (h.getStatus().equalsIgnoreCase("Active")) {
            statusBadge.setStyle("-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15;");
        } else {
            statusBadge.setStyle("-fx-background-color: #fff3e0; -fx-text-fill: #e65100; -fx-background-radius: 15;");
        }

        topRow.getChildren().addAll(nameBox, spacer, statusBadge);

        HBox infoRow = new HBox(12);
        infoRow.setPrefHeight(75);

        VBox bedsBox = new VBox(4);
        bedsBox.setAlignment(Pos.CENTER);
        bedsBox.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 14;");
        bedsBox.setPadding(new Insets(12));
        HBox.setHgrow(bedsBox, Priority.ALWAYS);

        Label bedsCountLabel = new Label(String.valueOf(h.getTotalBeds()));
        bedsCountLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        bedsCountLabel.setStyle("-fx-text-fill: #b7135b;");

        Label bedsSubLabel = new Label("Total Beds");
        bedsSubLabel.setFont(Font.font("Arial", 12.5));
        bedsSubLabel.setStyle("-fx-text-fill: #855065;");

        bedsBox.getChildren().addAll(bedsCountLabel, bedsSubLabel);

        VBox emergencyBox = new VBox(4);
        emergencyBox.setAlignment(Pos.CENTER);
        emergencyBox.setPadding(new Insets(12));
        HBox.setHgrow(emergencyBox, Priority.ALWAYS);

        Label emergencyLabel = new Label(h.isEmergencyAvailable() ? "✓ Available" : "✗ No");
        emergencyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 17));

        Label emergencySubLabel = new Label("Emergency");
        emergencySubLabel.setFont(Font.font("Arial", 12.5));

        if (h.isEmergencyAvailable()) {
            emergencyBox.setStyle("-fx-background-color: #ecfcfa; -fx-background-radius: 14;");
            emergencyLabel.setStyle("-fx-text-fill: #00796b;");
            emergencySubLabel.setStyle("-fx-text-fill: #00796b;");
        } else {
            emergencyBox.setStyle("-fx-background-color: #fdecee; -fx-background-radius: 14;");
            emergencyLabel.setStyle("-fx-text-fill: #d32f2f;");
            emergencySubLabel.setStyle("-fx-text-fill: #d32f2f;");
        }

        emergencyBox.getChildren().addAll(emergencyLabel, emergencySubLabel);
        infoRow.getChildren().addAll(bedsBox, emergencyBox);

        FlowPane tagsPane = new FlowPane(8, 8);
        if(h.getSpecialties() != null) {
            for (String tag : h.getSpecialties()) {
                Label tagLabel = new Label(tag.trim());
                tagLabel.setFont(Font.font("Arial", 12));
                tagLabel.setPadding(new Insets(4, 12, 4, 12));
                tagLabel.setStyle("-fx-background-color: #fce4ec; -fx-text-fill: #b7135b; -fx-background-radius: 15;");
                tagsPane.getChildren().add(tagLabel);
            }
        }

        HBox bottomRow = new HBox();
        bottomRow.setAlignment(Pos.CENTER_LEFT);

        Label phoneLabel = new Label("📞 " + h.getPhone());
        phoneLabel.setFont(Font.font("Arial", 13));
        phoneLabel.setStyle("-fx-text-fill: #855065;");

        Region btnSpacer = new Region();
        HBox.setHgrow(btnSpacer, Priority.ALWAYS);

        Button viewBtn = new Button("View");
        viewBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        viewBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #613045;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-background-radius: 18;
                    -fx-padding: 7 25 7 25;
                    -fx-cursor: hand;
                """);
        viewBtn.setOnAction(e -> showViewDialog(h));

        bottomRow.getChildren().addAll(phoneLabel, btnSpacer, viewBtn);
        card.getChildren().addAll(topRow, infoRow, tagsPane, bottomRow);
        return card;
    }

    private void showViewDialog(HospitalNetworkModel h) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(450);
        formBox.setMaxHeight(600);
        formBox.setStyle("-fx-background-color: #ffffff;-fx-background-radius: 20;-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);");

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Hospital Details");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        VBox hospitalNameCard = new VBox(4);
        hospitalNameCard.setPadding(new Insets(15));
        hospitalNameCard.setStyle("-fx-background-color: #fdf5f7; -fx-background-radius: 12; -fx-border-color: #f3c2cd; -fx-border-radius: 12; -fx-border-width: 1;");

        Label nameLabel = new Label(h.getName());
        nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Label cityLabel = new Label("📍 " + h.getCity());
        cityLabel.setFont(Font.font("Arial", 14));
        cityLabel.setStyle("-fx-text-fill: #855065;");

        hospitalNameCard.getChildren().addAll(nameLabel, cityLabel);

        VBox infoBox = new VBox(12);

        infoBox.getChildren().add(createInfoRow("📊 Status:", h.getStatus(), h.getStatus().equalsIgnoreCase("Active") ? "#00796b" : "#e65100"));
        infoBox.getChildren().add(createInfoRow("🛏 Total Beds:", String.valueOf(h.getTotalBeds()), "#170b23"));
        infoBox.getChildren().add(createInfoRow("🚑 Emergency:", h.isEmergencyAvailable() ? "Available ✓" : "Not Available ✗", h.isEmergencyAvailable() ? "#00796b" : "#d32f2f"));
        infoBox.getChildren().add(createInfoRow("📞 Phone:", h.getPhone(), "#170b23"));

        Label specLabel = new Label("🏥 Specialties:");
        specLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        specLabel.setStyle("-fx-text-fill: #613045;");

        FlowPane specialtiesBox = new FlowPane(8, 8);
        if(h.getSpecialties() != null) {
            for (String spec : h.getSpecialties()) {
                Label pill = new Label(spec.trim());
                pill.setFont(Font.font("Arial", FontWeight.BOLD, 11));
                pill.setPadding(new Insets(5, 12, 5, 12));
                pill.setStyle("-fx-background-color: #fce4ec; -fx-text-fill: #b7135b; -fx-background-radius: 15;");
                specialtiesBox.getChildren().add(pill);
            }
        }
        infoBox.getChildren().addAll(specLabel, specialtiesBox);

        HBox btnRow = new HBox();
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button okBtn = new Button("Close");
        okBtn.setStyle("-fx-background-color: #b7135b; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 30 10 30; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 13px;");
        okBtn.setOnAction(e -> removeOverlay(overlay));

        btnRow.getChildren().add(okBtn);

        formBox.getChildren().addAll(headerRow, hospitalNameCard, infoBox, btnRow);
        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);

        addOverlay(overlay);
    }

    private HBox createInfoRow(String label, String value, String valueColor) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label lbl = new Label(label);
        lbl.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        lbl.setStyle("-fx-text-fill: #613045;");
        lbl.setPrefWidth(140);

        Label val = new Label(value);
        val.setFont(Font.font("Arial", FontWeight.BOLD, 13.5));
        val.setStyle("-fx-text-fill: " + valueColor + ";");

        row.getChildren().addAll(lbl, val);
        return row;
    }

    private void openAddHospitalDialog() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(12);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(420);
        formBox.setMaxHeight(680);
        formBox.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);");

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Add Partner Hospital");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label subtitle = new Label("Enter hospital details below");
        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setStyle("-fx-text-fill: #855065;");

        String fieldStyle = "-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-border-color: #f3c2cd; -fx-border-radius: 10; -fx-border-width: 1; -fx-padding: 10 15 10 15; -fx-font-size: 13.5px;";

        Label nameLbl = createFieldLabel("Hospital Name:");
        TextField nameInput = new TextField();
        nameInput.setPromptText("e.g. Apollo Hospital");
        nameInput.setStyle(fieldStyle);

        Label cityLbl = createFieldLabel("City:");
        TextField cityInput = new TextField();
        cityInput.setPromptText("e.g. Mumbai");
        cityInput.setStyle(fieldStyle);

        Label bedsLbl = createFieldLabel("Total Beds:");
        TextField bedsInput = new TextField();
        bedsInput.setPromptText("e.g. 150");
        bedsInput.setStyle(fieldStyle);

        Label phoneLbl = createFieldLabel("Phone Number:");
        TextField phoneInput = new TextField();
        phoneInput.setPromptText("+91 XXXXX XXXXX");
        phoneInput.setStyle(fieldStyle);

        Label specialtiesLbl = createFieldLabel("Specialties:");
        TextField specialtiesInput = new TextField();
        specialtiesInput.setPromptText("Cardiology, Oncology (comma separated)");
        specialtiesInput.setStyle(fieldStyle);

        CheckBox emergencyInput = new CheckBox("Emergency Available");
        emergencyInput.setSelected(true);
        emergencyInput.setStyle("-fx-text-fill: #613045; -fx-font-size: 13px; -fx-font-weight: bold;");

        Label statusLbl = createFieldLabel("Status:");
        ComboBox<String> statusInput = new ComboBox<>();
        statusInput.getItems().addAll("Active", "Pending", "Inactive");
        statusInput.setValue("Active");
        statusInput.setMaxWidth(Double.MAX_VALUE);
        statusInput.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-font-size: 13.5px;");

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #613045; -fx-border-color: #f3c2cd; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 13px;");
        cancelBtn.setOnAction(e -> removeOverlay(overlay));

        Button saveBtn = new Button("Add Hospital");
        saveBtn.setStyle("-fx-background-color: #b7135b; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 10 25 10 25; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 13px;");
        
        // ✅ 3. Firebase Data Save
        saveBtn.setOnAction(e -> {
            try {
                List<String> specs = specialtiesInput.getText().trim().isEmpty()
                        ? Arrays.asList("General")
                        : Arrays.asList(specialtiesInput.getText().trim().split("\\s*,\\s*"));

                HospitalNetworkModel newHosp = new HospitalNetworkModel(
                    nameInput.getText().trim().isEmpty() ? "New Hospital" : nameInput.getText().trim(),
                    cityInput.getText().trim().isEmpty() ? "Unknown" : cityInput.getText().trim(),
                    Integer.parseInt(bedsInput.getText().trim().isEmpty() ? "50" : bedsInput.getText().trim()),
                    emergencyInput.isSelected(),
                    statusInput.getValue(),
                    specs,
                    phoneInput.getText().trim().isEmpty() ? "+91 00000 00000" : phoneInput.getText().trim()
                );
                
                networkDao.addPartnerHospital(currentHospitalEmail, newHosp, () -> {
                    Platform.runLater(() -> removeOverlay(overlay));
                });

            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Please enter valid data").showAndWait();
            }
        });

        btnRow.getChildren().addAll(cancelBtn, saveBtn);

        formBox.getChildren().addAll(headerRow, new Label("Enter hospital details below"),
                nameLbl, nameInput, cityLbl, cityInput, bedsLbl, bedsInput, phoneLbl, phoneInput,
                specialtiesLbl, specialtiesInput, emergencyInput, statusLbl, statusInput, btnRow);

        ScrollPane scrollPane = new ScrollPane(formBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setMaxWidth(440);
        scrollPane.setMaxHeight(680);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        StackPane.setAlignment(scrollPane, Pos.CENTER);
        overlay.getChildren().add(scrollPane);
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
        formBox.setStyle("-fx-background-color: #ffffff;-fx-background-radius: 20;-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);");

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
        contentCard.setStyle("-fx-background-color: #fdf5f7;-fx-background-radius: 15;-fx-border-color: #f3c2cd;-fx-border-radius: 15;-fx-border-width: 1;");
        Label contentLbl = new Label("You will be redirected to the login page. Any unsaved changes will be lost.");
        contentLbl.setFont(Font.font("Arial", 13.5));
        contentLbl.setStyle("-fx-text-fill: #170b23;");
        contentLbl.setWrapText(true);
        contentCard.getChildren().add(contentLbl);

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #ffffff;-fx-text-fill: #613045;-fx-border-color: #f3c2cd;-fx-border-radius: 20;-fx-background-radius: 20;-fx-padding: 10 25 10 25;-fx-cursor: hand;-fx-font-weight: bold;-fx-font-size: 13px;");
        cancelBtn.setOnAction(e -> removeOverlay(overlay));

        Button confirmBtn = new Button("↪  Logout");
        confirmBtn.setStyle("-fx-background-color: #d32f2f;-fx-text-fill: white;-fx-background-radius: 20;-fx-padding: 10 25 10 25;-fx-cursor: hand;-fx-font-weight: bold;-fx-font-size: 13px;");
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

    private Label createFieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-text-fill: #613045; -fx-font-weight: bold; -fx-font-size: 12.5px;");
        return lbl;
    }
}
