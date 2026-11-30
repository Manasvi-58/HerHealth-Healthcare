package com.core2web.view;
import com.core2web.controller.doctor.DoctorController;
import com.core2web.controller.doctor.AuthController;
import com.core2web.controller.ImageUploadController;
import com.core2web.dao.user.UserDao;
import com.core2web.model.doctor.DoctorDB;
import javafx.animation.Animation;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DoctorRegistrationPage {

    private static final String DARK         = "#681F35";
    private static final String TEXT         = "#3D1F26";
    private static final String WHITE        = "#FFFFFF";
    private static final String LIGHT_PINK   = "#FBE5E8";
    private static final String BORDER       = "#F1D7DC";
    private static final String CARD         = "#FFFDFC";
    private static final String INPUT_BG     = "#FFF8FA";
    private static final String INPUT_BORDER = "#E8C5CD";
    private static final String SECTION_BG   = "#FFF0F3";

    private static final String COMBO_STYLE =
        "-fx-background-color: " + INPUT_BG +
        "; -fx-background-radius: 22; -fx-border-color: " + INPUT_BORDER +
        "; -fx-border-width: 1.5; -fx-border-radius: 22;" +
        " -fx-padding: 0 18; -fx-font-size: 14px; -fx-text-fill: " + TEXT + ";";

    private static final String DOC_BTN_SECONDARY =
        "-fx-background-color: " + INPUT_BG + "; -fx-background-radius: 20;" +
        " -fx-border-color: " + INPUT_BORDER + "; -fx-border-width: 1.5; -fx-border-radius: 20;" +
        " -fx-padding: 9 18; -fx-font-size: 13px; -fx-font-weight: bold;" +
        " -fx-text-fill: " + DARK + "; -fx-cursor: hand;";

    private static final String DOC_BTN_PRIMARY =
        "-fx-background-color: " + DARK + "; -fx-text-fill: white;" +
        " -fx-background-radius: 20; -fx-padding: 9 18; -fx-font-size: 13px;" +
        " -fx-font-weight: bold; -fx-cursor: hand;";

    private static final String DOC_PILL_PENDING =
        "-fx-background-color: #FFF1E6; -fx-text-fill: #C77700;" +
        " -fx-background-radius: 15; -fx-padding: 4 12;" +
        " -fx-font-size: 11px; -fx-font-weight: bold;";

    private static final String DOC_PILL_OK =
        "-fx-background-color: #E9F7EC; -fx-text-fill: #2E7D32;" +
        " -fx-background-radius: 15; -fx-padding: 4 12;" +
        " -fx-font-size: 11px; -fx-font-weight: bold;";

    // ✅ FIXED 4 REQUIRED DOCUMENTS
    private static final List<String> REQUIRED_DOCUMENTS = Arrays.asList(
        "Medical License",
        "Degree Certificate",
        "ID Proof",
        "Counselling Registration"
    );

    // ✅ SPECIALIZATION OPTIONS
    private static final List<String> SPECIALIZATION_OPTIONS = Arrays.asList(
        "Gynecologist",
        "Endocrinologist",
        "General Physician",
        "Dermatologist"
    );

    // ✅ QUALIFICATION OPTIONS
    private static final List<String> QUALIFICATION_OPTIONS = Arrays.asList(
        "MBBS",
        "MS",
        "DGO",
        "MD",
        "DM"
    );

    private Runnable onBack;
    private Runnable onRegisterSuccess;

    private Button registerBtn;

    private final DoctorController doctorController = new DoctorController();
    private final AuthController authController = new AuthController();
    private final UserDao userDao = new UserDao();
    private final ImageUploadController uploadController = new ImageUploadController();

    private VBox clinicSection;
    private VBox hospitalSection;
    private ComboBox<String> typeCombo;

    private ComboBox<String> genderCombo;
    private ComboBox<String> specCombo;      // ✅ NEW
    private ComboBox<String> qualCombo;      // ✅ NEW
    private VBox consultFeeGroup;
    private ComboBox<String> consultModeCombo;

    private VBox hospitalDeptGroup;
    private VBox hospitalDesigGroup;

    private VBox clinicNameGroup;
    private VBox clinicPhoneGroup;
    private VBox clinicAddressGroup;
    private VBox clinicTimingsGroup;

    private VBox hospitalEntries;
    private final List<VBox> hospitalEntryList = new ArrayList<>();
    private final List<Label> hospitalHeaderList = new ArrayList<>();

    private VBox documentEntries;
    private final List<DocumentEntryView> documentEntryList = new ArrayList<>();

    private static class DocumentEntryView {
        VBox entry;
        Label titleLabel;
        Label statusPill;
        String docName;       // ✅ fixed document name
        Label fileStatusLabel;
        Button selectButton;
        Button uploadButton;
        Button viewButton;
        Button reuploadButton;
    }

    private static class DocState {
        File file;
        String name;
        String url;
        String type;
        boolean uploaded;
    }

    public Scene getScene(Runnable onBack, Runnable onRegisterSuccess) {
        this.onBack            = onBack;
        this.onRegisterSuccess = onRegisterSuccess;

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

        Button backButton = new Button("←");
        backButton.setStyle(getBackButtonStyle(false));
        backButton.setOnMouseEntered(e -> backButton.setStyle(getBackButtonStyle(true)));
        backButton.setOnMouseExited(e  -> backButton.setStyle(getBackButtonStyle(false)));
        backButton.setOnAction(e -> { if (onBack != null) onBack.run(); });

        HBox topBar = new HBox(backButton);
        topBar.setPadding(new Insets(25, 0, 0, 40));
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label pageTitle = new Label("Doctor Registration");
        pageTitle.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        Label pageSubTitle = new Label("Fill in your details to register as a Doctor on HerHealth Platform");
        pageSubTitle.setStyle("-fx-font-size: 15px; -fx-text-fill: " + TEXT + ";");
        VBox titleBox = new VBox(5, pageTitle, pageSubTitle);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(10, 0, 20, 0));

        VBox formCard = createDoctorFormCard();

        VBox centerContent = new VBox(0, titleBox, formCard);
        centerContent.setAlignment(Pos.TOP_CENTER);
        centerContent.setPadding(new Insets(0, 80, 60, 80));

        VBox fullLayout = new VBox(topBar, centerContent);
        VBox.setVgrow(centerContent, Priority.ALWAYS);

        rootStack.getChildren().add(fullLayout);
        scrollPane.setContent(rootStack);
        root.setCenter(scrollPane);

        return new Scene(root, 1600, 900);
    }

    private VBox createDoctorFormCard() {
        VBox card = new VBox(25);
        card.setAlignment(Pos.TOP_LEFT);
        card.setMaxWidth(1100);
        card.setPadding(new Insets(40));
        card.setStyle(
            "-fx-background-color: " + CARD + ";" +
            "-fx-background-radius: 30;" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 30;" +
            "-fx-border-width: 1.5;" +
            "-fx-effect: dropshadow(gaussian, rgba(104,31,53,0.25), 50, 0.2, 0, 15);"
        );

        // 1. PERSONAL INFORMATION
        VBox section1 = createSectionBox("👤  Personal Information");
        GridPane grid1 = createGrid();
        VBox fullNameField  = createFieldGroup("Full Name",     "Dr. Full Name",       false);
        VBox emailField     = createFieldGroup("Email Address", "doctor@email.com",    false);
        VBox phoneField     = createFieldGroup("Phone Number",  "+91 98765 43210",     false);

        // ✅ SPECIALIZATION COMBO (replaces text field)
        VBox specGroup = new VBox(5);
        Label specLbl = new Label("Specialization");
        specLbl.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        specCombo = new ComboBox<>();
        specCombo.getItems().addAll(SPECIALIZATION_OPTIONS);
        specCombo.setPromptText("Select specialization");
        specCombo.setPrefHeight(50);
        specCombo.setMaxWidth(Double.MAX_VALUE);
        specCombo.setStyle(COMBO_STYLE);
        specGroup.getChildren().addAll(specLbl, specCombo);

        grid1.add(fullNameField,  0, 0);
        grid1.add(emailField,     1, 0);
        grid1.add(phoneField,     0, 1);
        grid1.add(specGroup,      1, 1);

        VBox genderGroup = new VBox(5);
        Label genderLbl = new Label("Gender");
        genderLbl.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        genderCombo = new ComboBox<>();
        genderCombo.getItems().addAll("Female", "Male", "Other");
        genderCombo.setPromptText("Select gender");
        genderCombo.setPrefHeight(50);
        genderCombo.setMaxWidth(300);
        genderCombo.setStyle(COMBO_STYLE);
        genderGroup.getChildren().addAll(genderLbl, genderCombo);
        grid1.add(genderGroup, 0, 2);

        section1.getChildren().add(grid1);

        // 2. PROFESSIONAL INFORMATION
        VBox section2 = createSectionBox("🏥  Professional Information");
        GridPane grid2 = createGrid();

        // ✅ QUALIFICATION COMBO (replaces text field)
        VBox qualGroup = new VBox(5);
        Label qualLbl = new Label("Qualification");
        qualLbl.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        qualCombo = new ComboBox<>();
        qualCombo.getItems().addAll(QUALIFICATION_OPTIONS);
        qualCombo.setPromptText("Select qualification");
        qualCombo.setPrefHeight(50);
        qualCombo.setMaxWidth(Double.MAX_VALUE);
        qualCombo.setStyle(COMBO_STYLE);
        qualGroup.getChildren().addAll(qualLbl, qualCombo);

        VBox medRegField     = createFieldGroup("Medical Registration No", "MCI-XXXX-XXXX",                false);
        VBox expField        = createFieldGroup("Experience (Years)",      "e.g. 10",                      false);

        grid2.add(qualGroup,    0, 0);
        grid2.add(medRegField,  1, 0);
        grid2.add(expField,     0, 1);

        consultFeeGroup = createFieldGroup("Consultation Fee (₹)", "e.g. 500", false);
        grid2.add(consultFeeGroup, 1, 1);

        VBox modeGroup = new VBox(5);
        Label modeLbl = new Label("Consultation Mode");
        modeLbl.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        consultModeCombo = new ComboBox<>();
        consultModeCombo.getItems().addAll("In person", "Video consultation", "Both");
        consultModeCombo.setValue("Both");
        consultModeCombo.setPrefHeight(50);
        consultModeCombo.setMaxWidth(300);
        consultModeCombo.setStyle(COMBO_STYLE);
        modeGroup.getChildren().addAll(modeLbl, consultModeCombo);
        grid2.add(modeGroup, 1, 2);

        VBox typeGroup = new VBox(5);
        Label typeLbl = new Label("Workplace Type");
        typeLbl.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Clinic", "Hospital", "Both");
        typeCombo.setValue("Both");
        typeCombo.setPrefHeight(50);
        typeCombo.setMaxWidth(300);
        typeCombo.setStyle(COMBO_STYLE);
        typeCombo.setOnAction(e -> updateWorkplaceVisibility());
        typeGroup.getChildren().addAll(typeLbl, typeCombo);
        grid2.add(typeGroup, 0, 2);
        section2.getChildren().add(grid2);

        clinicSection = createClinicSection();
        hospitalSection = createHospitalSection();

        updateWorkplaceVisibility();

        VBox documentsSection = createDocumentsSection();

        // 3. LOCATION & ABOUT
        VBox section3 = createSectionBox("📍  Location & About");
        GridPane grid3 = createGrid();
        VBox cityField    = createFieldGroup("City", "Enter your city", false);
        grid3.add(cityField, 0, 0);
        VBox aboutGroup = createTextAreaGroup("About Doctor", "Tell patients about yourself, your expertise and approach...");
        section3.getChildren().addAll(grid3, aboutGroup);

        // 4. SECURITY
        VBox section4 = createSectionBox("🔒  Security");
        GridPane grid4 = createGrid();
        VBox passField    = createFieldGroup("Password",         "Create strong password", true);
        VBox confirmPass  = createFieldGroup("Confirm Password", "Re-enter password",      true);
        grid4.add(passField,   0, 0);
        grid4.add(confirmPass, 1, 0);
        section4.getChildren().add(grid4);

        CheckBox termsCheck = new CheckBox("I agree to the Terms & Conditions and Privacy Policy of HerHealth");
        termsCheck.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 13px;");

        registerBtn = createSubmitButton("✓  Register as Doctor");
        registerBtn.setMaxWidth(400);

        registerBtn.setOnAction(e -> {
            handleDoctorRegister(
                getTextFromGroup(fullNameField), getTextFromGroup(emailField), getTextFromGroup(phoneField),
                specCombo.getValue() == null ? "" : specCombo.getValue(),
                qualCombo.getValue() == null ? "" : qualCombo.getValue(),
                getTextFromGroup(medRegField),
                getTextFromGroup(expField), getTextFromGroup(cityField),
                getAreaFromGroup(aboutGroup),
                getTextFromGroup(passField),
                getTextFromGroup(confirmPass), termsCheck.isSelected()
            );
        });

        HBox btnBox = new HBox(registerBtn);
        btnBox.setAlignment(Pos.CENTER);

        card.getChildren().addAll(
            section1,
            section2,
            clinicSection,
            hospitalSection,
            documentsSection,
            section3,
            section4,
            termsCheck,
            btnBox
        );
        return card;
    }

    private void updateWorkplaceVisibility() {
        String type = (typeCombo == null || typeCombo.getValue() == null) ? "Both" : typeCombo.getValue();
        boolean showClinic = type.equals("Clinic") || type.equals("Both");
        boolean showHospital = type.equals("Hospital") || type.equals("Both");

        clinicSection.setVisible(showClinic);
        clinicSection.setManaged(showClinic);
        hospitalSection.setVisible(showHospital);
        hospitalSection.setManaged(showHospital);
    }

    private VBox createClinicSection() {
        VBox section = createSectionBox("🩺  Clinic Details");
        GridPane grid = createGrid();

        clinicNameGroup    = createFieldGroup("Clinic Name", "Enter clinic name", false);
        clinicPhoneGroup   = createFieldGroup("Phone",       "+91 98765 43210",   false);
        clinicAddressGroup = createFieldGroup("Clinic Address", "Enter full clinic address", false);
        clinicTimingsGroup = createFieldGroup("Timings",     "Mon-Sat, 10:00 AM - 6:00 PM", false);

        grid.add(clinicNameGroup,    0, 0);
        grid.add(clinicPhoneGroup,   1, 0);
        grid.add(clinicAddressGroup, 0, 1);
        GridPane.setColumnSpan(clinicAddressGroup, 2);
        grid.add(clinicTimingsGroup, 0, 2);
        GridPane.setColumnSpan(clinicTimingsGroup, 2);

        section.getChildren().add(grid);
        return section;
    }

    private VBox createHospitalSection() {
        VBox section = createSectionBox("🏥  Hospital Details");

        GridPane hospTopGrid = createGrid();
        hospitalDeptGroup  = createFieldGroup("Hospital Department", "e.g. Gynecology, Obstetrics", false);
        hospitalDesigGroup = createFieldGroup("Hospital Designation", "e.g. Senior Consultant, HOD", false);
        hospTopGrid.add(hospitalDeptGroup,  0, 0);
        hospTopGrid.add(hospitalDesigGroup, 1, 0);

        hospitalEntries = new VBox(15);
        hospitalEntries.getChildren().add(createHospitalEntry());

        Button addHospitalButton = new Button("+ Add Hospital");
        addHospitalButton.setStyle(
            "-fx-background-color: " + INPUT_BG +
            "; -fx-background-radius: 20; -fx-border-color: " + INPUT_BORDER +
            "; -fx-border-width: 1.5; -fx-border-radius: 20;" +
            " -fx-padding: 10 18; -fx-font-size: 13px; -fx-font-weight: bold;" +
            " -fx-text-fill: " + DARK + "; -fx-cursor: hand;");
        addHospitalButton.setAlignment(Pos.CENTER_LEFT);
        addHospitalButton.setOnAction(e ->
                hospitalEntries.getChildren().add(createHospitalEntry()));

        section.getChildren().addAll(hospTopGrid, hospitalEntries, addHospitalButton);
        return section;
    }

    private VBox createHospitalEntry() {
        VBox entry = new VBox(12);
        entry.setPadding(new Insets(15));
        entry.setStyle(
            "-fx-background-color: " + WHITE + ";" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 14;" +
            "-fx-border-width: 1;");

        boolean isFirstHospital = hospitalEntryList.isEmpty();

        Label header = new Label("Hospital " + (hospitalEntryList.size() + 1));
        header.setStyle("-fx-text-fill: " + DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox headerRow = new HBox(10, header, headerSpacer);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        if (!isFirstHospital) {
            Button removeButton = new Button("Remove");
            removeButton.setStyle(
                "-fx-background-color: #fdeaea;" +
                "; -fx-background-radius: 15; -fx-text-fill: #d9534f;" +
                " -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 7 14;" +
                " -fx-cursor: hand;");
            removeButton.setOnAction(e -> removeHospitalEntry(entry, header));
            headerRow.getChildren().add(removeButton);
        }

        GridPane grid = createGrid();
        VBox hospitalNameField    = createFieldGroup("Hospital Name", "Enter hospital name", false);
        VBox hospitalPhoneField   = createFieldGroup("Phone",         "+91 98765 43210",     false);
        VBox hospitalAddressField = createFieldGroup("Hospital Address", "Enter full hospital address", false);
        VBox hospitalTimingsField = createFieldGroup("Timings",       "Mon-Sat, 9:00 AM - 5:00 PM", false);

        grid.add(hospitalNameField,    0, 0);
        grid.add(hospitalPhoneField,   1, 0);
        grid.add(hospitalAddressField, 0, 1);
        GridPane.setColumnSpan(hospitalAddressField, 2);
        grid.add(hospitalTimingsField, 0, 2);
        GridPane.setColumnSpan(hospitalTimingsField, 2);

        entry.getChildren().addAll(headerRow, grid);

        hospitalEntryList.add(entry);
        hospitalHeaderList.add(header);

        return entry;
    }

    private void removeHospitalEntry(VBox entry, Label header) {
        hospitalEntryList.remove(entry);
        hospitalHeaderList.remove(header);
        hospitalEntries.getChildren().remove(entry);

        for (int i = 0; i < hospitalHeaderList.size(); i++) {
            hospitalHeaderList.get(i).setText("Hospital " + (i + 1));
        }
    }

    private VBox createDocumentsSection() {
        VBox section = createSectionBox("📄  Verified Documents (All 4 Required)");

        Label hint = new Label(
            "Upload all 4 required documents below. " +
            "For each: 1) Select Document  →  2) Upload Document. " +
            "All 4 documents are MANDATORY for registration.");
        hint.setWrapText(true);
        hint.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 13px;");

        documentEntries = new VBox(15);

        // ✅ Create fixed 4 document entries
        for (String docName : REQUIRED_DOCUMENTS) {
            DocumentEntryView view = createDocumentEntry(docName);
            documentEntries.getChildren().add(view.entry);
        }

        section.getChildren().addAll(hint, documentEntries);
        return section;
    }

    private DocumentEntryView createDocumentEntry(String fixedDocName) {
        DocumentEntryView view = new DocumentEntryView();
        view.docName = fixedDocName;

        VBox entry = new VBox(12);
        entry.setPadding(new Insets(15));
        entry.setStyle(
            "-fx-background-color: " + WHITE + ";" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 14;" +
            "-fx-border-width: 1;");

        // ✅ Fixed title showing document name
        view.titleLabel = new Label(fixedDocName + "  *");
        view.titleLabel.setStyle("-fx-text-fill: " + DARK + "; -fx-font-size: 15px; -fx-font-weight: bold;");

        view.statusPill = new Label("Required");
        view.statusPill.setStyle(DOC_PILL_PENDING);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox headerRow = new HBox(10, view.titleLabel, view.statusPill, headerSpacer);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        view.fileStatusLabel = new Label("No file selected");
        view.fileStatusLabel.setWrapText(true);
        view.fileStatusLabel.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 12px;");

        view.selectButton = new Button("Select Document");
        view.selectButton.setStyle(DOC_BTN_SECONDARY);
        view.selectButton.setOnAction(e -> handleSelectDocument(view));

        view.uploadButton = new Button("Upload Document");
        view.uploadButton.setStyle(DOC_BTN_PRIMARY);
        view.uploadButton.setDisable(true);

        view.viewButton = new Button("View Document");
        view.viewButton.setStyle(DOC_BTN_SECONDARY);
        view.viewButton.setVisible(false);
        view.viewButton.setManaged(false);

        view.reuploadButton = new Button("Re-upload Document");
        view.reuploadButton.setStyle(DOC_BTN_PRIMARY);
        view.reuploadButton.setVisible(false);
        view.reuploadButton.setManaged(false);

        view.uploadButton.setOnAction(e -> handleUploadDocument(view));
        view.viewButton.setOnAction(e -> handleViewDocument(view));
        view.reuploadButton.setOnAction(e -> handleReuploadDocument(view));

        HBox buttonRow = new HBox(10,
                view.selectButton, view.uploadButton,
                view.viewButton, view.reuploadButton);
        buttonRow.setAlignment(Pos.CENTER_LEFT);

        entry.getChildren().addAll(headerRow, view.fileStatusLabel, buttonRow);

        view.entry = entry;
        documentEntryList.add(view);

        return view;
    }

    private void updateDocButtons(DocumentEntryView view) {
        DocState st = (DocState) view.entry.getUserData();
        boolean hasFile  = st != null && st.file != null;
        boolean uploaded = st != null && st.uploaded;

        view.selectButton.setVisible(!uploaded);
        view.selectButton.setManaged(!uploaded);
        view.uploadButton.setVisible(!uploaded);
        view.uploadButton.setManaged(!uploaded);
        view.uploadButton.setDisable(!hasFile);

        view.viewButton.setVisible(uploaded);
        view.viewButton.setManaged(uploaded);
        view.reuploadButton.setVisible(uploaded);
        view.reuploadButton.setManaged(uploaded);
    }

    private void setDocPill(Label pill, String text, boolean uploaded) {
        pill.setText(text);
        pill.setStyle(uploaded ? DOC_PILL_OK : DOC_PILL_PENDING);
    }

    private void handleSelectDocument(DocumentEntryView view) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select " + view.docName);
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Document Files", "*.pdf", "*.png", "*.jpg", "*.jpeg"));
        File file = chooser.showOpenDialog(null);
        if (file == null) return;

        DocState st = new DocState();
        st.file = file;
        view.entry.setUserData(st);

        view.fileStatusLabel.setText(
                "Selected: " + file.getName() + "  —  now press Upload Document");
        setDocPill(view.statusPill, "File selected", false);
        updateDocButtons(view);
    }

    private void handleUploadDocument(DocumentEntryView view) {
        DocState st = (DocState) view.entry.getUserData();
        if (st == null || st.file == null) return;

        st.name = view.docName;   // ✅ use the fixed name

        view.uploadButton.setDisable(true);
        view.fileStatusLabel.setText("Uploading " + st.file.getName() + " ...");

        Thread uploadThread = new Thread(() -> {
            String url = uploadController.documentUpload(st.file);
            final boolean ok = url != null;
            if (ok) {
                st.url = url;
                st.type = st.file.getName().toLowerCase().endsWith(".pdf") ? "pdf" : "image";
                st.uploaded = true;
                System.out.println("✅ Document uploaded: " + st.name + " -> " + url);
            } else {
                System.out.println("⚠️ Document upload failed: " + st.file.getName());
            }

            Platform.runLater(() -> {
                if (ok) {
                    view.fileStatusLabel.setText("✓ Uploaded: " + st.file.getName());
                    setDocPill(view.statusPill, "✓ Uploaded", true);
                    updateDocButtons(view);
                } else {
                    view.fileStatusLabel.setText("⚠️ Upload failed — try again");
                    updateDocButtons(view);
                }
            });
        });
        uploadThread.setDaemon(true);
        uploadThread.start();
    }

    private void handleReuploadDocument(DocumentEntryView view) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select New " + view.docName + " (Re-upload)");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Document Files", "*.pdf", "*.png", "*.jpg", "*.jpeg"));
        File file = chooser.showOpenDialog(null);
        if (file == null) return;

        DocState st = new DocState();
        st.file = file;
        view.entry.setUserData(st);

        st.name = view.docName;

        view.reuploadButton.setDisable(true);
        view.viewButton.setDisable(true);
        view.fileStatusLabel.setText("Uploading " + file.getName() + " ...");

        Thread reuploadThread = new Thread(() -> {
            String url = uploadController.documentUpload(st.file);
            final boolean ok = url != null;
            if (ok) {
                st.url = url;
                st.type = file.getName().toLowerCase().endsWith(".pdf") ? "pdf" : "image";
                st.uploaded = true;
                System.out.println("✅ Document re-uploaded: " + st.name + " -> " + url);
            } else {
                System.out.println("⚠️ Re-upload failed: " + file.getName());
            }

            Platform.runLater(() -> {
                if (ok) {
                    view.fileStatusLabel.setText("✓ Uploaded: " + file.getName());
                    setDocPill(view.statusPill, "✓ Uploaded", true);
                } else {
                    view.fileStatusLabel.setText("⚠️ Re-upload failed — try again");
                }
                view.viewButton.setDisable(!ok);
                view.reuploadButton.setDisable(false);
                updateDocButtons(view);
            });
        });
        reuploadThread.setDaemon(true);
        reuploadThread.start();
    }

    private void handleViewDocument(DocumentEntryView view) {
        DocState st = (DocState) view.entry.getUserData();
        if (st == null) return;
        try {
            if (!java.awt.Desktop.isDesktopSupported()) return;
            if (st.url != null) {
                String viewUrl = ImageUploadController.documentViewUrl(st.url);
                System.out.println("👁️ Opening: " + viewUrl);
                java.awt.Desktop.getDesktop().browse(new java.net.URI(viewUrl));
            } else if (st.file != null) {
                java.awt.Desktop.getDesktop().open(st.file);
            }
        } catch (Exception ex) {
            System.out.println("Could not open document: " + ex.getMessage());
        }
    }

    private List<Map<String, Object>> collectUploadedDocuments() {
        List<Map<String, Object>> docs = new ArrayList<>();
        for (DocumentEntryView view : documentEntryList) {
            DocState st = (DocState) view.entry.getUserData();
            if (st != null && st.uploaded && st.url != null) {
                Map<String, Object> doc = new HashMap<>();
                doc.put("name", (st.name == null || st.name.isEmpty())
                        ? view.docName : st.name);
                doc.put("url",  st.url);
                doc.put("type", st.type == null ? "pdf" : st.type);
                docs.add(doc);
            }
        }
        return docs;
    }

    // ✅ Check all 4 required documents uploaded
    private boolean areAllRequiredDocumentsUploaded() {
        for (DocumentEntryView view : documentEntryList) {
            DocState st = (DocState) view.entry.getUserData();
            if (st == null || !st.uploaded || st.url == null) {
                return false;
            }
        }
        return true;
    }

    private String getMissingDocumentsList() {
        StringBuilder missing = new StringBuilder();
        for (DocumentEntryView view : documentEntryList) {
            DocState st = (DocState) view.entry.getUserData();
            if (st == null || !st.uploaded || st.url == null) {
                if (missing.length() > 0) missing.append(", ");
                missing.append(view.docName);
            }
        }
        return missing.toString();
    }

    private void handleDoctorRegister(
        String fullName, String email, String phone, String spec,
        String qual, String medReg, String exp,
        String city, String about,
        String password, String confirmPassword,
        boolean termsAccepted
    ) {
        String type = (typeCombo.getValue() == null) ? "Both" : typeCombo.getValue();

        if (fullName.trim().isEmpty() || email.trim().isEmpty() || phone.trim().isEmpty() ||
            spec.trim().isEmpty() || qual.trim().isEmpty() || medReg.trim().isEmpty() ||
            exp.trim().isEmpty() || city.trim().isEmpty() || password.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please fill in all details!");
            return;
        }

        final String gender = (genderCombo != null && genderCombo.getValue() != null)
                        ? genderCombo.getValue() : "";
        if (gender.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please select your Gender!");
            return;
        }

        final String feeText = getTextFromGroup(consultFeeGroup).trim();
        double fee = 0.0;
        if (!feeText.isEmpty()) {
            try {
                fee = Double.parseDouble(feeText);
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Validation Error",
                        "Consultation Fee must be a number (e.g. 500)!");
                return;
            }
            if (fee < 0) {
                showAlert(Alert.AlertType.WARNING, "Validation Error",
                        "Consultation Fee cannot be negative!");
                return;
            }
        }
        final double consultFee = fee;

        final String consultMode = (consultModeCombo != null && consultModeCombo.getValue() != null)
                        ? consultModeCombo.getValue() : "Both";

        if (type.equals("Clinic") || type.equals("Both")) {
            if (getTextFromGroup(clinicNameGroup).isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter your Clinic Name!");
                return;
            }
        }

        if (type.equals("Hospital") || type.equals("Both")) {
            String firstHospital = (!hospitalEntryList.isEmpty())
                            ? entryFieldText((GridPane) hospitalEntryList.get(0).getChildren().get(1), 0)
                            : "";
            if (firstHospital.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter your Hospital Name!");
                return;
            }
        }

        if (!password.equals(confirmPassword)) { showAlert(Alert.AlertType.ERROR, "Validation Error", "Passwords do not match!"); return; }
        if (password.length() < 6) { showAlert(Alert.AlertType.WARNING, "Validation Error", "Password must be at least 6 characters!"); return; }
        if (!termsAccepted) { showAlert(Alert.AlertType.WARNING, "Validation Error", "Please accept Terms & Conditions!"); return; }

        // ✅ MANDATORY 4 DOCUMENTS VALIDATION
        if (!areAllRequiredDocumentsUploaded()) {
            showAlert(Alert.AlertType.WARNING, "Documents Required",
                "All 4 documents are mandatory. Please upload:\n\n" +
                getMissingDocumentsList());
            return;
        }

        System.out.println("📝 Starting Doctor Registration for: " + email);

        if (registerBtn != null) {
            registerBtn.setText("Registering Doctor...");
            registerBtn.setDisable(true);
        }

        // ✅ empty slots list (feature removed)
        final List<String> slots = new ArrayList<>();

        final String cName    = getTextFromGroup(clinicNameGroup);
        final String cPhone   = getTextFromGroup(clinicPhoneGroup);
        final String cAddress = getTextFromGroup(clinicAddressGroup);
        final String cTimings = getTextFromGroup(clinicTimingsGroup);

        final String hDept  = getTextFromGroup(hospitalDeptGroup);
        final String hDesig = getTextFromGroup(hospitalDesigGroup);

        String hName = "", hPhone = "", hAddr = "", hTimings = "";
        if (!hospitalEntryList.isEmpty()) {
            VBox first = hospitalEntryList.get(0);
            if (first.getChildren().size() > 1
                    && first.getChildren().get(1) instanceof GridPane) {
                GridPane grid = (GridPane) first.getChildren().get(1);
                hName    = entryFieldText(grid, 0);
                hPhone   = entryFieldText(grid, 1);
                hAddr    = entryFieldText(grid, 2);
                hTimings = entryFieldText(grid, 3);
            }
        }

        if (hName.isEmpty() && !cName.isEmpty())    hName = cName;
        if (hAddr.isEmpty() && !cAddress.isEmpty()) hAddr = cAddress;

        final String fHName    = hName;
        final String fHAddr    = hAddr;
        final String fHPhone   = hPhone;
        final String fHTimings = hTimings;

        final List<Map<String, Object>> docsToSave = collectUploadedDocuments();

        final String finalEmail    = email.trim().toLowerCase();
        final String finalFullName = fullName.trim();

        Thread registerThread = new Thread(() -> {
            boolean isFirebaseSuccess = false;
            boolean isOfflineMode = false;

            try {
                isFirebaseSuccess = authController.signUp(finalEmail, password);
            } catch (Exception ex) {
                System.out.println("⚠ Firebase Connection Interrupted! Running in Offline Mode.");
                isOfflineMode = true;
            }

            boolean savedToDoctor = false;
            try {
                DoctorDB db = new DoctorDB(
                    finalFullName, finalEmail, phone, spec, qual,
                    medReg, fHName, type, city, fHAddr,
                    about, exp, consultFee, slots
                );

                db.setClinicName(cName);
                db.setClinicPhone(cPhone);
                db.setClinicAddress(cAddress);
                db.setClinicTimings(cTimings);
                db.setHospitalPhone(fHPhone);
                db.setHospitalTimings(fHTimings);

                db.setGender(gender);
                db.setHospitalDepartment(hDept);
                db.setHospitalDesignation(hDesig);
                db.setConsultationFee(consultFee);
                db.setConsultationMode(consultMode);

                if (!docsToSave.isEmpty()) {
                    db.setDocuments(docsToSave);
                    System.out.println("✅ Saving " + docsToSave.size() + " document(s)");
                }

                savedToDoctor = doctorController.saveDoctor(db);

                if (!savedToDoctor) {
                    System.out.println("Firestore Save Failed - check console");
                }
            } catch (Exception ex) {
                System.out.println("⚠ Database Save Warning: " + ex.getMessage());
            }

            if (savedToDoctor) {
                try {
                    userDao.saveUser(finalEmail, "Doctor", finalFullName);
                    System.out.println("✅ Doctor role successfully mapped in 'users' collection!");
                } catch (Exception ex) {
                    System.out.println("⚠️ Failed to map role in 'users': " + ex.getMessage());
                }
            }

            final boolean finalOffline = isOfflineMode;
            final boolean finalSuccess = isFirebaseSuccess;

            Platform.runLater(() -> {
                if (registerBtn != null) {
                    registerBtn.setText("✓  Register as Doctor");
                    registerBtn.setDisable(false);
                }

                if (finalOffline) {
                    showAlert(Alert.AlertType.INFORMATION, "Registration Successful (Offline)",
                        "Doctor Dr. " + finalFullName + " registered locally!\n\n" +
                        "⚠ Internet connection issue detected.\n" +
                        "Please login to continue.");
                } else if (finalSuccess) {
                    showAlert(Alert.AlertType.INFORMATION, "Registration Successful",
                        "Doctor Registration Successful!\n" +
                        "Welcome Dr. " + finalFullName + "!\n\n" +
                        "Please login with your email & password to continue.");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Registration Failed",
                        "Registration failed! Email might already exist.");
                    return;
                }

                System.out.println("✅ Doctor Registered → Redirecting to LOGIN PAGE");
                if (onRegisterSuccess != null) {
                    onRegisterSuccess.run();
                }
            });
        });
        registerThread.setDaemon(true);
        registerThread.start();
    }

    private String entryFieldText(GridPane grid, int index) {
        if (grid == null || index >= grid.getChildren().size()) {
            return "";
        }
        Node box = grid.getChildren().get(index);
        if (box instanceof VBox
                && ((VBox) box).getChildren().size() > 1
                && ((VBox) box).getChildren().get(1) instanceof TextField) {
            return ((TextField) ((VBox) box).getChildren().get(1)).getText().trim();
        }
        return "";
    }

    private VBox createSectionBox(String title) {
        Label sectionTitle = new Label(title);
        sectionTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + DARK + ";");
        VBox box = new VBox(15);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: " + SECTION_BG + "; -fx-background-radius: 20; -fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-border-radius: 20;");
        box.getChildren().add(sectionTitle);
        return box;
    }

    private GridPane createGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20); grid.setVgap(15);
        ColumnConstraints col1 = new ColumnConstraints(); col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints(); col2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col1, col2);
        return grid;
    }

    private VBox createFieldGroup(String label, String prompt, boolean isPass) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        TextField field = isPass ? new PasswordField() : new TextField();
        field.setPromptText(prompt);
        field.setPrefHeight(50);
        String normal = "-fx-background-color: " + INPUT_BG + "; -fx-background-radius: 20; -fx-border-color: " + INPUT_BORDER + "; -fx-border-width: 1.5; -fx-border-radius: 20; -fx-padding: 0 15; -fx-font-size: 14px; -fx-text-fill: " + TEXT + ";";
        String focus  = "-fx-background-color: " + WHITE + "; -fx-background-radius: 20; -fx-border-color: " + DARK + "; -fx-border-width: 2; -fx-border-radius: 20; -fx-padding: 0 15; -fx-font-size: 14px; -fx-text-fill: " + TEXT + ";";
        field.setStyle(normal);
        field.focusedProperty().addListener((o, ov, nv) -> field.setStyle(nv ? focus : normal));
        return new VBox(5, lbl, field);
    }

    private VBox createTextAreaGroup(String label, String prompt) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        TextArea area = new TextArea();
        area.setPromptText(prompt);
        area.setPrefHeight(100);
        area.setWrapText(true);
        String normal = "-fx-background-color: " + INPUT_BG + "; -fx-background-radius: 15; -fx-border-color: " + INPUT_BORDER + "; -fx-border-width: 1.5; -fx-border-radius: 15; -fx-padding: 10; -fx-font-size: 14px; -fx-text-fill: " + TEXT + ";";
        String focus  = "-fx-background-color: " + WHITE + "; -fx-background-radius: 15; -fx-border-color: " + DARK + "; -fx-border-width: 2; -fx-border-radius: 15; -fx-padding: 10; -fx-font-size: 14px; -fx-text-fill: " + TEXT + ";";
        area.setStyle(normal);
        area.focusedProperty().addListener((o, ov, nv) -> area.setStyle(nv ? focus : normal));
        return new VBox(5, lbl, area);
    }

    private String getTextFromGroup(VBox group) {
        if (group != null && group.getChildren().size() > 1
                && group.getChildren().get(1) instanceof TextField tf) {
            return tf.getText();
        }
        return "";
    }

    private String getAreaFromGroup(VBox group) {
        if (group.getChildren().size() > 1 && group.getChildren().get(1) instanceof TextArea ta) {
            return ta.getText();
        }
        return "";
    }

    private Button createSubmitButton(String text) {
        Button btn = new Button(text);
        btn.setPrefHeight(52);
        btn.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 30; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(104,31,53,0.4), 15, 0, 0, 6);");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #8B2A46; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 30; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(104,31,53,0.5), 20, 0, 0, 8);"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: " + DARK + "; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 30; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(104,31,53,0.4), 15, 0, 0, 6);"));
        return btn;
    }

    private String getBackButtonStyle(boolean hover) {
        return hover ?
            "-fx-background-color: " + DARK + "; -fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold; -fx-border-color: " + DARK + "; -fx-border-width: 1.5; -fx-border-radius: 50; -fx-background-radius: 50; -fx-pref-width: 45; -fx-pref-height: 45; -fx-cursor: hand;"
            :
            "-fx-background-color: transparent; -fx-text-fill: " + DARK + "; -fx-font-size: 20px; -fx-font-weight: bold; -fx-border-color: " + DARK + "; -fx-border-width: 1.5; -fx-border-radius: 50; -fx-background-radius: 50; -fx-pref-width: 45; -fx-pref-height: 45; -fx-cursor: hand;";
    }

    private void setupAnimatedBackground(StackPane root) {
        Circle c1 = new Circle(200, Color.web("#FBE5E8", 0.4)); c1.setTranslateX(-600); c1.setTranslateY(-300);
        Circle c2 = new Circle(250, Color.web("#681F35", 0.05)); c2.setTranslateX(600);  c2.setTranslateY(350);
        Circle c3 = new Circle(150, Color.web("#D95D7C", 0.08)); c3.setTranslateX(-400); c3.setTranslateY(300);
        Rectangle r1 = new Rectangle(300, 300, Color.web("#FBE5E8", 0.3)); r1.setArcWidth(80); r1.setArcHeight(80); r1.setRotate(25); r1.setTranslateX(550); r1.setTranslateY(-250);
        animateFloat(c1, 20, 4.0); animateFloat(c2, -25, 5.0); animateFloat(c3, 15, 3.5); animateFloat(r1, -20, 6.0);
        root.getChildren().addAll(c1, c2, c3, r1);
    }

    private void animateFloat(Node node, double dist, double dur) {
        TranslateTransition tt = new TranslateTransition(Duration.seconds(dur), node);
        tt.setByY(dist); tt.setAutoReverse(true); tt.setCycleCount(Animation.INDEFINITE); tt.play();
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
