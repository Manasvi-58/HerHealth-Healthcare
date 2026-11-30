
package com.core2web.view.patient;
import com.core2web.controller.patient.NutritionDashboardController;
import com.core2web.model.patient.NutritionDashboardModel;
import com.core2web.model.user.UserSession;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import java.util.function.Consumer;

public class NutritionDashboardTab {

    private DietSharedState state;
    private Consumer<String> switchTab;
    private NutritionDashboardController controller;

    public NutritionDashboardTab(DietSharedState state, Consumer<String> switchTab) {
        this.state = state;
        this.switchTab = switchTab;
        this.controller = new NutritionDashboardController();
    }

    public VBox getContent() {
        VBox content = new VBox(20);
        content.setFillWidth(true);
        content.getChildren().add(createNutritionCard());
        return content;
    }

    // ============ NUTRITION CARD ============
    private VBox createNutritionCard() {
        VBox card = HealthyDietPage.createCard();

        // ✅ Show logged-in user email in header
        String loggedInEmail = UserSession.getInstance().isLoggedIn()
                ? UserSession.getInstance().getLoggedInEmail()
                : "Not logged in";

        Label title = new Label("Nutrition Dashboard");
        title.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        Label sub = new Label("Today's intake against your personalised targets.  |  📧 " + loggedInEmail);
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");

        int score = state.getNutritionScore();

        HBox scoreRow = new HBox(30);
        scoreRow.setAlignment(Pos.CENTER_LEFT);
        scoreRow.setPadding(new Insets(15, 0, 15, 0));

        VBox scoreBox = new VBox(8);
        scoreBox.setAlignment(Pos.CENTER);
        scoreBox.setMinWidth(160);

        StackPane donut = createDonutScore(score);
        Label scoreLbl = new Label("NUTRITION SCORE");
        scoreLbl.setStyle(
            "-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";"
        );
        Label scoreDesc = new Label(state.getScoreLabel());
        scoreDesc.setStyle(
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        Label scoreHint = new Label("Updates as you tick meals,\nwater and produce.");
        scoreHint.setStyle("-fx-font-size: 11px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");
        scoreHint.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        scoreBox.getChildren().addAll(donut, scoreLbl, scoreDesc, scoreHint);

        // Nutrient Grid
        GridPane nutrientGrid = new GridPane();
        nutrientGrid.setHgap(25);
        nutrientGrid.setVgap(15);
        HBox.setHgrow(nutrientGrid, Priority.ALWAYS);

        ColumnConstraints nc = new ColumnConstraints();
        nc.setPercentWidth(50);
        nutrientGrid.getColumnConstraints().addAll(nc, nc);

        int consumedCals = 0, consumedProtein = 0, consumedFibre = 0;
        double consumedIron = 0.0;
        int targetCals = 0, targetProtein = 0, targetFibre = 0;
        double targetIron = 0.0;

        for (DietSharedState.MealData meal : state.getTodaysMeals()) {
            int cal = parseInt(meal.calories);
            int pro = parseInt(meal.protein);
            int fib = parseInt(meal.fibre);
            double iron = parseDouble(meal.iron);

            targetCals += cal;
            targetProtein += pro;
            targetFibre += fib;
            targetIron += iron;

            if (state.isMealChecked(meal.type)) {
                consumedCals += cal;
                consumedProtein += pro;
                consumedFibre += fib;
                consumedIron += iron;
            }
        }

        if (targetCals == 0) targetCals = 2000;
        if (targetProtein == 0) targetProtein = 60;
        if (targetFibre == 0) targetFibre = 25;
        if (targetIron == 0) targetIron = 18;

        int consumedWater = state.getWaterCount() * 240;
        int targetWater = 2400;
        int consumedVeg = state.getVegCount();
        int targetVeg = 3;
        int consumedFruit = state.getFruitCount();

        nutrientGrid.add(createNutrientBar("Calories", consumedCals, targetCals, "kcal"), 0, 0);
        nutrientGrid.add(createNutrientBar("Protein", consumedProtein, targetProtein, "g"), 1, 0);
        nutrientGrid.add(createNutrientBar("Fibre", consumedFibre, targetFibre, "g"), 0, 1);
        nutrientGrid.add(createNutrientBar("Iron", (int) consumedIron, (int) targetIron, "mg"), 1, 1);
        nutrientGrid.add(createNutrientBar("Water", consumedWater, targetWater, "ml"), 0, 2);
        nutrientGrid.add(createNutrientBar("Vegetables", consumedVeg, targetVeg, "servings"), 1, 2);

        scoreRow.getChildren().addAll(scoreBox, nutrientGrid);

        // Summary Cards
        HBox summaryCards = new HBox(15);
        summaryCards.setFillHeight(true);
        VBox s1 = createSummaryCard("MEALS LOGGED", state.getMealsLoggedCount() + "/4");
        VBox s2 = createSummaryCard("WATER", state.getWaterCount() + " glasses");
        VBox s3 = createSummaryCard("FRUITS", state.getFruitCount() + " servings");
        VBox s4 = createSummaryCard("VEGETABLES", state.getVegCount() + " servings");
        HBox.setHgrow(s1, Priority.ALWAYS);
        HBox.setHgrow(s2, Priority.ALWAYS);
        HBox.setHgrow(s3, Priority.ALWAYS);
        HBox.setHgrow(s4, Priority.ALWAYS);
        summaryCards.getChildren().addAll(s1, s2, s3, s4);

        // ✅ Firebase Save Button with email
        Button saveBtn = new Button("💾 Save");
        saveBtn.setStyle(
            "-fx-background-color: " + HealthyDietPage.ACCENT_PINK +
            "; -fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            " -fx-padding: 10 25; -fx-background-radius: 8; -fx-cursor: hand;"
        );

        Label statusLbl = new Label("");
        statusLbl.setStyle("-fx-font-size: 12px;");

        final int fConsumedCals = consumedCals;
        final int fConsumedProtein = consumedProtein;
        final int fConsumedFibre = consumedFibre;
        final double fConsumedIron = consumedIron;
        final int fTargetCals = targetCals;
        final int fTargetProtein = targetProtein;
        final int fTargetFibre = targetFibre;
        final double fTargetIron = targetIron;

        saveBtn.setOnAction(e -> {

            // ✅ Check login first
            if (!UserSession.getInstance().isLoggedIn()) {
                statusLbl.setText("❌ Please login first!");
                statusLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: red;");
                return;
            }

            saveBtn.setDisable(true);
            statusLbl.setText("⏳ Saving for " + UserSession.getInstance().getLoggedInEmail() + "...");
            statusLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: orange;");

            NutritionDashboardModel model = new NutritionDashboardModel();
            model.setUserEmail(UserSession.getInstance().getLoggedInEmail());
            model.setDate(NutritionDashboardController.getTodayDate());
            model.setNutritionScore(score);
            model.setScoreLabel(state.getScoreLabel());

            model.setConsumedCalories(fConsumedCals);
            model.setConsumedProtein(fConsumedProtein);
            model.setConsumedFibre(fConsumedFibre);
            model.setConsumedIron(fConsumedIron);
            model.setConsumedWater(consumedWater);
            model.setConsumedVegetables(consumedVeg);
            model.setConsumedFruits(consumedFruit);

            model.setTargetCalories(fTargetCals);
            model.setTargetProtein(fTargetProtein);
            model.setTargetFibre(fTargetFibre);
            model.setTargetIron(fTargetIron);
            model.setTargetWater(targetWater);
            model.setTargetVegetables(targetVeg);

            model.setMealsLogged(state.getMealsLoggedCount());
            model.setTotalMeals(4);

            new Thread(() -> {
                boolean success = controller.saveNutritionData(model);
                Platform.runLater(() -> {
                    saveBtn.setDisable(false);
                    if (success) {
                        statusLbl.setText("✅ Saved for " + UserSession.getInstance().getLoggedInEmail() + " !");
                        statusLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: green;");
                    } else {
                        statusLbl.setText("❌ Failed to save. Try again.");
                        statusLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: red;");
                    }
                });
            }).start();
        });

        HBox actionRow = new HBox(15);
        actionRow.setAlignment(Pos.CENTER_LEFT);
        actionRow.setPadding(new Insets(10, 0, 0, 0));
        actionRow.getChildren().addAll(saveBtn, statusLbl);

        card.getChildren().addAll(title, sub, scoreRow, summaryCards, actionRow);
        return card;
    }

    private int parseInt(String s) {
        if (s == null) return 0;
        try { return Integer.parseInt(s.replaceAll("[^0-9]", "")); }
        catch (Exception e) { return 0; }
    }

    private double parseDouble(String s) {
        if (s == null) return 0.0;
        try { return Double.parseDouble(s.replaceAll("[^0-9.]", "")); }
        catch (Exception e) { return 0.0; }
    }

    private StackPane createDonutScore(int score) {
        StackPane stack = new StackPane();
        Canvas canvas = new Canvas(130, 130);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.setLineWidth(12);
        gc.setStroke(Color.web("#F5E6EA"));
        gc.strokeArc(15, 15, 100, 100, 0, 360, ArcType.OPEN);

        gc.setStroke(Color.web(HealthyDietPage.ACCENT_PINK));
        gc.strokeArc(15, 15, 100, 100, 90, -(score * 3.6), ArcType.OPEN);

        VBox text = new VBox(2);
        text.setAlignment(Pos.CENTER);
        Label scoreLbl = new Label(String.valueOf(score));
        scoreLbl.setStyle(
            "-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        text.getChildren().add(scoreLbl);
        stack.getChildren().addAll(canvas, text);
        return stack;
    }
    private VBox createNutrientBar(String name, int current, int target, String unit) {
        VBox box = new VBox(4);
        HBox top = new HBox();
        Label nameLbl = new Label(name);
        nameLbl.setStyle(
            "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label valueLbl = new Label(current + " / " + target + " " + unit);
        valueLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");
        top.getChildren().addAll(nameLbl, sp, valueLbl);

        StackPane barBg = new StackPane();
        barBg.setMinHeight(6);
        barBg.setMaxHeight(6);
        barBg.setStyle("-fx-background-color: #F5E6EA; -fx-background-radius: 5;");

        Region fill = new Region();
        fill.setMinHeight(6);
        fill.setMaxHeight(6);
        double pct = target > 0 ? Math.min((double) current / target, 1.0) : 0;
        fill.setStyle(
            "-fx-background-color: " + HealthyDietPage.ACCENT_PINK + "; -fx-background-radius: 5;"
        );
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);
        barBg.getChildren().add(fill);
        fill.prefWidthProperty().bind(barBg.widthProperty().multiply(pct));

        box.getChildren().addAll(top, barBg);
        return box;
    }

    private VBox createSummaryCard(String label, String value) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(15));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
            "-fx-background-color: " + HealthyDietPage.TAG_BG +
            "; -fx-background-radius: 12; -fx-border-color: " + HealthyDietPage.BORDER_COLOR +
            "; -fx-border-width: 1; -fx-border-radius: 12;"
        );
        Label lbl = new Label(label);
        lbl.setStyle(
            "-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";"
        );
        Label val = new Label(value);
        val.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";");
        card.getChildren().addAll(lbl, val);
        return card;
    }
}

