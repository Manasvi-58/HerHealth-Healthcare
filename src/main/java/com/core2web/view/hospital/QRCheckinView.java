/*package com.core2web.view.hospital;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.core2web.view.ScreenSize;

public class QRCheckinView {

    private Runnable backToDashboardCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    private VBox checkinsContainer;
    private Label todayCountBadge;
    private TextField patientIdField;

    private List<CheckinData> checkinsList = new ArrayList<>();
    private int todayCount = 34;

    public QRCheckinView() {
        initSampleData();
    }

    private void initSampleData() {
        checkinsList.add(new CheckinData("Priya Sharma", "HH100245", "Q-034", "09:14 AM", "Checked In"));
        checkinsList.add(new CheckinData("Kavitha Nair", "HH100312", "Q-033", "09:02 AM", "With Doctor"));
        checkinsList.add(new CheckinData("Meena Patel", "HH100489", "Q-032", "08:47 AM", "Completed"));
        checkinsList.add(new CheckinData("Divya Menon", "HH100521", "Q-031", "08:35 AM", "Completed"));
        checkinsList.add(new CheckinData("Roshni Agarwal", "HH100612", "Q-030", "08:20 AM", "Completed"));
    }

    public Scene getQRCheckinScene(Runnable callBackAction) {
        this.backToDashboardCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        sidebarContainer = createSidebar();
        mainRoot.setLeft(sidebarContainer);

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

    private VBox createSidebar() {
        VBox sidebar = new VBox();
        sidebar.setPrefWidth(280);
        sidebar.setMinWidth(280);
        sidebar.setStyle("""
                    -fx-background-color: #3C2A2E;
                    -fx-border-color: #2a1520;
                    -fx-border-width: 0 1 0 0;
                """);

        VBox logoSection = new VBox(8);
        logoSection.setAlignment(Pos.CENTER_LEFT);
        logoSection.setPadding(new Insets(20, 15, 20, 15));
        logoSection
                .setStyle("-fx-border-color: transparent transparent #5c3040 transparent; -fx-border-width: 0 0 1 0;");

        HBox logoRow = new HBox(12);
        logoRow.setAlignment(Pos.CENTER_LEFT);

        try {
            InputStream logoStream = getClass().getResourceAsStream("/assets/images/logo.png");
            if (logoStream != null) {
                Image logoImage = new Image(logoStream);
                ImageView logoView = new ImageView(logoImage);
                logoView.setFitWidth(55);
                logoView.setFitHeight(55);
                logoView.setPreserveRatio(true);
                logoView.setSmooth(true);
                logoRow.getChildren().add(logoView);
            } else {
                Label fallbackIcon = new Label("♡");
                fallbackIcon.setAlignment(Pos.CENTER);
                fallbackIcon.setPrefSize(55, 55);
                fallbackIcon.setFont(Font.font("Arial", FontWeight.BOLD, 28));
                fallbackIcon
                        .setStyle("-fx-background-color: #f8dbe3; -fx-text-fill: #7a1a2f; -fx-background-radius: 50%;");
                logoRow.getChildren().add(fallbackIcon);
            }
        } catch (Exception e) {
            Label fallbackIcon = new Label("♡");
            fallbackIcon.setAlignment(Pos.CENTER);
            fallbackIcon.setPrefSize(55, 55);
            fallbackIcon.setFont(Font.font("Arial", FontWeight.BOLD, 28));
            fallbackIcon.setStyle("-fx-background-color: #f8dbe3; -fx-text-fill: #7a1a2f; -fx-background-radius: 50%;");
            logoRow.getChildren().add(fallbackIcon);
        }

        VBox textBox = new VBox(4);
        textBox.setAlignment(Pos.CENTER_LEFT);

        Label brandName = new Label("HerHealth");
        brandName.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        brandName.setStyle("-fx-text-fill: #ffffff;");

        Label taglineText = new Label("Women for Wellness");
        taglineText.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        taglineText.setStyle("-fx-text-fill: #d4a5b3;");

        textBox.getChildren().addAll(brandName, taglineText);
        logoRow.getChildren().add(textBox);

        logoSection.getChildren().add(logoRow);
        VBox menuBox = new VBox(4);
        menuBox.setPadding(new Insets(12, 10, 12, 10));

        Button dashboardBtn = createNavButton("⌂", "Dashboard", false);
        dashboardBtn.setOnAction(e -> {
            if (backToDashboardCallback != null)
                backToDashboardCallback.run();
        });

        Button profileBtn = createNavButton("🏥", "Hospital Profile", false);
        profileBtn.setOnAction(e -> {
            HospitalProfileView profilePage = new HospitalProfileView();
            DashboardView.mainStage.setScene(profilePage.getHospitalProfileScene(backToDashboardCallback));
        });

        Button bedBtn = createNavButton("▱", "Bed Management", false);
        bedBtn.setOnAction(e -> {
            BedManagementView bedPage = new BedManagementView();
            DashboardView.mainStage.setScene(bedPage.getBedManagementScene(backToDashboardCallback));
        });

        Button ambulanceBtn = createNavButton("♧", "Ambulance", false);
        ambulanceBtn.setOnAction(e -> {
            AmbulanceView ambulancePage = new AmbulanceView();
            DashboardView.mainStage.setScene(ambulancePage.getAmbulanceScene(backToDashboardCallback));
        });

        Button bloodBtn = createNavButton("♨", "Blood Bank", false);
        bloodBtn.setOnAction(e -> {
            BloodBankView bloodPage = new BloodBankView();
            DashboardView.mainStage.setScene(bloodPage.getBloodBankScene(backToDashboardCallback));
        });

        Button doctorBtn = createNavButton("♧", "Doctor Duty", false);
        doctorBtn.setOnAction(e -> {
            DoctorDutyView doctorPage = new DoctorDutyView();
            DashboardView.mainStage.setScene(doctorPage.getDoctorDutyScene(backToDashboardCallback));
        });

        Button hospitalBtn = createNavButton("▥", "Hospital Network", false);
        hospitalBtn.setOnAction(e -> {
            HospitalListView hospitalPage = new HospitalListView();
            DashboardView.mainStage.setScene(hospitalPage.getHospitalListScene(backToDashboardCallback));
        });

        Button historyBtn = createNavButton("▤", "Patient History", false);
        historyBtn.setOnAction(e -> {
            PatientHistoryView historyPage = new PatientHistoryView();
            DashboardView.mainStage.setScene(historyPage.getPatientHistoryScene(backToDashboardCallback));
        });

        Button resourcesBtn = createNavButton("◇", "Resources", false);
        resourcesBtn.setOnAction(e -> {
            ResourcesView resourcesPage = new ResourcesView();
            DashboardView.mainStage.setScene(resourcesPage.getResourcesScene(backToDashboardCallback));
        });

        Button labBtn = createNavButton("♙", "Laboratory", false);
        labBtn.setOnAction(e -> {
            LaboratoryView labPage = new LaboratoryView();
            DashboardView.mainStage.setScene(labPage.getLaboratoryScene(backToDashboardCallback));
        });

        Button analyticsBtn = createNavButton("▥", "Women's Analytics", false);
        analyticsBtn.setOnAction(e -> {
            WomensAnalyticsView analyticsPage = new WomensAnalyticsView();
            DashboardView.mainStage.setScene(analyticsPage.getWomensAnalyticsScene(backToDashboardCallback));
        });

        Button familyBtn = createNavButton("♧", "Family Alert", false);
        familyBtn.setOnAction(e -> {
            FamilyAlertView familyPage = new FamilyAlertView();
            DashboardView.mainStage.setScene(familyPage.getFamilyAlertScene(backToDashboardCallback));
        });

        Button qrBtn = createNavButton("▦", "QR Check-in", true);

        menuBox.getChildren().addAll(
                dashboardBtn, profileBtn, bedBtn, ambulanceBtn, bloodBtn, doctorBtn,
                hospitalBtn, historyBtn, resourcesBtn, labBtn,
                analyticsBtn, familyBtn, qrBtn);

        ScrollPane sidebarScroll = new ScrollPane(menuBox);
        sidebarScroll.setFitToWidth(true);
        sidebarScroll.setStyle(
                "-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");

        sidebar.getChildren().addAll(logoSection, sidebarScroll);
        VBox.setVgrow(sidebarScroll, Priority.ALWAYS);

        return sidebar;
    }

    private Button createNavButton(String icon, String text, boolean active) {
        Button button = new Button(icon + "   " + text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(40);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
        button.setPadding(new Insets(0, 15, 0, 15));

        if (active) {
            button.setStyle(
                    "-fx-background-color: #d5a6bb; -fx-text-fill: #ffffff; -fx-background-radius: 20; -fx-cursor: hand; -fx-font-weight: bold;");
        } else {
            button.setStyle(
                    "-fx-background-color: transparent; -fx-text-fill: #e8d4dc; -fx-background-radius: 20; -fx-cursor: hand;");
            button.setOnMouseEntered(e -> button.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: #ffffff; -fx-background-radius: 20; -fx-cursor: hand;"));
            button.setOnMouseExited(e -> button.setStyle(
                    "-fx-background-color: transparent; -fx-text-fill: #e8d4dc; -fx-background-radius: 20; -fx-cursor: hand;"));
        }
        return button;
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
    menuBtn.setOnAction(e -> {
            if (mainRoot.getLeft() != null) mainRoot.setLeft(null);
            else mainRoot.setLeft(sidebarContainer);
        });

    // Welcome Section (Welcome back + Hospital Name)
    VBox welcomeBox = new VBox(2);
    Label welcomeLabel = new Label("Welcome back");
    welcomeLabel.setStyle("-fx-text-fill: #855065; -fx-font-size: 13px;");
    Label nameLabel = new Label("Apollo Women's Hospital");
    nameLabel.setStyle("-fx-text-fill: #170b23; -fx-font-size: 20px; -fx-font-weight: bold; -fx-font-family: 'Georgia', serif;");
    welcomeBox.getChildren().addAll(welcomeLabel, nameLabel);

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
/* 
    // Condition Tags: PCOS, Thyroid, Anemia
    HBox tagsBox = new HBox(8);
    tagsBox.setAlignment(Pos.CENTER);
    tagsBox.getChildren().addAll(
        createConditionTag("PCOS"),
        createConditionTag("Thyroid"),
        createConditionTag("Anemia")
    );
*/
    // Bell Notification
 /*    StackPane bellContainer = new StackPane();
    bellContainer.setStyle("-fx-cursor: hand;");
    Label bellIcon = new Label("🔔");
    bellIcon.setStyle("-fx-font-size: 18px;");
    bellContainer.getChildren().add(bellIcon);
    bellContainer.setOnMouseClicked(e -> {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Notifications");
        alert.setHeaderText("You have 3 new notifications");
        alert.setContentText("• Emergency case E-003 admitted\n• Ambulance KA-01-9234 en route\n• Blood bank: O- stock low");
        alert.showAndWait();
    });

    // Profile Circle "AH"
    StackPane profileCircle = new StackPane();
    profileCircle.setStyle("-fx-cursor: hand;");
    Circle profileBg = new Circle(20);
    profileBg.setFill(Color.web("#4A1C24"));
    Label initials = new Label("AH");
    initials.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");
    profileCircle.getChildren().addAll(profileBg, initials);
    profileCircle.setOnMouseClicked(e -> {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Hospital Profile");
        alert.setHeaderText("Apollo Women's Hospital");
        alert.setContentText("Hospital ID: HH-HOS-2024-001\nEmail: info@apollowomens.com\nLocation: Bengaluru, Karnataka\nStatus: Active ✓");
        alert.showAndWait();
    });

    header.getChildren().addAll( menuBtn,welcomeBox, spacer,bellContainer, profileCircle);
    return header;
}

// Helper method to create Condition Tags
private HBox createConditionTag(String text) {
    HBox tag = new HBox();
    tag.setAlignment(Pos.CENTER);
    tag.setPadding(new Insets(5, 14, 5, 14));
    tag.setStyle(
        "-fx-background-color: #fce4ec;" +
        "-fx-background-radius: 15;" +
        "-fx-border-color: #f3c2cd;" +
        "-fx-border-radius: 15;" +
        "-fx-border-width: 1;"
    );

    Label label = new Label(text);
    label.setFont(Font.font("Arial", FontWeight.BOLD, 12));
    label.setStyle("-fx-text-fill: #b7135b;");

    tag.getChildren().add(label);
    return tag;
}
  /*   private HBox createTopBar() {
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 25, 0, 25));
        topBar.setPrefHeight(65);
        topBar.setStyle(
                "-fx-background-color: #ffffff; -fx-border-color: transparent transparent #f0c5d1 transparent; -fx-border-width: 0 0 1 0;");

        Button menuBtn = new Button("☰");
        menuBtn.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        menuBtn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #b7135b; -fx-cursor: hand; -fx-padding: 0 10 0 0;");
        menuBtn.setOnAction(e -> {
            if (mainRoot.getLeft() != null)
                mainRoot.setLeft(null);
            else
                mainRoot.setLeft(sidebarContainer);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label notification = new Label("🔔");
        notification.setFont(Font.font("Arial", 22));
        notification.setStyle("-fx-text-fill: #613045;");

        Label dot = new Label("●");
        dot.setTextFill(Color.web("#b7135b"));
        dot.setTranslateX(-6);
        dot.setTranslateY(-9);

        StackPane notificationPane = new StackPane(notification, dot);

        Label profile = new Label("AH");
        profile.setAlignment(Pos.CENTER);
        profile.setPrefSize(38, 38);
        profile.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        profile.setStyle("-fx-background-color: #fdebd3; -fx-text-fill: #d35d22; -fx-background-radius: 50%;");

        HBox.setMargin(profile, new Insets(0, 0, 0, 15));
        topBar.getChildren().addAll(menuBtn, spacer, notificationPane, profile);

        return topBar;
    }
*/
 /*   private ScrollPane createMainContent() {
        VBox contentBox = new VBox(22);
        contentBox.setPadding(new Insets(25, 30, 35, 30));
        contentBox.setStyle("-fx-background-color: transparent;");

        contentBox.getChildren().addAll(
                createHeaderSection(),
                createStepsRow(),
                createBottomTwoColumns());

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        return scrollPane;
    }

    // Header
    private VBox createHeaderSection() {
        VBox header = new VBox(4);

        Label title = new Label("QR Code Patient Check-in");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Scan patient QR code for instant check-in");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private HBox createStepsRow() {
        HBox row = new HBox(15);

        String[][] steps = {
                { "1", "Patient shows QR", "From HerHealth app" },
                { "2", "Receptionist scans", "Webcam or scanner" },
                { "3", "Records appear", "Instant patient data" },
                { "4", "Confirm check-in", "One click confirm" },
                { "5", "Doctor notified", "Auto-assignment" }
        };

        for (String[] step : steps) {
            VBox card = createStepCard(step[0], step[1], step[2]);
            HBox.setHgrow(card, Priority.ALWAYS);
            row.getChildren().add(card);
        }

        return row;
    }

    private VBox createStepCard(String number, String title, String subtitle) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(18, 15, 18, 15));
        card.setPrefHeight(140);
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 8, 0, 0, 3);
                """);

        // Pink Numbered Circle
        Label numCircle = new Label(number);
        numCircle.setAlignment(Pos.CENTER);
        numCircle.setPrefSize(35, 35);
        numCircle.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        numCircle.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 50%;
                """);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        titleLabel.setStyle("-fx-text-fill: #170b23;");
        titleLabel.setWrapText(true);
        titleLabel.setAlignment(Pos.CENTER);

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setFont(Font.font("Arial", 12));
        subtitleLabel.setStyle("-fx-text-fill: #855065;");
        subtitleLabel.setWrapText(true);
        subtitleLabel.setAlignment(Pos.CENTER);

        card.getChildren().addAll(numCircle, titleLabel, subtitleLabel);
        return card;
    }

    private HBox createBottomTwoColumns() {
        HBox row = new HBox(20);

        VBox scannerCard = createQRScannerCard();
        VBox checkinsCard = createTodayCheckinsCard();

        HBox.setHgrow(scannerCard, Priority.ALWAYS);
        HBox.setHgrow(checkinsCard, Priority.ALWAYS);

        row.getChildren().addAll(scannerCard, checkinsCard);
        return row;
    }

    // QR Scanner Card
    private VBox createQRScannerCard() {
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

        Label title = new Label("QR Scanner");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #170b23;");

        // Camera Preview Area (Dashed Border)
        VBox previewArea = new VBox(10);
        previewArea.setAlignment(Pos.CENTER);
        previewArea.setPrefHeight(240);
        previewArea.setStyle("""
                    -fx-background-color: #fafafa;
                    -fx-background-radius: 15;
                    -fx-border-color: #d0c3ca;
                    -fx-border-style: segments(6, 6);
                    -fx-border-width: 2;
                    -fx-border-radius: 15;
                """);

        // Big QR Icon
        Label qrIcon = new Label("▦");
        qrIcon.setFont(Font.font("Arial", FontWeight.BOLD, 60));
        qrIcon.setStyle("-fx-text-fill: #d0c3ca;");

        Label previewLabel = new Label("Camera preview area");
        previewLabel.setFont(Font.font("Arial", 14));
        previewLabel.setStyle("-fx-text-fill: #855065;");

        previewArea.getChildren().addAll(qrIcon, previewLabel);

        // Activate Camera Scan Button
        Button activateBtn = new Button("▦   Activate Camera Scan");
        activateBtn.setMaxWidth(Double.MAX_VALUE);
        activateBtn.setPrefHeight(45);
        activateBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14.5));
        activateBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """);
        activateBtn.setOnAction(e -> simulateQRScan());

        // Or enter Patient ID
        Label orLabel = new Label("Or enter Patient ID manually:");
        orLabel.setFont(Font.font("Arial", 13));
        orLabel.setStyle("-fx-text-fill: #855065;");
        orLabel.setAlignment(Pos.CENTER);
        orLabel.setMaxWidth(Double.MAX_VALUE);

        // Manual ID Input Row
        HBox manualInputRow = new HBox(10);
        manualInputRow.setAlignment(Pos.CENTER_LEFT);

        patientIdField = new TextField();
        patientIdField.setPromptText("e.g. HH100245");
        patientIdField.setStyle("""
                    -fx-background-color: #fafafa;
                    -fx-background-radius: 20;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 20;
                    -fx-border-width: 1;
                    -fx-font-size: 13.5px;
                    -fx-padding: 8 15 8 15;
                    -fx-prompt-text-fill: #a87d90;
                """);
        HBox.setHgrow(patientIdField, Priority.ALWAYS);

        Button searchBtn = new Button("Search");
        searchBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        searchBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #170b23;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 20;
                    -fx-background-radius: 20;
                    -fx-padding: 8 22 8 22;
                    -fx-cursor: hand;
                """);
        searchBtn.setOnAction(e -> searchPatientById());

        manualInputRow.getChildren().addAll(patientIdField, searchBtn);

        card.getChildren().addAll(title, previewArea, activateBtn, orLabel, manualInputRow);
        return card;
    }

    // Today's Check-ins Card
    private VBox createTodayCheckinsCard() {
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

        // Top Row: Title + Today Badge
        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Today's Check-ins");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #170b23;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        todayCountBadge = new Label(todayCount + " today");
        todayCountBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
        todayCountBadge.setPadding(new Insets(6, 15, 6, 15));
        todayCountBadge.setStyle("""
                    -fx-background-color: #d0f0eb;
                    -fx-text-fill: #00796b;
                    -fx-background-radius: 15;
                """);

        topRow.getChildren().addAll(title, spacer, todayCountBadge);

        checkinsContainer = new VBox(10);
        renderCheckins();

        card.getChildren().addAll(topRow, checkinsContainer);
        return card;
    }

    private void renderCheckins() {
        if (checkinsContainer == null)
            return;
        checkinsContainer.getChildren().clear();

        for (CheckinData c : checkinsList) {
            HBox row = createCheckinRow(c);
            checkinsContainer.getChildren().add(row);
        }
    }

    private HBox createCheckinRow(CheckinData c) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 18, 14, 18));
        row.setStyle("""
                    -fx-background-color: #fafafa;
                    -fx-background-radius: 14;
                """);

        VBox infoBox = new VBox(3);

        Label nameLabel = new Label(c.name);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Label detailsLabel = new Label(c.hhId + "   ·   " + c.queueNumber);
        detailsLabel.setFont(Font.font("Arial", 13));
        detailsLabel.setStyle("-fx-text-fill: #855065;");

        infoBox.getChildren().addAll(nameLabel, detailsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox rightBox = new VBox(4);
        rightBox.setAlignment(Pos.CENTER_RIGHT);

        Label timeLabel = new Label(c.time);
        timeLabel.setFont(Font.font("Arial", 12));
        timeLabel.setStyle("-fx-text-fill: #855065;");

        Label statusBadge = new Label(c.status);
        statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        statusBadge.setPadding(new Insets(4, 14, 4, 14));

        switch (c.status) {
            case "Checked In":
                statusBadge
                        .setStyle("-fx-background-color: #ede7f6; -fx-text-fill: #4527a0; -fx-background-radius: 15;");
                break;
            case "With Doctor":
                statusBadge
                        .setStyle("-fx-background-color: #fff3e0; -fx-text-fill: #e65100; -fx-background-radius: 15;");
                break;
            case "Completed":
                statusBadge
                        .setStyle("-fx-background-color: #d0f0eb; -fx-text-fill: #00796b; -fx-background-radius: 15;");
                break;
        }

        rightBox.getChildren().addAll(timeLabel, statusBadge);

        row.getChildren().addAll(infoBox, spacer, rightBox);
        return row;
    }

    private void simulateQRScan() {
        String[] samplePatients = {
                "Anita Verma|HH100788",
                "Neha Reddy|HH100801",
                "Kajal Rathod|HH100812",
                "Vandana Iyer|HH100823",
                "Preeti Gupta|HH100845"
        };

        int randomIdx = (int) (Math.random() * samplePatients.length);
        String[] parts = samplePatients[randomIdx].split("\\|");

        String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
        String queueNum = "Q-" + (35 + checkinsList.size());

        CheckinData newCheckin = new CheckinData(parts[0], parts[1], queueNum, currentTime, "Checked In");
        checkinsList.add(0, newCheckin);
        todayCount++;
        todayCountBadge.setText(todayCount + " today");
        renderCheckins();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("QR Scan Successful");
        alert.setHeaderText("✓ Patient Checked In!");
        alert.setContentText("Patient: " + parts[0] + "\n" +
                "HH ID: " + parts[1] + "\n" +
                "Queue Number: " + queueNum + "\n" +
                "Time: " + currentTime + "\n\n" +
                "Doctor will be notified automatically.");
        alert.showAndWait();
    }

    private void searchPatientById() {
        String id = patientIdField.getText().trim();

        if (id.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please enter a Patient ID (e.g. HH100245)").showAndWait();
            return;
        }

        // Simulate database search
        String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
        String queueNum = "Q-" + (35 + checkinsList.size());

        // Generate patient name based on ID
        String patientName = "Patient " + id.substring(Math.max(0, id.length() - 3));

        CheckinData newCheckin = new CheckinData(patientName, id.toUpperCase(), queueNum, currentTime, "Checked In");
        checkinsList.add(0, newCheckin);
        todayCount++;
        todayCountBadge.setText(todayCount + " today");
        renderCheckins();

        patientIdField.clear();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Manual Check-in");
        alert.setHeaderText("✓ Patient Checked In Manually!");
        alert.setContentText("Patient ID: " + id.toUpperCase() + "\n" +
                "Queue Number: " + queueNum + "\n" +
                "Time: " + currentTime);
        alert.showAndWait();
    }

    private static class CheckinData {
        String name;
        String hhId;
        String queueNumber;
        String time;
        String status;

        public CheckinData(String name, String hhId, String queueNumber, String time, String status) {
            this.name = name;
            this.hhId = hhId;
            this.queueNumber = queueNumber;
            this.time = time;
            this.status = status;
        }
    }
}
*/
