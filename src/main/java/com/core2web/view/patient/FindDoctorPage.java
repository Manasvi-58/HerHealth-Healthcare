package com.core2web.view.patient;
import com.core2web.controller.doctor.DoctorController;
import com.core2web.model.doctor.DoctorDB;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class FindDoctorPage {

    private static final String DARK         = "#681F35";
    private static final String TEXT_COLOR   = "#3D1F26";
    private static final String WHITE        = "#FFFFFF";
    private static final String LIGHT_PINK   = "#FBE5E8";
    private static final String BORDER       = "#F1D7DC";
    private static final String CARD         = "#FFFDFC";
    private static final String INPUT_BG     = "#FFF8FA";
    private static final String INPUT_BORDER = "#E8C5CD";
    private static final String SECTION_BG   = "#FFF0F3";
    private static final String ACCENT       = "#D95D7C";

    private Consumer<DoctorDB> onBookAppointment;

    private final DoctorController doctorController = new DoctorController();

    private FlowPane doctorCardsContainer;
    private TextField searchField;
    private ComboBox<String> specializationFilter;
    private ComboBox<String> cityFilter;
    private Label resultCountLabel;
    private ProgressIndicator loadingIndicator;

    private List<DoctorDB> allDoctors = new ArrayList<>();

    public FindDoctorPage(Consumer<DoctorDB> onBookAppointment) {
        this.onBookAppointment = onBookAppointment;
    }

    public FindDoctorPage() {}

    public Parent getPage() {
        return createMainLayout();
    }

    private Parent createMainLayout() {
        BorderPane root = new BorderPane();
        root.setPrefSize(1600, 900);
        root.setStyle(
            "-fx-background-color: linear-gradient(" +
            "to bottom right, " +
            "#FFFDFC 0%, #FFF0F2 25%, #F8DDE3 50%, " +
            "#EDBFB6 75%, #D9A5AE 100%);"
        );

        StackPane rootStack = new StackPane();
        setupAnimatedBackground(rootStack);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        Label pageTitle = new Label("🩺 Find Your Doctor");
        pageTitle.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        Label pageSubTitle = new Label("Search and connect with the best healthcare professionals on HerHealth");
        pageSubTitle.setStyle("-fx-font-size: 14px; -fx-text-fill: " + TEXT_COLOR + ";");
        VBox titleBox = new VBox(5, pageTitle, pageSubTitle);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        titleBox.setPadding(new Insets(10, 0, 15, 0));

        VBox searchSection = createSearchAndFilterSection();

        resultCountLabel = new Label("Loading doctors...");
        resultCountLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + TEXT_COLOR + "; -fx-font-weight: bold;");
        HBox resultBar = new HBox(resultCountLabel);
        resultBar.setPadding(new Insets(10, 0, 5, 0));

        loadingIndicator = new ProgressIndicator();
        loadingIndicator.setPrefSize(60, 60);
        loadingIndicator.setStyle("-fx-progress-color: " + DARK + ";");
        VBox loadingBox = new VBox(10, loadingIndicator, new Label("Fetching doctors from database..."));
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.setPadding(new Insets(50));

        doctorCardsContainer = new FlowPane();
        doctorCardsContainer.setHgap(20);
        doctorCardsContainer.setVgap(20);
        doctorCardsContainer.setAlignment(Pos.TOP_LEFT);

        VBox contentArea = new VBox(10, titleBox, searchSection, resultBar, loadingBox, doctorCardsContainer);
        contentArea.setAlignment(Pos.TOP_LEFT);
        contentArea.setMaxWidth(1200);
        contentArea.setPadding(new Insets(30, 40, 60, 40));

        rootStack.getChildren().add(contentArea);
        scrollPane.setContent(rootStack);
        root.setCenter(scrollPane);

        loadDoctorsFromFirebase(loadingBox);

        return root;
    }

    private VBox createSearchAndFilterSection() {
        VBox section = new VBox(15);
        section.setPadding(new Insets(25));
        section.setMaxWidth(1200);
        section.setStyle(
            "-fx-background-color: " + WHITE + ";" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 15;" +
            "-fx-border-width: 1;"
        );

        Label filterTitle = new Label("🔍 Search & Filter Doctors");
        filterTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");

        searchField = new TextField();
        searchField.setPromptText("Search by name, specialization, hospital, qualification, city...");
        searchField.setPrefHeight(45);
        searchField.setMaxWidth(1150);
        String normalStyle = "-fx-background-color: " + INPUT_BG + "; -fx-background-radius: 20; -fx-border-color: " + INPUT_BORDER + "; -fx-border-width: 1; -fx-border-radius: 20; -fx-padding: 0 20; -fx-font-size: 14px; -fx-text-fill: " + TEXT_COLOR + ";";
        String focusStyle  = "-fx-background-color: " + WHITE + "; -fx-background-radius: 20; -fx-border-color: " + DARK + "; -fx-border-width: 1.5; -fx-border-radius: 20; -fx-padding: 0 20; -fx-font-size: 14px; -fx-text-fill: " + TEXT_COLOR + ";";
        searchField.setStyle(normalStyle);
        searchField.focusedProperty().addListener((o, ov, nv) -> searchField.setStyle(nv ? focusStyle : normalStyle));
        searchField.textProperty().addListener((o, ov, nv) -> applyFilters());

        specializationFilter = new ComboBox<>();
        specializationFilter.getItems().add("All Specializations");
        specializationFilter.setValue("All Specializations");
        specializationFilter.setPrefHeight(40);
        specializationFilter.setPrefWidth(250);
        specializationFilter.setStyle(getComboStyle());
        specializationFilter.setOnAction(e -> applyFilters());

        cityFilter = new ComboBox<>();
        cityFilter.getItems().add("All Cities");
        cityFilter.setValue("All Cities");
        cityFilter.setPrefHeight(40);
        cityFilter.setPrefWidth(250);
        cityFilter.setStyle(getComboStyle());
        cityFilter.setOnAction(e -> applyFilters());

        Button resetBtn = new Button("↻ Reset Filters");
        resetBtn.setPrefHeight(40);
        resetBtn.setStyle(
            "-fx-background-color: " + ACCENT + "; -fx-text-fill: white; -fx-font-size: 13px; " +
            "-fx-font-weight: bold; -fx-background-radius: 20; -fx-cursor: hand;"
        );
        resetBtn.setOnAction(e -> resetFilters());

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setPrefHeight(40);
        refreshBtn.setStyle(
            "-fx-background-color: " + DARK + "; -fx-text-fill: white; -fx-font-size: 13px; " +
            "-fx-font-weight: bold; -fx-background-radius: 20; -fx-cursor: hand;"
        );
        refreshBtn.setOnAction(e -> {
            ProgressIndicator pi = new ProgressIndicator();
            pi.setPrefSize(40, 40);
            VBox loadBox = new VBox(pi);
            loadBox.setAlignment(Pos.CENTER);
            loadBox.setPadding(new Insets(30));
            doctorCardsContainer.getChildren().clear();
            doctorCardsContainer.getChildren().add(loadBox);
            loadDoctorsFromFirebase(loadBox);
        });

        HBox filterRow = new HBox(15, specializationFilter, cityFilter, resetBtn, refreshBtn);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        section.getChildren().addAll(filterTitle, searchField, filterRow);
        return section;
    }

    private void loadDoctorsFromFirebase(Node loadingNode) {
        Thread fetchThread = new Thread(() -> {
            List<DoctorDB> doctors = new ArrayList<>();
            try {
                doctors = doctorController.getAllDoctors();

                if (doctors != null) {
                    doctors = doctors.stream()
                            .filter(d -> d != null
                                    && d.getFullName() != null
                                    && !d.getFullName().trim().isEmpty()
                                    && (d.getEmail() == null || !d.getEmail().equalsIgnoreCase("DoctorCounter")))
                            .collect(Collectors.toList());
                }
            } catch (Exception e) {
                System.out.println("❌ Error fetching doctors: " + e.getMessage());
            }

            final List<DoctorDB> finalDoctors = doctors != null ? doctors : new ArrayList<>();

            Platform.runLater(() -> {
                allDoctors.clear();
                allDoctors.addAll(finalDoctors);

                populateFilterDropdowns();

                if (loadingNode != null && loadingNode.getParent() instanceof VBox parentBox) {
                    parentBox.getChildren().remove(loadingNode);
                }
                displayDoctorCards(allDoctors);
            });
        });
        fetchThread.setDaemon(true);
        fetchThread.start();
    }

    private void populateFilterDropdowns() {
        List<String> specializations = allDoctors.stream()
                .map(DoctorDB::getSpecialization)
                .filter(s -> s != null && !s.trim().isEmpty())
                .map(this::toTitleCase)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        specializationFilter.getItems().clear();
        specializationFilter.getItems().add("All Specializations");
        specializationFilter.getItems().addAll(specializations);
        specializationFilter.setValue("All Specializations");

        List<String> cities = allDoctors.stream()
                .map(DoctorDB::getCity)
                .filter(c -> c != null && !c.trim().isEmpty())
                .map(this::toTitleCase)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        cityFilter.getItems().clear();
        cityFilter.getItems().add("All Cities");
        cityFilter.getItems().addAll(cities);
        cityFilter.setValue("All Cities");
    }

    private void applyFilters() {
        String searchText = searchField.getText() != null ? searchField.getText().toLowerCase().trim() : "";
        String selectedSpec = specializationFilter.getValue();
        String selectedCity = cityFilter.getValue();

        List<DoctorDB> filtered = allDoctors.stream()
                .filter(doc -> {
                    if (!searchText.isEmpty()) {
                        String name = doc.getFullName() != null ? doc.getFullName().toLowerCase() : "";
                        String spec = doc.getSpecialization() != null ? doc.getSpecialization().toLowerCase() : "";
                        String hospital = doc.getHospitalName() != null ? doc.getHospitalName().toLowerCase() : "";
                        String qual = doc.getqulification() != null ? doc.getqulification().toLowerCase() : "";
                        String type = doc.getType() != null ? doc.getType().toLowerCase() : "";
                        String city = doc.getCity() != null ? doc.getCity().toLowerCase() : "";

                        boolean matches = name.contains(searchText) || spec.contains(searchText) ||
                                hospital.contains(searchText) || qual.contains(searchText) ||
                                type.contains(searchText) || city.contains(searchText);
                        if (!matches) return false;
                    }

                    if (selectedSpec != null && !selectedSpec.equals("All Specializations")) {
                        if (doc.getSpecialization() == null || !doc.getSpecialization().trim().equalsIgnoreCase(selectedSpec)) {
                            return false;
                        }
                    }

                    if (selectedCity != null && !selectedCity.equals("All Cities")) {
                        if (doc.getCity() == null || !doc.getCity().trim().equalsIgnoreCase(selectedCity)) {
                            return false;
                        }
                    }

                    return true;
                })
                .collect(Collectors.toList());

        displayDoctorCards(filtered);
    }

    private void resetFilters() {
        searchField.clear();
        specializationFilter.setValue("All Specializations");
        cityFilter.setValue("All Cities");
        displayDoctorCards(allDoctors);
    }

    private void displayDoctorCards(List<DoctorDB> doctors) {
        doctorCardsContainer.getChildren().clear();

        if (doctors.isEmpty()) {
            resultCountLabel.setText("Showing 0 doctor(s)");
            Label noResult = new Label("😔 No doctors found matching your criteria");
            noResult.setStyle("-fx-font-size: 16px; -fx-text-fill: " + TEXT_COLOR + "; -fx-padding: 40;");
            doctorCardsContainer.getChildren().add(noResult);
            return;
        }

        resultCountLabel.setText("Showing " + doctors.size() + " doctor(s)");

        for (DoctorDB doctor : doctors) {
            VBox card = createDoctorCard(doctor);
            doctorCardsContainer.getChildren().add(card);

            FadeTransition ft = new FadeTransition(Duration.millis(400), card);
            ft.setFromValue(0); ft.setToValue(1); ft.play();
        }
    }

    private VBox createDoctorCard(DoctorDB doctor) {
        VBox card = new VBox(12);
        card.setPrefWidth(330);
        card.setMinWidth(330);
        card.setMaxWidth(330);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.TOP_LEFT);

        card.setStyle(
            "-fx-background-color: " + WHITE + ";" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 15;" +
            "-fx-border-width: 1;"
        );

        card.setOnMouseEntered(e -> card.setStyle(
            "-fx-background-color: " + WHITE + ";" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: " + DARK + ";" +
            "-fx-border-radius: 15;" +
            "-fx-border-width: 1.5;"
        ));
        card.setOnMouseExited(e -> card.setStyle(
            "-fx-background-color: " + WHITE + ";" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 15;" +
            "-fx-border-width: 1;"
        ));

        StackPane avatar = new StackPane();
        avatar.setPrefSize(55, 55);
        avatar.setMinSize(55, 55);
        avatar.setMaxSize(55, 55);

        String photoUrl = doctor.getPhotoUrl();

        if (photoUrl != null && !photoUrl.trim().isEmpty()) {
            try {
                Image image = new Image(photoUrl, 55, 55, true, true, true);
                ImageView imgView = new ImageView(image);
                imgView.setFitWidth(55);
                imgView.setFitHeight(55);
                imgView.setPreserveRatio(false);
                imgView.setSmooth(true);

                Circle clip = new Circle(27.5, 27.5, 27.5);
                imgView.setClip(clip);

                Circle border = new Circle(27.5, Color.TRANSPARENT);
                border.setStroke(Color.web(DARK));
                border.setStrokeWidth(2);

                avatar.getChildren().addAll(imgView, border);

                image.errorProperty().addListener((obs, oldV, newV) -> {
                    if (newV) {
                        Platform.runLater(() -> {
                            avatar.getChildren().clear();
                            avatar.getChildren().addAll(createInitialsAvatar(doctor.getFullName()));
                        });
                    }
                });

            } catch (Exception ex) {
                avatar.getChildren().addAll(createInitialsAvatar(doctor.getFullName()));
            }
        } else {
            avatar.getChildren().addAll(createInitialsAvatar(doctor.getFullName()));
        }

        Label nameLabel = new Label("Dr. " + safeStr(doctor.getFullName()));
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(230);

        Label specBadge = new Label(safeStr(doctor.getSpecialization()));
        specBadge.setStyle(
            "-fx-background-color: " + LIGHT_PINK + "; -fx-text-fill: " + DARK + "; " +
            "-fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 10; -fx-background-radius: 12;"
        );

        // ✅ DUTY STATUS BADGE LOGIC
        String duty = doctor.getDutyStatus();
        boolean isAvailable = (duty == null || duty.equalsIgnoreCase("Available") || duty.equalsIgnoreCase("On Duty"));
        String statusText = isAvailable ? "Available" : (duty != null ? duty : "Unavailable");
        String statusColor = isAvailable ? "#27AE60" : "#D32F2F";
        String statusBg = isAvailable ? "#E8F5E9" : "#FFEBEE";

        Label dutyBadge = new Label((isAvailable ? "🟢 " : "🔴 ") + statusText);
        dutyBadge.setStyle(
            "-fx-background-color: " + statusBg + "; -fx-text-fill: " + statusColor + "; " +
            "-fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 8; -fx-background-radius: 12;"
        );

        HBox badgesBox = new HBox(8, specBadge, dutyBadge);
        
        VBox nameBox = new VBox(4, nameLabel, badgesBox);
        nameBox.setAlignment(Pos.CENTER_LEFT);

        HBox topSection = new HBox(12, avatar, nameBox);
        topSection.setAlignment(Pos.CENTER_LEFT);

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: " + BORDER + ";");

        VBox detailsBox = new VBox(5);
        detailsBox.getChildren().addAll(
            createInfoLine("Qualification", safeStr(doctor.getqulification())),
            createInfoLine("Hospital", safeStr(doctor.getHospitalName())),
            createInfoLine("Reg. No.", safeStr(doctor.getMedicalRegistration())),
            createInfoLine("Type", safeStr(doctor.getType())),
            createInfoLine("Experience", safeStr(doctor.getExperience()) + " years"),
            createInfoLine("City", safeStr(doctor.getCity())),
            createInfoLine("Address", safeStr(doctor.getAddress())),
            createInfoLine("Phone", safeStr(doctor.getPhoneNo())),
            createInfoLine("Email", safeStr(doctor.getEmail())),
            createInfoLine("Fee", doctor.getConsultationFee() > 0 ? "₹" + (int)doctor.getConsultationFee() : "Not set"),
            createInfoLine("Mode", safeStr(doctor.getConsultationMode()))
        );

        if (doctor.getAbout() != null && !doctor.getAbout().trim().isEmpty()) {
            Label aboutTitle = new Label("About:");
            aboutTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
            Label aboutText = new Label(doctor.getAbout());
            aboutText.setStyle("-fx-font-size: 11px; -fx-text-fill: " + TEXT_COLOR + ";");
            aboutText.setWrapText(true);
            aboutText.setMaxWidth(290);
            detailsBox.getChildren().addAll(aboutTitle, aboutText);
        }

        VBox slotsBox = new VBox(4);
        Label slotTitle = new Label("🕒 Available Slots:");
        slotTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        slotsBox.getChildren().add(slotTitle);

        if (doctor.getSlots() != null && !doctor.getSlots().isEmpty()) {
            FlowPane slotFlow = new FlowPane();
            slotFlow.setHgap(5);
            slotFlow.setVgap(5);
            for (String slot : doctor.getSlots()) {
                Label slotLabel = new Label(slot);
                slotLabel.setStyle(
                    "-fx-background-color: " + SECTION_BG + "; -fx-text-fill: " + DARK + "; " +
                    "-fx-font-size: 10px; -fx-padding: 3 8; -fx-background-radius: 10; " +
                    "-fx-border-color: " + INPUT_BORDER + "; -fx-border-radius: 10; -fx-border-width: 1;"
                );
                slotFlow.getChildren().add(slotLabel);
            }
            slotsBox.getChildren().add(slotFlow);
        } else {
            Label noSlot = new Label("No slots available");
            noSlot.setStyle("-fx-font-size: 10px; -fx-text-fill: #999;");
            slotsBox.getChildren().add(noSlot);
        }

        Button bookBtn = new Button(isAvailable ? "Book Appointment" : "Currently Unavailable");
        bookBtn.setPrefWidth(300);
        bookBtn.setPrefHeight(35);
        bookBtn.setDisable(!isAvailable); // ✅ Disable if not available
        
        bookBtn.setStyle(
            "-fx-background-color: " + (isAvailable ? DARK : "#BDBDBD") + "; -fx-text-fill: white; -fx-font-size: 12px; " +
            "-fx-font-weight: bold; -fx-background-radius: 15; -fx-cursor: " + (isAvailable ? "hand;" : "default;")
        );
        
        bookBtn.setOnAction(e -> {
            if (onBookAppointment != null) {
                onBookAppointment.accept(doctor);
            } else {
                System.out.println("Booking for: " + doctor.getFullName());
            }
        });

        card.getChildren().addAll(topSection, sep, detailsBox, slotsBox, bookBtn);
        return card;
    }

    private List<Node> createInitialsAvatar(String name) {
        Circle avatarCircle = new Circle(27.5, Color.web(DARK));
        Label avatarText = new Label(getInitials(name));
        avatarText.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        List<Node> nodes = new ArrayList<>();
        nodes.add(avatarCircle);
        nodes.add(avatarText);
        return nodes;
    }

    private HBox createInfoLine(String label, String value) {
        Label keyLabel = new Label(label + ": ");
        keyLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        keyLabel.setMinWidth(80);

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " + TEXT_COLOR + ";");
        valueLabel.setWrapText(true);
        valueLabel.setMaxWidth(200);

        HBox line = new HBox(2, keyLabel, valueLabel);
        line.setAlignment(Pos.TOP_LEFT);
        return line;
    }

    private String safeStr(String val) {
        return (val != null && !val.trim().isEmpty()) ? val : "N/A";
    }

    private String toTitleCase(String text) {
        if (text == null || text.isEmpty()) return text;
        text = text.trim().toLowerCase();
        StringBuilder titleCase = new StringBuilder();
        boolean nextTitleCase = true;
        for (char c : text.toCharArray()) {
            if (Character.isSpaceChar(c)) {
                nextTitleCase = true;
            } else if (nextTitleCase) {
                c = Character.toTitleCase(c);
                nextTitleCase = false;
            }
            titleCase.append(c);
        }
        return titleCase.toString();
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "DR";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        }
        return ("" + parts[0].charAt(0)).toUpperCase();
    }

    private String getComboStyle() {
        return "-fx-background-color: " + INPUT_BG + "; -fx-background-radius: 15; " +
               "-fx-border-color: " + INPUT_BORDER + "; -fx-border-width: 1; -fx-border-radius: 15; " +
               "-fx-font-size: 13px; -fx-text-fill: " + TEXT_COLOR + ";";
    }

    private void setupAnimatedBackground(StackPane root) {
        Circle c1 = new Circle(200, Color.web("#FBE5E8", 0.4)); c1.setTranslateX(-600); c1.setTranslateY(-300);
        Circle c2 = new Circle(250, Color.web("#681F35", 0.05)); c2.setTranslateX(600);  c2.setTranslateY(350);
        Circle c3 = new Circle(150, Color.web("#D95D7C", 0.08)); c3.setTranslateX(-400); c3.setTranslateY(300);
        Rectangle r1 = new Rectangle(300, 300, Color.web("#FBE5E8", 0.3));
        r1.setArcWidth(80); r1.setArcHeight(80); r1.setRotate(25); r1.setTranslateX(550); r1.setTranslateY(-250);
        animateFloat(c1, 20, 4.0); animateFloat(c2, -25, 5.0); animateFloat(c3, 15, 3.5); animateFloat(r1, -20, 6.0);
        root.getChildren().addAll(c1, c2, c3, r1);
    }

    private void animateFloat(Node node, double dist, double dur) {
        TranslateTransition tt = new TranslateTransition(Duration.seconds(dur), node);
        tt.setByY(dist); tt.setAutoReverse(true); tt.setCycleCount(Animation.INDEFINITE); tt.play();
    }
}
