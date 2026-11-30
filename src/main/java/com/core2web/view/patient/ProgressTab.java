
package com.core2web.view.patient;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class ProgressTab {
    private DietSharedState state;

    public ProgressTab(DietSharedState state) {
        this.state = state;
    }

    public VBox getContent() {
        VBox content = new VBox(20);
        content.setFillWidth(true);

        content.getChildren().addAll(
            createSummaryCards(),
            createDailyHabitCard()
        );
        return content;
    }

    // ============ SUMMARY CARDS ============
    private HBox createSummaryCards() {
        HBox row = new HBox(15);
        row.setFillHeight(true);

        int todayScore = state.getNutritionScore();
        String badge;
        String badgeColor;
        
        if (todayScore >= 75) {
            badge = "Great job";
            badgeColor = HealthyDietPage.TAKEN_GREEN;
        } else if (todayScore >= 50) {
            badge = "On track";
            badgeColor = "#4A90D9";
        } else {
            badge = "Needs work";
            badgeColor = HealthyDietPage.DUE_RED;
        }

        VBox c1 = createScoreCard("TODAY'S SCORE", String.valueOf(todayScore), badge, badgeColor);
        HBox.setHgrow(c1, Priority.ALWAYS);

        row.getChildren().addAll(c1);
        return row;
    }

    private VBox createScoreCard(String label, String value, String badge, String badgeColor) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(18));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(HealthyDietPage.COMMON_CARD_STYLE);

        Label lbl = new Label(label);
        lbl.setStyle(
            "-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";"
        );

        Label val = new Label(value);
        val.setStyle(
            "-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );

        Label badgeLbl = new Label(badge);
        badgeLbl.setStyle(
            "-fx-background-color: " + badgeColor + "22; -fx-text-fill: " + badgeColor +
            "; -fx-padding: 3 10; -fx-background-radius: 12; -fx-font-size: 10px; -fx-font-weight: bold;"
        );

        card.getChildren().addAll(lbl, val, badgeLbl);
        return card;
    }

    // ============ DAILY HABITS ============
    private VBox createDailyHabitCard() {
        VBox card = HealthyDietPage.createCard();

        Label title = new Label("Daily habit summary");
        title.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        Label sub = new Label("What today looks like so far.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");

        int consumedProtein = 0;
        double consumedIron = 0.0;
        int targetProtein = 0;
        double targetIron = 0.0;

        for (DietSharedState.MealData meal : state.getTodaysMeals()) {
            int pro = parseInt(meal.protein);
            double iron = parseDouble(meal.iron);
            targetProtein += pro;
            targetIron += iron;
            if (state.isMealChecked(meal.type)) {
                consumedProtein += pro;
                consumedIron += iron;
            }
        }

        if (targetProtein == 0) targetProtein = 60;
        if (targetIron == 0) targetIron = 18;

        VBox list = new VBox(0);
        list.getChildren().addAll(
            createHabitRow("🍽", "Meals", state.getMealsLoggedCount() + " of " + Math.max(state.getTodaysMeals().size(), 1) + " meals"),
            createHabitRow("💧", "Water", (state.getWaterCount() * 240) + " ml of 2400 ml"),
            createHabitRow("🍎", "Fruits", state.getFruitCount() + " of 2 servings"),
            createHabitRow("🥦", "Vegetables", state.getVegCount() + " of 3 servings"),
            createHabitRow("🥩", "Protein", consumedProtein + " g of " + targetProtein + " g"),
            createHabitRow("⚙", "Iron", String.format("%.1f mg of %.0f mg", consumedIron, targetIron))
        );

        card.getChildren().addAll(title, sub, list);
        return card;
    }

    private int parseInt(String s) {
        if (s == null) return 0;
        try {
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private double parseDouble(String s) {
        if (s == null) return 0.0;
        try {
            return Double.parseDouble(s.replaceAll("[^0-9.]", ""));
        } catch (Exception e) {
            return 0.0;
        }
    }

    private HBox createHabitRow(String icon, String name, String value) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 5, 12, 5));
        row.setStyle("-fx-border-color: " + HealthyDietPage.BORDER_COLOR + "; -fx-border-width: 0 0 1 0;");

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 16px;");
        iconLbl.setMinWidth(30);

        Label nameLbl = new Label(name);
        nameLbl.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label valLbl = new Label(value);
        valLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");

        row.getChildren().addAll(iconLbl, nameLbl, sp, valLbl);
        return row;
    }
}
