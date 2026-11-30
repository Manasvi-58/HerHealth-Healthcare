package com.core2web.view.admin;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;

import com.core2web.view.ScreenSize;

public class AdminAnalyticsView {

    private Runnable backCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;
    private String selectedTab = "Platform";
    private List<Button> tabButtons = new ArrayList<>();
    private VBox contentArea;

   /*  public Scene getAnalyticsScene(Runnable callBackAction) {
        this.backCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        sidebarContainer = AdminDashboardView.createSidebar("Analytics");
        mainRoot.setLeft(sidebarContainer);
*/  public Scene getAnalyticsScene(Runnable callBackAction) {
    this.backCallback = callBackAction;

    mainRoot = new BorderPane();
    mainRoot.setStyle("-fx-background-color: #f8dbe3;");

    // Pass mainRoot so the logout overlay can be displayed.
    sidebarContainer = AdminDashboardView.createSidebar("Analytics", mainRoot);
    mainRoot.setLeft(sidebarContainer);
    // ...
        VBox rightContainer = new VBox();
        rightContainer.setStyle("-fx-background-color: #f8dbe3;");

       HBox topBar = AdminDashboardView.createTopBar(() -> {
    if (mainRoot.getLeft() != null)
        mainRoot.setLeft(null);
    else
        mainRoot.setLeft(sidebarContainer);
}, mainRoot);  // ✅ mainRoot pass kela

        ScrollPane scrollContent = createMainContent();
        VBox.setVgrow(scrollContent, Priority.ALWAYS);

        rightContainer.getChildren().addAll(topBar, scrollContent);
        mainRoot.setCenter(rightContainer);

        return new Scene(
                mainRoot,
                ScreenSize.getWidth(),
                ScreenSize.getHeight());
    }
    private ScrollPane createMainContent() {
    VBox mainBox = new VBox(22);
    mainBox.setPadding(new Insets(25, 30, 35, 30));
    mainBox.setStyle("-fx-background-color: transparent;");

    HBox tabs = createAnalyticsTabs();
    contentArea = new VBox(22);
    buildTabContent();

    mainBox.getChildren().addAll(tabs, contentArea);

    ScrollPane scroll = new ScrollPane(mainBox);
    scroll.setFitToWidth(true);
    // ✅ FIXED: Hide scrollbars
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

    // ✅ Hide scrollbar visually but keep scrolling functionality
    scroll.skinProperty().addListener((obs, oldSkin, newSkin) -> {
        for (javafx.scene.Node node : scroll.lookupAll(".scroll-bar")) {
            node.setStyle("-fx-opacity: 0; -fx-pref-width: 0; -fx-pref-height: 0;");
        }
    });

    return scroll;
}
   
    // ── Analytics Tabs ──
    private HBox createAnalyticsTabs() {
        HBox tabsContainer = new HBox(0);
        tabsContainer.setAlignment(Pos.CENTER_LEFT);
        tabsContainer.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-padding: 4;
                """);
        tabsContainer.setMaxWidth(Region.USE_PREF_SIZE);

        String[] tabs = { "Platform", "Disease", "Hospital", "Doctor", "Patient" };
        String[] icons = { "📊", "🦠", "🏥", "🩺", "👤" };

        tabButtons.clear();
        for (int i = 0; i < tabs.length; i++) {
            Button tab = new Button(icons[i] + "  " + tabs[i]);
            tab.setFont(Font.font("Arial", FontWeight.BOLD, 13));
            tab.setPadding(new Insets(9, 22, 9, 22));

            String tabName = tabs[i];
            updateTabStyle(tab, tabName.equals(selectedTab));

            tab.setOnAction(e -> {
                selectedTab = tabName;
                for (int j = 0; j < tabButtons.size(); j++) {
                    String[] t = { "Platform", "Disease", "Hospital", "Doctor", "Patient" };
                    updateTabStyle(tabButtons.get(j), t[j].equals(selectedTab));
                }
                buildTabContent();
            });

            tabButtons.add(tab);
            tabsContainer.getChildren().add(tab);
        }

        return tabsContainer;
    }

    private void updateTabStyle(Button tab, boolean active) {
        if (active) {
            tab.setStyle(
                    "-fx-background-color: #b7135b; -fx-text-fill: #ffffff; -fx-background-radius: 15; -fx-cursor: hand;");
        } else {
            tab.setStyle(
                    "-fx-background-color: transparent; -fx-text-fill: #613045; -fx-background-radius: 15; -fx-cursor: hand;");
        }
    }

    private void buildTabContent() {
        if (contentArea == null)
            return;
        contentArea.getChildren().clear();

        switch (selectedTab) {
            case "Platform" -> buildPlatformContent();
            case "Disease" -> buildDiseaseContent();
            case "Hospital" -> buildHospitalContent();
            case "Doctor" -> buildDoctorContent();
            case "Patient" -> buildPatientContent();
        }
    }

    private void buildPlatformContent() {
        VBox header = createPageHeader("Platform Analytics",
                "How HerHealth is growing across patients, doctors and hospitals.");

        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(20);
        statsGrid.setVgap(20);
        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(50);
        statsGrid.getColumnConstraints().addAll(c, c);

        statsGrid.add(createIconStatCard("TOTAL PATIENTS", "12,480", null, "👥", "#f9ecf3", "#b7135b"), 0, 0);
        statsGrid.add(createIconStatCard("TOTAL DOCTORS", "642", null, "🩺", "#f9ecf3", "#b7135b"), 1, 0);
        statsGrid.add(createIconStatCard("TOTAL HOSPITALS", "128", null, "🏥", "#f9ecf3", "#b7135b"), 0, 1);
        statsGrid.add(createIconStatCard("ACTIVE USERS", "3,184", null, "📈", "#e0f2f1", "#00796b"), 1, 1);
        statsGrid.add(createIconStatCard("MONTHLY REGISTRATIONS", "2,556", null, "📅", "#f9ecf3", "#b7135b"), 0, 2);

        VBox growthChart = createPlatformGrowthChart();
        VBox monthlyBarChart = createPlatformBarChart();

        contentArea.getChildren().addAll(header, statsGrid, growthChart, monthlyBarChart);
    }

    private VBox createPlatformGrowthChart() {
        VBox card = createChartCard("Growth (Area Chart)", "Cumulative onboarding trend");

        CategoryAxis xAxis = createHiddenCategoryAxis();
        NumberAxis yAxis = createHiddenNumberAxis();

        AreaChart<String, Number> chart = new AreaChart<>(xAxis, yAxis);
        chart.setLegendVisible(true);
        chart.setLegendSide(Side.BOTTOM);
        chart.setAnimated(true);
        chart.setPrefHeight(320);
        chart.setStyle("-fx-background-color: transparent;");
        chart.setHorizontalGridLinesVisible(false);
        chart.setVerticalGridLinesVisible(false);

        XYChart.Series<String, Number> patients = new XYChart.Series<>();
        patients.setName("patients");
        patients.getData().addAll(
                new XYChart.Data<>("Jan", 1200), new XYChart.Data<>("Feb", 2200),
                new XYChart.Data<>("Mar", 3500), new XYChart.Data<>("Apr", 5200),
                new XYChart.Data<>("May", 7500), new XYChart.Data<>("Jun", 9800),
                new XYChart.Data<>("Jul", 12480));

        XYChart.Series<String, Number> doctors = new XYChart.Series<>();
        doctors.setName("doctors");
        doctors.getData().addAll(
                new XYChart.Data<>("Jan", 80), new XYChart.Data<>("Feb", 150),
                new XYChart.Data<>("Mar", 240), new XYChart.Data<>("Apr", 340),
                new XYChart.Data<>("May", 440), new XYChart.Data<>("Jun", 540),
                new XYChart.Data<>("Jul", 642));

        XYChart.Series<String, Number> hospitals = new XYChart.Series<>();
        hospitals.setName("hospitals");
        hospitals.getData().addAll(
                new XYChart.Data<>("Jan", 20), new XYChart.Data<>("Feb", 35),
                new XYChart.Data<>("Mar", 50), new XYChart.Data<>("Apr", 68),
                new XYChart.Data<>("May", 88), new XYChart.Data<>("Jun", 108),
                new XYChart.Data<>("Jul", 128));

        chart.getData().addAll(patients, doctors, hospitals);
        chart.applyCss();
        chart.layout();

        styleAreaSeries(patients, "#b7135b", "rgba(183,19,91,0.18)");
        styleAreaSeries(doctors, "#9575cd", "rgba(149,117,205,0.15)");
        styleAreaSeries(hospitals, "#26a69a", "rgba(38,166,154,0.15)");

        card.getChildren().add(chart);
        return card;
    }

    private VBox createPlatformBarChart() {
        VBox card = createChartCard("Monthly Registrations (Bar Chart)", "New accounts each month");

        CategoryAxis xAxis = createHiddenCategoryAxis();
        NumberAxis yAxis = createHiddenNumberAxis();

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setLegendVisible(false);
        barChart.setAnimated(true);
        barChart.setPrefHeight(320);
        barChart.setStyle("-fx-background-color: transparent;");
        barChart.setHorizontalGridLinesVisible(false);
        barChart.setVerticalGridLinesVisible(false);
        barChart.setBarGap(2);
        barChart.setCategoryGap(20);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().addAll(
                new XYChart.Data<>("Jan", 220), new XYChart.Data<>("Feb", 340),
                new XYChart.Data<>("Mar", 480), new XYChart.Data<>("Apr", 620),
                new XYChart.Data<>("May", 850), new XYChart.Data<>("Jun", 1020),
                new XYChart.Data<>("Jul", 1240), new XYChart.Data<>("Aug", 1420));

        barChart.getData().add(series);
        barChart.applyCss();
        barChart.layout();

        for (XYChart.Data<String, Number> data : series.getData()) {
            if (data.getNode() != null)
                data.getNode().setStyle("-fx-bar-fill: #b7135b; -fx-background-radius: 8 8 0 0;");
        }

        card.getChildren().add(barChart);
        return card;
    }

    private void buildDiseaseContent() {
        VBox header = createPageHeader("Disease Analytics",
                "HerHealth focuses on women's health — track condition-wise patient load.");

        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(20);
        statsGrid.setVgap(20);
        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(50);
        statsGrid.getColumnConstraints().addAll(c, c);

        statsGrid.add(createIconStatCard("PCOS PATIENTS", "3,120", null, "✨", "#f9ecf3", "#b7135b"), 0, 0);
        statsGrid.add(createIconStatCard("PCOD PATIENTS", "2,480", null, "💗", "#f9ecf3", "#b7135b"), 1, 0);
        statsGrid.add(createIconStatCard("THYROID PATIENTS", "1,960", null, "〰", "#fdf0d5", "#a56a1a"), 0, 1);
        statsGrid.add(createIconStatCard("ANEMIA PATIENTS", "2,740", null, "🩸", "#fdecee", "#d32f2f"), 1, 1);

        VBox pieChartCard = createConditionSplitPieChart();
        VBox lineChartCard = createConditionTrendLineChart();

        contentArea.getChildren().addAll(header, statsGrid, pieChartCard, lineChartCard);
    }

    private VBox createConditionSplitPieChart() {
        VBox card = createChartCard("Condition Split (Pie Chart)", "Share of registered conditions");
        card.setPrefHeight(440);

        StackPane pieContainer = new StackPane();
        pieContainer.setPrefHeight(280);

        PieChart pieChart = new PieChart();
        pieChart.setPrefSize(280, 280);
        pieChart.setMaxSize(280, 280);
        pieChart.setLabelsVisible(false);
        pieChart.setLegendVisible(false);
        pieChart.setAnimated(true);
        pieChart.setStyle("-fx-background-color: transparent;");

        PieChart.Data pcos = new PieChart.Data("PCOS", 25);
        PieChart.Data pcod = new PieChart.Data("PCOD", 20);
        PieChart.Data thyroid = new PieChart.Data("Thyroid", 18);
        PieChart.Data anemia = new PieChart.Data("Anemia", 22);
        PieChart.Data other = new PieChart.Data("Other", 15);

        pieChart.getData().addAll(pcos, pcod, thyroid, anemia, other);
        pieChart.applyCss();
        pieChart.layout();

        String[] colors = { "#b7135b", "#9575cd", "#26a69a", "#f5a623", "#00897b" };
        for (int i = 0; i < pieChart.getData().size(); i++) {
            if (pieChart.getData().get(i).getNode() != null)
                pieChart.getData().get(i).getNode().setStyle("-fx-pie-color: " + colors[i] + ";");
        }

        Circle centerCircle = new Circle(65);
        centerCircle.setFill(Color.web("#ffffff"));
        pieContainer.getChildren().addAll(pieChart, centerCircle);

        HBox legendRow = new HBox(22);
        legendRow.setAlignment(Pos.CENTER);
        legendRow.setPadding(new Insets(15, 0, 5, 0));

        legendRow.getChildren().addAll(
                createPieLegendItem("#b7135b", "PCOS"),
                createPieLegendItem("#9575cd", "PCOD"),
                createPieLegendItem("#26a69a", "Thyroid"),
                createPieLegendItem("#f5a623", "Anemia"),
                createPieLegendItem("#00897b", "Other"));

        card.getChildren().addAll(pieContainer, legendRow);
        return card;
    }

    private HBox createPieLegendItem(String color, String name) {
        HBox item = new HBox(6);
        item.setAlignment(Pos.CENTER_LEFT);

        Circle dot = new Circle(6);
        dot.setFill(Color.web(color));

        Label nameLabel = new Label(name);
        nameLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        item.getChildren().addAll(dot, nameLabel);
        return item;
    }

    private VBox createConditionTrendLineChart() {
        VBox card = createChartCard("Condition Trend (Line Chart)", "Month-wise diagnosed patients");
        card.setPrefHeight(420);

        CategoryAxis xAxis = createHiddenCategoryAxis();
        NumberAxis yAxis = createHiddenNumberAxis();

        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setLegendVisible(true);
        lineChart.setLegendSide(Side.BOTTOM);
        lineChart.setCreateSymbols(true);
        lineChart.setAnimated(true);
        lineChart.setPrefHeight(320);
        lineChart.setStyle("-fx-background-color: transparent;");
        lineChart.setHorizontalGridLinesVisible(false);
        lineChart.setVerticalGridLinesVisible(false);

        XYChart.Series<String, Number> pcos = new XYChart.Series<>();
        pcos.setName("PCOS");
        pcos.getData().addAll(
                new XYChart.Data<>("Jan", 380), new XYChart.Data<>("Feb", 420),
                new XYChart.Data<>("Mar", 470), new XYChart.Data<>("Apr", 510),
                new XYChart.Data<>("May", 560), new XYChart.Data<>("Jun", 610),
                new XYChart.Data<>("Jul", 660));

        XYChart.Series<String, Number> pcod = new XYChart.Series<>();
        pcod.setName("PCOD");
        pcod.getData().addAll(
                new XYChart.Data<>("Jan", 300), new XYChart.Data<>("Feb", 330),
                new XYChart.Data<>("Mar", 360), new XYChart.Data<>("Apr", 390),
                new XYChart.Data<>("May", 420), new XYChart.Data<>("Jun", 460),
                new XYChart.Data<>("Jul", 490));

        XYChart.Series<String, Number> thyroid = new XYChart.Series<>();
        thyroid.setName("Thyroid");
        thyroid.getData().addAll(
                new XYChart.Data<>("Jan", 240), new XYChart.Data<>("Feb", 260),
                new XYChart.Data<>("Mar", 280), new XYChart.Data<>("Apr", 300),
                new XYChart.Data<>("May", 320), new XYChart.Data<>("Jun", 350),
                new XYChart.Data<>("Jul", 380));

        XYChart.Series<String, Number> anemia = new XYChart.Series<>();
        anemia.setName("Anemia");
        anemia.getData().addAll(
                new XYChart.Data<>("Jan", 360), new XYChart.Data<>("Feb", 400),
                new XYChart.Data<>("Mar", 440), new XYChart.Data<>("Apr", 480),
                new XYChart.Data<>("May", 520), new XYChart.Data<>("Jun", 570),
                new XYChart.Data<>("Jul", 620));

        lineChart.getData().addAll(pcos, pcod, thyroid, anemia);
        lineChart.applyCss();
        lineChart.layout();

        styleLineSeries(pcos, "#b7135b");
        styleLineSeries(pcod, "#9575cd");
        styleLineSeries(thyroid, "#26a69a");
        styleLineSeries(anemia, "#f5a623");

        card.getChildren().add(lineChart);
        return card;
    }

    private void buildHospitalContent() {
        VBox header = createPageHeader("Hospital Analytics",
                "Capacity, emergencies and blood requests across partner hospitals.");

        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(20);
        statsGrid.setVgap(20);
        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(50);
        statsGrid.getColumnConstraints().addAll(c, c);

        statsGrid.add(createIconStatCard("MOST ACTIVE HOSPITAL", "Aarogya\nWomen's", "1,204 consultations", "🏥",
                "#f9ecf3", "#b7135b"), 0, 0);
        statsGrid.add(
                createIconStatCard("BED UTILIZATION", "72%", "253 of 345 beds in use", "🛏", "#fdf0d5", "#a56a1a"), 1,
                0);
        statsGrid.add(createIconStatCard("EMERGENCY CASES", "58", "This month", "🚑", "#fdecee", "#d32f2f"), 0, 1);
        statsGrid.add(createIconStatCard("BLOOD REQUESTS", "41", "This month", "🩸", "#fdecee", "#d32f2f"), 1, 1);

        VBox bedChartCard = createBedUtilizationChart();
        VBox emergencyChartCard = createEmergenciesLineChart();
        VBox occupancyCard = createHospitalOccupancyCard();

        contentArea.getChildren().addAll(header, statsGrid, bedChartCard, emergencyChartCard, occupancyCard);
    }

    private VBox createBedUtilizationChart() {
        VBox card = createChartCard("Bed Utilization (Bar Chart)", "Used vs free beds per hospital");
        card.setPrefHeight(420);

        CategoryAxis xAxis = createHiddenCategoryAxis();
        NumberAxis yAxis = createHiddenNumberAxis();

        StackedBarChart<String, Number> stackedBar = new StackedBarChart<>(xAxis, yAxis);
        stackedBar.setLegendVisible(true);
        stackedBar.setLegendSide(Side.BOTTOM);
        stackedBar.setAnimated(true);
        stackedBar.setPrefHeight(320);
        stackedBar.setStyle("-fx-background-color: transparent;");
        stackedBar.setHorizontalGridLinesVisible(false);
        stackedBar.setVerticalGridLinesVisible(false);
        stackedBar.setCategoryGap(40);

        XYChart.Series<String, Number> used = new XYChart.Series<>();
        used.setName("used");
        used.getData().addAll(
                new XYChart.Data<>("Aarogya", 78),
                new XYChart.Data<>("Sahyadri", 72),
                new XYChart.Data<>("City", 53),
                new XYChart.Data<>("Wellness", 42));

        XYChart.Series<String, Number> free = new XYChart.Series<>();
        free.setName("free");
        free.getData().addAll(
                new XYChart.Data<>("Aarogya", 42),
                new XYChart.Data<>("Sahyadri", 18),
                new XYChart.Data<>("City", 7),
                new XYChart.Data<>("Wellness", 33));

        stackedBar.getData().addAll(used, free);
        stackedBar.applyCss();
        stackedBar.layout();

        for (XYChart.Data<String, Number> d : used.getData())
            if (d.getNode() != null)
                d.getNode().setStyle("-fx-bar-fill: #b7135b;");
        for (XYChart.Data<String, Number> d : free.getData())
            if (d.getNode() != null)
                d.getNode().setStyle("-fx-bar-fill: #9575cd;");

        card.getChildren().add(stackedBar);
        return card;
    }

    private VBox createEmergenciesLineChart() {
        VBox card = createChartCard("Emergencies & Blood Requests (Line Chart)", "Monthly emergency load");
        card.setPrefHeight(400);

        CategoryAxis xAxis = createHiddenCategoryAxis();
        NumberAxis yAxis = createHiddenNumberAxis();

        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setLegendVisible(true);
        lineChart.setLegendSide(Side.BOTTOM);
        lineChart.setCreateSymbols(true);
        lineChart.setAnimated(true);
        lineChart.setPrefHeight(300);
        lineChart.setStyle("-fx-background-color: transparent;");
        lineChart.setHorizontalGridLinesVisible(false);
        lineChart.setVerticalGridLinesVisible(false);

        XYChart.Series<String, Number> emergencies = new XYChart.Series<>();
        emergencies.setName("emergencies");
        emergencies.getData().addAll(
                new XYChart.Data<>("Jan", 30), new XYChart.Data<>("Feb", 38),
                new XYChart.Data<>("Mar", 42), new XYChart.Data<>("Apr", 55),
                new XYChart.Data<>("May", 62), new XYChart.Data<>("Jun", 50),
                new XYChart.Data<>("Jul", 58), new XYChart.Data<>("Aug", 70));

        XYChart.Series<String, Number> blood = new XYChart.Series<>();
        blood.setName("blood");
        blood.getData().addAll(
                new XYChart.Data<>("Jan", 18), new XYChart.Data<>("Feb", 22),
                new XYChart.Data<>("Mar", 26), new XYChart.Data<>("Apr", 32),
                new XYChart.Data<>("May", 36), new XYChart.Data<>("Jun", 34),
                new XYChart.Data<>("Jul", 41), new XYChart.Data<>("Aug", 48));

        lineChart.getData().addAll(emergencies, blood);
        lineChart.applyCss();
        lineChart.layout();

        styleLineSeries(emergencies, "#b7135b");
        styleLineSeries(blood, "#9575cd");

        card.getChildren().add(lineChart);
        return card;
    }

    private VBox createHospitalOccupancyCard() {
        VBox card = createChartCard("Hospital Occupancy", "Live bed occupancy per hospital");
        card.setSpacing(18);

        card.getChildren().addAll(
                createHospitalOccupancyRow("Aarogya Women's Hospital", "78/120 occupied", 0.65),
                createHospitalOccupancyRow("Sahyadri Care", "72/90 occupied", 0.80),
                createHospitalOccupancyRow("City Mother & Child", "53/60 occupied", 0.88),
                createHospitalOccupancyRow("Wellness Multispeciality", "42/75 occupied", 0.56));

        return card;
    }

    private VBox createHospitalOccupancyRow(String hospitalName, String count, double progress) {
        VBox box = new VBox(8);

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(hospitalName);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label countLabel = new Label(count);
        countLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        countLabel.setStyle("-fx-text-fill: #855065;");

        topRow.getChildren().addAll(nameLabel, spacer, countLabel);

        ProgressBar bar = new ProgressBar(progress);
        bar.setPrefHeight(10);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setStyle("-fx-accent: #b7135b; -fx-background-radius: 10; -fx-control-inner-background: #f9dfe7;");

        box.getChildren().addAll(topRow, bar);
        return box;
    }

    private void buildDoctorContent() {
        VBox header = createPageHeader("Doctor Analytics",
                "Consultation volume, patients treated and ratings per doctor.");

        // ── 4 Stat Cards (2x2 grid) ──
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(20);
        statsGrid.setVgap(20);
        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(50);
        statsGrid.getColumnConstraints().addAll(c, c);

        statsGrid.add(createIconStatCard("MOST ACTIVE DOCTOR", "Dr. Ayesha Khan", "Obstetrics · Nashik", "🩺",
                "#f9ecf3", "#b7135b"), 0, 0);
        statsGrid.add(createIconStatCard("PATIENTS TREATED", "1,622", null, "👥", "#f9ecf3", "#b7135b"), 1, 0);
        statsGrid.add(createIconStatCard("CONSULTATION COUNT", "2,920", null, "💬", "#e0f2f1", "#00796b"), 0, 1);
        statsGrid.add(createIconStatCard("AVERAGE RATING", "4.6", "Across 642 doctors", "⭐", "#fdf0d5", "#a56a1a"), 1,
                1);

        // ── Consultations per Doctor Bar Chart ──
        VBox consultChartCard = createConsultationsPerDoctorChart();

        // ── Doctor Leaderboard Table ──
        VBox leaderboardCard = createDoctorLeaderboard();

        contentArea.getChildren().addAll(header, statsGrid, consultChartCard, leaderboardCard);
    }

    // ── Consultations per Doctor Bar Chart ──
    private VBox createConsultationsPerDoctorChart() {
        VBox card = createChartCard("Consultations per Doctor (Bar Chart)", "Total consultations completed");
        card.setPrefHeight(420);

        CategoryAxis xAxis = createHiddenCategoryAxis();
        NumberAxis yAxis = createHiddenNumberAxis();

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setLegendVisible(false);
        barChart.setAnimated(true);
        barChart.setPrefHeight(320);
        barChart.setStyle("-fx-background-color: transparent;");
        barChart.setHorizontalGridLinesVisible(false);
        barChart.setVerticalGridLinesVisible(false);
        barChart.setBarGap(2);
        barChart.setCategoryGap(35);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().addAll(
                new XYChart.Data<>("Ayesha", 620),
                new XYChart.Data<>("Neha", 480),
                new XYChart.Data<>("Rupali", 780),
                new XYChart.Data<>("Pallavi", 320),
                new XYChart.Data<>("Sneha", 420));

        barChart.getData().add(series);
        barChart.applyCss();
        barChart.layout();

        for (XYChart.Data<String, Number> data : series.getData()) {
            if (data.getNode() != null)
                data.getNode().setStyle("-fx-bar-fill: #b7135b; -fx-background-radius: 8 8 0 0;");
        }

        card.getChildren().add(barChart);
        return card;
    }

    // ── Doctor Leaderboard Table ──
    private VBox createDoctorLeaderboard() {
        VBox card = createChartCard("Doctor Leaderboard", "Ranked by patients treated");
        card.setSpacing(0);

        // Table Header Row
        HBox headerRow = new HBox();
        headerRow.setPadding(new Insets(15, 5, 15, 5));
        headerRow.setStyle("-fx-border-color: transparent transparent #f5d0da transparent; -fx-border-width: 0 0 1 0;");

        headerRow.getChildren().addAll(
                createLeaderboardHeaderLabel("Doctor", 220),
                createLeaderboardHeaderLabel("Specialization", 180),
                createLeaderboardHeaderLabel("Patients Treated", 160),
                createLeaderboardHeaderLabel("Rating", 100));

        // Doctor Data Rows
        VBox rowsContainer = new VBox();

        DoctorRow[] doctors = {
                new DoctorRow("Dr. Ayesha Khan", "Obstetrics", "502", "4.9"),
                new DoctorRow("Dr. Neha Kulkarni", "Gynecology", "412", "4.8"),
                new DoctorRow("Dr. Rupali Shinde", "Endocrinology", "318", "4.6"),
                new DoctorRow("Dr. Pallavi Jadhav", "Nutrition", "236", "4.5"),
                new DoctorRow("Dr. Sneha Rao", "Dermatology", "154", "4.2")
        };

        for (int i = 0; i < doctors.length; i++) {
            rowsContainer.getChildren().add(createLeaderboardRow(doctors[i], i == doctors.length - 1));
        }

        VBox tableBox = new VBox(headerRow, rowsContainer);
        VBox.setMargin(tableBox, new Insets(10, 0, 0, 0));

        card.getChildren().add(tableBox);
        return card;
    }

    private Label createLeaderboardHeaderLabel(String text, double width) {
        Label label = new Label(text);
        label.setPrefWidth(width);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        label.setStyle("-fx-text-fill: #855065;");
        return label;
    }

    private HBox createLeaderboardRow(DoctorRow doctor, boolean isLast) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 5, 14, 5));

        if (!isLast) {
            row.setStyle("-fx-border-color: transparent transparent #f7e2e8 transparent; -fx-border-width: 0 0 1 0;");
        }

        Label name = new Label(doctor.name);
        name.setPrefWidth(220);
        name.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        name.setStyle("-fx-text-fill: #170b23;");

        Label spec = new Label(doctor.specialization);
        spec.setPrefWidth(180);
        spec.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
        spec.setStyle("-fx-text-fill: #613045;");

        Label treated = new Label(doctor.patientsTreated);
        treated.setPrefWidth(160);
        treated.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        treated.setStyle("-fx-text-fill: #170b23;");

        Label rating = new Label(doctor.rating);
        rating.setPrefWidth(100);
        rating.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        rating.setStyle("-fx-text-fill: #170b23;");

        row.getChildren().addAll(name, spec, treated, rating);
        return row;
    }

    private static class DoctorRow {
        String name, specialization, patientsTreated, rating;

        DoctorRow(String name, String specialization, String patientsTreated, String rating) {
            this.name = name;
            this.specialization = specialization;
            this.patientsTreated = patientsTreated;
            this.rating = rating;
        }
    }

    private void buildPatientContent() {
        VBox header = createPageHeader("Patient Analytics",
                "Age-wise and city-wise distribution of HerHealth patients.");

        // ── 3 Stat Cards (Horizontal Row) ──
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(20);

        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(33.33);
        statsGrid.getColumnConstraints().addAll(c, c, c);

        statsGrid.add(createIconStatCard("TOTAL PATIENTS", "12,480", null, "👥", "#f9ecf3", "#b7135b"), 0, 0);
        statsGrid.add(createIconStatCard("TOP CITY", "Mumbai", "3,980 patients", "📍", "#f9ecf3", "#b7135b"), 1, 0);
        statsGrid.add(createIconStatCard("NEW PATIENTS (AUG)", "2,460", null, "📅", "#e0f2f1", "#00796b"), 2, 0);

        // ── Age-wise Distribution Bar Chart ──
        VBox ageChartCard = createAgeDistributionChart();

        // ── City-wise Distribution Bar Chart ──
        VBox cityChartCard = createCityDistributionChart();

        // ── Monthly New Patients Area Chart ──
        VBox monthlyAreaCard = createMonthlyNewPatientsChart();

        contentArea.getChildren().addAll(header, statsGrid, ageChartCard, cityChartCard, monthlyAreaCard);
    }

    // ── Age-wise Distribution Bar Chart ──
    private VBox createAgeDistributionChart() {
        VBox card = createChartCard("Age-wise Distribution (Bar Chart)", "Patients per age group");
        card.setPrefHeight(420);

        CategoryAxis xAxis = createHiddenCategoryAxis();
        NumberAxis yAxis = createHiddenNumberAxis();

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setLegendVisible(false);
        barChart.setAnimated(true);
        barChart.setPrefHeight(320);
        barChart.setStyle("-fx-background-color: transparent;");
        barChart.setHorizontalGridLinesVisible(false);
        barChart.setVerticalGridLinesVisible(false);
        barChart.setBarGap(2);
        barChart.setCategoryGap(30);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().addAll(
                new XYChart.Data<>("18-24", 380),
                new XYChart.Data<>("25-34", 920),
                new XYChart.Data<>("35-44", 1420),
                new XYChart.Data<>("45-54", 720),
                new XYChart.Data<>("55+", 480));

        barChart.getData().add(series);
        barChart.applyCss();
        barChart.layout();

        for (XYChart.Data<String, Number> data : series.getData()) {
            if (data.getNode() != null)
                data.getNode().setStyle("-fx-bar-fill: #b7135b; -fx-background-radius: 8 8 0 0;");
        }

        card.getChildren().add(barChart);
        return card;
    }

    // ── City-wise Distribution Bar Chart ──
    private VBox createCityDistributionChart() {
        VBox card = createChartCard("City-wise Distribution (Bar Chart)", "Patients per city");
        card.setPrefHeight(420);

        CategoryAxis xAxis = createHiddenCategoryAxis();
        NumberAxis yAxis = createHiddenNumberAxis();

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setLegendVisible(false);
        barChart.setAnimated(true);
        barChart.setPrefHeight(320);
        barChart.setStyle("-fx-background-color: transparent;");
        barChart.setHorizontalGridLinesVisible(false);
        barChart.setVerticalGridLinesVisible(false);
        barChart.setBarGap(2);
        barChart.setCategoryGap(30);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().addAll(
                new XYChart.Data<>("Pune", 3200),
                new XYChart.Data<>("Mumbai", 3980),
                new XYChart.Data<>("Nashik", 1240),
                new XYChart.Data<>("Nagpur", 1620),
                new XYChart.Data<>("Solapur", 1180));

        barChart.getData().add(series);
        barChart.applyCss();
        barChart.layout();

        for (XYChart.Data<String, Number> data : series.getData()) {
            if (data.getNode() != null)
                data.getNode().setStyle("-fx-bar-fill: #b7135b; -fx-background-radius: 8 8 0 0;");
        }

        card.getChildren().add(barChart);
        return card;
    }

    // ── Monthly New Patients Area Chart ──
    private VBox createMonthlyNewPatientsChart() {
        VBox card = createChartCard("Monthly New Patients (Area Chart)", "New patient signups per month");
        card.setPrefHeight(420);

        CategoryAxis xAxis = createHiddenCategoryAxis();
        NumberAxis yAxis = createHiddenNumberAxis();

        AreaChart<String, Number> areaChart = new AreaChart<>(xAxis, yAxis);
        areaChart.setLegendVisible(true);
        areaChart.setLegendSide(Side.BOTTOM);
        areaChart.setCreateSymbols(true);
        areaChart.setAnimated(true);
        areaChart.setPrefHeight(320);
        areaChart.setStyle("-fx-background-color: transparent;");
        areaChart.setHorizontalGridLinesVisible(false);
        areaChart.setVerticalGridLinesVisible(false);

        XYChart.Series<String, Number> registrations = new XYChart.Series<>();
        registrations.setName("registrations");
        registrations.getData().addAll(
                new XYChart.Data<>("Jan", 320),
                new XYChart.Data<>("Feb", 480),
                new XYChart.Data<>("Mar", 680),
                new XYChart.Data<>("Apr", 920),
                new XYChart.Data<>("May", 1180),
                new XYChart.Data<>("Jun", 1480),
                new XYChart.Data<>("Jul", 1820),
                new XYChart.Data<>("Aug", 2460));

        areaChart.getData().add(registrations);
        areaChart.applyCss();
        areaChart.layout();

        styleAreaSeries(registrations, "#b7135b", "rgba(183,19,91,0.20)");

        card.getChildren().add(areaChart);
        return card;
    }

    private VBox createPageHeader(String title, String subtitle) {
        VBox header = new VBox(6);

        Label t = new Label(title);
        t.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        t.setStyle("-fx-text-fill: #170b23;");

        Label s = new Label(subtitle);
        s.setFont(Font.font("Arial", 14.5));
        s.setStyle("-fx-text-fill: #835e6f;");
        s.setWrapText(true);

        header.getChildren().addAll(t, s);
        return header;
    }

    private HBox createIconStatCard(String title, String value, String subtitle, String icon, String iconBg,
            String iconColor) {
        HBox card = new HBox();
        card.setPadding(new Insets(22, 25, 22, 25));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefHeight(subtitle != null ? 130 : 110);
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 8, 0, 0, 3);
                """);

        VBox textBox = new VBox(6);
        textBox.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        titleLabel.setStyle("-fx-text-fill: #855065;");
        titleLabel.setWrapText(true);

        // Dynamic font size based on value length
        int fontSize = 32;
        if (value.contains("\n"))
            fontSize = 22;
        else if (value.length() > 10)
            fontSize = 22;

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Georgia", FontWeight.BOLD, fontSize));
        valueLabel.setStyle("-fx-text-fill: #170b23;");
        valueLabel.setWrapText(true);

        textBox.getChildren().addAll(titleLabel, valueLabel);

        if (subtitle != null) {
            Label subLabel = new Label(subtitle);
            subLabel.setFont(Font.font("Arial", 13));
            subLabel.setStyle("-fx-text-fill: #855065;");
            textBox.getChildren().add(subLabel);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(50, 50);
        iconCircle.setMaxSize(50, 50);
        iconCircle.setStyle("-fx-background-color: " + iconBg + "; -fx-background-radius: 50%;");

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        iconLabel.setStyle("-fx-text-fill: " + iconColor + ";");

        iconCircle.getChildren().add(iconLabel);

        card.getChildren().addAll(textBox, spacer, iconCircle);
        return card;
    }

    private VBox createChartCard(String title, String subtitle) {
        VBox card = new VBox(15);
        card.setPadding(new Insets(22, 25, 22, 25));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        Label t = new Label(title);
        t.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        t.setStyle("-fx-text-fill: #170b23;");

        Label s = new Label(subtitle);
        s.setFont(Font.font("Arial", 13.5));
        s.setStyle("-fx-text-fill: #855065;");

        VBox headerBox = new VBox(4);
        headerBox.getChildren().addAll(t, s);

        card.getChildren().add(headerBox);
        return card;
    }

    private CategoryAxis createHiddenCategoryAxis() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setStyle("-fx-tick-label-fill: transparent;");
        xAxis.setTickMarkVisible(false);
        xAxis.setTickLabelsVisible(false);
        return xAxis;
    }

    private NumberAxis createHiddenNumberAxis() {
        NumberAxis yAxis = new NumberAxis();
        yAxis.setStyle("-fx-tick-label-fill: transparent;");
        yAxis.setTickMarkVisible(false);
        yAxis.setTickLabelsVisible(false);
        yAxis.setMinorTickVisible(false);
        return yAxis;
    }

    private void styleAreaSeries(XYChart.Series<String, Number> series, String stroke, String fill) {
        if (series.getNode() != null) {
            var line = series.getNode().lookup(".chart-series-area-line");
            var area = series.getNode().lookup(".chart-series-area-fill");
            if (line != null)
                line.setStyle("-fx-stroke: " + stroke + "; -fx-stroke-width: 2px;");
            if (area != null)
                area.setStyle("-fx-fill: " + fill + ";");
        }
        for (XYChart.Data<String, Number> data : series.getData()) {
            if (data.getNode() != null) {
                data.getNode().setStyle("-fx-background-color: " + stroke
                        + ", #ffffff; -fx-background-insets: 0, 2; -fx-background-radius: 5px; -fx-padding: 5px;");
            }
        }
    }

    private void styleLineSeries(XYChart.Series<String, Number> series, String color) {
        if (series.getNode() != null) {
            series.getNode().setStyle("-fx-stroke: " + color + "; -fx-stroke-width: 2.5px;");
        }
        for (XYChart.Data<String, Number> data : series.getData()) {
            if (data.getNode() != null) {
                data.getNode().setStyle("-fx-background-color: " + color
                        + ", #ffffff; -fx-background-insets: 0, 2; -fx-background-radius: 5px; -fx-padding: 5px;");
            }
        }
    }
}
