package com.core2web.view.doctor;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import com.core2web.dao.doctordao.DoctorDataDao;
import com.core2web.model.doctor.DietPlan;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * DIET PLANS — real data edition.
 *
 * Loaded live from Firestore (DietPlans collection,
 * filtered by the logged-in doctor's email):
 *   - 4 stat counts
 *   - search + condition filter (real, working)
 *   - one card per diet plan (condition, title, calories,
 *     meal items)
 */
public class DietPlans {

    private final Runnable dashboardAction;
    private final Runnable patientsAction;
    private final Runnable appointmentsAction;
    private final Runnable consultationsAction;
    private final Runnable dietPlansAction;
    private final Runnable aiSummaryAction;
    private final Runnable profileAction;
    private final Runnable notificationsAction;

    // =========================================================
    // =========================================================

    private final DoctorDataDao dao = new DoctorDataDao();

    private final String doctorEmail = com.core2web.controller.user.UserController. getLoggedInEmail();

    private final Label[] statValues = new Label[4];

    private VBox plansContainer;

    private TextField searchField;
    private ComboBox<String> conditionFilter;

    private final List<DietPlan> allPlans = new ArrayList<>();

    public DietPlans(
            Runnable dashboardAction,
            Runnable patientsAction,
            Runnable appointmentsAction,
            Runnable consultationsAction,
            Runnable dietPlansAction,
            Runnable aiSummaryAction,
            Runnable profileAction,
            Runnable notificationsAction
    ) {
        this.dashboardAction = dashboardAction;
        this.patientsAction = patientsAction;
        this.appointmentsAction = appointmentsAction;
        this.consultationsAction = consultationsAction;
        this.dietPlansAction = dietPlansAction;
        this.aiSummaryAction = aiSummaryAction;
        this.profileAction = profileAction;
        this.notificationsAction = notificationsAction;
    }

    public Node create() {

        BorderPane root = new BorderPane();

        URL stylesheet =
                getClass().getResource("/css/doctor.css");

        if (stylesheet == null) {
            throw new IllegalStateException(
                    "Could not find /css/doctor.css");
        }

        root.getStylesheets().add(stylesheet.toExternalForm());
        root.getStyleClass().add("page-background");

        VBox sidebar = createSidebar();
        root.setLeft(sidebar);

        // -----------------------------------------------------
        // TOP BAR
        // -----------------------------------------------------

        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 25, 0, 25));
        topBar.setPrefHeight(65);
        topBar.setMinHeight(65);
        topBar.setMaxHeight(65);
        topBar.setSpacing(12);
        topBar.getStyleClass().add("top-bar");

        Region sidebarOffset = new Region();
        sidebarOffset.setPrefWidth(24);
        sidebarOffset.setMinWidth(24);
        sidebarOffset.setMaxWidth(24);

        Button menuButton = new Button("☰");
        menuButton.getStyleClass().add("top-icon");
        menuButton.setFocusTraversable(false);
        menuButton.setOnAction(event -> {
            boolean visible = !sidebar.isVisible();
            sidebar.setVisible(visible);
            sidebar.setManaged(visible);
            sidebarOffset.setPrefWidth(visible ? 24 : 0);
            sidebarOffset.setMinWidth(visible ? 24 : 0);
            sidebarOffset.setMaxWidth(visible ? 24 : 0);
        });

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Button notificationButton = new Button("♧");
        notificationButton.getStyleClass().add("top-icon");
        notificationButton.setFocusTraversable(false);
        notificationButton.setOnAction(event -> {
            if (notificationsAction != null) {
                notificationsAction.run();
            }
        });

        Label notificationBadge = new Label("0");
        notificationBadge.getStyleClass().add("notification-badge");

        StackPane notificationStack =
                new StackPane(notificationButton, notificationBadge);
        StackPane.setAlignment(notificationBadge, Pos.TOP_RIGHT);
        notificationBadge.setTranslateX(-6);
        notificationBadge.setTranslateY(4);

        Button profileCircle = new Button("DR");
        profileCircle.getStyleClass().add("top-profile");
        profileCircle.setFocusTraversable(false);
        profileCircle.setOnAction(event -> {
            if (profileAction != null) {
                profileAction.run();
            }
        });

        topBar.getChildren().addAll(
                sidebarOffset, menuButton, topSpacer,
                notificationStack, profileCircle);

        // -----------------------------------------------------
        // MAIN CONTENT
        // -----------------------------------------------------

        VBox content = new VBox(20);
        content.setPadding(new Insets(25, 25, 40, 25));
        content.getStyleClass().add("doctor-content");

        // -----------------------------------------------------
        // HEADING + CREATE BUTTON
        // -----------------------------------------------------

        HBox headingRow = new HBox();
        headingRow.setAlignment(Pos.CENTER_LEFT);

        VBox heading = new VBox(5);
        Label title = new Label("Diet Plans");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label(
                "Create and manage personalized nutrition plans for your patients.");
        subtitle.getStyleClass().add("page-subtitle");
        heading.getChildren().addAll(title, subtitle);

        Region headingSpacer = new Region();
        HBox.setHgrow(headingSpacer, Priority.ALWAYS);

        Button createButton = new Button("+  Create Diet Plan");
        createButton.getStyleClass().add("create-diet-plan-button");
        createButton.setOnAction(event -> {
            System.out.println("Create Diet Plan clicked");
            // TODO: open the CreateDietPlan page later
        });

        headingRow.getChildren().addAll(
                heading, headingSpacer, createButton);

        // -----------------------------------------------------
        // -----------------------------------------------------

        HBox statistics = new HBox(12);
        statistics.getChildren().addAll(
                createStat(0, "●", "Total Plans", "normal"),
                createStat(1, "♙", "Conditions", "normal"),
                createStat(2, "✓", "Avg. Calories / day", "success"),
                createStat(3, "!", "Meals / plan", "warning"));

        HBox filterBar = new HBox(10);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(15));
        filterBar.getStyleClass().add("filter-bar");

        searchField = new TextField();
        searchField.setPromptText("Search by plan name or condition...");
        searchField.getStyleClass().add("search-field");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty()
                .addListener((o, ov, nv) -> applyFilter());

        conditionFilter = new ComboBox<>();
        conditionFilter.getItems().add("All Conditions");
        conditionFilter.setValue("All Conditions");
        conditionFilter.setPrefWidth(190);
        conditionFilter.getStyleClass().add("filter-combo");
        conditionFilter.valueProperty()
                .addListener((o, ov, nv) -> applyFilter());

        filterBar.getChildren().addAll(searchField, conditionFilter);

        plansContainer = new VBox(12);

        Label loading = new Label("Loading diet plans...");
        loading.getStyleClass().add("page-subtitle");
        plansContainer.getChildren().add(loading);

        content.getChildren().addAll(
                headingRow, statistics, filterBar, plansContainer);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("doctor-scroll");

        BorderPane contentArea = new BorderPane();
        contentArea.setTop(topBar);
        contentArea.setCenter(scrollPane);
        root.setCenter(contentArea);

        loadDietPlans();

        return root;
    }

    private VBox createStat(
            int index,
            String icon,
            String title,
            String type
    ) {

        VBox card = new VBox(7);
        card.setPadding(new Insets(15));
        card.getStyleClass().add("stat-card");

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("stat-icon-" + type);

        VBox text = new VBox(2);
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-name");

        Label valueLabel = new Label("–");
        valueLabel.getStyleClass().add("stat-value");
        if (index < statValues.length) {
            statValues[index] = valueLabel;
        }

        text.getChildren().addAll(titleLabel, valueLabel);
        row.getChildren().addAll(iconLabel, text);
        card.getChildren().add(row);

        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private VBox createDietPlanCard(DietPlan plan) {

        VBox card = new VBox(12);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("diet-plan-card");

        // -----------------------------------------------------
        // TOP ROW: condition tag + title + calories
        // -----------------------------------------------------

        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label conditionTag = new Label(
                plan.getCondition() == null
                        ? "General"
                        : plan.getCondition());
        conditionTag.getStyleClass().add("condition-tag");

        VBox planInfo = new VBox(3);
        Label planName = new Label(
                plan.getTitle() == null
                        ? "Diet Plan"
                        : plan.getTitle());
        planName.getStyleClass().add("patient-name");

        Label planDetail = new Label(
                (plan.getCalories() > 0
                        ? plan.getCalories() + " kcal / day"
                        : "Calories not set")
                        + "  •  "
                        + (plan.getItems() == null
                                ? 0 : plan.getItems().size())
                        + " meals / day");
        planDetail.getStyleClass().add("patient-description");

        planInfo.getChildren().addAll(planName, planDetail);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topRow.getChildren().addAll(
                conditionTag, planInfo, spacer);

        // -----------------------------------------------------
        // MEAL ITEMS
        // -----------------------------------------------------

        VBox itemsBox = new VBox(6);

        if (plan.getItems() == null || plan.getItems().isEmpty()) {

            Label none = new Label("No meal items yet.");
            none.getStyleClass().add("patient-description");
            itemsBox.getChildren().add(none);

        } else {

            for (String item : plan.getItems()) {
                itemsBox.getChildren().add(createMealRow(item));
            }
        }

        card.getChildren().addAll(topRow, itemsBox);

        return card;
    }

    private HBox createMealRow(String item) {

        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill: #b7135b; -fx-font-size: 9px;");

        Label text = new Label(item);
        text.getStyleClass().add("observation-text");
        text.setWrapText(true);

        row.getChildren().addAll(dot, text);
        return row;
    }

    private void applyFilter() {

        String query = searchField.getText() == null
                ? ""
                : searchField.getText().toLowerCase().trim();

        String condition = conditionFilter.getValue() == null
                ? "All Conditions"
                : conditionFilter.getValue();

        plansContainer.getChildren().clear();

        int shown = 0;

        for (DietPlan plan : allPlans) {

            String pTitle = plan.getTitle() == null
                    ? "" : plan.getTitle().toLowerCase();
            String pCondition = plan.getCondition() == null
                    ? "" : plan.getCondition().toLowerCase();

            boolean matchesSearch =
                    query.isEmpty()
                    || pTitle.contains(query)
                    || pCondition.contains(query);

            boolean matchesCondition =
                    "All Conditions".equals(condition)
                    || condition.equalsIgnoreCase(
                            plan.getCondition());

            if (matchesSearch && matchesCondition) {
                plansContainer.getChildren()
                        .add(createDietPlanCard(plan));
                shown++;
            }
        }

        if (shown == 0) {
            Label none = new Label(
                    "No diet plans match your search.");
            none.getStyleClass().add("page-subtitle");
            plansContainer.getChildren().add(none);
        }
    }

    private void loadDietPlans() {

        new Thread(() -> {

            List<DietPlan> plans =
                    dao.getDietPlansByDoctor(doctorEmail);

            final List<DietPlan> fPlans = plans;

            javafx.application.Platform.runLater(() -> {

                allPlans.clear();
                allPlans.addAll(fPlans);

                // ---------------------------------------------
                // STAT COUNTS
                // ---------------------------------------------

                Set<String> conditions = new HashSet<>();
                long totalCalories = 0;
                long totalMeals = 0;
                int withCalories = 0;

                for (DietPlan p : fPlans) {
                    if (p.getCondition() != null
                            && !p.getCondition().trim().isEmpty()) {
                        conditions.add(p.getCondition().trim());
                    }
                    if (p.getCalories() > 0) {
                        totalCalories += p.getCalories();
                        withCalories++;
                    }
                    if (p.getItems() != null) {
                        totalMeals += p.getItems().size();
                    }
                }

                statValues[0].setText(String.valueOf(fPlans.size()));
                statValues[1].setText(String.valueOf(conditions.size()));
                statValues[2].setText(
                        withCalories > 0
                                ? String.valueOf(
                                    totalCalories / withCalories)
                                : "—");
                statValues[3].setText(
                        fPlans.isEmpty()
                                ? "—"
                                : String.valueOf(
                                    totalMeals / fPlans.size()));

                // ---------------------------------------------
                // FILL CONDITION FILTER WITH REAL VALUES
                // ---------------------------------------------

                conditionFilter.getItems().clear();
                conditionFilter.getItems().add("All Conditions");
                for (String c : conditions) {
                    conditionFilter.getItems().add(c);
                }
                conditionFilter.setValue("All Conditions");

                // ---------------------------------------------
                // RENDER CARDS
                // ---------------------------------------------

                plansContainer.getChildren().clear();

                if (fPlans.isEmpty()) {
                    Label none = new Label(
                            "No diet plans yet for this doctor.");
                    none.getStyleClass().add("page-subtitle");
                    plansContainer.getChildren().add(none);
                } else {
                    for (DietPlan p : fPlans) {
                        plansContainer.getChildren()
                                .add(createDietPlanCard(p));
                    }
                }
            });
        }).start();
    }

    // =========================================================
    // =========================================================

    private VBox createSidebar() {

        VBox sidebar = new VBox();
        sidebar.setPrefWidth(280);
        sidebar.setMinWidth(280);
        sidebar.setMaxWidth(280);
        sidebar.setPadding(new Insets(0, 15, 15, 15));
        sidebar.getStyleClass().add("sidebar");

        HBox brandSection = new HBox(12);
        brandSection.setAlignment(Pos.CENTER_LEFT);
        brandSection.setPadding(new Insets(18, 10, 18, 10));

        Image logoImage = new Image(
                getClass().getResourceAsStream(
                        "/assets/images/HerHealthLogo.png"));
        ImageView logoImageView = new ImageView(logoImage);
        logoImageView.setFitWidth(55);
        logoImageView.setFitHeight(55);
        logoImageView.setPreserveRatio(true);

        VBox brandText = new VBox(2);
        Label brandName = new Label("HerHealth");
        brandName.getStyleClass().add("logo-title");
        Label tagline = new Label("Women for Wellness");
        tagline.getStyleClass().add("logo-subtitle");
        brandText.getChildren().addAll(brandName, tagline);
        brandSection.getChildren().addAll(logoImageView, brandText);

        VBox menu = new VBox(5);
        menu.setPadding(new Insets(10, 0, 0, 0));

        menu.getChildren().addAll(
                createMenuButton("⌂", "Dashboard", dashboardAction, false),
                createMenuButton("♙", "Patients", patientsAction, false),
                createMenuButton("▣", "Appointments", appointmentsAction, false),
                createMenuButton("♧", "Consultations", consultationsAction, false),
                createMenuButton("♡", "Diet Plans", dietPlansAction, true),
                createMenuButton("✦", "AI Summary", aiSummaryAction, false),
                createMenuButton("♙", "Profile", profileAction, false),
                createMenuButton("♧", "Notifications", notificationsAction, false));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label initials = new Label("DR");
        initials.getStyleClass().add("avatar");
        initials.setMinSize(40, 40);
        initials.setMaxSize(40, 40);
        initials.setAlignment(Pos.CENTER);

        Label doctorName = new Label("Doctor");
        doctorName.getStyleClass().add("doctor-name");

        Label email = new Label("");
        email.getStyleClass().add("doctor-email");

        // ✅ BOUND TO THE LOGGED-IN DOCTOR (Firestore)
        DoctorUserInfo.bind(initials, doctorName, email);
        DoctorUserInfo.refresh();

        VBox doctorInfo = new VBox(3, doctorName, email);
        HBox userRow = new HBox(10, initials, doctorInfo);
        userRow.setAlignment(Pos.CENTER_LEFT);

        Label logout = new Label("↪  Logout");
        logout.getStyleClass().add("logout-button");

        VBox userCard = new VBox(10, userRow, logout);
        userCard.setPadding(new Insets(12));
        userCard.getStyleClass().add("user-card");

        sidebar.getChildren().addAll(
                brandSection, menu, spacer, userCard);

        return sidebar;
    }

    private Button createMenuButton(
            String icon,
            String text,
            Runnable action,
            boolean active
    ) {

        Button button = new Button(icon + "    " + text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(42);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(10, 14, 10, 14));
        button.setFocusTraversable(false);
        button.getStyleClass().add(
                active ? "menu-button-active" : "menu-button");
        button.setOnAction(event -> {
            if (action != null) {
                action.run();
            }
        });
        return button;
    }
}
