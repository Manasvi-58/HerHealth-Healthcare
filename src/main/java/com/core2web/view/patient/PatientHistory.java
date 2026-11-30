

package com.core2web.view.patient;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.time.LocalDate;

public class PatientHistory {

    private final Runnable backCallback;
    private final ScrollPane mainScrollPane;

    // ============ THEME COLORS (Slightly Darker Light Pink BG) ============
    private final String PAGE_BG = "#f4ccd8";        // Thoda dark light pink background
    private final String CARD_BG = "#ffffff";
    private final String PRIMARY_PINK = "#b7135b";
    private final String PRIMARY_HOVER = "#960e49";
    private final String DARK_TEXT = "#170b23";
    private final String MUTED_TEXT = "#7a485c";
    private final String BORDER_COLOR = "#e9b3c3";
    private final String INPUT_BG = "#fdf9fa";

    // Common Card Style
    private final String CARD_STYLE = 
            "-fx-background-color: " + CARD_BG + ";" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 1.5;" +
            "-fx-border-radius: 18;" +
            "-fx-effect: dropshadow(gaussian, rgba(183, 19, 91, 0.08), 16, 0.1, 0, 4);";

    public PatientHistory(Runnable backCallback, String email) {
        this.backCallback = backCallback;
        this.mainScrollPane = new ScrollPane();
        initUI();
    }

    public Node getView() {
        return mainScrollPane;
    }

    private void initUI() {
        mainScrollPane.setFitToWidth(true);
        mainScrollPane.setStyle(
                "-fx-background: " + PAGE_BG + ";" +
                "-fx-background-color: " + PAGE_BG + ";" +
                "-fx-border-color: transparent;"
        );
        mainScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox contentLayout = new VBox(22);
        contentLayout.setPadding(new Insets(30, 45, 45, 45));
        contentLayout.setStyle("-fx-background-color: " + PAGE_BG + ";");

        // 1. Header Section (Back button + Titles + Save CTA)
        contentLayout.getChildren().add(createHeader());

        // 2. Section: Patient Details
        contentLayout.getChildren().add(createPatientDetailsCard());

        // 3. Section: Current Vitals
        contentLayout.getChildren().add(createVitalsCard());

        // 4. Section: Medical History
        contentLayout.getChildren().add(createMedicalHistoryCard());

        // 5. Section: Current Visit & Prescription
        contentLayout.getChildren().add(createCurrentVisitCard());

        // 6. Action Footer
        contentLayout.getChildren().add(createFooterActions());

        mainScrollPane.setContent(contentLayout);
    }

    private HBox createHeader() {
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);

        // Back Button
        Button backBtn = new Button("←");
        backBtn.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: " + DARK_TEXT + ";" +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 50;" +
                "-fx-border-color: " + BORDER_COLOR + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 50;" +
                "-fx-min-width: 44; -fx-min-height: 44;" +
                "-fx-max-width: 44; -fx-max-height: 44;" +
                "-fx-cursor: hand;"
        );
        backBtn.setOnAction(e -> {
            if (backCallback != null) backCallback.run();
        });

        VBox titleBox = new VBox(3);
        Label title = new Label("Patient Medical History");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + DARK_TEXT + ";");

        Label sub = new Label("Comprehensive health record, vitals, medical history & clinical notes.");
        sub.setStyle("-fx-font-size: 13.5px; -fx-text-fill: " + MUTED_TEXT + ";");
        titleBox.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button quickSaveBtn = new Button("💾 Save History");
        quickSaveBtn.setStyle(
                "-fx-background-color: " + PRIMARY_PINK + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 25;" +
                "-fx-padding: 10 24;" +
                "-fx-cursor: hand;"
        );
        quickSaveBtn.setOnAction(e -> showSaveSuccessDialog());

        header.getChildren().addAll(backBtn, titleBox, spacer, quickSaveBtn);
        return header;
    }

    private VBox createPatientDetailsCard() {
        VBox card = createSectionCard("👤", "Patient Details", "Basic identifying information and primary status");

        GridPane grid = createStandardGrid();

        // Row 0
        TextField patientIdField = createTextField("HH-2024-1234");
        patientIdField.setEditable(false);
        patientIdField.setStyle(patientIdField.getStyle() + "-fx-opacity: 0.85; -fx-font-weight: bold;");
        grid.add(createFormField("Patient ID", patientIdField), 0, 0);

        TextField nameField = createTextField("Ananya Sharma");
        grid.add(createFormField("Patient Name", nameField), 1, 0);

        DatePicker dobPicker = createDatePicker(LocalDate.of(1998, 6, 15));
        grid.add(createFormField("Age / DOB", dobPicker), 2, 0);

        // Row 1
        ComboBox<String> genderBox = createComboBox(new String[]{"Female", "Male", "Other"}, "Female");
        grid.add(createFormField("Gender", genderBox), 0, 1);

        ComboBox<String> bloodGroupBox = createComboBox(new String[]{"O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"}, "B+");
        grid.add(createFormField("Blood Group", bloodGroupBox), 1, 1);

        TextField allergiesField = createTextField("Penicillin, Dust pollen");
        grid.add(createFormField("Allergies", allergiesField), 2, 1);

        // Row 2 (Spanned text areas)
        TextArea existingCondField = createTextArea("PCOD (Diagnosed 2022), Mild Migraine", 2);
        grid.add(createFormField("Existing Medical Conditions", existingCondField), 0, 2, 2, 1);

        TextArea currentMedField = createTextArea("Metformin 500mg (OD), Vitamin D3 (Weekly)", 2);
        grid.add(createFormField("Current Medications", currentMedField), 2, 2, 1, 1);

        card.getChildren().add(grid);
        return card;
    }

    private VBox createVitalsCard() {
        VBox card = createSectionCard("🩸", "Current Vitals", "Physical parameters recorded during the recent checkup");

        HBox vitalsRow = new HBox(15);
        vitalsRow.setFillHeight(true);

        vitalsRow.getChildren().addAll(
                createVitalItem("Blood Pressure", "120/80", "mmHg", "🫀"),
                createVitalItem("Pulse Rate", "74", "bpm", "💓"),
                createVitalItem("Temperature", "98.6", "°F", "🌡️"),
                createVitalItem("SpO₂ Level", "99", "%", "💧"),
                createVitalItem("Weight", "58.5", "kg", "⚖️")
        );

        card.getChildren().add(vitalsRow);
        return card;
    }

    private VBox createVitalItem(String labelText, String defaultValue, String unit, String icon) {
        VBox box = new VBox(6);
        box.setStyle(
                "-fx-background-color: " + INPUT_BG + ";" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: " + BORDER_COLOR + ";" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 14;" +
                "-fx-padding: 12 16;"
        );
        box.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(box, Priority.ALWAYS);

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 15px;");
        Label titleLbl = new Label(labelText);
        titleLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED_TEXT + "; -fx-font-weight: bold;");
        topRow.getChildren().addAll(iconLbl, titleLbl);

        HBox valueRow = new HBox(4);
        valueRow.setAlignment(Pos.BASELINE_LEFT);
        TextField valueInput = new TextField(defaultValue);
        valueInput.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: " + DARK_TEXT + ";" +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 0;" +
                "-fx-max-width: 75;"
        );
        Label unitLbl = new Label(unit);
        unitLbl.setStyle("-fx-font-size: 11.5px; -fx-text-fill: " + MUTED_TEXT + ";");
        valueRow.getChildren().addAll(valueInput, unitLbl);

        box.getChildren().addAll(topRow, valueRow);
        return box;
    }

    private VBox createMedicalHistoryCard() {
        VBox card = createSectionCard("📋", "Medical History", "Past medical interventions, diagnosis and genetics");

        GridPane grid = createStandardGrid();

        TextArea prevDiagnoses = createTextArea("• Hypothyroidism (2020) - Resolved\n• Iron Deficiency Anemia (2021)", 3);
        grid.add(createFormField("Previous Diagnoses", prevDiagnoses), 0, 0);

        TextArea prevSurgeries = createTextArea("• Appendectomy (Laparoscopic - 2018)\n• No other major hospitalizations", 3);
        grid.add(createFormField("Previous Surgeries / Hospitalizations", prevSurgeries), 1, 0);

        TextArea familyHistory = createTextArea("• Mother: Type 2 Diabetes, Hypertension\n• Maternal Aunt: PCOS", 3);
        grid.add(createFormField("Family Medical History", familyHistory), 0, 1);

        TextArea prevTreatments = createTextArea("• 6 months Iron supplement therapy (2021)\n• Hormonal therapy (2022 - 2023)", 3);
        grid.add(createFormField("Previous Treatment History", prevTreatments), 1, 1);

        card.getChildren().add(grid);
        return card;
    }

    private VBox createCurrentVisitCard() {
        VBox card = createSectionCard("💊", "Current Visit & Clinical Notes", "Doctor's evaluation and today's consultation details");

        GridPane grid = createStandardGrid();

        TextArea chiefComplaints = createTextArea("Irregular menstrual cycles (42-day cycle), mild pelvic pain and fatigue for 2 weeks.", 2);
        grid.add(createFormField("Chief Complaint / Symptoms", chiefComplaints), 0, 0, 2, 1);

        TextField diagnosisField = createTextField("PCOD management with Mild Hormonal Imbalance");
        grid.add(createFormField("Diagnosis", diagnosisField), 0, 1);

        DatePicker followUpPicker = createDatePicker(LocalDate.now().plusMonths(1));
        grid.add(createFormField("Follow-up Date", followUpPicker), 1, 1);

        TextArea testReports = createTextArea("• Pelvic Ultrasound (USG) - Multiple small follicles noted\n• Serum Ferritin: 18 ng/mL (Low)\n• HbA1c: 5.4% (Normal)", 3);
        grid.add(createFormField("Tests / Investigation Reports", testReports), 0, 2);

        TextArea prescriptionField = createTextArea("1. Tab Metformin 500mg - 1 Tab OD after dinner (30 days)\n2. Tab Ferrous Ascorbate 100mg - 1 Tab OD post lunch\n3. Cap D3 60k - Once weekly for 8 weeks", 3);
        grid.add(createFormField("Current Prescription", prescriptionField), 1, 2);

        TextArea doctorNotes = createTextArea("Patient advised to maintain a low GI diet and 30 mins brisk walking daily. Hydration target: 2.5L/day. Review reports in next follow-up.", 2);
        grid.add(createFormField("Doctor's Notes", doctorNotes), 0, 3, 2, 1);

        card.getChildren().add(grid);
        return card;
    }

    private HBox createFooterActions() {
        HBox footer = new HBox(15);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(10, 0, 10, 0));

        Button cancelBtn = new Button("Discard Changes");
        cancelBtn.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: " + DARK_TEXT + ";" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: " + BORDER_COLOR + ";" +
                "-fx-border-radius: 25;" +
                "-fx-background-radius: 25;" +
                "-fx-padding: 12 28;" +
                "-fx-cursor: hand;"
        );
        cancelBtn.setOnAction(e -> {
            if (backCallback != null) backCallback.run();
        });

        Button saveBtn = new Button("Save & Update Medical History");
        saveBtn.setStyle(
                "-fx-background-color: " + PRIMARY_PINK + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 25;" +
                "-fx-padding: 12 32;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.25), 10, 0, 0, 3);"
        );
        saveBtn.setOnAction(e -> showSaveSuccessDialog());

        footer.getChildren().addAll(cancelBtn, saveBtn);
        return footer;
    }

    private VBox createSectionCard(String icon, String titleText, String subtitleText) {
        VBox card = new VBox(15);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(24, 28, 26, 28));

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 20px;");

        VBox textBox = new VBox(2);
        Label titleLbl = new Label(titleText);
        titleLbl.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + DARK_TEXT + ";");
        Label subLbl = new Label(subtitleText);
        subLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED_TEXT + ";");
        textBox.getChildren().addAll(titleLbl, subLbl);

        header.getChildren().addAll(iconLbl, textBox);
        card.getChildren().add(header);
        return card;
    }

    private GridPane createStandardGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(18);
        grid.setVgap(16);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(33.33);
        col1.setHgrow(Priority.ALWAYS);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(33.33);
        col2.setHgrow(Priority.ALWAYS);

        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(33.33);
        col3.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(col1, col2, col3);
        return grid;
    }

    private VBox createFormField(String labelText, Node inputNode) {
        VBox field = new VBox(6);
        field.setFillWidth(true);

        Label label = new Label(labelText);
        label.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + DARK_TEXT + ";");

        if (inputNode instanceof Region) {
            ((Region) inputNode).setMaxWidth(Double.MAX_VALUE);
        }

        field.getChildren().addAll(label, inputNode);
        return field;
    }

    private TextField createTextField(String value) {
        TextField tf = new TextField(value);
        tf.setStyle(
                "-fx-background-color: " + INPUT_BG + ";" +
                "-fx-border-color: " + BORDER_COLOR + ";" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 9 12;" +
                "-fx-font-size: 13px;" +
                "-fx-text-fill: " + DARK_TEXT + ";"
        );
        return tf;
    }

    private TextArea createTextArea(String value, int prefRows) {
        TextArea ta = new TextArea(value);
        ta.setPrefRowCount(prefRows);
        ta.setWrapText(true);
        ta.setStyle(
                "-fx-background-color: " + INPUT_BG + ";" +
                "-fx-control-inner-background: " + INPUT_BG + ";" +
                "-fx-border-color: " + BORDER_COLOR + ";" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 4;" +
                "-fx-font-size: 13px;" +
                "-fx-text-fill: " + DARK_TEXT + ";"
        );
        return ta;
    }

    private ComboBox<String> createComboBox(String[] options, String defaultVal) {
        ComboBox<String> cb = new ComboBox<>();
        cb.getItems().addAll(options);
        cb.setValue(defaultVal);
        cb.setStyle(
                "-fx-background-color: " + INPUT_BG + ";" +
                "-fx-border-color: " + BORDER_COLOR + ";" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 4 10;" +
                "-fx-font-size: 13px;"
        );
        return cb;
    }
    private DatePicker createDatePicker(LocalDate defaultDate) {
        DatePicker dp = new DatePicker(defaultDate);
        dp.setStyle(
                "-fx-background-color: " + INPUT_BG + ";" +
                "-fx-border-color: " + BORDER_COLOR + ";" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 3 8;" +
                "-fx-font-size: 13px;"
        );
        return dp;
    }

    private void showSaveSuccessDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText("Patient History Saved!");
        alert.setContentText("All patient records, vitals, and visit details have been securely updated.");
        alert.showAndWait();

        if (backCallback != null) {
            backCallback.run();
        }
    }
}
    

