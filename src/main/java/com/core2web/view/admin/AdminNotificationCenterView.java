package com.core2web.view.admin;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.core2web.view.ScreenSize;

public class AdminNotificationCenterView {

    private Runnable backCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    // Form Fields
    private ComboBox<String> audienceCombo;
    private ComboBox<String> typeCombo;
    private TextField titleField;
    private TextArea messageArea;

    // Sent History
    private VBox historyContainer;
    private List<NotificationData> sentHistory = new ArrayList<>();

    public AdminNotificationCenterView() {
        initSampleHistory();
    }

    private void initSampleHistory() {
        sentHistory.add(new NotificationData("Free anemia screening camp", "All Patients", "2026-08-14 09:30", "Campaign"));
        sentHistory.add(new NotificationData("Update bed availability daily", "Hospitals", "2026-08-13 18:00", "Advisory"));
        sentHistory.add(new NotificationData("Verification documents expiring soon", "Doctors", "2026-08-12 11:15", "Reminder"));
        sentHistory.add(new NotificationData("Emergency drill today", "All Users", "2026-08-10 07:45", "Emergency"));
        sentHistory.add(new NotificationData("New feature: Video consultation", "All Patients", "2026-08-08 14:20", "General"));
    }

    public Scene getNotificationCenterScene(Runnable callBackAction) {
        this.backCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        sidebarContainer = AdminDashboardView.createSidebar("Notification Center", mainRoot);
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
                createComposeNotificationCard(),
                createQuickActionsCard(),
                createSentHistoryCard());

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

        Label title = new Label("Notification Center");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Reach patients, doctors and hospitals with announcements and campaigns.");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");
        subtitle.setWrapText(true);

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private VBox createComposeNotificationCard() {
        VBox card = new VBox(20);
        card.setPadding(new Insets(25, 28, 25, 28));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        VBox headerBox = new VBox(4);
        Label title = new Label("Compose Notification");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Select an audience and message type");
        subtitle.setFont(Font.font("Arial", 13.5));
        subtitle.setStyle("-fx-text-fill: #855065;");

        headerBox.getChildren().addAll(title, subtitle);

        HBox audienceTypeRow = new HBox(20);
        audienceTypeRow.setAlignment(Pos.CENTER_LEFT);

        VBox audienceBox = createLabeledCombo("Audience",
                new String[] { "All Patients", "All Doctors", "All Hospitals", "All Users", "Verified Doctors", "Pending Doctors" },
                "All Patients");
        audienceCombo = (ComboBox<String>) audienceBox.getChildren().get(1);
        HBox.setHgrow(audienceBox, Priority.ALWAYS);

        VBox typeBox = createLabeledCombo("Type",
                new String[] { "General Notification", "Emergency Announcement", "Health Awareness Campaign", "Advisory", "Reminder" },
                "General Notification");
        typeCombo = (ComboBox<String>) typeBox.getChildren().get(1);
        HBox.setHgrow(typeBox, Priority.ALWAYS);

        audienceTypeRow.getChildren().addAll(audienceBox, typeBox);

        VBox titleBox = new VBox(7);
        Label titleLabel = new Label("Title");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        titleLabel.setStyle("-fx-text-fill: #170b23;");

        titleField = new TextField();
        titleField.setPromptText("Free anemia screening camp");
        titleField.setPrefHeight(45);
        titleField.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        titleField.setStyle(getInputStyle(false));
        titleField.setPadding(new Insets(0, 14, 0, 14));
        titleField.focusedProperty().addListener((obs, o, n) -> titleField.setStyle(getInputStyle(n)));

        titleBox.getChildren().addAll(titleLabel, titleField);

        VBox messageBox = new VBox(7);
        Label messageLabel = new Label("Message");
        messageLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        messageLabel.setStyle("-fx-text-fill: #170b23;");

        messageArea = new TextArea();
        messageArea.setPromptText("Write the announcement your users will receive...");
        messageArea.setPrefRowCount(4);
        messageArea.setWrapText(true);
        messageArea.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        messageArea.setStyle(getTextAreaStyle(false));
        messageArea.focusedProperty().addListener((obs, o, n) -> messageArea.setStyle(getTextAreaStyle(n)));

        messageBox.getChildren().addAll(messageLabel, messageArea);

        Button sendBtn = new Button("➤  Send notification");
        sendBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        sendBtn.setPadding(new Insets(11, 25, 11, 25));
        sendBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """);
        sendBtn.setOnMouseEntered(e -> sendBtn.setStyle("""
                    -fx-background-color: #9a0f4e;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                    -fx-effect: dropshadow(gaussian, rgba(183,19,91,0.35), 12, 0, 0, 4);
                """));
        sendBtn.setOnMouseExited(e -> sendBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """));
        sendBtn.setOnAction(e -> sendNotification());

        HBox sendRow = new HBox(sendBtn);
        sendRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(headerBox, audienceTypeRow, titleBox, messageBox, sendRow);
        return card;
    }

    private VBox createLabeledCombo(String labelText, String[] items, String defaultValue) {
        VBox box = new VBox(7);

        Label label = new Label(labelText);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        label.setStyle("-fx-text-fill: #170b23;");

        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll(items);
        combo.setValue(defaultValue);
        combo.setPrefHeight(45);
        combo.setMaxWidth(Double.MAX_VALUE);
        combo.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 12;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 12;
                    -fx-border-width: 1;
                    -fx-font-size: 14px;
                    -fx-font-family: 'Arial';
                    -fx-text-fill: #170b23;
                    -fx-cursor: hand;
                """);

        combo.setOnMouseEntered(e -> combo.setStyle("""
                    -fx-background-color: #fef5f8;
                    -fx-background-radius: 12;
                    -fx-border-color: #b7135b;
                    -fx-border-radius: 12;
                    -fx-border-width: 1;
                    -fx-font-size: 14px;
                    -fx-font-family: 'Arial';
                    -fx-text-fill: #170b23;
                    -fx-cursor: hand;
                """));
        combo.setOnMouseExited(e -> combo.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 12;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 12;
                    -fx-border-width: 1;
                    -fx-font-size: 14px;
                    -fx-font-family: 'Arial';
                    -fx-text-fill: #170b23;
                    -fx-cursor: hand;
                """));

        box.getChildren().addAll(label, combo);
        return box;
    }

    private VBox createQuickActionsCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(25, 28, 25, 28));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        VBox headerBox = new VBox(4);
        Label title = new Label("Quick Actions");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("One-tap broadcasts");
        subtitle.setFont(Font.font("Arial", 13.5));
        subtitle.setStyle("-fx-text-fill: #855065;");

        headerBox.getChildren().addAll(title, subtitle);

        Button generalBtn = createQuickActionButton("➤", "General Notification", false);
        generalBtn.setOnAction(e -> {
            typeCombo.setValue("General Notification");
            titleField.requestFocus();
        });

        Button emergencyBtn = createQuickActionButton("🚨", "Emergency Announcement", false);
        emergencyBtn.setOnAction(e -> {
            typeCombo.setValue("Emergency Announcement");
            titleField.requestFocus();
        });

        Button campaignBtn = createQuickActionButton("✨", "Health Awareness Campaign", false);
        campaignBtn.setOnAction(e -> {
            typeCombo.setValue("Health Awareness Campaign");
            titleField.requestFocus();
        });

        Button draftBtn = createQuickActionButton("📢", "Save as draft", true);
        draftBtn.setOnAction(e -> saveDraft());

        card.getChildren().addAll(headerBox, generalBtn, emergencyBtn, campaignBtn, draftBtn);
        return card;
    }

    private Button createQuickActionButton(String icon, String text, boolean filled) {
        Button btn = new Button(icon + "   " + text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(48);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        btn.setPadding(new Insets(0, 22, 0, 22));

        if (filled) {
            btn.setStyle("""
                        -fx-background-color: #fdeef4;
                        -fx-text-fill: #170b23;
                        -fx-background-radius: 12;
                        -fx-border-color: #f3c2cd;
                        -fx-border-radius: 12;
                        -fx-border-width: 1;
                        -fx-cursor: hand;
                    """);
            btn.setOnMouseEntered(e -> btn.setStyle("""
                        -fx-background-color: #fad8e8;
                        -fx-text-fill: #170b23;
                        -fx-background-radius: 12;
                        -fx-border-color: #b7135b;
                        -fx-border-radius: 12;
                        -fx-border-width: 1;
                        -fx-cursor: hand;
                    """));
            btn.setOnMouseExited(e -> btn.setStyle("""
                        -fx-background-color: #fdeef4;
                        -fx-text-fill: #170b23;
                        -fx-background-radius: 12;
                        -fx-border-color: #f3c2cd;
                        -fx-border-radius: 12;
                        -fx-border-width: 1;
                        -fx-cursor: hand;
                    """));
        } else {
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
                        -fx-background-color: #fef5f8;
                        -fx-text-fill: #170b23;
                        -fx-background-radius: 12;
                        -fx-border-color: #b7135b;
                        -fx-border-radius: 12;
                        -fx-border-width: 1;
                        -fx-cursor: hand;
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
        }

        return btn;
    }

    private VBox createSentHistoryCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(25, 28, 25, 28));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        VBox headerBox = new VBox(4);
        Label title = new Label("Sent History");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Recently delivered notifications");
        subtitle.setFont(Font.font("Arial", 13.5));
        subtitle.setStyle("-fx-text-fill: #855065;");

        headerBox.getChildren().addAll(title, subtitle);

        historyContainer = new VBox();
        renderHistory();

        card.getChildren().addAll(headerBox, historyContainer);
        return card;
    }

    private void renderHistory() {
        if (historyContainer == null)
            return;
        historyContainer.getChildren().clear();

        for (int i = 0; i < sentHistory.size(); i++) {
            historyContainer.getChildren().add(createHistoryRow(sentHistory.get(i), i == sentHistory.size() - 1));
        }
    }

    private HBox createHistoryRow(NotificationData data, boolean isLast) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(15, 5, 15, 5));

        if (!isLast) {
            row.setStyle("-fx-border-color: transparent transparent #f5d0da transparent; -fx-border-width: 0 0 1 0;");
        }

        VBox infoBox = new VBox(4);

        Label titleLabel = new Label(data.title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14.5));
        titleLabel.setStyle("-fx-text-fill: #170b23;");

        Label metaLabel = new Label(data.audience + " · " + data.timestamp);
        metaLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        metaLabel.setStyle("-fx-text-fill: #855065;");

        infoBox.getChildren().addAll(titleLabel, metaLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label typeBadge = new Label(data.type);
        typeBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        typeBadge.setPadding(new Insets(5, 16, 5, 16));
        typeBadge.setStyle(getTypeBadgeStyle(data.type));

        row.getChildren().addAll(infoBox, spacer, typeBadge);
        return row;
    }

    private String getTypeBadgeStyle(String type) {
        return "-fx-background-color: #fdeef4; -fx-text-fill: #b7135b; -fx-background-radius: 15;";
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

    private String getTextAreaStyle(boolean focused) {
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
                    -fx-control-inner-background: #ffffff;
                    -fx-font-size: 14px;
                    -fx-font-family: 'Arial';
                """.formatted(border, width);
    }

    // ✅ FIXED: Send Notification now uses OVERLAY
    private void sendNotification() {
        String title = titleField.getText().trim();
        String message = messageArea.getText().trim();

        if (title.isEmpty() || message.isEmpty()) {
            showWarningOverlay("Missing Information",
                    "Please enter both title and message before sending.");
            return;
        }

        String audience = audienceCombo.getValue();
        String type = typeCombo.getValue();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        String shortType = switch (type) {
            case "General Notification" -> "General";
            case "Emergency Announcement" -> "Emergency";
            case "Health Awareness Campaign" -> "Campaign";
            case "Advisory" -> "Advisory";
            case "Reminder" -> "Reminder";
            default -> "General";
        };

        sentHistory.add(0, new NotificationData(title, audience, timestamp, shortType));
        renderHistory();

        titleField.clear();
        messageArea.clear();

        showSuccessOverlay("Notification Sent Successfully!",
                "Your notification has been delivered to " + audience + ".");
    }

    // ✅ FIXED: Save Draft now uses OVERLAY
    private void saveDraft() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showWarningOverlay("Empty Draft",
                    "Please enter at least a title before saving as draft.");
            return;
        }
        showSuccessOverlay("Draft Saved Successfully!",
                "Your draft has been saved. You can access it later from Drafts section.");
    }

    private static class NotificationData {
        String title;
        String audience;
        String timestamp;
        String type;

        public NotificationData(String title, String audience, String timestamp, String type) {
            this.title = title;
            this.audience = audience;
            this.timestamp = timestamp;
            this.type = type;
        }
    }
}
