
package com.core2web.view.patient;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;

public class HealthyDietPage {
    private Runnable backCallback;
    private VBox rootPage;
    private VBox tabContentArea;
    private String activeTab = "Diet Profile";
    private HBox tabNavContainer;

    // Shared state across all tabs
    private DietSharedState sharedState;

    private boolean planGenerated = false;

    // ============ THEME COLORS ============
    public static final String PRIMARY_PINK = "#b7135b";
    public static final String ACCENT_PINK = "#b7135b";
    public static final String DARK_BG = "#3d1f2b";
    public static final String LIGHT_BG = "#f8dbe3";
    public static final String CARD_BG = "#FFFFFF";
    public static final String TEXT_DARK = "#170b23";
    public static final String SECTION_HEADER = "#855065";
    public static final String TEXT_ALT = "#613045";
    public static final String BORDER_COLOR = "#f3c2cd";
    public static final String TAG_BG = "#FDF7F9";
    public static final String TAKEN_GREEN = "#00796b";
    public static final String DUE_RED = "#d32f2f";
    public static final String SUCCESS_BG = "#e0f2f1";
    public static final String SUCCESS_TEXT = "#00796b";
    public static final String WARNING_BG = "#fff3e0";
    public static final String WARNING_TEXT = "#e65100";

    public static final String COMMON_CARD_STYLE =
        "-fx-background-color: #FFFFFF;" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: #f3c2cd;" +
        "-fx-border-width: 1.5;" +
        "-fx-border-radius: 18;" +
        "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.05), 15, 0.1, 0, 4);";

    public HealthyDietPage(Runnable backCallback) {
        this.backCallback = backCallback;
        this.sharedState = new DietSharedState();
    }

    public VBox getPage() {
        rootPage = new VBox(20);
        rootPage.setPadding(new Insets(35, 40, 40, 40));
        rootPage.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        rootPage.setFillWidth(true);

        VBox headerBox = createPageHeader();
        rootPage.getChildren().add(headerBox);

        HBox conditionTags = createConditionTags();
        rootPage.getChildren().add(conditionTags);

        tabNavContainer = createTabNavigation();
        rootPage.getChildren().add(tabNavContainer);

        tabContentArea = new VBox(20);
        tabContentArea.setFillWidth(true);
        loadTabContent(activeTab);
        rootPage.getChildren().add(tabContentArea);

        return rootPage;
    }

    // ✅ Called by DietProfileTab when user presses "Save Profile"
    public void onProfileSaved() {
        planGenerated = true;
        switchTab("AI Diet Plan");
    }

    public boolean isPlanGenerated() {
        return planGenerated;
    }

    private VBox createPageHeader() {
        VBox titleBox = new VBox(5);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("AI Diet Coach");
        title.setStyle(
            "-fx-font-family: 'Georgia';" +
            "-fx-font-size: 32px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + TEXT_DARK + ";"
        );

        Label sub = new Label(
            "Your diet profile drives an AI meal plan, a nutrition score, a live food scanner and daily habit tracking."
        );
        sub.setStyle(
            "-fx-text-fill: " + SECTION_HEADER + ";" +
            "-fx-font-size: 14px;"
        );
        sub.setWrapText(true);

        titleBox.getChildren().addAll(title, sub);
        return titleBox;
    }

    private HBox createConditionTags() {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(0, 0, 5, 0));

        String[] tags = { "PCOS", "Thyroid disorder", "Anemia", "PCOD" };
        for (String tag : tags) {
            box.getChildren().add(createConditionLabel(tag, false));
        }
        box.getChildren().add(createConditionLabel("Balance hormones (PCOS/PCOD)", true));
        return box;
    }

    private Label createConditionLabel(String text, boolean highlighted) {
        Label tag = new Label(text);
        String bg = highlighted ? SUCCESS_BG : "white";
        String textColor = highlighted ? SUCCESS_TEXT : TEXT_DARK;
        String border = highlighted ? SUCCESS_TEXT : BORDER_COLOR;
        tag.setStyle(
            "-fx-background-color: " + bg + ";" +
            "-fx-text-fill: " + textColor + ";" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 6 14;" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: " + border + ";" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 20;"
        );
        return tag;
    }

    private HBox createTabNavigation() {
        HBox tabNav = new HBox(0);
        tabNav.setAlignment(Pos.CENTER_LEFT);
        tabNav.setStyle(
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 0 0 1.5 0;"
        );

        String[] tabs = {
            "Diet Profile", "AI Diet Plan", "Nutrition Dashboard",
            "Ask AI", "Food Scanner", "Progress"
        };

        for (String tab : tabs) {
            Button tabBtn = new Button(tab);
            boolean isActive = tab.equals(activeTab);

            String style;
            if (isActive) {
                style =
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: " + ACCENT_PINK + ";" +
                    "-fx-font-size: 14px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-cursor: hand;" +
                    "-fx-border-color: " + ACCENT_PINK + ";" +
                    "-fx-border-width: 0 0 2.5 0;" +
                    "-fx-padding: 12 20;" +
                    "-fx-background-radius: 0;";
            } else {
                style =
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: " + SECTION_HEADER + ";" +
                    "-fx-font-size: 14px;" +
                    "-fx-cursor: hand;" +
                    "-fx-border-color: transparent;" +
                    "-fx-border-width: 0 0 2.5 0;" +
                    "-fx-padding: 12 20;" +
                    "-fx-background-radius: 0;";
            }
            tabBtn.setStyle(style);

            String hoverStyle =
                "-fx-background-color: " + TAG_BG + ";" +
                "-fx-text-fill: " + ACCENT_PINK + ";" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;" +
                "-fx-border-color: " + ACCENT_PINK + "55;" +
                "-fx-border-width: 0 0 2.5 0;" +
                "-fx-padding: 12 20;" +
                "-fx-background-radius: 0;";

            String finalStyle = style;
            if (!isActive) {
                tabBtn.setOnMouseEntered(e -> tabBtn.setStyle(hoverStyle));
                tabBtn.setOnMouseExited(e -> tabBtn.setStyle(finalStyle));
            }

            tabBtn.setOnAction(e -> {
                activeTab = tab;
                refreshTabNavigation();
                loadTabContent(tab);
            });

            tabNav.getChildren().add(tabBtn);
        }
        return tabNav;
    }

    private void refreshTabNavigation() {
        HBox newTabNav = createTabNavigation();
        int index = rootPage.getChildren().indexOf(tabNavContainer);
        if (index >= 0) {
            rootPage.getChildren().set(index, newTabNav);
            tabNavContainer = newTabNav;
        }
    }

    private void loadTabContent(String tab) {
        tabContentArea.getChildren().clear();

        try {
            switch (tab) {
                case "Diet Profile":
                    DietProfileTab profileTab = new DietProfileTab(sharedState, this::switchTab, this::onProfileSaved);
                    tabContentArea.getChildren().add(profileTab.getContent());
                    break;

                case "AI Diet Plan":
                    AIDietPlanTab planTab = new AIDietPlanTab(sharedState, this::switchTab, planGenerated);
                    tabContentArea.getChildren().add(planTab.getContent());
                    break;

                case "Nutrition Dashboard":
                    NutritionDashboardTab dashTab = new NutritionDashboardTab(sharedState, this::switchTab);
                    tabContentArea.getChildren().add(dashTab.getContent());
                    break;

                case "Ask AI":
                    AskAITab askTab = new AskAITab(sharedState);
                    tabContentArea.getChildren().add(askTab.getContent());
                    break;

                case "Food Scanner":
                    FoodScannerTab scannerTab = new FoodScannerTab(sharedState);
                    tabContentArea.getChildren().add(scannerTab.getContent());
                    break;

                case "Progress":
                    ProgressTab progressTab = new ProgressTab(sharedState);
                    tabContentArea.getChildren().add(progressTab.getContent());
                    break;

                default:
                    tabContentArea.getChildren().add(createPlaceholder(tab));
                    break;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            tabContentArea.getChildren().add(createPlaceholder(tab));
        }
    }

    public void switchTab(String tabName) {
        activeTab = tabName;
        refreshTabNavigation();
        loadTabContent(tabName);
    }

    private VBox createPlaceholder(String name) {
        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);
        box.setMinHeight(400);
        box.setStyle(COMMON_CARD_STYLE);
        box.setPadding(new Insets(40));
        Label lbl = new Label("🚧 " + name + " - Coming Soon");
        lbl.setStyle(
            "-fx-font-family: 'Georgia';" +
            "-fx-font-size: 22px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + SECTION_HEADER + ";"
        );
        box.getChildren().add(lbl);
        return box;
    }

    // ============ STATIC HELPERS ============
    public static VBox createCard() {
        VBox card = new VBox(10);
        card.setStyle(COMMON_CARD_STYLE);
        card.setPadding(new Insets(20));
        card.setFillWidth(true);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    public static Label createNutrientPill(String text) {
        Label lbl = new Label(text);
        lbl.setStyle(
            "-fx-background-color: " + TAG_BG + ";" +
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-font-size: 10px;" +
            "-fx-padding: 3 8;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 10;"
        );
        return lbl;
    }

    public static Label createGiPill(String text) {
        Label lbl = new Label(text);
        lbl.setStyle(
            "-fx-background-color: " + SUCCESS_BG + ";" +
            "-fx-text-fill: " + SUCCESS_TEXT + ";" +
            "-fx-font-size: 10px;" +
            "-fx-padding: 3 8;" +
            "-fx-background-radius: 10;" +
            "-fx-font-weight: bold;"
        );
        return lbl;
    }

    public static HBox createDisclaimer() {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(12, 15, 12, 15));
        box.setStyle(
            "-fx-background-color: " + WARNING_BG + ";" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #ffcc80;" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 10;"
        );
        Label icon = new Label("⚠");
        icon.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + WARNING_TEXT + ";"
        );
        Label text = new Label(
            "AI diet guidance is educational. It is not a prescription — confirm changes with your doctor or a registered dietitian."
        );
        text.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: " + WARNING_TEXT + ";"
        );
        text.setWrapText(true);
        HBox.setHgrow(text, Priority.ALWAYS);
        box.getChildren().addAll(icon, text);
        return box;
    }

    public static VBox createTargetItem(String label, String value) {
        VBox box = new VBox(3);
        box.setAlignment(Pos.CENTER);
        Label lbl = new Label(label);
        lbl.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + SECTION_HEADER + ";"
        );
        Label val = new Label(value);
        val.setStyle(
            "-fx-font-family: 'Georgia';" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + TEXT_DARK + ";"
        );
        box.getChildren().addAll(lbl, val);
        return box;
    }
}
