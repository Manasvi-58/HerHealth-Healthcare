/*package com.core2web.view.hospital;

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

import com.core2web.view.ScreenSize;
import com.core2web.model.user.UserSession;
import com.core2web.view.hospital.TopBarOverlays;

public class LaboratoryView {

    private Runnable backToDashboardCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    private VBox reportsTableContainer;
    private List<ReportData> reportList = new ArrayList<>();
    private List<CategoryData> categoryList = new ArrayList<>();

    public LaboratoryView() {
        initSampleData();
    }

    private void initSampleData() {
        categoryList.add(new CategoryData("Blood Test", 15));
        categoryList.add(new CategoryData("Thyroid (TSH/T3/T4)", 9));
        categoryList.add(new CategoryData("Hemoglobin", 24));
        categoryList.add(new CategoryData("Ferritin", 9));
        categoryList.add(new CategoryData("Ultrasound", 8));
        categoryList.add(new CategoryData("Prescriptions", 9));

        reportList.add(new ReportData("LR-3301", "Fatima Shaikh", "Hemoglobin / CBC", "Hb 8.4 g/dL", "12 Aug 2026", "Pending"));
        reportList.add(new ReportData("LR-3302", "Aarti Deshmukh", "TSH / T3 / T4", "TSH 6.8 mIU/L", "10 Aug 2026", "Verified"));
        reportList.add(new ReportData("LR-3303", "Sneha Patil", "Ultrasound Pelvis", "Multiple follicles", "02 Aug 2026", "Completed"));
        reportList.add(new ReportData("LR-3304", "Sunita Wagh", "Ferritin", "9 ng/mL", "12 Aug 2026", "Pending"));
        reportList.add(new ReportData("LR-3305", "Riya Jadhav", "Blood Sugar", "Normal", "13 Aug 2026", "Completed"));
    }

    public Scene getLaboratoryScene(Runnable callBackAction) {
        this.backToDashboardCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        // ✅ 1. Common Sidebar Navigation
        sidebarContainer = HospitalSidebar.build(
            HospitalSidebar.ActivePage.LABORATORY,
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
                createCategoryGrid(),
                createReportsTableCard());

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
        Label title = new Label("Laboratory Integration");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Reports upload, verification and sharing");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button uploadBtn = new Button("⬆  Upload Report");
        uploadBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        uploadBtn.setStyle("""
                    -fx-background-color: linear-gradient(to right, #b7135b, #d13a7a);
                    -fx-text-fill: #ffffff;
                    -fx-padding: 10 22 10 22;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """);
        uploadBtn.setOnAction(e -> openUploadReportOverlay());

        header.getChildren().addAll(titleBox, spacer, uploadBtn);
        return header;
    }

    private GridPane createCategoryGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(c1, c2);

        for (int i = 0; i < categoryList.size(); i++) {
            CategoryData c = categoryList.get(i);
            HBox card = createCategoryCard(c);

            int col = i % 2;
            int row = i / 2;
            grid.add(card, col, row);
        }

        return grid;
    }

    private HBox createCategoryCard(CategoryData c) {
        HBox card = new HBox(14);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15, 20, 15, 20));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 8, 0, 0, 3);
                    -fx-cursor: hand;
                """);

        Label icon = new Label("📄");
        icon.setAlignment(Pos.CENTER);
        icon.setPrefSize(42, 42);
        icon.setFont(Font.font("Arial", 18));
        icon.setStyle("-fx-background-color: #fce4ec; -fx-text-fill: #b7135b; -fx-background-radius: 50%;");

        VBox infoBox = new VBox(2);
        Label nameLabel = new Label(c.name);
        nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Label countLabel = new Label(c.reportsCount + " reports this week");
        countLabel.setFont(Font.font("Arial", 13));
        countLabel.setStyle("-fx-text-fill: #855065;");

        infoBox.getChildren().addAll(nameLabel, countLabel);

        card.getChildren().addAll(icon, infoBox);
        return card;
    }

    private VBox createReportsTableCard() {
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

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(2);
        Label title = new Label("Reports");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Pending, completed and verified reports");
        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setStyle("-fx-text-fill: #855065;");

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label ocrBadge = new Label("⊙ OCR reading (coming soon)");
        ocrBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
        ocrBadge.setPadding(new Insets(6, 15, 6, 15));
        ocrBadge.setStyle("""
                    -fx-background-color: #fce4ec;
                    -fx-text-fill: #b7135b;
                    -fx-background-radius: 15;
                """);

        topRow.getChildren().addAll(titleBox, spacer, ocrBadge);

        HBox headerRow = new HBox();
        headerRow.setPadding(new Insets(12, 5, 12, 5));
        headerRow.setStyle("-fx-border-color: transparent transparent #f5d0da transparent; -fx-border-width: 0 0 1 0;");

        headerRow.getChildren().addAll(
                createHeaderLabel("REPORT ID", 100),
                createHeaderLabel("PATIENT", 150),
                createHeaderLabel("TEST", 180),
                createHeaderLabel("KEY VALUE", 150),
                createHeaderLabel("DATE", 110),
                createHeaderLabel("STATUS", 120),
                createHeaderLabel("ACTION", 220));

        reportsTableContainer = new VBox();
        renderReportsRows();

        card.getChildren().addAll(topRow, headerRow, reportsTableContainer);
        return card;
    }

    private Label createHeaderLabel(String text, double width) {
        Label label = new Label(text);
        label.setPrefWidth(width);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        label.setStyle("-fx-text-fill: #855065;");
        return label;
    }

    private void renderReportsRows() {
        if (reportsTableContainer == null)
            return;
        reportsTableContainer.getChildren().clear();

        for (int i = 0; i < reportList.size(); i++) {
            ReportData r = reportList.get(i);
            HBox row = createReportRow(r, i == reportList.size() - 1, i);
            reportsTableContainer.getChildren().add(row);
        }
    }

    private HBox createReportRow(ReportData r, boolean isLast, int index) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 5, 14, 5));

        if (index == 2) {
            row.setStyle("-fx-background-color: #fdf5f7;" + (!isLast
                    ? " -fx-border-color: transparent transparent #f7e2e8 transparent; -fx-border-width: 0 0 1 0;"
                    : ""));
        } else if (!isLast) {
            row.setStyle("-fx-border-color: transparent transparent #f7e2e8 transparent; -fx-border-width: 0 0 1 0;");
        }

        Label reportId = new Label(r.reportId);
        reportId.setPrefWidth(100);
        reportId.setFont(Font.font("Georgia", FontWeight.BOLD, 13.5));
        reportId.setStyle("-fx-text-fill: #170b23;");

        Label patient = new Label(r.patient);
        patient.setPrefWidth(150);
        patient.setFont(Font.font("Arial", 13.5));
        patient.setStyle("-fx-text-fill: #170b23;");
        patient.setWrapText(true);

        Label test = new Label(r.test);
        test.setPrefWidth(180);
        test.setFont(Font.font("Arial", 13));
        test.setStyle("-fx-text-fill: #b7135b;");
        test.setWrapText(true);

        Label keyValue = new Label(r.keyValue);
        keyValue.setPrefWidth(150);
        keyValue.setFont(Font.font("Arial", 13));
        keyValue.setStyle("-fx-text-fill: #170b23;");
        keyValue.setWrapText(true);

        Label date = new Label(r.date);
        date.setPrefWidth(110);
        date.setFont(Font.font("Arial", 13));
        date.setStyle("-fx-text-fill: #855065;");
        date.setWrapText(true);

        Label statusBadge = new Label(r.status);
        statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        statusBadge.setPadding(new Insets(5, 14, 5, 14));

        switch (r.status) {
            case "Pending":
                statusBadge.setStyle("-fx-background-color: #fff3e0; -fx-text-fill: #e65100; -fx-background-radius: 15;");
                break;
            case "Verified":
                statusBadge.setStyle("-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15;");
                break;
            case "Completed":
                statusBadge.setStyle("-fx-background-color: #e8f5e9; -fx-text-fill: #2e7d32; -fx-background-radius: 15;");
                break;
        }

        HBox statusBox = new HBox(statusBadge);
        statusBox.setPrefWidth(120);
        statusBox.setAlignment(Pos.CENTER_LEFT);

        HBox actionsBox = new HBox(8);
        actionsBox.setPrefWidth(220);
        actionsBox.setAlignment(Pos.CENTER_LEFT);

        Button downloadBtn = new Button("⬇  Download");
        downloadBtn.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        downloadBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #613045;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-background-radius: 18;
                    -fx-padding: 6 15 6 15;
                    -fx-cursor: hand;
                """);
        downloadBtn.setOnAction(e -> showDownloadOverlay(r));

        Button verifyBtn = new Button("Verify");
        verifyBtn.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        verifyBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #613045;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-background-radius: 18;
                    -fx-padding: 6 20 6 20;
                    -fx-cursor: hand;
                """);
        verifyBtn.setOnAction(e -> showVerifyOverlay(r));

        actionsBox.getChildren().addAll(downloadBtn, verifyBtn);

        row.getChildren().addAll(reportId, patient, test, keyValue, date, statusBox, actionsBox);
        return row;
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

    private void openUploadReportOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(12);
        formBox.setPadding(new Insets(28));
        formBox.setMaxWidth(430);
        formBox.setMaxHeight(650);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Upload New Report");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand; -fx-padding: 0 8 0 8;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label reportIdLbl = createFieldLabel("Report ID:");
        TextField reportIdInput = createStyledTextField("e.g. LR-3306");
        reportIdInput.setText("LR-" + (3306 + reportList.size() - 5));

        Label patientLbl = createFieldLabel("Patient:");
        TextField patientInput = createStyledTextField("Patient Full Name");

        Label testLbl = createFieldLabel("Test Type:");
        ComboBox<String> testInput = new ComboBox<>();
        testInput.getItems().addAll("Blood Test", "Hemoglobin / CBC", "TSH / T3 / T4", "Ferritin", "Ultrasound Pelvis", "Blood Sugar", "Prescription");
        testInput.setValue("Blood Test");
        testInput.setMaxWidth(Double.MAX_VALUE);
        testInput.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-font-size: 13.5px;");

        Label keyValueLbl = createFieldLabel("Key Value:");
        TextField keyValueInput = createStyledTextField("e.g. Hb 8.4 g/dL");

        Label dateLbl = createFieldLabel("Date:");
        DatePicker dateInput = new DatePicker();
        dateInput.setPromptText("Report Date");
        dateInput.setMaxWidth(Double.MAX_VALUE);
        dateInput.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-font-size: 13.5px;");

        Label statusLbl = createFieldLabel("Status:");
        ComboBox<String> statusInput = new ComboBox<>();
        statusInput.getItems().addAll("Pending", "Verified", "Completed");
        statusInput.setValue("Pending");
        statusInput.setMaxWidth(Double.MAX_VALUE);
        statusInput.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-font-size: 13.5px;");

        HBox buttonsRow = new HBox(12);
        buttonsRow.setAlignment(Pos.CENTER_RIGHT);
        buttonsRow.setPadding(new Insets(10, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        cancelBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #613045;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 20;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                """);
        cancelBtn.setOnAction(e -> removeOverlay(overlay));

        Button saveBtn = new Button("Upload Report");
        saveBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        saveBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                """);
        saveBtn.setOnAction(e -> {
            String date = dateInput.getValue() != null ? dateInput.getValue().toString() : "13 Aug 2026";

            reportList.add(new ReportData(
                    reportIdInput.getText().trim().isEmpty() ? "LR-NEW" : reportIdInput.getText().trim(),
                    patientInput.getText().trim().isEmpty() ? "Unknown Patient" : patientInput.getText().trim(),
                    testInput.getValue(),
                    keyValueInput.getText().trim().isEmpty() ? "Pending" : keyValueInput.getText().trim(),
                    date,
                    statusInput.getValue()));
            renderReportsRows();
            removeOverlay(overlay);
        });

        buttonsRow.getChildren().addAll(cancelBtn, saveBtn);

        formBox.getChildren().addAll(
                headerRow,
                reportIdLbl, reportIdInput,
                patientLbl, patientInput,
                testLbl, testInput,
                keyValueLbl, keyValueInput,
                dateLbl, dateInput,
                statusLbl, statusInput,
                buttonsRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private void showDownloadOverlay(ReportData r) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(420);
        formBox.setMaxHeight(400);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Download Report");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label reportTitle = new Label("Downloading " + r.reportId);
        reportTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        reportTitle.setStyle("-fx-text-fill: #170b23;");

        VBox infoCard = new VBox(10);
        infoCard.setPadding(new Insets(20));
        infoCard.setStyle("""
                    -fx-background-color: #fdf5f7;
                    -fx-background-radius: 15;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                """);

        Label patientInfo = new Label("👤  Patient: " + r.patient);
        patientInfo.setFont(Font.font("Arial", 14));
        patientInfo.setStyle("-fx-text-fill: #170b23;");

        Label testInfo = new Label("🧪  Test: " + r.test);
        testInfo.setFont(Font.font("Arial", 14));
        testInfo.setStyle("-fx-text-fill: #170b23;");

        Label keyInfo = new Label("📊  Key Value: " + r.keyValue);
        keyInfo.setFont(Font.font("Arial", 14));
        keyInfo.setStyle("-fx-text-fill: #170b23;");

        Label dateInfo = new Label("📅  Date: " + r.date);
        dateInfo.setFont(Font.font("Arial", 14));
        dateInfo.setStyle("-fx-text-fill: #170b23;");

        infoCard.getChildren().addAll(patientInfo, testInfo, keyInfo, dateInfo);

        Label statusMsg = new Label("✓ Report is being downloaded to your device...");
        statusMsg.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        statusMsg.setStyle("-fx-text-fill: #2e7d32;");

        HBox btnRow = new HBox();
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button okBtn = new Button("Close");
        okBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 30 10 30;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                    -fx-font-size: 13px;
                """);
        okBtn.setOnAction(e -> removeOverlay(overlay));

        btnRow.getChildren().add(okBtn);

        formBox.getChildren().addAll(headerRow, reportTitle, infoCard, statusMsg, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private void showVerifyOverlay(ReportData r) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(420);
        formBox.setMaxHeight(380);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Verify Report");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label reportTitle = new Label("Verify " + r.reportId);
        reportTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        reportTitle.setStyle("-fx-text-fill: #170b23;");

        Label subLbl = new Label("Please confirm the report verification");
        subLbl.setFont(Font.font("Arial", 13));
        subLbl.setStyle("-fx-text-fill: #855065;");

        VBox infoCard = new VBox(8);
        infoCard.setPadding(new Insets(18));
        infoCard.setStyle("""
                    -fx-background-color: #fdf5f7;
                    -fx-background-radius: 15;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                """);

        Label patientInfo = new Label("👤  Patient: " + r.patient);
        patientInfo.setFont(Font.font("Arial", 13.5));
        patientInfo.setStyle("-fx-text-fill: #170b23;");

        Label testInfo = new Label("🧪  Test: " + r.test);
        testInfo.setFont(Font.font("Arial", 13.5));
        testInfo.setStyle("-fx-text-fill: #170b23;");

        Label currentStatus = new Label("📌  Current Status: " + r.status);
        currentStatus.setFont(Font.font("Arial", FontWeight.BOLD, 13.5));
        currentStatus.setStyle("-fx-text-fill: #e65100;");

        infoCard.getChildren().addAll(patientInfo, testInfo, currentStatus);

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

        Button verifyBtn = new Button("✓ Confirm Verify");
        verifyBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                """);
        verifyBtn.setOnAction(e -> {
            r.status = "Verified";
            renderReportsRows();
            removeOverlay(overlay);
        });

        btnRow.getChildren().addAll(cancelBtn, verifyBtn);

        formBox.getChildren().addAll(headerRow, reportTitle, subLbl, infoCard, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private Label createFieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
        lbl.setStyle("-fx-text-fill: #613045;");
        return lbl;
    }

    private TextField createStyledTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle("""
                    -fx-background-color: #fafafa;
                    -fx-background-radius: 10;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 10;
                    -fx-border-width: 1;
                    -fx-padding: 10 15 10 15;
                    -fx-font-size: 13.5px;
                """);
        return field;
    }

    private static class CategoryData {
        String name;
        int reportsCount;

        public CategoryData(String name, int reportsCount) {
            this.name = name;
            this.reportsCount = reportsCount;
        }
    }

    private static class ReportData {
        String reportId;
        String patient;
        String test;
        String keyValue;
        String date;
        String status;

        public ReportData(String reportId, String patient, String test, String keyValue, String date, String status) {
            this.reportId = reportId;
            this.patient = patient;
            this.test = test;
            this.keyValue = keyValue;
            this.date = date;
            this.status = status;
        }
    }
}
    */
