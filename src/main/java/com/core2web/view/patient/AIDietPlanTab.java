
package com.core2web.view.patient;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import java.util.function.Consumer;
import com.core2web.services.ai_services.DietPlanAIService;
import com.core2web.services.ai_services.DietPlanAIService.PlanResult;

public class AIDietPlanTab {
    private DietSharedState state;
    private Consumer<String> switchTab;
    private final DietPlanAIService aiService;
    private VBox rootContent;
    private boolean shouldGenerate;

    // AI plan info
    private String planSummary = "";
    private int totalCalories = 0, totalProtein = 0, totalFibre = 0, totalSugar = 0;
    private double totalIron = 0.0;
    private int targetCalories = 0, targetProtein = 0, targetFibre = 0, targetSugar = 0;
    private double targetIron = 0.0;

    private boolean planLoading = false;

    // Preserve a previously generated plan in the static cache.
    private static PlanResult cachedPlan = null;

    public AIDietPlanTab(DietSharedState state, Consumer<String> switchTab, boolean shouldGenerate) {
        this.state = state;
        this.switchTab = switchTab;
        this.shouldGenerate = shouldGenerate;
        this.aiService = new DietPlanAIService();
    }

    public VBox getContent() {
        rootContent = new VBox(20);
        rootContent.setFillWidth(true);

        // Display the cached plan when one is available.
        // Avoid making another AI request.
        if (cachedPlan != null) {
            applyCachedPlan();
            renderNormalView();
        } else if (shouldGenerate) {
            // ✅ First time — Save Profile pressed
            state.getTodaysMeals().clear();
            showLoadingView("🤖 AI is generating your personalised diet plan...");
            loadPlanAsync();
        } else {
            // ✅ User clicked AI Diet Plan tab directly without saving profile
            showEmptyView();
        }

        return rootContent;
    }

    private void applyCachedPlan() {
        state.getTodaysMeals().clear();
        state.getTodaysMeals().addAll(cachedPlan.meals);
        planSummary = cachedPlan.planSummary;
        totalCalories = cachedPlan.totalCalories;
        totalProtein = cachedPlan.totalProtein;
        totalFibre = cachedPlan.totalFibre;
        totalIron = cachedPlan.totalIron;
        totalSugar = cachedPlan.totalSugar;
        targetCalories = cachedPlan.targetCalories;
        targetProtein = cachedPlan.targetProtein;
        targetFibre = cachedPlan.targetFibre;
        targetIron = cachedPlan.targetIron;
        targetSugar = cachedPlan.targetSugar;
    }

    private void showEmptyView() {
        VBox card = HealthyDietPage.createCard();
        card.setAlignment(Pos.CENTER);
        card.setPrefHeight(400);
        Label icon = new Label("📋");
        icon.setStyle("-fx-font-size: 48px;");
        Label l = new Label("No diet plan generated yet");
        l.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";");
        Label sub = new Label("Please fill in your Diet Profile and press \"Save Profile\" to generate your plan.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");
        sub.setWrapText(true);
        sub.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Button goBtn = new Button("Go to Diet Profile");
        goBtn.setStyle(
            "-fx-background-color: " + HealthyDietPage.ACCENT_PINK +
            "; -fx-text-fill: white; -fx-background-radius: 20;" +
            " -fx-padding: 10 24; -fx-cursor: hand; -fx-font-size: 13px; -fx-font-weight: bold;"
        );
        goBtn.setOnAction(e -> switchTab.accept("Diet Profile"));

        card.getChildren().addAll(icon, l, sub, goBtn);
        rootContent.getChildren().setAll(card);
    }

    // ==================== AI ASYNC LOAD ====================
    private void loadPlanAsync() {
        if (planLoading) return;
        planLoading = true;

        Task<PlanResult> task = new Task<>() {
            @Override
            protected PlanResult call() throws Exception {
                return aiService.generatePlan(state);
            }
        };
        task.setOnSucceeded(e -> Platform.runLater(() -> {
            PlanResult r = task.getValue();
            cachedPlan = r; // ✅ cache the plan
            state.getTodaysMeals().clear();
            state.getTodaysMeals().addAll(r.meals);

            planSummary = r.planSummary;
            totalCalories = r.totalCalories;
            totalProtein = r.totalProtein;
            totalFibre = r.totalFibre;
            totalIron = r.totalIron;
            totalSugar = r.totalSugar;
            targetCalories = r.targetCalories;
            targetProtein = r.targetProtein;
            targetFibre = r.targetFibre;
            targetIron = r.targetIron;
            targetSugar = r.targetSugar;

            planLoading = false;
            renderNormalView();
        }));
        task.setOnFailed(e -> Platform.runLater(() -> {
            planLoading = false;
            task.getException().printStackTrace();
            showErrorView(task.getException().getMessage());
        }));
        new Thread(task, "AI-Diet-Loader").start();
    }

    private void showLoadingView(String msg) {
        VBox card = HealthyDietPage.createCard();
        card.setAlignment(Pos.CENTER);
        card.setPrefHeight(400);
        ProgressIndicator pi = new ProgressIndicator();
        pi.setPrefSize(50, 50);
        Label l = new Label(msg);
        l.setStyle("-fx-font-size: 14px; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";");
        card.getChildren().addAll(pi, l);
        rootContent.getChildren().setAll(card);
    }

    private void showErrorView(String msg) {
        VBox card = HealthyDietPage.createCard();
        Label l = new Label("⚠️ Failed to generate plan: " + msg);
        l.setStyle("-fx-font-size: 13px; -fx-text-fill: #b00020;");
        l.setWrapText(true);
        Button retry = new Button("Retry");
        retry.setStyle("-fx-background-color: " + HealthyDietPage.ACCENT_PINK
                + "; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 8 20; -fx-cursor: hand;");
        retry.setOnAction(e -> {
            showLoadingView("🔄 Retrying...");
            loadPlanAsync();
        });
        card.getChildren().addAll(l, retry);
        rootContent.getChildren().setAll(card);
    }

    // ==================== NORMAL RENDER ====================
    private void renderNormalView() {
        rootContent.getChildren().setAll(
            createMealPlanCard(),
            createTrackingCard()
        );
    }

    // Re-render locally without making another AI request.
    private void refreshLocalView() {
        renderNormalView();
    }

    // ============ MEAL PLAN CARD ============
    private VBox createMealPlanCard() {
        VBox card = HealthyDietPage.createCard();

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox headerText = new VBox(3);
        Label title = new Label("Today's AI personalised plan");
        title.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        Label sub = new Label(planSummary);
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");
        headerText.getChildren().addAll(title, sub);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button regenBtn = new Button("🔄 Regenerate");
        regenBtn.setStyle(
            "-fx-background-color: " + HealthyDietPage.ACCENT_PINK +
            "; -fx-text-fill: white; -fx-background-radius: 20;" +
            " -fx-padding: 8 16; -fx-cursor: hand; -fx-font-size: 12px; -fx-font-weight: bold;"
        );
        regenBtn.setOnAction(e -> {
            cachedPlan = null;
            state.getTodaysMeals().clear();
            showLoadingView("🤖 Regenerating your plan...");
            loadPlanAsync();
        });

        Button editBtn = new Button("⟳ Edit profile");
        editBtn.setStyle(
            "-fx-background-color: white; -fx-text-fill: " + HealthyDietPage.TEXT_DARK +
            "; -fx-border-color: " + HealthyDietPage.BORDER_COLOR +
            "; -fx-border-radius: 20; -fx-background-radius: 20;" +
            " -fx-padding: 8 16; -fx-cursor: hand; -fx-font-size: 12px;"
        );
        editBtn.setOnAction(e -> switchTab.accept("Diet Profile"));

        HBox btnBox = new HBox(8, regenBtn, editBtn);
        header.getChildren().addAll(headerText, sp, btnBox);

        GridPane mealGrid = new GridPane();
        mealGrid.setHgap(15);
        mealGrid.setVgap(15);
        mealGrid.setPadding(new Insets(10, 0, 10, 0));

        ColumnConstraints col = new ColumnConstraints();
        col.setPercentWidth(50);
        mealGrid.getColumnConstraints().addAll(col, col);

        for (int i = 0; i < state.getTodaysMeals().size(); i++) {
            DietSharedState.MealData meal = state.getTodaysMeals().get(i);
            mealGrid.add(createMealCard(meal), i % 2, i / 2);
        }

        HBox summaryBox = new HBox(30);
        summaryBox.setAlignment(Pos.CENTER);
        summaryBox.setPadding(new Insets(15, 0, 10, 0));
        summaryBox.getChildren().addAll(
            HealthyDietPage.createTargetItem("PLAN CALORIES", totalCalories + " / " + targetCalories + " kcal"),
            HealthyDietPage.createTargetItem("PROTEIN", totalProtein + " / " + targetProtein + " g"),
            HealthyDietPage.createTargetItem("FIBRE", totalFibre + " / " + targetFibre + " g"),
            HealthyDietPage.createTargetItem("IRON",
                    String.format("%.1f", totalIron) + " / " + String.format("%.0f", targetIron) + " mg"),
            HealthyDietPage.createTargetItem("SUGAR", totalSugar + " / " + targetSugar + " g max")
        );

        HBox disclaimer = HealthyDietPage.createDisclaimer();

        card.getChildren().addAll(header, mealGrid, summaryBox, disclaimer);
        return card;
    }

    private VBox createMealCard(DietSharedState.MealData meal) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(15));
        card.setStyle(
            "-fx-background-color: " + HealthyDietPage.TAG_BG +
            "; -fx-background-radius: 12; -fx-border-color: " + HealthyDietPage.BORDER_COLOR +
            "; -fx-border-width: 1; -fx-border-radius: 12;"
        );

        HBox head = new HBox();
        head.setAlignment(Pos.CENTER_LEFT);
        Label emojiLbl = new Label(meal.emoji + "  " + meal.type);
        emojiLbl.setStyle(
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label timeLbl = new Label(meal.time);
        timeLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");
        head.getChildren().addAll(emojiLbl, sp, timeLbl);

        Label nameLbl = new Label(meal.name);
        nameLbl.setStyle(
            "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        nameLbl.setWrapText(true);

        Label portionLbl = new Label(meal.portion);
        portionLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");

        Label whyLbl = new Label("Why: " + meal.why);
        whyLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");
        whyLbl.setWrapText(true);

        FlowPane nutrients = new FlowPane(6, 6);
        nutrients.getChildren().addAll(
            HealthyDietPage.createNutrientPill(meal.calories + " kcal"),
            HealthyDietPage.createNutrientPill(meal.protein + " protein"),
            HealthyDietPage.createNutrientPill(meal.fibre + " fibre"),
            HealthyDietPage.createNutrientPill(meal.iron + " iron"),
            HealthyDietPage.createGiPill("Low GI")
        );

        Label swapLbl = new Label("Swap with: " + meal.swap);
        swapLbl.setStyle(
            "-fx-font-size: 11px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER +
            "; -fx-font-style: italic;"
        );
        swapLbl.setWrapText(true);

        card.getChildren().addAll(head, nameLbl, portionLbl, whyLbl, nutrients, swapLbl);
        return card;
    }

    // ============ TRACKING CARD ============
    private VBox createTrackingCard() {
        VBox card = HealthyDietPage.createCard();

        Label title = new Label("Today's tracking");
        title.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        Label sub = new Label("Tick each meal, then log water, fruits and vegetables.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");

        GridPane checkGrid = new GridPane();
        checkGrid.setHgap(15);
        checkGrid.setVgap(15);
        checkGrid.setPadding(new Insets(10, 0, 10, 0));
        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(50);
        checkGrid.getColumnConstraints().addAll(c, c);

        for (int i = 0; i < state.getTodaysMeals().size(); i++) {
            DietSharedState.MealData meal = state.getTodaysMeals().get(i);
            checkGrid.add(createMealCheckItem(meal), i % 2, i / 2);
        }

        HBox counters = new HBox(15);
        counters.setFillHeight(true);
        // Refresh locally without making another AI request.
        VBox w = createCounter("💧", "Water", state.getWaterCount(), 10, "glasses",
            v -> { state.setWaterCount(v); refreshLocalView(); });
        VBox f = createCounter("🍇", "Fruits", state.getFruitCount(), 2, "servings",
            v -> { state.setFruitCount(v); refreshLocalView(); });
        VBox v = createCounter("🥦", "Vegetables", state.getVegCount(), 3, "servings",
            val -> { state.setVegCount(val); refreshLocalView(); });
        HBox.setHgrow(w, Priority.ALWAYS);
        HBox.setHgrow(f, Priority.ALWAYS);
        HBox.setHgrow(v, Priority.ALWAYS);
        counters.getChildren().addAll(w, f, v);

        card.getChildren().addAll(title, sub, checkGrid, counters);
        return card;
    }

    private HBox createMealCheckItem(DietSharedState.MealData meal) {
        HBox item = new HBox(12);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(12));

        boolean checked = state.isMealChecked(meal.type);
        String bg = checked ? "#F5E6EA" : "white";
        String border = checked ? HealthyDietPage.ACCENT_PINK : HealthyDietPage.BORDER_COLOR;
        item.setStyle(
            "-fx-background-color: " + bg + "; -fx-background-radius: 12;" +
            " -fx-border-color: " + border + "; -fx-border-width: 1.5;" +
            " -fx-border-radius: 12; -fx-cursor: hand;"
        );

        StackPane check = new StackPane();
        Circle circle = new Circle(11);
        circle.setFill(checked ? Color.web(HealthyDietPage.ACCENT_PINK) : Color.WHITE);
        circle.setStroke(Color.web(checked ? HealthyDietPage.ACCENT_PINK : HealthyDietPage.BORDER_COLOR));
        circle.setStrokeWidth(2);
        Label tick = new Label(checked ? "✓" : "");
        tick.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");
        check.getChildren().addAll(circle, tick);

        VBox info = new VBox(2);
        Label mealLbl = new Label(meal.emoji + "  " + meal.type);
        mealLbl.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        Label nameLbl = new Label(meal.name);
        nameLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";");
        nameLbl.setWrapText(true);
        Label detailLbl = new Label(meal.calories + " kcal · " + meal.protein + " protein · " + meal.time);
        detailLbl.setStyle("-fx-font-size: 10px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");
        info.getChildren().addAll(mealLbl, nameLbl, detailLbl);
        HBox.setHgrow(info, Priority.ALWAYS);

        item.getChildren().addAll(check, info);
        item.setOnMouseClicked(e -> {
            state.toggleMeal(meal.type);
            // Refresh locally without making another AI request.
            refreshLocalView();
        });

        return item;
    }

    private VBox createCounter(String emoji, String name, int current, int target, String unit,
                                Consumer<Integer> onChange) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
            "-fx-background-color: " + HealthyDietPage.TAG_BG +
            "; -fx-background-radius: 12; -fx-border-color: " + HealthyDietPage.BORDER_COLOR +
            "; -fx-border-width: 1; -fx-border-radius: 12;"
        );

        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label emojiLbl = new Label(emoji);
        emojiLbl.setStyle("-fx-font-size: 22px;");

        VBox info = new VBox(2);
        Label nameLbl = new Label(name);
        nameLbl.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        Label countLbl = new Label(current + " / " + target + " " + unit);
        countLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");
        info.getChildren().addAll(nameLbl, countLbl);
        HBox.setHgrow(info, Priority.ALWAYS);

        Button minus = new Button("−");
        minus.setStyle(
            "-fx-background-color: white; -fx-border-color: " + HealthyDietPage.BORDER_COLOR +
            "; -fx-border-radius: 50; -fx-background-radius: 50;" +
            " -fx-min-width: 32; -fx-min-height: 32; -fx-max-width: 32; -fx-max-height: 32;" +
            " -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;"
        );
        minus.setOnAction(e -> { if (current > 0) onChange.accept(current - 1); });

        Button plus = new Button("+");
        plus.setStyle(
            "-fx-background-color: " + HealthyDietPage.ACCENT_PINK +
            "; -fx-text-fill: white; -fx-background-radius: 50;" +
            " -fx-min-width: 32; -fx-min-height: 32; -fx-max-width: 32; -fx-max-height: 32;" +
            " -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;"
        );
        plus.setOnAction(e -> onChange.accept(current + 1));

        HBox btnBox = new HBox(6, minus, plus);
        btnBox.setAlignment(Pos.CENTER);

        row.getChildren().addAll(emojiLbl, info, btnBox);
        card.getChildren().add(row);
        return card;
    }
}

