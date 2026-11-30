package com.core2web.view.patient;

import com.core2web.controller.patient.FamilyAlertController;
import com.core2web.model.patient.AlertHistory;
import com.core2web.model.patient.FamilyMember;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class FamilyAlertPage {

    private final Runnable backToDashboard;
    private final FamilyAlertController controller;

    private VBox membersContainer;
    private List<FamilyMember> familyMembers;

    private StackPane rootStack;
    private VBox mainContent;
    private ScrollPane mainScroll;

    private final String LIGHT_BG = "#f8dbe3";
    private final String TEXT_DARK = "#170b23";
    private final String TEXT_BODY = "#613045";
    private final String SECTION_HEADER = "#855065";
    private final String BORDER_COLOR = "#f3c2cd";
    private final String ACCENT_DARK = "#3d1f2b";
    private final String ACCENT_PINK = "#b7135b";
    private final String TAKEN_GREEN = "#2e7d32";
    private final String SUCCESS_BG = "#e8f5e9";
    private final String SOS_RED = "#d32f2f";
    private final String SOS_RED_HOVER = "#b71c1c";
    private final String INACTIVE_GRAY = "#9e9e9e";

    private final String CARD_STYLE = "-fx-background-color: #FFFFFF; -fx-background-radius: 18;" +
            "-fx-border-color: #f3c2cd; -fx-border-width: 1.5; -fx-border-radius: 18;" +
            "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.05), 15, 0.1, 0, 4);";

    private final String POPUP_CARD_STYLE = "-fx-background-color: #FFFFFF; -fx-background-radius: 18;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 30, 0, 0, 10);";

    public FamilyAlertPage(Runnable backToDashboard) {
        this.backToDashboard = backToDashboard;
        this.controller = new FamilyAlertController();
        this.familyMembers = new ArrayList<>();
    }

    public VBox getView() {

        rootStack = new StackPane();
        rootStack.setStyle("-fx-background-color: " + LIGHT_BG + ";");

        mainContent = buildMainContent();

        mainScroll = new ScrollPane(mainContent);
        mainScroll.setFitToWidth(true);

        mainScroll.setStyle(
                "-fx-background: " + LIGHT_BG + ";" +
                        "-fx-background-color: " + LIGHT_BG + ";" +
                        "-fx-border-color: transparent;");

        mainScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        mainScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        rootStack.getChildren().add(mainScroll);

        VBox wrapper = new VBox(rootStack);
        wrapper.setFillWidth(true);

        VBox.setVgrow(rootStack, Priority.ALWAYS);

        return wrapper;
    }

    private VBox buildMainContent() {

        VBox content = new VBox(25);

        content.setPadding(new Insets(35, 40, 40, 40));
        content.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        content.setFillWidth(true);
        content.setMaxWidth(Double.MAX_VALUE);

        VBox titleBox = new VBox(5);

        Label title = new Label("♥ Family Alert");
        title.setStyle(
                "-fx-font-size: 32px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT_DARK + ";");

        Label subtitle = new Label(
                "Send emergency alerts to your family members instantly");

        subtitle.setStyle(
                "-fx-text-fill: " + SECTION_HEADER + ";" +
                        "-fx-font-size: 14px;");

        titleBox.getChildren().addAll(title, subtitle);

        content.getChildren().add(titleBox);

        content.getChildren().add(createAlertCard());

        Label membersTitle = new Label("Family Members");

        membersTitle.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT_DARK + ";");

        content.getChildren().add(membersTitle);

        membersContainer = new VBox(15);

        content.getChildren().add(membersContainer);

        loadFamilyMembers();

        content.getChildren().add(createActionsCard());

        return content;
    }

    private VBox createAlertCard() {

        VBox alertCard = new VBox(15);

        alertCard.setAlignment(Pos.CENTER);
        alertCard.setPadding(new Insets(35));
        alertCard.setMinHeight(220);

        alertCard.setStyle(
                "-fx-background-color: #FFFFFF;" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-color: " + SOS_RED + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 18;" +
                        "-fx-effect: dropshadow(gaussian, rgba(211,47,47,0.15), 15, 0.1, 0, 4);");

        Label alertIcon = new Label("🚨");
        alertIcon.setStyle("-fx-font-size: 55px;");

        Label alertText = new Label(
                "Send Emergency Alert to Family Members");

        alertText.setStyle(
                "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT_DARK + ";");

        Button sendAlertBtn = new Button("⚡ SEND ALERT TO ALL");

        String btnStyle = "-fx-background-color: " + SOS_RED + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 25;" +
                "-fx-padding: 14 40;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(211,47,47,0.4), 10, 0, 0, 4);";

        sendAlertBtn.setStyle(btnStyle);

        sendAlertBtn.setOnAction(e -> handleSendAlertToAll());

        Button sendSelectedBtn = new Button("📋 SELECT & SEND ALERT");

        sendSelectedBtn.setStyle(
                "-fx-background-color: " + ACCENT_DARK + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-padding: 12 30;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, rgba(61,31,43,0.3), 8, 0, 0, 3);");

        sendSelectedBtn.setOnAction(e -> handleSendAlertToSelected());

        HBox buttonRow = new HBox(15);

        buttonRow.setAlignment(Pos.CENTER);

        buttonRow.getChildren().addAll(
                sendAlertBtn,
                sendSelectedBtn);

        alertCard.getChildren().addAll(
                alertIcon,
                alertText,
                buttonRow);

        return alertCard;
    }

    private VBox createActionsCard() {

        VBox actionsCard = new VBox(15);

        actionsCard.setStyle(CARD_STYLE);
        actionsCard.setPadding(new Insets(25));

        Label actionsTitle = new Label("Quick Actions");

        actionsTitle.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT_DARK + ";");

        HBox actionsRow = new HBox(15);

        Button addMemberBtn = createActionButton("➕ Add Member");

        addMemberBtn.setOnAction(e -> showAddMemberDialog());

        Button editContactsBtn = createActionButton("✏ Edit Contacts");

        editContactsBtn.setOnAction(e -> showEditContactsDialog());

        Button viewHistoryBtn = createActionButton("📋 Alert History");

        viewHistoryBtn.setOnAction(e -> showAlertHistoryDialog());

        HBox.setHgrow(addMemberBtn, Priority.ALWAYS);
        HBox.setHgrow(editContactsBtn, Priority.ALWAYS);
        HBox.setHgrow(viewHistoryBtn, Priority.ALWAYS);

        actionsRow.getChildren().addAll(
                addMemberBtn,
                editContactsBtn,
                viewHistoryBtn);

        actionsCard.getChildren().addAll(
                actionsTitle,
                actionsRow);

        return actionsCard;
    }

    private void loadFamilyMembers() {

        new Thread(() -> {

            familyMembers = controller.getAllFamilyMembers();

            Platform.runLater(() -> {

                membersContainer.getChildren().clear();

                if (familyMembers.isEmpty()) {

                    Label emptyLabel = new Label(
                            "No family members added yet. Click '➕ Add Member' to add.");

                    emptyLabel.setStyle(
                            "-fx-text-fill: " + SECTION_HEADER + ";" +
                                    "-fx-font-size: 14px;" +
                                    "-fx-padding: 20;");

                    membersContainer.getChildren().add(emptyLabel);

                } else {

                    HBox currentRow = null;

                    int count = 0;

                    for (FamilyMember member : familyMembers) {

                        if (count % 4 == 0) {

                            currentRow = new HBox(20);

                            currentRow.setMaxWidth(
                                    Double.MAX_VALUE);

                            membersContainer.getChildren()
                                    .add(currentRow);
                        }

                        VBox card = createFamilyMemberCard(member);

                        HBox.setHgrow(
                                card,
                                Priority.ALWAYS);

                        currentRow.getChildren()
                                .add(card);

                        count++;
                    }
                }
            });

        }).start();
    }

    private VBox createFamilyMemberCard(
            FamilyMember member) {

        VBox card = new VBox(10);

        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(22));
        card.setAlignment(Pos.CENTER);
        card.setMinWidth(220);
        card.setMinHeight(220);

        Label iconLabel = new Label(
                member.getIcon() != null
                        ? member.getIcon()
                        : "👤");

        iconLabel.setStyle("-fx-font-size: 42px;");

        Label nameLabel = new Label(member.getName());

        nameLabel.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXT_DARK + ";");

        Label relationLabel = new Label(member.getRelation());

        relationLabel.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + SECTION_HEADER + ";" +
                        "-fx-font-weight: bold;");

        Label phoneLabel = new Label(member.getPhone());

        phoneLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + TEXT_BODY + ";");

        Label statusLabel = new Label(member.getStatus());

        String statusColor = "Active".equals(member.getStatus())
                ? TAKEN_GREEN
                : INACTIVE_GRAY;

        String statusBg = "Active".equals(member.getStatus())
                ? SUCCESS_BG
                : "#f5f5f5";

        statusLabel.setStyle(
                "-fx-text-fill: " + statusColor + ";" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-color: " + statusBg + ";" +
                        "-fx-padding: 5 16;" +
                        "-fx-background-radius: 15;");

        HBox btnRow = new HBox(8);

        btnRow.setAlignment(Pos.CENTER);

        Button callBtn = new Button("📞 WhatsApp");

        callBtn.setStyle(
                "-fx-background-color: " + ACCENT_DARK + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 6 14;" +
                        "-fx-cursor: hand;");

        callBtn.setOnAction(e -> {

            String message = "🚨 EMERGENCY! I need help immediately! Please contact me.";

            openWhatsApp(
                    member.getPhone(),
                    message);
        });

        Button deleteBtn = new Button("🗑");

        deleteBtn.setStyle(
                "-fx-background-color: " + SOS_RED + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 6 12;" +
                        "-fx-cursor: hand;");

        deleteBtn.setOnAction(e -> handleDeleteMember(member));

        btnRow.getChildren().addAll(
                callBtn,
                deleteBtn);

        card.getChildren().addAll(
                iconLabel,
                nameLabel,
                relationLabel,
                phoneLabel,
                statusLabel,
                btnRow);

        return card;
    }

    private void showPopup(
            VBox popupCard,
            double width) {

        if (mainScroll != null) {

            mainScroll.setVbarPolicy(
                    ScrollPane.ScrollBarPolicy.NEVER);

            mainScroll.setDisable(true);
        }

        StackPane overlay = new StackPane();

        overlay.setStyle(
                "-fx-background-color: rgba(0, 0, 0, 0.5);");

        overlay.setAlignment(Pos.CENTER);

        overlay.setOnMouseClicked(e -> e.consume());

        overlay.setOnScroll(e -> e.consume());

        popupCard.setMaxWidth(width);
        popupCard.setPrefWidth(width);
        popupCard.setMaxHeight(
                Region.USE_PREF_SIZE);

        popupCard.setStyle(POPUP_CARD_STYLE);

        overlay.getChildren().add(popupCard);

        rootStack.getChildren().add(overlay);
    }

    private void closePopup() {

        rootStack.getChildren()
                .removeIf(node -> node instanceof StackPane
                        && node != mainScroll);

        if (mainScroll != null) {

            mainScroll.setDisable(false);

            mainScroll.setVbarPolicy(
                    ScrollPane.ScrollBarPolicy.AS_NEEDED);
        }
    }

    private void showAddMemberDialog() {

        VBox card = new VBox(15);

        card.setPadding(new Insets(24));
        card.setAlignment(Pos.TOP_LEFT);

        HBox header = new HBox();

        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("➕ Add Member");

        title.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + ACCENT_PINK + ";");

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS);

        Button closeX = createCloseX();

        header.getChildren().addAll(
                title,
                spacer,
                closeX);

        TextField nameField = makeField("Full Name");

        ComboBox<String> relationCombo = new ComboBox<>();

        relationCombo.getItems().addAll(
                "Father",
                "Mother",
                "Brother",
                "Sister",
                "Spouse",
                "Son",
                "Daughter",
                "Uncle",
                "Friend",
                "Other");

        relationCombo.setPromptText("Relation");
        relationCombo.setStyle(getFieldStyle());
        relationCombo.setMaxWidth(Double.MAX_VALUE);

        HBox row1 = new HBox(10, nameField, relationCombo);

        HBox.setHgrow(
                nameField,
                Priority.ALWAYS);

        HBox.setHgrow(
                relationCombo,
                Priority.ALWAYS);

        TextField phoneField = makeField("Phone Number (+91)");

        TextField emailField = makeField("Email (Optional)");

        HBox row2 = new HBox(10, phoneField, emailField);

        HBox.setHgrow(
                phoneField,
                Priority.ALWAYS);

        HBox.setHgrow(
                emailField,
                Priority.ALWAYS);

        Label iconLbl = new Label("Select Icon");

        iconLbl.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + SECTION_HEADER + ";" +
                        "-fx-font-weight: bold;");

        HBox iconRow = new HBox(8);

        String[] icons = {
                "👨", "👩", "👦", "👧",
                "👴", "👵", "🧑", "👤"
        };

        final String[] selectedIcon = { "👤" };

        for (String icon : icons) {

            Button ib = new Button(icon);

            ib.setStyle(
                    "-fx-font-size: 16px;" +
                            "-fx-background-radius: 8;" +
                            "-fx-padding: 4 8;" +
                            "-fx-cursor: hand;" +
                            "-fx-background-color: #f5f5f5;");

            ib.setOnAction(e -> {

                selectedIcon[0] = icon;

                for (var n : iconRow.getChildren()) {

                    n.setStyle(
                            "-fx-font-size: 16px;" +
                                    "-fx-background-radius: 8;" +
                                    "-fx-padding: 4 8;" +
                                    "-fx-cursor: hand;" +
                                    "-fx-background-color: #f5f5f5;");
                }

                ib.setStyle(
                        "-fx-font-size: 16px;" +
                                "-fx-background-radius: 8;" +
                                "-fx-padding: 4 8;" +
                                "-fx-cursor: hand;" +
                                "-fx-background-color: #fce4ec;" +
                                "-fx-border-color: " + ACCENT_PINK + ";" +
                                "-fx-border-radius: 8;");
            });

            iconRow.getChildren().add(ib);
        }

        ComboBox<String> statusCombo = new ComboBox<>();

        statusCombo.getItems().addAll(
                "Active",
                "Inactive");

        statusCombo.setValue("Active");
        statusCombo.setMaxWidth(Double.MAX_VALUE);
        statusCombo.setStyle(getFieldStyle());

        HBox btnRow = new HBox(10);

        btnRow.setAlignment(Pos.CENTER_RIGHT);

        btnRow.setPadding(
                new Insets(10, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");

        cancelBtn.setStyle(
                "-fx-background-color: #f0f0f0;" +
                        "-fx-text-fill: " + TEXT_DARK + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 8 20;" +
                        "-fx-cursor: hand;");

        cancelBtn.setOnAction(e -> closePopup());

        Button saveBtn = new Button("Save");

        saveBtn.setStyle(
                "-fx-background-color: " + ACCENT_PINK + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 8 24;" +
                        "-fx-cursor: hand;");

        saveBtn.setOnAction(e -> {

            if (nameField.getText().trim().isEmpty()
                    || relationCombo.getValue() == null
                    || phoneField.getText().trim().isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation",
                        "Please fill Name, Relation and Phone!");

                return;
            }

            new Thread(() -> {

                boolean success = controller.addFamilyMember(
                        nameField.getText().trim(),
                        relationCombo.getValue(),
                        phoneField.getText().trim(),
                        emailField.getText().trim(),
                        selectedIcon[0]);

                Platform.runLater(() -> {

                    if (success) {

                        closePopup();

                        loadFamilyMembers();

                        showAlert(
                                Alert.AlertType.INFORMATION,
                                "Success",
                                "Added successfully!");

                    } else {

                        showAlert(
                                Alert.AlertType.ERROR,
                                "Error",
                                "Failed to add.");
                    }
                });

            }).start();
        });

        btnRow.getChildren().addAll(
                cancelBtn,
                saveBtn);

        closeX.setOnAction(e -> closePopup());

        card.getChildren().addAll(
                header,
                row1,
                row2,
                iconLbl,
                iconRow,
                statusCombo,
                btnRow);

        showPopup(card, 520);
    }

    private void showEditContactsDialog() {

        VBox card = new VBox(12);

        card.setPadding(new Insets(24));

        HBox header = new HBox();

        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("✏ Edit Contacts");

        title.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + ACCENT_PINK + ";");

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS);

        Button closeX = createCloseX();

        closeX.setOnAction(e -> closePopup());

        header.getChildren().addAll(
                title,
                spacer,
                closeX);

        card.getChildren().add(header);

        if (familyMembers.isEmpty()) {

            Label empty = new Label("No members to edit.");

            empty.setStyle(
                    "-fx-text-fill: " + SECTION_HEADER + ";" +
                            "-fx-font-size: 13px;");

            card.getChildren().add(empty);

        } else {

            VBox listBox = new VBox(10);

            for (FamilyMember m : familyMembers) {

                VBox editCard = new VBox(8);

                editCard.setPadding(
                        new Insets(12));

                editCard.setStyle(
                        "-fx-background-color: #fdf7f9;" +
                                "-fx-background-radius: 12;" +
                                "-fx-border-color: " + BORDER_COLOR + ";" +
                                "-fx-border-radius: 12;" +
                                "-fx-border-width: 1;");

                Label h = new Label(
                        m.getIcon()
                                + "  "
                                + m.getName()
                                + "  ("
                                + m.getRelation()
                                + ")");

                h.setStyle(
                        "-fx-font-size: 14px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-text-fill: " + TEXT_DARK + ";");

                TextField n = new TextField(m.getName());

                n.setStyle(getFieldStyle());

                TextField p = new TextField(m.getPhone());

                p.setStyle(getFieldStyle());

                ComboBox<String> s = new ComboBox<>();

                s.getItems().addAll(
                        "Active",
                        "Inactive");

                s.setValue(m.getStatus());
                s.setStyle(getFieldStyle());

                HBox inputs = new HBox(8, n, p, s);

                HBox.setHgrow(
                        n,
                        Priority.ALWAYS);

                HBox.setHgrow(
                        p,
                        Priority.ALWAYS);

                Button up = new Button("Update");

                up.setStyle(
                        "-fx-background-color: " + TAKEN_GREEN + ";" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 12px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 16;" +
                                "-fx-padding: 6 16;" +
                                "-fx-cursor: hand;");

                up.setOnAction(e -> {

                    m.setName(n.getText());
                    m.setPhone(p.getText());
                    m.setStatus(s.getValue());

                    new Thread(() -> {

                        boolean ok = controller.updateFamilyMember(m);

                        Platform.runLater(() -> {

                            if (ok) {

                                closePopup();

                                loadFamilyMembers();

                                showAlert(
                                        Alert.AlertType.INFORMATION,
                                        "Updated",
                                        "Family member updated successfully.");
                            }
                        });

                    }).start();
                });

                HBox bottom = new HBox(up);

                bottom.setAlignment(
                        Pos.CENTER_RIGHT);

                editCard.getChildren().addAll(
                        h,
                        inputs,
                        bottom);

                listBox.getChildren()
                        .add(editCard);
            }

            ScrollPane sp = new ScrollPane(listBox);

            sp.setFitToWidth(true);
            sp.setPrefHeight(250);
            sp.setMaxHeight(250);

            sp.setStyle(
                    "-fx-background: transparent;" +
                            "-fx-background-color: transparent;" +
                            "-fx-border-color: transparent;");

            card.getChildren().add(sp);
        }

        showPopup(card, 520);
    }

    private void showAlertHistoryDialog() {

        VBox card = new VBox(12);

        card.setPadding(new Insets(24));

        HBox header = new HBox();

        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("📋 Alert History");

        title.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + ACCENT_PINK + ";");

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS);

        Button closeX = createCloseX();

        closeX.setOnAction(e -> closePopup());

        header.getChildren().addAll(
                title,
                spacer,
                closeX);

        card.getChildren().add(header);

        VBox historyContent = new VBox(8);

        historyContent.getChildren()
                .add(new Label("⏳ Loading..."));

        ScrollPane sp = new ScrollPane(historyContent);

        sp.setFitToWidth(true);
        sp.setPrefHeight(250);
        sp.setMaxHeight(250);

        sp.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;" +
                        "-fx-border-color: transparent;");

        card.getChildren().add(sp);

        showPopup(card, 450);

        new Thread(() -> {

            List<AlertHistory> list = controller.getAlertHistory();

            Platform.runLater(() -> {

                historyContent.getChildren()
                        .clear();

                if (list.isEmpty()) {

                    historyContent.getChildren()
                            .add(
                                    new Label(
                                            "No alert history found."));

                } else {

                    for (AlertHistory h : list) {

                        VBox hc = new VBox(6);

                        hc.setPadding(
                                new Insets(10));

                        hc.setStyle(
                                "-fx-background-color: #fdf7f9;" +
                                        "-fx-background-radius: 10;" +
                                        "-fx-border-color: " + BORDER_COLOR + ";" +
                                        "-fx-border-radius: 10;" +
                                        "-fx-border-width: 1;");

                        Label type = new Label(
                                h.getAlertType());

                        type.setStyle(
                                "-fx-text-fill: white;" +
                                        "-fx-font-size: 10px;" +
                                        "-fx-font-weight: bold;" +
                                        "-fx-background-color: " +
                                        ("Emergency".equals(
                                                h.getAlertType())
                                                        ? SOS_RED
                                                        : ACCENT_DARK)
                                        +
                                        ";" +
                                        "-fx-padding: 3 8;" +
                                        "-fx-background-radius: 8;");

                        Label time = new Label(
                                h.getTimestamp());

                        time.setStyle(
                                "-fx-text-fill: " +
                                        SECTION_HEADER +
                                        ";" +
                                        "-fx-font-size: 10px;");

                        Region region = new Region();

                        HBox top = new HBox(
                                8,
                                type,
                                region,
                                time);

                        HBox.setHgrow(
                                region,
                                Priority.ALWAYS);

                        Label sentTo = new Label(
                                "📤 "
                                        + h.getSentTo()
                                        + " ("
                                        + h.getSentToPhone()
                                        + ")");

                        sentTo.setStyle(
                                "-fx-text-fill: " +
                                        TEXT_DARK +
                                        ";" +
                                        "-fx-font-size: 12px;" +
                                        "-fx-font-weight: bold;");

                        Label message = new Label(
                                h.getMessage());

                        message.setWrapText(true);

                        hc.getChildren().addAll(
                                top,
                                sentTo,
                                message);

                        historyContent
                                .getChildren()
                                .add(hc);
                    }
                }
            });

        }).start();
    }

    private void handleSendAlertToAll() {

        if (familyMembers.isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "No Members",
                    "Please add family members first!");

            return;
        }

        VBox card = new VBox(12);

        card.setPadding(new Insets(24));

        HBox header = new HBox();

        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("🚨 WhatsApp Emergency Alert");

        title.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + SOS_RED + ";");

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS);

        Button closeX = createCloseX();

        closeX.setOnAction(e -> closePopup());

        header.getChildren().addAll(
                title,
                spacer,
                closeX);

        Label info = new Label(
                "This will open WhatsApp for each active family member.");

        info.setWrapText(true);

        info.setStyle(
                "-fx-text-fill: " +
                        SECTION_HEADER +
                        ";" +
                        "-fx-font-size: 12px;");

        TextArea messageArea = new TextArea(
                "🚨 EMERGENCY! I need help immediately! Please contact me.");

        messageArea.setPrefRowCount(3);
        messageArea.setWrapText(true);
        messageArea.setStyle(getFieldStyle());

        HBox btnRow = new HBox(10);

        btnRow.setAlignment(
                Pos.CENTER_RIGHT);

        Button cancelBtn = new Button("Cancel");

        cancelBtn.setStyle(
                "-fx-background-color: #f0f0f0;" +
                        "-fx-text-fill: " + TEXT_DARK + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 8 20;" +
                        "-fx-cursor: hand;");

        cancelBtn.setOnAction(e -> closePopup());

        Button sendBtn = new Button("💬 Open WhatsApp");

        sendBtn.setStyle(
                "-fx-background-color: #25D366;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 8 24;" +
                        "-fx-cursor: hand;");

        sendBtn.setOnAction(e -> {

            String message = messageArea.getText().trim();

            if (message.isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Message Required",
                        "Please enter an emergency message.");

                return;
            }

            closePopup();

            int opened = 0;

            for (FamilyMember member : familyMembers) {

                if (!"Active".equalsIgnoreCase(
                        member.getStatus())) {
                    continue;
                }

                if (openWhatsApp(
                        member.getPhone(),
                        message)) {

                    opened++;
                }

                /*
                 * Small delay so the browser has time
                 * to process each WhatsApp URL.
                 */
                try {
                    Thread.sleep(800);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            final int finalOpened = opened;

            Platform.runLater(() -> {

                if (finalOpened > 0) {

                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "WhatsApp Opened",
                            "WhatsApp chat opened for "
                                    + finalOpened
                                    + " active family member(s).\n\n"
                                    + "Please press Send in WhatsApp.");

                } else {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "WhatsApp Error",
                            "Could not open WhatsApp.\n"
                                    + "Please check the phone numbers and your internet connection.");
                }
            });
        });

        btnRow.getChildren().addAll(
                cancelBtn,
                sendBtn);

        card.getChildren().addAll(
                header,
                info,
                new Label(
                        "Active members: "
                                + getActiveMemberCount()),
                messageArea,
                btnRow);

        showPopup(card, 480);
    }

    private void handleSendAlertToSelected() {

        if (familyMembers.isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "No Members",
                    "Please add family members first!");

            return;
        }

        VBox card = new VBox(12);

        card.setPadding(new Insets(24));

        HBox header = new HBox();

        header.setAlignment(
                Pos.CENTER_LEFT);

        Label title = new Label("📋 Select & Send via WhatsApp");

        title.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + ACCENT_PINK + ";");

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS);

        Button closeX = createCloseX();

        closeX.setOnAction(e -> closePopup());

        header.getChildren().addAll(
                title,
                spacer,
                closeX);

        VBox checkList = new VBox(8);

        List<CheckBox> checkBoxes = new ArrayList<>();

        for (FamilyMember m : familyMembers) {

            CheckBox cb = new CheckBox(
                    m.getIcon()
                            + "  "
                            + m.getName()
                            + "  ("
                            + m.getPhone()
                            + ")");

            cb.setUserData(m);

            if ("Active".equalsIgnoreCase(
                    m.getStatus())) {

                cb.setSelected(true);
            }

            checkBoxes.add(cb);

            checkList.getChildren()
                    .add(cb);
        }

        ScrollPane sp = new ScrollPane(checkList);

        sp.setFitToWidth(true);
        sp.setPrefHeight(150);
        sp.setMaxHeight(150);

        sp.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;" +
                        "-fx-border-color: transparent;");

        TextArea msg = new TextArea(
                "🚨 EMERGENCY! I need help immediately!");

        msg.setStyle(getFieldStyle());
        msg.setPrefRowCount(3);
        msg.setWrapText(true);

        HBox btnRow = new HBox(10);

        btnRow.setAlignment(
                Pos.CENTER_RIGHT);

        Button cancelBtn = new Button("Cancel");

        cancelBtn.setStyle(
                "-fx-background-color: #f0f0f0;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 8 20;" +
                        "-fx-cursor: hand;");

        cancelBtn.setOnAction(e -> closePopup());

        Button sendBtn = new Button("💬 Open WhatsApp");

        sendBtn.setStyle(
                "-fx-background-color: #25D366;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 8 24;" +
                        "-fx-cursor: hand;");

        sendBtn.setOnAction(e -> {

            List<FamilyMember> selected = new ArrayList<>();

            for (CheckBox cb : checkBoxes) {

                if (cb.isSelected()) {

                    selected.add(
                            (FamilyMember) cb.getUserData());
                }
            }

            if (selected.isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "No Selection",
                        "Please select at least one family member.");

                return;
            }

            String message = msg.getText().trim();

            if (message.isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Message Required",
                        "Please enter an emergency message.");

                return;
            }

            closePopup();

            new Thread(() -> {

                int opened = 0;

                for (FamilyMember member : selected) {

                    if (!"Active".equalsIgnoreCase(
                            member.getStatus())) {
                        continue;
                    }

                    if (openWhatsApp(
                            member.getPhone(),
                            message)) {

                        opened++;
                    }

                    try {
                        Thread.sleep(800);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }

                final int finalOpened = opened;

                Platform.runLater(() -> {

                    if (finalOpened > 0) {

                        showAlert(
                                Alert.AlertType.INFORMATION,
                                "WhatsApp Opened",
                                "WhatsApp chat opened for "
                                        + finalOpened
                                        + " selected member(s).\n\n"
                                        + "Please press Send in WhatsApp.");

                    } else {

                        showAlert(
                                Alert.AlertType.ERROR,
                                "WhatsApp Error",
                                "Could not open WhatsApp.");
                    }
                });

            }).start();
        });

        btnRow.getChildren().addAll(
                cancelBtn,
                sendBtn);

        card.getChildren().addAll(
                header,
                sp,
                new Label("Emergency Message"),
                msg,
                btnRow);

        showPopup(card, 480);
    }

    private boolean openWhatsApp(
            String phone,
            String message) {

        try {

            if (phone == null
                    || phone.trim().isEmpty()) {

                System.out.println(
                        "WhatsApp Error: Empty phone number");

                return false;
            }

            /*
             * Keep only numbers.
             */
            String cleanPhone = phone.replaceAll(
                    "[^0-9]",
                    "");

            /*
             * Indian number handling.
             *
             * 9876543210
             * becomes
             * 919876543210
             */
            if (cleanPhone.length() == 10) {

                cleanPhone = "91" + cleanPhone;

            } else if (cleanPhone.startsWith("0")
                    && cleanPhone.length() == 11) {

                cleanPhone = "91"
                        + cleanPhone.substring(1);
            }

            /*
             * Basic validation.
             */
            if (cleanPhone.length() < 10) {

                System.out.println(
                        "Invalid WhatsApp number: "
                                + phone);

                return false;
            }

            String encodedMessage = URLEncoder.encode(
                    message,
                    StandardCharsets.UTF_8);

            String whatsappUrl = "https://wa.me/"
                    + cleanPhone
                    + "?text="
                    + encodedMessage;

            System.out.println(
                    "Opening WhatsApp:");

            System.out.println(
                    whatsappUrl);

            if (!Desktop.isDesktopSupported()) {

                System.out.println(
                        "Desktop is not supported.");

                return false;
            }

            Desktop desktop = Desktop.getDesktop();

            if (!desktop.isSupported(
                    Desktop.Action.BROWSE)) {

                System.out.println(
                        "Browser opening is not supported.");

                return false;
            }

            desktop.browse(
                    new URI(whatsappUrl));

            return true;

        } catch (Exception e) {

            System.out.println(
                    "WhatsApp opening failed: "
                            + e.getMessage());

            e.printStackTrace();

            return false;
        }
    }

    private int getActiveMemberCount() {

        int count = 0;

        for (FamilyMember member : familyMembers) {

            if ("Active".equalsIgnoreCase(
                    member.getStatus())) {

                count++;
            }
        }

        return count;
    }

    private void handleDeleteMember(
            FamilyMember member) {

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete "
                        + member.getName()
                        + "?",
                ButtonType.YES,
                ButtonType.NO);

        alert.showAndWait()
                .ifPresent(res -> {

                    if (res == ButtonType.YES) {

                        new Thread(() -> {

                            boolean deleted = controller
                                    .deleteFamilyMember(
                                            member.getId());

                            if (deleted) {

                                Platform.runLater(
                                        this::loadFamilyMembers);
                            }

                        }).start();
                    }
                });
    }

    private Button createCloseX() {

        Button x = new Button("✕");

        x.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #999999;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;");

        x.setOnMouseEntered(e -> x.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + TEXT_DARK + ";" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"));

        x.setOnMouseExited(e -> x.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #999999;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"));

        return x;
    }

    private TextField makeField(
            String prompt) {

        TextField tf = new TextField();

        tf.setPromptText(prompt);
        tf.setStyle(getFieldStyle());

        return tf;
    }

    private Button createActionButton(
            String text) {

        Button b = new Button(text);

        b.setStyle(
                "-fx-background-color: white;" +
                        "-fx-text-fill: " + ACCENT_DARK + ";" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-border-color: " + ACCENT_DARK + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 25;" +
                        "-fx-padding: 8 20;" +
                        "-fx-cursor: hand;");

        return b;
    }

    private String getFieldStyle() {

        return "-fx-background-color: #fafafa;" +
                "-fx-border-color: #e0e0e0;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 10;" +
                "-fx-font-size: 13px;";
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert a = new Alert(type);

        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);

        a.showAndWait();
    }
}
