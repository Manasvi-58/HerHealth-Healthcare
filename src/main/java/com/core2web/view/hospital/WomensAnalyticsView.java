package com.core2web.view.hospital;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import com.core2web.view.ScreenSize;
import com.core2web.model.user.UserSession;
import com.core2web.view.hospital.DashboardView;
import com.core2web.view.hospital.HospitalSidebar;

public class WomensAnalyticsView {

    private Runnable backToDashboardCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    public Scene getWomensAnalyticsScene(Runnable callBackAction) {
        this.backToDashboardCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        // ✅ 1. Common Sidebar Navigation
        sidebarContainer = HospitalSidebar.build(
            HospitalSidebar.ActivePage.WOMENS_ANALYTICS,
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

        return new Scene(
                mainRoot,
                ScreenSize.getWidth(),
                ScreenSize.getHeight());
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
            TopBarOverlays overlays = new TopBarOverlays(mainRoot, backToDashboardCallback);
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
            TopBarOverlays overlays = new TopBarOverlays(mainRoot, backToDashboardCallback);
            overlays.showProfileOverlay();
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
                createStatsGrid(),
                createChartsRow(),
                createBottomInsightsRow());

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
        Label title = new Label("Women's Health Analytics");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");
        Label subtitle = new Label("Insights and trends from hospital data");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");
        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private GridPane createStatsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(25);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(25);
        ColumnConstraints c3 = new ColumnConstraints();
        c3.setPercentWidth(25);
        ColumnConstraints c4 = new ColumnConstraints();
        c4.setPercentWidth(25);
        grid.getColumnConstraints().addAll(c1, c2, c3, c4);

        grid.add(createStatCard("TOTAL WOMEN PATIENTS", "12,480", "This year", "#fce4ec", "#b7135b"), 0, 0);
        grid.add(createStatCard("PCOS CASES", "342", "This month", "#f3e5f5", "#7b1fa2"), 1, 0);
        grid.add(createStatCard("THYROID CASES", "218", "This month", "#fff3e0", "#c62828"), 2, 0);
        grid.add(createStatCard("AVG RECOVERY TIME", "4.2 days", "All conditions", "#e0f7fa", "#00838f"), 3, 0);
        return grid;
    }

    private VBox createStatCard(String title, String value, String subtitle, String bgColor, String textColor) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(18));
        card.setPrefHeight(115);
        card.setStyle("""
                    -fx-background-color: %s;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 8, 0, 0, 3);
                """.formatted(bgColor));

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        titleLabel.setStyle("-fx-text-fill: " + textColor + ";");

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        valueLabel.setStyle("-fx-text-fill: " + textColor + ";");

        Label subLabel = new Label(subtitle);
        subLabel.setFont(Font.font("Arial", 12));
        subLabel.setStyle("-fx-text-fill: #855065;");

        card.getChildren().addAll(titleLabel, valueLabel, subLabel);
        return card;
    }

    private HBox createChartsRow() {
        HBox row = new HBox(20);
        VBox lineChartCard = createDiseaseLineChart();
        VBox barChartCard = createAgeBarChart();
        HBox.setHgrow(lineChartCard, Priority.ALWAYS);
        HBox.setHgrow(barChartCard, Priority.ALWAYS);
        row.getChildren().addAll(lineChartCard, barChartCard);
        return row;
    }

    private VBox createDiseaseLineChart() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setPrefHeight(370);
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 20;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        Label title = new Label("MONTHLY DISEASE CASES");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        title.setStyle("-fx-text-fill: #855065;");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setTickLabelFont(Font.font("Arial", FontWeight.NORMAL, 12));
        xAxis.setStyle("-fx-tick-label-fill: #855065;");

        NumberAxis yAxis = new NumberAxis(0, 60, 15);
        yAxis.setTickLabelFont(Font.font("Arial", FontWeight.NORMAL, 12));
        yAxis.setStyle("-fx-tick-label-fill: #855065;");
        yAxis.setMinorTickVisible(false);

        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setLegendVisible(true);
        lineChart.setLegendSide(Side.BOTTOM);
        lineChart.setCreateSymbols(true);
        lineChart.setAnimated(false);
        lineChart.setPrefHeight(300);
        lineChart.setStyle("-fx-background-color: transparent;");

        XYChart.Series<String, Number> pcosSeries = new XYChart.Series<>();
        pcosSeries.setName("PCOS");
        pcosSeries.getData().add(new XYChart.Data<>("Jan", 33));
        pcosSeries.getData().add(new XYChart.Data<>("Feb", 38));

        XYChart.Series<String, Number> thyroidSeries = new XYChart.Series<>();
        thyroidSeries.setName("Thyroid");
        thyroidSeries.getData().add(new XYChart.Data<>("Jan", 25));
        thyroidSeries.getData().add(new XYChart.Data<>("Feb", 28));

        lineChart.getData().addAll(pcosSeries, thyroidSeries);
        lineChart.setLegendVisible(false);

        card.getChildren().addAll(title, lineChart);
        return card;
    }

    private VBox createAgeBarChart() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setPrefHeight(370);
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 20;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        Label title = new Label("AGE-WISE DISTRIBUTION");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        title.setStyle("-fx-text-fill: #855065;");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setTickLabelFont(Font.font("Arial", FontWeight.NORMAL, 12));
        xAxis.setStyle("-fx-tick-label-fill: #855065;");

        NumberAxis yAxis = new NumberAxis(0, 60, 15);
        yAxis.setTickLabelFont(Font.font("Arial", FontWeight.NORMAL, 12));
        yAxis.setStyle("-fx-tick-label-fill: #855065;");
        yAxis.setMinorTickVisible(false);

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setLegendVisible(false);
        barChart.setAnimated(false);
        barChart.setCategoryGap(15);
        barChart.setPrefHeight(310);
        barChart.setStyle("-fx-background-color: transparent;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("15-20", 17));
        series.getData().add(new XYChart.Data<>("21-25", 34));

        barChart.getData().add(series);

        for (XYChart.Data<String, Number> data : series.getData()) {
            if (data.getNode() != null) {
                data.getNode().setStyle("-fx-bar-fill: #b7135b;");
            }
        }

        card.getChildren().addAll(title, barChart);
        return card;
    }

    private HBox createBottomInsightsRow() {
        HBox row = new HBox(20);
        VBox card1 = createInsightCard("TREATMENT SUCCESS RATE", "87.4%", "↗ +3.2%", "#00796b");
        VBox card2 = createInsightCard("MOST COMMON AGE GROUP", "26-30 yrs", "↗ 47 cases peak", "#00796b");
        VBox card3 = createInsightCard("AVG HEMOGLOBIN LEVEL", "10.8 g/dL", "↘ -0.4 vs last month", "#d32f2f");

        HBox.setHgrow(card1, Priority.ALWAYS);
        HBox.setHgrow(card2, Priority.ALWAYS);
        HBox.setHgrow(card3, Priority.ALWAYS);
        row.getChildren().addAll(card1, card2, card3);
        return row;
    }

    private VBox createInsightCard(String title, String value, String trend, String trendColor) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(20));
        card.setPrefHeight(130);
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 8, 0, 0, 3);
                """);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        titleLabel.setStyle("-fx-text-fill: #855065;");

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 32));
        valueLabel.setStyle("-fx-text-fill: #170b23;");

        Label trendLabel = new Label(trend);
        trendLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
        trendLabel.setStyle("-fx-text-fill: " + trendColor + ";");

        card.getChildren().addAll(titleLabel, valueLabel, trendLabel);
        return card;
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
                """);
        confirmBtn.setOnAction(e -> {
            removeLogoutOverlay(overlay);
            UserSession.clearSession();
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
}
