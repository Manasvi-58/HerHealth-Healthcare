package com.core2web.view.admin;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.core2web.view.ScreenSize;

public class AdminDoctorVerificationView {

    private Runnable backCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    // Filter State
    private String selectedTab = "Pending";
    private List<Button> tabButtons = new ArrayList<>();
    private VBox doctorCardsContainer;

    // Stat Labels (dynamic update)
    private Label pendingCountLabel;
    private Label approvedCountLabel;
    private Label rejectedCountLabel;
    private Label expiredCountLabel;

    // Doctor Data
    private List<DoctorData> doctorList = new ArrayList<>();

    public AdminDoctorVerificationView() {
        initSampleData();
    }

    private void initSampleData() {
        // Pending Doctors
        doctorList.add(new DoctorData("Dr. Isha Bhosale", "Gynecology", "MMC-2019-44821", "2026-08-13", "Pending",
                new String[] { "Medical License", "Council Registration", "MBBS Degree", "Aadhaar ID" }));

        doctorList.add(new DoctorData("Dr. Tanvi Mehta", "Obstetrics", "MMC-2021-11902", "2026-08-12", "Pending",
                new String[] { "Medical License", "Council Registration", "MD Degree", "PAN Card" }));

        // Approved Doctors
        doctorList.add(new DoctorData("Dr. Farha Ansari", "Endocrinology", "MMC-2018-33501", "2026-08-05", "Approved",
                new String[] { "Medical License", "Council Registration", "MBBS Degree", "PAN Card" }));

        doctorList.add(new DoctorData("Dr. Sanya Kapoor", "Gynecology", "MMC-2020-55712", "2026-08-01", "Approved",
                new String[] { "Medical License", "Council Registration", "MD Degree", "Aadhaar ID" }));

        // Rejected Doctors
        doctorList
                .add(new DoctorData("Dr. Kirti Pawar", "General Physician", "MMC-2017-22103", "2026-07-29", "Rejected",
                        new String[] { "Medical License", "Council Registration", "MBBS Degree", "PAN Card" }));

        // Expired Documents
        doctorList.add(new DoctorData("Dr. Vandana Rao", "Dermatology", "MMC-2015-77890", "2026-07-11", "Expired",
                new String[] { "Medical License (Expired)", "Council Registration", "MBBS Degree", "Aadhaar ID" }));
    }

    public Scene getDoctorVerificationScene(Runnable callBackAction) {
        this.backCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        sidebarContainer = AdminDashboardView.createSidebar("Doctor Verification", mainRoot);
        mainRoot.setLeft(sidebarContainer);

        VBox rightContainer = new VBox();
        rightContainer.setStyle("-fx-background-color: #f8dbe3;");

       HBox topBar = AdminDashboardView.createTopBar(() -> {
    if (mainRoot.getLeft() != null)
        mainRoot.setLeft(null);
    else
        mainRoot.setLeft(sidebarContainer);
    }, mainRoot);  // ✅ mainRoot pass kela

        ScrollPane scrollContent = createMainContent();
        VBox.setVgrow(scrollContent, Priority.ALWAYS);

        rightContainer.getChildren().addAll(topBar, scrollContent);
        mainRoot.setCenter(rightContainer);

        return new Scene(
                mainRoot,
                ScreenSize.getWidth(),
                ScreenSize.getHeight());
    }

    private ScrollPane createMainContent() {
    VBox contentBox = new VBox(22);
    contentBox.setPadding(new Insets(25, 30, 35, 30));
    contentBox.setStyle("-fx-background-color: transparent;");

    contentBox.getChildren().addAll(
            createHeaderSection(),
            createStatsGrid(),
            createFilterTabs(),
            createDoctorCardsSection(),
            createVerificationHistoryCard());

    ScrollPane scrollPane = new ScrollPane(contentBox);
    scrollPane.setFitToWidth(true);
    // ✅ FIXED: Hide scrollbars
    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

    // ✅ Hide scrollbar visually but keep scrolling functionality
    scrollPane.skinProperty().addListener((obs, oldSkin, newSkin) -> {
        for (javafx.scene.Node node : scrollPane.lookupAll(".scroll-bar")) {
            node.setStyle("-fx-opacity: 0; -fx-pref-width: 0; -fx-pref-height: 0;");
        }
    });

    return scrollPane;
}
    // ── Header ──
    private VBox createHeaderSection() {
        VBox header = new VBox(6);

        Label title = new Label("Doctor Verification");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label(
                "Only verified doctors should use HerHealth. Review every submitted document before approving.");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");
        subtitle.setWrapText(true);

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private GridPane createStatsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);

        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(50);
        grid.getColumnConstraints().addAll(c, c);

        long pendingCount = doctorList.stream().filter(d -> d.status.equals("Pending")).count();
        long approvedCount = doctorList.stream().filter(d -> d.status.equals("Approved")).count();
        long rejectedCount = doctorList.stream().filter(d -> d.status.equals("Rejected")).count();
        long expiredCount = doctorList.stream().filter(d -> d.status.equals("Expired")).count();

        pendingCountLabel = new Label(String.valueOf(pendingCount));
        approvedCountLabel = new Label(String.valueOf(approvedCount));
        rejectedCountLabel = new Label(String.valueOf(rejectedCount));
        expiredCountLabel = new Label(String.valueOf(expiredCount));

        grid.add(createStatCard("PENDING", pendingCountLabel, "📄", "#fdf0d5", "#a56a1a"), 0, 0);
        grid.add(createStatCard("APPROVED", approvedCountLabel, "✓", "#e0f2f1", "#00796b"), 1, 0);
        grid.add(createStatCard("REJECTED", rejectedCountLabel, "✕", "#fdecee", "#d32f2f"), 0, 1);
        grid.add(createStatCard("EXPIRED DOCUMENTS", expiredCountLabel, "↻", "#f9ecf3", "#b7135b"), 1, 1);

        return grid;
    }

    private HBox createStatCard(String title, Label valueLabel, String icon, String iconBg, String iconColor) {
        HBox card = new HBox();
        card.setPadding(new Insets(22, 25, 22, 25));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefHeight(105);
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 8, 0, 0, 3);
                """);

        VBox textBox = new VBox(8);
        textBox.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        titleLabel.setStyle("-fx-text-fill: #855065;");

        valueLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 32));
        valueLabel.setStyle("-fx-text-fill: #170b23;");

        textBox.getChildren().addAll(titleLabel, valueLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Icon Circle
        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(50, 50);
        iconCircle.setMaxSize(50, 50);
        iconCircle.setStyle("-fx-background-color: " + iconBg + "; -fx-background-radius: 50%;");

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        iconLabel.setStyle("-fx-text-fill: " + iconColor + ";");

        iconCircle.getChildren().add(iconLabel);

        card.getChildren().addAll(textBox, spacer, iconCircle);
        return card;
    }

    private HBox createFilterTabs() {
        HBox tabsContainer = new HBox(0);
        tabsContainer.setAlignment(Pos.CENTER_LEFT);
        tabsContainer.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 15;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                    -fx-padding: 4;
                """);
        tabsContainer.setMaxWidth(Region.USE_PREF_SIZE);

        String[] tabs = { "Pending", "Approved", "Rejected", "Expired" };
        tabButtons.clear();

        for (String tabName : tabs) {
            Button tab = new Button(tabName);
            tab.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
            tab.setPadding(new Insets(9, 24, 9, 24));

            if (tabName.equals(selectedTab)) {
                tab.setStyle("""
                            -fx-background-color: #ffffff;
                            -fx-text-fill: #170b23;
                            -fx-background-radius: 12;
                            -fx-cursor: hand;
                            -fx-font-weight: bold;
                            -fx-border-color: #f3c2cd;
                            -fx-border-radius: 12;
                            -fx-border-width: 1;
                        """);
            } else {
                tab.setStyle("""
                            -fx-background-color: transparent;
                            -fx-text-fill: #855065;
                            -fx-background-radius: 12;
                            -fx-cursor: hand;
                        """);
            }

            tab.setOnAction(e -> {
                selectedTab = tabName;
                updateTabStyles();
                renderDoctorCards();
            });

            tabButtons.add(tab);
            tabsContainer.getChildren().add(tab);
        }

        return tabsContainer;
    }

    private void updateTabStyles() {
        for (Button btn : tabButtons) {
            if (btn.getText().equals(selectedTab)) {
                btn.setStyle("""
                            -fx-background-color: #ffffff;
                            -fx-text-fill: #170b23;
                            -fx-background-radius: 12;
                            -fx-cursor: hand;
                            -fx-font-weight: bold;
                            -fx-border-color: #f3c2cd;
                            -fx-border-radius: 12;
                            -fx-border-width: 1;
                        """);
            } else {
                btn.setStyle("""
                            -fx-background-color: transparent;
                            -fx-text-fill: #855065;
                            -fx-background-radius: 12;
                            -fx-cursor: hand;
                        """);
            }
        }
    }

    private VBox createDoctorCardsSection() {
        doctorCardsContainer = new VBox(18);
        renderDoctorCards();
        return doctorCardsContainer;
    }

    private void renderDoctorCards() {
        if (doctorCardsContainer == null)
            return;
        doctorCardsContainer.getChildren().clear();

        List<DoctorData> filtered = doctorList.stream()
                .filter(d -> d.status.equalsIgnoreCase(selectedTab))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            VBox emptyBox = new VBox();
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(50));
            emptyBox.setStyle("""
                        -fx-background-color: #ffffff;
                        -fx-background-radius: 18;
                        -fx-border-color: #f3c2cd;
                        -fx-border-radius: 18;
                        -fx-border-width: 1;
                    """);

            Label emptyText = new Label("No " + selectedTab.toLowerCase() + " doctors at the moment.");
            emptyText.setFont(Font.font("Arial", 14));
            emptyText.setStyle("-fx-text-fill: #855065;");
            emptyBox.getChildren().add(emptyText);
            doctorCardsContainer.getChildren().add(emptyBox);
            return;
        }

        for (DoctorData doctor : filtered) {
            doctorCardsContainer.getChildren().add(createDoctorCard(doctor));
        }
    }

    // ── Individual Doctor Card ──
    private VBox createDoctorCard(DoctorData doctor) {
        VBox card = new VBox(18);
        card.setPadding(new Insets(22, 25, 22, 25));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        // ── Top Row: Doctor Info + Action Buttons ──
        HBox topRow = new HBox();
        topRow.setAlignment(Pos.TOP_LEFT);

        // Left side: Doctor Info
        VBox infoBox = new VBox(6);

        // Doctor Name + Status Badge Row
        HBox nameRow = new HBox(10);
        nameRow.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(doctor.name);
        nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Label statusBadge = new Label(doctor.status);
        statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        statusBadge.setPadding(new Insets(4, 12, 4, 12));
        statusBadge.setStyle(getStatusStyle(doctor.status));

        nameRow.getChildren().addAll(nameLabel, statusBadge);

        // Doctor Details
        Label detailsLabel = new Label(
                doctor.specialty + " · Council No. " + doctor.councilNo + " · Submitted " + doctor.submittedDate);
        detailsLabel.setFont(Font.font("Arial", 13.5));
        detailsLabel.setStyle("-fx-text-fill: #855065;");

        infoBox.getChildren().addAll(nameRow, detailsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Right side: Action Buttons
        VBox actionsBox = new VBox(8);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);

        HBox topBtnRow = new HBox(10);
        topBtnRow.setAlignment(Pos.CENTER_RIGHT);

        Button approveBtn = new Button("✓  Approve");
        approveBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        approveBtn.setPadding(new Insets(9, 20, 9, 20));
        approveBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """);
        approveBtn.setOnMouseEntered(e -> approveBtn.setStyle("""
                    -fx-background-color: #9a0f4e;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                    -fx-effect: dropshadow(gaussian, rgba(183,19,91,0.35), 10, 0, 0, 3);
                """));
        approveBtn.setOnMouseExited(e -> approveBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """));
        approveBtn.setOnAction(e -> {
            doctor.status = "Approved";
            updateStats();
            renderDoctorCards();
        });

        Button rejectBtn = new Button("✕  Reject");
        rejectBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        rejectBtn.setPadding(new Insets(9, 20, 9, 20));
        rejectBtn.setStyle("""
                    -fx-background-color: #d32f2f;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """);
        rejectBtn.setOnMouseEntered(e -> rejectBtn.setStyle("""
                    -fx-background-color: #b71c1c;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                    -fx-effect: dropshadow(gaussian, rgba(211,47,47,0.35), 10, 0, 0, 3);
                """));
        rejectBtn.setOnMouseExited(e -> rejectBtn.setStyle("""
                    -fx-background-color: #d32f2f;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """));
        rejectBtn.setOnAction(e -> {
            doctor.status = "Rejected";
            updateStats();
            renderDoctorCards();
        });

        topBtnRow.getChildren().addAll(approveBtn, rejectBtn);

        Button reuploadBtn = new Button("↻  Request re-upload");
        reuploadBtn.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        reuploadBtn.setPadding(new Insets(8, 18, 8, 18));
        reuploadBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #613045;
                    -fx-background-radius: 25;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """);
        reuploadBtn.setOnMouseEntered(e -> reuploadBtn.setStyle("""
                    -fx-background-color: #fdeef4;
                    -fx-text-fill: #b7135b;
                    -fx-background-radius: 25;
                    -fx-border-color: #b7135b;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """));
        reuploadBtn.setOnMouseExited(e -> reuploadBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #613045;
                    -fx-background-radius: 25;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """));

        HBox reuploadRow = new HBox(reuploadBtn);
        reuploadRow.setAlignment(Pos.CENTER_RIGHT);

        actionsBox.getChildren().addAll(topBtnRow, reuploadRow);

        topRow.getChildren().addAll(infoBox, spacer, actionsBox);

        // ── Documents Grid (2 columns) ──
        GridPane docsGrid = new GridPane();
        docsGrid.setHgap(15);
        docsGrid.setVgap(12);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        docsGrid.getColumnConstraints().addAll(col1, col2);

        for (int i = 0; i < doctor.documents.length; i++) {
            HBox docPill = createDocumentPill(doctor.documents[i]);
            docsGrid.add(docPill, i % 2, i / 2);
        }

        card.getChildren().addAll(topRow, docsGrid);
        return card;
    }

    // ── Document Pill ──
    private HBox createDocumentPill(String docName) {
        HBox pill = new HBox(12);
        pill.setAlignment(Pos.CENTER_LEFT);
        pill.setPadding(new Insets(12, 18, 12, 18));
        pill.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 25;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """);

        Label docIcon = new Label("📄");
        docIcon.setFont(Font.font("Arial", 14));
        docIcon.setStyle("-fx-text-fill: #b7135b;");

        Label docLabel = new Label(docName);
        docLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
        docLabel.setStyle("-fx-text-fill: #170b23;");

        pill.getChildren().addAll(docIcon, docLabel);

        pill.setOnMouseEntered(e -> pill.setStyle("""
                    -fx-background-color: #fdeef4;
                    -fx-background-radius: 25;
                    -fx-border-color: #b7135b;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """));
        pill.setOnMouseExited(e -> pill.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 25;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """));

        return pill;
    }

    private VBox createVerificationHistoryCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(22, 25, 22, 25));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        // Header
        Label title = new Label("Verification History");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Latest decisions taken by the admin team");
        subtitle.setFont(Font.font("Arial", 13.5));
        subtitle.setStyle("-fx-text-fill: #855065;");

        VBox headerBox = new VBox(4);
        headerBox.getChildren().addAll(title, subtitle);

        // History Rows Container
        VBox historyRows = new VBox();

        // Show all doctors in history
        for (int i = 0; i < doctorList.size(); i++) {
            historyRows.getChildren().add(createHistoryRow(doctorList.get(i), i == doctorList.size() - 1));
        }

        card.getChildren().addAll(headerBox, historyRows);
        return card;
    }

    // ── Individual History Row ──
    private HBox createHistoryRow(DoctorData doctor, boolean isLast) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 5, 14, 5));

        if (!isLast) {
            row.setStyle("-fx-border-color: transparent transparent #f5d0da transparent; -fx-border-width: 0 0 1 0;");
        }

        // Doctor Name
        Label nameLabel = new Label(doctor.name);
        nameLabel.setPrefWidth(220);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);

        // Date
        Label dateLabel = new Label(doctor.submittedDate);
        dateLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
        dateLabel.setStyle("-fx-text-fill: #855065;");

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        // Status Badge
        Label statusBadge = new Label(doctor.status);
        statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        statusBadge.setPadding(new Insets(4, 14, 4, 14));
        statusBadge.setStyle(getStatusStyle(doctor.status));

        row.getChildren().addAll(nameLabel, spacer1, dateLabel, spacer2, statusBadge);
        return row;
    }

    private String getStatusStyle(String status) {
        return switch (status) {
            case "Pending" -> "-fx-background-color: #fdf0d5; -fx-text-fill: #a56a1a; -fx-background-radius: 15;";
            case "Approved" -> "-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15;";
            case "Rejected" -> "-fx-background-color: #fdecee; -fx-text-fill: #d32f2f; -fx-background-radius: 15;";
            case "Expired" -> "-fx-background-color: #f9ecf3; -fx-text-fill: #b7135b; -fx-background-radius: 15;";
            default -> "-fx-background-color: #f5f5f5; -fx-text-fill: #757575; -fx-background-radius: 15;";
        };
    }

    // ── Update Stat Cards Dynamically ──
    private void updateStats() {
        long pending = doctorList.stream().filter(d -> d.status.equals("Pending")).count();
        long approved = doctorList.stream().filter(d -> d.status.equals("Approved")).count();
        long rejected = doctorList.stream().filter(d -> d.status.equals("Rejected")).count();
        long expired = doctorList.stream().filter(d -> d.status.equals("Expired")).count();

        if (pendingCountLabel != null)
            pendingCountLabel.setText(String.valueOf(pending));
        if (approvedCountLabel != null)
            approvedCountLabel.setText(String.valueOf(approved));
        if (rejectedCountLabel != null)
            rejectedCountLabel.setText(String.valueOf(rejected));
        if (expiredCountLabel != null)
            expiredCountLabel.setText(String.valueOf(expired));
    }

    private static class DoctorData {
        String name;
        String specialty;
        String councilNo;
        String submittedDate;
        String status;
        String[] documents;

        public DoctorData(String name, String specialty, String councilNo, String submittedDate, String status,
                String[] documents) {
            this.name = name;
            this.specialty = specialty;
            this.councilNo = councilNo;
            this.submittedDate = submittedDate;
            this.status = status;
            this.documents = documents;
        }
    }
}
