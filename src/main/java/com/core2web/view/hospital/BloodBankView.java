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
import java.util.stream.Collectors;

import com.core2web.view.ScreenSize;
import com.core2web.model.user.UserSession;
import com.core2web.view.hospital.TopBarOverlays;

public class BloodBankView {

    private Runnable backToDashboardCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    private VBox alertBanner;
    private GridPane bloodGrid;
    private VBox requestsContainer;

    private List<BloodGroupData> bloodGroups = new ArrayList<>();
    private List<BloodRequestData> requestList = new ArrayList<>();

    private static final int LOW_STOCK_THRESHOLD = 5;

    public BloodBankView() {
        initSampleData();
    }

    private void initSampleData() {
        bloodGroups.add(new BloodGroupData("A+", 18, 5, 2));
        bloodGroups.add(new BloodGroupData("A-", 4, 1, 0));
        bloodGroups.add(new BloodGroupData("B+", 12, 3, 1));
        bloodGroups.add(new BloodGroupData("B-", 2, 0, 1));
        bloodGroups.add(new BloodGroupData("AB+", 8, 2, 0));
        bloodGroups.add(new BloodGroupData("AB-", 3, 1, 0));
        bloodGroups.add(new BloodGroupData("O+", 24, 7, 3));
        bloodGroups.add(new BloodGroupData("O-", 2, 0, 1));

        requestList.add(new BloodRequestData("Sunita Rao", "O+", 2, "Emergency surgery", "Dr. Preethi S.", "Approved"));
        requestList.add(new BloodRequestData("Kavitha Nair", "B+", 1, "Anemia treatment", "Dr. Ananya R.", "Pending"));
    }

    public Scene getBloodBankScene(Runnable callBackAction) {
        this.backToDashboardCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        // ✅ 1. Common Sidebar Navigation
        sidebarContainer = HospitalSidebar.build(
            HospitalSidebar.ActivePage.BLOOD_BANK,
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
        bellContainer.setOnMouseClicked(e -> showNotificationsOverlay());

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
        VBox contentBox = new VBox(20);
        contentBox.setPadding(new Insets(25, 30, 35, 30));
        contentBox.setStyle("-fx-background-color: transparent;");

        contentBox.getChildren().addAll(
                createHeaderSection(),
                createLowStockAlert(),
                createBloodGrid(),
                createBloodRequestsCard());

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

    private VBox createHeaderSection() {
        VBox header = new VBox(4);

        Label title = new Label("Blood Bank");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Inventory management and blood request tracking");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private VBox createLowStockAlert() {
        alertBanner = new VBox();
        updateLowStockAlert();
        return alertBanner;
    }

    private void updateLowStockAlert() {
        if (alertBanner == null)
            return;
        alertBanner.getChildren().clear();

        List<String> lowGroups = bloodGroups.stream()
                .filter(g -> g.units < LOW_STOCK_THRESHOLD)
                .map(g -> g.group)
                .collect(Collectors.toList());

        if (lowGroups.isEmpty())
            return;

        HBox banner = new HBox();
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setPadding(new Insets(15, 20, 15, 20));
        banner.setStyle("""
                    -fx-background-color: #fdecee;
                    -fx-background-radius: 15;
                    -fx-border-color: #f5c2c7;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                """);

        Label alertIcon = new Label("⚠");
        alertIcon.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        alertIcon.setStyle("-fx-text-fill: #b7135b;");

        Label alertText = new Label("  Low stock alert: " + String.join(", ", lowGroups)
                + " have fewer than 5 units each. Initiate donor outreach.");
        alertText.setFont(Font.font("Arial", 13.5));
        alertText.setStyle("-fx-text-fill: #6a1a2a;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button alertBtn = new Button("Alert Donors");
        alertBtn.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
        alertBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 20;
                    -fx-padding: 8 20 8 20;
                    -fx-cursor: hand;
                """);
        alertBtn.setOnAction(e -> showDonorOutreachOverlay(lowGroups));

        banner.getChildren().addAll(alertIcon, alertText, spacer, alertBtn);
        alertBanner.getChildren().add(banner);
    }

    private GridPane createBloodGrid() {
        bloodGrid = new GridPane();
        bloodGrid.setHgap(16);
        bloodGrid.setVgap(16);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(25);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(25);
        ColumnConstraints c3 = new ColumnConstraints();
        c3.setPercentWidth(25);
        ColumnConstraints c4 = new ColumnConstraints();
        c4.setPercentWidth(25);
        bloodGrid.getColumnConstraints().addAll(c1, c2, c3, c4);

        renderBloodGrid();
        return bloodGrid;
    }

    private void renderBloodGrid() {
        if (bloodGrid == null)
            return;
        bloodGrid.getChildren().clear();

        for (int i = 0; i < bloodGroups.size(); i++) {
            BloodGroupData data = bloodGroups.get(i);
            VBox card = createBloodCard(data);

            int col = i % 4;
            int row = i / 4;
            bloodGrid.add(card, col, row);
        }
    }

    private VBox createBloodCard(BloodGroupData data) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(18));
        card.setPrefHeight(200);

        boolean isLow = data.units < LOW_STOCK_THRESHOLD;

        if (isLow) {
            card.setStyle("""
                        -fx-background-color: #fdecee;
                        -fx-background-radius: 18;
                        -fx-border-color: #f5c2c7;
                        -fx-border-radius: 18;
                        -fx-border-width: 1.5;
                        -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.06), 10, 0, 0, 3);
                    """);
        } else {
            card.setStyle("""
                        -fx-background-color: #ffffff;
                        -fx-background-radius: 18;
                        -fx-border-color: #f3c2cd;
                        -fx-border-radius: 18;
                        -fx-border-width: 1;
                        -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 8, 0, 0, 3);
                    """);
        }

        Label groupLabel = new Label(data.group);
        groupLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        groupLabel.setStyle("-fx-text-fill: #b7135b;");

        Label unitsLabel = new Label(String.valueOf(data.units));
        unitsLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 32));
        unitsLabel.setStyle("-fx-text-fill: #170b23;");

        Label unitsSubText = new Label("units available");
        unitsSubText.setFont(Font.font("Arial", 13));
        unitsSubText.setStyle("-fx-text-fill: #855065;");

        HBox infoRow = new HBox(15);
        infoRow.setAlignment(Pos.CENTER_LEFT);
        infoRow.setPadding(new Insets(2, 0, 2, 0));

        Label donatedLabel = new Label("+" + data.donated + " donated");
        donatedLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12.5));
        donatedLabel.setStyle("-fx-text-fill: #00796b;");
        infoRow.getChildren().add(donatedLabel);

        if (data.expiring > 0) {
            Label expiringLabel = new Label("⚠ " + data.expiring + " expiring");
            expiringLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12.5));
            expiringLabel.setStyle("-fx-text-fill: #d32f2f;");
            infoRow.getChildren().add(expiringLabel);
        }

        HBox btnRow = new HBox(8);
        btnRow.setPadding(new Insets(6, 0, 0, 0));

        Button addBtn = new Button("Add");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(addBtn, Priority.ALWAYS);
        addBtn.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
        addBtn.setStyle("""
                    -fx-background-color: #fce4ec;
                    -fx-text-fill: #b7135b;
                    -fx-background-radius: 15;
                    -fx-padding: 7 0 7 0;
                    -fx-cursor: hand;
                """);
        addBtn.setOnAction(e -> {
            data.units++;
            data.donated++;
            updateLowStockAlert();
            renderBloodGrid();
        });

        Button useBtn = new Button("Use");
        useBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(useBtn, Priority.ALWAYS);
        useBtn.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
        useBtn.setStyle("""
                    -fx-background-color: #f0f0f0;
                    -fx-text-fill: #613045;
                    -fx-background-radius: 15;
                    -fx-padding: 7 0 7 0;
                    -fx-cursor: hand;
                """);
        useBtn.setOnAction(e -> {
            if (data.units > 0) {
                data.units--;
                updateLowStockAlert();
                renderBloodGrid();
            }
        });

        btnRow.getChildren().addAll(addBtn, useBtn);

        card.getChildren().addAll(groupLabel, unitsLabel, unitsSubText, infoRow, btnRow);
        return card;
    }

    private VBox createBloodRequestsCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(22, 24, 22, 24));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        Label title = new Label("Blood Requests");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #170b23;");

        requestsContainer = new VBox(12);
        renderRequests();

        card.getChildren().addAll(title, requestsContainer);
        return card;
    }

    private void renderRequests() {
        if (requestsContainer == null)
            return;
        requestsContainer.getChildren().clear();

        for (BloodRequestData req : requestList) {
            HBox row = new HBox();
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(14, 18, 14, 18));
            row.setStyle("""
                        -fx-background-color: #fafafa;
                        -fx-background-radius: 14;
                    """);

            VBox infoBox = new VBox(3);
            HBox headerRow = new HBox(6);
            headerRow.setAlignment(Pos.CENTER_LEFT);

            Label nameLabel = new Label(req.patientName);
            nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
            nameLabel.setStyle("-fx-text-fill: #170b23;");

            Label detailsLabel = new Label(" · " + req.bloodGroup + " · " + req.units + " unit(s)");
            detailsLabel.setFont(Font.font("Arial", 13.5));
            detailsLabel.setStyle("-fx-text-fill: #613045;");

            headerRow.getChildren().addAll(nameLabel, detailsLabel);

            Label subInfo = new Label(req.purpose + " · " + req.doctor);
            subInfo.setFont(Font.font("Arial", 13));
            subInfo.setStyle("-fx-text-fill: #855065;");

            infoBox.getChildren().addAll(headerRow, subInfo);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox actionsBox = new HBox(10);
            actionsBox.setAlignment(Pos.CENTER_RIGHT);

            Label statusBadge = new Label(req.status);
            statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            statusBadge.setPadding(new Insets(5, 15, 5, 15));

            if (req.status.equalsIgnoreCase("Approved")) {
                statusBadge.setStyle("-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15;");
                actionsBox.getChildren().add(statusBadge);
            } else {
                statusBadge.setStyle("-fx-background-color: #fff3e0; -fx-text-fill: #e65100; -fx-background-radius: 15;");

                Button approveBtn = new Button("Approve");
                approveBtn.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
                approveBtn.setStyle("""
                            -fx-background-color: #00796b;
                            -fx-text-fill: #ffffff;
                            -fx-background-radius: 15;
                            -fx-padding: 6 16 6 16;
                            -fx-cursor: hand;
                        """);
                approveBtn.setOnAction(e -> {
                    req.status = "Approved";

                    for (BloodGroupData bg : bloodGroups) {
                        if (bg.group.equalsIgnoreCase(req.bloodGroup) && bg.units >= req.units) {
                            bg.units -= req.units;
                            break;
                        }
                    }
                    updateLowStockAlert();
                    renderBloodGrid();
                    renderRequests();
                });

                actionsBox.getChildren().addAll(statusBadge, approveBtn);
            }

            row.getChildren().addAll(infoBox, spacer, actionsBox);
            requestsContainer.getChildren().add(row);
        }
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

        Label headingLbl = new Label("Are you sure you want to Logout?");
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

    private void showDonorOutreachOverlay(List<String> lowGroups) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(430);
        formBox.setMaxHeight(400);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Donor Outreach");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        HBox iconRow = new HBox(12);
        iconRow.setAlignment(Pos.CENTER_LEFT);

        Label iconLbl = new Label("🩸");
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(50, 50);
        iconLbl.setFont(Font.font("Arial", 22));
        iconLbl.setStyle("-fx-background-color: #fce4ec; -fx-background-radius: 50%;");

        Label headingLbl = new Label("Alert Sent Successfully!");
        headingLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        headingLbl.setStyle("-fx-text-fill: #170b23;");
        headingLbl.setWrapText(true);

        iconRow.getChildren().addAll(iconLbl, headingLbl);

        VBox contentCard = new VBox(8);
        contentCard.setPadding(new Insets(18));
        contentCard.setStyle("""
                    -fx-background-color: #fdf5f7;
                    -fx-background-radius: 15;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                """);

        Label contentLbl = new Label("Notification sent to all registered donors of blood groups:");
        contentLbl.setFont(Font.font("Arial", 13.5));
        contentLbl.setStyle("-fx-text-fill: #170b23;");
        contentLbl.setWrapText(true);

        Label groupsLbl = new Label("🩸  " + String.join(", ", lowGroups));
        groupsLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        groupsLbl.setStyle("-fx-text-fill: #b7135b;");

        Label subLbl = new Label("Donors will be notified via SMS and email to visit the hospital for donation.");
        subLbl.setFont(Font.font("Arial", 12.5));
        subLbl.setStyle("-fx-text-fill: #855065;");
        subLbl.setWrapText(true);

        contentCard.getChildren().addAll(contentLbl, groupsLbl, subLbl);

        HBox btnRow = new HBox();
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button okBtn = new Button("OK");
        okBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 35 10 35;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                    -fx-font-size: 13px;
                """);
        okBtn.setOnAction(e -> removeOverlay(overlay));

        btnRow.getChildren().add(okBtn);

        formBox.getChildren().addAll(headerRow, iconRow, contentCard, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private void showNotificationsOverlay() {
        TopBarOverlays overlays = new TopBarOverlays(mainRoot);
        overlays.showNotificationsOverlay();
    }

    private static class BloodGroupData {
        String group;
        int units;
        int donated;
        int expiring;

        public BloodGroupData(String group, int units, int donated, int expiring) {
            this.group = group;
            this.units = units;
            this.donated = donated;
            this.expiring = expiring;
        }
    }

    private static class BloodRequestData {
        String patientName;
        String bloodGroup;
        int units;
        String purpose;
        String doctor;
        String status;

        public BloodRequestData(String patientName, String bloodGroup, int units, String purpose, String doctor,
                String status) {
            this.patientName = patientName;
            this.bloodGroup = bloodGroup;
            this.units = units;
            this.purpose = purpose;
            this.doctor = doctor;
            this.status = status;
        }
    }
}
