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

public class AdminHospitalVerificationView {

    private Runnable backCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    // Filter State
    private String selectedTab = "Pending";
    private List<Button> tabButtons = new ArrayList<>();
    private VBox hospitalCardsContainer;

    // Stat Labels (dynamic update)
    private Label pendingCountLabel;
    private Label approvedCountLabel;
    private Label rejectedCountLabel;

    // Hospital Data
    private List<HospitalData> hospitalList = new ArrayList<>();

    public AdminHospitalVerificationView() {
        initSampleData();
    }

    private void initSampleData() {
        // Pending Hospitals
        hospitalList.add(new HospitalData(
                "Sakhi Maternity Centre", "Kolhapur", "MH/HOS/2022/8841", "2026-08-13",
                "Pending", "Uploaded", "NABH-PE-2214", "MH/HOS/2022/8841", "27ABCDE1234F1Z5"));

        hospitalList.add(new HospitalData(
                "Navjeevan Women's Clinic", "Solapur", "MH/HOS/2023/9120", "2026-08-10",
                "Pending", "Uploaded", "Applied", "MH/HOS/2023/9120", "—"));

        // Approved Hospitals
        hospitalList.add(new HospitalData(
                "Matru Seva Hospital", "Pune", "MH/HOS/2020/5541", "2026-08-02",
                "Approved", "Uploaded", "NABH-PE-1102", "MH/HOS/2020/5541", "27XYZAB5678K3M9"));

        // Rejected Hospitals
        hospitalList.add(new HospitalData(
                "Shanti Care Hospital", "Nagpur", "MH/HOS/2021/6633", "2026-07-24",
                "Rejected", "Missing", "Not Applied", "MH/HOS/2021/6633", "—"));
    }

    public Scene getHospitalVerificationScene(Runnable callBackAction) {
        this.backCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        sidebarContainer = AdminDashboardView.createSidebar("Hospital Verification", mainRoot);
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
            createHospitalCardsSection(),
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

        Label title = new Label("Hospital Verification");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Only genuine, licensed hospitals should join the HerHealth network.");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");
        subtitle.setWrapText(true);

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private GridPane createStatsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);

        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(33.33);
        grid.getColumnConstraints().addAll(c, c, c);

        long pendingCount = hospitalList.stream().filter(h -> h.status.equals("Pending")).count();
        long approvedCount = hospitalList.stream().filter(h -> h.status.equals("Approved")).count();
        long rejectedCount = hospitalList.stream().filter(h -> h.status.equals("Rejected")).count();

        pendingCountLabel = new Label(String.valueOf(pendingCount));
        approvedCountLabel = new Label(String.valueOf(approvedCount));
        rejectedCountLabel = new Label(String.valueOf(rejectedCount));

        grid.add(createStatCard("PENDING REQUESTS", pendingCountLabel, "📄", "#fdf0d5", "#a56a1a"), 0, 0);
        grid.add(createStatCard("APPROVED", approvedCountLabel, "✓", "#e0f2f1", "#00796b"), 1, 0);
        grid.add(createStatCard("REJECTED", rejectedCountLabel, "✕", "#fdecee", "#d32f2f"), 2, 0);

        return grid;
    }

    private HBox createStatCard(String title, Label valueLabel, String icon, String iconBg, String iconColor) {
        HBox card = new HBox();
        card.setPadding(new Insets(22, 25, 22, 25));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefHeight(110);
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
        titleLabel.setWrapText(true);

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

        String[] tabs = { "Pending", "Approved", "Rejected" };
        tabButtons.clear();

        for (String tabName : tabs) {
            Button tab = new Button(tabName);
            tab.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
            tab.setPadding(new Insets(9, 28, 9, 28));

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
                renderHospitalCards();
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

    private VBox createHospitalCardsSection() {
        hospitalCardsContainer = new VBox(18);
        renderHospitalCards();
        return hospitalCardsContainer;
    }

    private void renderHospitalCards() {
        if (hospitalCardsContainer == null)
            return;
        hospitalCardsContainer.getChildren().clear();

        List<HospitalData> filtered = hospitalList.stream()
                .filter(h -> h.status.equalsIgnoreCase(selectedTab))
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

            Label emptyText = new Label("No " + selectedTab.toLowerCase() + " hospitals at the moment.");
            emptyText.setFont(Font.font("Arial", 14));
            emptyText.setStyle("-fx-text-fill: #855065;");
            emptyBox.getChildren().add(emptyText);
            hospitalCardsContainer.getChildren().add(emptyBox);
            return;
        }

        for (HospitalData hospital : filtered) {
            hospitalCardsContainer.getChildren().add(createHospitalCard(hospital));
        }
    }

    // ── Individual Hospital Card ──
    private VBox createHospitalCard(HospitalData hospital) {
        VBox card = new VBox(20);
        card.setPadding(new Insets(22, 25, 22, 25));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        // ── Top Row: Hospital Info + Action Buttons ──
        HBox topRow = new HBox();
        topRow.setAlignment(Pos.TOP_LEFT);

        // Left side: Hospital Info
        VBox infoBox = new VBox(6);

        // Hospital Name + Status Badge Row
        HBox nameRow = new HBox(10);
        nameRow.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(hospital.name);
        nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Label statusBadge = new Label(hospital.status);
        statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        statusBadge.setPadding(new Insets(4, 12, 4, 12));
        statusBadge.setStyle(getStatusStyle(hospital.status));

        nameRow.getChildren().addAll(nameLabel, statusBadge);

        // Hospital Details
        Label detailsLabel = new Label(
                hospital.city + " · Reg. " + hospital.regNo + " · Submitted " + hospital.submittedDate);
        detailsLabel.setFont(Font.font("Arial", 13.5));
        detailsLabel.setStyle("-fx-text-fill: #855065;");
        detailsLabel.setWrapText(true);

        infoBox.getChildren().addAll(nameRow, detailsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Right side: Action Buttons (Approve + Reject stacked vertically)
        VBox actionsBox = new VBox(10);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);

        Button approveBtn = new Button("✓  Approve");
        approveBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        approveBtn.setPrefWidth(130);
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
            hospital.status = "Approved";
            updateStats();
            renderHospitalCards();
        });

        Button rejectBtn = new Button("✕  Reject");
        rejectBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        rejectBtn.setPrefWidth(130);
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
            hospital.status = "Rejected";
            updateStats();
            renderHospitalCards();
        });

        actionsBox.getChildren().addAll(approveBtn, rejectBtn);

        topRow.getChildren().addAll(infoBox, spacer, actionsBox);

        // ── Details Grid (2 columns) ──
        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(30);
        detailsGrid.setVgap(15);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        detailsGrid.getColumnConstraints().addAll(col1, col2);

        detailsGrid.add(createDetailField("Hospital License", hospital.hospitalLicense), 0, 0);
        detailsGrid.add(createDetailField("NABH Certificate", hospital.nabhCertificate), 1, 0);
        detailsGrid.add(createDetailField("Registration Number", hospital.registrationNumber), 0, 1);
        detailsGrid.add(createDetailField("GST Number (optional)", hospital.gstNumber), 1, 1);

        // ── Bottom Buttons Row: Photos | Address | Contact ──
        HBox bottomBtnRow = new HBox(15);
        bottomBtnRow.setAlignment(Pos.CENTER_LEFT);

        Button photosBtn = createOutlinedButton("🖼", "Photos");
        Button addressBtn = createOutlinedButton("📍", "Address");
        Button contactBtn = createOutlinedButton("📞", "Contact");

        HBox.setHgrow(photosBtn, Priority.ALWAYS);
        HBox.setHgrow(addressBtn, Priority.ALWAYS);
        HBox.setHgrow(contactBtn, Priority.ALWAYS);

        photosBtn.setMaxWidth(Double.MAX_VALUE);
        addressBtn.setMaxWidth(Double.MAX_VALUE);
        contactBtn.setMaxWidth(Double.MAX_VALUE);

        bottomBtnRow.getChildren().addAll(photosBtn, addressBtn, contactBtn);

        card.getChildren().addAll(topRow, detailsGrid, bottomBtnRow);
        return card;
    }

    // ── Detail Field (Label + Value) ──
    private VBox createDetailField(String label, String value) {
        VBox box = new VBox(4);

        Label lbl = new Label(label);
        lbl.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        lbl.setStyle("-fx-text-fill: #855065;");

        Label val = new Label(value);
        val.setFont(Font.font("Arial", FontWeight.BOLD, 14.5));
        val.setStyle("-fx-text-fill: #170b23;");
        val.setWrapText(true);

        box.getChildren().addAll(lbl, val);
        return box;
    }

    // ── Outlined Bottom Button (Photos/Address/Contact) ──
    private Button createOutlinedButton(String icon, String text) {
        Button btn = new Button(icon + "   " + text);
        btn.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
        btn.setPadding(new Insets(11, 20, 11, 20));
        btn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #613045;
                    -fx-background-radius: 25;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """);

        btn.setOnMouseEntered(e -> btn.setStyle("""
                    -fx-background-color: #fdeef4;
                    -fx-text-fill: #b7135b;
                    -fx-background-radius: 25;
                    -fx-border-color: #b7135b;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """));
        btn.setOnMouseExited(e -> btn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #613045;
                    -fx-background-radius: 25;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """));

        return btn;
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

        Label subtitle = new Label("All hospital verification decisions");
        subtitle.setFont(Font.font("Arial", 13.5));
        subtitle.setStyle("-fx-text-fill: #855065;");

        VBox headerBox = new VBox(4);
        headerBox.getChildren().addAll(title, subtitle);

        // History Rows Container
        VBox historyRows = new VBox();

        // Show all hospitals in history
        for (int i = 0; i < hospitalList.size(); i++) {
            historyRows.getChildren().add(createHistoryRow(hospitalList.get(i), i == hospitalList.size() - 1));
        }

        card.getChildren().addAll(headerBox, historyRows);
        return card;
    }

    // ── Individual History Row ──
    private HBox createHistoryRow(HospitalData hospital, boolean isLast) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 5, 14, 5));

        if (!isLast) {
            row.setStyle("-fx-border-color: transparent transparent #f5d0da transparent; -fx-border-width: 0 0 1 0;");
        }

        // Hospital Name
        Label nameLabel = new Label(hospital.name);
        nameLabel.setPrefWidth(260);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);

        // Date
        Label dateLabel = new Label(hospital.submittedDate);
        dateLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
        dateLabel.setStyle("-fx-text-fill: #855065;");

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        // Status Badge
        Label statusBadge = new Label(hospital.status);
        statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        statusBadge.setPadding(new Insets(4, 14, 4, 14));
        statusBadge.setStyle(getStatusStyle(hospital.status));

        row.getChildren().addAll(nameLabel, spacer1, dateLabel, spacer2, statusBadge);
        return row;
    }

    private String getStatusStyle(String status) {
        return switch (status) {
            case "Pending" -> "-fx-background-color: #fdf0d5; -fx-text-fill: #a56a1a; -fx-background-radius: 15;";
            case "Approved" -> "-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15;";
            case "Rejected" -> "-fx-background-color: #fdecee; -fx-text-fill: #d32f2f; -fx-background-radius: 15;";
            default -> "-fx-background-color: #f5f5f5; -fx-text-fill: #757575; -fx-background-radius: 15;";
        };
    }

    // ── Update Stat Cards Dynamically ──
    private void updateStats() {
        long pending = hospitalList.stream().filter(h -> h.status.equals("Pending")).count();
        long approved = hospitalList.stream().filter(h -> h.status.equals("Approved")).count();
        long rejected = hospitalList.stream().filter(h -> h.status.equals("Rejected")).count();

        if (pendingCountLabel != null)
            pendingCountLabel.setText(String.valueOf(pending));
        if (approvedCountLabel != null)
            approvedCountLabel.setText(String.valueOf(approved));
        if (rejectedCountLabel != null)
            rejectedCountLabel.setText(String.valueOf(rejected));
    }

    private static class HospitalData {
        String name;
        String city;
        String regNo;
        String submittedDate;
        String status;
        String hospitalLicense;
        String nabhCertificate;
        String registrationNumber;
        String gstNumber;

        public HospitalData(String name, String city, String regNo, String submittedDate, String status,
                String hospitalLicense, String nabhCertificate, String registrationNumber, String gstNumber) {
            this.name = name;
            this.city = city;
            this.regNo = regNo;
            this.submittedDate = submittedDate;
            this.status = status;
            this.hospitalLicense = hospitalLicense;
            this.nabhCertificate = nabhCertificate;
            this.registrationNumber = registrationNumber;
            this.gstNumber = gstNumber;
        }
    }
}
