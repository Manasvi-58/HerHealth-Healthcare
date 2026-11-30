package com.core2web.view.patient;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.*;

public class ProfilePage {

    private final Runnable onBack;
    private VBox view;

    // Theme colors - matching app
    private final String LIGHT_BG = "#FAF0F2";
    private final String CARD_BG = "#FFFFFF";
    private final String TEXT_DARK = "#2D1F21";
    private final String SECTION_HEADER = "#8B6F75";
    private final String PRIMARY_PINK = "#D5A8B6";
    private final String ACCENT_PINK = "#E91E8C";
    private final String DARK_BG = "#3C2A2E";
    private final String SIDEBAR_BG = "#5C2430";
    private final String BORDER_COLOR = "#F0E0E3";
    private final String NORMAL_GREEN = "#27AE60";
    private final String NORMAL_BG = "#E8F5E9";
    private final String TAG_BG = "#F5DDE4";
    private final String ROW_BG = "#F8F2F4";

    public ProfilePage(Runnable onBack) {
        this.onBack = onBack;
        this.view = buildView();
    }

    public VBox getView() {
        return view;
    }

    private VBox buildView() {
        VBox content = new VBox(22);
        content.setPadding(new Insets(28, 40, 40, 40));
        content.setStyle("-fx-background-color: " + LIGHT_BG + ";");

        // ===== HEADER WITH BACK BUTTON =====
        HBox headerRow = new HBox(15);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Button backBtn = new Button("←");
        backBtn.setStyle(
            "-fx-background-color: white; -fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-font-size: 20px; -fx-font-weight: bold; -fx-background-radius: 50;" +
            "-fx-border-color: " + PRIMARY_PINK + "; -fx-border-radius: 50;" +
            "-fx-min-width: 45; -fx-min-height: 45; -fx-max-width: 45; -fx-max-height: 45;" +
            "-fx-cursor: hand;"
        );
        backBtn.setOnAction(e -> onBack.run());

        VBox titleBox = new VBox(3);
        Label sectionLabel = new Label("MY ACCOUNT");
        sectionLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px; -fx-font-weight: bold;");
        Label pageTitle = new Label("Profile");
        pageTitle.setStyle(
            "-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 32px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Georgia', serif;"
        );
        Label pageSub = new Label("Your personal health profile and account information.");
        pageSub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        titleBox.getChildren().addAll(sectionLabel, pageTitle, pageSub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button editBtn = new Button("✎ Edit Profile");
        editBtn.setStyle(
            "-fx-background-color: " + SIDEBAR_BG + "; -fx-text-fill: white;" +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 25;" +
            "-fx-padding: 10 24; -fx-cursor: hand;"
        );
        editBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Edit Profile");
            alert.setHeaderText("✎ Edit Mode");
            alert.setContentText("Profile editing feature coming soon!");
            alert.showAndWait();
        });

        headerRow.getChildren().addAll(backBtn, titleBox, spacer, editBtn);
        content.getChildren().add(headerRow);

        // ===== PROFILE HEADER CARD (with avatar + name) =====
        VBox profileHeaderCard = createProfileHeaderCard();
        content.getChildren().add(profileHeaderCard);

        // ===== TWO COLUMN LAYOUT =====
        HBox twoColRow = new HBox(22);

        // LEFT COLUMN
        VBox leftCol = new VBox(22);
        leftCol.getChildren().addAll(
            createPersonalInfoCard(),
            createMedicalInfoCard()
        );
        HBox.setHgrow(leftCol, Priority.ALWAYS);

        // RIGHT COLUMN
        VBox rightCol = new VBox(22);
        rightCol.setMinWidth(360);
        rightCol.setPrefWidth(400);
        rightCol.getChildren().addAll(
            createEmergencyContactCard(),
            createHealthStatsCard(),
            createPreferencesCard()
        );

        twoColRow.getChildren().addAll(leftCol, rightCol);
        content.getChildren().add(twoColRow);

        return content;
    }

    // ============ PROFILE HEADER CARD ============
    private VBox createProfileHeaderCard() {
        VBox card = new VBox(16);
        card.setPadding(new Insets(28));
        card.setStyle(
            "-fx-background-color: linear-gradient(to right, " + SIDEBAR_BG + ", " + DARK_BG + ");" +
            "-fx-background-radius: 20;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0, 0, 4);"
        );

        HBox mainRow = new HBox(24);
        mainRow.setAlignment(Pos.CENTER_LEFT);

        // Large Avatar
        StackPane avatar = new StackPane();
        Circle avatarBg = new Circle(50);
        avatarBg.setFill(Color.web("#F5DDE4"));
        Label initials = new Label("AS");
        initials.setStyle("-fx-text-fill: " + SIDEBAR_BG + "; -fx-font-size: 34px; -fx-font-weight: bold;");
        avatar.getChildren().addAll(avatarBg, initials);

        VBox info = new VBox(6);
        info.setAlignment(Pos.CENTER_LEFT);

        Label name = new Label("Ananya Sharma");
        name.setStyle(
            "-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Georgia', serif;"
        );

        Label patientId = new Label("Patient ID: HH-2024-1234");
        patientId.setStyle("-fx-text-fill: #E8C4CC; -fx-font-size: 13px;");

        HBox statusRow = new HBox(8);
        statusRow.setAlignment(Pos.CENTER_LEFT);

        Label activeStatus = new Label("● Active");
        activeStatus.setStyle(
            "-fx-background-color: rgba(39, 174, 96, 0.2); -fx-text-fill: #6EE7A8;" +
            "-fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 5 14; -fx-background-radius: 12;"
        );

        Label premium = new Label("★ Premium Member");
        premium.setStyle(
            "-fx-background-color: rgba(255, 215, 100, 0.15); -fx-text-fill: #FFD966;" +
            "-fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 5 14; -fx-background-radius: 12;"
        );

        statusRow.getChildren().addAll(activeStatus, premium);

        info.getChildren().addAll(name, patientId, statusRow);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        // Quick stats
        VBox quickStats = new VBox(4);
        quickStats.setAlignment(Pos.CENTER_RIGHT);
        Label memberSince = new Label("MEMBER SINCE");
        memberSince.setStyle("-fx-text-fill: #E8C4CC; -fx-font-size: 10px; -fx-font-weight: bold;");
        Label date = new Label("Jan 2024");
        date.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        quickStats.getChildren().addAll(memberSince, date);

        mainRow.getChildren().addAll(avatar, info, sp, quickStats);
        card.getChildren().add(mainRow);

        return card;
    }

    // ============ PERSONAL INFO CARD ============
    private VBox createPersonalInfoCard() {
        VBox card = createBaseCard();

        Label title = createCardTitle("👤 Personal Information");
        card.getChildren().add(title);

        card.getChildren().addAll(
            createInfoRow("Full Name", "Ananya Sharma"),
            createInfoRow("Date of Birth", "15 March 1995"),
            createInfoRow("Age", "29 years"),
            createInfoRow("Gender", "Female"),
            createInfoRow("Blood Group", "O+"),
            createInfoRow("Email", "ananya@example.com"),
            createInfoRow("Phone", "+91 98765 43210"),
            createInfoRow("Address", "Pune, Maharashtra, India")
        );

        return card;
    }

    // ============ MEDICAL INFO CARD ============
    private VBox createMedicalInfoCard() {
        VBox card = createBaseCard();

        Label title = createCardTitle("🏥 Medical Information");
        card.getChildren().add(title);

        // Conditions
        Label conditionsLabel = new Label("Current Conditions");
        conditionsLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px; -fx-font-weight: bold;");

        HBox tagsBox = new HBox(8);
        tagsBox.setPadding(new Insets(4, 0, 8, 0));
        tagsBox.getChildren().addAll(
            createConditionTag("PCOS", "#F5DDE4", SIDEBAR_BG),
            createConditionTag("Thyroid", "#E3F2FD", "#1976D2"),
            createConditionTag("Anemia", "#FFEBEE", "#C62828")
        );

        card.getChildren().addAll(conditionsLabel, tagsBox);

        card.getChildren().addAll(
            createInfoRow("Allergies", "Peanuts, Dust"),
            createInfoRow("Current Medications", "Thyronorm 50 mcg, Ferrous ascorbate"),
            createInfoRow("Primary Doctor", "Dr. Ananya Rao (Gynecology)"),
            createInfoRow("Last Check-up", "20 Sep 2026"),
            createInfoRow("Insurance", "Star Health - Active")
        );

        return card;
    }

    // ============ EMERGENCY CONTACT CARD ============
    private VBox createEmergencyContactCard() {
        VBox card = createBaseCard();

        Label title = createCardTitle("🚨 Emergency Contact");
        card.getChildren().add(title);

        // Primary contact box
        VBox primaryBox = new VBox(6);
        primaryBox.setPadding(new Insets(14));
        primaryBox.setStyle(
            "-fx-background-color: #FFF5F5; -fx-background-radius: 12;" +
            "-fx-border-color: #FFCDD2; -fx-border-radius: 12; -fx-border-width: 1;"
        );

        Label primaryLabel = new Label("PRIMARY CONTACT");
        primaryLabel.setStyle("-fx-text-fill: #C62828; -fx-font-size: 10px; -fx-font-weight: bold;");

        Label pName = new Label("Rajesh Sharma (Father)");
        pName.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 15px; -fx-font-weight: bold;");

        Label pPhone = new Label("📞 +91 98765 12345");
        pPhone.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");

        primaryBox.getChildren().addAll(primaryLabel, pName, pPhone);
        card.getChildren().add(primaryBox);

        // Secondary contact
        VBox secondaryBox = new VBox(6);
        secondaryBox.setPadding(new Insets(14));
        secondaryBox.setStyle("-fx-background-color: " + ROW_BG + "; -fx-background-radius: 12;");

        Label secLabel = new Label("SECONDARY CONTACT");
        secLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 10px; -fx-font-weight: bold;");

        Label sName = new Label("Priya Sharma (Sister)");
        sName.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;");

        Label sPhone = new Label("📞 +91 98765 67890");
        sPhone.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12.5px;");

        secondaryBox.getChildren().addAll(secLabel, sName, sPhone);
        card.getChildren().add(secondaryBox);

        return card;
    }

    // ============ HEALTH STATS CARD ============
    private VBox createHealthStatsCard() {
        VBox card = createBaseCard();

        Label title = createCardTitle("📊 Health Stats");
        card.getChildren().add(title);

        card.getChildren().addAll(
            createStatRow("Height", "5'4\" (163 cm)", "📏"),
            createStatRow("Weight", "58 kg", "⚖️"),
            createStatRow("BMI", "21.8 (Normal)", "💪"),
            createStatRow("Health Score", "86 / 100", "❤️")
        );

        return card;
    }

    // ============ PREFERENCES CARD ============
    private VBox createPreferencesCard() {
        VBox card = createBaseCard();

        Label title = createCardTitle("⚙️ Preferences");
        card.getChildren().add(title);

        card.getChildren().addAll(
            createToggleRow("🔔 Notifications", true),
            createToggleRow("📧 Email Reminders", true),
            createToggleRow("📱 SMS Alerts", false),
            createToggleRow("🌙 Dark Mode", false),
            createToggleRow("🔒 Two-Factor Auth", true)
        );

        // Logout button
        Button logoutBtn = new Button("🚪 Logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setStyle(
            "-fx-background-color: #FFEBEE; -fx-text-fill: #C62828;" +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 22;" +
            "-fx-padding: 10 0; -fx-cursor: hand; -fx-border-color: #FFCDD2;" +
            "-fx-border-radius: 22; -fx-border-width: 1;"
        );
        logoutBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Logout");
            alert.setHeaderText("Are you sure you want to logout?");
            alert.showAndWait();
        });

        VBox.setMargin(logoutBtn, new Insets(8, 0, 0, 0));
        card.getChildren().add(logoutBtn);

        return card;
    }

    // ============ HELPER METHODS ============
    private VBox createBaseCard() {
        VBox card = new VBox(10);
        card.setPadding(new Insets(22));
        card.setStyle(
            "-fx-background-color: " + CARD_BG + "; -fx-background-radius: 18;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 3);" +
            "-fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 18; -fx-border-width: 1;"
        );
        return card;
    }

    private Label createCardTitle(String text) {
        Label title = new Label(text);
        title.setStyle(
            "-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 17px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Georgia', serif; -fx-padding: 0 0 8 0;"
        );
        return title;
    }

    private HBox createInfoRow(String label, String value) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 14, 10, 14));
        row.setStyle("-fx-background-color: " + ROW_BG + "; -fx-background-radius: 10;");

        Label labelText = new Label(label);
        labelText.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12.5px;");
        labelText.setMinWidth(160);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label valueText = new Label(value);
        valueText.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        row.getChildren().addAll(labelText, sp, valueText);
        return row;
    }

    private HBox createStatRow(String label, String value, String icon) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 14, 12, 14));
        row.setStyle("-fx-background-color: " + ROW_BG + "; -fx-background-radius: 10;");

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 18px;");

        VBox textBox = new VBox(2);
        Label labelText = new Label(label);
        labelText.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px;");
        Label valueText = new Label(value);
        valueText.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        textBox.getChildren().addAll(labelText, valueText);

        row.getChildren().addAll(iconLabel, textBox);
        return row;
    }

    private HBox createToggleRow(String label, boolean initialState) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 14, 10, 14));
        row.setStyle("-fx-background-color: " + ROW_BG + "; -fx-background-radius: 10;");

        Label labelText = new Label(label);
        labelText.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px;");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        // Custom toggle
        StackPane toggle = new StackPane();
        toggle.setMinSize(44, 22);
        toggle.setMaxSize(44, 22);
        toggle.setStyle(
            "-fx-background-color: " + (initialState ? SIDEBAR_BG : "#D0C0C4") + ";" +
            "-fx-background-radius: 12; -fx-cursor: hand;"
        );

        Circle knob = new Circle(9);
        knob.setFill(Color.WHITE);
        StackPane.setAlignment(knob, initialState ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        StackPane.setMargin(knob, new Insets(0, 2, 0, 2));

        toggle.getChildren().add(knob);

        final boolean[] state = {initialState};
        toggle.setOnMouseClicked(e -> {
            state[0] = !state[0];
            toggle.setStyle(
                "-fx-background-color: " + (state[0] ? SIDEBAR_BG : "#D0C0C4") + ";" +
                "-fx-background-radius: 12; -fx-cursor: hand;"
            );
            StackPane.setAlignment(knob, state[0] ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        });

        row.getChildren().addAll(labelText, sp, toggle);
        return row;
    }

    private Label createConditionTag(String text, String bg, String color) {
        Label tag = new Label(text);
        tag.setStyle(
            "-fx-background-color: " + bg + "; -fx-text-fill: " + color + ";" +
            "-fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-padding: 6 14; -fx-background-radius: 14;"
        );
        return tag;
    }
}
