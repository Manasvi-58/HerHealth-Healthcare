package com.core2web.view.admin;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.core2web.view.ScreenSize;

public class AdminSystemSettingsView {

    private Runnable backCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    // Master Data Lists
    private List<String> diseaseCategories = new ArrayList<>();
    private List<String> departments = new ArrayList<>();
    private List<String> bloodGroups = new ArrayList<>();
    private List<String> cities = new ArrayList<>();
    private List<String> emergencyTypes = new ArrayList<>();

    // Card containers for re-rendering
    private FlowPane diseasePillsPane;
    private FlowPane departmentPillsPane;
    private FlowPane bloodGroupPillsPane;
    private FlowPane cityPillsPane;
    private FlowPane emergencyPillsPane;

    // Count Labels
    private Label diseaseCountLabel;
    private Label departmentCountLabel;
    private Label bloodGroupCountLabel;
    private Label cityCountLabel;
    private Label emergencyCountLabel;

    public AdminSystemSettingsView() {
        initSampleData();
    }

    private void initSampleData() {
        diseaseCategories.addAll(Arrays.asList("PCOS", "PCOD", "Thyroid", "Anemia", "Endometriosis", "Pregnancy Care"));
        departments.addAll(Arrays.asList("Gynecology", "Obstetrics", "Endocrinology", "Dermatology", "Nutrition", "Pathology"));
        bloodGroups.addAll(Arrays.asList("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"));
        cities.addAll(Arrays.asList("Pune", "Mumbai", "Nashik", "Nagpur", "Thane", "Kolhapur", "Solapur"));
        emergencyTypes.addAll(Arrays.asList("Blood Requirement", "Ambulance", "Maternity Emergency", "ICU Bed", "General Emergency"));
    }

    public Scene getSystemSettingsScene(Runnable callBackAction) {
        this.backCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        sidebarContainer = AdminDashboardView.createSidebar("System Settings", mainRoot);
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
                createManageCard("Manage Disease Categories", diseaseCategories, "Add to Disease Categories", "disease"),
                createManageCard("Manage Departments", departments, "Add to Departments", "department"),
                createManageCard("Manage Blood Groups", bloodGroups, "Add to Blood Groups", "blood"),
                createManageCard("Manage Cities", cities, "Add to Cities", "city"),
                createManageCard("Manage Emergency Types", emergencyTypes, "Add to Emergency Types", "emergency"));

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
    private VBox createHeaderSection() {
        VBox header = new VBox(6);

        Label title = new Label("System Settings");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Master data used across registrations, appointments and emergency requests.");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");
        subtitle.setWrapText(true);

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private VBox createManageCard(String title, List<String> dataList, String inputPlaceholder, String cardType) {
        VBox card = new VBox(16);
        card.setPadding(new Insets(22, 25, 22, 25));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        VBox headerBox = new VBox(4);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        titleLabel.setStyle("-fx-text-fill: #170b23;");

        Label countLabel = new Label(dataList.size() + " entries");
        countLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
        countLabel.setStyle("-fx-text-fill: #855065;");

        switch (cardType) {
            case "disease" -> diseaseCountLabel = countLabel;
            case "department" -> departmentCountLabel = countLabel;
            case "blood" -> bloodGroupCountLabel = countLabel;
            case "city" -> cityCountLabel = countLabel;
            case "emergency" -> emergencyCountLabel = countLabel;
        }

        headerBox.getChildren().addAll(titleLabel, countLabel);

        FlowPane pillsPane = new FlowPane(10, 10);
        pillsPane.setAlignment(Pos.CENTER_LEFT);

        switch (cardType) {
            case "disease" -> diseasePillsPane = pillsPane;
            case "department" -> departmentPillsPane = pillsPane;
            case "blood" -> bloodGroupPillsPane = pillsPane;
            case "city" -> cityPillsPane = pillsPane;
            case "emergency" -> emergencyPillsPane = pillsPane;
        }

        renderPills(pillsPane, dataList, cardType);

        HBox inputRow = new HBox(12);
        inputRow.setAlignment(Pos.CENTER_LEFT);

        TextField inputField = new TextField();
        inputField.setPromptText(inputPlaceholder);
        inputField.setPrefHeight(45);
        inputField.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        inputField.setStyle(getInputStyle(false));
        inputField.setPadding(new Insets(0, 16, 0, 16));
        inputField.focusedProperty().addListener((obs, o, n) -> inputField.setStyle(getInputStyle(n)));
        HBox.setHgrow(inputField, Priority.ALWAYS);

        Button addBtn = createAddButton(inputField, dataList, cardType);

        inputField.setOnAction(e -> addBtn.fire());

        inputRow.getChildren().addAll(inputField, addBtn);

        card.getChildren().addAll(headerBox, pillsPane, inputRow);
        return card;
    }

    private void renderPills(FlowPane pane, List<String> dataList, String cardType) {
        pane.getChildren().clear();
        for (String item : dataList) {
            pane.getChildren().add(createPill(item, dataList, cardType));
        }
    }

    private HBox createPill(String label, List<String> dataList, String cardType) {
        HBox pill = new HBox(8);
        pill.setAlignment(Pos.CENTER_LEFT);
        pill.setPadding(new Insets(7, 14, 7, 16));
        pill.setStyle("""
                    -fx-background-color: #fdeef4;
                    -fx-background-radius: 20;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 20;
                    -fx-border-width: 1;
                """);

        Label textLabel = new Label(label);
        textLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        textLabel.setStyle("-fx-text-fill: #170b23;");

        Label closeBtn = new Label("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        closeBtn.setStyle("-fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setPadding(new Insets(0, 0, 0, 3));

        closeBtn.setOnMouseClicked(e -> {
            dataList.remove(label);
            refreshCard(cardType);
        });

        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle("-fx-text-fill: #b7135b; -fx-cursor: hand; -fx-font-weight: bold;"));
        closeBtn.setOnMouseExited(e -> closeBtn.setStyle("-fx-text-fill: #855065; -fx-cursor: hand;"));

        pill.setOnMouseEntered(e -> pill.setStyle("""
                    -fx-background-color: #fad8e8;
                    -fx-background-radius: 20;
                    -fx-border-color: #b7135b;
                    -fx-border-radius: 20;
                    -fx-border-width: 1;
                """));
        pill.setOnMouseExited(e -> pill.setStyle("""
                    -fx-background-color: #fdeef4;
                    -fx-background-radius: 20;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 20;
                    -fx-border-width: 1;
                """));

        pill.getChildren().addAll(textLabel, closeBtn);
        return pill;
    }

    // ── Add Button ──
    private Button createAddButton(TextField inputField, List<String> dataList, String cardType) {
        Button btn = new Button("+  Add");
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        btn.setPrefHeight(45);
        btn.setPadding(new Insets(0, 24, 0, 24));
        btn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #170b23;
                    -fx-background-radius: 12;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 12;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """);

        btn.setOnMouseEntered(e -> btn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 12;
                    -fx-border-color: #b7135b;
                    -fx-border-radius: 12;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                    -fx-effect: dropshadow(gaussian, rgba(183,19,91,0.30), 8, 0, 0, 2);
                """));
        btn.setOnMouseExited(e -> btn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #170b23;
                    -fx-background-radius: 12;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 12;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """));

        btn.setOnAction(e -> {
            String newValue = inputField.getText().trim();
            if (newValue.isEmpty()) {
                // ✅ FIXED: Now uses Overlay
                showWarningOverlay("Empty Input", "Please enter a value before adding.");
                return;
            }
            if (dataList.stream().anyMatch(item -> item.equalsIgnoreCase(newValue))) {
                // ✅ FIXED: Now uses Overlay
                showWarningOverlay("Duplicate Entry", "\"" + newValue + "\" already exists in the list.");
                return;
            }
            dataList.add(newValue);
            inputField.clear();
            refreshCard(cardType);
            // ✅ Show success overlay
            showSuccessOverlay("Added Successfully!", "\"" + newValue + "\" has been added to the list.");
        });

        return btn;
    }

    private void refreshCard(String cardType) {
        switch (cardType) {
            case "disease" -> {
                renderPills(diseasePillsPane, diseaseCategories, cardType);
                diseaseCountLabel.setText(diseaseCategories.size() + " entries");
            }
            case "department" -> {
                renderPills(departmentPillsPane, departments, cardType);
                departmentCountLabel.setText(departments.size() + " entries");
            }
            case "blood" -> {
                renderPills(bloodGroupPillsPane, bloodGroups, cardType);
                bloodGroupCountLabel.setText(bloodGroups.size() + " entries");
            }
            case "city" -> {
                renderPills(cityPillsPane, cities, cardType);
                cityCountLabel.setText(cities.size() + " entries");
            }
            case "emergency" -> {
                renderPills(emergencyPillsPane, emergencyTypes, cardType);
                emergencyCountLabel.setText(emergencyTypes.size() + " entries");
            }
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

    private void showWarningOverlay(String heading, String content) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(430);
        formBox.setMaxHeight(320);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        // Header
        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("⚠  Warning");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #e65100;");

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

        Label iconLbl = new Label("⚠");
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(50, 50);
        iconLbl.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        iconLbl.setStyle("-fx-background-color: #fff3e0; -fx-text-fill: #e65100; -fx-background-radius: 50%;");

        Label headingLbl = new Label(heading);
        headingLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        headingLbl.setStyle("-fx-text-fill: #170b23;");
        headingLbl.setWrapText(true);

        iconRow.getChildren().addAll(iconLbl, headingLbl);

        // Content Card
        VBox contentCard = new VBox();
        contentCard.setPadding(new Insets(18));
        contentCard.setStyle("""
                    -fx-background-color: #fff8ee;
                    -fx-background-radius: 15;
                    -fx-border-color: #ffe2cc;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                """);

        Label contentLbl = new Label(content);
        contentLbl.setFont(Font.font("Arial", 13.5));
        contentLbl.setStyle("-fx-text-fill: #170b23;");
        contentLbl.setWrapText(true);

        contentCard.getChildren().add(contentLbl);

        // OK Button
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

    private void showSuccessOverlay(String heading, String content) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(430);
        formBox.setMaxHeight(320);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        // Header
        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Success");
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

        Label headingLbl = new Label(heading);
        headingLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        headingLbl.setStyle("-fx-text-fill: #170b23;");
        headingLbl.setWrapText(true);

        iconRow.getChildren().addAll(iconLbl, headingLbl);

        // Content Card
        VBox contentCard = new VBox();
        contentCard.setPadding(new Insets(18));
        contentCard.setStyle("""
                    -fx-background-color: #fdf5f7;
                    -fx-background-radius: 15;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                """);

        Label contentLbl = new Label(content);
        contentLbl.setFont(Font.font("Arial", 13.5));
        contentLbl.setStyle("-fx-text-fill: #170b23;");
        contentLbl.setWrapText(true);

        contentCard.getChildren().add(contentLbl);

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

        formBox.getChildren().addAll(headerRow, iconRow, contentCard, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private String getInputStyle(boolean focused) {
        String border = focused ? "#b7135b" : "#f3c2cd";
        String width = focused ? "2" : "1";
        return """
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 12;
                    -fx-border-color: %s;
                    -fx-border-radius: 12;
                    -fx-border-width: %s;
                    -fx-text-fill: #170b23;
                    -fx-prompt-text-fill: #a87d90;
                """.formatted(border, width);
    }
}
