package com.core2web.view.hospital;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.core2web.view.ScreenSize;
import com.core2web.model.user.UserSession;
import com.core2web.view.hospital.TopBarOverlays;

public class PatientHistoryView {

    private Runnable backToDashboardCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    private TextField searchField;
    private VBox patientCardsContainer;

    private List<PatientData> patientList = new ArrayList<>();
    private PatientData selectedPatient = null;

    public PatientHistoryView() {
        initSampleData();
    }

    private void initSampleData() {
        PatientData p1 = new PatientData("Priya Sharma", "HH100245", 28, "B+", "+91 98400 12345");
        p1.addVisit("2026-07-15", "Dr. Ananya Reddy", "Routine Checkup", "Normal");
        p1.addVisit("2026-05-22", "Dr. Preethi Shetty", "PCOS Consultation", "Prescribed Metformin");
        p1.addVisit("2026-03-10", "Dr. Sanya Kapoor", "Hormonal Therapy", "Under monitoring");
        p1.allergies = "Peanuts, Dust";
        p1.conditions = "PCOS, Mild Anemia";
        patientList.add(p1);

        PatientData p2 = new PatientData("Kavitha Nair", "HH100312", 34, "O+", "+91 98400 23456");
        p2.addVisit("2026-07-20", "Dr. Lakshmi Varma", "Pregnancy Consultation", "Prenatal vitamins prescribed");
        p2.addVisit("2026-06-12", "Dr. Ananya Reddy", "Thyroid Test", "TSH Normal");
        p2.addVisit("2026-04-05", "Dr. Meghna Iyer", "General Health Check", "Blood pressure elevated");
        p2.allergies = "None";
        p2.conditions = "Hypothyroidism";
        patientList.add(p2);

        PatientData p3 = new PatientData("Meena Patel", "HH100489", 42, "A+", "+91 98400 34567");
        p3.addVisit("2026-07-25", "Dr. Preethi Shetty", "Emergency Surgery", "Recovery satisfactory");
        p3.addVisit("2026-06-18", "Dr. Lakshmi Varma", "Menopause Consultation", "HRT recommended");
        p3.addVisit("2026-05-08", "Dr. Sanya Kapoor", "Diabetes Check", "HbA1c: 6.8% - Managed");
        p3.allergies = "Sulfa drugs";
        p3.conditions = "Type 2 Diabetes, Menopause";
        patientList.add(p3);
    }

    public Scene getPatientHistoryScene(Runnable callBackAction) {
        this.backToDashboardCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        // ✅ 1. Common Sidebar Navigation
        sidebarContainer = HospitalSidebar.build(
            HospitalSidebar.ActivePage.PATIENT_HISTORY,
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

        return new Scene(mainRoot, ScreenSize.getWidth(), ScreenSize.getHeight());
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
            TopBarOverlays overlays = new TopBarOverlays(mainRoot);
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
            HospitalProfileView profilePage = new HospitalProfileView();
            DashboardView.mainStage.setScene(profilePage.getHospitalProfileScene(backToDashboardCallback));
        });

        header.getChildren().addAll(menuBtn, welcomeBox, spacer, bellContainer, profileCircle);
        return header;
    }

    private ScrollPane createMainContent() {
        VBox contentBox = new VBox(20);
        contentBox.setPadding(new Insets(25, 30, 35, 30));
        contentBox.setStyle("-fx-background-color: transparent;");

        contentBox.getChildren().addAll(
                createHeaderSection(),
                createSearchBar(),
                createPatientListContainer());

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

        Label title = new Label("Patient History");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Search and view complete patient medical records");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private HBox createSearchBar() {
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(14, 22, 14, 22));
        searchBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 15;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                """);

        Label searchIcon = new Label("🔍");
        searchIcon.setStyle("-fx-text-fill: #855065; -fx-font-size: 14px;");

        searchField = new TextField();
        searchField.setPromptText("Search by patient name or HH ID...");
        searchField.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-font-size: 14px; -fx-prompt-text-fill: #a87d90;");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        searchField.textProperty().addListener((obs, oldV, newV) -> renderPatientCards());

        searchBox.getChildren().addAll(searchIcon, searchField);
        return searchBox;
    }

    private VBox createPatientListContainer() {
        patientCardsContainer = new VBox(15);
        renderPatientCards();
        return patientCardsContainer;
    }

    private void renderPatientCards() {
        if (patientCardsContainer == null)
            return;
        patientCardsContainer.getChildren().clear();

        String query = searchField != null ? searchField.getText().toLowerCase().trim() : "";

        List<PatientData> filtered = patientList.stream()
                .filter(p -> query.isEmpty() ||
                        p.name.toLowerCase().contains(query) ||
                        p.hhId.toLowerCase().contains(query))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            Label emptyLbl = new Label("No patient records match the search.");
            emptyLbl.setPadding(new Insets(30));
            emptyLbl.setStyle("-fx-text-fill: #855065;");
            patientCardsContainer.getChildren().add(emptyLbl);
            return;
        }

        for (PatientData p : filtered) {
            HBox card = createPatientCard(p);
            patientCardsContainer.getChildren().add(card);
        }
    }

    private HBox createPatientCard(PatientData p) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15, 22, 15, 22));

        boolean isSelected = (selectedPatient != null && selectedPatient.hhId.equals(p.hhId));

        if (isSelected) {
            card.setStyle("""
                        -fx-background-color: #ffffff;
                        -fx-background-radius: 18;
                        -fx-border-color: #b7135b;
                        -fx-border-radius: 18;
                        -fx-border-width: 2;
                        -fx-cursor: hand;
                    """);
        } else {
            card.setStyle("""
                        -fx-background-color: #ffffff;
                        -fx-background-radius: 18;
                        -fx-border-color: #f3c2cd;
                        -fx-border-radius: 18;
                        -fx-border-width: 1;
                        -fx-cursor: hand;
                        -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.04), 8, 0, 0, 2);
                    """);
        }

        card.setOnMouseEntered(e -> {
            if (!isSelected) {
                card.setStyle("""
                            -fx-background-color: #ffffff;
                            -fx-background-radius: 18;
                            -fx-border-color: #b7135b;
                            -fx-border-radius: 18;
                            -fx-border-width: 1.5;
                            -fx-cursor: hand;
                        """);
            }
        });

        card.setOnMouseExited(e -> {
            if (!isSelected) {
                card.setStyle("""
                            -fx-background-color: #ffffff;
                            -fx-background-radius: 18;
                            -fx-border-color: #f3c2cd;
                            -fx-border-radius: 18;
                            -fx-border-width: 1;
                            -fx-cursor: hand;
                        """);
            }
        });

        card.setOnMouseClicked(e -> {
            selectedPatient = p;
            renderPatientCards();
            showPatientDetailsDialog(p);
        });

        String firstLetter = p.name.substring(0, 1).toUpperCase();
        Label avatar = new Label(firstLetter);
        avatar.setAlignment(Pos.CENTER);
        avatar.setPrefSize(45, 45);
        avatar.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        avatar.setStyle("-fx-background-color: #fce4ec; -fx-text-fill: #b7135b; -fx-background-radius: 50%;");

        VBox infoBox = new VBox(3);

        Label nameLabel = new Label(p.name);
        nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Label detailsLabel = new Label(p.hhId + " · Age " + p.age + " · Blood " + p.bloodGroup);
        detailsLabel.setFont(Font.font("Arial", 13));
        detailsLabel.setStyle("-fx-text-fill: #855065;");

        infoBox.getChildren().addAll(nameLabel, detailsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label phoneLabel = new Label(p.phone);
        phoneLabel.setFont(Font.font("Arial", 13));
        phoneLabel.setStyle("-fx-text-fill: #855065;");

        Label arrowLabel = new Label("›");
        arrowLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        arrowLabel.setStyle("-fx-text-fill: #b7135b; -fx-padding: 0 0 0 10;");

        card.getChildren().addAll(avatar, infoBox, spacer, phoneLabel, arrowLabel);
        return card;
    }

    private void showPatientDetailsDialog(PatientData p) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(520);
        formBox.setMaxHeight(700);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox topHeader = new HBox();
        topHeader.setAlignment(Pos.CENTER_LEFT);

        Label modalTitle = new Label("Medical History");
        modalTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        modalTitle.setStyle("-fx-text-fill: #b7135b;");

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        topHeader.getChildren().addAll(modalTitle, topSpacer, closeBtn);

        HBox headerRow = new HBox(15);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label bigAvatar = new Label(p.name.substring(0, 1).toUpperCase());
        bigAvatar.setAlignment(Pos.CENTER);
        bigAvatar.setPrefSize(60, 60);
        bigAvatar.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        bigAvatar.setStyle("-fx-background-color: #fce4ec; -fx-text-fill: #b7135b; -fx-background-radius: 50%;");

        VBox nameBox = new VBox(4);
        Label nameLabel = new Label(p.name);
        nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Label subLabel = new Label(p.hhId + " · Age " + p.age + " · Blood " + p.bloodGroup);
        subLabel.setFont(Font.font("Arial", 13));
        subLabel.setStyle("-fx-text-fill: #855065;");

        Label phoneL = new Label("📞 " + p.phone);
        phoneL.setFont(Font.font("Arial", 12.5));
        phoneL.setStyle("-fx-text-fill: #855065;");

        nameBox.getChildren().addAll(nameLabel, subLabel, phoneL);
        headerRow.getChildren().addAll(bigAvatar, nameBox);

        Separator sep1 = new Separator();

        Label condTitle = new Label("🩺 Medical Conditions");
        condTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        condTitle.setStyle("-fx-text-fill: #b7135b;");

        Label condLabel = new Label(p.conditions);
        condLabel.setFont(Font.font("Arial", 13));
        condLabel.setStyle("-fx-text-fill: #170b23;");
        condLabel.setWrapText(true);

        Label allergyTitle = new Label("⚠ Allergies");
        allergyTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        allergyTitle.setStyle("-fx-text-fill: #d32f2f;");

        Label allergyLabel = new Label(p.allergies);
        allergyLabel.setFont(Font.font("Arial", 13));
        allergyLabel.setStyle("-fx-text-fill: #170b23;");
        allergyLabel.setWrapText(true);

        Separator sep2 = new Separator();

        Label visitTitle = new Label("📅 Visit History");
        visitTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        visitTitle.setStyle("-fx-text-fill: #b7135b;");

        VBox visitBox = new VBox(10);
        for (VisitRecord v : p.visits) {
            VBox visitCard = new VBox(4);
            visitCard.setPadding(new Insets(10, 14, 10, 14));
            visitCard.setStyle("""
                        -fx-background-color: #f8dbe3;
                        -fx-background-radius: 12;
                    """);

            Label dateLabel = new Label(v.date + " · " + v.doctor);
            dateLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
            dateLabel.setStyle("-fx-text-fill: #b7135b;");

            Label diagLabel = new Label(v.diagnosis);
            diagLabel.setFont(Font.font("Arial", 13));
            diagLabel.setStyle("-fx-text-fill: #170b23;");

            Label noteLabel = new Label("Notes: " + v.notes);
            noteLabel.setFont(Font.font("Arial", 12));
            noteLabel.setStyle("-fx-text-fill: #855065;");
            noteLabel.setWrapText(true);

            visitCard.getChildren().addAll(dateLabel, diagLabel, noteLabel);
            visitBox.getChildren().add(visitCard);
        }

        Button closeButton = new Button("Close");
        closeButton.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-font-weight: bold;
                    -fx-background-radius: 20;
                    -fx-padding: 10 30 10 30;
                    -fx-cursor: hand;
                    -fx-font-size: 13px;
                """);
        closeButton.setOnAction(e -> removeOverlay(overlay));

        HBox btnBox = new HBox(closeButton);
        btnBox.setAlignment(Pos.CENTER_RIGHT);
        btnBox.setPadding(new Insets(10, 0, 0, 0));

        formBox.getChildren().addAll(
                topHeader, headerRow, sep1,
                condTitle, condLabel,
                allergyTitle, allergyLabel,
                sep2, visitTitle, visitBox,
                btnBox);

        ScrollPane scrollPane = new ScrollPane(formBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setMaxWidth(540);
        scrollPane.setMaxHeight(700);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        scrollPane.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            for (Node node : scrollPane.lookupAll(".scroll-bar")) {
                node.setStyle("-fx-opacity: 0; -fx-pref-width: 0; -fx-pref-height: 0;");
            }
        });

        StackPane.setAlignment(scrollPane, Pos.CENTER);
        overlay.getChildren().add(scrollPane);

        addOverlay(overlay);
    }

    private void addOverlay(StackPane overlay) {
        Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().add(overlay);
        } else {
            StackPane wrappedCenter = new StackPane(currentCenter, overlay);
            mainRoot.setCenter(wrappedCenter);
        }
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
                    -fx-font-size: 13px;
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
                    -fx-font-size: 13px;
                """);
        confirmBtn.setOnAction(e -> {
            removeLogoutOverlay(overlay);
            UserSession.clearSession();
            System.out.println("✅ User logged out successfully!");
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

    private void removeOverlay(StackPane overlay) {
        Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().remove(overlay);
        }
    }

    private static class PatientData {
        String name;
        String hhId;
        int age;
        String bloodGroup;
        String phone;
        String allergies = "None";
        String conditions = "No known conditions";
        List<VisitRecord> visits = new ArrayList<>();

        public PatientData(String name, String hhId, int age, String bloodGroup, String phone) {
            this.name = name;
            this.hhId = hhId;
            this.age = age;
            this.bloodGroup = bloodGroup;
            this.phone = phone;
        }

        public void addVisit(String date, String doctor, String diagnosis, String notes) {
            visits.add(new VisitRecord(date, doctor, diagnosis, notes));
        }
    }

    private static class VisitRecord {
        String date;
        String doctor;
        String diagnosis;
        String notes;

        public VisitRecord(String date, String doctor, String diagnosis, String notes) {
            this.date = date;
            this.doctor = doctor;
            this.diagnosis = diagnosis;
            this.notes = notes;
        }
    }
}
