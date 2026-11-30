

//             Runnable dashboardAction,
//             Runnable patientsAction,
//             Runnable appointmentsAction,
//             Runnable consultationsAction,
//             Runnable dietPlansAction,
//             Runnable aiSummaryAction,
//             Runnable profileAction,
//             Runnable notificationsAction

//         addHospitalButton.setOnAction(event ->

//                 "1) Select Document → 2) Upload Document → Save Profile. "

//         chooser.getExtensionFilters().add(

//         view.fileStatusLabel.setText(

//         st.name = view.nameField.getText().trim().isEmpty()

//         chooser.getExtensionFilters().add(

//         st.name = view.nameField.getText().trim().isEmpty()

//                 java.awt.Desktop.getDesktop()

//         chooser.getExtensionFilters().add(

//                     fullName, fEmail, phone,
//                     spec, qual,
//                     medReg, hospitalName,
//                     type, city, address, dutyStatus
//                     about, experience, slots

//                 && ((VBox) box).getChildren().size() > 1

//                     && result.getDocuments() != null

//                 && ((VBox) box).getChildren().size() > 1

//         menu.getChildren().addAll(

package com.core2web.view.doctor;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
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
import javafx.scene.control.ComboBox;

import com.core2web.controller.doctor.DoctorController;
import com.core2web.controller.ImageUploadController;
import com.core2web.model.doctor.DoctorDB;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.stage.FileChooser;

public class DoctorProfile {

    private final Runnable dashboardAction;
    private final Runnable patientsAction;
    private final Runnable appointmentsAction;
    private final Runnable consultationsAction;
    private final Runnable dietPlansAction;
    private final Runnable aiSummaryAction;
    private final Runnable profileAction;
    private final Runnable notificationsAction;

    private ImageView profileImageView;

    private TextField nameField;
    private TextField emailField;
    private TextField phoneField;
    private TextField specializationField;
    private TextField qualificationField;
    private TextField registrationField;
    private TextField experienceField;

    // ✅ NEW FIELDS — gender, consultation fee & mode
    private TextField genderField;
    private TextField consultFeeField;
    private TextField consultModeField;
    
    // ✅ NEW FIELD — My Duty Status
    private ComboBox<String> dutyStatusCombo;

    // ✅ NEW FIELDS — hospital department & designation
    private TextField hospitalDeptField;
    private TextField hospitalDesigField;

    private TextField clinicNameField;
    private TextField clinicPhoneField;
    private TextField clinicAddressField;
    private TextField clinicTimingsField;

    private VBox hospitalEntries;
    private final List<VBox> hospitalEntryList = new ArrayList<>();
    private final List<Label> hospitalHeaderList = new ArrayList<>();

    private VBox documentEntries;
    private final List<DocumentEntryView> documentEntryList = new ArrayList<>();
    private final List<Label> documentHeaderList = new ArrayList<>();

    /** all the parts of one document entry */
    private static class DocumentEntryView {
        VBox entry;
        Label titleLabel;      // "Document N"
        Label statusPill;      // "No file selected" / "✓ Uploaded"
        TextField nameField;   // document name
        Label fileStatusLabel; // selected / uploading / uploaded text
        Button selectButton;
        Button uploadButton;
        Button viewButton;
        Button reuploadButton;
    }

    /** state of one document entry (selected file / uploaded url) */
    private static class DocState {
        File file;     // selected local file
        String name;   // document name
        String url;    // Cloudinary URL after upload
        String type;   // "pdf" / "image"
        boolean uploaded; // true once uploaded to Cloudinary
    }

    private TextArea aboutField;
    private ToggleGroup workplaceGroup;
    private TextField cityField;
    private TextField slotsField;
    private Label ratingLabel;

    private Label sidebarInitials;
    private Label sidebarName;
    private Label sidebarEmail;

    private final ImageUploadController uploadController =
            new ImageUploadController();

    // photo picked with "Upload profile photo" (uploaded on save)
    private File selectedPhoto;

    // image container + initials (so the saved photo can be
    // shown again when the profile is loaded)
    private StackPane imageContainer;
    private Label profileInitialsLabel;

    private final boolean adminVerified = true;

    public DoctorProfile(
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

        BorderPane root = new BorderPane();

        URL stylesheet = getClass().getResource("/css/doctor.css");
        if (stylesheet == null) {
            throw new IllegalStateException("Could not find /css/doctor.css");
        }
        root.getStylesheets().add(stylesheet.toExternalForm());
        root.getStyleClass().add("page-background");

        VBox sidebar = createSidebar();
        root.setLeft(sidebar);

        HBox topBar = new HBox();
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
            if (notificationsAction != null) notificationsAction.run();
        });

        Label notificationBadge = new Label("4");
        notificationBadge.getStyleClass().add("notification-badge");
        StackPane notificationStack = new StackPane(notificationButton, notificationBadge);
        StackPane.setAlignment(notificationBadge, Pos.TOP_RIGHT);
        notificationBadge.setTranslateX(-6);
        notificationBadge.setTranslateY(4);

        Button profileCircle = new Button("SF");
        profileCircle.getStyleClass().add("top-profile");
        profileCircle.setFocusTraversable(false);
        profileCircle.setOnAction(event -> {
            if (profileAction != null) profileAction.run();
        });

        topBar.getChildren().addAll(sidebarOffset, menuButton, topSpacer, notificationStack, profileCircle);

        VBox content = new VBox(20);
        content.setPadding(new Insets(25, 25, 40, 25));
        content.getStyleClass().add("doctor-content");

        VBox heading = new VBox(5);
        Label title = new Label("Doctor Profile");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Manage your professional information and profile.");
        subtitle.getStyleClass().add("page-subtitle");
        heading.getChildren().addAll(title, subtitle);

        VBox card = new VBox(20);
        card.setPadding(new Insets(25));
        card.getStyleClass().add("content-card");

        // -----------------------------------------------------
        // PROFILE IMAGE + VERIFICATION
        // -----------------------------------------------------
        HBox imageSection = new HBox(20);
        imageSection.setAlignment(Pos.CENTER_LEFT);

        imageContainer = new StackPane();
        imageContainer.setPrefSize(110, 110);
        imageContainer.setMinSize(110, 110);
        imageContainer.setMaxSize(110, 110);
        imageContainer.getStyleClass().add("profile-image-container");

        profileInitialsLabel = new Label("SF");
        profileInitialsLabel.getStyleClass().add("profile-image-initials");
        imageContainer.getChildren().add(profileInitialsLabel);

        Button uploadButton = new Button("Upload profile photo");
        uploadButton.getStyleClass().add("upload-profile-button");
        uploadButton.setOnAction(event -> uploadImage(imageContainer));

        Label verificationBadge;
        if (adminVerified) {
            verificationBadge = new Label("✓ Admin Verified");
            verificationBadge.getStyleClass().add("accepted-badge");
        } else {
            verificationBadge = new Label("Pending admin verification");
            verificationBadge.getStyleClass().add("pending-badge");
        }

        HBox uploadRow = new HBox(10, uploadButton, verificationBadge);
        uploadRow.setAlignment(Pos.CENTER_LEFT);

        Label imageDescription = new Label(
                "Upload a professional photo.\nJPG, JPEG or PNG");
        imageDescription.getStyleClass().add("patient-description");

        ratingLabel = new Label("Rating: – / 5.0");
        ratingLabel.getStyleClass().add("patient-description");

        VBox imageInfo = new VBox(8, uploadRow, ratingLabel, imageDescription);
        imageSection.getChildren().addAll(imageContainer, imageInfo);

        // -----------------------------------------------------
        // PERSONAL
        // -----------------------------------------------------
        GridPane personalGrid = new GridPane();
        personalGrid.setHgap(20);
        personalGrid.setVgap(15);
        nameField = textField("Full name");
        emailField = textField("Email address");
        phoneField = textField("Phone number");
        specializationField = textField("Specialization");
        addField(personalGrid, "Full Name", nameField, 0, 0);
        addField(personalGrid, "Email", emailField, 1, 0);
        addField(personalGrid, "Phone", phoneField, 0, 1);
        addField(personalGrid, "Specialization", specializationField, 1, 1);

        // ✅ GENDER
        genderField = textField("Female / Male / Other");
        addField(personalGrid, "Gender", genderField, 0, 2);

        // -----------------------------------------------------
        // PROFESSIONAL
        // -----------------------------------------------------
        GridPane professionalGrid = new GridPane();
        professionalGrid.setHgap(20);
        professionalGrid.setVgap(15);
        qualificationField = textField("Qualification");
        registrationField = textField("Medical registration number");
        experienceField = textField("Years of experience");
        addField(professionalGrid, "Qualification", qualificationField, 0, 0);
        addField(professionalGrid, "Medical Registration No.", registrationField, 1, 0);
        addField(professionalGrid, "Experience", experienceField, 0, 1);
        cityField = textField("City");
        slotsField = textField("e.g., 09:30, 11:00, 14:30, 16:00");
        addField(professionalGrid, "City", cityField, 1, 1);
        VBox slotsBox = addField(professionalGrid, "Available Slots", slotsField, 0, 2);
        GridPane.setColumnSpan(slotsBox, 2);

        consultFeeField = textField("e.g. 500");
        consultModeField = textField("In person / Video consultation / Both");
        addField(professionalGrid, "Consultation Fee (₹)", consultFeeField, 0, 3);
        addField(professionalGrid, "Consultation Mode", consultModeField, 1, 3);

        // ✅ CHANGE 2: MY DUTY STATUS FIELD
        VBox dutyGroup = new VBox(6);
        Label dutyLbl = new Label("My Duty Status");
        dutyLbl.getStyleClass().add("profile-field-label");
        dutyStatusCombo = new ComboBox<>();
        dutyStatusCombo.getItems().addAll("On Duty", "Off Duty", "On Leave");
        dutyStatusCombo.setValue("On Duty"); // Default
        dutyStatusCombo.setPrefHeight(44);
        dutyStatusCombo.setMaxWidth(Double.MAX_VALUE);
        dutyStatusCombo.setStyle("-fx-background-color: transparent; -fx-border-color: #e5c3c8; -fx-border-width: 1; -fx-border-radius: 8; -fx-padding: 0 10; -fx-font-size: 14px; -fx-text-fill: #3c2a2e;");
        dutyGroup.getChildren().addAll(dutyLbl, dutyStatusCombo);
        professionalGrid.add(dutyGroup, 0, 4);

        // -----------------------------------------------------
        // WORKPLACE
        // -----------------------------------------------------
        workplaceGroup = new ToggleGroup();
        RadioButton clinicOption = createWorkplaceRadio("Clinic");
        RadioButton hospitalOption = createWorkplaceRadio("Hospital");
        RadioButton bothOption = createWorkplaceRadio("Both");
        bothOption.setSelected(true);
        HBox workplaceRow = new HBox(28, clinicOption, hospitalOption, bothOption);
        workplaceRow.setAlignment(Pos.CENTER_LEFT);

        VBox clinicCard = createClinicCard();
        VBox hospitalCard = createHospitalCard();
        HBox workplaceCards = new HBox(15, clinicCard, hospitalCard);

        workplaceGroup.selectedToggleProperty().addListener((obs, o, n) -> {
            if (n == null) return;
            String workplace = ((RadioButton) n).getText();
            boolean showClinic = workplace.equals("Clinic") || workplace.equals("Both");
            boolean showHospital = workplace.equals("Hospital") || workplace.equals("Both");
            clinicCard.setVisible(showClinic);
            clinicCard.setManaged(showClinic);
            hospitalCard.setVisible(showHospital);
            hospitalCard.setManaged(showHospital);
        });

        VBox documentsSection = createDocumentsSection();

        aboutField = new TextArea();
        aboutField.setPromptText("Share your approach to women's health, areas of interest and patient philosophy.");
        aboutField.setPrefRowCount(4);
        aboutField.setWrapText(true);
        aboutField.getStyleClass().add("profile-text-area");

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        Button cancelButton = new Button("Cancel");
        cancelButton.getStyleClass().add("secondary-button");
        Button saveButton = new Button("Save Profile");
        saveButton.getStyleClass().add("save-profile-button");
        saveButton.setOnAction(event -> saveProfile());
        buttons.getChildren().addAll(cancelButton, saveButton);

        card.getChildren().addAll(
                imageSection,
                new Separator(),
                sectionTitle("Personal Information"),
                personalGrid,
                sectionTitle("Professional Information"),
                professionalGrid,
                sectionTitle("Workplace"),
                workplaceRow,
                workplaceCards,
                documentsSection,
                sectionTitle("About the doctor"),
                aboutField,
                buttons
        );

        content.getChildren().addAll(heading, card);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("doctor-scroll");

        BorderPane contentArea = new BorderPane();
        contentArea.setTop(topBar);
        contentArea.setCenter(scrollPane);
        root.setCenter(contentArea);

        loadProfileFromFirebase(new com.core2web.controller.user.UserController().getLoggedInEmail());

        return root;
    }

    private RadioButton createWorkplaceRadio(String text) {
        RadioButton radio = new RadioButton(text);
        radio.setToggleGroup(workplaceGroup);
        radio.setFocusTraversable(false);
        radio.getStyleClass().add("workplace-radio");
        return radio;
    }

    private VBox createClinicCard() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("content-card");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);

        Label title = new Label("Clinic Details");
        title.getStyleClass().add("card-title");

        GridPane grid = createDetailGrid();

        clinicNameField = textField("Clinic name");
        clinicPhoneField = textField("Phone");
        clinicAddressField = textField("Clinic address");
        clinicTimingsField = textField("Mon-Sat, 10:00 AM - 6:00 PM");

        addField(grid, "Clinic name", clinicNameField, 0, 0);
        addField(grid, "Phone", clinicPhoneField, 1, 0);
        VBox addressBox = addField(grid, "Address", clinicAddressField, 0, 1);
        GridPane.setColumnSpan(addressBox, 2);
        VBox timingsBox = addField(grid, "Timings", clinicTimingsField, 0, 2);
        GridPane.setColumnSpan(timingsBox, 2);

        card.getChildren().addAll(title, grid);
        return card;
    }

    private VBox createHospitalCard() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("content-card");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);

        Label title = new Label("Hospital Details");
        title.getStyleClass().add("card-title");

        GridPane deptGrid = createDetailGrid();
        hospitalDeptField  = textField("e.g. Gynecology");
        hospitalDesigField = textField("e.g. Senior Consultant");
        addField(deptGrid, "Hospital Department", hospitalDeptField, 0, 0);
        addField(deptGrid, "Hospital Designation", hospitalDesigField, 1, 0);

        hospitalEntries = new VBox(12);
        hospitalEntries.getChildren().add(createHospitalEntry());

        Button addHospitalButton = new Button("+ Add Hospital");
        addHospitalButton.getStyleClass().add("small-button");
        addHospitalButton.setFocusTraversable(false);
        addHospitalButton.setOnAction(event ->
                hospitalEntries.getChildren().add(createHospitalEntry()));

        card.getChildren().addAll(title, deptGrid, hospitalEntries, addHospitalButton);
        return card;
    }

    private VBox createHospitalEntry() {
        VBox entry = new VBox(12);
        entry.setPadding(new Insets(15));
        entry.getStyleClass().add("hospital-entry");

        boolean isFirstHospital = hospitalEntryList.isEmpty();

        Label header = new Label("Hospital " + (hospitalEntryList.size() + 1));
        header.getStyleClass().add("hospital-entry-title");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox headerRow = new HBox(10, header, headerSpacer);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        if (!isFirstHospital) {
            Button removeButton = new Button("Remove");
            removeButton.getStyleClass().add("cancel-button");
            removeButton.setFocusTraversable(false);
            removeButton.setOnAction(event -> removeHospitalEntry(entry, header));
            headerRow.getChildren().add(removeButton);
        }

        GridPane grid = createDetailGrid();

        TextField hospitalNameField = textField("Hospital name");
        TextField hospitalPhoneField = textField("Phone");
        TextField hospitalAddressField = textField("Hospital address");
        TextField hospitalTimingsField = textField("Mon-Sat, 9:00 AM - 5:00 PM");

        addField(grid, "Hospital name", hospitalNameField, 0, 0);
        addField(grid, "Phone", hospitalPhoneField, 1, 0);
        VBox addressBox = addField(grid, "Address", hospitalAddressField, 0, 1);
        GridPane.setColumnSpan(addressBox, 2);
        VBox timingsBox = addField(grid, "Timings", hospitalTimingsField, 0, 2);
        GridPane.setColumnSpan(timingsBox, 2);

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
        Label title = sectionTitle("Verified Documents");
        Label hint = new Label(
                "1) Select Document → 2) Upload Document → Save Profile. "
                + "After upload you get View + Re-upload.");
        hint.setWrapText(true);
        hint.getStyleClass().add("patient-description");

        documentEntries = new VBox(12);
        DocumentEntryView first = createDocumentEntry();
        documentEntries.getChildren().add(first.entry);

        Button addDocumentButton = new Button("+ Add Document");
        addDocumentButton.getStyleClass().add("small-button");
        addDocumentButton.setFocusTraversable(false);
        addDocumentButton.setOnAction(event -> {
            DocumentEntryView v = createDocumentEntry();
            documentEntries.getChildren().add(v.entry);
        });

        HBox addRow = new HBox(addDocumentButton);
        addRow.setAlignment(Pos.CENTER_LEFT);

        return new VBox(12, title, hint, documentEntries, addRow);
    }

    private DocumentEntryView createDocumentEntry() {

        DocumentEntryView view = new DocumentEntryView();
        VBox entry = new VBox(12);
        entry.setPadding(new Insets(15));
        entry.getStyleClass().add("document-entry");

        view.titleLabel = new Label("Document " + (documentEntryList.size() + 1));
        view.titleLabel.getStyleClass().add("document-entry-title");

        view.statusPill = new Label("No file selected");
        view.statusPill.getStyleClass().add("pending-badge");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button removeButton = new Button("Remove");
        removeButton.getStyleClass().add("cancel-button");
        removeButton.setFocusTraversable(false);

        HBox headerRow = new HBox(10, view.titleLabel, view.statusPill, headerSpacer, removeButton);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        removeButton.setOnAction(event -> removeDocumentEntry(view));

        view.nameField = textField("Document name (e.g. Medical License)");

        view.fileStatusLabel = new Label("No file selected");
        view.fileStatusLabel.setWrapText(true);
        view.fileStatusLabel.getStyleClass().add("patient-description");

        view.selectButton = new Button("Select Document");
        view.selectButton.getStyleClass().add("small-button");
        view.selectButton.setFocusTraversable(false);

        view.uploadButton = new Button("Upload Document");
        view.uploadButton.getStyleClass().add("upload-profile-button");
        view.uploadButton.setFocusTraversable(false);
        view.uploadButton.setDisable(true); // ✅ enabled only after selection

        view.viewButton = new Button("View Document");
        view.viewButton.getStyleClass().add("small-button");
        view.viewButton.setFocusTraversable(false);
        view.viewButton.setVisible(false);  // ✅ only after upload
        view.viewButton.setManaged(false);

        view.reuploadButton = new Button("Re-upload Document");
        view.reuploadButton.getStyleClass().add("upload-profile-button");
        view.reuploadButton.setFocusTraversable(false);
        view.reuploadButton.setVisible(false);  // ✅ only after upload
        view.reuploadButton.setManaged(false);

        view.selectButton.setOnAction(event -> handleSelectDocument(view));
        view.uploadButton.setOnAction(event -> handleUploadDocument(view));
        view.viewButton.setOnAction(event -> handleViewDocument(view));
        view.reuploadButton.setOnAction(event -> handleReuploadDocument(view));

        HBox buttonRow = new HBox(10, view.selectButton, view.uploadButton,
                view.viewButton, view.reuploadButton);
        buttonRow.setAlignment(Pos.CENTER_LEFT);

        entry.getChildren().addAll(headerRow, view.nameField, view.fileStatusLabel, buttonRow);

        view.entry = entry;
        documentEntryList.add(view);
        documentHeaderList.add(view.titleLabel);

        return view;
    }

    private void updateDocButtons(DocumentEntryView view) {
        DocState st = (DocState) view.entry.getUserData();
        boolean hasFile = st != null && st.file != null;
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

    private void removeDocumentEntry(DocumentEntryView view) {
        documentEntryList.remove(view);
        documentHeaderList.remove(view.titleLabel);
        documentEntries.getChildren().remove(view.entry);
        renumberDocumentEntries();
    }

    private void renumberDocumentEntries() {
        for (int i = 0; i < documentHeaderList.size(); i++) {
            documentHeaderList.get(i).setText("Document " + (i + 1));
        }
    }

    private void handleSelectDocument(DocumentEntryView view) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Document");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Document Files", "*.pdf", "*.png", "*.jpg", "*.jpeg"));
        File file = chooser.showOpenDialog(null);
        if (file == null) return;

        DocState st = new DocState();
        st.file = file;
        view.entry.setUserData(st);

        view.fileStatusLabel.setText(
                "Selected: " + file.getName() + "  —  now press Upload Document");
        view.statusPill.setText("File selected");
        view.statusPill.getStyleClass().removeAll("pending-badge", "accepted-badge");
        view.statusPill.getStyleClass().add("pending-badge");
        updateDocButtons(view);
    }

    private void handleUploadDocument(DocumentEntryView view) {
        DocState st = (DocState) view.entry.getUserData();
        if (st == null || st.file == null) return;

        st.name = view.nameField.getText().trim().isEmpty()
                ? "Document" : view.nameField.getText().trim();

        view.uploadButton.setDisable(true);
        view.fileStatusLabel.setText("Uploading " + st.file.getName() + " ...");

        new Thread(() -> {
            String url = uploadController.imageUpload(st.file);
            final boolean ok = url != null;
            if (ok) {
                st.url = url;
                st.type = st.file.getName().toLowerCase().endsWith(".pdf") ? "pdf" : "image";
                st.uploaded = true;
                System.out.println("✅ Document uploaded: " + st.name + " -> " + url);
            } else {
                System.out.println("⚠️ Document upload failed: " + st.file.getName());
            }

            javafx.application.Platform.runLater(() -> {
                if (ok) {
                    view.fileStatusLabel.setText("✓ Uploaded: " + st.file.getName());
                    view.statusPill.setText("✓ Uploaded");
                    view.statusPill.getStyleClass().removeAll("pending-badge", "accepted-badge");
                    view.statusPill.getStyleClass().add("accepted-badge");
                    // ✅ after upload: only View + Re-upload remain
                    updateDocButtons(view);
                } else {
                    view.fileStatusLabel.setText("⚠️ Upload failed — try again");
                    updateDocButtons(view);
                }
            });
        }).start();
    }

    // =========================================================
    // =========================================================

    private void handleReuploadDocument(DocumentEntryView view) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select New Document (Re-upload)");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Document Files", "*.pdf", "*.png", "*.jpg", "*.jpeg"));
        File file = chooser.showOpenDialog(null);
        if (file == null) return;

        DocState st = new DocState();
        st.file = file;
        view.entry.setUserData(st);

        st.name = view.nameField.getText().trim().isEmpty()
                ? "Document" : view.nameField.getText().trim();

        view.reuploadButton.setDisable(true);
        view.viewButton.setDisable(true);
        view.fileStatusLabel.setText("Uploading " + file.getName() + " ...");

        new Thread(() -> {
            String url = uploadController.imageUpload(st.file);
            final boolean ok = url != null;
            if (ok) {
                st.url = url;
                st.type = file.getName().toLowerCase().endsWith(".pdf") ? "pdf" : "image";
                st.uploaded = true;
                System.out.println("✅ Document re-uploaded: " + st.name + " -> " + url);
            } else {
                System.out.println("⚠️ Re-upload failed: " + file.getName());
            }

            javafx.application.Platform.runLater(() -> {
                if (ok) {
                    view.fileStatusLabel.setText("✓ Uploaded: " + file.getName());
                    view.statusPill.setText("✓ Uploaded");
                    view.statusPill.getStyleClass().removeAll("pending-badge", "accepted-badge");
                    view.statusPill.getStyleClass().add("accepted-badge");
                } else {
                    view.fileStatusLabel.setText("⚠️ Re-upload failed — try again");
                }
                view.viewButton.setDisable(!ok);
                view.reuploadButton.setDisable(false);
                updateDocButtons(view);
            });
        }).start();
    }

    private void handleViewDocument(DocumentEntryView view) {
        DocState st = (DocState) view.entry.getUserData();
        if (st == null) return;
        try {
            if (!java.awt.Desktop.isDesktopSupported()) return;
            if (st.url != null) {
                String viewUrl = st.url;
                System.out.println("👁️ Opening: " + viewUrl);
                java.awt.Desktop.getDesktop().browse(new java.net.URI(viewUrl));
            } else if (st.file != null) {
                java.awt.Desktop.getDesktop().open(st.file);
            }
        } catch (Exception ex) {
            System.out.println("Could not open document: " + ex.getMessage());
        }
    }

    private GridPane createDetailGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(15);
        ColumnConstraints firstColumn = new ColumnConstraints();
        firstColumn.setPercentWidth(50);
        firstColumn.setHgrow(Priority.ALWAYS);
        ColumnConstraints secondColumn = new ColumnConstraints();
        secondColumn.setPercentWidth(50);
        secondColumn.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(firstColumn, secondColumn);
        return grid;
    }

    private TextField textField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefHeight(44);
        field.setMaxWidth(Double.MAX_VALUE);
        field.getStyleClass().add("profile-text-field");
        return field;
    }

    private VBox addField(GridPane grid, String labelText, TextField field, int column, int row) {
        Label label = new Label(labelText);
        label.getStyleClass().add("profile-field-label");
        VBox box = new VBox(6, label, field);
        GridPane.setHgrow(box, Priority.ALWAYS);
        grid.add(box, column, row);
        return box;
    }

    private Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("profile-section-title");
        return label;
    }

    private void uploadImage(StackPane container) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Profile Photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
        File file = chooser.showOpenDialog(null);
        if (file == null) return;

        selectedPhoto = file;

        Image image = new Image(file.toURI().toString());
        profileImageView = new ImageView(image);
        profileImageView.setFitWidth(110);
        profileImageView.setFitHeight(110);
        profileImageView.setPreserveRatio(true);
        profileImageView.setSmooth(true);

        container.getChildren().clear();
        container.getChildren().add(profileImageView);
    }

    private void saveProfile() {

        String doctorEmail = emailField.getText().trim();

        if (doctorEmail.isEmpty()) {
            showAlert("Error", "Please enter your email!");
            return;
        }

        final String fullName = nameField.getText().trim();
        final String phone = phoneField.getText().trim();
        final String spec = specializationField.getText().trim();
        final String qual = qualificationField.getText().trim();
        final String medReg = registrationField.getText().trim();
        final String experience = experienceField.getText().trim();
        final String city = cityField.getText().trim();
        final String about = aboutField.getText().trim();

        final String gender = genderField.getText().trim();
        final String consultMode = consultModeField.getText().trim();
        
        // ✅ FETCH SELECTED DUTY STATUS
        final String duty = dutyStatusCombo.getValue() != null ? dutyStatusCombo.getValue() : "On Duty";

        String feeText = consultFeeField.getText().trim();
        double fee = 0.0;
        if (!feeText.isEmpty()) {
            try {
                fee = Double.parseDouble(feeText);
            } catch (NumberFormatException ex) {
                showAlert("Error", "Consultation Fee must be a number (e.g. 500)!");
                return;
            }
            if (fee < 0) {
                showAlert("Error", "Consultation Fee cannot be negative!");
                return;
            }
        }
        final double consultFee = fee;

        final String hDept  = hospitalDeptField.getText().trim();
        final String hDesig = hospitalDesigField.getText().trim();

        final String type =
                (workplaceGroup != null
                        && workplaceGroup.getSelectedToggle() != null
                        && workplaceGroup.getSelectedToggle() instanceof RadioButton)
                        ? ((RadioButton) workplaceGroup.getSelectedToggle()).getText()
                        : "Both";

        final List<String> slots = parseSlots(slotsField.getText());

        final String cName = clinicNameField.getText().trim();
        final String cPhone = clinicPhoneField.getText().trim();
        final String cAddress = clinicAddressField.getText().trim();
        final String cTimings = clinicTimingsField.getText().trim();

        String hName = "", hPhone = "", hAddr = "", hTimings = "";
        if (!hospitalEntryList.isEmpty()) {
            VBox first = hospitalEntryList.get(0);
            if (first.getChildren().size() > 1
                    && first.getChildren().get(1) instanceof GridPane) {
                GridPane grid = (GridPane) first.getChildren().get(1);
                hName = entryFieldText(grid, 0);
                hPhone = entryFieldText(grid, 1);
                hAddr = entryFieldText(grid, 2);
                hTimings = entryFieldText(grid, 3);
            }
        }
        if (hName.isEmpty() && !cName.isEmpty()) hName = cName;
        if (hAddr.isEmpty() && !cAddress.isEmpty()) hAddr = cAddress;

        final String hospitalName = hName;
        final String address = hAddr;
        final String hospitalPhone = hPhone;
        final String hospitalTimings = hTimings;
        final String fEmail = doctorEmail;

        final File photoToUpload = selectedPhoto;

        final List<Map<String, Object>> uploadedDocs = new ArrayList<>();
        for (DocumentEntryView view : documentEntryList) {
            DocState st = (DocState) view.entry.getUserData();
            if (st != null && st.uploaded && st.url != null) {
                Map<String, Object> doc = new HashMap<>();
                doc.put("name", st.name == null ? "Document" : st.name);
                doc.put("url", st.url);
                doc.put("type", st.type == null ? "pdf" : st.type);
                uploadedDocs.add(doc);
            }
        }
        final List<Map<String, Object>> docsToSave = uploadedDocs;

        new Thread(() -> {

            boolean ok = false;

            try {

                DoctorController controller = new DoctorController();

                // ✅ CHANGE 1: Get existing data from database so we don't lose the Admin Approved status!
                DoctorDB existing = controller.getDoctorByEmail(fEmail);
                double rating = (existing != null) ? existing.getRating() : 0.0;

                DoctorDB db = new DoctorDB(
                    fullName, fEmail, phone,
                    spec, qual,
                    medReg, hospitalName,
                    type, city, address,
                    about, experience,
                    rating, slots
                );

                db.setClinicName(cName);
                db.setClinicPhone(cPhone);
                db.setClinicAddress(cAddress);
                db.setClinicTimings(cTimings);
                db.setHospitalPhone(hospitalPhone);
                db.setHospitalTimings(hospitalTimings);

                db.setGender(gender);
                db.setHospitalDepartment(hDept);
                db.setHospitalDesignation(hDesig);
                db.setConsultationFee(consultFee);
                db.setConsultationMode(consultMode);
                
                // ✅ SET DUTY STATUS IN MODEL
                db.setDutyStatus(duty);

                // ✅ CHANGE 1 (CRITICAL): Copy previous approval statuses so they are not reset to pending!
                if (existing != null) {
                    db.setStatus(existing.getStatus());
                    db.setVerificationStatus(existing.getVerificationStatus());
                    db.setDoctorId(existing.getDoctorId());
                    db.setSubmittedDate(existing.getSubmittedDate());
                    db.setRejectionReason(existing.getRejectionReason());
                }

                if (photoToUpload != null && photoToUpload.exists()) {
                    System.out.println("☁️ Uploading profile photo...");
                    String url = uploadController.imageUpload(photoToUpload);
                    if (url != null && !"null".equals(url) && url.startsWith("http")) {
                        db.setPhotoUrl(url);
                        System.out.println("✅ Photo URL: " + url);
                    } else {
                        System.out.println("⚠️ Photo upload failed — profile will be saved without the new photo");
                    }
                }

                if (!docsToSave.isEmpty()) {
                    db.setDocuments(docsToSave);
                    System.out.println("✅ Saving " + docsToSave.size() + " document(s)");
                }

                ok = controller.saveDoctor(db);

            } catch (Exception ex) {
                System.out.println("Profile save error: " + ex.getMessage());
                ex.printStackTrace();
            }

            final boolean saved = ok;

            javafx.application.Platform.runLater(() -> {

                if (saved) {
                    showAlert("Profile", "Your profile has been saved.");
                } else {
                    showAlert("Error",
                            "Profile could not be saved. Check your internet connection and try again.");
                }
            });

        }).start();
    }

    private String entryFieldText(GridPane grid, int index) {
        if (grid == null || index >= grid.getChildren().size()) return "";
        Node box = grid.getChildren().get(index);
        if (box instanceof VBox
                && ((VBox) box).getChildren().size() > 1
                && ((VBox) box).getChildren().get(1) instanceof TextField) {
            return ((TextField) ((VBox) box).getChildren().get(1)).getText().trim();
        }
        return "";
    }

    private List<String> parseSlots(String text) {
        List<String> list = new ArrayList<>();
        if (text == null) return list;
        for (String part : text.split(",")) {
            String slot = part.trim();
            if (!slot.isEmpty()) list.add(slot);
        }
        return list;
    }

    private String formatFee(double fee) {
        if (fee <= 0) return "";
        if (fee == Math.floor(fee)) return String.valueOf((long) fee);
        return String.valueOf(fee);
    }

    private void loadProfileFromFirebase(String email) {

        if (email == null || email.trim().isEmpty()) return;

        new Thread(() -> {

            DoctorDB doctor = null;
            try {
                doctor = new DoctorController().getDoctorByEmail(email.trim());
            } catch (Exception ex) {
                System.out.println("Profile load error: " + ex.getMessage());
            }

            final DoctorDB result = doctor;

            List<Map<String, Object>> docs;
            if (result != null
                    && result.getDocuments() != null
                    && !result.getDocuments().isEmpty()) {
                docs = result.getDocuments();
            } else {
                docs = new DoctorController().getDoctorDocuments(email.trim());
            }
            final List<Map<String, Object>> finalDocs = docs;

            System.out.println("📥 Documents for " + email + ": "
                    + (finalDocs == null ? "null" : finalDocs.size()));

            javafx.application.Platform.runLater(() -> {

                if (result == null) {
                    System.out.println("No Firestore profile for " + email);
                    return;
                }

                if (result.getFullName() != null) nameField.setText(result.getFullName());
                if (result.getEmail() != null) emailField.setText(result.getEmail());
                if (result.getPhoneNo() != null) phoneField.setText(result.getPhoneNo());
                if (result.getSpecialization() != null) specializationField.setText(result.getSpecialization());
                if (result.getqulification() != null) qualificationField.setText(result.getqulification());
                if (result.getMedicalRegistration() != null) registrationField.setText(result.getMedicalRegistration());
                if (result.getExperience() != null) experienceField.setText(result.getExperience());
                if (result.getCity() != null) cityField.setText(result.getCity());
                if (result.getAbout() != null) aboutField.setText(result.getAbout());

                if (result.getGender() != null) genderField.setText(result.getGender());
                if (result.getConsultationMode() != null) consultModeField.setText(result.getConsultationMode());
                consultFeeField.setText(formatFee(result.getConsultationFee()));
                
                // ✅ SET DUTY STATUS FROM DB
                if (result.getDutyStatus() != null && dutyStatusCombo != null) {
                    dutyStatusCombo.setValue(result.getDutyStatus());
                }

                if (result.getClinicName() != null) clinicNameField.setText(result.getClinicName());
                if (result.getClinicPhone() != null) clinicPhoneField.setText(result.getClinicPhone());
                if (result.getClinicAddress() != null) clinicAddressField.setText(result.getClinicAddress());
                if (result.getClinicTimings() != null) clinicTimingsField.setText(result.getClinicTimings());

                if (result.getHospitalDepartment() != null) hospitalDeptField.setText(result.getHospitalDepartment());
                if (result.getHospitalDesignation() != null) hospitalDesigField.setText(result.getHospitalDesignation());

                if (result.getType() != null && workplaceGroup != null) {
                    for (javafx.scene.control.Toggle t : workplaceGroup.getToggles()) {
                        if (t instanceof RadioButton
                                && ((RadioButton) t).getText().equalsIgnoreCase(result.getType())) {
                            t.setSelected(true);
                            break;
                        }
                    }
                }

                if (result.getSlots() != null && !result.getSlots().isEmpty()) {
                    slotsField.setText(String.join(", ", result.getSlots()));
                }

                if (ratingLabel != null) {
                    ratingLabel.setText("Rating: " + String.format("%.1f", result.getRating()) + " / 5.0");
                }

                if (!hospitalEntryList.isEmpty()) {
                    VBox first = hospitalEntryList.get(0);
                    if (first.getChildren().size() > 1
                            && first.getChildren().get(1) instanceof GridPane) {
                        GridPane grid = (GridPane) first.getChildren().get(1);
                        setEntryField(grid, 0, result.getHospitalName());
                        setEntryField(grid, 1, result.getHospitalPhone());
                        setEntryField(grid, 2, result.getAddress());
                        setEntryField(grid, 3, result.getHospitalTimings());
                    }
                }

                String photoUrl = result.getPhotoUrl();
                if (photoUrl != null
                        && !photoUrl.trim().isEmpty()
                        && !"null".equals(photoUrl.trim())
                        && photoUrl.trim().startsWith("http")
                        && imageContainer != null) {
                    try {
                        Image photo = new Image(photoUrl);
                        photo.progressProperty().addListener((o, ov, nv) -> {
                            if (nv.doubleValue() >= 1.0 || photo.isError()) {
                                if (photo.isError()) {
                                    System.out.println("⚠️ Photo load error: " + photo.getException());
                                } else {
                                    System.out.println("✅ Photo loaded from Cloudinary");
                                }
                            }
                        });
                        ImageView iv = new ImageView(photo);
                        iv.setFitWidth(110);
                        iv.setFitHeight(110);
                        iv.setPreserveRatio(true);
                        iv.setSmooth(true);
                        imageContainer.getChildren().clear();
                        imageContainer.getChildren().add(iv);
                    } catch (Exception ex) {
                        System.out.println("⚠️ Could not load photo: " + ex.getMessage());
                    }
                }

                if (finalDocs != null && !finalDocs.isEmpty()) {
                    documentEntries.getChildren().clear();
                    documentEntryList.clear();
                    documentHeaderList.clear();

                    for (Map<String, Object> doc : finalDocs) {
                        DocumentEntryView view = createDocumentEntry();
                        documentEntries.getChildren().add(view.entry);

                        String name = doc.get("name") == null ? "Document" : doc.get("name").toString();
                        String url  = doc.get("url") == null ? null : doc.get("url").toString();
                        String type = doc.get("type") == null ? "pdf" : doc.get("type").toString();

                        view.nameField.setText(name);

                        DocState st = new DocState();
                        st.name = name;
                        st.url = url;
                        st.type = type;
                        st.uploaded = true;   
                        view.entry.setUserData(st);

                        view.fileStatusLabel.setText("✓ Uploaded: " + name);
                        view.statusPill.setText("✓ Uploaded");
                        view.statusPill.getStyleClass().removeAll("pending-badge", "accepted-badge");
                        view.statusPill.getStyleClass().add("accepted-badge");
                        updateDocButtons(view);

                        System.out.println("✅ Document loaded: " + name + " -> " + url);
                    }

                    renumberDocumentEntries();
                }

                if (result.getFullName() != null) {
                    sidebarName.setText(result.getFullName());
                    sidebarInitials.setText(getInitials(result.getFullName()));
                }
                if (result.getEmail() != null) {
                    sidebarEmail.setText(result.getEmail());
                }
            });
        }).start();
    }

    private void setEntryField(GridPane grid, int index, String value) {
        if (value == null || index >= grid.getChildren().size()) return;
        Node box = grid.getChildren().get(index);
        if (box instanceof VBox
                && ((VBox) box).getChildren().size() > 1
                && ((VBox) box).getChildren().get(1) instanceof TextField) {
            ((TextField) ((VBox) box).getChildren().get(1)).setText(value);
        }
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "DR";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        }
        return ("" + parts[0].charAt(0)).toUpperCase();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox();
        sidebar.setPrefWidth(280);
        sidebar.setMinWidth(280);
        sidebar.setMaxWidth(280);
        sidebar.setPadding(new Insets(0, 15, 15, 15));
        sidebar.getStyleClass().add("sidebar");

        HBox brandSection = new HBox(12);
        brandSection.setAlignment(Pos.CENTER);
        brandSection.setPadding(new Insets(18, 10, 18, 10));

        Image logoImage = new Image(
                getClass().getResourceAsStream("/assets/images/HerHealthLogo.png"));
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
                createMenuButton("♧", "Consultations", consultationsAction, false),
                createMenuButton("♡", "Diet Plans", dietPlansAction, false),
                createMenuButton("✦", "AI Summary", aiSummaryAction, false),
                createMenuButton("♙", "Profile", profileAction, true),
                createMenuButton("♧", "Notifications", notificationsAction, false)
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebarInitials = new Label("DR");
        sidebarInitials.setMinSize(40, 40);
        sidebarInitials.setMaxSize(40, 40);
        sidebarInitials.setAlignment(Pos.CENTER);
        sidebarInitials.getStyleClass().add("avatar");

        sidebarName = new Label("Doctor");
        sidebarName.getStyleClass().add("doctor-name");

        sidebarEmail = new Label("");
        sidebarEmail.getStyleClass().add("doctor-email");

        VBox doctorInfo = new VBox(3, sidebarName, sidebarEmail);

        HBox userRow = new HBox(10, sidebarInitials, doctorInfo);
        userRow.setAlignment(Pos.CENTER_LEFT);

        Label logout = new Label("↪  Logout");
        logout.getStyleClass().add("logout-button");

        VBox userCard = new VBox(10, userRow, logout);
        userCard.setPadding(new Insets(12));
        userCard.getStyleClass().add("user-card");

        sidebar.getChildren().addAll(brandSection, menu, spacer, userCard);

        return sidebar;
    }

    private Button createMenuButton(String icon, String text, Runnable action, boolean active) {
        Button button = new Button(icon + "    " + text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(42);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(10, 14, 10, 14));
        button.setFocusTraversable(false);
        button.getStyleClass().add(active ? "menu-button-active" : "menu-button");
        button.setOnAction(event -> {
            if (action != null) action.run();
        });
        return button;
    }
}
