package com.core2web.view.patient;
import javafx.geometry.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.*;

public class HealthProfilePage {

    // Colors
    private final String LIGHT_BG = "#FAF0F2";
    private final String CARD_BG = "#FFFFFF";
    private final String DARK_BG = "#3C2A2E";
    private final String TEXT_DARK = "#2D1F21";
    private final String SECTION_HEADER = "#8B6F75";
    private final String ACCENT_PINK = "#E91E8C";
    private final String TAKEN_GREEN = "#27AE60";
    private final String BORDER_COLOR = "#F1D7DC";
    private final String LIGHT_PINK = "#FBE5E8";

    private final String COMMON_CARD_STYLE =
        "-fx-background-color: #FFFFFF;" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: #F1D7DC;" +
        "-fx-border-width: 1.5;" +
        "-fx-border-radius: 18;" +
        "-fx-effect: dropshadow(gaussian, rgba(104,31,53,0.08), 15, 0.1, 0, 4);";

    private final String COMMON_FEATURE_STYLE =
        "-fx-background-color: #FDF7F9;" +
        "-fx-background-radius: 12;" +
        "-fx-border-color: #F1D7DC;" +
        "-fx-border-width: 1;" +
        "-fx-border-radius: 12;";

    // ✅ Back callback lambda
    private Runnable backCallback;

    public HealthProfilePage(Runnable backCallback) {
        this.backCallback = backCallback;
    }

    // ✅ Main method - returns full page content
    public VBox getPage() {
        VBox content = new VBox(25);
        content.setPadding(new Insets(35, 40, 40, 40));
        content.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        content.setFillWidth(true);

        // ✅ Header with Back circle button
        HBox header = createHeader();
        content.getChildren().add(header);

        // ✅ Main Profile Card
        VBox profileCard = createProfileCard();
        content.getChildren().add(profileCard);

        // ✅ Body Metrics Row (4 cards)
        HBox metricsRow = createMetricsRow();
        content.getChildren().add(metricsRow);

        // ✅ Contact & Weight Journey Row
        HBox contactRow = createContactRow();
        content.getChildren().add(contactRow);

        // ✅ Lab Snapshot Table
        VBox labSnapshot = createLabSnapshot();
        content.getChildren().add(labSnapshot);

        // ✅ Bottom Row - Medications, Lifestyle, Family
        HBox bottomRow = createBottomRow();
        content.getChildren().add(bottomRow);

        // ✅ Recent Health Events
        VBox recentEvents = createRecentEvents();
        content.getChildren().add(recentEvents);

        return content;
    }

    // ============ HEADER with BACK BUTTON ============
    private HBox createHeader() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);

        // ✅ Back circle button (navigation to dashboard)
        Button backBtn = new Button("←");
        backBtn.setStyle(
            "-fx-background-color: white;" +
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 50;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 1.5;" +
            "-fx-border-radius: 50;" +
            "-fx-min-width: 45; -fx-min-height: 45;" +
            "-fx-max-width: 45; -fx-max-height: 45;" +
            "-fx-cursor: hand;"
        );
        backBtn.setOnAction(e -> {
            System.out.println("🔙 Back to Dashboard from Health Profile");
            if (backCallback != null) backCallback.run();
        });

        VBox titleBox = new VBox(5);
        Label title = new Label("Overall Health Profile");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label subtitle = new Label(
            "Your identity, conditions, metrics, labs, medicines and lifestyle in one summary you can hand to any doctor."
        );
        subtitle.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");
        subtitle.setWrapText(true);
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button printBtn = new Button("🖨 Print summary");
        printBtn.setStyle(
            "-fx-background-color: white;" +
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 25;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-radius: 25;" +
            "-fx-padding: 10 20;" +
            "-fx-cursor: hand;"
        );
        printBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Print Summary");
            alert.setHeaderText(null);
            alert.setContentText("Print feature coming soon!");
            alert.showAndWait();
        });

        header.getChildren().addAll(backBtn, titleBox, spacer, printBtn);
        return header;
    }

    // ============ MAIN PROFILE CARD ============
    private VBox createProfileCard() {
        VBox card = new VBox(20);
        card.setStyle(COMMON_CARD_STYLE);
        card.setPadding(new Insets(30));
        card.setMaxWidth(Double.MAX_VALUE);

        // Top row - Avatar + Info + Score
        HBox topRow = new HBox(25);
        topRow.setAlignment(Pos.CENTER_LEFT);

        // Avatar
        StackPane avatar = new StackPane();
        Circle avatarBg = new Circle(45);
        avatarBg.setFill(Color.web(DARK_BG));
        Label avatarText = new Label("SW");
        avatarText.setStyle("-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;");
        avatar.getChildren().addAll(avatarBg, avatarText);

        // Info
        VBox infoBox = new VBox(8);
        HBox nameRow = new HBox(10);
        nameRow.setAlignment(Pos.CENTER_LEFT);
        Label name = new Label("Swati Wakale");
        name.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label verifiedBadge = new Label("✓ Verified patient");
        verifiedBadge.setStyle(
            "-fx-background-color: #E8F5E9;" +
            "-fx-text-fill: " + TAKEN_GREEN + ";" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 4 12;" +
            "-fx-background-radius: 15;"
        );
        nameRow.getChildren().addAll(name, verifiedBadge);

        Label details = new Label("29 yrs · Female · Blood group B+ · ID HH-2026-04817");
        details.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");

        // Condition tags
        HBox tagsRow = new HBox(8);
        tagsRow.getChildren().addAll(
            createConditionTag("PCOS"),
            createConditionTag("Hypothyroidism"),
            createConditionTag("Iron-deficiency anemia")
        );

        infoBox.getChildren().addAll(nameRow, details, tagsRow);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Health Score Donut
        StackPane scoreDonut = createScoreDonut(54);

        VBox scoreLabel = new VBox(3);
        scoreLabel.setAlignment(Pos.CENTER_LEFT);
        Label healthScoreText = new Label("HEALTH SCORE");
        healthScoreText.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px; -fx-font-weight: bold;");
        Label fairLabel = new Label("Fair");
        fairLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 22px; -fx-font-weight: bold;");
        Label updatedLabel = new Label("Updated today");
        updatedLabel.setStyle(
            "-fx-background-color: " + LIGHT_PINK + ";" +
            "-fx-text-fill: #C0392B;" +
            "-fx-font-size: 11px;" +
            "-fx-padding: 4 12;" +
            "-fx-background-radius: 15;"
        );
        scoreLabel.getChildren().addAll(healthScoreText, fairLabel, updatedLabel);

        topRow.getChildren().addAll(avatar, infoBox, spacer, scoreDonut, scoreLabel);
        card.getChildren().add(topRow);

        // Progress bars row
        HBox barsRow = new HBox(30);
        barsRow.setFillHeight(true);

        VBox bar1 = createProgressBar("Body metrics", 69, "Watch", "#F39C12");
        VBox bar2 = createProgressBar("Lab values", 21, "Needs work", "#E74C3C");
        VBox bar3 = createProgressBar("Plan adherence", 71, "Watch", "#F39C12");
        VBox bar4 = createProgressBar("Mood stability", 64, "Watch", "#F39C12");

        HBox.setHgrow(bar1, Priority.ALWAYS);
        HBox.setHgrow(bar2, Priority.ALWAYS);
        HBox.setHgrow(bar3, Priority.ALWAYS);
        HBox.setHgrow(bar4, Priority.ALWAYS);

        barsRow.getChildren().addAll(bar1, bar2, bar3, bar4);
        card.getChildren().add(barsRow);

        return card;
    }

    private Label createConditionTag(String text) {
        Label tag = new Label(text);
        tag.setStyle(
            "-fx-background-color: " + LIGHT_PINK + ";" +
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 5 14;" +
            "-fx-background-radius: 15;"
        );
        return tag;
    }

    private VBox createProgressBar(String name, int value, String status, String statusColor) {
        VBox box = new VBox(6);
        HBox topRow = new HBox();
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label valueLabel = new Label(String.valueOf(value));
        valueLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        topRow.getChildren().addAll(nameLabel, spacer, valueLabel);

        StackPane barBg = new StackPane();
        barBg.setMinHeight(6); barBg.setMaxHeight(6);
        barBg.setStyle("-fx-background-color: #F0E0E5; -fx-background-radius: 5;");
        Region barFill = new Region();
        barFill.setMinHeight(6); barFill.setMaxHeight(6);
        barFill.setPrefWidth(200.0 * value / 100);
        barFill.setStyle("-fx-background-color: " + statusColor + "; -fx-background-radius: 5;");
        StackPane.setAlignment(barFill, Pos.CENTER_LEFT);
        barBg.getChildren().add(barFill);

        Label statusLabel = new Label(status);
        statusLabel.setStyle(
            "-fx-background-color: " + LIGHT_PINK + ";" +
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-font-size: 11px;" +
            "-fx-padding: 4 12;" +
            "-fx-background-radius: 12;"
        );

        box.getChildren().addAll(topRow, barBg, statusLabel);
        return box;
    }

    private StackPane createScoreDonut(int score) {
        StackPane stack = new StackPane();
        Canvas canvas = new Canvas(120, 120);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setLineWidth(12);
        gc.setStroke(Color.web("#F0E0E5"));
        gc.strokeArc(10, 10, 100, 100, 0, 360, javafx.scene.shape.ArcType.OPEN);
        gc.setStroke(Color.web(DARK_BG));
        gc.strokeArc(10, 10, 100, 100, 90, -(score * 3.6), javafx.scene.shape.ArcType.OPEN);

        VBox textBox = new VBox(0);
        textBox.setAlignment(Pos.CENTER);
        Label scoreLabel = new Label(String.valueOf(score));
        scoreLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label maxLabel = new Label("/ 100");
        maxLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " + SECTION_HEADER + ";");
        textBox.getChildren().addAll(scoreLabel, maxLabel);

        stack.getChildren().addAll(canvas, textBox);
        return stack;
    }

    // ============ METRICS ROW ============
    private HBox createMetricsRow() {
        HBox row = new HBox(20);
        row.setFillHeight(true);
        VBox m1 = createMetricCard("HEIGHT", "162", "cm", null, null);
        VBox m2 = createMetricCard("WEIGHT", "68.4", "kg", "Improving", TAKEN_GREEN);
        VBox m3 = createMetricCard("BMI", "26.1", "", "Overweight", "#F39C12");
        VBox m4 = createMetricCard("WAIST-TO-HIP", "0.84", "", "Moderate risk", "#E74C3C");
        HBox.setHgrow(m1, Priority.ALWAYS);
        HBox.setHgrow(m2, Priority.ALWAYS);
        HBox.setHgrow(m3, Priority.ALWAYS);
        HBox.setHgrow(m4, Priority.ALWAYS);
        row.getChildren().addAll(m1, m2, m3, m4);
        return row;
    }

    private VBox createMetricCard(String label, String value, String unit, String status, String statusColor) {
        VBox card = new VBox(10);
        card.setStyle(COMMON_CARD_STYLE);
        card.setPadding(new Insets(20));
        card.setMinHeight(130);
        card.setMaxWidth(Double.MAX_VALUE);

        Label labelText = new Label(label);
        labelText.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px; -fx-font-weight: bold;");

        HBox valueRow = new HBox(5);
        valueRow.setAlignment(Pos.BOTTOM_LEFT);
        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label unitLabel = new Label(unit);
        unitLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + SECTION_HEADER + ";");
        valueRow.getChildren().addAll(valueLabel, unitLabel);

        card.getChildren().addAll(labelText, valueRow);

        if (status != null) {
            Label statusLabel = new Label(status);
            statusLabel.setStyle(
                "-fx-background-color: " + statusColor + "22;" +
                "-fx-text-fill: " + statusColor + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 12;" +
                "-fx-background-radius: 12;"
            );
            card.getChildren().add(statusLabel);
        }

        return card;
    }

    // ============ CONTACT & WEIGHT JOURNEY ROW ============
    private HBox createContactRow() {
        HBox row = new HBox(20);
        row.setFillHeight(true);

        // Contact card
        VBox contactCard = new VBox(15);
        contactCard.setStyle(COMMON_CARD_STYLE);
        contactCard.setPadding(new Insets(25));
        contactCard.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(contactCard, Priority.ALWAYS);

        Label contactTitle = new Label("Contact & care team");
        contactTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label contactSub = new Label("Kept with every shared summary.");
        contactSub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");

        GridPane contactGrid = new GridPane();
        contactGrid.setHgap(20);
        contactGrid.setVgap(15);
        contactGrid.add(createContactItem("📞", "PHONE", "+91 98XXX 43210"), 0, 0);
        contactGrid.add(createContactItem("✉", "EMAIL", "swati@herhealth.app"), 1, 0);
        contactGrid.add(createContactItem("📍", "LOCATION", "Pune, Maharashtra"), 0, 1);
        contactGrid.add(createContactItem("📅", "MEMBER SINCE", "October 2025"), 1, 1);
        contactGrid.add(createContactItem("👥", "PRIMARY DOCTOR", "Dr. Meera Nair · Gynecologist"), 0, 2);
        contactGrid.add(createContactItem("🏥", "INSURANCE", "Star Health · SH-99213-A"), 1, 2);
        contactGrid.add(createContactItem("🚨", "EMERGENCY CONTACT", "Aarti Wakale (Mother) · +91 98XXX 11902"), 0, 3, 2, 1);

        // Allergies
        VBox allergyBox = new VBox(5);
        allergyBox.setStyle(
            "-fx-background-color: " + LIGHT_PINK + ";" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 12;"
        );
        Label allergyTitle = new Label("⚠ Allergies");
        allergyTitle.setStyle("-fx-text-fill: #C0392B; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label allergyText = new Label("Sulfa drugs · Dust mites");
        allergyText.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 12px;");
        allergyBox.getChildren().addAll(allergyTitle, allergyText);

        contactCard.getChildren().addAll(contactTitle, contactSub, contactGrid, allergyBox);

        // Weight Journey card
        VBox weightCard = new VBox(15);
        weightCard.setStyle(COMMON_CARD_STYLE);
        weightCard.setPadding(new Insets(25));
        weightCard.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(weightCard, Priority.ALWAYS);

        HBox weightHeader = new HBox();
        weightHeader.setAlignment(Pos.CENTER_LEFT);
        VBox weightTitleBox = new VBox(3);
        Label weightTitle = new Label("Weight journey");
        weightTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label weightSub = new Label("Six months of logged weight against your goal direction.");
        weightSub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");
        weightTitleBox.getChildren().addAll(weightTitle, weightSub);
        Region wSpacer = new Region();
        HBox.setHgrow(wSpacer, Priority.ALWAYS);
        Label improvingBadge = new Label("Improving");
        improvingBadge.setStyle(
            "-fx-background-color: #E8F5E9;" +
            "-fx-text-fill: " + TAKEN_GREEN + ";" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 5 14;" +
            "-fx-background-radius: 15;"
        );
        weightHeader.getChildren().addAll(weightTitleBox, wSpacer, improvingBadge);

        Canvas weightChart = new Canvas(450, 200);
        drawWeightChart(weightChart);

        weightCard.getChildren().addAll(weightHeader, weightChart);

        row.getChildren().addAll(contactCard, weightCard);
        return row;
    }

    private VBox createContactItem(String icon, String label, String value) {
        VBox box = new VBox(3);
        HBox headerRow = new HBox(5);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 12px;");
        Label labelText = new Label(label);
        labelText.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 10px; -fx-font-weight: bold;");
        headerRow.getChildren().addAll(iconLabel, labelText);
        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        valueLabel.setWrapText(true);
        box.getChildren().addAll(headerRow, valueLabel);
        return box;
    }

    // ============ LAB SNAPSHOT ============
    private VBox createLabSnapshot() {
        VBox card = new VBox(15);
        card.setStyle(COMMON_CARD_STYLE);
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(3);
        Label title = new Label("Lab snapshot");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("Latest value for every parameter you track, with reference ranges.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");
        titleBox.getChildren().addAll(title, sub);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label outOfRange = new Label("11 out of range");
        outOfRange.setStyle(
            "-fx-background-color: " + LIGHT_PINK + ";" +
            "-fx-text-fill: #C0392B;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 5 14;" +
            "-fx-background-radius: 15;"
        );
        header.getChildren().addAll(titleBox, spacer, outOfRange);

        // Table
        GridPane table = new GridPane();
        table.setHgap(20);
        table.setVgap(12);

        // Headers
        table.add(createTableHeader("PARAMETER"), 0, 0);
        table.add(createTableHeader("LATEST"), 1, 0);
        table.add(createTableHeader("REFERENCE"), 2, 0);
        table.add(createTableHeader("STATUS"), 3, 0);

        // Rows
        String[][] labs = {
            {"LH / FSH ratio", "2.4", "0.5-2", "Out of range"},
            {"Fasting insulin", "14.2 µIU/mL", "2-12 µIU/mL", "Out of range"},
            {"AMH", "5.6 ng/mL", "1-4 ng/mL", "Out of range"},
            {"TSH", "4.8 µIU/mL", "0.4-4.5 µIU/mL", "Out of range"},
            {"T3", "112 ng/dL", "80-200 ng/dL", "Normal"},
            {"T4", "7.4 µg/dL", "5-12 µg/dL", "Normal"},
            {"Hemoglobin", "11.2 g/dL", "12-15.5 g/dL", "Out of range"},
            {"RBC count", "4.1 mil/µL", "4.2-5.4 mil/µL", "Out of range"},
            {"Hematocrit", "34.5 %", "36-46 %", "Out of range"},
            {"MCV", "78 fL", "80-100 fL", "Out of range"}
        };

        for (int i = 0; i < labs.length; i++) {
            table.add(createTableCell(labs[i][0], false), 0, i + 1);
            table.add(createTableCell(labs[i][1], true), 1, i + 1);
            table.add(createTableCell(labs[i][2], false), 2, i + 1);
            table.add(createStatusBadge(labs[i][3]), 3, i + 1);
        }

        // Column widths
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(30);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(20);
        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(25);
        ColumnConstraints col4 = new ColumnConstraints();
        col4.setPercentWidth(25);
        table.getColumnConstraints().addAll(col1, col2, col3, col4);

        card.getChildren().addAll(header, table);
        return card;
    }

    private Label createTableHeader(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 10px; -fx-font-weight: bold;");
        return label;
    }

    private Label createTableCell(String text, boolean bold) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-font-size: 13px;" +
            (bold ? " -fx-font-weight: bold;" : "")
        );
        return label;
    }

    private Label createStatusBadge(String status) {
        Label badge = new Label(status);
        String color = status.equals("Normal") ? TAKEN_GREEN : "#C0392B";
        badge.setStyle(
            "-fx-background-color: " + color + "22;" +
            "-fx-text-fill: " + color + ";" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 4 12;" +
            "-fx-background-radius: 12;"
        );
        return badge;
    }

    // ============ BOTTOM ROW - Medications, Lifestyle, Family ============
    private HBox createBottomRow() {
        HBox row = new HBox(20);
        row.setFillHeight(true);

        // Medications
        VBox medCard = new VBox(15);
        medCard.setStyle(COMMON_CARD_STYLE);
        medCard.setPadding(new Insets(25));
        medCard.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(medCard, Priority.ALWAYS);

        Label medTitle = new Label("Current medications");
        medTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label medSub = new Label("Active prescriptions and supplements.");
        medSub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");

        medCard.getChildren().addAll(medTitle, medSub,
            createMedItem("Thyronorm · 50 mcg", "Once daily, empty stomach", "Since Nov 2025"),
            createMedItem("Ferrous ascorbate · 100 mg", "Once daily after lunch", "Since Jan 2026"),
            createMedItem("Vitamin D3 · 60,000 IU", "Weekly", "Since Dec 2025"),
            createMedItem("Inositol · 2 g", "Twice daily", "Since Feb 2026")
        );

        // Lifestyle
        VBox lifeCard = new VBox(15);
        lifeCard.setStyle(COMMON_CARD_STYLE);
        lifeCard.setPadding(new Insets(25));
        lifeCard.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(lifeCard, Priority.ALWAYS);

        Label lifeTitle = new Label("Lifestyle profile");
        lifeTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label lifeSub = new Label("Self-reported habits used in risk scoring.");
        lifeSub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");

        GridPane lifeGrid = new GridPane();
        lifeGrid.setHgap(15);
        lifeGrid.setVgap(15);
        lifeGrid.add(createLifestyleItem("SLEEP", "6.5 h avg"), 0, 0);
        lifeGrid.add(createLifestyleItem("ACTIVITY", "4 days / week"), 1, 0);
        lifeGrid.add(createLifestyleItem("WATER", "2.1 L / day"), 0, 1);
        lifeGrid.add(createLifestyleItem("DIET", "Vegetarian · low-GI"), 1, 1);
        lifeGrid.add(createLifestyleItem("SMOKING", "Never"), 0, 2);
        lifeGrid.add(createLifestyleItem("ALCOHOL", "Rarely"), 1, 2);
        lifeGrid.add(createLifestyleItem("STRESS", "Moderate"), 0, 3);
        lifeGrid.add(createLifestyleItem("SCREEN TIME", "7 h / day"), 1, 3);

        lifeCard.getChildren().addAll(lifeTitle, lifeSub, lifeGrid);

        // Family & Vaccinations
        VBox familyCard = new VBox(15);
        familyCard.setStyle(COMMON_CARD_STYLE);
        familyCard.setPadding(new Insets(25));
        familyCard.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(familyCard, Priority.ALWAYS);

        Label famTitle = new Label("Family history");
        famTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label famSub = new Label("Hereditary risks your doctor should know.");
        famSub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");

        familyCard.getChildren().addAll(famTitle, famSub,
            createFamilyItem("Mother — thyroid disorder"),
            createFamilyItem("Maternal aunt — PCOS"),
            createFamilyItem("Father — type 2 diabetes")
        );

        Region vacSpacer = new Region();
        vacSpacer.setMinHeight(15);
        familyCard.getChildren().add(vacSpacer);

        Label vacTitle = new Label("Vaccinations");
        vacTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label vacSub = new Label("Immunisation record.");
        vacSub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");

        familyCard.getChildren().addAll(vacTitle, vacSub,
            createFamilyItem("💉 HPV (3 doses) · Completed 2021"),
            createFamilyItem("💉 Tetanus booster · Jul 2024"),
            createFamilyItem("💉 Influenza · Nov 2025")
        );

        row.getChildren().addAll(medCard, lifeCard, familyCard);
        return row;
    }

    private VBox createMedItem(String name, String dose, String since) {
        VBox item = new VBox(4);
        item.setStyle(COMMON_FEATURE_STYLE);
        item.setPadding(new Insets(12, 15, 12, 15));
        Label nameLabel = new Label("🔗 " + name);
        nameLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label doseLabel = new Label(dose);
        doseLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + SECTION_HEADER + ";");
        Label sinceLabel = new Label(since);
        sinceLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " + SECTION_HEADER + ";");
        item.getChildren().addAll(nameLabel, doseLabel, sinceLabel);
        return item;
    }

    private VBox createLifestyleItem(String label, String value) {
        VBox item = new VBox(3);
        item.setStyle(COMMON_FEATURE_STYLE);
        item.setPadding(new Insets(10, 12, 10, 12));
        Label labelText = new Label(label);
        labelText.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 10px; -fx-font-weight: bold;");
        Label valueText = new Label(value);
        valueText.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        item.getChildren().addAll(labelText, valueText);
        return item;
    }

    private HBox createFamilyItem(String text) {
        HBox item = new HBox(8);
        item.setAlignment(Pos.CENTER_LEFT);
        Label icon = new Label("👥");
        icon.setStyle("-fx-font-size: 12px;");
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px;");
        item.getChildren().addAll(icon, label);
        return item;
    }

    // ============ RECENT EVENTS ============
    private VBox createRecentEvents() {
        VBox card = new VBox(15);
        card.setStyle(COMMON_CARD_STYLE);
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Recent health events");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("Latest entries from your timeline.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(10);

        grid.add(createEventItem("Mar 08", "TSH improved to 4.8 µIU/mL"), 0, 0);
        grid.add(createEventItem("Feb 10", "Hemoglobin updated — 10.4 g/dL"), 1, 0);
        grid.add(createEventItem("Feb 01", "Thyroid report uploaded"), 0, 1);
        grid.add(createEventItem("Jan 25", "Weight updated — 70.1 kg"), 1, 1);
        grid.add(createEventItem("Jan 20", "Medicine added — Iron + Vitamin C"), 0, 2);
        grid.add(createEventItem("Jan 15", "Doctor consultation — Dr. Meera Nair"), 1, 2);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(c1, c2);

        card.getChildren().addAll(title, sub, grid);
        return card;
    }

    private HBox createEventItem(String date, String text) {
        HBox item = new HBox(15);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setStyle(COMMON_FEATURE_STYLE);
        item.setPadding(new Insets(12, 15, 12, 15));
        Label dateLabel = new Label(date);
        dateLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        dateLabel.setMinWidth(60);
        Label textLabel = new Label(text);
        textLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px;");
        item.getChildren().addAll(dateLabel, textLabel);
        return item;
    }

    // ============ WEIGHT CHART ============
    private void drawWeightChart(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = canvas.getWidth();
        double h = canvas.getHeight();

        // Y axis labels
        String[] yLabels = {"76.02", "70.78", "67.78", "64.78"};
        for (int i = 0; i < 4; i++) {
            double y = 20 + i * 50;
            gc.setStroke(Color.web("#F0E0E5"));
            gc.setLineWidth(1);
            gc.strokeLine(40, y, w - 20, y);
            gc.setFill(Color.web(SECTION_HEADER));
            gc.setFont(Font.font("Arial", 10));
            gc.fillText(yLabels[i], 5, y + 3);
        }

        // X axis labels
        String[] months = {"Oct", "Nov", "Dec", "Jan", "Feb", "Mar"};
        double xStart = 60;
        double xGap = (w - 80) / 5;
        for (int i = 0; i < 6; i++) {
            gc.setFill(Color.web(SECTION_HEADER));
            gc.fillText(months[i], xStart + i * xGap - 10, h - 5);
        }

        // Data points
        double[] values = {72.5, 71.5, 70.5, 69.5, 68.5, 67.8};
        double[] xPoints = new double[6];
        double[] yPoints = new double[6];
        for (int i = 0; i < 6; i++) {
            xPoints[i] = xStart + i * xGap;
            yPoints[i] = 20 + (76.02 - values[i]) * 15;
        }

        // Filled area
        gc.setFill(Color.web("#E8B4C0", 0.3));
        gc.beginPath();
        gc.moveTo(xPoints[0], 170);
        for (int i = 0; i < 6; i++) gc.lineTo(xPoints[i], yPoints[i]);
        gc.lineTo(xPoints[5], 170);
        gc.closePath();
        gc.fill();

        // Line
        gc.setStroke(Color.web(DARK_BG));
        gc.setLineWidth(2);
        for (int i = 0; i < 5; i++)
            gc.strokeLine(xPoints[i], yPoints[i], xPoints[i + 1], yPoints[i + 1]);

        // Dots
        gc.setFill(Color.web(DARK_BG));
        for (int i = 0; i < 6; i++)
            gc.fillOval(xPoints[i] - 4, yPoints[i] - 4, 8, 8);
    }
}

//             "Your identity, conditions, metrics, labs, medicines and lifestyle in one summary you can hand to any doctor."

//         printBtn.setStyle(

//         popupCard.setStyle(

//         closeBtn.setStyle(

//         summaryBox.getChildren().addAll(

//         noteBox.setStyle(

//         cancelBtn.setStyle(

//         printNowBtn.setStyle(

//         verifiedBadge.setStyle(

//         tagsRow.getChildren().addAll(

//         updatedLabel.setStyle(

//         tag.setStyle(

//         statusLabel.setStyle(

//             statusLabel.setStyle(

//         allergyBox.setStyle(

//         improvingBadge.setStyle(

//         outOfRange.setStyle(

//         label.setStyle(

//         badge.setStyle(

//         medCard.getChildren().addAll(medTitle, medSub,

//         familyCard.getChildren().addAll(famTitle, famSub,

//         familyCard.getChildren().addAll(vacTitle, vacSub,

        

                

                        

                            

                            

        

        

        

        
        

        
        
        
        
        

        
        
        
        
        

