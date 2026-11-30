
package com.core2web.view.patient;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import com.core2web.controller.doctor.DoctorController;
import com.core2web.model.doctor.DoctorDB;
import com.core2web.services.ai_services.AIResponseParser;
import com.core2web.services.ai_services.diagnosisGroqAIService;

public class DiagnosedFlow {

    private final String TEXT_DARK = "#2D1F21";
    private final String SECTION_HEADER = "#8B6F75";
    private final String BORDER_COLOR = "#F1D7DC";
    private final String LIGHT_PINK = "#FBE5E8";
    private final String ACCENT_DARK = "#681F35";
    private final String TAKEN_GREEN = "#27AE60";
    private final String DIET_ORANGE = "#E67E22";
    private final String WHITE = "#FFFFFF";
    private final String TEXT_COLOR = "#3D1F26";
    private final String INPUT_BG = "#FFF8FA";
    private final String INPUT_BORDER = "#E8C5CD";
    private final String SECTION_BG = "#FFF0F3";

    private final String CARD_STYLE =
        "-fx-background-color: #FFFFFF; -fx-background-radius: 18;" +
        "-fx-border-color: #F1D7DC; -fx-border-width: 1.5; -fx-border-radius: 18;" +
        "-fx-effect: dropshadow(gaussian, rgba(104,31,53,0.08), 15, 0.1, 0, 4);";

    private boolean pcosSelected = false;
    private boolean pcodSelected = false;
    private boolean thyroidSelected = false;
    private boolean anemiaSelected = false;

    private VBox step3Container;
    private VBox step4Container;
    private ScrollPane contentScrollPane;
    private Runnable backToConditions;
    
    private Consumer<DoctorDB> onBookAppointment;

    // ✅ Firebase Doctor Controller
    private final DoctorController doctorController = new DoctorController();

    public DiagnosedFlow(ScrollPane contentScrollPane, Runnable backToConditions) {
        this.contentScrollPane = contentScrollPane;
        this.backToConditions = backToConditions;
    }

    // ✅ Setter for Appointment Booking Navigation
    public void setOnBookAppointment(Consumer<DoctorDB> onBookAppointment) {
        this.onBookAppointment = onBookAppointment;
    }

    public VBox getFlow() {
        VBox flow = new VBox(25);
        flow.getChildren().add(createStep2());
        step3Container = new VBox(25);
        flow.getChildren().add(step3Container);
        step4Container = new VBox(25);
        flow.getChildren().add(step4Container);
        return flow;
    }

    // ================== STEP 2 - SELECT CONDITIONS ==================

    private VBox createStep2() {
        VBox card = new VBox(20);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Step 2 — Select your diagnosed condition(s)");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("You may select more than one — plans are merged.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(15);

        grid.add(createConditionCard("Diagnosed with PCOS", "Polycystic ovary syndrome", "pcos"), 0, 0);
        grid.add(createConditionCard("Diagnosed with PCOD", "Polycystic ovarian disease", "pcod"), 1, 0);
        grid.add(createConditionCard("Diagnosed with thyroid disorder", "Hypo / hyperthyroidism", "thyroid"), 0, 1);
        grid.add(createConditionCard("Diagnosed with anemia", "Low hemoglobin or iron stores", "anemia"), 1, 1);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(c1, c2);

        HBox actionRow = new HBox(15);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        Button saveBtn = new Button("✦ Save & generate AI care plan");
        saveBtn.setStyle(
            "-fx-background-color: " + ACCENT_DARK + "; -fx-text-fill: white;" +
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 25;" +
            "-fx-padding: 12 25; -fx-cursor: hand;"
        );

        Label statusLabel = new Label("");
        statusLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");

        saveBtn.setOnAction(e -> {
            List<String> selected = getSelected();
            if (selected.isEmpty()) {
                statusLabel.setText("⚠ Please select at least one condition.");
                statusLabel.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 13px;");
                return;
            }

            saveBtn.setDisable(true);
            saveBtn.setText("⏳ Generating AI plan...");
            statusLabel.setText("🧠 AI is analyzing your conditions...");
            statusLabel.setStyle("-fx-text-fill: " + ACCENT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");

            step3Container.getChildren().clear();
            step4Container.getChildren().clear();

            VBox loadingBox = createLoadingCard();
            step3Container.getChildren().add(loadingBox);

            generateAIPlans(selected, saveBtn, statusLabel);
        });

        actionRow.getChildren().addAll(saveBtn, statusLabel);
        card.getChildren().addAll(title, sub, grid, actionRow);
        return card;
    }

    // ================== AI PLAN GENERATION ==================

    private void generateAIPlans(List<String> conditions, Button saveBtn, Label statusLabel) {
        CompletableFuture.runAsync(() -> {
            List<VBox> carePlanCards = new ArrayList<>();

            for (String condition : conditions) {
                try {
                    System.out.println("🧠 Generating AI plan for: " + condition);
                    String aiResponse = diagnosisGroqAIService.generateCompletePlan(condition);

                    if (aiResponse != null && !aiResponse.isEmpty()) {
                        AIResponseParser parser = new AIResponseParser(aiResponse);
                        VBox carePlanCard = createAICarePlan(condition, parser);
                        carePlanCards.add(carePlanCard);
                    } else {
                        VBox fallbackCard = createFallbackCarePlan(condition);
                        carePlanCards.add(fallbackCard);
                    }
                } catch (Exception ex) {
                    System.err.println("❌ Error generating plan for " + condition + ": " + ex.getMessage());
                    ex.printStackTrace();
                    VBox fallbackCard = createFallbackCarePlan(condition);
                    carePlanCards.add(fallbackCard);
                }
            }

            Platform.runLater(() -> {
                step3Container.getChildren().clear();
                for (VBox card : carePlanCards) {
                    step3Container.getChildren().add(card);
                }
                step3Container.getChildren().add(createFindDoctorButton());
                step4Container.getChildren().clear();

                saveBtn.setDisable(false);
                saveBtn.setText("✦ Regenerate AI care plan");
                statusLabel.setText("✅ AI care plan generated successfully!");
                statusLabel.setStyle("-fx-text-fill: " + TAKEN_GREEN + "; -fx-font-size: 13px; -fx-font-weight: bold;");

                if (contentScrollPane != null) {
                    contentScrollPane.setVvalue(0.4);
                }
            });
        });
    }

    // ================== AI CARE PLAN CARD ==================

    private VBox createAICarePlan(String condition, AIResponseParser parser) {
        VBox card = new VBox(20);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(28));
        card.setMaxWidth(Double.MAX_VALUE);

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        Label aiIcon = new Label("🧠");
        aiIcon.setStyle("-fx-font-size: 24px;");

        VBox headerText = new VBox(2);
        Label title = new Label("AI Care Plan — " + condition);
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label subtitle = new Label("Generated by AI • Personalized for you");
        subtitle.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");
        headerText.getChildren().addAll(title, subtitle);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label badge = new Label("✦ AI Generated");
        badge.setStyle(
            "-fx-background-color: linear-gradient(to right, #E8F5E9, #C8E6C9);" +
            "-fx-text-fill: " + TAKEN_GREEN + ";" +
            "-fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 6 16; -fx-background-radius: 15;"
        );
        header.getChildren().addAll(aiIcon, headerText, sp, badge);

        Label desc = new Label(parser.getDescription());
        desc.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px; -fx-line-spacing: 3;");
        desc.setWrapText(true);

        HBox contentRow = new HBox(30);
        VBox left = new VBox(10);
        HBox.setHgrow(left, Priority.ALWAYS);

        if (!parser.getSteps().isEmpty()) {
            left.getChildren().add(makeSectionLabel("🎯 WHAT TO DO NEXT"));
            for (String step : parser.getSteps()) {
                left.getChildren().add(makeCheck(step));
            }
        }
        if (!parser.getTests().isEmpty()) {
            left.getChildren().add(makeSectionLabel("🔬 TESTS TO KEEP UPDATED"));
            FlowPane tests = new FlowPane(8, 8);
            for (String t : parser.getTests()) {
                tests.getChildren().add(makeBadge(t));
            }
            left.getChildren().add(tests);
        }
        if (!parser.getDiet().isEmpty()) {
            left.getChildren().add(makeSectionLabel("🥗 DIET RECOMMENDATIONS"));
            for (String d : parser.getDiet()) {
                left.getChildren().add(makeDietBullet(d));
            }
        }

        VBox right = new VBox(10);
        HBox.setHgrow(right, Priority.ALWAYS);
        if (!parser.getLifestyle().isEmpty()) {
            right.getChildren().add(makeSectionLabel("🌿 LIFESTYLE GUIDANCE"));
            for (String tip : parser.getLifestyle()) {
                right.getChildren().add(makeLifestyleBullet(tip));
            }
        }

        contentRow.getChildren().addAll(left, right);

        HBox warn = new HBox(10);
        warn.setAlignment(Pos.CENTER_LEFT);
        warn.setPadding(new Insets(14, 18, 14, 18));
        warn.setStyle(
            "-fx-background-color: #FFF4E5; -fx-background-radius: 12;" +
            "-fx-border-color: #F5D5A0; -fx-border-width: 1; -fx-border-radius: 12;"
        );

        Label warnIcon = new Label("⚠");
        warnIcon.setStyle("-fx-font-size: 16px;");
        Label warnText = new Label(parser.getWarning());
        warnText.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 12px;");
        warnText.setWrapText(true);
        HBox.setHgrow(warnText, Priority.ALWAYS);
        warn.getChildren().addAll(warnIcon, warnText);

        card.getChildren().addAll(header, desc, new Separator(), contentRow, warn);
        return card;
    }

    // ================== FALLBACK CARE PLAN ==================

    private VBox createFallbackCarePlan(String condition) {
        String fallbackData = buildFallbackData(condition);
        AIResponseParser parser = new AIResponseParser(fallbackData);
        VBox card = createAICarePlan(condition, parser);

        Label notice = new Label("ℹ Using cached recommendations. AI service will retry on next generation.");
        notice.setStyle(
            "-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px;" +
            "-fx-padding: 8 15; -fx-background-color: #F8F8F8; -fx-background-radius: 8;"
        );
        card.getChildren().add(1, notice);
        return card;
    }

    private String buildFallbackData(String condition) {
        switch (condition) {
            case "PCOS":
                return "===DESCRIPTION===\nPCOS affects hormone levels, causing irregular periods.\n===STEPS===\n- Log your cycle dates\n- Track weight weekly\n===TESTS===\n- LH / FSH ratio\n- Fasting insulin\n===LIFESTYLE===\n- 30-40 min exercise 5 days/week\n===DIET===\n- Anti-inflammatory foods\n===WARNING===\nConsult your healthcare provider.";
            case "PCOD":
                return "===DESCRIPTION===\nPCOD involves enlarged ovaries with small cysts.\n===STEPS===\n- Track cycle regularity\n===TESTS===\n- Pelvic ultrasound\n===LIFESTYLE===\n- Moderate exercise 4-5 days/week\n===DIET===\n- Increase vegetables\n===WARNING===\nConsult your gynecologist.";
            case "Thyroid":
                return "===DESCRIPTION===\nThyroid disorders affect metabolism.\n===STEPS===\n- Take medication daily\n===TESTS===\n- TSH, Free T3, Free T4\n===LIFESTYLE===\n- Consistent medication timing\n===DIET===\n- Selenium-rich foods\n===WARNING===\nFollow endocrinologist's advice.";
            case "Anemia":
                return "===DESCRIPTION===\nAnemia means low healthy red blood cells.\n===STEPS===\n- Take iron with Vitamin C\n===TESTS===\n- CBC, Ferritin\n===LIFESTYLE===\n- Iron with Vitamin C\n===DIET===\n- Dark leafy greens\n===WARNING===\nConsult your doctor.";
            default:
                return "===DESCRIPTION===\nYour personalized care plan.\n===STEPS===\n- Follow doctor's advice\n===WARNING===\nConsult your doctor.";
        }
    }

    // ================== FIND DOCTOR BUTTON ==================

    private VBox createFindDoctorButton() {
        VBox card = new VBox(15);
        card.setStyle(
            "-fx-background-color: linear-gradient(to right, " + ACCENT_DARK + ", #8B2252);" +
            "-fx-background-radius: 18;" +
            "-fx-effect: dropshadow(gaussian, rgba(104,31,53,0.15), 20, 0.1, 0, 6);"
        );
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setAlignment(Pos.CENTER);

        Label icon = new Label("👩‍⚕️");
        icon.setStyle("-fx-font-size: 32px;");

        Label title = new Label("Find a Doctor for Your Condition");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label sub = new Label("Get matched with specialists who understand your diagnosed conditions");
        sub.setStyle("-fx-text-fill: #FFD4E0; -fx-font-size: 13px;");
        sub.setWrapText(true);

        Button findBtn = new Button("🔍 Find Matched Doctors →");
        findBtn.setCursor(Cursor.HAND);
        findBtn.setStyle(
            "-fx-background-color: white; -fx-text-fill: " + ACCENT_DARK + ";" +
            "-fx-font-size: 15px; -fx-font-weight: bold; -fx-background-radius: 25;" +
            "-fx-padding: 14 35; -fx-cursor: hand;"
        );

        findBtn.setOnAction(e -> {
            showMatchedDoctorsSection();
        });

        card.getChildren().addAll(icon, title, sub, findBtn);
        return card;
    }

    private void showMatchedDoctorsSection() {
        step4Container.getChildren().clear();

        VBox headerCard = new VBox(10);
        headerCard.setStyle(CARD_STYLE);
        headerCard.setPadding(new Insets(25));
        headerCard.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("👩‍⚕️ Doctors Matched to Your Problem");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_DARK + ";");

        List<String> selected = getSelected();
        String conds = String.join(", ", selected);
        Label sub = new Label("Showing verified doctors matched for: " + conds);
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        sub.setWrapText(true);

        headerCard.getChildren().addAll(title, sub);

        VBox filterSection = createDoctorFilterSection();

        Label resultCountLabel = new Label("Loading matched doctors...");
        resultCountLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + TEXT_COLOR + "; -fx-font-weight: bold;");
        HBox resultBar = new HBox(resultCountLabel);
        resultBar.setPadding(new Insets(10, 0, 5, 0));

        ProgressIndicator loadingIndicator = new ProgressIndicator();
        loadingIndicator.setPrefSize(60, 60);
        loadingIndicator.setStyle("-fx-progress-color: " + ACCENT_DARK + ";");
        VBox loadingBox = new VBox(10, loadingIndicator, new Label("Fetching matched doctors from database..."));
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.setPadding(new Insets(30));

        FlowPane doctorCardsContainer = new FlowPane();
        doctorCardsContainer.setHgap(20);
        doctorCardsContainer.setVgap(20);
        doctorCardsContainer.setAlignment(Pos.TOP_LEFT);

        VBox wrapper = new VBox(15, headerCard, filterSection, resultBar, loadingBox, doctorCardsContainer);
        wrapper.setMaxWidth(Double.MAX_VALUE);

        step4Container.getChildren().add(wrapper);

        wireFilters(filterSection, doctorCardsContainer, resultCountLabel);
        loadMatchedDoctors(selected, doctorCardsContainer, resultCountLabel, loadingBox, filterSection);

        if (contentScrollPane != null) {
            Platform.runLater(() -> contentScrollPane.setVvalue(1.0));
        }
    }

    private VBox createDoctorFilterSection() {
        VBox section = new VBox(15);
        section.setPadding(new Insets(20));
        section.setMaxWidth(Double.MAX_VALUE);
        section.setStyle(
            "-fx-background-color: " + WHITE + ";" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-radius: 15;" +
            "-fx-border-width: 1;"
        );

        Label filterTitle = new Label("🔍 Refine Doctor Results");
        filterTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_DARK + ";");

        TextField searchField = new TextField();
        searchField.setId("searchField");
        searchField.setPromptText("Search by name, hospital, qualification, city...");
        searchField.setPrefHeight(40);
        searchField.setStyle(
            "-fx-background-color: " + INPUT_BG + "; -fx-background-radius: 20; " +
            "-fx-border-color: " + INPUT_BORDER + "; -fx-border-width: 1; -fx-border-radius: 20; " +
            "-fx-padding: 0 20; -fx-font-size: 13px; -fx-text-fill: " + TEXT_COLOR + ";"
        );

        ComboBox<String> specializationFilter = new ComboBox<>();
        specializationFilter.setId("specFilter");
        specializationFilter.getItems().add("All Specializations");
        specializationFilter.setValue("All Specializations");
        specializationFilter.setPrefHeight(40);
        specializationFilter.setPrefWidth(250);
        specializationFilter.setStyle(getComboStyle());

        ComboBox<String> cityFilter = new ComboBox<>();
        cityFilter.setId("cityFilter");
        cityFilter.getItems().add("All Cities");
        cityFilter.setValue("All Cities");
        cityFilter.setPrefHeight(40);
        cityFilter.setPrefWidth(250);
        cityFilter.setStyle(getComboStyle());

        Button resetBtn = new Button("↻ Reset Filters");
        resetBtn.setId("resetBtn");
        resetBtn.setPrefHeight(40);
        resetBtn.setStyle(
            "-fx-background-color: #D95D7C; -fx-text-fill: white; -fx-font-size: 13px; " +
            "-fx-font-weight: bold; -fx-background-radius: 20; -fx-cursor: hand;"
        );

        HBox filterRow = new HBox(15, specializationFilter, cityFilter, resetBtn);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        section.getChildren().addAll(filterTitle, searchField, filterRow);
        return section;
    }

    private List<DoctorDB> matchedDoctorsCache = new ArrayList<>();

    private void wireFilters(VBox filterSection, FlowPane doctorCardsContainer, Label resultCountLabel) {
        TextField searchField = (TextField) filterSection.lookup("#searchField");
        @SuppressWarnings("unchecked")
        ComboBox<String> specFilter = (ComboBox<String>) filterSection.lookup("#specFilter");
        @SuppressWarnings("unchecked")
        ComboBox<String> cityFilter = (ComboBox<String>) filterSection.lookup("#cityFilter");
        Button resetBtn = (Button) filterSection.lookup("#resetBtn");

        Runnable applyFilters = () -> {
            String searchText = searchField.getText() != null ? searchField.getText().toLowerCase().trim() : "";
            String selectedSpec = specFilter.getValue();
            String selectedCity = cityFilter.getValue();

            List<DoctorDB> filtered = matchedDoctorsCache.stream()
                .filter(doc -> {
                    if (!searchText.isEmpty()) {
                        String name = doc.getFullName() != null ? doc.getFullName().toLowerCase() : "";
                        String spec = doc.getSpecialization() != null ? doc.getSpecialization().toLowerCase() : "";
                        String hospital = doc.getHospitalName() != null ? doc.getHospitalName().toLowerCase() : "";
                        String qual = doc.getqulification() != null ? doc.getqulification().toLowerCase() : "";
                        String city = doc.getCity() != null ? doc.getCity().toLowerCase() : "";

                        boolean matches = name.contains(searchText) || spec.contains(searchText) ||
                            hospital.contains(searchText) || qual.contains(searchText) || city.contains(searchText);
                        if (!matches) return false;
                    }
                    if (selectedSpec != null && !selectedSpec.equals("All Specializations")) {
                        if (doc.getSpecialization() == null ||
                            !doc.getSpecialization().trim().equalsIgnoreCase(selectedSpec)) {
                            return false;
                        }
                    }
                    if (selectedCity != null && !selectedCity.equals("All Cities")) {
                        if (doc.getCity() == null ||
                            !doc.getCity().trim().equalsIgnoreCase(selectedCity)) {
                            return false;
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());

            renderDoctorCards(filtered, doctorCardsContainer, resultCountLabel);
        };

        searchField.textProperty().addListener((o, ov, nv) -> applyFilters.run());
        specFilter.setOnAction(e -> applyFilters.run());
        cityFilter.setOnAction(e -> applyFilters.run());

        resetBtn.setOnAction(e -> {
            searchField.clear();
            specFilter.setValue("All Specializations");
            cityFilter.setValue("All Cities");
            renderDoctorCards(matchedDoctorsCache, doctorCardsContainer, resultCountLabel);
        });
    }

    private void loadMatchedDoctors(List<String> selectedConditions,
                                    FlowPane doctorCardsContainer,
                                    Label resultCountLabel,
                                    VBox loadingBox,
                                    VBox filterSection) {

        Thread fetchThread = new Thread(() -> {
            List<DoctorDB> doctors = new ArrayList<>();
            try {
                // Fetch real-time from your DoctorController
                doctors = doctorController.getAllDoctors();

                if (doctors != null) {
                    doctors = doctors.stream()
                        .filter(d -> d != null && d.getFullName() != null
                            && !d.getFullName().trim().isEmpty()
                            && (d.getEmail() == null || !d.getEmail().equalsIgnoreCase("DoctorCounter")))
                        .collect(Collectors.toList());

                    Set<String> targetSpecs = buildTargetSpecializations(selectedConditions);
                    if (!targetSpecs.isEmpty()) {
                        doctors = doctors.stream()
                            .filter(d -> {
                                if (d.getSpecialization() == null) return false;
                                String sp = d.getSpecialization().toLowerCase().trim();
                                for (String target : targetSpecs) {
                                    if (sp.contains(target)) return true;
                                }
                                return false;
                            })
                            .collect(Collectors.toList());
                    }
                }
            } catch (Exception ex) {
                System.err.println("❌ Error fetching matched doctors: " + ex.getMessage());
                ex.printStackTrace();
            }

            final List<DoctorDB> finalDoctors = doctors != null ? doctors : new ArrayList<>();

            Platform.runLater(() -> {
                matchedDoctorsCache.clear();
                matchedDoctorsCache.addAll(finalDoctors);

                populateFilterDropdowns(filterSection, finalDoctors);

                if (loadingBox.getParent() instanceof VBox parentBox) {
                    parentBox.getChildren().remove(loadingBox);
                }

                renderDoctorCards(finalDoctors, doctorCardsContainer, resultCountLabel);
            });
        });
        fetchThread.setDaemon(true);
        fetchThread.start();
    }

    private Set<String> buildTargetSpecializations(List<String> conditions) {
        Set<String> specs = new HashSet<>();
        for (String c : conditions) {
            switch (c) {
                case "PCOS":
                case "PCOD":
                    specs.addAll(Arrays.asList("gyneco", "obstetric", "endocrino", "reproductive"));
                    break;
                case "Thyroid":
                    specs.addAll(Arrays.asList("endocrino", "thyroid", "general"));
                    break;
                case "Anemia":
                    specs.addAll(Arrays.asList("hematolog", "general", "physician", "internal"));
                    break;
            }
        }
        return specs;
    }

    private void populateFilterDropdowns(VBox filterSection, List<DoctorDB> doctors) {
        @SuppressWarnings("unchecked")
        ComboBox<String> specFilter = (ComboBox<String>) filterSection.lookup("#specFilter");
        @SuppressWarnings("unchecked")
        ComboBox<String> cityFilter = (ComboBox<String>) filterSection.lookup("#cityFilter");

        List<String> specializations = doctors.stream()
            .map(DoctorDB::getSpecialization)
            .filter(s -> s != null && !s.trim().isEmpty())
            .map(this::toTitleCase)
            .distinct()
            .sorted()
            .collect(Collectors.toList());

        specFilter.getItems().clear();
        specFilter.getItems().add("All Specializations");
        specFilter.getItems().addAll(specializations);
        specFilter.setValue("All Specializations");

        List<String> cities = doctors.stream()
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

    private void renderDoctorCards(List<DoctorDB> doctors, FlowPane container, Label resultCountLabel) {
        container.getChildren().clear();

        if (doctors == null || doctors.isEmpty()) {
            resultCountLabel.setText("Showing 0 matched doctor(s)");
            Label noResult = new Label("😔 No matched doctors found. Try resetting filters.");
            noResult.setStyle("-fx-font-size: 14px; -fx-text-fill: " + SECTION_HEADER + "; -fx-padding: 30;");
            container.getChildren().add(noResult);
            return;
        }

        resultCountLabel.setText("Showing " + doctors.size() + " matched doctor(s)");

        for (DoctorDB doctor : doctors) {
            VBox card = createDoctorCard(doctor);
            container.getChildren().add(card);
            FadeTransition ft = new FadeTransition(Duration.millis(400), card);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();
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
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-radius: 15;" +
            "-fx-border-width: 1;"
        );

        card.setOnMouseEntered(e -> card.setStyle(
            "-fx-background-color: " + WHITE + ";" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: " + ACCENT_DARK + ";" +
            "-fx-border-radius: 15;" +
            "-fx-border-width: 1.5;"
        ));
        card.setOnMouseExited(e -> card.setStyle(
            "-fx-background-color: " + WHITE + ";" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-radius: 15;" +
            "-fx-border-width: 1;"
        ));

        // ---- AVATAR ----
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

                Circle borderCircle = new Circle(27.5, Color.TRANSPARENT);
                borderCircle.setStroke(Color.web(ACCENT_DARK));
                borderCircle.setStrokeWidth(2);

                avatar.getChildren().addAll(imgView, borderCircle);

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

        // ✅ FIX "Dr. Dr." issue
        String rawName = safeStr(doctor.getFullName());
        String displayName = rawName.toLowerCase().startsWith("dr") ? rawName : "Dr. " + rawName;
        
        Label nameLabel = new Label(displayName);
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_DARK + ";");
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(230);

        Label specBadge = new Label(safeStr(doctor.getSpecialization()));
        specBadge.setStyle(
            "-fx-background-color: " + LIGHT_PINK + "; -fx-text-fill: " + ACCENT_DARK + "; " +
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
        sep.setStyle("-fx-background-color: " + BORDER_COLOR + ";");

        // ✅ Details Box with Fee and Mode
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
            aboutTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_DARK + ";");
            Label aboutText = new Label(doctor.getAbout());
            aboutText.setStyle("-fx-font-size: 11px; -fx-text-fill: " + TEXT_COLOR + ";");
            aboutText.setWrapText(true);
            aboutText.setMaxWidth(290);
            detailsBox.getChildren().addAll(aboutTitle, aboutText);
        }

        VBox slotsBox = new VBox(4);
        Label slotTitle = new Label("🕒 Available Slots:");
        slotTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_DARK + ";");
        slotsBox.getChildren().add(slotTitle);

        if (doctor.getSlots() != null && !doctor.getSlots().isEmpty()) {
            FlowPane slotFlow = new FlowPane();
            slotFlow.setHgap(5);
            slotFlow.setVgap(5);
            for (String slot : doctor.getSlots()) {
                Label slotLabel = new Label(slot);
                slotLabel.setStyle(
                    "-fx-background-color: " + SECTION_BG + "; -fx-text-fill: " + ACCENT_DARK + "; " +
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

        // ✅ Book Appointment Button Logic
        Button bookBtn = new Button(isAvailable ? "Book Appointment" : "Currently Unavailable");
        bookBtn.setPrefWidth(300);
        bookBtn.setPrefHeight(35);
        bookBtn.setDisable(!isAvailable); // Disable if not available
        
        bookBtn.setStyle(
            "-fx-background-color: " + (isAvailable ? ACCENT_DARK : "#BDBDBD") + "; -fx-text-fill: white; -fx-font-size: 12px; " +
            "-fx-font-weight: bold; -fx-background-radius: 15; -fx-cursor: " + (isAvailable ? "hand;" : "default;")
        );
        
        bookBtn.setOnAction(e -> {
            if (onBookAppointment != null) {
                onBookAppointment.accept(doctor);
            } else {
                System.out.println("📅 Booking appointment for: " + displayName + " (Please set onBookAppointment callback in Dashboard)");
            }
        });

        card.getChildren().addAll(topSection, sep, detailsBox, slotsBox, bookBtn);
        return card;
    }

    private List<Node> createInitialsAvatar(String name) {
        Circle avatarCircle = new Circle(27.5, Color.web(ACCENT_DARK));
        Label avatarText = new Label(getInitials(name));
        avatarText.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        List<Node> nodes = new ArrayList<>();
        nodes.add(avatarCircle);
        nodes.add(avatarText);
        return nodes;
    }

    private HBox createInfoLine(String label, String value) {
        Label keyLabel = new Label(label + ": ");
        keyLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_DARK + ";");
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
            if (Character.isSpaceChar(c)) nextTitleCase = true;
            else if (nextTitleCase) {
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

    // ================== LOADING CARD ==================

    private VBox createLoadingCard() {
        VBox card = new VBox(20);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(40));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setAlignment(Pos.CENTER);

        ProgressIndicator progress = new ProgressIndicator();
        progress.setPrefSize(50, 50);
        progress.setStyle("-fx-accent: " + ACCENT_DARK + ";");

        Label loading = new Label("🧠 AI is analyzing your conditions...");
        loading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label sub = new Label("Generating personalized care plan, lifestyle guidance, and test recommendations");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        sub.setWrapText(true);

        VBox dots = new VBox(8);
        dots.setAlignment(Pos.CENTER_LEFT);
        dots.setPadding(new Insets(10, 0, 0, 0));
        String[] loadingSteps = {
            "📋 Analyzing condition profile...",
            "🎯 Creating action steps...",
            "🔬 Identifying required tests...",
            "🥗 Building diet recommendations...",
            "🌿 Preparing lifestyle guidance..."
        };
        for (String s : loadingSteps) {
            Label l = new Label(s);
            l.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");
            dots.getChildren().add(l);
        }

        card.getChildren().addAll(progress, loading, sub, dots);
        return card;
    }

    // ================== CONDITION CARD ==================

    private VBox createConditionCard(String title, String desc, String key) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(18));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setCursor(Cursor.HAND);
        card.setStyle(
            "-fx-background-color: white; -fx-background-radius: 12;" +
            "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1.5; -fx-border-radius: 12;"
        );

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);

        StackPane checkbox = new StackPane();
        Circle checkBg = new Circle(11);
        checkBg.setFill(Color.WHITE);
        checkBg.setStroke(Color.web(BORDER_COLOR));
        checkBg.setStrokeWidth(1.5);
        Label checkMark = new Label("");
        checkMark.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");
        checkbox.getChildren().addAll(checkBg, checkMark);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        topRow.getChildren().addAll(checkbox, titleLabel);

        Label descLabel = new Label(desc);
        descLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px; -fx-padding: 0 0 0 32;");

        card.getChildren().addAll(topRow, descLabel);

        card.setOnMouseClicked(e -> {
            boolean now = toggle(key);
            if (now) {
                checkBg.setFill(Color.web(ACCENT_DARK));
                checkBg.setStroke(Color.web(ACCENT_DARK));
                checkMark.setText("✓");
                card.setStyle(
                    "-fx-background-color: " + LIGHT_PINK + "; -fx-background-radius: 12;" +
                    "-fx-border-color: " + ACCENT_DARK + "; -fx-border-width: 2; -fx-border-radius: 12;"
                );
            } else {
                checkBg.setFill(Color.WHITE);
                checkBg.setStroke(Color.web(BORDER_COLOR));
                checkMark.setText("");
                card.setStyle(
                    "-fx-background-color: white; -fx-background-radius: 12;" +
                    "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1.5; -fx-border-radius: 12;"
                );
            }
        });

        return card;
    }

    // ================== UI HELPERS ==================

    private Label makeSectionLabel(String t) {
        Label l = new Label(t);
        l.setStyle(
            "-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;" +
            "-fx-font-weight: bold; -fx-padding: 12 0 5 0;"
        );
        return l;
    }

    private HBox makeCheck(String t) {
        HBox h = new HBox(10);
        h.setAlignment(Pos.CENTER_LEFT);
        Label check = new Label("✓");
        check.setStyle("-fx-text-fill: " + TAKEN_GREEN + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        check.setMinWidth(18);
        Label text = new Label(t);
        text.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px;");
        text.setWrapText(true);
        h.getChildren().addAll(check, text);
        return h;
    }

    private Label makeBadge(String t) {
        Label l = new Label(t);
        l.setStyle(
            "-fx-background-color: " + LIGHT_PINK + "; -fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-font-size: 12px; -fx-padding: 6 14; -fx-background-radius: 15;"
        );
        return l;
    }

    private HBox makeLifestyleBullet(String t) {
        HBox h = new HBox(8);
        h.setAlignment(Pos.CENTER_LEFT);
        Label bullet = new Label("🌿");
        bullet.setStyle("-fx-font-size: 12px;");
        bullet.setMinWidth(20);
        Label text = new Label(t);
        text.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px;");
        text.setWrapText(true);
        h.getChildren().addAll(bullet, text);
        return h;
    }

    private HBox makeDietBullet(String t) {
        HBox h = new HBox(8);
        h.setAlignment(Pos.CENTER_LEFT);
        Label bullet = new Label("🥗");
        bullet.setStyle("-fx-font-size: 12px;");
        bullet.setMinWidth(20);
        Label text = new Label(t);
        text.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px;");
        text.setWrapText(true);
        h.getChildren().addAll(bullet, text);
        return h;
    }

    // ================== TOGGLE & SELECTION ==================

    private boolean toggle(String key) {
        switch (key) {
            case "pcos": pcosSelected = !pcosSelected; return pcosSelected;
            case "pcod": pcodSelected = !pcodSelected; return pcodSelected;
            case "thyroid": thyroidSelected = !thyroidSelected; return thyroidSelected;
            case "anemia": anemiaSelected = !anemiaSelected; return anemiaSelected;
        }
        return false;
    }

    private List<String> getSelected() {
        List<String> list = new ArrayList<>();
        if (pcosSelected) list.add("PCOS");
        if (pcodSelected) list.add("PCOD");
        if (thyroidSelected) list.add("Thyroid");
        if (anemiaSelected) list.add("Anemia");
        return list;
    }
}
