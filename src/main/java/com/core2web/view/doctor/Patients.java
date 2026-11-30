

//             Runnable dashboardAction,
//             Runnable patientsAction,
//             Runnable appointmentsAction,
//             Runnable consultationsAction,
//             Runnable dietPlansAction,
//             Runnable aiSummaryAction,
//             Runnable profileAction,
//             Runnable notificationsAction

//                         "/css/doctor.css"

//                     "Could not find /css/doctor.css"

//         root.getStylesheets().add(
//                 stylesheet.toExternalForm()

//         root.getStyleClass().add(
//                 "page-background"

//         root.setLeft(
//                 sidebar

//         topBar.setAlignment(
//                 Pos.CENTER_LEFT

//         topBar.getStyleClass().add(
//                 "top-bar"

//         sidebarOffset.setPrefWidth(
//                 24

//         sidebarOffset.setMinWidth(
//                 24

//         sidebarOffset.setMaxWidth(
//                 24

//         menuButton.getStyleClass().add(
//                 "top-icon"

//         menuButton.setFocusTraversable(
//                 false

//         menuButton.setOnAction(

//                     sidebar.setVisible(
//                             visible

//                     sidebar.setManaged(
//                             visible

//         notificationButton.getStyleClass().add(
//                 "top-icon"

//         notificationButton.setFocusTraversable(
//                 false

//         notificationButton.setOnAction(

//         notificationBadge.getStyleClass().add(
//                 "notification-badge"

//         notificationBadge.setTranslateX(
//                 -6

//         notificationBadge.setTranslateY(
//                 4

//         profileButton.getStyleClass().add(
//                 "top-profile"

//         profileButton.setFocusTraversable(
//                 false

//         profileButton.setOnAction(

//         root.setTop(
//                 topBar

//         content.getStyleClass().add(
//                 "doctor-content"

//                         "Patients"

//         title.getStyleClass().add(
//                 "page-title"

//                         "Loading patients from Firestore..."

//         subtitleLabel.getStyleClass().add(
//                 "page-subtitle"

//         filterBar.setAlignment(
//                 Pos.CENTER_LEFT

//         filterBar.setPadding(

//         filterBar.getStyleClass().add(
//                 "filter-bar"

//         searchField.setPromptText(
//                 "Search by name, email or phone"

//         searchField.setPrefHeight(
//                 42

//         searchField.setPrefWidth(
//                 500

//         searchField.getStyleClass().add(
//                 "search-field"

//         filterBar.getChildren().addAll(
//                 searchField

//         patientTable.setItems(
//                 patientList

//         patientTable.setPrefHeight(
//                 550

//         patientTable.setFixedCellSize(
//                 72

//         patientTable.setColumnResizePolicy(
//                 TableView.CONSTRAINED_RESIZE_POLICY

//         patientTable.getStyleClass().add(
//                 "patient-table"

//         TableColumn<PatientData, String>
//                         "Patient"

//         patientColumn.setPrefWidth(
//                 320

//         patientColumn.setCellFactory(
//                 column ->

//                                             null

//                                             null

//                                     box.setAlignment(
//                                             Pos.CENTER_LEFT

//                                                     patient.getInitials()

//                                     avatar.getStyleClass().add(
//                                             "table-avatar"

//                                                     patient.getName()

//                                     name.getStyleClass().add(
//                                             "table-patient-name"

//                                                     patient.getEmail()

//                                     information.getStyleClass().add(
//                                             "table-patient-details"

//                                             box

//                                             null

//         TableColumn<PatientData, String>
//                         "Last Visit"

//         visitColumn.setPrefWidth(
//                 180

//         TableColumn<PatientData, String>
//                         "Health Score"

//         healthScoreColumn.setPrefWidth(
//                 120

//         TableColumn<PatientData, String>
//                         "Risk"

//         riskColumn.setPrefWidth(
//                 100

//         TableColumn<PatientData, String>
//                         "Condition"

//         conditionColumn.setPrefWidth(
//                 160

//         TableColumn<PatientData, String>
//                         "Phone"

//         phoneColumn.setPrefWidth(
//                 200

//         TableColumn<PatientData, String>
//                         "Appointments"

//         countColumn.setPrefWidth(
//                 140

//         TableColumn<PatientData, Void>
//                         "Actions"

//         actionColumn.setPrefWidth(
//                 90

//         actionColumn.setCellFactory(
//                 column ->

//                                             "View"

//                                 viewButton.getStyleClass().add(
//                                         "view-button"

//                                 viewButton.setOnAction(

//                                                     patient

//                                             null

//                                             viewButton

//                     "No patients registered yet. "

//         emptyLabel.getStyleClass().add(
//                 "page-subtitle"

//         emptyLabel.setVisible(
//                 false

//         emptyLabel.setManaged(
//                 false

//                 searchField

//             PatientData patient

//         text.append("Email: ")

//             text.append("\n\nAppointments (")

//                 text.append("\n  ")

//                         Alert.AlertType.INFORMATION

//         alert.setTitle(
//                 "Patient Details"

//         alert.setHeaderText(
//                 patient.getName()

//         alert.setContentText(
//                 text.toString()

//                                 && a.getPatientEmail()

//                                     && (maxDate == null
//                                             || a.getDate()

//                 subtitleLabel.setText(
//                         patientList.size()

//                         + parts[0].charAt(0)
//                         + parts[1].charAt(0))

//                     String.valueOf(appointments.size())

//         sidebar.setPrefWidth(
//                 280

//         sidebar.setMinWidth(
//                 280

//         sidebar.setMaxWidth(
//                 280

//         sidebar.getStyleClass().add(
//                 "sidebar"

//         brandSection.setAlignment(
//                 Pos.CENTER_LEFT

//                         logoImage

//         logoImageView.setFitWidth(
//                 55

//         logoImageView.setFitHeight(
//                 55

//         logoImageView.setPreserveRatio(
//                 true

//                         "HerHealth"

//         brandName.getStyleClass().add(
//                 "logo-title"

//                         "Women for Wellness"

//         tagline.getStyleClass().add(
//                 "logo-subtitle"

//         menu.getChildren().addAll(

//         initials.getStyleClass().add(
//                 "avatar"

//         initials.setAlignment(
//                 Pos.CENTER

//         doctorName.getStyleClass().add(
//                 "doctor-name"

//         email.getStyleClass().add(
//                 "doctor-email"

//         userRow.setAlignment(
//                 Pos.CENTER_LEFT

//                         "↪  Logout"

//         logout.getStyleClass().add(
//                 "logout-button"

//         userCard.getStyleClass().add(
//                 "user-card"

//         button.setMaxWidth(
//                 Double.MAX_VALUE

//         button.setPrefHeight(
//                 42

//         button.setAlignment(
//                 Pos.CENTER_LEFT

//         button.setFocusTraversable(
//                 false

//         button.setOnAction(

package com.core2web.view.doctor;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import com.core2web.dao.doctordao.DoctorDataDao;
import com.core2web.model.doctor.Appointment;
import com.core2web.model.doctor.PatientInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Patients {

    private final Runnable dashboardAction;
    private final Runnable patientsAction;
    private final Runnable appointmentsAction;
    private final Runnable consultationsAction;
    private final Runnable dietPlansAction;
    private final Runnable aiSummaryAction;
    private final Runnable profileAction;
    private final Runnable notificationsAction;

    private TextField searchField;

    private TableView<PatientData> patientTable;

    private Label subtitleLabel;

    private Label emptyLabel;

    private final DoctorDataDao dao = new DoctorDataDao();

    private final String doctorEmail =
            new com.core2web.controller.user.UserController().getLoggedInEmail();

    private final ObservableList<PatientData> patientList =
            FXCollections.observableArrayList();

    public Patients(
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

        BorderPane root =
                new BorderPane();

        java.net.URL stylesheet =
                getClass().getResource(
                        "/css/doctor.css"
                );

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

        VBox sidebar =
                createSidebar();

        root.setLeft(
                sidebar
        );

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

                    sidebarOffset.setPrefWidth(visible ? 24 : 0);
                    sidebarOffset.setMinWidth(visible ? 24 : 0);
                    sidebarOffset.setMaxWidth(visible ? 24 : 0);
                }
        );

        Region topSpacer =
                new Region();

        HBox.setHgrow(
                topSpacer,
                Priority.ALWAYS
        );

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

        Label notificationBadge =
                new Label("4");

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

        Button profileButton =
                new Button("SF");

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
                topSpacer,
                notificationStack,
                profileButton
        );

        root.setTop(
                topBar
        );

        VBox content =
                new VBox(18);

        content.setPadding(
                new Insets(
                        25,
                        30,
                        30,
                        30
                )
        );

        content.getStyleClass().add(
                "doctor-content"
        );

        Label title =
                new Label(
                        "Patients"
                );

        title.getStyleClass().add(
                "page-title"
        );

        subtitleLabel =
                new Label(
                        "Loading patients from Firestore..."
                );

        subtitleLabel.getStyleClass().add(
                "page-subtitle"
        );

        VBox heading =
                new VBox(5);

        heading.getChildren().addAll(
                title,
                subtitleLabel
        );

        HBox filterBar =
                new HBox(10);

        filterBar.setAlignment(
                Pos.CENTER_LEFT
        );

        filterBar.setPadding(
                new Insets(12)
        );

        filterBar.getStyleClass().add(
                "filter-bar"
        );

        searchField =
                new TextField();

        searchField.setPromptText(
                "Search by name, email or phone"
        );

        searchField.setPrefHeight(
                42
        );

        searchField.setPrefWidth(
                500
        );

        searchField.getStyleClass().add(
                "search-field"
        );

        HBox.setHgrow(
                searchField,
                Priority.ALWAYS
        );

        filterBar.getChildren().addAll(
                searchField
        );

        patientTable =
                new TableView<>();

        patientTable.setItems(
                patientList
        );

        patientTable.setPrefHeight(
                550
        );

        // Taller rows so the two-line patient content
        // (name + age/city) is never clipped
        patientTable.setFixedCellSize(
                72
        );

        patientTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        patientTable.getStyleClass().add(
                "patient-table"
        );

        TableColumn<PatientData, String>
                patientColumn =
                new TableColumn<>(
                        "Patient"
                );

        patientColumn.setPrefWidth(
                320
        );

        patientColumn.setCellValueFactory(
                data ->
                        data.getValue()
                                .nameProperty()
        );

        patientColumn.setCellFactory(
                column ->
                        new TableCell<PatientData, String>() {

                            @Override
                            protected void updateItem(
                                    String item,
                                    boolean empty
                            ) {

                                super.updateItem(
                                        item,
                                        empty
                                );

                                if (empty) {

                                    setGraphic(
                                            null
                                    );

                                    setText(
                                            null
                                    );

                                } else {

                                    PatientData patient =
                                            getTableView()
                                                    .getItems()
                                                    .get(
                                                            getIndex()
                                                    );

                                    HBox box =
                                            new HBox(10);

                                    box.setAlignment(
                                            Pos.CENTER_LEFT
                                    );

                                    Label avatar =
                                            new Label(
                                                    patient.getInitials()
                                            );

                                    avatar.getStyleClass().add(
                                            "table-avatar"
                                    );

                                    VBox details =
                                            new VBox(3);

                                    Label name =
                                            new Label(
                                                    patient.getName()
                                            );

                                    name.getStyleClass().add(
                                            "table-patient-name"
                                    );

                                    Label information =
                                            new Label(
                                                    patient.getEmail()
                                            );

                                    information.getStyleClass().add(
                                            "table-patient-details"
                                    );

                                    details.getChildren().addAll(
                                            name,
                                            information
                                    );

                                    box.getChildren().addAll(
                                            avatar,
                                            details
                                    );

                                    setGraphic(
                                            box
                                    );

                                    setText(
                                            null
                                    );
                                }
                            }
                        }
        );

        TableColumn<PatientData, String>
                visitColumn =
                new TableColumn<>(
                        "Last Visit"
                );

        visitColumn.setPrefWidth(
                180
        );

        visitColumn.setCellValueFactory(
                data ->
                        data.getValue()
                                .lastVisitProperty()
        );

        TableColumn<PatientData, String>
                healthScoreColumn =
                new TableColumn<>(
                        "Health Score"
                );

        healthScoreColumn.setPrefWidth(
                120
        );

        healthScoreColumn.setCellValueFactory(
                data ->
                        data.getValue()
                                .healthScoreProperty()
        );

        TableColumn<PatientData, String>
                riskColumn =
                new TableColumn<>(
                        "Risk"
                );

        riskColumn.setPrefWidth(
                100
        );

        riskColumn.setCellValueFactory(
                data ->
                        data.getValue()
                                .riskProperty()
        );

        TableColumn<PatientData, String>
                conditionColumn =
                new TableColumn<>(
                        "Condition"
                );

        conditionColumn.setPrefWidth(
                160
        );

        conditionColumn.setCellValueFactory(
                data ->
                        data.getValue()
                                .conditionProperty()
        );

        TableColumn<PatientData, String>
                phoneColumn =
                new TableColumn<>(
                        "Phone"
                );

        phoneColumn.setPrefWidth(
                200
        );

        phoneColumn.setCellValueFactory(
                data ->
                        data.getValue()
                                .phoneProperty()
        );

        TableColumn<PatientData, String>
                countColumn =
                new TableColumn<>(
                        "Appointments"
                );

        countColumn.setPrefWidth(
                140
        );

        countColumn.setCellValueFactory(
                data ->
                        data.getValue()
                                .countProperty()
        );

        TableColumn<PatientData, Void>
                actionColumn =
                new TableColumn<>(
                        "Actions"
                );

        actionColumn.setPrefWidth(
                90
        );

        actionColumn.setCellFactory(
                column ->
                        new TableCell<PatientData, Void>() {

                            private final Button viewButton =
                                    new Button(
                                            "View"
                                    );

                            {

                                viewButton.getStyleClass().add(
                                        "view-button"
                                );

                                viewButton.setOnAction(
                                        event -> {

                                            PatientData patient =
                                                    getTableView()
                                                            .getItems()
                                                            .get(
                                                                    getIndex()
                                                            );

                                            showPatientDetails(
                                                    patient
                                            );
                                        }
                                );
                            }

                            @Override
                            protected void updateItem(
                                    Void item,
                                    boolean empty
                            ) {

                                super.updateItem(
                                        item,
                                        empty
                                );

                                if (empty) {

                                    setGraphic(
                                            null
                                    );

                                } else {

                                    setGraphic(
                                            viewButton
                                    );
                                }
                            }
                        }
        );

        patientTable.getColumns().addAll(
                patientColumn,
                phoneColumn,
                visitColumn,
                healthScoreColumn,
                riskColumn,
                conditionColumn,
                countColumn,
                actionColumn
        );

        searchField.textProperty()
                .addListener(
                        (
                                observable,
                                oldValue,
                                newValue
                        ) -> {

                            filterPatients();
                        }
                );

        emptyLabel =
                new Label(
                    "No patients registered yet. "
                    + "Patients will appear here after "
                    + "they register in the app."
                );

        emptyLabel.getStyleClass().add(
                "page-subtitle"
        );

        emptyLabel.setVisible(
                false
        );

        emptyLabel.setManaged(
                false
        );

        loadPatientsFromFirebase();

        content.getChildren().addAll(
                heading,
                filterBar,
                patientTable,
                emptyLabel
        );

        VBox.setVgrow(
                patientTable,
                Priority.ALWAYS
        );

        BorderPane contentArea =
                new BorderPane();

        contentArea.setTop(topBar);
        contentArea.setCenter(content);

        root.setCenter(contentArea);

        return root;
    }

    private void filterPatients() {

        String searchText =
                searchField
                        .getText()
                        .toLowerCase()
                        .trim();

        List<PatientData> filteredPatients =
                new ArrayList<>();

        for (PatientData patient : patientList) {

            boolean match =
                    searchText.isEmpty()
                    || patient.getName()
                            .toLowerCase()
                            .contains(searchText)
                    || patient.getEmail()
                            .toLowerCase()
                            .contains(searchText)
                    || patient.getPhone()
                            .contains(searchText);

            if (match) {
                filteredPatients.add(patient);
            }
        }

        patientTable.setItems(
                FXCollections.observableArrayList(
                        filteredPatients
                )
        );
    }

    private void showPatientDetails(
            PatientData patient
    ) {

        StringBuilder text =
                new StringBuilder();

        text.append("Email: ")
            .append(patient.getEmail())
            .append("\nPhone: ")
            .append(patient.getPhone())
            .append("\nLast Visit: ")
            .append(patient.getLastVisit())
            .append("\nHealth Score: ")
            .append(patient.getHealthScore())
            .append("\nRisk: ")
            .append(patient.getRisk())
            .append("\nCondition: ")
            .append(patient.getCondition());

        List<Appointment> mine =
                patient.getAppointments();

        if (mine.isEmpty()) {

            text.append("\n\nNo appointments yet.");

        } else {

            text.append("\n\nAppointments (")
                .append(mine.size())
                .append("):");

            for (Appointment a : mine) {

                text.append("\n  ")
                    .append(a.getDate())
                    .append("  ")
                    .append(a.getTime())
                    .append("  \u2014  ")
                    .append(a.getStatus());
            }
        }

        Alert alert =
                new Alert(
                        Alert.AlertType.INFORMATION
                );

        alert.setTitle(
                "Patient Details"
        );

        alert.setHeaderText(
                patient.getName()
        );

        alert.setContentText(
                text.toString()
        );

        alert.showAndWait();
    }

    private String formatScore(Double score) {

        if (score == null) {
            return "\u2014";
        }

        if (score == Math.floor(score)
                && !Double.isInfinite(score)) {

            return String.valueOf(score.longValue());
        }

        return String.valueOf(score);
    }

    private void loadPatientsFromFirebase() {

        new Thread(() -> {

            List<PatientInfo> patients =
                    dao.getAllPatients();

            List<Appointment> appointments =
                    dao.getAppointmentsByDoctor(doctorEmail);

            final List<PatientInfo> finalPatients = patients;
            final List<Appointment> finalAppointments = appointments;

            javafx.application.Platform.runLater(() -> {

                patientList.clear();

                // skip duplicate registrations (same email)
                java.util.Set<String> seenEmails =
                        new java.util.HashSet<>();

                for (PatientInfo info : finalPatients) {

                    String email =
                            info.getEmail() == null
                                    ? ""
                                    : info.getEmail()
                                            .trim()
                                            .toLowerCase();

                    if (!email.isEmpty()) {

                        if (seenEmails.contains(email)) {
                            continue;
                        }

                        seenEmails.add(email);
                    }

                    List<Appointment> mine =
                            new ArrayList<>();

                    String maxDate = null;

                    // ✅ track the LATEST appointment
                    // (Risk + Condition are read from it)
                    Appointment latest = null;

                    for (Appointment a : finalAppointments) {

                        if (a.getPatientEmail() != null
                                && a.getPatientEmail()
                                        .trim()
                                        .toLowerCase()
                                        .equals(email)) {

                            mine.add(a);

                            if (a.getDate() != null
                                    && (maxDate == null
                                            || a.getDate()
                                                    .compareTo(maxDate) >= 0)) {

                                maxDate = a.getDate();
                                latest = a;
                            }
                        }
                    }

                    String lastVisit =
                            maxDate != null ? maxDate : "\u2014";

                    // HEALTH SCORE (Patient collection, NUMBER)
                    String healthScore =
                            formatScore(info.getHealthScore());

                    // ✅ RISK + CONDITION (latest appointment)
                    String risk = "\u2014";
                    String condition = "\u2014";

                    if (latest != null) {

                        if (latest.getRisk() != null
                                && !latest.getRisk().trim().isEmpty()) {

                            risk = latest.getRisk().trim();
                        }

                        if (latest.getCondition() != null
                                && !latest.getCondition().trim().isEmpty()) {

                            condition =
                                    latest.getCondition().trim();
                        }
                    }

                    patientList.add(
                            new PatientData(
                                    info.getFullName() == null
                                            ? "Unknown"
                                            : info.getFullName(),
                                    email,
                                    info.getPhoneNo() == null
                                            ? "\u2014"
                                            : info.getPhoneNo(),
                                    lastVisit,
                                    healthScore,
                                    risk,
                                    condition,
                                    mine
                            )
                    );
                }

                patientList.sort(
                        Comparator.comparing(
                                PatientData::getName,
                                String.CASE_INSENSITIVE_ORDER
                        )
                );

                subtitleLabel.setText(
                        patientList.size()
                        + " patient(s) under your care"
                );

                boolean empty = patientList.isEmpty();
                emptyLabel.setVisible(empty);
                emptyLabel.setManaged(empty);
            });
        }).start();
    }

    public static class PatientData {

        private final String name;
        private final String email;
        private final String phone;
        private final String lastVisit;
        private final String healthScore;
        private final String risk;
        private final String condition;
        private final List<Appointment> appointments;

        public PatientData(
                String name,
                String email,
                String phone,
                String lastVisit,
                String healthScore,
                String risk,
                String condition,
                List<Appointment> appointments
        ) {

            this.name = name;
            this.email = email;
            this.phone = phone;
            this.lastVisit = lastVisit;
            this.healthScore = healthScore;
            this.risk = risk;
            this.condition = condition;
            this.appointments = appointments;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getPhone() {
            return phone;
        }

        public String getLastVisit() {
            return lastVisit;
        }

        public String getHealthScore() {
            return healthScore;
        }

        public String getRisk() {
            return risk;
        }

        public String getCondition() {
            return condition;
        }

        public List<Appointment> getAppointments() {
            return appointments;
        }

        public String getInitials() {

            if (name == null || name.trim().isEmpty()) {
                return "?";
            }

            String[] parts =
                    name.trim().split("\\s+");

            if (parts.length >= 2) {
                return (""
                        + parts[0].charAt(0)
                        + parts[1].charAt(0))
                        .toUpperCase();
            }

            return ("" + parts[0].charAt(0))
                    .toUpperCase();
        }

        public javafx.beans.property.StringProperty nameProperty() {
            return new javafx.beans.property.SimpleStringProperty(name);
        }

        public javafx.beans.property.StringProperty phoneProperty() {
            return new javafx.beans.property.SimpleStringProperty(phone);
        }

        public javafx.beans.property.StringProperty lastVisitProperty() {
            return new javafx.beans.property.SimpleStringProperty(lastVisit);
        }

        public javafx.beans.property.StringProperty healthScoreProperty() {
            return new javafx.beans.property.SimpleStringProperty(healthScore);
        }

        public javafx.beans.property.StringProperty riskProperty() {
            return new javafx.beans.property.SimpleStringProperty(risk);
        }

        public javafx.beans.property.StringProperty conditionProperty() {
            return new javafx.beans.property.SimpleStringProperty(condition);
        }

        public javafx.beans.property.StringProperty countProperty() {
            return new javafx.beans.property.SimpleStringProperty(
                    String.valueOf(appointments.size())
            );
        }
    }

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
                        getClass().getResourceAsStream(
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
                        false
                ),

                createMenuButton(
                        "♙",
                        "Patients",
                        patientsAction,
                        true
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

        Region spacer =
                new Region();

        VBox.setVgrow(
                spacer,
                Priority.ALWAYS
        );

        Label initials =
                new Label("DR");

        initials.getStyleClass().add(
                "avatar"
        );

        initials.setMinSize(
                40,
                40
        );

        initials.setMaxSize(
                40,
                40
        );

        initials.setAlignment(
                Pos.CENTER
        );

        Label doctorName =
                new Label("Doctor");

        doctorName.getStyleClass().add(
                "doctor-name"
        );

        Label email =
                new Label("");

        email.getStyleClass().add(
                "doctor-email"
        );

        // ✅ BOUND TO THE LOGGED-IN DOCTOR (Firestore)
        DoctorUserInfo.bind(initials, doctorName, email);
        DoctorUserInfo.refresh();

        VBox userInfo =
                new VBox(
                        3,
                        doctorName,
                        email
                );

        HBox userRow =
                new HBox(
                        10,
                        initials,
                        userInfo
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
                new Insets(
                        12
                )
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
                        icon
                                + "    "
                                + text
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
