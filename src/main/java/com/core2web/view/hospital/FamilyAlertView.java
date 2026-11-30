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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.core2web.view.ScreenSize;
import com.core2web.model.user.UserSession;
import com.core2web.view.hospital.TopBarOverlays;

public class FamilyAlertView {

    private Runnable backToDashboardCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    private VBox contactsContainer;
    private VBox alertHistoryContainer;

    private TextField patientField;
    private TextField roomField;
    private ComboBox<String> statusDropdown;
    private TextField doctorField;
    private TextArea messageArea;

    private List<ContactData> contactsList = new ArrayList<>();
    private List<AlertHistoryData> alertHistoryList = new ArrayList<>();

    public FamilyAlertView() {
        initSampleData();
    }

    private void initSampleData() {
        contactsList.add(new ContactData("Rajesh Sharma", "Husband", "+91 98400 99001", true));
        contactsList.add(new ContactData("Sudha Sharma", "Mother", "+91 98400 99002", false));

        alertHistoryList.add(new AlertHistoryData(
                "09:12 AM",
                "Emergency admission — Priya Sharma. Room ER-3. Dr. Preethi Shetty attending.",
                "Delivered"));
        alertHistoryList.add(new AlertHistoryData(
                "08:58 AM",
                "Ambulance KA-01-9234 dispatched. ETA 8 min. Apollo Women's Hospital, Bengaluru.",
                "Delivered"));
    }

    public Scene getFamilyAlertScene(Runnable callBackAction) {
        this.backToDashboardCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        // ✅ 1. Common Sidebar Navigation
        sidebarContainer = HospitalSidebar.build(
            HospitalSidebar.ActivePage.FAMILY_ALERT,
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
                createTwoColumnSection());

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

        Label title = new Label("Family Alert System");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Notify emergency contacts during critical events");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private HBox createTwoColumnSection() {
        HBox row = new HBox(20);

        VBox leftColumn = new VBox(20);
        leftColumn.getChildren().addAll(
                createEmergencyContactsCard(),
                createSendAlertCard());

        VBox rightColumn = new VBox(20);
        rightColumn.getChildren().add(createAlertHistoryCard());

        HBox.setHgrow(leftColumn, Priority.ALWAYS);
        HBox.setHgrow(rightColumn, Priority.ALWAYS);

        row.getChildren().addAll(leftColumn, rightColumn);
        return row;
    }

    private VBox createEmergencyContactsCard() {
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

        Label title = new Label("Emergency Contacts — Priya Sharma");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill: #170b23;");

        contactsContainer = new VBox(10);
        renderContacts();

        Button addContactBtn = new Button("+ Add Contact");
        addContactBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13.5));
        addContactBtn.setStyle("""
                    -fx-background-color: transparent;
                    -fx-text-fill: #b7135b;
                    -fx-cursor: hand;
                    -fx-padding: 5 0 5 0;
                """);
        addContactBtn.setOnAction(e -> openAddContactOverlay());

        card.getChildren().addAll(title, contactsContainer, addContactBtn);
        return card;
    }

    private void renderContacts() {
        if (contactsContainer == null)
            return;
        contactsContainer.getChildren().clear();

        for (ContactData c : contactsList) {
            HBox row = createContactRow(c);
            contactsContainer.getChildren().add(row);
        }
    }

    private HBox createContactRow(ContactData c) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 18, 14, 18));
        row.setStyle("""
                    -fx-background-color: #fafafa;
                    -fx-background-radius: 14;
                """);

        VBox infoBox = new VBox(3);

        HBox nameRow = new HBox(6);
        nameRow.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(c.name);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        nameRow.getChildren().add(nameLabel);

        if (c.isPrimary) {
            Label primaryBadge = new Label("(Primary)");
            primaryBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            primaryBadge.setStyle("-fx-text-fill: #b7135b;");
            nameRow.getChildren().add(primaryBadge);
        }

        Label detailsLabel = new Label(c.relation + " · " + c.phone);
        detailsLabel.setFont(Font.font("Arial", 13));
        detailsLabel.setStyle("-fx-text-fill: #855065;");

        infoBox.getChildren().addAll(nameRow, detailsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label editIcon = new Label("✎");
        editIcon.setFont(Font.font("Arial", 15));
        editIcon.setStyle("-fx-text-fill: #855065; -fx-cursor: hand; -fx-padding: 0 8 0 8;");
        editIcon.setOnMouseClicked(e -> openEditContactOverlay(c));

        Label deleteIcon = new Label("🗑");
        deleteIcon.setFont(Font.font("Arial", 15));
        deleteIcon.setStyle("-fx-text-fill: #855065; -fx-cursor: hand; -fx-padding: 0 5 0 5;");
        deleteIcon.setOnMouseClicked(e -> openDeleteConfirmOverlay(c));

        row.getChildren().addAll(infoBox, spacer, editIcon, deleteIcon);
        return row;
    }

    private VBox createSendAlertCard() {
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

        Label title = new Label("Send Emergency Alert");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill: #170b23;");

        HBox row1 = new HBox(15);
        VBox patientBox = createFieldBox("Patient", "Priya Sharma");
        patientField = (TextField) ((VBox) patientBox).getChildren().get(1);

        VBox roomBox = createFieldBox("Room No.", "ER-3");
        roomField = (TextField) ((VBox) roomBox).getChildren().get(1);

        HBox.setHgrow(patientBox, Priority.ALWAYS);
        HBox.setHgrow(roomBox, Priority.ALWAYS);
        row1.getChildren().addAll(patientBox, roomBox);

        HBox row2 = new HBox(15);

        VBox statusBox = new VBox(5);
        Label statusLbl = new Label("Emergency Status");
        statusLbl.setFont(Font.font("Arial", 12.5));
        statusLbl.setStyle("-fx-text-fill: #855065;");

        statusDropdown = new ComboBox<>();
        statusDropdown.getItems().addAll("Critical", "Serious", "Stable", "Recovery");
        statusDropdown.setValue("Critical");
        statusDropdown.setMaxWidth(Double.MAX_VALUE);
        statusDropdown.setStyle("""
                    -fx-background-color: #fafafa;
                    -fx-background-radius: 10;
                    -fx-border-color: transparent;
                    -fx-font-size: 13.5px;
                """);
        statusBox.getChildren().addAll(statusLbl, statusDropdown);

        VBox doctorBox = createFieldBox("Doctor", "Dr. Preethi Shetty");
        doctorField = (TextField) ((VBox) doctorBox).getChildren().get(1);

        HBox.setHgrow(statusBox, Priority.ALWAYS);
        HBox.setHgrow(doctorBox, Priority.ALWAYS);
        row2.getChildren().addAll(statusBox, doctorBox);

        messageArea = new TextArea();
        messageArea.setPromptText("Additional message to family...");
        messageArea.setPrefRowCount(2);
        messageArea.setWrapText(true);
        messageArea.setStyle("""
                    -fx-background-color: #fafafa;
                    -fx-background-radius: 10;
                    -fx-border-color: transparent;
                    -fx-font-size: 13.5px;
                    -fx-prompt-text-fill: #a87d90;
                """);

        HBox btnRow = new HBox(12);

        Button sendBtn = new Button("⬈  Send Alert");
        sendBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        sendBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-padding: 10 22 10 22;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """);
        sendBtn.setOnAction(e -> sendAlert());

        Button locationBtn = new Button("📍  Share Location");
        locationBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        locationBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #170b23;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 25;
                    -fx-background-radius: 25;
                    -fx-padding: 10 22 10 22;
                    -fx-cursor: hand;
                """);
        locationBtn.setOnAction(e -> shareLocation());

        btnRow.getChildren().addAll(sendBtn, locationBtn);

        card.getChildren().addAll(title, row1, row2, messageArea, btnRow);
        return card;
    }

    private VBox createFieldBox(String labelText, String defaultValue) {
        VBox box = new VBox(5);

        Label lbl = new Label(labelText);
        lbl.setFont(Font.font("Arial", 12.5));
        lbl.setStyle("-fx-text-fill: #855065;");

        TextField field = new TextField(defaultValue);
        field.setStyle("""
                    -fx-background-color: #fafafa;
                    -fx-background-radius: 10;
                    -fx-border-color: transparent;
                    -fx-font-size: 13.5px;
                    -fx-padding: 8 12 8 12;
                """);

        box.getChildren().addAll(lbl, field);
        return box;
    }

    private void sendAlert() {
        String patient = patientField.getText().trim();
        String room = roomField.getText().trim();
        String status = statusDropdown.getValue();
        String doctor = doctorField.getText().trim();
        String message = messageArea.getText().trim();

        if (patient.isEmpty() || room.isEmpty()) {
            showWarningOverlay("Missing Details", "Please fill Patient and Room details!");
            return;
        }

        String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
        String alertMsg = "🚨 " + status.toUpperCase() + " — " + patient + ". Room " + room + ". " + doctor + " attending.";
        if (!message.isEmpty()) {
            alertMsg += " Note: " + message;
        }

        alertHistoryList.add(0, new AlertHistoryData(currentTime, alertMsg, "Delivered"));
        renderAlertHistory();

        messageArea.clear();

        showSuccessOverlay(
                "Alert Sent Successfully!",
                "Emergency Alert Delivered",
                "Notification delivered to all emergency contacts of " + patient + ".",
                "🚨");
    }

    private void shareLocation() {
        String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
        alertHistoryList.add(0, new AlertHistoryData(
                currentTime,
                "📍 Hospital location shared with family: Apollo Women's Hospital, Bengaluru.",
                "Delivered"));
        renderAlertHistory();

        showSuccessOverlay(
                "Location Shared",
                "Location Successfully Shared!",
                "Hospital location has been sent to all emergency contacts.",
                "📍");
    }

    private VBox createAlertHistoryCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(22));
        card.setPrefHeight(650);
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        Label title = new Label("Alert History");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill: #170b23;");

        alertHistoryContainer = new VBox(12);
        renderAlertHistory();

        ScrollPane scroll = new ScrollPane(alertHistoryContainer);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        card.getChildren().addAll(title, scroll);
        return card;
    }

    private void renderAlertHistory() {
        if (alertHistoryContainer == null)
            return;
        alertHistoryContainer.getChildren().clear();

        for (AlertHistoryData a : alertHistoryList) {
            VBox alertBox = createAlertHistoryRow(a);
            alertHistoryContainer.getChildren().add(alertBox);
        }
    }

    private VBox createAlertHistoryRow(AlertHistoryData a) {
        VBox box = new VBox(6);
        box.setPadding(new Insets(14, 16, 14, 16));
        box.setStyle("""
                    -fx-background-color: #e8f7f4;
                    -fx-background-radius: 14;
                """);

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label timeLabel = new Label(a.time);
        timeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        timeLabel.setStyle("-fx-text-fill: #613045;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label(a.status);
        statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        statusBadge.setPadding(new Insets(4, 12, 4, 12));
        statusBadge.setStyle("""
                    -fx-background-color: #d0f0eb;
                    -fx-text-fill: #00796b;
                    -fx-background-radius: 15;
                """);

        topRow.getChildren().addAll(timeLabel, spacer, statusBadge);

        Label messageLabel = new Label(a.message);
        messageLabel.setFont(Font.font("Arial", 13.5));
        messageLabel.setStyle("-fx-text-fill: #170b23;");
        messageLabel.setWrapText(true);

        box.getChildren().addAll(topRow, messageLabel);
        return box;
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

    private void showSuccessOverlay(String windowTitle, String heading, String content, String icon) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(420);
        formBox.setMaxHeight(350);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label(windowTitle);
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

        Label iconLbl = new Label(icon);
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(50, 50);
        iconLbl.setFont(Font.font("Arial", 22));
        iconLbl.setStyle("-fx-background-color: #fce4ec; -fx-background-radius: 50%;");

        Label headingLbl = new Label(heading);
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

        Label contentLbl = new Label(content);
        contentLbl.setFont(Font.font("Arial", 13.5));
        contentLbl.setStyle("-fx-text-fill: #170b23;");
        contentLbl.setWrapText(true);

        contentCard.getChildren().add(contentLbl);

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

    private void showWarningOverlay(String heading, String content) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(400);
        formBox.setMaxHeight(280);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("⚠ Warning");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #e65100;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label headingLbl = new Label(heading);
        headingLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        headingLbl.setStyle("-fx-text-fill: #170b23;");

        Label contentLbl = new Label(content);
        contentLbl.setFont(Font.font("Arial", 13.5));
        contentLbl.setStyle("-fx-text-fill: #855065;");
        contentLbl.setWrapText(true);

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
                """);
        okBtn.setOnAction(e -> removeOverlay(overlay));

        btnRow.getChildren().add(okBtn);

        formBox.getChildren().addAll(headerRow, headingLbl, contentLbl, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private void openAddContactOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(12);
        formBox.setPadding(new Insets(28));
        formBox.setMaxWidth(420);
        formBox.setMaxHeight(500);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Add New Contact");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label nameLbl = createFieldLabel("Full Name:");
        TextField nameInput = createStyledTextField("Enter full name");

        Label relationLbl = createFieldLabel("Relation:");
        TextField relationInput = createStyledTextField("e.g. Father, Sister");

        Label phoneLbl = createFieldLabel("Phone Number:");
        TextField phoneInput = createStyledTextField("+91 98400 00000");

        CheckBox primaryCheck = new CheckBox("Mark as Primary Contact");
        primaryCheck.setStyle("-fx-text-fill: #613045; -fx-font-size: 13px;");
        primaryCheck.setPadding(new Insets(5, 0, 5, 0));

        HBox buttonsRow = new HBox(12);
        buttonsRow.setAlignment(Pos.CENTER_RIGHT);
        buttonsRow.setPadding(new Insets(10, 0, 0, 0));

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

        Button saveBtn = new Button("Add Contact");
        saveBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                """);
        saveBtn.setOnAction(e -> {
            if (nameInput.getText().trim().isEmpty() || phoneInput.getText().trim().isEmpty()) {
                removeOverlay(overlay);
                showWarningOverlay("Missing Fields", "Name and Phone are required.");
                return;
            }

            if (primaryCheck.isSelected()) {
                for (ContactData c : contactsList)
                    c.isPrimary = false;
            }

            contactsList.add(new ContactData(
                    nameInput.getText().trim(),
                    relationInput.getText().trim().isEmpty() ? "Family" : relationInput.getText().trim(),
                    phoneInput.getText().trim(),
                    primaryCheck.isSelected()));
            renderContacts();
            removeOverlay(overlay);
        });

        buttonsRow.getChildren().addAll(cancelBtn, saveBtn);

        formBox.getChildren().addAll(
                headerRow,
                nameLbl, nameInput,
                relationLbl, relationInput,
                phoneLbl, phoneInput,
                primaryCheck,
                buttonsRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private void openEditContactOverlay(ContactData c) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(12);
        formBox.setPadding(new Insets(28));
        formBox.setMaxWidth(420);
        formBox.setMaxHeight(500);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Edit Contact");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label nameLbl = createFieldLabel("Full Name:");
        TextField nameInput = createStyledTextField("Enter full name");
        nameInput.setText(c.name);

        Label relationLbl = createFieldLabel("Relation:");
        TextField relationInput = createStyledTextField("e.g. Father, Sister");
        relationInput.setText(c.relation);

        Label phoneLbl = createFieldLabel("Phone Number:");
        TextField phoneInput = createStyledTextField("+91 98400 00000");
        phoneInput.setText(c.phone);

        CheckBox primaryCheck = new CheckBox("Mark as Primary Contact");
        primaryCheck.setSelected(c.isPrimary);
        primaryCheck.setStyle("-fx-text-fill: #613045; -fx-font-size: 13px;");
        primaryCheck.setPadding(new Insets(5, 0, 5, 0));

        HBox buttonsRow = new HBox(12);
        buttonsRow.setAlignment(Pos.CENTER_RIGHT);
        buttonsRow.setPadding(new Insets(10, 0, 0, 0));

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

        Button saveBtn = new Button("Update Contact");
        saveBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                """);
        saveBtn.setOnAction(e -> {
            c.name = nameInput.getText().trim();
            c.relation = relationInput.getText().trim();
            c.phone = phoneInput.getText().trim();

            if (primaryCheck.isSelected()) {
                for (ContactData other : contactsList)
                    other.isPrimary = false;
                c.isPrimary = true;
            } else {
                c.isPrimary = false;
            }

            renderContacts();
            removeOverlay(overlay);
        });

        buttonsRow.getChildren().addAll(cancelBtn, saveBtn);

        formBox.getChildren().addAll(
                headerRow,
                nameLbl, nameInput,
                relationLbl, relationInput,
                phoneLbl, phoneInput,
                primaryCheck,
                buttonsRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private void openDeleteConfirmOverlay(ContactData c) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(400);
        formBox.setMaxHeight(280);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Delete Contact");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: #d32f2f;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label heading = new Label("Delete " + c.name + "?");
        heading.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        heading.setStyle("-fx-text-fill: #170b23;");

        Label content = new Label("Are you sure you want to remove this contact? This action cannot be undone.");
        content.setFont(Font.font("Arial", 13.5));
        content.setStyle("-fx-text-fill: #855065;");
        content.setWrapText(true);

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

        Button deleteBtn = new Button("🗑 Delete");
        deleteBtn.setStyle("""
                    -fx-background-color: #d32f2f;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                """);
        deleteBtn.setOnAction(e -> {
            contactsList.remove(c);
            renderContacts();
            removeOverlay(overlay);
        });

        btnRow.getChildren().addAll(cancelBtn, deleteBtn);

        formBox.getChildren().addAll(headerRow, heading, content, btnRow);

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

    private static class ContactData {
        String name;
        String relation;
        String phone;
        boolean isPrimary;

        public ContactData(String name, String relation, String phone, boolean isPrimary) {
            this.name = name;
            this.relation = relation;
            this.phone = phone;
            this.isPrimary = isPrimary;
        }
    }

    private static class AlertHistoryData {
        String time;
        String message;
        String status;

        public AlertHistoryData(String time, String message, String status) {
            this.time = time;
            this.message = message;
            this.status = status;
        }
    }
}
