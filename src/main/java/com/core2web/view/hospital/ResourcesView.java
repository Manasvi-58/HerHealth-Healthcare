package com.core2web.view.hospital;

import javafx.application.Platform;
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
import com.core2web.model.hospital.HospitalResourceMonitoringModel;
import com.core2web.dao.hospitaldao.HospitalResourceMonitoringDao;
import com.core2web.view.hospital.TopBarOverlays;

public class ResourcesView {

    private Runnable backToDashboardCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    // Firebase DAO & State
    private HospitalResourceMonitoringDao resourceDao = new HospitalResourceMonitoringDao();
    private String currentHospitalEmail;
    private List<HospitalResourceMonitoringModel> resourceList = new ArrayList<>();

    private GridPane resourceGrid;

    public Scene getResourcesScene(Runnable callBackAction) {
        this.backToDashboardCallback = callBackAction;
        currentHospitalEmail = UserSession.getLoggedInEmail();

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        // ✅ Common Sidebar Navigation
        sidebarContainer = HospitalSidebar.build(
            HospitalSidebar.ActivePage.RESOURCES,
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

        // ✅ Start Fetching Real-time Data
        startFetchingData();

        return new Scene(mainRoot, ScreenSize.getWidth(), ScreenSize.getHeight());
    }

    private void startFetchingData() {
        if (currentHospitalEmail == null || currentHospitalEmail.isEmpty()) {
            System.err.println("No hospital email found in session!");
            return;
        }

        resourceDao.listenToResources(currentHospitalEmail, fetchedResources -> {
            Platform.runLater(() -> {
                this.resourceList = fetchedResources;
                renderResourceGrid();
            });
        });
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
                createResourceGrid());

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
        Label title = new Label("Resource Monitoring");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Equipment availability and maintenance tracking");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = new Button("+ Add Resource");
        addBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        addBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-padding: 10 22 10 22;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """);
        addBtn.setOnAction(e -> openAddResourceDialog());

        header.getChildren().addAll(titleBox, spacer, addBtn);
        return header;
    }

    private GridPane createResourceGrid() {
        resourceGrid = new GridPane();
        resourceGrid.setHgap(18);
        resourceGrid.setVgap(18);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        resourceGrid.getColumnConstraints().addAll(c1, c2);

        renderResourceGrid();
        return resourceGrid;
    }

    private void renderResourceGrid() {
        if (resourceGrid == null) return;
        resourceGrid.getChildren().clear();

        if (resourceList.isEmpty()) {
            Label emptyLbl = new Label("No resources added yet. Click '+ Add Resource' to add.");
            emptyLbl.setPadding(new Insets(30));
            emptyLbl.setStyle("-fx-text-fill: #855065;");
            resourceGrid.add(emptyLbl, 0, 0);
            return;
        }

        for (int i = 0; i < resourceList.size(); i++) {
            HospitalResourceMonitoringModel data = resourceList.get(i);
            VBox card = createResourceCard(data);

            int col = i % 2;
            int row = i / 2;
            resourceGrid.add(card, col, row);
        }
    }

    private VBox createResourceCard(HospitalResourceMonitoringModel r) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(18));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                    -fx-cursor: hand;
                """);

        card.setOnMouseEntered(e -> card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #b7135b;
                    -fx-border-radius: 18;
                    -fx-border-width: 1.5;
                    -fx-cursor: hand;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.10), 12, 0, 0, 4);
                """));

        card.setOnMouseExited(e -> card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """));

        card.setOnMouseClicked(e -> showResourceDetailsDialog(r));

        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label iconCircle = new Label(r.getIcon() != null && !r.getIcon().isEmpty() ? r.getIcon() : "⚙");
        iconCircle.setAlignment(Pos.CENTER);
        iconCircle.setPrefSize(40, 40);
        iconCircle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        iconCircle.setStyle("-fx-background-color: #fce4ec; -fx-text-fill: #b7135b; -fx-background-radius: 50%;");

        VBox nameBox = new VBox(2);
        Label nameLabel = new Label(r.getName());
        nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Label totalLabel = new Label("Total: " + r.getTotal());
        totalLabel.setFont(Font.font("Arial", 13));
        totalLabel.setStyle("-fx-text-fill: #855065;");

        nameBox.getChildren().addAll(nameLabel, totalLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(r.getMaintenance() > 0 ? "Maintenance needed" : "Operational");
        statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        statusBadge.setPadding(new Insets(5, 15, 5, 15));

        if (r.getMaintenance() > 0) {
            statusBadge.setStyle("-fx-background-color: #fff3e0; -fx-text-fill: #e65100; -fx-background-radius: 15;");
        } else {
            statusBadge.setStyle("-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15;");
        }

        topRow.getChildren().addAll(iconCircle, nameBox, spacer, statusBadge);

        HBox progressBar = createSegmentedProgressBar(r);

        HBox legendRow = new HBox(18);
        legendRow.setAlignment(Pos.CENTER_LEFT);

        legendRow.getChildren().add(createLegendItem("#b7135b", r.getInUse() + " In Use"));
        legendRow.getChildren().add(createLegendItem("#00796b", r.getAvailable() + " Available"));

        if (r.getMaintenance() > 0) {
            legendRow.getChildren().add(createLegendItem("#e65100", r.getMaintenance() + " Maintenance"));
        }

        card.getChildren().addAll(topRow, progressBar, legendRow);
        return card;
    }

    private HBox createSegmentedProgressBar(HospitalResourceMonitoringModel r) {
        HBox bar = new HBox();
        bar.setPrefHeight(8);
        bar.setMaxHeight(8);
        bar.setStyle("-fx-background-color: #f0f0f0; -fx-background-radius: 5;");

        double total = r.getTotal() == 0 ? 1 : r.getTotal();
        double inUsePct = r.getInUse() / total;
        double availablePct = r.getAvailable() / total;
        double maintPct = r.getMaintenance() / total;

        if (inUsePct > 0) {
            Region inUseSeg = new Region();
            inUseSeg.setStyle("-fx-background-color: #b7135b; -fx-background-radius: 5 0 0 5;");
            HBox.setHgrow(inUseSeg, Priority.ALWAYS);
            inUseSeg.setMaxWidth(Double.MAX_VALUE);
            inUseSeg.setPrefHeight(8);
            inUseSeg.setMinWidth(0);
            inUseSeg.prefWidthProperty().bind(bar.widthProperty().multiply(inUsePct));
            bar.getChildren().add(inUseSeg);
        }

        if (availablePct > 0) {
            Region availSeg = new Region();
            String radius = (maintPct > 0) ? "0" : "0 5 5 0";
            availSeg.setStyle("-fx-background-color: #00796b; -fx-background-radius: " + radius + ";");
            availSeg.setPrefHeight(8);
            availSeg.setMinWidth(0);
            availSeg.prefWidthProperty().bind(bar.widthProperty().multiply(availablePct));
            bar.getChildren().add(availSeg);
        }

        if (maintPct > 0) {
            Region maintSeg = new Region();
            maintSeg.setStyle("-fx-background-color: #e65100; -fx-background-radius: 0 5 5 0;");
            maintSeg.setPrefHeight(8);
            maintSeg.setMinWidth(0);
            maintSeg.prefWidthProperty().bind(bar.widthProperty().multiply(maintPct));
            bar.getChildren().add(maintSeg);
        }

        return bar;
    }

    private HBox createLegendItem(String color, String text) {
        HBox item = new HBox(6);
        item.setAlignment(Pos.CENTER_LEFT);

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 11px;");

        Label textLabel = new Label(text);
        textLabel.setFont(Font.font("Arial", 12.5));
        textLabel.setStyle("-fx-text-fill: #170b23;");

        item.getChildren().addAll(dot, textLabel);
        return item;
    }

    private void showResourceDetailsDialog(HospitalResourceMonitoringModel r) {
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

        Label title = new Label((r.getIcon() != null ? r.getIcon() : "⚙") + "  " + r.getName());
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        VBox totalCard = new VBox(4);
        totalCard.setPadding(new Insets(15));
        totalCard.setAlignment(Pos.CENTER_LEFT);
        totalCard.setStyle("""
                    -fx-background-color: #fdf5f7;
                    -fx-background-radius: 12;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 12;
                    -fx-border-width: 1;
                """);

        Label totalLbl = new Label("Total Units: " + r.getTotal());
        totalLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        totalLbl.setStyle("-fx-text-fill: #170b23;");

        totalCard.getChildren().add(totalLbl);

        Separator sep = new Separator();

        VBox statsBox = new VBox(12);
        HBox inUseRow = createStatRow("● In Use", r.getInUse(), "#b7135b");
        HBox availRow = createStatRow("● Available", r.getAvailable(), "#00796b");
        HBox maintRow = createStatRow("● Maintenance", r.getMaintenance(), "#e65100");

        statsBox.getChildren().addAll(inUseRow, availRow, maintRow);

        VBox statusCard = new VBox(4);
        statusCard.setPadding(new Insets(12));
        statusCard.setAlignment(Pos.CENTER_LEFT);
        statusCard.setStyle(r.getMaintenance() > 0
                ? "-fx-background-color: #fff3e0; -fx-background-radius: 12; -fx-border-color: #ffcc80; -fx-border-radius: 12; -fx-border-width: 1;"
                : "-fx-background-color: #e0f2f1; -fx-background-radius: 12; -fx-border-color: #80cbc4; -fx-border-radius: 12; -fx-border-width: 1;");

        Label statusLbl = new Label("Status: " + (r.getMaintenance() > 0 ? "⚠ Maintenance Required" : "✓ Operational"));
        statusLbl.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        statusLbl.setStyle("-fx-text-fill: " + (r.getMaintenance() > 0 ? "#e65100" : "#00796b") + ";");

        statusCard.getChildren().add(statusLbl);

        Button closeButton = new Button("Close");
        closeButton.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-font-weight: bold;
                    -fx-background-radius: 20;
                    -fx-padding: 10 30 10 30;
                    -fx-cursor: hand;
                    -fx-font-size: 13px;
                """);
        closeButton.setOnAction(e -> removeOverlay(overlay));

        HBox btnBox = new HBox(closeButton);
        btnBox.setAlignment(Pos.CENTER_RIGHT);
        btnBox.setPadding(new Insets(10, 0, 0, 0));

        formBox.getChildren().addAll(headerRow, totalCard, sep, statsBox, statusCard, btnBox);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);

        addOverlay(overlay);
    }

    private HBox createStatRow(String label, int count, String color) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);

        Label textLbl = new Label(label);
        textLbl.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        textLbl.setStyle("-fx-text-fill: " + color + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label countLbl = new Label(String.valueOf(count));
        countLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        countLbl.setStyle("-fx-text-fill: " + color + ";");

        row.getChildren().addAll(textLbl, spacer, countLbl);
        return row;
    }

    private void openAddResourceDialog() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(12);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(420);
        formBox.setMaxHeight(650);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Add Resource");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label subtitle = new Label("Fill in resource details below");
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

        Label nameLbl = createFieldLabel("Resource Name:");
        TextField nameInput = new TextField();
        nameInput.setPromptText("e.g. X-Ray Machines");
        nameInput.setStyle(fieldStyle);

        Label iconLbl = createFieldLabel("Icon Symbol:");
        TextField iconInput = new TextField("🩺");
        iconInput.setPromptText("e.g. 🩺");
        iconInput.setStyle(fieldStyle);

        Label totalLbl = createFieldLabel("Total Units:");
        TextField totalInput = new TextField();
        totalInput.setPromptText("e.g. 10");
        totalInput.setStyle(fieldStyle);

        Label inUseLbl = createFieldLabel("In Use:");
        TextField inUseInput = new TextField("0");
        inUseInput.setPromptText("0");
        inUseInput.setStyle(fieldStyle);

        Label availableLbl = createFieldLabel("Available:");
        TextField availableInput = new TextField();
        availableInput.setPromptText("Auto-calculated");
        availableInput.setStyle(fieldStyle);

        Label maintenanceLbl = createFieldLabel("Maintenance:");
        TextField maintenanceInput = new TextField("0");
        maintenanceInput.setPromptText("0");
        maintenanceInput.setStyle(fieldStyle);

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

        Button saveBtn = new Button("Add Resource");
        saveBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                    -fx-font-size: 13px;
                """);
        
        // ✅ 3. Firebase Data Save
        saveBtn.setOnAction(e -> {
            try {
                int total = Integer.parseInt(totalInput.getText().trim());
                int inUse = Integer.parseInt(inUseInput.getText().trim());
                int avail = availableInput.getText().trim().isEmpty() ? (total - inUse)
                        : Integer.parseInt(availableInput.getText().trim());
                int maint = Integer.parseInt(maintenanceInput.getText().trim());

                HospitalResourceMonitoringModel newResource = new HospitalResourceMonitoringModel(
                        nameInput.getText().trim().isEmpty() ? "New Resource" : nameInput.getText().trim(),
                        iconInput.getText().trim().isEmpty() ? "⚙" : iconInput.getText().trim(),
                        total, inUse, avail, maint
                );

                resourceDao.addOrUpdateResource(currentHospitalEmail, newResource, () -> {
                    Platform.runLater(() -> removeOverlay(overlay));
                });
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Please enter valid numbers").showAndWait();
            }
        });

        btnRow.getChildren().addAll(cancelBtn, saveBtn);

        formBox.getChildren().addAll(
                headerRow, subtitle,
                nameLbl, nameInput,
                iconLbl, iconInput,
                totalLbl, totalInput,
                inUseLbl, inUseInput,
                availableLbl, availableInput,
                maintenanceLbl, maintenanceInput,
                btnRow);

        ScrollPane scrollPane = new ScrollPane(formBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setMaxWidth(440);
        scrollPane.setMaxHeight(650);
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
}
