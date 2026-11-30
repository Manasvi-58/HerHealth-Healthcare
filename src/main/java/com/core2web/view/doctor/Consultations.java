package com.core2web.view.doctor;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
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
import com.core2web.model.doctor.Consultation;
import com.core2web.model.doctor.DoctorNotification;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * CONSULTATIONS — real data edition.
 *
 * Loaded live from Firestore (Consultations collection,
 * filtered by the logged-in doctor's email):
 *   - 4 stat counts
 *   - Active consultations card
 *   - Recently completed card
 */
public class Consultations {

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

    private VBox activeContainer;
    private VBox completedContainer;
    private Label notificationBadge;

    public Consultations(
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

    public BorderPane create() {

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
                sidebarOffset, menuButton, topSpacer,
                notificationStack, profileCircle);

        // -----------------------------------------------------
        // MAIN CONTENT
        // -----------------------------------------------------

        VBox content = new VBox(20);
        content.setPadding(new Insets(25, 25, 40, 25));
        content.getStyleClass().add("doctor-content");

        VBox heading = new VBox(5);
        Label title = new Label("Consultations");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label(
                "Manage your ongoing and completed patient consultations.");
        subtitle.getStyleClass().add("page-subtitle");
        heading.getChildren().addAll(title, subtitle);

        // -----------------------------------------------------
        // -----------------------------------------------------

        GridPane statistics = new GridPane();
        statistics.setHgap(12);
        statistics.setVgap(12);

        addStat(statistics, 0, 0, "●", "Active consultations", "normal");
        addStat(statistics, 1, 0, "✓", "Completed", "success");
        addStat(statistics, 2, 0, "♙", "Total patients", "normal");
        addStat(statistics, 3, 0, "!", "Medicines issued", "warning");

        for (int i = 0; i < 4; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(25);
            statistics.getColumnConstraints().add(column);
        }

        // -----------------------------------------------------
        // ACTIVE + COMPLETED CARDS
        // -----------------------------------------------------

        VBox activeCard = createActiveConsultations();
        VBox completedCard = createCompletedConsultations();

        HBox consultationSection = new HBox(15);
        HBox.setHgrow(activeCard, Priority.ALWAYS);
        HBox.setHgrow(completedCard, Priority.ALWAYS);
        consultationSection.getChildren().addAll(activeCard, completedCard);

        content.getChildren().addAll(
                heading, statistics, consultationSection);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("doctor-scroll");

        BorderPane contentArea = new BorderPane();
        contentArea.setTop(topBar);
        contentArea.setCenter(scrollPane);
        root.setCenter(contentArea);

        loadConsultations();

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

    private VBox createActiveConsultations() {

        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("content-card");

        Label title = new Label("Active consultations");
        title.getStyleClass().add("card-title");

        activeContainer = new VBox(10);

        Label loading = new Label("Loading consultations...");
        loading.getStyleClass().add("patient-description");
        activeContainer.getChildren().add(loading);

        card.getChildren().addAll(title, activeContainer);

        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private VBox createCompletedConsultations() {

        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("content-card");

        Label title = new Label("Recently completed");
        title.getStyleClass().add("card-title");

        completedContainer = new VBox(10);

        Label loading = new Label("Loading...");
        loading.getStyleClass().add("patient-description");
        completedContainer.getChildren().add(loading);

        card.getChildren().addAll(title, completedContainer);

        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private HBox createConsultationRow(
            Consultation c,
            String badge,
            String badgeClass
    ) {

        String pName =
                (c.getPatientName() == null || c.getPatientName().isEmpty())
                        ? "Patient"
                        : c.getPatientName();

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("risk-row");

        Label avatar = new Label(getInitials(pName));
        avatar.getStyleClass().add("small-avatar");

        VBox information = new VBox(3);

        Label nameLabel = new Label(pName);
        nameLabel.getStyleClass().add("patient-name");

        StringBuilder desc = new StringBuilder();
        if (c.getDiagnosis() != null && !c.getDiagnosis().isEmpty()) {
            desc.append(c.getDiagnosis());
        }
        if (c.getMedicines() != null && !c.getMedicines().isEmpty()) {
            if (desc.length() > 0) desc.append("  •  ");
            desc.append(c.getMedicines());
        }
        if (desc.length() == 0) {
            desc.append("Consultation");
        }

        Label descriptionLabel = new Label(desc.toString());
        descriptionLabel.getStyleClass().add("patient-description");

        information.getChildren().addAll(nameLabel, descriptionLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label dateLabel = new Label(
                c.getDate() == null ? "—" : c.getDate());
        dateLabel.getStyleClass().add("date-label");

        Label badgeLabel = new Label(badge);
        badgeLabel.getStyleClass().add(badgeClass);

        row.getChildren().addAll(
                avatar, information, spacer, dateLabel, badgeLabel);

        return row;
    }

    private Label createEmptyRow(String text) {

        Label none = new Label(text);
        none.getStyleClass().add("patient-description");
        return none;
    }

    private void loadConsultations() {

        new Thread(() -> {

            List<Consultation> consults =
                    dao.getConsultationsByDoctor(doctorEmail);

            List<DoctorNotification> notifs =
                    dao.getNotificationsFor(doctorEmail);

            final List<Consultation> fConsults = consults;
            final List<DoctorNotification> fNotifs = notifs;

            javafx.application.Platform.runLater(() -> {

                // ---------------------------------------------
                // STAT COUNTS
                // ---------------------------------------------

                int active = 0;
                int completed = 0;
                int medicines = 0;
                Set<String> patients = new HashSet<>();

                for (Consultation c : fConsults) {

                    if ("Active".equalsIgnoreCase(c.getStatus())) {
                        active++;
                    }

                    if ("Completed".equalsIgnoreCase(c.getStatus())) {
                        completed++;
                    }

                    if (c.getMedicines() != null
                            && !c.getMedicines().trim().isEmpty()) {
                        medicines++;
                    }

                    if (c.getPatientName() != null
                            && !c.getPatientName().trim().isEmpty()) {
                        patients.add(c.getPatientName().trim());
                    }
                }

                statValues[0].setText(String.valueOf(active));
                statValues[1].setText(String.valueOf(completed));
                statValues[2].setText(String.valueOf(patients.size()));
                statValues[3].setText(String.valueOf(medicines));

                int unread = 0;
                for (DoctorNotification n : fNotifs) {
                    if (!n.isRead()) unread++;
                }
                notificationBadge.setText(String.valueOf(unread));

                activeContainer.getChildren().clear();

                List<Consultation> activeList = new ArrayList<>();
                for (Consultation c : fConsults) {
                    if ("Active".equalsIgnoreCase(c.getStatus())) {
                        activeList.add(c);
                    }
                }
                sortDesc(activeList);

                if (activeList.isEmpty()) {
                    activeContainer.getChildren().add(
                            createEmptyRow("No active consultations."));
                } else {
                    for (Consultation c : activeList) {
                        activeContainer.getChildren().add(
                                createConsultationRow(
                                        c, "Active", "pending-badge"));
                    }
                }

                completedContainer.getChildren().clear();

                List<Consultation> completedList = new ArrayList<>();
                for (Consultation c : fConsults) {
                    if ("Completed".equalsIgnoreCase(c.getStatus())) {
                        completedList.add(c);
                    }
                }
                sortDesc(completedList);

                if (completedList.isEmpty()) {
                    completedContainer.getChildren().add(
                            createEmptyRow("No completed consultations."));
                } else {
                    int i = 0;
                    for (Consultation c : completedList) {
                        if (i >= 4) break;
                        completedContainer.getChildren().add(
                                createConsultationRow(
                                        c, "✓ Completed",
                                        "accepted-badge"));
                        i++;
                    }
                }
            });
        }).start();
    }

    // sort by date descending ("yyyy-MM-dd" sorts as string)
    private void sortDesc(List<Consultation> list) {
        list.sort((x, y) -> {
            String dx = x.getDate() == null ? "" : x.getDate();
            String dy = y.getDate() == null ? "" : y.getDate();
            return dy.compareTo(dx);
        });
    }

    private String getInitials(String name) {

        if (name == null || name.trim().isEmpty()) return "?";

        String[] parts = name.trim().split("\\s+");

        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0)
                    + parts[1].charAt(0)).toUpperCase();
        }

        return ("" + parts[0].charAt(0)).toUpperCase();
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
                createMenuButton("♧", "Consultations", consultationsAction, true),
                createMenuButton("♡", "Diet Plans", dietPlansAction, false),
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
