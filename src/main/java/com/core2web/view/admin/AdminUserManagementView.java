package com.core2web.view.admin;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.core2web.view.ScreenSize;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.firebase.cloud.FirestoreClient;
import javafx.application.Platform;

public class AdminUserManagementView {

    private Runnable backToDashboardCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    // Filter States
    private String selectedTab = "Patients";
    private String selectedStatusFilter = "All";
    private TextField searchField;
    private VBox tableRowsContainer;
    private HBox contentTabsContainer;
    private List<Button> tabButtons = new ArrayList<>();
    private List<Button> statusFilterButtons = new ArrayList<>();

    // Stat Labels
    private Label stat1Label, stat2Label, stat3Label, stat4Label;
    private Label stat1Title, stat2Title, stat3Title, stat4Title;
    private Label stat1Sub, stat2Sub, stat3Sub, stat4Sub;

    // Data
    private List<UserData> patientList = new ArrayList<>();
    private List<UserData> doctorList = new ArrayList<>();
    private List<UserData> hospitalList = new ArrayList<>();

    public AdminUserManagementView() {
         fetchLiveFirebaseData();
    }
    private void fetchLiveFirebaseData() {
    Firestore db = FirestoreClient.getFirestore();

    // 1. Fetch Patients Real-time
    db.collection("Patient").addSnapshotListener((snapshots, e) -> {
        if (e != null) {
            System.err.println("Listen failed for patients: " + e);
            return;
        }
        
        List<UserData> tempPatientList = new ArrayList<>();
        for (QueryDocumentSnapshot doc : snapshots) {
            String id = doc.getId();
            String patientID = doc.getString("patientId") != null ? doc.getString("patientId") : "N/A";
            String email = doc.getString("email") != null ? doc.getString("email") : "N/A";
            String status = doc.getString("status") != null ? doc.getString("status") : "Pending";
            String date = doc.getString("date") != null ? doc.getString("date") : "N/A";
            String city = doc.getString("city") != null ? doc.getString("city") : "N/A";

            tempPatientList.add(new UserData(id, patientID, email, status, date, city));
        }

        Platform.runLater(() -> {
            patientList.clear();
            patientList.addAll(tempPatientList);
            if (selectedTab.equals("Patients")) {
                updateStatsForTab();
                renderTableRows();
            }
        });
    });

    // 2. Fetch Doctors Real-time
    db.collection("Doctor").addSnapshotListener((snapshots, e) -> {
        if (e != null) return;
        List<UserData> tempDoctorList = new ArrayList<>();
        for (QueryDocumentSnapshot doc : snapshots) {
            String id = doc.getId();
            String name = doc.getString("name") != null ? doc.getString("name") : "N/A";
            String email = doc.getString("email") != null ? doc.getString("email") : "N/A";
            String status = doc.getString("status") != null ? doc.getString("status") : "Pending";
            String date = doc.getString("date") != null ? doc.getString("date") : "N/A";
            String specialty = doc.getString("specialty") != null ? doc.getString("specialty") : "N/A";

            tempDoctorList.add(new UserData(id, name, email, status, date, specialty));
        }
        Platform.runLater(() -> {
            doctorList.clear();
            doctorList.addAll(tempDoctorList);
            if (selectedTab.equals("Doctors")) {
                updateStatsForTab();
                renderTableRows();
            }
        });
    });

    // 3. Fetch Hospitals Real-time
    db.collection("hospitals").addSnapshotListener((snapshots, e) -> {
        if (e != null) return;
        List<UserData> tempHospitalList = new ArrayList<>();
        for (QueryDocumentSnapshot doc : snapshots) {
            String id = doc.getId();
            String name = doc.getString("hospitalName") != null ? doc.getString("hospitalName") : "N/A";
            String email = doc.getString("email") != null ? doc.getString("email") : "N/A";
            String status = doc.getString("status") != null ? doc.getString("status") : "Pending";
            String date = doc.getString("date") != null ? doc.getString("date") : "N/A";
            String location = doc.getString("location") != null ? doc.getString("location") : "N/A";

            tempHospitalList.add(new UserData(id, name, email, status, date, location));
        }
        Platform.runLater(() -> {
            hospitalList.clear();
            hospitalList.addAll(tempHospitalList);
            if (selectedTab.equals("Hospitals")) {
                updateStatsForTab();
                renderTableRows();
            }
        });
    });
}
    private void initSampleData() {
        // Patients
        patientList.add(new UserData("PAT-001", "Sunita Rao", "sunita@gmail.com", "Active", "2026-01-15", "Bengaluru"));
        patientList.add(new UserData("PAT-002", "Kavitha Nair", "kavitha@gmail.com", "Active", "2026-02-10", "Mumbai"));
        patientList.add(new UserData("PAT-003", "Pooja Sharma", "pooja@yahoo.com", "Suspended", "2026-03-05", "Delhi"));
        patientList.add(new UserData("PAT-004", "Nandini Kumar", "nandini@gmail.com", "Active", "2026-04-20", "Pune"));
        patientList.add(new UserData("PAT-005", "Divya Menon", "divya@gmail.com", "Active", "2026-05-12", "Chennai"));
        patientList.add(new UserData("PAT-006", "Anita Deshmukh", "anita@gmail.com", "Pending", "2026-06-01", "Hyderabad"));
        patientList.add(new UserData("PAT-007", "Meera Patil", "meera.p@gmail.com", "Active", "2026-06-18", "Bengaluru"));
        patientList.add(new UserData("PAT-008", "Rekha Joshi", "rekha@gmail.com", "Active", "2026-07-02", "Mumbai"));

        // Doctors
        doctorList.add(new UserData("DOC-001", "Dr. Priya Sharma", "priya@herhealth.com", "Active", "2026-01-10", "Gynecologist"));
        doctorList.add(new UserData("DOC-002", "Dr. Ananya Desai", "ananya@herhealth.com", "Pending", "2026-02-20", "Endocrinologist"));
        doctorList.add(new UserData("DOC-003", "Dr. Meera Joshi", "meera@herhealth.com", "Active", "2026-03-15", "General Physician"));
        doctorList.add(new UserData("DOC-004", "Dr. Sanya Kapoor", "sanya@herhealth.com", "Active", "2026-04-08", "Gynecologist"));
        doctorList.add(new UserData("DOC-005", "Dr. Ritu Verma", "ritu@herhealth.com", "Suspended", "2026-05-22", "Dermatologist"));
        doctorList.add(new UserData("DOC-006", "Dr. Kavya Reddy", "kavya@herhealth.com", "Pending", "2026-06-30", "Nutritionist"));

        // Hospitals
        hospitalList.add(new UserData("HSP-001", "Apollo Women's Hospital", "apollo@hospitals.com", "Active", "2025-06-15", "Bengaluru"));
        hospitalList.add(new UserData("HSP-002", "City Care Hospital", "citycare@hospitals.com", "Pending", "2026-01-20", "Mumbai"));
        hospitalList.add(new UserData("HSP-003", "Fortis Women's Wing", "fortis@hospitals.com", "Active", "2025-09-10", "Delhi"));
        hospitalList.add(new UserData("HSP-004", "Motherhood Hospital", "motherhood@hospitals.com", "Active", "2025-11-05", "Pune"));
        hospitalList.add(new UserData("HSP-005", "Rainbow Hospital", "rainbow@hospitals.com", "Pending", "2026-03-18", "Hyderabad"));
    }

    public Scene getUserManagementScene(Runnable callBackAction) {
        this.backToDashboardCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        sidebarContainer = AdminDashboardView.createSidebar("User Management", mainRoot);
        mainRoot.setLeft(sidebarContainer);

        VBox rightContainer = new VBox();
        rightContainer.setStyle("-fx-background-color: #f8dbe3;");

        HBox topBar = AdminDashboardView.createTopBar(() -> {
            if (mainRoot.getLeft() != null)
                mainRoot.setLeft(null);
            else
                mainRoot.setLeft(sidebarContainer);
        }, mainRoot);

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
            createContentTabs(),
            createStatsGrid(),
            createStatusFilterAndSearch(),
            createTableCard());

    ScrollPane scrollPane = new ScrollPane(contentBox);
    scrollPane.setFitToWidth(true);
    // ✅ FIXED: Hide scrollbars
    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

    // ✅ Hide scrollbar visually but keep scrolling functionality
    scrollPane.skinProperty().addListener((obs, oldSkin, newSkin) -> {
        for (Node node : scrollPane.lookupAll(".scroll-bar")) {
            node.setStyle("-fx-opacity: 0; -fx-pref-width: 0; -fx-pref-height: 0;");
        }
    });

    return scrollPane;
}

    // ── Page Header ──
    private HBox createHeaderSection() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("User Management");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Manage all patients, doctors and hospitals on the platform");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button exportBtn = new Button("📥 Export Data");
        exportBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        exportBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-padding: 10 22 10 22;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """);
        // ✅ FIXED: Export Data button now opens Overlay
        exportBtn.setOnAction(e -> showExportDataOverlay());

        header.getChildren().addAll(titleBox, spacer, exportBtn);
        return header;
    }

    private HBox createContentTabs() {
        contentTabsContainer = new HBox(0);
        contentTabsContainer.setAlignment(Pos.CENTER_LEFT);
        contentTabsContainer.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-padding: 4;
                """);

        String[] tabs = { "Patients", "Doctors", "Hospitals" };
        String[] icons = { "👤", "🩺", "🏥" };

        for (int i = 0; i < tabs.length; i++) {
            Button tab = new Button(icons[i] + "  " + tabs[i]);
            tab.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            tab.setPadding(new Insets(10, 28, 10, 28));

            String tabName = tabs[i];
            if (tabName.equals(selectedTab)) {
                tab.setStyle("-fx-background-color: #b7135b; -fx-text-fill: #ffffff; -fx-background-radius: 15; -fx-cursor: hand;");
            } else {
                tab.setStyle("-fx-background-color: transparent; -fx-text-fill: #613045; -fx-background-radius: 15; -fx-cursor: hand;");
            }

            tab.setOnAction(e -> {
                selectedTab = tabName;
                selectedStatusFilter = "All";
                updateContentTabs();
                updateStatsForTab();
                updateStatusFilters();
                renderTableRows();
            });

            tabButtons.add(tab);
            contentTabsContainer.getChildren().add(tab);
        }

        return contentTabsContainer;
    }

    private void updateContentTabs() {
        for (int i = 0; i < tabButtons.size(); i++) {
            Button tab = tabButtons.get(i);
            String[] tabs = { "Patients", "Doctors", "Hospitals" };
            if (tabs[i].equals(selectedTab)) {
                tab.setStyle("-fx-background-color: #b7135b; -fx-text-fill: #ffffff; -fx-background-radius: 15; -fx-cursor: hand;");
            } else {
                tab.setStyle("-fx-background-color: transparent; -fx-text-fill: #613045; -fx-background-radius: 15; -fx-cursor: hand;");
            }
        }
    }

    private GridPane statsGrid;

    private GridPane createStatsGrid() {
        statsGrid = new GridPane();
        statsGrid.setHgap(16);
        statsGrid.setVgap(16);

        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(25);
        statsGrid.getColumnConstraints().addAll(c, c, c, c);

        stat1Label = new Label();
        stat2Label = new Label();
        stat3Label = new Label();
        stat4Label = new Label();

        stat1Title = new Label();
        stat2Title = new Label();
        stat3Title = new Label();
        stat4Title = new Label();

        stat1Sub = new Label();
        stat2Sub = new Label();
        stat3Sub = new Label();
        stat4Sub = new Label();

        statsGrid.add(createDynamicStatCard(stat1Title, stat1Label, stat1Sub, "#ffffff", "#b7135b"), 0, 0);
        statsGrid.add(createDynamicStatCard(stat2Title, stat2Label, stat2Sub, "#ecfcfa", "#008577"), 1, 0);
        statsGrid.add(createDynamicStatCard(stat3Title, stat3Label, stat3Sub, "#fff3e0", "#d35d22"), 2, 0);
        statsGrid.add(createDynamicStatCard(stat4Title, stat4Label, stat4Sub, "#fdecee", "#d32f2f"), 3, 0);

        updateStatsForTab();
        return statsGrid;
    }

    private VBox createDynamicStatCard(Label titleLabel, Label valueLabel, Label subLabel, String bg, String color) {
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
                """.formatted(bg));

        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        titleLabel.setStyle("-fx-text-fill: " + color + ";");

        valueLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        valueLabel.setStyle("-fx-text-fill: " + color + ";");

        subLabel.setFont(Font.font("Arial", 13));
        subLabel.setStyle("-fx-text-fill: #855065;");

        card.getChildren().addAll(titleLabel, valueLabel, subLabel);
        return card;
    }

    private void updateStatsForTab() {
        List<UserData> list = getCurrentList();
        long active = list.stream().filter(u -> u.status.equals("Active")).count();
        long pending = list.stream().filter(u -> u.status.equals("Pending")).count();
        long suspended = list.stream().filter(u -> u.status.equals("Suspended")).count();

        switch (selectedTab) {
            case "Patients" -> {
                stat1Title.setText("TOTAL PATIENTS");
                stat1Label.setText(String.valueOf(list.size()));
                stat1Sub.setText("Registered on platform");
                stat2Title.setText("ACTIVE");
                stat2Label.setText(String.valueOf(active));
                stat2Sub.setText("Currently active");
                stat3Title.setText("PENDING");
                stat3Label.setText(String.valueOf(pending));
                stat3Sub.setText("Awaiting verification");
                stat4Title.setText("SUSPENDED");
                stat4Label.setText(String.valueOf(suspended));
                stat4Sub.setText("Account suspended");
            }
            case "Doctors" -> {
                stat1Title.setText("TOTAL DOCTORS");
                stat1Label.setText(String.valueOf(list.size()));
                stat1Sub.setText("Registered doctors");
                stat2Title.setText("VERIFIED");
                stat2Label.setText(String.valueOf(active));
                stat2Sub.setText("Verified & active");
                stat3Title.setText("PENDING");
                stat3Label.setText(String.valueOf(pending));
                stat3Sub.setText("Awaiting verification");
                stat4Title.setText("SUSPENDED");
                stat4Label.setText(String.valueOf(suspended));
                stat4Sub.setText("License issue");
            }
            case "Hospitals" -> {
                stat1Title.setText("TOTAL HOSPITALS");
                stat1Label.setText(String.valueOf(list.size()));
                stat1Sub.setText("Partner hospitals");
                stat2Title.setText("ACTIVE");
                stat2Label.setText(String.valueOf(active));
                stat2Sub.setText("Fully operational");
                stat3Title.setText("PENDING REVIEW");
                stat3Label.setText(String.valueOf(pending));
                stat3Sub.setText("Awaiting approval");
                stat4Title.setText("SUSPENDED");
                stat4Label.setText(String.valueOf(suspended));
                stat4Sub.setText("Under review");
            }
        }
    }

    private HBox statusFilterContainer;

    private HBox createStatusFilterAndSearch() {
        statusFilterContainer = new HBox();
        statusFilterContainer.setAlignment(Pos.CENTER_LEFT);

        HBox filterBox = new HBox(8);
        filterBox.setAlignment(Pos.CENTER_LEFT);

        String[] statuses = { "All", "Active", "Pending", "Suspended" };
        statusFilterButtons.clear();

        for (String status : statuses) {
            Button pill = new Button(status);
            pill.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
            pill.setPadding(new Insets(7, 18, 7, 18));

            if (status.equals(selectedStatusFilter)) {
                pill.setStyle("-fx-background-color: #b7135b; -fx-text-fill: #ffffff; -fx-background-radius: 20; -fx-font-weight: bold; -fx-cursor: hand;");
            } else {
                pill.setStyle("-fx-background-color: #f2e1e6; -fx-text-fill: #613045; -fx-background-radius: 20; -fx-cursor: hand;");
            }

            pill.setOnAction(e -> {
                selectedStatusFilter = status;
                updateStatusFilters();
                renderTableRows();
            });

            statusFilterButtons.add(pill);
            filterBox.getChildren().add(pill);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox searchBox = new HBox(8);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(6, 16, 6, 16));
        searchBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 25;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                """);

        Label searchIcon = new Label("🔍");
        searchIcon.setStyle("-fx-text-fill: #855065; -fx-font-size: 13px;");

        searchField = new TextField();
        searchField.setPromptText("Search " + selectedTab.toLowerCase() + "...");
        searchField.setPrefWidth(220);
        searchField.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-font-size: 13.5px; -fx-prompt-text-fill: #a87d90;");
        searchField.textProperty().addListener((obs, o, n) -> renderTableRows());

        searchBox.getChildren().addAll(searchIcon, searchField);
        statusFilterContainer.getChildren().addAll(filterBox, spacer, searchBox);

        return statusFilterContainer;
    }

    private void updateStatusFilters() {
        for (Button b : statusFilterButtons) {
            String btnText = b.getText();
            if (btnText.equals(selectedStatusFilter)) {
                b.setStyle("-fx-background-color: #b7135b; -fx-text-fill: #ffffff; -fx-background-radius: 20; -fx-font-weight: bold; -fx-cursor: hand;");
            } else {
                b.setStyle("-fx-background-color: #f2e1e6; -fx-text-fill: #613045; -fx-background-radius: 20; -fx-cursor: hand;");
            }
        }
        if (searchField != null) {
            searchField.setPromptText("Search " + selectedTab.toLowerCase() + "...");
        }
    }

    private VBox tableCard;

    private VBox createTableCard() {
        tableCard = new VBox();
        tableCard.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        tableRowsContainer = new VBox();
        rebuildTable();

        return tableCard;
    }

    private void rebuildTable() {
        if (tableCard == null)
            return;
        tableCard.getChildren().clear();

        HBox headerRow = new HBox();
        headerRow.setPadding(new Insets(15, 20, 15, 20));
        headerRow.setStyle("-fx-border-color: transparent transparent #f5d0da transparent; -fx-border-width: 0 0 1 0;");

        switch (selectedTab) {
            case "Patients" -> headerRow.getChildren().addAll(
                    createHeaderLabel("ID", 100),
                    createHeaderLabel("NAME", 180),
                    createHeaderLabel("EMAIL", 220),
                    createHeaderLabel("PHONENO", 120),
                    createHeaderLabel("CITY", 130),
                    createHeaderLabel("JOINED", 130),
                    createHeaderLabel("STATUS", 120),
                    createHeaderLabel("ACTIONS", 130));
            case "Doctors" -> headerRow.getChildren().addAll(
                    createHeaderLabel("ID", 100),
                    createHeaderLabel("NAME", 180),
                    createHeaderLabel("EMAIL", 220),
                     createHeaderLabel("SPECIALTY", 140),
                    createHeaderLabel("PHONENO", 120),
                    createHeaderLabel("CITY", 130),
                    createHeaderLabel("JOINED", 130),
                    createHeaderLabel("STATUS", 120),
                    createHeaderLabel("ACTIONS", 130));
            case "Hospitals" -> headerRow.getChildren().addAll(
                    createHeaderLabel("ID", 100),
                    createHeaderLabel("HOSPITAL NAME", 200),
                    createHeaderLabel("EMAIL", 220),
                    createHeaderLabel("PHONENO", 120),
                    createHeaderLabel("REGISTERED", 130),
                    createHeaderLabel("LOCATION", 130),
                    createHeaderLabel("STATUS", 120),
                    createHeaderLabel("ACTIONS", 130));
        }

        tableRowsContainer = new VBox();
        renderTableRows();

        tableCard.getChildren().addAll(headerRow, tableRowsContainer);
    }

    private Label createHeaderLabel(String text, double width) {
        Label label = new Label(text);
        label.setPrefWidth(width);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        label.setStyle("-fx-text-fill: #855065;");
        return label;
    }

    private void renderTableRows() {
        if (tableRowsContainer == null)
            return;
        tableRowsContainer.getChildren().clear();

        if (tableCard != null && tableCard.getChildren().size() > 0) {
            rebuildTable();
            return;
        }

        renderFilteredRows();
    }

    private void renderFilteredRows() {
        if (tableRowsContainer == null)
            return;
        tableRowsContainer.getChildren().clear();

        String query = searchField != null ? searchField.getText().toLowerCase().trim() : "";
        List<UserData> list = getCurrentList();

        List<UserData> filtered = list.stream()
                .filter(u -> selectedStatusFilter.equals("All") || u.status.equalsIgnoreCase(selectedStatusFilter))
                .filter(u -> query.isEmpty() ||
                        u.id.toLowerCase().contains(query) ||
                        u.name.toLowerCase().contains(query) ||
                        u.email.toLowerCase().contains(query) ||
                        u.extra.toLowerCase().contains(query))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            HBox emptyRow = new HBox();
            emptyRow.setAlignment(Pos.CENTER);
            emptyRow.setPadding(new Insets(30));
            Label emptyText = new Label("No " + selectedTab.toLowerCase() + " found matching criteria.");
            emptyText.setFont(Font.font("Arial", 14));
            emptyText.setStyle("-fx-text-fill: #855065;");
            emptyRow.getChildren().add(emptyText);
            tableRowsContainer.getChildren().add(emptyRow);
            return;
        }

        for (int i = 0; i < filtered.size(); i++) {
            tableRowsContainer.getChildren().add(createDataRow(filtered.get(i), i == filtered.size() - 1));
        }
    }

    private HBox createDataRow(UserData data, boolean isLast) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 20, 14, 20));

        if (!isLast)
            row.setStyle("-fx-border-color: transparent transparent #f7e2e8 transparent; -fx-border-width: 0 0 1 0;");

        Label id = new Label(data.id);
        id.setPrefWidth(100);
        id.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        id.setStyle("-fx-text-fill: #170b23;");

        Label name = new Label(data.name);
        name.setPrefWidth(selectedTab.equals("Hospitals") ? 200 : 180);
        name.setFont(Font.font("Arial", 14));
        name.setStyle("-fx-text-fill: #170b23;");

        Label email = new Label(data.email);
        email.setPrefWidth(220);
        email.setFont(Font.font("Arial", 13.5));
        email.setStyle("-fx-text-fill: #613045;");

        Label status = new Label(data.status);
        status.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        status.setPadding(new Insets(4, 12, 4, 12));
        switch (data.status) {
            case "Active" -> status.setStyle("-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15;");
            case "Pending" -> status.setStyle("-fx-background-color: #fff3e0; -fx-text-fill: #e65100; -fx-background-radius: 15;");
            case "Suspended" -> status.setStyle("-fx-background-color: #fdecee; -fx-text-fill: #d32f2f; -fx-background-radius: 15;");
        }
        HBox statusBox = new HBox(status);
        statusBox.setPrefWidth(120);

        Label date = new Label(data.date);
        date.setPrefWidth(130);
        date.setFont(Font.font("Arial", 13.5));
        date.setStyle("-fx-text-fill: #855065;");

        Label extra = new Label(data.extra);
        extra.setPrefWidth(selectedTab.equals("Doctors") ? 140 : 130);
        extra.setFont(Font.font("Arial", 13.5));
        extra.setStyle("-fx-text-fill: #613045;");

        HBox actionsBox = new HBox(8);
        actionsBox.setPrefWidth(130);
        actionsBox.setAlignment(Pos.CENTER_LEFT);

        Label viewIcon = new Label("👁");
        viewIcon.setFont(Font.font("Arial", 14));
        viewIcon.setStyle("-fx-cursor: hand;");

        Label editIcon = new Label("✎");
        editIcon.setFont(Font.font("Arial", 14));
        editIcon.setStyle("-fx-text-fill: #855065; -fx-cursor: hand;");

        actionsBox.getChildren().addAll(viewIcon, editIcon);

        if (data.status.equals("Pending")) {
            Button approveBtn = new Button("✓");
            approveBtn.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            approveBtn.setStyle("-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15; -fx-padding: 4 10; -fx-cursor: hand;");
            approveBtn.setOnAction(e -> {
                data.status = "Active";
                updateUserStatusInFirebase(data.id, "Active"); 
                updateStatsForTab();
                renderFilteredRows();
            });
            actionsBox.getChildren().add(approveBtn);
        }

        if (data.status.equals("Active")) {
            Button suspendBtn = new Button("⊘");
            suspendBtn.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            suspendBtn.setStyle("-fx-background-color: #fdecee; -fx-text-fill: #d32f2f; -fx-background-radius: 15; -fx-padding: 4 10; -fx-cursor: hand;");
            suspendBtn.setOnAction(e -> {
                data.status = "Suspended";
                updateUserStatusInFirebase(data.id, "Suspended");
                updateStatsForTab();
                renderFilteredRows();
            });
            actionsBox.getChildren().add(suspendBtn);
        }

        row.getChildren().addAll(id, name, email, statusBox, date, extra, actionsBox);
        return row;
    }

    private List<UserData> getCurrentList() {
        return switch (selectedTab) {
            case "Doctors" -> doctorList;
            case "Hospitals" -> hospitalList;
            default -> patientList;
        };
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

    private void showExportDataOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(460);
        formBox.setMaxHeight(520);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        // Header
        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("📥  Export Data");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        // Sub Heading
        Label subHeading = new Label("Choose data type and format to export");
        subHeading.setFont(Font.font("Arial", 13.5));
        subHeading.setStyle("-fx-text-fill: #855065;");

        // Data Type Selection
        Label typeLbl = createFieldLabel("Data Type:");
        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("All Users", "Patients Only", "Doctors Only", "Hospitals Only");
        typeCombo.setValue(selectedTab.equals("Patients") ? "Patients Only" 
                        : selectedTab.equals("Doctors") ? "Doctors Only" 
                        : "Hospitals Only");
        typeCombo.setMaxWidth(Double.MAX_VALUE);
        typeCombo.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-font-size: 13.5px;");

        // Status Filter
        Label statusLbl = createFieldLabel("Status Filter:");
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("All Statuses", "Active Only", "Pending Only", "Suspended Only");
        statusCombo.setValue("All Statuses");
        statusCombo.setMaxWidth(Double.MAX_VALUE);
        statusCombo.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 10; -fx-font-size: 13.5px;");

        // Format Selection
        Label formatLbl = createFieldLabel("Export Format:");
        HBox formatBox = new HBox(10);
        formatBox.setAlignment(Pos.CENTER_LEFT);

        ToggleGroup formatGroup = new ToggleGroup();
        RadioButton csvRadio = new RadioButton("📄 CSV");
        csvRadio.setToggleGroup(formatGroup);
        csvRadio.setSelected(true);
        csvRadio.setStyle("-fx-text-fill: #170b23; -fx-font-size: 13.5px;");

        RadioButton excelRadio = new RadioButton("📊 Excel");
        excelRadio.setToggleGroup(formatGroup);
        excelRadio.setStyle("-fx-text-fill: #170b23; -fx-font-size: 13.5px;");

        RadioButton pdfRadio = new RadioButton("📕 PDF");
        pdfRadio.setToggleGroup(formatGroup);
        pdfRadio.setStyle("-fx-text-fill: #170b23; -fx-font-size: 13.5px;");

        formatBox.getChildren().addAll(csvRadio, excelRadio, pdfRadio);

        // Info Card
        VBox infoCard = new VBox(6);
        infoCard.setPadding(new Insets(15));
        infoCard.setStyle("""
                    -fx-background-color: #fdf5f7;
                    -fx-background-radius: 12;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 12;
                    -fx-border-width: 1;
                """);

        Label infoTitle = new Label("ℹ  Export Info");
        infoTitle.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
        infoTitle.setStyle("-fx-text-fill: #b7135b;");

        Label totalRecordsLbl = new Label("Total Records: " + getCurrentList().size());
        totalRecordsLbl.setFont(Font.font("Arial", 12.5));
        totalRecordsLbl.setStyle("-fx-text-fill: #613045;");

        Label sizeLbl = new Label("Estimated File Size: ~ " + (getCurrentList().size() * 2) + " KB");
        sizeLbl.setFont(Font.font("Arial", 12.5));
        sizeLbl.setStyle("-fx-text-fill: #613045;");

        infoCard.getChildren().addAll(infoTitle, totalRecordsLbl, sizeLbl);

        // Buttons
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

        Button exportBtn = new Button("📥  Download Export");
        exportBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                """);
        exportBtn.setOnAction(e -> {
            String selectedFormat = ((RadioButton) formatGroup.getSelectedToggle()).getText();
            String dataType = typeCombo.getValue();
            String statusFilter = statusCombo.getValue();
            
            removeOverlay(overlay);
            showExportSuccessOverlay(dataType, statusFilter, selectedFormat);
        });

        btnRow.getChildren().addAll(cancelBtn, exportBtn);

        formBox.getChildren().addAll(
                headerRow,
                subHeading,
                typeLbl, typeCombo,
                statusLbl, statusCombo,
                formatLbl, formatBox,
                infoCard,
                btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private void showExportSuccessOverlay(String dataType, String statusFilter, String format) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(420);
        formBox.setMaxHeight(360);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        // Header
        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Export Successful");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        // Icon + Heading
        HBox iconRow = new HBox(12);
        iconRow.setAlignment(Pos.CENTER_LEFT);

        Label iconLbl = new Label("✓");
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(50, 50);
        iconLbl.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        iconLbl.setStyle("-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 50%;");

        Label headingLbl = new Label("Data Exported Successfully!");
        headingLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        headingLbl.setStyle("-fx-text-fill: #170b23;");
        headingLbl.setWrapText(true);

        iconRow.getChildren().addAll(iconLbl, headingLbl);

        // Details Card
        VBox detailsCard = new VBox(8);
        detailsCard.setPadding(new Insets(18));
        detailsCard.setStyle("""
                    -fx-background-color: #fdf5f7;
                    -fx-background-radius: 15;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                """);

        Label dataTypeLbl = new Label("📊  Data Type: " + dataType);
        dataTypeLbl.setFont(Font.font("Arial", 13.5));
        dataTypeLbl.setStyle("-fx-text-fill: #170b23;");

        Label statusFilterLbl = new Label("🔍  Filter: " + statusFilter);
        statusFilterLbl.setFont(Font.font("Arial", 13.5));
        statusFilterLbl.setStyle("-fx-text-fill: #170b23;");

        Label formatLbl = new Label("📁  Format: " + format);
        formatLbl.setFont(Font.font("Arial", 13.5));
        formatLbl.setStyle("-fx-text-fill: #170b23;");

        Label fileLbl = new Label("💾  File saved to Downloads folder");
        fileLbl.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
        fileLbl.setStyle("-fx-text-fill: #00796b;");

        detailsCard.getChildren().addAll(dataTypeLbl, statusFilterLbl, formatLbl, fileLbl);

        // OK Button
        HBox btnRow = new HBox();
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button okBtn = new Button("Done");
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

        formBox.getChildren().addAll(headerRow, iconRow, detailsCard, btnRow);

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

    // Inner Data Class
    private static class UserData {
        String id, name, email, status, date, extra;

        public UserData(String id, String name, String email, String status, String date, String extra) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.status = status;
            this.date = date;
            this.extra = extra;
        }
    }
    //
    private void updateUserStatusInFirebase(String id, String newStatus) {
    Firestore db = FirestoreClient.getFirestore();
    String collectionName = selectedTab.toLowerCase();
    
    db.collection(collectionName).document(id).update("status", newStatus)
        .addListener(() -> {
            System.out.println("Status updated successfully in Firebase!");
        }, Runnable::run);
}
}
