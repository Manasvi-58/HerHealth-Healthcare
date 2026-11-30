
package com.core2web.view.patient;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class AmbulancePage {

    private final Runnable backToDashboard;

    // ✅ UPDATED THEME COLORS (Match Dashboard)
    private final String LIGHT_BG = "#f8dbe3";
    private final String CARD_BG = "#FFFFFF";
    private final String TEXT_DARK = "#170b23";
    private final String TEXT_BODY = "#613045";
    private final String SECTION_HEADER = "#855065";
    private final String BORDER_COLOR = "#f3c2cd";
    private final String ACCENT_DARK = "#3d1f2b";        // Dark maroon
    private final String ACCENT_PINK = "#b7135b";        // Bright pink accent
    private final String SOS_RED = "#d32f2f";            // Emergency red
    private final String SOS_RED_HOVER = "#b71c1c";      // Darker red hover
    private final String SUCCESS_BG = "#e8f5e9";
    private final String TAKEN_GREEN = "#2e7d32";

    private final String CARD_STYLE =
        "-fx-background-color: #FFFFFF; -fx-background-radius: 18;" +
        "-fx-border-color: #f3c2cd; -fx-border-width: 1.5; -fx-border-radius: 18;" +
        "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.05), 15, 0.1, 0, 4);";

    // Inline info banner
    private VBox infoBanner;

    public AmbulancePage(Runnable backToDashboard) {
        this.backToDashboard = backToDashboard;
    }

    public VBox getView() {

        VBox content = new VBox(25);
        content.setPadding(new Insets(35, 40, 40, 40));
        content.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        content.setFillWidth(true);
        content.setMaxWidth(Double.MAX_VALUE);

        // ================ HEADER (NO BACK BUTTON) ================
        VBox titleBox = new VBox(5);
        Label title = new Label("♧ Ambulance Services");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label subtitle = new Label("Book an ambulance instantly for emergency medical transport");
        subtitle.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(title, subtitle);
        content.getChildren().add(titleBox);

        // ================ INFO BANNER (inline, hidden by default) ================
        infoBanner = new VBox();
        infoBanner.setVisible(false);
        infoBanner.setManaged(false);
        content.getChildren().add(infoBanner);

        // ================ EMERGENCY CARD ================
        VBox emergencyCard = new VBox(15);
        emergencyCard.setAlignment(Pos.CENTER);
        emergencyCard.setPadding(new Insets(40, 30, 40, 30));
        emergencyCard.setMinHeight(240);
        emergencyCard.setMaxWidth(Double.MAX_VALUE);
        emergencyCard.setStyle(
            "-fx-background-color: #FFFFFF;" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: " + SOS_RED + ";" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 18;" +
            "-fx-effect: dropshadow(gaussian, rgba(211,47,47,0.15), 15, 0.1, 0, 4);"
        );

        Label ambIcon = new Label("🚑");
        ambIcon.setStyle("-fx-font-size: 65px;");

        Label emergText = new Label("Need an Ambulance Immediately?");
        emergText.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label emergSub = new Label("Tap below to call the nearest ambulance service");
        emergSub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");

        // ✅ Call 108 button - Emergency Red (with hover)
        Button call108 = new Button("📞 Call 108 - Government Ambulance");
        String call108Style =
            "-fx-background-color: " + SOS_RED + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 25;" +
            "-fx-padding: 14 40;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(211,47,47,0.4), 10, 0, 0, 4);";
        String call108Hover =
            "-fx-background-color: " + SOS_RED_HOVER + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 25;" +
            "-fx-padding: 14 40;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(211,47,47,0.6), 15, 0, 0, 6);";

        call108.setStyle(call108Style);
        call108.setOnMouseEntered(e -> call108.setStyle(call108Hover));
        call108.setOnMouseExited(e -> call108.setStyle(call108Style));
        call108.setOnAction(e -> showInfoBanner(
            "🚑 Calling 108 - Government Ambulance",
            "Dialing 108 ... Please stay on the line. Help is on the way.",
            SOS_RED, "#fdecee"
        ));

        emergencyCard.getChildren().addAll(ambIcon, emergText, emergSub, call108);
        content.getChildren().add(emergencyCard);

        // ================ EMERGENCY NUMBERS ================
        Label numbersTitle = new Label("Important Emergency Numbers");
        numbersTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        content.getChildren().add(numbersTitle);

        HBox numbersRow = new HBox(20);
        numbersRow.setMaxWidth(Double.MAX_VALUE);
        numbersRow.setFillHeight(true);

        VBox card1 = createEmergencyNumberCard("108", "Government Ambulance");
        VBox card2 = createEmergencyNumberCard("102", "Medical Emergency");
        VBox card3 = createEmergencyNumberCard("112", "National Emergency");
        VBox card4 = createEmergencyNumberCard("1098", "Women Helpline");

        HBox.setHgrow(card1, Priority.ALWAYS);
        HBox.setHgrow(card2, Priority.ALWAYS);
        HBox.setHgrow(card3, Priority.ALWAYS);
        HBox.setHgrow(card4, Priority.ALWAYS);

        numbersRow.getChildren().addAll(card1, card2, card3, card4);
        content.getChildren().add(numbersRow);

        // ================ QUICK ACTIONS CARD ================
        VBox actionsCard = new VBox(15);
        actionsCard.setStyle(CARD_STYLE);
        actionsCard.setPadding(new Insets(25));
        actionsCard.setMaxWidth(Double.MAX_VALUE);

        Label actionsTitle = new Label("Additional Options");
        actionsTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        HBox actionsRow = new HBox(15);
        actionsRow.setFillHeight(true);

        Button bookPrivateBtn = createActionButton("🚑 Book Private Ambulance");
        Button trackBtn = createActionButton("📍 Track Ambulance");
        Button firstAidBtn = createActionButton("🩹 First Aid Tips");

        HBox.setHgrow(bookPrivateBtn, Priority.ALWAYS);
        HBox.setHgrow(trackBtn, Priority.ALWAYS);
        HBox.setHgrow(firstAidBtn, Priority.ALWAYS);

        actionsRow.getChildren().addAll(bookPrivateBtn, trackBtn, firstAidBtn);

        actionsCard.getChildren().addAll(actionsTitle, actionsRow);
        content.getChildren().add(actionsCard);

        return content;
    }

    // ✅ Emergency number card
    private VBox createEmergencyNumberCard(String number, String description) {
        VBox card = new VBox(10);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(25, 20, 25, 20));
        card.setAlignment(Pos.CENTER);
        card.setMinHeight(180);
        card.setMaxWidth(Double.MAX_VALUE);

        Label numLabel = new Label(number);
        numLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: " + SOS_RED + ";");

        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: " + SECTION_HEADER + "; -fx-font-weight: bold;");
        descLabel.setWrapText(true);
        descLabel.setStyle(descLabel.getStyle() + "-fx-text-alignment: center;");

        // ✅ Call button - Emergency red
        Button callBtn = new Button("📞 Call");
        String callStyle =
            "-fx-background-color: " + SOS_RED + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-background-radius: 20; -fx-padding: 7 22;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(211,47,47,0.3), 8, 0, 0, 2);";
        String callHover =
            "-fx-background-color: " + SOS_RED_HOVER + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-background-radius: 20; -fx-padding: 7 22;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(211,47,47,0.5), 12, 0, 0, 4);";

        callBtn.setStyle(callStyle);
        callBtn.setOnMouseEntered(e -> callBtn.setStyle(callHover));
        callBtn.setOnMouseExited(e -> callBtn.setStyle(callStyle));
        callBtn.setOnAction(e -> showInfoBanner(
            "📞 Calling " + number,
            "Dialing " + number + " - " + description + " ... Please wait.",
            SOS_RED, "#fdecee"
        ));

        card.getChildren().addAll(numLabel, descLabel, callBtn);
        return card;
    }

    // ✅ Action button - Dark maroon theme (outline style)
    private Button createActionButton(String text) {
        Button btn = new Button(text);
        btn.setPrefHeight(45);
        btn.setMaxWidth(Double.MAX_VALUE);
        String normalStyle =
            "-fx-background-color: white;" +
            "-fx-text-fill: " + ACCENT_DARK + ";" +
            "-fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 25;" +
            "-fx-border-color: " + ACCENT_DARK + ";" +
            "-fx-border-width: 1.5; -fx-border-radius: 25;" +
            "-fx-padding: 8 20; -fx-cursor: hand;";
        String hoverStyle =
            "-fx-background-color: " + ACCENT_DARK + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 25;" +
            "-fx-border-color: " + ACCENT_DARK + ";" +
            "-fx-border-width: 1.5; -fx-border-radius: 25;" +
            "-fx-padding: 8 20; -fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(61,31,43,0.25), 8, 0, 0, 3);";

        btn.setStyle(normalStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(normalStyle));

        btn.setOnAction(e -> showInfoBanner(
            "ℹ " + text,
            "This feature is coming soon! We're working on it.",
            ACCENT_PINK, "#fdecee"
        ));

        return btn;
    }

    // ✅ Inline info banner (no Alert popup)
    private void showInfoBanner(String title, String message, String textColor, String bgColor) {
        infoBanner.getChildren().clear();

        HBox banner = new HBox(12);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setPadding(new Insets(14, 20, 14, 20));
        banner.setStyle(
            "-fx-background-color: " + bgColor + ";" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + textColor + ";" +
            "-fx-border-width: 1; -fx-border-radius: 12;"
        );

        VBox textBox = new VBox(3);
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: " + textColor + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label msgLbl = new Label(message);
        msgLbl.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 12px;");
        msgLbl.setWrapText(true);
        textBox.getChildren().addAll(titleLbl, msgLbl);
        HBox.setHgrow(textBox, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: " + textColor + ";" +
            "-fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-cursor: hand;"
        );
        closeBtn.setOnAction(e -> hideInfoBanner());

        banner.getChildren().addAll(textBox, closeBtn);
        infoBanner.getChildren().add(banner);
        infoBanner.setVisible(true);
        infoBanner.setManaged(true);
    }

    private void hideInfoBanner() {
        infoBanner.setVisible(false);
        infoBanner.setManaged(false);
        infoBanner.getChildren().clear();
    }
}
