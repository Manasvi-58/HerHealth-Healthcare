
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
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import com.core2web.controller.doctor.DoctorController;
import com.core2web.model.doctor.DoctorDB;
import com.core2web.services.ai_services.SymptomAIService;
import com.core2web.services.ai_services.SymptomAIService.ConditionMatch;
import com.core2web.services.ai_services.SymptomAIService.SymptomAnalysisResult;

public class NotDiagnosedFlow {

    private final String TEXT_DARK = "#2D1F21";
    private final String SECTION_HEADER = "#8B6F75";
    private final String BORDER_COLOR = "#F1D7DC";
    private final String LIGHT_PINK = "#FBE5E8";
    private final String ACCENT_DARK = "#681F35";
    private final String TAKEN_GREEN = "#27AE60";
    private final String WHITE = "#FFFFFF";
    private final String TEXT_COLOR = "#3D1F26";
    private final String INPUT_BG = "#FFF8FA";
    private final String INPUT_BORDER = "#E8C5CD";
    private final String SECTION_BG = "#FFF0F3";

    private final String CARD_STYLE =
        "-fx-background-color: #FFFFFF; -fx-background-radius: 18;" +
        "-fx-border-color: #F1D7DC; -fx-border-width: 1.5; -fx-border-radius: 18;" +
        "-fx-effect: dropshadow(gaussian, rgba(104,31,53,0.08), 15, 0.1, 0, 4);";

    private VBox step3Container;
    private VBox step4Container;
    private List<String> selectedSymptoms = new ArrayList<>();
    private Label countBadge;
    private ScrollPane contentScrollPane;
    private Runnable backToConditions;

    private SymptomAnalysisResult lastResult;

    private Consumer<DoctorDB> onBookAppointment;

    // ✅ Firebase Doctor Controller
    private final DoctorController doctorController = new DoctorController();

    // ✅ cache for filter operations
    private List<DoctorDB> matchedDoctorsCache = new ArrayList<>();

    public NotDiagnosedFlow(ScrollPane contentScrollPane, Runnable backToConditions) {
        this.contentScrollPane = contentScrollPane;
        this.backToConditions = backToConditions;
    }

    // ✅ Setter for Appointment Booking Navigation
    public void setOnBookAppointment(Consumer<DoctorDB> onBookAppointment) {
        this.onBookAppointment = onBookAppointment;
    }

    public VBox getFlow() {
        VBox flow = new VBox(25);
        flow.getChildren().add(createStep2Symptoms());

        step3Container = new VBox(25);
        flow.getChildren().add(step3Container);

        step4Container = new VBox(25);
        flow.getChildren().add(step4Container);

        return flow;
    }

    private VBox createStep2Symptoms() {
        VBox card = new VBox(20);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Step 2 — AI-suggested symptom checklist");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        countBadge = new Label("0 selected");
        countBadge.setStyle(
            "-fx-background-color: " + LIGHT_PINK + "; -fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 5 14; -fx-background-radius: 15;"
        );
        headerRow.getChildren().addAll(title, sp, countBadge);

        Label sub = new Label("Tap everything you are experiencing.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");

        VBox symptomsBox = new VBox(15);
        symptomsBox.getChildren().addAll(buildAllCategories());

        HBox actionRow = new HBox(15);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        Button saveBtn = new Button("✦ Save symptoms & run AI analysis");
        saveBtn.setStyle(
            "-fx-background-color: " + ACCENT_DARK + "; -fx-text-fill: white;" +
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 25;" +
            "-fx-padding: 12 25; -fx-cursor: hand;"
        );

        saveBtn.setOnAction(e -> {
            if (selectedSymptoms.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("No symptoms");
                alert.setHeaderText(null);
                alert.setContentText("Please select at least one symptom.");
                alert.showAndWait();
                return;
            }

            saveBtn.setDisable(true);
            saveBtn.setText("⏳ Analyzing symptoms...");

            step3Container.getChildren().clear();
            step4Container.getChildren().clear();
            step3Container.getChildren().add(createLoadingCard());

            List<String> symptomsSnapshot = new ArrayList<>(selectedSymptoms);

            CompletableFuture.runAsync(() -> {
                SymptomAnalysisResult result = SymptomAIService.analyzeSymptoms(symptomsSnapshot);

                Platform.runLater(() -> {
                    lastResult = result;
                    saveBtn.setDisable(false);
                    saveBtn.setText("✦ Update symptoms & re-run");

                    showStep3Analysis(result);

                    if (contentScrollPane != null) {
                        contentScrollPane.setVvalue(0.45);
                    }
                });
            });
        });

        Label clearBtn = new Label("Clear all");
        clearBtn.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px; -fx-cursor: hand; -fx-underline: true;");
        clearBtn.setCursor(Cursor.HAND);
        clearBtn.setOnMouseClicked(e -> {
            selectedSymptoms.clear();
            countBadge.setText("0 selected");
            symptomsBox.getChildren().clear();
            symptomsBox.getChildren().addAll(buildAllCategories());
        });

        actionRow.getChildren().addAll(saveBtn, clearBtn);
        card.getChildren().addAll(headerRow, sub, symptomsBox, actionRow);
        return card;
    }

    private List<VBox> buildAllCategories() {
        List<VBox> list = new ArrayList<>();
        list.add(createCategory("CYCLE & HORMONAL",
            new String[]{"Irregular periods", "Missed periods", "Very heavy bleeding",
                "Severe period pain", "Excess facial or body hair", "Acne or oily skin", "Difficulty conceiving"}));
        list.add(createCategory("WEIGHT, ENERGY & TEMPERATURE",
            new String[]{"Weight gain", "Difficulty losing weight", "Unexplained weight loss",
                "Fatigue most days", "Weakness", "Feeling unusually cold", "Feeling unusually hot"}));
        list.add(createCategory("SKIN, HAIR & CIRCULATION",
            new String[]{"Hair loss or thinning", "Dry skin", "Pale skin", "Cold hands and feet", "Brittle nails"}));
        list.add(createCategory("HEART, BREATHING & HEAD",
            new String[]{"Dizziness", "Shortness of breath on stairs", "Fast heartbeat", "Frequent headaches"}));
        list.add(createCategory("MOOD, SLEEP & FOCUS",
            new String[]{"Mood swings or low mood", "Anxiety or restlessness", "Difficulty concentrating", "Sleep problems"}));
        return list;
    }

    private VBox createCategory(String name, String[] symptoms) {
        VBox cat = new VBox(10);
        Label catLabel = new Label(name);
        catLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px; -fx-font-weight: bold;");

        FlowPane flow = new FlowPane(8, 8);
        for (String symptom : symptoms) {
            Label chip = new Label(symptom);
            chip.setCursor(Cursor.HAND);
            final boolean[] sel = {false};

            String normal = "-fx-background-color: white; -fx-text-fill: " + TEXT_DARK + ";" +
                "-fx-font-size: 12px; -fx-padding: 7 16; -fx-background-radius: 20;" +
                "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1; -fx-border-radius: 20;";
            String selected = "-fx-background-color: " + ACCENT_DARK + "; -fx-text-fill: white;" +
                "-fx-font-size: 12px; -fx-padding: 7 16; -fx-background-radius: 20;" +
                "-fx-border-color: " + ACCENT_DARK + "; -fx-border-width: 1; -fx-border-radius: 20;";

            chip.setStyle(normal);
            chip.setOnMouseClicked(e -> {
                sel[0] = !sel[0];
                if (sel[0]) {
                    chip.setStyle(selected);
                    chip.setText("✓ " + symptom);
                    selectedSymptoms.add(symptom);
                } else {
                    chip.setStyle(normal);
                    chip.setText(symptom);
                    selectedSymptoms.remove(symptom);
                }
                countBadge.setText(selectedSymptoms.size() + " selected");
            });
            flow.getChildren().add(chip);
        }

        cat.getChildren().addAll(catLabel, flow);
        return cat;
    }

    private VBox createLoadingCard() {
        VBox card = new VBox(20);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(40));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setAlignment(Pos.CENTER);

        ProgressIndicator progress = new ProgressIndicator();
        progress.setPrefSize(50, 50);
        progress.setStyle("-fx-accent: " + ACCENT_DARK + ";");

        Label loading = new Label("🧠 AI is analyzing your symptoms...");
        loading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label sub = new Label("Calculating risk probabilities and matching patterns...");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");

        card.getChildren().addAll(progress, loading, sub);
        return card;
    }

    private void showStep3Analysis(SymptomAnalysisResult result) {
        step3Container.getChildren().clear();
        step4Container.getChildren().clear();

        VBox card = new VBox(20);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Step 3 — AI symptom analysis");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        String riskColor = TAKEN_GREEN;
        String riskBg = "#E8F5E9";
        String risk = result.overallRisk == null ? "Low Risk" : result.overallRisk;
        if (risk.toLowerCase().contains("moderate")) {
            riskColor = "#E67E22";
            riskBg = "#FDF2E9";
        } else if (risk.toLowerCase().contains("high")) {
            riskColor = "#E74C3C";
            riskBg = "#FDEDEC";
        }

        Label riskBadge = new Label(risk);
        riskBadge.setStyle(
            "-fx-background-color: " + riskBg + "; -fx-text-fill: " + riskColor + ";" +
            "-fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 5 14; -fx-background-radius: 15;"
        );
        header.getChildren().addAll(title, sp, riskBadge);

        Label sub = new Label("Based on your symptom pattern, weighted against the conditions HerHealth supports.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        sub.setWrapText(true);

        card.getChildren().addAll(header, sub);

        if (result.fromFallback) {
            Label notice = new Label("ℹ Showing cached analysis. Check API key/model if this keeps appearing.");
            notice.setStyle(
                "-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px;" +
                "-fx-padding: 8 12; -fx-background-color: #F8F8F8; -fx-background-radius: 8;"
            );
            card.getChildren().add(notice);
        }

        List<ConditionMatch> matches = new ArrayList<>();
        matches.add(new ConditionMatch("PCOS", result.pcosPct, result.pcosSym));
        matches.add(new ConditionMatch("PCOD", result.pcodPct, result.pcodSym));
        matches.add(new ConditionMatch("Thyroid disorder", result.thyroidPct, result.thyroidSym));
        matches.add(new ConditionMatch("Anemia / iron deficiency", result.anemiaPct, result.anemiaSym));
        Collections.sort(matches);

        boolean isFirst = true;
        for (ConditionMatch match : matches) {
            String displayName = isFirst ? ("Most likely: " + match.name) : match.name;
            card.getChildren().add(createAnalysisBar(displayName, match.percent, match.symptoms));
            isFirst = false;
        }

        HBox bottomRow = new HBox(30);

        VBox leftBox = new VBox(10);
        HBox.setHgrow(leftBox, Priority.ALWAYS);
        leftBox.getChildren().add(makeLabel("RECOMMENDED NEXT STEPS"));
        for (String step : result.nextSteps) {
            leftBox.getChildren().add(makeCheck(step));
        }

        VBox rightBox = new VBox(10);
        HBox.setHgrow(rightBox, Priority.ALWAYS);
        rightBox.getChildren().add(makeLabel("SUGGESTED SPECIALISTS"));
        FlowPane specFlow = new FlowPane(8, 8);
        for (String spec : result.specialists) {
            specFlow.getChildren().add(makeBadge(spec));
        }
        rightBox.getChildren().add(specFlow);

        Button findDocBtn = new Button("🔍 Find a doctor for this problem");
        findDocBtn.setStyle(
            "-fx-background-color: " + ACCENT_DARK + "; -fx-text-fill: white;" +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 25;" +
            "-fx-padding: 10 20; -fx-cursor: hand;"
        );
        // ✅ Opens Firebase real-time ALL registered doctors (no AI-condition filter)
        findDocBtn.setOnAction(e -> showAllRegisteredDoctorsSection());
        rightBox.getChildren().add(findDocBtn);

        bottomRow.getChildren().addAll(leftBox, rightBox);

        HBox warn = new HBox(10);
        warn.setAlignment(Pos.CENTER_LEFT);
        warn.setPadding(new Insets(12, 15, 12, 15));
        warn.setStyle(
            "-fx-background-color: #FFF4E5; -fx-background-radius: 10;" +
            "-fx-border-color: #F5D5A0; -fx-border-width: 1; -fx-border-radius: 10;"
        );
        Label warnIcon = new Label("⚠");
        warnIcon.setStyle("-fx-font-size: 16px;");
        Label warnText = new Label("This is a preliminary risk assessment and not a confirmed medical diagnosis.");
        warnText.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 12px;");
        warn.getChildren().addAll(warnIcon, warnText);

        card.getChildren().addAll(bottomRow, warn);
        step3Container.getChildren().add(card);
    }

    private VBox createAnalysisBar(String name, int pct, String symptoms) {
        VBox box = new VBox(8);
        box.setStyle(
            "-fx-background-color: #FDF7F9; -fx-background-radius: 12;" +
            "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1; -fx-border-radius: 12;"
        );
        box.setPadding(new Insets(15));

        HBox top = new HBox();
        Label n = new Label(name);
        n.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label p = new Label(pct + "% match");
        p.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        top.getChildren().addAll(n, sp, p);

        StackPane barBg = new StackPane();
        barBg.setMinHeight(6);
        barBg.setMaxHeight(6);
        barBg.setStyle("-fx-background-color: #F0E0E5; -fx-background-radius: 5;");
        Region fill = new Region();
        fill.setMinHeight(6);
        fill.setMaxHeight(6);
        double width = 600.0 * Math.max(0, Math.min(100, pct)) / 100.0;
        fill.setPrefWidth(width);
        fill.setMaxWidth(width);
        fill.setStyle("-fx-background-color: " + ACCENT_DARK + "; -fx-background-radius: 5;");
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);
        barBg.getChildren().add(fill);

        String symText = (symptoms == null || symptoms.isBlank())
            ? "No matching symptoms"
            : "Matching symptoms: " + symptoms;
        Label sym = new Label(symText);
        sym.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");

        box.getChildren().addAll(top, barBg, sym);
        return box;
    }

    private void showAllRegisteredDoctorsSection() {
        step4Container.getChildren().clear();

        // ---- Header Card ----
        VBox headerCard = new VBox(10);
        headerCard.setStyle(CARD_STYLE);
        headerCard.setPadding(new Insets(25));
        headerCard.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("👩‍⚕️ Doctors Matched to Your Problem");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_DARK + ";");

        Label sub = new Label("Browse all verified doctors. Use specialization and city filters to refine results.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        sub.setWrapText(true);

        headerCard.getChildren().addAll(title, sub);

        // ---- Filter Section ----
        VBox filterSection = createDoctorFilterSection();

        // ---- Result count label ----
        Label resultCountLabel = new Label("Loading doctors...");
        resultCountLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + TEXT_COLOR + "; -fx-font-weight: bold;");
        HBox resultBar = new HBox(resultCountLabel);
        resultBar.setPadding(new Insets(10, 0, 5, 0));

        // ---- Loading indicator ----
        ProgressIndicator loadingIndicator = new ProgressIndicator();
        loadingIndicator.setPrefSize(60, 60);
        loadingIndicator.setStyle("-fx-progress-color: " + ACCENT_DARK + ";");
        VBox loadingBox = new VBox(10, loadingIndicator, new Label("Fetching doctors from database..."));
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.setPadding(new Insets(30));

        // ---- Doctor cards container ----
        FlowPane doctorCardsContainer = new FlowPane();
        doctorCardsContainer.setHgap(20);
        doctorCardsContainer.setVgap(20);
        doctorCardsContainer.setAlignment(Pos.TOP_LEFT);

        VBox wrapper = new VBox(15, headerCard, filterSection, resultBar, loadingBox, doctorCardsContainer);
        wrapper.setMaxWidth(Double.MAX_VALUE);

        step4Container.getChildren().add(wrapper);

        wireFilters(filterSection, doctorCardsContainer, resultCountLabel, loadingBox, wrapper);
        loadAllDoctors(doctorCardsContainer, resultCountLabel, loadingBox, filterSection);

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

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setId("refreshBtn");
        refreshBtn.setPrefHeight(40);
        refreshBtn.setStyle(
            "-fx-background-color: " + ACCENT_DARK + "; -fx-text-fill: white; -fx-font-size: 13px; " +
            "-fx-font-weight: bold; -fx-background-radius: 20; -fx-cursor: hand;"
        );

        HBox filterRow = new HBox(15, specializationFilter, cityFilter, resetBtn, refreshBtn);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        section.getChildren().addAll(filterTitle, searchField, filterRow);
        return section;
    }

    private void wireFilters(VBox filterSection,
                             FlowPane doctorCardsContainer,
                             Label resultCountLabel,
                             VBox loadingBoxRef,
                             VBox wrapper) {

        TextField searchField = (TextField) filterSection.lookup("#searchField");
        @SuppressWarnings("unchecked")
        ComboBox<String> specFilter = (ComboBox<String>) filterSection.lookup("#specFilter");
        @SuppressWarnings("unchecked")
        ComboBox<String> cityFilter = (ComboBox<String>) filterSection.lookup("#cityFilter");
        Button resetBtn = (Button) filterSection.lookup("#resetBtn");
        Button refreshBtn = (Button) filterSection.lookup("#refreshBtn");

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
                            !doc.getSpecialization().trim().equalsIgnoreCase(selectedSpec)) return false;
                    }
                    if (selectedCity != null && !selectedCity.equals("All Cities")) {
                        if (doc.getCity() == null ||
                            !doc.getCity().trim().equalsIgnoreCase(selectedCity)) return false;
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

        refreshBtn.setOnAction(e -> {
            doctorCardsContainer.getChildren().clear();
            resultCountLabel.setText("Refreshing doctors...");

            ProgressIndicator pi = new ProgressIndicator();
            pi.setPrefSize(50, 50);
            pi.setStyle("-fx-progress-color: " + ACCENT_DARK + ";");
            VBox freshLoadingBox = new VBox(10, pi, new Label("Refreshing doctors from database..."));
            freshLoadingBox.setAlignment(Pos.CENTER);
            freshLoadingBox.setPadding(new Insets(30));

            int idx = wrapper.getChildren().indexOf(doctorCardsContainer);
            if (idx >= 0) {
                wrapper.getChildren().add(idx, freshLoadingBox);
            } else {
                wrapper.getChildren().add(freshLoadingBox);
            }

            searchField.clear();
            specFilter.setValue("All Specializations");
            cityFilter.setValue("All Cities");

            loadAllDoctors(doctorCardsContainer, resultCountLabel, freshLoadingBox, filterSection);
        });
    }

    private void loadAllDoctors(FlowPane doctorCardsContainer,
                                Label resultCountLabel,
                                VBox loadingBox,
                                VBox filterSection) {

        Thread fetchThread = new Thread(() -> {
            List<DoctorDB> doctors = new ArrayList<>();
            try {
                doctors = doctorController.getAllDoctors();

                if (doctors != null) {
                    doctors = doctors.stream()
                        .filter(d -> d != null && d.getFullName() != null
                            && !d.getFullName().trim().isEmpty()
                            && (d.getEmail() == null || !d.getEmail().equalsIgnoreCase("DoctorCounter")))
                        .collect(Collectors.toList());
                }
            } catch (Exception ex) {
                System.err.println("❌ Error fetching doctors: " + ex.getMessage());
                ex.printStackTrace();
            }

            final List<DoctorDB> finalDoctors = doctors != null ? doctors : new ArrayList<>();

            Platform.runLater(() -> {
                matchedDoctorsCache.clear();
                matchedDoctorsCache.addAll(finalDoctors);

                populateFilterDropdowns(filterSection, finalDoctors);

                if (loadingBox != null && loadingBox.getParent() instanceof VBox parentBox) {
                    parentBox.getChildren().remove(loadingBox);
                }

                renderDoctorCards(finalDoctors, doctorCardsContainer, resultCountLabel);
            });
        });
        fetchThread.setDaemon(true);
        fetchThread.start();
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
            resultCountLabel.setText("Showing 0 doctor(s)");
            Label noResult = new Label("😔 No doctors found. Try resetting filters or refreshing.");
            noResult.setStyle("-fx-font-size: 14px; -fx-text-fill: " + SECTION_HEADER + "; -fx-padding: 30;");
            container.getChildren().add(noResult);
            return;
        }

        resultCountLabel.setText("Showing " + doctors.size() + " doctor(s)");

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

    private Label makeLabel(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 10 0 5 0;");
        return l;
    }

    private HBox makeCheck(String t) {
        HBox h = new HBox(10);
        h.setAlignment(Pos.CENTER_LEFT);
        Label c = new Label("✓");
        c.setStyle("-fx-text-fill: " + TAKEN_GREEN + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        Label l = new Label(t);
        l.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px;");
        l.setWrapText(true);
        h.getChildren().addAll(c, l);
        return h;
    }

    private Label makeBadge(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-background-color: " + LIGHT_PINK + "; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 12px; -fx-padding: 6 14; -fx-background-radius: 15;");
        return l;
    }
}
