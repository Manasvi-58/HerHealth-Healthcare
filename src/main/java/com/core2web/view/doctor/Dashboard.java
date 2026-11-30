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

import com.core2web.controller.doctor.DoctorController;
import com.core2web.dao.doctordao.DoctorDataDao;
import com.core2web.model.doctor.Appointment;
import com.core2web.model.doctor.Consultation;
import com.core2web.model.doctor.DietPlan;
import com.core2web.model.doctor.DoctorDB;
import com.core2web.model.doctor.DoctorNotification;
import com.core2web.model.doctor.PatientInfo;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * DASHBOARD — real data edition.
 *
 * Every card is loaded live from Firestore:
 *   - 8 stat counts (appointments, requests, patients, ...)
 *   - Today's schedule (real appointments)
 *   - Recent consultations
 *   - Recent patient activity
 *   - Notifications (unread badge included)
 *   - Next 14 days calendar with real per-day counts
 *   - Heading name + top-bar initials + sidebar user card
 */
public class Dashboard {

    private final Runnable dashboardAction;
    private final Runnable patientsAction;
    private final Runnable appointmentsAction;
    private final Runnable consultationsAction;
    private final Runnable dietPlansAction;
    private final Runnable aiSummaryAction;
    private final Runnable profileAction;
    private final Runnable notificationsAction;

    private final DoctorDataDao dao = new DoctorDataDao();

    private final String doctorEmail =
        com.core2web.controller.user.UserController. getLoggedInEmail();
        

    private Label headingTitle;

    private final Label[] statValues = new Label[8];

    private VBox scheduleContainer;
    private VBox consultsContainer;
    private VBox activityContainer;
    private VBox notificationsContainer;

    private final Label[] calendarCounts = new Label[14];

    private Label notificationBadge;
    private Button profileButton;

    private Label sidebarInitials;
    private Label sidebarName;
    private Label sidebarEmail;

    public Dashboard(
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

        // -----------------------------------------------------
        // LOAD CSS
        // -----------------------------------------------------

        URL stylesheet =
                getClass().getResource("/css/doctor.css");

        if (stylesheet == null) {
            throw new IllegalStateException(
                    "Could not find /css/doctor.css"
            );
        }

        root.getStylesheets().add(
                stylesheet.toExternalForm()
        );

        root.getStyleClass().add(
                "page-background"
        );

        // -----------------------------------------------------
        // SIDEBAR
        // -----------------------------------------------------

        VBox sidebar = createSidebar();

        root.setLeft(sidebar);

        // -----------------------------------------------------
        // TOP BAR
        // -----------------------------------------------------

        HBox topBar = createTopBar(sidebar);

        // -----------------------------------------------------
        // MAIN CONTENT
        // -----------------------------------------------------

        VBox content =
                new VBox(20);

        content.setPadding(
                new Insets(
                        25,
                        25,
                        40,
                        25
                )
        );

        content.getStyleClass().add(
                "doctor-content"
        );

        // -----------------------------------------------------
        // SCROLL
        // -----------------------------------------------------

        ScrollPane scrollPane =
                new ScrollPane(content);

        scrollPane.setFitToWidth(true);

        scrollPane.setVbarPolicy(
        ScrollPane.ScrollBarPolicy.NEVER
);

scrollPane.setHbarPolicy(
        ScrollPane.ScrollBarPolicy.NEVER
);

        scrollPane.getStyleClass().add(
                "doctor-scroll"
        );

        // -----------------------------------------------------
        // HEADING
        // -----------------------------------------------------

        HBox heading =
                createHeading();

        // -----------------------------------------------------
        // STATISTICS
        // -----------------------------------------------------

        GridPane statistics =
                createStatistics();

        // -----------------------------------------------------
        // TODAY'S SCHEDULE + RECENT CONSULTATIONS
        // -----------------------------------------------------

        VBox scheduleCard =
                createScheduleCard();

        VBox riskCard =
                createRiskCard();

        HBox scheduleSection =
                new HBox(15);

        HBox.setHgrow(
                scheduleCard,
                Priority.ALWAYS
        );

        scheduleSection.getChildren().addAll(
                scheduleCard,
                riskCard
        );

        // -----------------------------------------------------
        // LOWER SECTION
        // -----------------------------------------------------

        VBox recentActivity =
                createRecentActivity();

        VBox notifications =
                createNotifications();

        VBox nextDays =
                createNextDays();

        HBox lowerSection =
                new HBox(15);

        HBox.setHgrow(
                recentActivity,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                notifications,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                nextDays,
                Priority.ALWAYS
        );

        lowerSection.getChildren().addAll(
                recentActivity,
                notifications,
                nextDays
        );

        // -----------------------------------------------------
        // ADD EVERYTHING
        // -----------------------------------------------------

        content.getChildren().addAll(
                heading,
                statistics,
                scheduleSection,
                lowerSection
        );

        BorderPane contentArea =
                new BorderPane();

        contentArea.setTop(topBar);
        contentArea.setCenter(scrollPane);

        root.setCenter(contentArea);

        loadDashboardData();

        return root;
    }

    private HBox createTopBar(
            VBox sidebar
    ) {

        HBox topBar =
                new HBox();

        topBar.setAlignment(
                Pos.CENTER_LEFT
        );

        topBar.setPadding(
                new Insets(
                        0,
                        25,
                        0,
                        25
                )
        );

        topBar.setPrefHeight(65);
        topBar.setMinHeight(65);
        topBar.setMaxHeight(65);
        topBar.setSpacing(12);

        topBar.getStyleClass().add(
                "top-bar"
        );

        // -----------------------------------------------------
        // SIDEBAR OFFSET FOR HAMBURGER
        // -----------------------------------------------------

        Region sidebarOffset =
                new Region();

        sidebarOffset.setPrefWidth(
                24
        );

        sidebarOffset.setMinWidth(
                24
        );

        sidebarOffset.setMaxWidth(
                24
        );

        // -----------------------------------------------------
        // HAMBURGER
        // -----------------------------------------------------

        Button menuButton =
                new Button("☰");

        menuButton.getStyleClass().add(
                "top-icon"
        );

        menuButton.setFocusTraversable(
                false
        );

        menuButton.setOnAction(
                event -> {

                    boolean visible =
                            !sidebar.isVisible();

                    sidebar.setVisible(
                            visible
                    );

                    sidebar.setManaged(
                            visible
                    );

                    sidebarOffset.setPrefWidth(
                            visible ? 24 : 0
                    );

                    sidebarOffset.setMinWidth(
                            visible ? 24 : 0
                    );

                    sidebarOffset.setMaxWidth(
                            visible ? 24 : 0
                    );
                }
        );

        // -----------------------------------------------------
        // SPACER
        // -----------------------------------------------------

        Region spacer =
                new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        // -----------------------------------------------------
        // NOTIFICATION
        // -----------------------------------------------------

        Button notificationButton =
                new Button("♧");

        notificationButton.getStyleClass().add(
                "top-icon"
        );

        notificationButton.setFocusTraversable(
                false
        );

        notificationButton.setOnAction(
                event -> {

                    if (notificationsAction != null) {
                        notificationsAction.run();
                    }
                }
        );

        notificationBadge =
                new Label("0");

        notificationBadge.getStyleClass().add(
                "notification-badge"
        );

        StackPane notificationStack =
                new StackPane(notificationButton, notificationBadge);

        StackPane.setAlignment(
                notificationBadge,
                Pos.TOP_RIGHT
        );

        notificationBadge.setTranslateX(
                -6
        );

        notificationBadge.setTranslateY(
                4
        );

        // -----------------------------------------------------
        // -----------------------------------------------------

        profileButton =
                new Button("DR");

        profileButton.getStyleClass().add(
                "top-profile"
        );

        profileButton.setFocusTraversable(
                false
        );

        profileButton.setOnAction(
                event -> {

                    if (profileAction != null) {
                        profileAction.run();
                    }
                }
        );

        topBar.getChildren().addAll(
                sidebarOffset,
                menuButton,
                spacer,
                notificationStack,
                profileButton
        );

        return topBar;
    }

    private HBox createHeading() {

        HBox heading =
                new HBox();

        heading.setAlignment(
                Pos.CENTER_LEFT
        );

        VBox headingText =
                new VBox(4);

        headingTitle =
                new Label(
                        "Good day, Doctor"
                );

        headingTitle.getStyleClass().add(
                "page-title"
        );

        Label subtitle =
                new Label(
                        "Here is what needs your attention today."
                );

        subtitle.getStyleClass().add(
                "page-subtitle"
        );

        headingText.getChildren().addAll(
                headingTitle,
                subtitle
        );

        Region spacer =
                new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        // -----------------------------------------------------
        // MANAGE SCHEDULE
        // -----------------------------------------------------

        Button scheduleButton =
                new Button(
                        "▣  Manage schedule"
                );

        scheduleButton.getStyleClass().add(
                "secondary-button"
        );

        scheduleButton.setOnAction(
                event -> {

                    if (appointmentsAction != null) {
                        appointmentsAction.run();
                    }
                }
        );

        // -----------------------------------------------------
        // START CONSULTATION
        // -----------------------------------------------------

        Button consultationButton =
                new Button(
                        "♡  Start consultation"
                );

        consultationButton.getStyleClass().add("start-consultation-button");

        consultationButton.setOnAction(
                event -> {

                    if (consultationsAction != null) {
                        consultationsAction.run();
                    }
                }
        );

        HBox buttons =
                new HBox(
                        10,
                        scheduleButton,
                        consultationButton
                );

        heading.getChildren().addAll(
                headingText,
                spacer,
                buttons
        );

        return heading;
    }

    // =========================================================
    // =========================================================

    private GridPane createStatistics() {

        GridPane statistics =
                new GridPane();

        statistics.setHgap(12);
        statistics.setVgap(12);

        addStatCard(statistics, 0, 0, "▣", "Today's appointments", "normal");
        addStatCard(statistics, 1, 0, "◷", "Pending requests", "warning");
        addStatCard(statistics, 2, 0, "▣", "Upcoming", "normal");
        addStatCard(statistics, 3, 0, "✓", "Completed consults", "success");
        addStatCard(statistics, 0, 1, "♙", "Total patients", "normal");
        addStatCard(statistics, 1, 1, "!", "Emergency requests", "danger");
        addStatCard(statistics, 2, 1, "♙", "Active consultations", "normal");
        addStatCard(statistics, 3, 1, "♡", "Diet plans", "normal");

        // -----------------------------------------------------
        // EQUAL WIDTH COLUMNS
        // -----------------------------------------------------

        for (int i = 0; i < 4; i++) {

            ColumnConstraints column =
                    new ColumnConstraints();

            column.setPercentWidth(
                    25
            );

            statistics.getColumnConstraints()
                    .add(column);
        }

        return statistics;
    }

    private void addStatCard(
            GridPane statistics,
            int col,
            int row,
            String icon,
            String name,
            String type
    ) {

        VBox card =
                new VBox(7);

        card.setPadding(
                new Insets(15)
        );

        card.getStyleClass().add(
                "stat-card"
        );

        HBox top =
                new HBox(12);

        top.setAlignment(
                Pos.CENTER_LEFT
        );

        Label iconLabel =
                new Label(icon);

        iconLabel.getStyleClass().add(
                "stat-icon-" + type
        );

        VBox text =
                new VBox(2);

        Label nameLabel =
                new Label(name);

        nameLabel.getStyleClass().add(
                "stat-name"
        );

        int index = row * 4 + col;

        Label valueLabel =
                new Label("–");

        valueLabel.getStyleClass().add(
                "stat-value"
        );

        if (index < statValues.length) {
            statValues[index] = valueLabel;
        }

        text.getChildren().addAll(
                nameLabel,
                valueLabel
        );

        top.getChildren().addAll(
                iconLabel,
                text
        );

        card.getChildren().add(
                top
        );

        statistics.add(card, col, row);
    }

    private VBox createScheduleCard() {

        VBox card =
                new VBox(15);

        card.setPadding(
                new Insets(20)
        );

        card.getStyleClass().add(
                "content-card"
        );

        Label heading =
                new Label(
                        "Today's schedule"
                );

        heading.getStyleClass().add(
                "card-title"
        );

        scheduleContainer =
                new VBox(12);

        Label loading =
                new Label(
                        "Loading today's schedule..."
                );

        loading.getStyleClass().add(
                "patient-description"
        );

        scheduleContainer.getChildren().add(
                loading
        );

        card.getChildren().addAll(
                heading,
                scheduleContainer
        );

        HBox.setHgrow(
                card,
                Priority.ALWAYS
        );

        return card;
    }

    private HBox createAppointmentRow(
            Appointment a
    ) {

        String pName =
                a.getPatientName() == null
                        ? "Patient"
                        : a.getPatientName();

        HBox appointment =
                new HBox(15);

        appointment.setAlignment(
                Pos.CENTER_LEFT
        );

        Label initials =
                new Label(
                        initialsOf(pName)
                );

        initials.getStyleClass().add(
                "patient-avatar"
        );

        VBox patientInfo =
                new VBox(3);

        Label name =
                new Label(pName);

        name.getStyleClass().add(
                "patient-name"
        );

        Label reason =
                new Label(
                        a.getNotes() == null || a.getNotes().isEmpty()
                                ? "Appointment"
                                : a.getNotes()
                );

        reason.getStyleClass().add(
                "patient-description"
        );

        patientInfo.getChildren().addAll(
                name,
                reason
        );

        Region spacer =
                new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        Label time =
                new Label(
                        a.getTime() == null ? "" : a.getTime()
                );

        time.getStyleClass().add(
                "appointment-time"
        );

        Label mode =
                new Label(
                        a.getType() == null ? "" : a.getType()
                );

        mode.getStyleClass().add(
                "tag-pink"
        );

        Label status =
                new Label(
                        a.getStatus() == null ? "" : a.getStatus()
                );

        if ("Requested".equals(a.getStatus())) {

            status.getStyleClass().add(
                    "pending-badge"
            );

        } else if ("Completed".equals(a.getStatus())) {

            status.getStyleClass().add(
                    "accepted-badge"
            );

        } else {

            status.getStyleClass().add(
                    "tag-pink"
            );
        }

        appointment.getChildren().addAll(
                initials,
                patientInfo,
                spacer,
                time,
                mode,
                status
        );

        return appointment;
    }

    private VBox createRiskCard() {

        VBox card =
                new VBox(10);

        card.setPadding(
                new Insets(20)
        );

        card.setPrefWidth(
                400
        );

        card.getStyleClass().add(
                "content-card"
        );

        Label heading =
                new Label(
                        "Recent consultations"
                );

        heading.getStyleClass().add(
                "card-title"
        );

        consultsContainer =
                new VBox(10);

        Label loading =
                new Label("Loading...");

        loading.getStyleClass().add(
                "patient-description"
        );

        consultsContainer.getChildren().add(
                loading
        );

        card.getChildren().addAll(
                heading,
                consultsContainer
        );

        return card;
    }

    private HBox createRiskRow(
            String name,
            String description,
            String badge,
            String type
    ) {

        HBox row =
                new HBox(10);

        row.setAlignment(
                Pos.CENTER_LEFT
        );

        row.getStyleClass().add(
                "risk-row"
        );

        VBox information =
                new VBox(3);

        Label nameLabel =
                new Label(name);

        nameLabel.getStyleClass().add(
                "patient-name"
        );

        Label descriptionLabel =
                new Label(description);

        descriptionLabel.getStyleClass().add(
                "patient-description"
        );

        information.getChildren().addAll(
                nameLabel,
                descriptionLabel
        );

        Region spacer =
                new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        Label badgeLabel =
                new Label(badge);

        if (type.equals("completed")) {

            badgeLabel.getStyleClass().add(
                    "tag-pink"
            );

        } else {

            badgeLabel.getStyleClass().add(
                    "pending-badge"
            );
        }

        row.getChildren().addAll(
                information,
                spacer,
                badgeLabel
        );

        return row;
    }

    private VBox createRecentActivity() {

        VBox card =
                new VBox(12);

        card.setPadding(
                new Insets(20)
        );

        card.getStyleClass().add(
                "content-card"
        );

        Label heading =
                new Label(
                        "Recent patient activity"
                );

        heading.getStyleClass().add(
                "card-title"
        );

        activityContainer =
                new VBox(12);

        Label loading =
                new Label("Loading...");

        loading.getStyleClass().add(
                "patient-description"
        );

        activityContainer.getChildren().add(
                loading
        );

        card.getChildren().addAll(
                heading,
                activityContainer
        );

        HBox.setHgrow(
                card,
                Priority.ALWAYS
        );

        return card;
    }

    private HBox createActivityRow(
            String initials,
            String name,
            String description,
            String date
    ) {

        HBox row =
                new HBox(10);

        row.setAlignment(
                Pos.CENTER_LEFT
        );

        Label avatar =
                new Label(initials);

        avatar.getStyleClass().add(
                "small-avatar"
        );

        VBox information =
                new VBox(2);

        Label nameLabel =
                new Label(name);

        nameLabel.getStyleClass().add(
                "patient-name"
        );

        Label descriptionLabel =
                new Label(description);

        descriptionLabel.getStyleClass().add(
                "patient-description"
        );

        information.getChildren().addAll(
                nameLabel,
                descriptionLabel
        );

        Region spacer =
                new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        Label dateLabel =
                new Label(date);

        dateLabel.getStyleClass().add(
                "date-label"
        );

        row.getChildren().addAll(
                avatar,
                information,
                spacer,
                dateLabel
        );

        return row;
    }

    // =========================================================
    // =========================================================

    private VBox createNotifications() {

        VBox card =
                new VBox(12);

        card.setPadding(
                new Insets(20)
        );

        card.getStyleClass().add(
                "content-card"
        );

        Label heading =
                new Label(
                        "Notifications"
                );

        heading.getStyleClass().add(
                "card-title"
        );

        notificationsContainer =
                new VBox(12);

        Label loading =
                new Label("Loading...");

        loading.getStyleClass().add(
                "patient-description"
        );

        notificationsContainer.getChildren().add(
                loading
        );

        Button viewAll = new Button("View all notifications");
        viewAll.getStyleClass().add("view-all-notifications-button");

        viewAll.setOnAction(
                event -> {

                    if (notificationsAction != null) {
                        notificationsAction.run();
                    }
                }
        );

        card.getChildren().addAll(
                heading,
                notificationsContainer,
                viewAll
        );

        HBox.setHgrow(
                card,
                Priority.ALWAYS
        );

        return card;
    }

    private HBox createNotification(
            String title,
            String description,
            boolean unread
    ) {

        HBox row =
                new HBox(10);

        row.setAlignment(
                Pos.TOP_LEFT
        );

        Label dot =
                new Label("●");

        dot.getStyleClass().add(
                unread
                        ? "notification-dot"
                        : "notification-dot-light"
        );

        VBox information =
                new VBox(2);

        Label titleLabel =
                new Label(title);

        titleLabel.getStyleClass().add(
                "notification-title"
        );

        Label descriptionLabel =
                new Label(description);

        descriptionLabel.setWrapText(
                true
        );

        descriptionLabel.getStyleClass().add(
                "patient-description"
        );

        information.getChildren().addAll(
                titleLabel,
                descriptionLabel
        );

        row.getChildren().addAll(
                dot,
                information
        );

        return row;
    }

    private VBox createNextDays() {

        VBox card =
                new VBox(14);

        card.setPadding(
                new Insets(20)
        );

        card.getStyleClass().add(
                "content-card"
        );

        // -----------------------------------------------------
        // TITLE
        // -----------------------------------------------------

        Label heading =
                new Label(
                        "Next 14 days"
                );

        heading.getStyleClass().add(
                "card-title"
        );

        card.getChildren().add(
                heading
        );

        // -----------------------------------------------------
        // -----------------------------------------------------

        GridPane calendar =
                new GridPane();

        calendar.setHgap(8);
        calendar.setVgap(8);

        calendar.setMaxWidth(
                Double.MAX_VALUE
        );

        LocalDate today =
                LocalDate.now();

        for (int i = 0; i < 14; i++) {

            LocalDate day =
                    today.plusDays(i);

            boolean selected =
                    i == 0;

            VBox dayCell =
                    createCalendarDay(
                            String.valueOf(
                                    day.getDayOfMonth()
                            ),
                            "-",
                            selected,
                            i
                    );

            calendar.add(
                    dayCell,
                    i % 7,
                    i / 7
            );

            if (i < 7) {

                ColumnConstraints column =
                        new ColumnConstraints();

                column.setPercentWidth(
                        14.285
                );

                if (calendar.getColumnConstraints().size()
                        < 7) {

                    calendar.getColumnConstraints()
                            .add(column);
                }
            }
        }

        card.getChildren().add(
                calendar
        );

        // -----------------------------------------------------
        // SEPARATOR
        // -----------------------------------------------------

        Region separator =
                new Region();

        separator.setPrefHeight(
                1
        );

        separator.setMaxWidth(
                Double.MAX_VALUE
        );

        separator.setStyle(
                "-fx-background-color: #f0cfd6;"
        );

        card.getChildren().add(
                separator
        );

        // -----------------------------------------------------
        // QUICK ACTIONS
        // -----------------------------------------------------

        GridPane actions =
                new GridPane();

        actions.setHgap(8);
        actions.setVgap(8);

        actions.setMaxWidth(
                Double.MAX_VALUE
        );

        Button patients =
                createQuickAction(
                        "♙",
                        "Patients",
                        patientsAction
                );

        Button diet =
                createQuickAction(
                        "♡",
                        "Diet plans",
                        dietPlansAction
                );

        Button ai =
                createQuickAction(
                        "✦",
                        "AI summary",
                        aiSummaryAction
                );

        Button requests =
                createQuickAction(
                        "▣",
                        "Requests",
                        appointmentsAction
                );

        actions.add(
                patients,
                0,
                0
        );

        actions.add(
                diet,
                1,
                0
        );

        actions.add(
                ai,
                0,
                1
        );

        actions.add(
                requests,
                1,
                1
        );

        ColumnConstraints actionColumn1 =
                new ColumnConstraints();

        actionColumn1.setPercentWidth(
                50
        );

        ColumnConstraints actionColumn2 =
                new ColumnConstraints();

        actionColumn2.setPercentWidth(
                50
        );

        actions.getColumnConstraints()
                .addAll(
                        actionColumn1,
                        actionColumn2
                );

        card.getChildren().add(
                actions
        );

        HBox.setHgrow(
                card,
                Priority.ALWAYS
        );

        return card;
    }

    private VBox createCalendarDay(
        String date,
        String count,
        boolean selected,
        int index
    ) {

    VBox cell = new VBox(2);

    cell.setAlignment(Pos.CENTER);
    cell.setMaxWidth(Double.MAX_VALUE);
    cell.setPrefHeight(54);
    cell.setMinHeight(54);
    cell.setPadding(new Insets(6, 3, 5, 3));

    cell.getStyleClass().add(selected ? "calendar-day-selected" : "calendar-day-normal");

    Label dateLabel = new Label(date);
    dateLabel.getStyleClass().add("calendar-label-date");

    Label countLabel = new Label(count);
    countLabel.getStyleClass().add("calendar-label-count");

    if (index >= 0 && index < calendarCounts.length) {
        calendarCounts[index] = countLabel;
    }

    cell.getChildren().addAll(dateLabel, countLabel);
    return cell;
    }

   private Button createQuickAction(String icon, String text, Runnable action) {

    Button button = new Button();

    button.setMaxWidth(Double.MAX_VALUE);
    button.setPrefHeight(38);
    button.setFocusTraversable(false);

    button.getStyleClass().add("quick-action-btn");

    HBox content = new HBox(8);
    content.setAlignment(Pos.CENTER);

    Label iconLabel = new Label(icon);
    iconLabel.getStyleClass().add("quick-action-icon");

    Label textLabel = new Label(text);
    textLabel.getStyleClass().add("quick-action-text");

    content.getChildren().addAll(iconLabel, textLabel);

    button.setGraphic(content);

    if (action != null) {
        button.setOnAction(event -> action.run());
    }

    return button;
   }

    private void loadDashboardData() {

        new Thread(() -> {

            List<Appointment> appts =
                    dao.getAppointmentsByDoctor(doctorEmail);

            List<Consultation> consults =
                    dao.getConsultationsByDoctor(doctorEmail);

            List<DoctorNotification> notifs =
                    dao.getNotificationsFor(doctorEmail);

            List<DietPlan> plans =
                    dao.getDietPlansByDoctor(doctorEmail);

            List<PatientInfo> patients =
                    dao.getAllPatients();

            DoctorDB doc = null;

            try {
                doc = new DoctorController()
                        .getDoctorByEmail(doctorEmail);
            } catch (Exception e) {
                System.out.println(
                    "Dashboard doctor load error: "
                    + e.getMessage()
                );
            }

            final List<Appointment> fAppts = appts;
            final List<Consultation> fConsults = consults;
            final List<DoctorNotification> fNotifs = notifs;
            final List<DietPlan> fPlans = plans;
            final List<PatientInfo> fPatients = patients;
            final DoctorDB fDoc = doc;

            javafx.application.Platform.runLater(() -> {

                String today = LocalDate.now()
                        .format(
                            DateTimeFormatter
                                    .ofPattern("yyyy-MM-dd")
                        );

                // -------------------------------------------------
                // STAT COUNTS
                // -------------------------------------------------

                int todayCount = 0;
                int requested = 0;
                int upcoming = 0;
                int completed = 0;
                int emergency = 0;

                for (Appointment a : fAppts) {

                    if (today.equals(a.getDate())) {
                        todayCount++;
                    }

                    if ("Requested".equals(a.getStatus())) {
                        requested++;
                    }

                    boolean future =
                            a.getDate() != null
                            && a.getDate().compareTo(today) > 0;

                    if (future
                            && ("Accepted".equals(a.getStatus())
                                || "Requested".equals(a.getStatus()))) {

                        upcoming++;
                    }

                    if ("Completed".equals(a.getStatus())) {
                        completed++;
                    }

                    if (a.isEmergency()) {
                        emergency++;
                    }
                }

                int activeConsults = 0;

                for (Consultation c : fConsults) {
                    if ("Active".equals(c.getStatus())) {
                        activeConsults++;
                    }
                }

                statValues[0].setText(String.valueOf(todayCount));
                statValues[1].setText(String.valueOf(requested));
                statValues[2].setText(String.valueOf(upcoming));
                statValues[3].setText(String.valueOf(completed));
                statValues[4].setText(String.valueOf(fPatients.size()));
                statValues[5].setText(String.valueOf(emergency));
                statValues[6].setText(String.valueOf(activeConsults));
                statValues[7].setText(String.valueOf(fPlans.size()));

                if (fDoc != null
                        && fDoc.getFullName() != null
                        && !fDoc.getFullName().trim().isEmpty()) {

                    headingTitle.setText(
                        "Good day, "
                        + fDoc.getFullName().trim()
                    );

                    profileButton.setText(
                        initialsOf(
                            fDoc.getFullName().trim()
                        )
                    );
                }

                // -------------------------------------------------
                // UNREAD NOTIFICATION BADGE
                // -------------------------------------------------

                int unread = 0;

                for (DoctorNotification n : fNotifs) {
                    if (!n.isRead()) {
                        unread++;
                    }
                }

                notificationBadge.setText(String.valueOf(unread));

                // -------------------------------------------------
                // TODAY'S SCHEDULE
                // -------------------------------------------------

                scheduleContainer.getChildren().clear();

                List<Appointment> todays =
                        new ArrayList<>();

                for (Appointment a : fAppts) {
                    if (today.equals(a.getDate())) {
                        todays.add(a);
                    }
                }

                todays.sort((x, y) ->
                    (x.getTime() == null ? "" : x.getTime())
                        .compareTo(
                            y.getTime() == null ? "" : y.getTime())
                );

                if (todays.isEmpty()) {

                    Label none =
                            new Label("No appointments today.");

                    none.getStyleClass().add(
                            "patient-description"
                    );

                    scheduleContainer.getChildren().add(none);

                } else {

                    for (Appointment a : todays) {
                        scheduleContainer.getChildren()
                                .add(createAppointmentRow(a));
                    }
                }

                consultsContainer.getChildren().clear();

                List<Consultation> sortedConsults =
                        new ArrayList<>(fConsults);

                sortedConsults.sort((x, y) ->
                    (y.getDate() == null ? "" : y.getDate())
                        .compareTo(
                            x.getDate() == null ? "" : x.getDate())
                );

                if (sortedConsults.isEmpty()) {

                    Label none =
                            new Label("No consultations yet.");

                    none.getStyleClass().add(
                            "patient-description"
                    );

                    consultsContainer.getChildren().add(none);

                } else {

                    int c = 0;

                    for (Consultation co : sortedConsults) {

                        if (c >= 4) {
                            break;
                        }

                        String desc =
                                co.getDiagnosis() == null
                                        ? ""
                                        : co.getDiagnosis();

                        if (co.getMedicines() != null
                                && !co.getMedicines().isEmpty()) {

                            desc = desc + " • " + co.getMedicines();
                        }

                        consultsContainer.getChildren().add(
                            createRiskRow(
                                co.getPatientName() == null
                                        ? "Patient"
                                        : co.getPatientName(),
                                desc,
                                co.getStatus() == null
                                        ? "—"
                                        : co.getStatus(),
                                "Active".equals(co.getStatus())
                                        ? "active"
                                        : "completed"
                            )
                        );

                        c++;
                    }
                }

                activityContainer.getChildren().clear();

                List<Appointment> latest =
                        new ArrayList<>(fAppts);

                latest.sort((x, y) -> {
                    int d =
                        (y.getDate() == null ? "" : y.getDate())
                            .compareTo(
                                x.getDate() == null ? "" : x.getDate());
                    if (d != 0) {
                        return d;
                    }
                    return (y.getTime() == null ? "" : y.getTime())
                        .compareTo(
                            x.getTime() == null ? "" : x.getTime());
                });

                if (latest.isEmpty()) {

                    Label none =
                            new Label("No appointments yet.");

                    none.getStyleClass().add(
                            "patient-description"
                    );

                    activityContainer.getChildren().add(none);

                } else {

                    int r = 0;

                    for (Appointment a : latest) {

                        if (r >= 5) {
                            break;
                        }

                        String pName =
                                a.getPatientName() == null
                                        ? "Patient"
                                        : a.getPatientName();

                        activityContainer.getChildren().add(
                            createActivityRow(
                                initialsOf(pName),
                                pName,
                                a.getNotes() == null
                                        || a.getNotes().isEmpty()
                                        ? a.getType()
                                        : a.getNotes(),
                                a.getDate() == null
                                        ? "—"
                                        : a.getDate()
                            )
                        );

                        r++;
                    }
                }

                // -------------------------------------------------
                // -------------------------------------------------

                notificationsContainer.getChildren().clear();

                List<DoctorNotification> sortedNotifs =
                        new ArrayList<>(fNotifs);

                sortedNotifs.sort((x, y) ->
                    (y.getDate() == null ? "" : y.getDate())
                        .compareTo(
                            x.getDate() == null ? "" : x.getDate())
                );

                if (sortedNotifs.isEmpty()) {

                    Label none =
                            new Label("No notifications.");

                    none.getStyleClass().add(
                            "patient-description"
                    );

                    notificationsContainer.getChildren().add(none);

                } else {

                    int n = 0;

                    for (DoctorNotification no : sortedNotifs) {

                        if (n >= 5) {
                            break;
                        }

                        notificationsContainer.getChildren().add(
                            createNotification(
                                no.getTitle() == null
                                        ? "Notification"
                                        : no.getTitle(),
                                no.getMessage() == null
                                        ? ""
                                        : no.getMessage(),
                                !no.isRead()
                            )
                        );

                        n++;
                    }
                }

                for (int i = 0; i < 14; i++) {

                    String day = LocalDate.now()
                            .plusDays(i)
                            .format(
                                DateTimeFormatter
                                        .ofPattern("yyyy-MM-dd")
                            );

                    int count = 0;

                    for (Appointment a : fAppts) {
                        if (day.equals(a.getDate())) {
                            count++;
                        }
                    }

                    if (calendarCounts[i] != null) {
                        calendarCounts[i].setText(
                            count > 0
                                    ? String.valueOf(count)
                                    : "-"
                        );
                    }
                }
            });
        }).start();
    }

    private static String initialsOf(String name) {

        if (name == null || name.trim().isEmpty()) {
            return "?";
        }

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

        VBox sidebar =
                new VBox();

        sidebar.setPrefWidth(
                280
        );

        sidebar.setMinWidth(
                280
        );

        sidebar.setMaxWidth(
                280
        );

        sidebar.setPadding(
                new Insets(
                        0,
                        15,
                        15,
                        15
                )
        );

        sidebar.getStyleClass().add(
                "sidebar"
        );

        // -----------------------------------------------------
        // BRAND
        // -----------------------------------------------------

        HBox brandSection =
                new HBox(12);

        brandSection.setAlignment(
                Pos.CENTER_LEFT
        );

        brandSection.setPadding(
                new Insets(
                        18,
                        10,
                        18,
                        10
                )
        );

        Image logoImage =
                new Image(
                        getClass()
                                .getResourceAsStream(
                                        "/assets/images/HerHealthLogo.png"
                                )
                );

        ImageView logoImageView =
                new ImageView(
                        logoImage
                );

        logoImageView.setFitWidth(
                55
        );

        logoImageView.setFitHeight(
                55
        );

        logoImageView.setPreserveRatio(
                true
        );

        VBox brandText =
                new VBox(2);

        Label brandName =
                new Label(
                        "HerHealth"
                );

        brandName.getStyleClass().add(
                "logo-title"
        );

        Label tagline =
                new Label(
                        "Women for Wellness"
                );

        tagline.getStyleClass().add(
                "logo-subtitle"
        );

        brandText.getChildren().addAll(
                brandName,
                tagline
        );

        brandSection.getChildren().addAll(
                logoImageView,
                brandText
        );

        // -----------------------------------------------------
        // MENU
        // -----------------------------------------------------

        VBox menu =
                new VBox(5);

        menu.setPadding(
                new Insets(
                        10,
                        0,
                        0,
                        0
                )
        );

        menu.getChildren().addAll(

                createMenuButton(
                        "⌂",
                        "Dashboard",
                        dashboardAction,
                        true
                ),

                createMenuButton(
                        "♙",
                        "Patients",
                        patientsAction,
                        false
                ),

                createMenuButton(
                        "▣",
                        "Appointments",
                        appointmentsAction,
                        false
                ),

                createMenuButton(
                        "♧",
                        "Consultations",
                        consultationsAction,
                        false
                ),

                createMenuButton(
                        "♡",
                        "Diet Plans",
                        dietPlansAction,
                        false
                ),

                createMenuButton(
                        "✦",
                        "AI Summary",
                        aiSummaryAction,
                        false
                ),

                createMenuButton(
                        "♙",
                        "Profile",
                        profileAction,
                        false
                ),

                createMenuButton(
                        "♧",
                        "Notifications",
                        notificationsAction,
                        false
                )
        );

        // -----------------------------------------------------
        // SPACER
        // -----------------------------------------------------

        Region spacer =
                new Region();

        VBox.setVgrow(
                spacer,
                Priority.ALWAYS
        );

        sidebarInitials =
                new Label("DR");

        sidebarInitials.getStyleClass().add(
                "avatar"
        );

        sidebarInitials.setMinSize(
                40,
                40
        );

        sidebarInitials.setMaxSize(
                40,
                40
        );

        sidebarInitials.setAlignment(
                Pos.CENTER
        );

        sidebarName =
                new Label(
                        "Doctor"
                );

        sidebarName.getStyleClass().add(
                "doctor-name"
        );

        sidebarEmail =
                new Label(
                        ""
                );

        sidebarEmail.getStyleClass().add(
                "doctor-email"
        );

        // ✅ BOUND TO THE LOGGED-IN DOCTOR (Firestore)
        DoctorUserInfo.bind(
                sidebarInitials,
                sidebarName,
                sidebarEmail
        );

        DoctorUserInfo.refresh();

        VBox doctorInfo =
                new VBox(
                        3,
                        sidebarName,
                        sidebarEmail
                );

        HBox userRow =
                new HBox(
                        10,
                        sidebarInitials,
                        doctorInfo
                );

        userRow.setAlignment(
                Pos.CENTER_LEFT
        );

        Label logout =
                new Label(
                        "↪  Logout"
                );

        logout.getStyleClass().add(
                "logout-button"
        );

        VBox userCard =
                new VBox(
                        10,
                        userRow,
                        logout
                );

        userCard.setPadding(
                new Insets(12)
        );

        userCard.getStyleClass().add(
                "user-card"
        );

        sidebar.getChildren().addAll(
                brandSection,
                menu,
                spacer,
                userCard
        );

        return sidebar;
    }

    private Button createMenuButton(
            String icon,
            String text,
            Runnable action,
            boolean active
    ) {

        Button button =
                new Button(
                        icon + "    " + text
                );

        button.setMaxWidth(
                Double.MAX_VALUE
        );

        button.setPrefHeight(
                42
        );

        button.setAlignment(
                Pos.CENTER_LEFT
        );

        button.setPadding(
                new Insets(
                        10,
                        14,
                        10,
                        14
                )
        );

        button.setFocusTraversable(
                false
        );

        button.getStyleClass().add(
                active
                        ? "menu-button-active"
                        : "menu-button"
        );

        button.setOnAction(
                event -> {

                    if (action != null) {
                        action.run();
                    }
                }
        );

        return button;
    }
}
