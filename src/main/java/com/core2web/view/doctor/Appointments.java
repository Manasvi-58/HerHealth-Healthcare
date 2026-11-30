package com.core2web.view.doctor;
import com.calendarfx.model.Calendar;
import com.calendarfx.model.CalendarSource;
import com.calendarfx.model.Entry;
import com.calendarfx.view.MonthView;
import com.core2web.dao.doctordao.Doctordao;
import com.core2web.model.doctor.Appointment;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Appointments extends BorderPane {

    private final Stage stage;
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

    private final Doctordao dao = new Doctordao();

    private final String doctorEmail =
            com.core2web.controller.user.UserController. getLoggedInEmail();

    private CheckBox availabilityToggle;
    private Label availabilitySubtitle;
    private Label statusPill;

    private boolean showCalendar = false;

    private Button viewToggleButton;
    private VBox listView;
    private VBox calendarView;

    private String activeTab = "Today";

    private HBox tabBar;
    private ComboBox<String> sortBox;
    private VBox listRows;

    private final Map<String, HBox> tabNodes =
            new LinkedHashMap<>();

    private final Map<String, Label> tabCountLabels =
            new LinkedHashMap<>();

    // =========================================================
    // =========================================================

    private MonthView monthView;

    private Calendar apptCalendar;
    private CalendarSource calendarSource;

    private LocalDate selDate = LocalDate.now();

    private VBox dayPanelContent;

    private final List<Appt> appointments =
            new ArrayList<>();

    private static class Appt {

        final String docId;       // Firestore document ID
        final LocalDate date;
        final String patient;
        final String patientEmail;
        final String time;
        final String type;
        String status;            // Requested / Accepted / Rejected / Completed / Cancelled
        final boolean emergency;
        final String notes;

        Appt(
                String docId,
                LocalDate date,
                String patient,
                String patientEmail,
                String time,
                String type,
                String status,
                boolean emergency,
                String notes
        ) {

            this.docId = docId;
            this.date = date;
            this.patient = patient;
            this.patientEmail = patientEmail;
            this.time = time;
            this.type = type;
            this.status = status;
            this.emergency = emergency;
            this.notes = notes;
        }
    }

    public Appointments(
            Stage stage,
            Runnable dashboardAction,
            Runnable patientsAction,
            Runnable appointmentsAction,
            Runnable consultationsAction,
            Runnable dietPlansAction,
            Runnable aiSummaryAction,
            Runnable profileAction,
            Runnable notificationsAction
    ) {

        this.stage = stage;
        this.dashboardAction = dashboardAction;
        this.patientsAction = patientsAction;
        this.appointmentsAction = appointmentsAction;
        this.consultationsAction = consultationsAction;
        this.dietPlansAction = dietPlansAction;
        this.aiSummaryAction = aiSummaryAction;
        this.profileAction = profileAction;
        this.notificationsAction = notificationsAction;

        buildUI();
    }

    public Appointments(Stage stage) {

        this(stage, null, null, null, null,
             null, null, null, null);
    }

    private void buildUI() {

        setStyle("-fx-background-color: #f8dbe3;");

        java.net.URL stylesheet =
                getClass().getResource("/css/doctor.css");

        if (stylesheet != null) {
            getStylesheets().add(stylesheet.toExternalForm());
        }

        setLeft(createSidebar());

        BorderPane contentArea = new BorderPane();

        contentArea.setTop(createHeader());
        contentArea.setCenter(createMainContent());

        setCenter(contentArea);

        // calendar shell + live data load
        setupCalendar();
        updateViewVisibility();
        loadAppointmentsFromFirebase();
    }

    // =========================================================
    // =========================================================

    private HBox createHeader() {

        HBox header = new HBox();

        header.setPrefHeight(65);
        header.setMinHeight(65);
        header.setMaxHeight(65);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(12);
        header.setPadding(new Insets(0, 25, 0, 25));

        header.getStyleClass().add("top-bar");

        Region sidebarOffset = new Region();
        sidebarOffset.setPrefWidth(24);
        sidebarOffset.setMinWidth(24);
        sidebarOffset.setMaxWidth(24);

        Button menuButton = new Button("☰");
        menuButton.getStyleClass().add("top-icon");
        menuButton.setFocusTraversable(false);

        menuButton.setOnAction(event -> {

            Node sidebar = getLeft();

            if (sidebar != null) {

                boolean visible = !sidebar.isVisible();

                sidebar.setVisible(visible);
                sidebar.setManaged(visible);

                sidebarOffset.setPrefWidth(visible ? 24 : 0);
                sidebarOffset.setMinWidth(visible ? 24 : 0);
                sidebarOffset.setMaxWidth(visible ? 24 : 0);
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        statusPill = new Label("\u25CF  Available");
        statusPill.getStyleClass().add("status-pill-available");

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

        Button profileButton = new Button("DR");
        profileButton.getStyleClass().add("top-profile");
        profileButton.setFocusTraversable(false);

        profileButton.setOnAction(event -> {
            if (profileAction != null) {
                profileAction.run();
            }
        });

        header.getChildren().addAll(
                sidebarOffset,
                menuButton,
                spacer,
                statusPill,
                notificationStack,
                profileButton
        );

        return header;
    }

    private ScrollPane createMainContent() {

        VBox content = new VBox(20);

        content.setPadding(new Insets(25, 30, 30, 30));
        content.setStyle("-fx-background-color: #f8dbe3;");

        content.getChildren().add(createPageHeading());
        content.getChildren().add(createAvailabilityBanner());

        listView = new VBox(15);
        listView.getChildren().add(createTabsBar());
        listView.getChildren().add(createSortRow());
        listView.getChildren().add(createListCard());

        content.getChildren().add(listView);

        calendarView = new VBox(15);

        VBox calendarCard = createCalendarCard();
        VBox dayPanel = createDayPanel();

        HBox.setHgrow(calendarCard, Priority.ALWAYS);

        HBox mainRow = new HBox(15, calendarCard, dayPanel);

        calendarView.getChildren().add(mainRow);

        content.getChildren().add(calendarView);

        ScrollPane scroll = new ScrollPane(content);

        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: #f8dbe3;");

        return scroll;
    }

    private HBox createPageHeading() {

        HBox heading = new HBox();
        heading.setAlignment(Pos.CENTER_LEFT);

        VBox headingText = new VBox(5);

        Label title = new Label("Appointments");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Requests, upcoming visits and consultation history");
        subtitle.getStyleClass().add("page-subtitle");

        headingText.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        viewToggleButton = new Button("▣  Calendar view");
        viewToggleButton.getStyleClass().add("secondary-button");

        viewToggleButton.setOnAction(event -> {
            showCalendar = !showCalendar;
            updateViewVisibility();
        });

        heading.getChildren().addAll(headingText, spacer, viewToggleButton);

        return heading;
    }

    private void updateViewVisibility() {

        listView.setVisible(!showCalendar);
        listView.setManaged(!showCalendar);

        calendarView.setVisible(showCalendar);
        calendarView.setManaged(showCalendar);

        viewToggleButton.setText(
                showCalendar ? "▤  List view" : "▣  Calendar view");
    }

    private VBox createAvailabilityBanner() {

        VBox banner = new VBox(0);
        banner.setPadding(new Insets(18));
        banner.getStyleClass().add("content-card");

        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);

        availabilityToggle = new CheckBox();
        availabilityToggle.setFocusTraversable(false);
        availabilityToggle.setSelected(true);
        availabilityToggle.getStyleClass().add("availability-switch");

        VBox text = new VBox(3);

        Label title = new Label("Available for consultations");
        title.getStyleClass().add("patient-name");

        availabilitySubtitle =
                new Label("Patients can book with you as usual.");
        availabilitySubtitle.getStyleClass().add("patient-description");

        text.getChildren().addAll(title, availabilitySubtitle);

        availabilityToggle.setOnAction(event -> {

            boolean on = availabilityToggle.isSelected();

            availabilitySubtitle.setText(
                    on ? "Patients can book with you as usual."
                       : "You are currently unavailable — new booking requests are paused.");

            statusPill.setText(
                    "\u25CF  " + (on ? "Available" : "Unavailable"));

            statusPill.getStyleClass().removeAll(
                    "status-pill-available",
                    "status-pill-offline");

            statusPill.getStyleClass().add(
                    on ? "status-pill-available" : "status-pill-offline");
        });

        row.getChildren().addAll(availabilityToggle, text);
        banner.getChildren().add(row);

        return banner;
    }

    private ScrollPane createTabsBar() {

        tabBar = new HBox(6);
        tabBar.setAlignment(Pos.CENTER_LEFT);

        String[] tabs = {
                "Today", "Upcoming", "Requests", "Accepted",
                "Rejected", "Completed", "Cancelled", "Past",
                "Emergency"
        };

        for (String tab : tabs) {

            HBox tabNode = createTab(tab);

            tabNodes.put(tab, tabNode);

            tabCountLabels.put(
                    tab,
                    (Label) tabNode.getChildren().get(1)
            );

            tabNode.setOnMouseClicked(event -> {
                activeTab = tab;
                restyleTabs(tab);
                renderList();
            });

            tabBar.getChildren().add(tabNode);
        }

        restyleTabs(activeTab);

        ScrollPane scroll = new ScrollPane(tabBar);

        scroll.setFitToHeight(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPrefHeight(44);
        scroll.setMinHeight(44);
        scroll.setMaxHeight(44);
        scroll.setPadding(new Insets(0));
        scroll.getStyleClass().add("tabs-scroll");

        return scroll;
    }

    private HBox createTab(String tab) {

        HBox tabNode = new HBox(6);
        tabNode.setAlignment(Pos.CENTER_LEFT);

        Label label = new Label(tab);
        label.getStyleClass().add("appt-tab-label");

        Label count = new Label("0");
        count.getStyleClass().add("appt-tab-count");

        tabNode.getChildren().addAll(label, count);

        return tabNode;
    }

    private void restyleTabs(String active) {

        for (Map.Entry<String, HBox> entry : tabNodes.entrySet()) {

            HBox tabNode = entry.getValue();

            tabNode.getStyleClass().removeAll(
                    "appt-tab",
                    "appt-tab-active"
            );

            tabNode.getStyleClass().add(
                    entry.getKey().equals(active)
                            ? "appt-tab-active"
                            : "appt-tab"
            );
        }
    }

    private void refreshTabs() {

        for (Map.Entry<String, Label> entry : tabCountLabels.entrySet()) {

            int count = 0;

            for (Appt appt : appointments) {
                if (matchesTab(appt, entry.getKey())) {
                    count++;
                }
            }

            entry.getValue().setText(String.valueOf(count));
        }
    }

    private HBox createSortRow() {

        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label sortLabel = new Label("Sort by");
        sortLabel.getStyleClass().add("patient-description");

        sortBox = new ComboBox<>();

        sortBox.getItems().addAll(
                "Patient priority",
                "Date",
                "Time",
                "Patient name"
        );

        sortBox.setValue("Patient priority");
        sortBox.setPrefWidth(170);
        sortBox.getStyleClass().add("filter-combo");

        sortBox.valueProperty()
                .addListener((obs, oldV, newV) -> renderList());

        row.getChildren().addAll(spacer, sortLabel, sortBox);

        return row;
    }

    private VBox createListCard() {

        VBox card = new VBox(0);
        card.setPadding(new Insets(10));
        card.getStyleClass().add("content-card");

        listRows = new VBox(0);
        listRows.setPadding(new Insets(10));

        card.getChildren().add(listRows);

        return card;
    }

    private void renderList() {

        listRows.getChildren().clear();

        List<Appt> filtered = new ArrayList<>();

        for (Appt appt : appointments) {
            if (matchesTab(appt, activeTab)) {
                filtered.add(appt);
            }
        }

        sortAppointments(filtered);

        if (filtered.isEmpty()) {

            listRows.getChildren().add(createEmptyState());
            return;
        }

        for (Appt appt : filtered) {
            listRows.getChildren().add(createListRow(appt));
        }
    }

    private boolean matchesTab(Appt appt, String tab) {

        LocalDate today = LocalDate.now();

        switch (tab) {

            case "Today":
                return appt.date.isEqual(today);

            case "Upcoming":
                return appt.date.isAfter(today)
                        && !appt.status.equals("Cancelled")
                        && !appt.status.equals("Rejected");

            case "Requests":
                return appt.status.equals("Requested");

            case "Accepted":
                return appt.status.equals("Accepted");

            case "Rejected":
                return appt.status.equals("Rejected");

            case "Completed":
                return appt.status.equals("Completed");

            case "Cancelled":
                return appt.status.equals("Cancelled");

            case "Past":
                return appt.date.isBefore(today);

            case "Emergency":
                return appt.emergency;

            default:
                return false;
        }
    }

    private void sortAppointments(List<Appt> list) {

        String sort = sortBox.getValue();

        if (sort == null) {
            sort = "Patient priority";
        }

        if (sort.equals("Patient priority")) {

            list.sort((a, b) -> {

                if (a.emergency != b.emergency) {
                    return a.emergency ? -1 : 1;
                }

                return a.date.compareTo(b.date);
            });

        } else if (sort.equals("Date")) {

            list.sort((a, b) -> a.date.compareTo(b.date));

        } else if (sort.equals("Time")) {

            list.sort((a, b) ->
                    parseTime(a.time).compareTo(parseTime(b.time)));

        } else if (sort.equals("Patient name")) {

            list.sort((a, b) ->
                    a.patient.compareToIgnoreCase(b.patient));
        }
    }

    private HBox createListRow(Appt appt) {

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("day-appt-row");

        Label avatar = new Label(getInitials(appt.patient));
        avatar.getStyleClass().add("small-avatar");

        VBox info = new VBox(2);

        Label name = new Label(appt.patient);
        name.getStyleClass().add("patient-name");

        Label meta = new Label(
                dateLabel(appt.date)
                + "  •  "
                + displayTime(appt.time)
                + "  •  "
                + appt.type
        );

        meta.getStyleClass().add("patient-description");

        info.getChildren().addAll(name, meta);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // -----------------------------------------------------
        // -----------------------------------------------------

        HBox badges = new HBox(8);
        badges.setAlignment(Pos.CENTER_LEFT);

        if (appt.emergency) {

            Label emergencyBadge = new Label("Emergency");
            emergencyBadge.getStyleClass().add("emergency-badge");
            badges.getChildren().add(emergencyBadge);
        }

        Label statusBadge = new Label(appt.status);
        statusBadge.getStyleClass().add(badgeClassFor(appt.status));

        badges.getChildren().add(statusBadge);

        if (appt.status.equals("Requested")) {

            Button acceptBtn = new Button("Accept");
            acceptBtn.getStyleClass().add("small-button");
            acceptBtn.setFocusTraversable(false);
            acceptBtn.setOnAction(
                    event -> updateStatus(appt, "Accepted"));

            Button rejectBtn = new Button("Reject");
            rejectBtn.getStyleClass().add("cancel-button");
            rejectBtn.setFocusTraversable(false);
            rejectBtn.setOnAction(
                    event -> updateStatus(appt, "Rejected"));

            badges.getChildren().add(acceptBtn);
            badges.getChildren().add(rejectBtn);
        }

        row.getChildren().addAll(avatar, info, spacer, badges);

        row.setOnMouseClicked(
                event -> showAppointmentDetails(appt));

        return row;
    }

    private String badgeClassFor(String status) {

        if (status.equals("Accepted")
                || status.equals("Completed")) {

            return "accepted-badge";
        }

        if (status.equals("Requested")) {

            return "pending-badge";
        }

        return "rejected-badge";
    }

    private void updateStatus(Appt appt, String newStatus) {

        if (appt.docId == null) {
            return;
        }

        new Thread(() -> {

            boolean ok =
                    dao.updateAppointmentStatus(
                            appt.docId,
                            newStatus
                    );

            final boolean fOk = ok;

            javafx.application.Platform.runLater(() -> {

                if (fOk) {

                    appt.status = newStatus;

                    addCalendarEntries();
                    refreshTabs();
                    renderList();
                    rebuildDayPanel();

                    System.out.println(
                        "Appointment " + appt.docId
                        + " -> " + newStatus
                    );

                } else {

                    Alert alert =
                            new Alert(Alert.AlertType.ERROR);

                    alert.setTitle("Update failed");
                    alert.setHeaderText(null);
                    alert.setContentText(
                        "Could not update this appointment. "
                        + "Please try again."
                    );

                    alert.showAndWait();
                }
            });
        }).start();
    }

    private String dateLabel(LocalDate date) {

        return date.getDayOfMonth() + " "
                + date.getMonth()
                        .getDisplayName(
                                TextStyle.SHORT,
                                Locale.ENGLISH
                        );
    }

    private String displayTime(String time) {

        try {
            return parseTime(time)
                    .format(DateTimeFormatter.ofPattern("h:mm a"));
        } catch (Exception e) {
            return time;
        }
    }

    private LocalTime parseTime(String time) {

        String t = time.trim();

        if (t.toUpperCase().contains("AM")
                || t.toUpperCase().contains("PM")) {

            String[] parts = t.split(" ");
            String[] hm = parts[0].split(":");

            int hour = Integer.parseInt(hm[0]);
            int minute = Integer.parseInt(hm[1]);

            if (parts[1].equalsIgnoreCase("PM") && hour != 12) {
                hour += 12;
            }

            if (parts[1].equalsIgnoreCase("AM") && hour == 12) {
                hour = 0;
            }

            return LocalTime.of(hour, minute);
        }

        String[] hm = t.split(":");

        return LocalTime.of(
                Integer.parseInt(hm[0]),
                Integer.parseInt(hm[1])
        );
    }

    private VBox createEmptyState() {

        VBox empty = new VBox(6);
        empty.getStyleClass().add("empty-state");
        empty.setAlignment(Pos.CENTER);

        Label title = new Label("No appointments here");
        title.getStyleClass().add("empty-state-title");

        Label sub = new Label("Try another tab.");
        sub.getStyleClass().add("empty-state-sub");

        empty.getChildren().addAll(title, sub);

        return empty;
    }

    private void showAppointmentDetails(Appt appt) {

        StringBuilder text = new StringBuilder();

        text.append("Date: ")
            .append(dateLabel(appt.date))
            .append(" ")
            .append(appt.date.getYear())
            .append("\nTime: ")
            .append(displayTime(appt.time))
            .append("\nType: ")
            .append(appt.type)
            .append("\nStatus: ")
            .append(appt.status)
            .append("\nPriority: ")
            .append(appt.emergency ? "Emergency" : "Normal");

        if (appt.patientEmail != null
                && !appt.patientEmail.isEmpty()) {

            text.append("\nEmail: ").append(appt.patientEmail);
        }

        if (appt.notes != null && !appt.notes.isEmpty()) {

            text.append("\nNotes: ").append(appt.notes);
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Appointment Details");
        alert.setHeaderText(appt.patient);
        alert.setContentText(text.toString());

        alert.showAndWait();
    }

    private VBox createCalendarCard() {

        VBox card = new VBox(0);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("content-card");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);

        // Comes with its own month title, prev/next arrows,
        // weekday header and per-day entry bars.
        // calendar.css is auto-loaded by the control.
        monthView = new MonthView();
        monthView.setMinHeight(430);

        card.getChildren().add(monthView);

        return card;
    }

    private void setupCalendar() {

        apptCalendar = new Calendar("Appointments");

        calendarSource = new CalendarSource("Doctor");

        calendarSource.getCalendars().add(apptCalendar);

        addCalendarEntries();

        monthView.getCalendarSources().setAll(calendarSource);

        monthView.setToday(LocalDate.now());
        monthView.setDate(LocalDate.now());

        // -----------------------------------------------------
        // SELECTION -> PICK A DAY PANEL
        // -----------------------------------------------------

        monthView.getSelectedDates()
                .addListener(
                        (javafx.collections.SetChangeListener<LocalDate>)
                                observable -> {

                            if (monthView.getSelectedDates().isEmpty()) {
                                return;
                            }

                            selDate =
                                    monthView
                                            .getSelectedDates()
                                            .iterator()
                                            .next();

                            rebuildDayPanel();
                        }
                );
    }

    private void addCalendarEntries() {

        if (apptCalendar == null) {
            return;
        }

        apptCalendar.clear();

        for (Appt appt : appointments) {

            Entry<?> entry =
                    new Entry<>(
                            appt.patient
                            + "  •  "
                            + appt.type
                    );

            LocalTime start = parseTime(appt.time);

            entry.setInterval(
                    appt.date,
                    start,
                    appt.date,
                    start.plusMinutes(30)
            );

            apptCalendar.addEntry(entry);
        }
    }

    private VBox createDayPanel() {

        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("content-card");
        card.setPrefWidth(360);
        card.setMinWidth(320);
        card.setMaxWidth(360);

        Label title = new Label("Pick a day");
        title.getStyleClass().add("card-title");

        dayPanelContent = new VBox(0);

        card.getChildren().addAll(title, dayPanelContent);

        return card;
    }

    private void rebuildDayPanel() {

        dayPanelContent.getChildren().clear();

        List<Appt> forDay = new ArrayList<>();

        for (Appt appt : appointments) {
            if (appt.date.equals(selDate)) {
                forDay.add(appt);
            }
        }

        forDay.sort((a, b) ->
                parseTime(a.time).compareTo(parseTime(b.time)));

        if (forDay.isEmpty()) {

            Label none = new Label("No appointments on this day.");
            none.getStyleClass().add("patient-description");

            dayPanelContent.getChildren().add(none);
            return;
        }

        for (Appt appt : forDay) {

            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("day-appt-row");

            Label avatar = new Label(getInitials(appt.patient));
            avatar.getStyleClass().add("small-avatar");

            VBox info = new VBox(2);

            Label name = new Label(appt.patient);
            name.getStyleClass().add("patient-name");

            Label meta = new Label(
                    displayTime(appt.time) + "  •  " + appt.type);
            meta.getStyleClass().add("patient-description");

            info.getChildren().addAll(name, meta);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label badge = new Label(appt.status);
            badge.getStyleClass().add(badgeClassFor(appt.status));

            HBox badges = new HBox(8, badge);

            if (appt.status.equals("Requested")) {

                Button acceptBtn = new Button("Accept");
                acceptBtn.getStyleClass().add("small-button");
                acceptBtn.setFocusTraversable(false);
                acceptBtn.setOnAction(
                        event -> updateStatus(appt, "Accepted"));

                Button rejectBtn = new Button("Reject");
                rejectBtn.getStyleClass().add("cancel-button");
                rejectBtn.setFocusTraversable(false);
                rejectBtn.setOnAction(
                        event -> updateStatus(appt, "Rejected"));

                badges.getChildren().addAll(acceptBtn, rejectBtn);
            }

            row.getChildren().addAll(avatar, info, spacer, badges);

            dayPanelContent.getChildren().add(row);
        }
    }

    private void loadAppointmentsFromFirebase() {

        new Thread(() -> {

            List<Appointment> docs =
                    dao.getAppointmentsByDoctor(doctorEmail);

            final List<Appointment> fDocs = docs;

            javafx.application.Platform.runLater(() -> {

                appointments.clear();

                DateTimeFormatter fmt =
                        DateTimeFormatter.ofPattern("yyyy-MM-dd");

                for (Appointment d : fDocs) {

                    if (d.getDate() == null) {
                        continue;
                    }

                    LocalDate date;

                    try {
                        date = LocalDate.parse(d.getDate(), fmt);
                    } catch (Exception e) {
                        continue;
                    }

                    appointments.add(new Appt(
                        d.getId(),
                        date,
                        d.getPatientName() == null
                                ? "Patient"
                                : d.getPatientName(),
                        d.getPatientEmail(),
                        d.getTime() == null
                                ? "09:00"
                                : d.getTime(),
                        d.getType() == null
                                ? "Consultation"
                                : d.getType(),
                        d.getStatus() == null
                                ? "Requested"
                                : d.getStatus(),
                        d.isEmergency(),
                        d.getNotes()
                    ));
                }

                addCalendarEntries();
                refreshTabs();
                renderList();
                rebuildDayPanel();

                System.out.println(
                    "Loaded " + appointments.size()
                    + " appointments for " + doctorEmail
                );
            });
        }).start();
    }

    private String getInitials(String name) {

        String[] parts = name.trim().split("\\s+");

        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }

        return (
                parts[0].substring(0, 1)
                + parts[parts.length - 1].substring(0, 1)
        ).toUpperCase();
    }

    private VBox createSidebar() {

        VBox sidebar = new VBox();
        sidebar.setPrefWidth(280);
        sidebar.setMinWidth(280);
        sidebar.setMaxWidth(280);
        sidebar.setPadding(new Insets(0, 15, 15, 15));
        sidebar.getStyleClass().add("sidebar");

        // -----------------------------------------------------
        // BRAND
        // -----------------------------------------------------

        HBox brandSection = new HBox(12);
        brandSection.setAlignment(Pos.CENTER_LEFT);
        brandSection.setPadding(new Insets(18, 10, 18, 10));

        Image logoImage =
                new Image(
                        getClass().getResourceAsStream(
                                "/assets/images/HerHealthLogo.png"
                        )
                );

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
        brandSection.getStyleClass().add("brand-section");

        // -----------------------------------------------------
        // MENU
        // -----------------------------------------------------

        VBox menu = new VBox(5);
        menu.setPadding(new Insets(12, 0, 0, 0));

        menu.getChildren().addAll(

                createMenuButton("⌂", "Dashboard", dashboardAction, false),
                createMenuButton("♙", "Patients", patientsAction, false),
                createMenuButton("▣", "Appointments", appointmentsAction, true),
                createMenuButton("♧", "Consultations", consultationsAction, false),
                createMenuButton("♡", "Diet Plans", dietPlansAction, false),
                createMenuButton("✦", "AI Summary", aiSummaryAction, false),
                createMenuButton("♙", "Profile", profileAction, false),
                createMenuButton("♧", "Notifications", notificationsAction, false)
        );

        // -----------------------------------------------------
        // SPACER
        // -----------------------------------------------------

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label initials = new Label("DR");
        initials.setMinSize(40, 40);
        initials.setMaxSize(40, 40);
        initials.setAlignment(Pos.CENTER);
        initials.getStyleClass().add("avatar");

        Label doctorName = new Label("Doctor");
        doctorName.getStyleClass().add("doctor-name");

        Label email = new Label("");
        email.getStyleClass().add("doctor-email");

        // ✅ BOUND TO THE LOGGED-IN DOCTOR (Firestore)
        DoctorUserInfo.bind(initials, doctorName, email);
        DoctorUserInfo.refresh();

        VBox userInfo = new VBox(3, doctorName, email);

        HBox userRow = new HBox(10, initials, userInfo);
        userRow.setAlignment(Pos.CENTER_LEFT);

        Label logout = new Label("↪  Logout");
        logout.getStyleClass().add("logout-button");

        VBox userCard = new VBox(10, userRow, logout);
        userCard.setPadding(new Insets(12));
        userCard.getStyleClass().add("user-card");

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

        Button button = new Button(icon + "    " + text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(42);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(10, 14, 10, 14));
        button.setFocusTraversable(false);

        button.getStyleClass().add(
                active ? "menu-button-active" : "menu-button"
        );

        button.setOnAction(event -> {
            if (action != null) {
                action.run();
            }
        });

        return button;
    }
}
