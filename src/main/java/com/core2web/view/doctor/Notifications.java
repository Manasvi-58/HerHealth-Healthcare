package com.core2web.view.doctor;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import com.core2web.dao.doctordao.DoctorDataDao;
import com.core2web.model.doctor.DoctorNotification;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * NOTIFICATIONS — real data edition.
 *
 * Loaded live from Firestore (Notifications collection,
 * filtered by the logged-in doctor's email):
 *   - 4 stat counts (unread / today / total / important)
 *   - real notification rows
 *   - "Mark read" / "Mark all as read" write back to Firestore
 *   - top-bar badge = real unread count
 */
public class Notifications {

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

    private final String doctorEmail =
          com.core2web.controller.user.UserController. getLoggedInEmail();

    private final Label[] statValues = new Label[4];

    private VBox notificationsContainer;
    private Label notificationBadge;

    private final List<DoctorNotification> cachedNotifs = new ArrayList<>();

    public Notifications(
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

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button notificationButton = new Button("♧");
        notificationButton.getStyleClass().add("top-icon");
        notificationButton.setFocusTraversable(false);
        notificationButton.setOnAction(event -> {
            if (notificationsAction != null) {
                notificationsAction.run();
            }
        });

        notificationBadge = new Label("0");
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
                sidebarOffset, menuButton, spacer,
                notificationStack, profileCircle);

        // -----------------------------------------------------
        // MAIN CONTENT
        // -----------------------------------------------------

        VBox content = new VBox(20);
        content.setPadding(new Insets(25, 25, 40, 25));
        content.getStyleClass().add("doctor-content");

        VBox headingText = new VBox(5);
        Label title = new Label("Notifications");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label(
                "Stay updated with your latest patient and appointment activities.");
        subtitle.getStyleClass().add("page-subtitle");
        headingText.getChildren().addAll(title, subtitle);

        HBox heading = new HBox(headingText);
        heading.setAlignment(Pos.CENTER_LEFT);

        // -----------------------------------------------------
        // -----------------------------------------------------

        GridPane statistics = new GridPane();
        statistics.setHgap(15);
        statistics.setVgap(15);

        addStat(statistics, 0, 0, "●", "Unread", "normal");
        addStat(statistics, 1, 0, "▣", "Today", "warning");
        addStat(statistics, 2, 0, "♙", "Total", "success");
        addStat(statistics, 3, 0, "!", "Important", "danger");

        for (int i = 0; i < 4; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(25);
            statistics.getColumnConstraints().add(column);
        }

        // -----------------------------------------------------
        // NOTIFICATION CARD
        // -----------------------------------------------------

        VBox notificationCard = createNotificationCard();

        // -----------------------------------------------------
        // QUICK ACTIONS
        // -----------------------------------------------------

        HBox quickActions = createQuickActions();

        content.getChildren().addAll(
                heading, statistics, notificationCard, quickActions);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("doctor-scroll");

        BorderPane contentArea = new BorderPane();
        contentArea.setTop(topBar);
        contentArea.setCenter(scrollPane);
        root.setCenter(contentArea);

        loadNotifications();

        return root;
    }

    private void addStat(
            GridPane statistics,
            int col,
            int row,
            String icon,
            String name,
            String type
    ) {

        VBox card = new VBox(7);
        card.setPadding(new Insets(15));
        card.getStyleClass().add("stat-card");

        HBox top = new HBox(12);
        top.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("stat-icon-" + type);

        VBox text = new VBox(2);
        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("stat-name");

        int index = row * 4 + col;

        Label valueLabel = new Label("–");
        valueLabel.getStyleClass().add("stat-value");
        if (index < statValues.length) {
            statValues[index] = valueLabel;
        }

        text.getChildren().addAll(nameLabel, valueLabel);
        top.getChildren().addAll(iconLabel, text);
        card.getChildren().add(top);

        statistics.add(card, col, row);
    }

    private VBox createNotificationCard() {

        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("content-card");

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Recent Notifications");
        title.getStyleClass().add("card-title");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button markAll = new Button("Mark all as read");
        markAll.getStyleClass().add("link-button");
        markAll.setOnAction(event -> markAllAsRead());

        header.getChildren().addAll(title, headerSpacer, markAll);

        notificationsContainer = new VBox(0);

        Label loading = new Label("Loading notifications...");
        loading.getStyleClass().add("patient-description");
        notificationsContainer.getChildren().add(loading);

        card.getChildren().addAll(header, notificationsContainer);
        return card;
    }

    private HBox createNotificationRow(DoctorNotification n) {

        HBox row = new HBox(15);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 12, 14, 12));
        row.getStyleClass().add("notification-row");

        boolean unread = !n.isRead();

        Label iconLabel = new Label(unread ? "●" : "✓");
        iconLabel.getStyleClass().add(
                unread ? "notification-dot" : "notification-dot-light");
        iconLabel.setMinSize(40, 40);
        iconLabel.setMaxSize(40, 40);
        iconLabel.setAlignment(Pos.CENTER);

        VBox information = new VBox(4);

        Label titleLabel = new Label(
                n.getTitle() == null ? "Notification" : n.getTitle());
        titleLabel.getStyleClass().add("patient-name");

        Label descriptionLabel = new Label(
                n.getMessage() == null ? "" : n.getMessage());
        descriptionLabel.setWrapText(true);
        descriptionLabel.getStyleClass().add("patient-description");

        information.getChildren().addAll(titleLabel, descriptionLabel);

        Region rowSpacer = new Region();
        HBox.setHgrow(rowSpacer, Priority.ALWAYS);

        Label timeLabel = new Label(
                n.getDate() == null ? "" : n.getDate());
        timeLabel.getStyleClass().add("date-label");

        Label status = new Label(unread ? "New" : "Read");
        status.getStyleClass().add(
                unread ? "pending-badge" : "accepted-badge");

        row.getChildren().addAll(
                iconLabel, information, rowSpacer,
                timeLabel, status);

        if (unread) {

            Button readButton = new Button("Mark read");
            readButton.getStyleClass().add("small-button");
            readButton.setOnAction(event -> markRead(n));
            row.getChildren().add(readButton);
        }

        return row;
    }

    private void markRead(DoctorNotification n) {

        if (n.getId() == null) {
            return;
        }

        new Thread(() -> {

            boolean ok = dao.markNotificationRead(n.getId());

            if (ok) {
                Platform.runLater(() -> {
                    n.setRead(true);
                    renderList();   // redraws from the cached list
                });
            }
        }).start();
    }

    private void markAllAsRead() {

        new Thread(() -> {

            List<DoctorNotification> unread =
                    dao.getNotificationsFor(doctorEmail);

            for (DoctorNotification n : unread) {
                if (!n.isRead() && n.getId() != null) {
                    dao.markNotificationRead(n.getId());
                }
            }

            Platform.runLater(this::loadNotifications);

        }).start();
    }

    private void renderList() {

        // redraw from the cached list (no Firestore read on
        // the FX thread)
        List<DoctorNotification> all = cachedNotifs;

        sortDesc(all);

        notificationsContainer.getChildren().clear();

        if (all.isEmpty()) {
            Label none = new Label("No notifications yet.");
            none.getStyleClass().add("patient-description");
            notificationsContainer.getChildren().add(none);
        } else {
            for (DoctorNotification n : all) {
                notificationsContainer.getChildren()
                        .add(createNotificationRow(n));
            }
        }

        updateStats(all);
    }

    private void loadNotifications() {

        new Thread(() -> {

            List<DoctorNotification> notifs =
                    dao.getNotificationsFor(doctorEmail);

            final List<DoctorNotification> fNotifs = notifs;

            Platform.runLater(() -> {

                cachedNotifs.clear();
                cachedNotifs.addAll(fNotifs);

                sortDesc(fNotifs);

                notificationsContainer.getChildren().clear();

                if (fNotifs.isEmpty()) {
                    Label none =
                            new Label("No notifications yet.");
                    none.getStyleClass().add("patient-description");
                    notificationsContainer.getChildren().add(none);
                } else {
                    for (DoctorNotification n : fNotifs) {
                        notificationsContainer.getChildren()
                                .add(createNotificationRow(n));
                    }
                }

                updateStats(fNotifs);
            });
        }).start();
    }

    private void updateStats(List<DoctorNotification> all) {

        String today = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        int unread = 0;
        int todayCount = 0;
        int important = 0;

        for (DoctorNotification n : all) {

            if (!n.isRead()) {
                unread++;
            }

            if (today.equals(n.getDate())) {
                todayCount++;
            }

            String t = n.getTitle() == null
                    ? "" : n.getTitle().toLowerCase();
            if (t.contains("alert")
                    || t.contains("important")
                    || t.contains("urgent")) {
                important++;
            }
        }

        statValues[0].setText(String.valueOf(unread));
        statValues[1].setText(String.valueOf(todayCount));
        statValues[2].setText(String.valueOf(all.size()));
        statValues[3].setText(String.valueOf(important));

        notificationBadge.setText(String.valueOf(unread));
    }

    // sort by date descending
    private void sortDesc(List<DoctorNotification> list) {
        list.sort((x, y) -> {
            String dx = x.getDate() == null ? "" : x.getDate();
            String dy = y.getDate() == null ? "" : y.getDate();
            return dy.compareTo(dx);
        });
    }

    private HBox createQuickActions() {

        HBox card = new HBox(10);
        card.setAlignment(Pos.CENTER_RIGHT);

        Button patients =
                createQuickButton("View Patients", patientsAction);
        Button appointments =
                createQuickButton("Appointments", appointmentsAction);
        Button dashboard =
                createQuickButton("Back to Dashboard", dashboardAction);

        card.getChildren().addAll(patients, appointments, dashboard);
        return card;
    }

    private Button createQuickButton(String text, Runnable action) {

        Button button = new Button(text);
        button.setPrefWidth(145);
        button.getStyleClass().add("quick-button");
        button.setOnAction(event -> {
            if (action != null) {
                action.run();
            }
        });
        return button;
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
                createMenuButton("♡", "Diet Plans", dietPlansAction, false),
                createMenuButton("✦", "AI Summary", aiSummaryAction, false),
                createMenuButton("♙", "Profile", profileAction, false),
                createMenuButton("♧", "Notifications", notificationsAction, true));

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
