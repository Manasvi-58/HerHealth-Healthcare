package com.core2web.view.patient;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;
import javafx.stage.FileChooser;
import java.awt.Desktop;
// iText PDF Imports
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import com.core2web.controller.patient.PatientHistoryController;
import com.core2web.model.patient.PatientHistoryDB;
import com.core2web.model.user.UserSession;
import com.core2web.controller.ImageUploadController;
public class PatientHistoryPage {
    private final PatientHistoryController controller = new PatientHistoryController();
    private final Runnable onBack;
    private StackPane view;

    // Dynamic Email
    private String loggedInEmail;

    private volatile int fetchGeneration = 0;

    // Theme colors
    private final String LIGHT_BG = "#f4ccd8";
    private final String CARD_BG = "#FFFFFF";
    private final String TEXT_DARK = "#2D1F21";
    private final String SECTION_HEADER = "#8B6F75";
    private final String SIDEBAR_BG = "#5C2430";
    private final String BORDER_COLOR = "#F0E0E3";
    private final String ROW_BG = "#F8F2F4";
    private final String DANGER_RED = "#E74C3C";
    private final String SUCCESS_GREEN = "#27AE60";
    private final String PRIMARY_PINK = "#b7135b";

    // Fields
    private TextField patientIdField, patientNameField;
    private DatePicker dobPicker;
    private ComboBox<String> genderCombo, bloodGroupCombo;
    private TextArea allergiesArea, existingConditionsArea, currentMedicationsArea, prevDiagnosesArea,
            prevSurgeriesArea, familyHistoryArea, prevTreatmentArea;
    private Label mainTitle;

    public PatientHistoryPage(Runnable onBack, String patientEmail) {
        this.onBack = onBack;
        this.loggedInEmail = patientEmail != null ? patientEmail.trim() : "";
        if (!this.loggedInEmail.isEmpty()) {
            UserSession.getInstance().setEmail(this.loggedInEmail);
        }
        
        this.view = new StackPane();
        this.view.getChildren().add(buildView());
    }

    public StackPane getView() {
        return view;
    }

    public void refresh(String patientEmail) {
        this.loggedInEmail = patientEmail != null ? patientEmail.trim() : "";
        if (!this.loggedInEmail.isEmpty()) {
            UserSession.getInstance().setEmail(this.loggedInEmail);
        }
        fetchPatientData();
    }

    private VBox buildView() {
        VBox content = new VBox(22);
        content.setPadding(new Insets(28, 40, 40, 40));
        content.setStyle("-fx-background-color: " + LIGHT_BG + ";");

        content.getChildren().add(createHeader());

        VBox formCard = createFormCard();
        VBox.setVgrow(formCard, Priority.ALWAYS);
        content.getChildren().add(formCard);

        return content;
    }

    private HBox createHeader() {
        HBox headerRow = new HBox(15);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        
        VBox titleBox = new VBox(3);
        Label section = new Label("MEDICAL RECORDS");
        section.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px; -fx-font-weight: bold;");
        Label pageTitle = new Label("Patient History");
        pageTitle.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 32px; -fx-font-weight: bold;");
        Label pageSub = new Label("Complete patient medical record and history details.");
        pageSub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        titleBox.getChildren().addAll(section, pageTitle, pageSub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button topPdfBtn = new Button("📄 Download PDF");
        topPdfBtn.setStyle(
                "-fx-background-color: #fdebd3; -fx-text-fill: #d35d22; -fx-font-weight: bold;" +
                "-fx-background-radius: 22; -fx-padding: 10 22; -fx-cursor: hand; -fx-font-size: 13.5px;");
        topPdfBtn.setOnAction(e -> handleDownloadPDF());

        headerRow.getChildren().addAll(titleBox, spacer, topPdfBtn);
        return headerRow;
    }

    private void fetchPatientData() {
        if (patientIdField == null) return;

        final int myGeneration = ++fetchGeneration;

        String sessionEmail = UserSession.getLoggedInEmail();
        final String currentEmail = (this.loggedInEmail != null && !this.loggedInEmail.isEmpty()) 
                ? this.loggedInEmail 
                : (sessionEmail != null ? sessionEmail.trim() : "");

        Platform.runLater(() -> {
            if (myGeneration != fetchGeneration) return;
            clearAllFields();
            patientIdField.setText("Fetching...");
            patientIdField.setEditable(false);
            if (mainTitle != null) {
                mainTitle.setText("⏳ Loading Patient Record...");
            }
        });

        if (currentEmail == null || currentEmail.isEmpty()) {
            Platform.runLater(() -> {
                if (myGeneration != fetchGeneration) return;
                patientIdField.setText("ID_NOT_FOUND");
                showCustomAlert(false, "Error", "Patient email not found. Please login again.");
            });
            return;
        }

        new Thread(() -> {
            try {
                Map<String, Object> data = controller.getPatientDetails(currentEmail);

                Platform.runLater(() -> {
                    if (myGeneration != fetchGeneration) return;

                    if (data != null && !data.isEmpty()) {
                        Object patientIdObj = data.get("patientId");
                        String patientId = null;

                        if (patientIdObj != null && !patientIdObj.toString().trim().isEmpty()) {
                            patientId = patientIdObj.toString().trim();
                            patientIdField.setText(patientId);
                        } else {
                            patientIdField.setText("ID_NOT_FOUND");
                        }

                        Object nameObj = data.get("fullName");
                        if (nameObj != null && !nameObj.toString().trim().isEmpty()) {
                            patientNameField.setText(nameObj.toString().trim());
                        }

                        if (patientId != null && !patientId.equals("ID_NOT_FOUND")) {
                            loadExistingHistory(patientId, myGeneration);
                        } else {
                            clearHistoryFieldsOnly();
                            if (mainTitle != null) {
                                mainTitle.setText("➕ Add New Patient Record");
                            }
                        }

                    } else {
                        patientIdField.setText("ID_NOT_FOUND");
                        clearHistoryFieldsOnly();
                        if (mainTitle != null) {
                            mainTitle.setText("➕ Add New Patient Record");
                        }
                    }
                });

            } catch (Exception ex) {
                ex.printStackTrace();
                Platform.runLater(() -> {
                    if (myGeneration != fetchGeneration) return;
                    patientIdField.setText("ID_NOT_FOUND");
                    showCustomAlert(false, "Error", "Failed to fetch patient details.");
                });
            }
        }).start();
    }

    private void loadExistingHistory(String patientId, int myGeneration) {
        new Thread(() -> {
            try {
                PatientHistoryDB history = controller.getHistoryByPatientId(patientId);

                Platform.runLater(() -> {
                    if (myGeneration != fetchGeneration) return;

                    if (history == null) {
                        clearHistoryFieldsOnly();
                        if (mainTitle != null) {
                            mainTitle.setText("➕ Add New Patient Record");
                        }
                        return;
                    }

                    if (mainTitle != null) {
                        mainTitle.setText("✏️ Update Patient Record");
                    }

                    if (history.getPatientName() != null && !history.getPatientName().trim().isEmpty()) {
                        patientNameField.setText(history.getPatientName().trim());
                    }

                    if (history.getDob() != null && !history.getDob().trim().isEmpty()) {
                        LocalDate parsed = tryParseDob(history.getDob().trim());
                        dobPicker.setValue(parsed);
                    } else {
                        dobPicker.setValue(null);
                    }

                    if (history.getGender() != null && !history.getGender().trim().isEmpty()) {
                        genderCombo.setValue(history.getGender().trim());
                    }

                    if (history.getBloodGroup() != null && !history.getBloodGroup().trim().isEmpty()) {
                        bloodGroupCombo.setValue(history.getBloodGroup().trim());
                    }

                    allergiesArea.setText(safe(history.getAllergies()));
                    existingConditionsArea.setText(safe(history.getExistingConditions()));
                    currentMedicationsArea.setText(safe(history.getCurrentMedications()));
                    prevDiagnosesArea.setText(safe(history.getPrevDiagnoses()));
                    prevSurgeriesArea.setText(safe(history.getPrevSurgeries()));
                    familyHistoryArea.setText(safe(history.getFamilyHistory()));
                    prevTreatmentArea.setText(safe(history.getPrevTreatment()));
                });

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private LocalDate tryParseDob(String dob) {
        String[] patterns = {"dd MMM yyyy", "dd-MM-yyyy", "yyyy-MM-dd", "dd/MM/yyyy"};
        for (String p : patterns) {
            try {
                return LocalDate.parse(dob, DateTimeFormatter.ofPattern(p));
            } catch (Exception ignored) {}
        }
        return null;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void clearAllFields() {
        if (patientIdField != null) patientIdField.clear();
        if (patientNameField != null) patientNameField.clear();
        clearHistoryFieldsOnly();
    }

    private void clearHistoryFieldsOnly() {
        if (dobPicker != null) dobPicker.setValue(null);
        if (genderCombo != null) genderCombo.setValue("Female");
        if (bloodGroupCombo != null) bloodGroupCombo.setValue("O+");
        if (allergiesArea != null) allergiesArea.clear();
        if (existingConditionsArea != null) existingConditionsArea.clear();
        if (currentMedicationsArea != null) currentMedicationsArea.clear();
        if (prevDiagnosesArea != null) prevDiagnosesArea.clear();
        if (prevSurgeriesArea != null) prevSurgeriesArea.clear();
        if (familyHistoryArea != null) familyHistoryArea.clear();
        if (prevTreatmentArea != null) prevTreatmentArea.clear();
    }

    private VBox createFormCard() {
        VBox card = new VBox(0);
        card.setStyle("-fx-background-color: " + CARD_BG
                + "; -fx-background-radius: 18; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 3); -fx-border-color: "
                + BORDER_COLOR + "; -fx-border-radius: 18; -fx-border-width: 1;");

        ScrollPane formScroll = new ScrollPane();
        formScroll.setFitToWidth(true);
        formScroll.setStyle("-fx-background: " + CARD_BG + "; -fx-background-color: " + CARD_BG
                + "; -fx-border-color: transparent;");
        formScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        formScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        VBox formContent = new VBox(8);
        formContent.setPadding(new Insets(24));

        mainTitle = new Label("➕ Add New Patient Record");
        mainTitle.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        formContent.getChildren().addAll(mainTitle, createSeparator());

        // SECTION 1
        formContent.getChildren().add(createSectionLabel("👤", "Patient Details"));
        patientIdField = styledTextField("Fetching...");
        patientIdField.setEditable(false);
        patientNameField = styledTextField("Full name");

        HBox row1 = new HBox(12);
        row1.getChildren().addAll(
                growField(fieldBox("Patient ID *", patientIdField)),
                growField(fieldBox("Patient Name *", patientNameField))
        );
        formContent.getChildren().add(row1);

        dobPicker = new DatePicker();
        dobPicker.setMaxWidth(Double.MAX_VALUE);
        dobPicker.setStyle(styledPickerCSS());
        genderCombo = styledCombo(new String[]{"Female", "Male", "Other"}, "Female");
        bloodGroupCombo = styledCombo(
                new String[]{"O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"}, "O+");

        HBox row2 = new HBox(12);
        row2.getChildren().addAll(
                growField(fieldBox("Age / DOB", dobPicker)),
                growField(fieldBox("Gender", genderCombo)),
                growField(fieldBox("Blood Group", bloodGroupCombo))
        );
        formContent.getChildren().add(row2);

        allergiesArea = styledTextArea("Allergies", 2);
        existingConditionsArea = styledTextArea("Existing Conditions", 2);
        HBox row3 = new HBox(12);
        row3.getChildren().addAll(
                growField(fieldBox("Allergies", allergiesArea)),
                growField(fieldBox("Existing Medical Conditions", existingConditionsArea))
        );
        formContent.getChildren().add(row3);

        currentMedicationsArea = styledTextArea("Current Medications", 2);
        formContent.getChildren().add(fieldBox("Current Medications", currentMedicationsArea));
        formContent.getChildren().add(createSectionSeparator());

        // SECTION 2
        formContent.getChildren().add(createSectionLabel("📋", "Medical History"));
        prevDiagnosesArea = styledTextArea("Prev Diagnoses", 2);
        prevSurgeriesArea = styledTextArea("Prev Surgeries", 2);
        HBox h1 = new HBox(12);
        h1.getChildren().addAll(
                growField(fieldBox("Prev Diagnoses", prevDiagnosesArea)),
                growField(fieldBox("Prev Surgeries", prevSurgeriesArea))
        );
        formContent.getChildren().add(h1);

        familyHistoryArea = styledTextArea("Family History", 2);
        prevTreatmentArea = styledTextArea("Prev Treatment", 2);
        HBox h2 = new HBox(12);
        h2.getChildren().addAll(
                growField(fieldBox("Family History", familyHistoryArea)),
                growField(fieldBox("Prev Treatment", prevTreatmentArea))
        );
        formContent.getChildren().add(h2);
        formContent.getChildren().add(createSectionSeparator());

        // BUTTONS
        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button clearBtn = new Button("Clear All");
        clearBtn.setStyle("-fx-background-color: white; -fx-text-fill: " + TEXT_DARK
                + "; -fx-border-color: #D0C0C4; -fx-border-radius: 22; -fx-background-radius: 22; -fx-padding: 10 24; -fx-cursor: hand;");
        clearBtn.setOnAction(e -> clearForm());

        Button saveBtn = new Button("💾 Save Complete Record");
        saveBtn.setStyle("-fx-background-color: " + SIDEBAR_BG
                + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 22; -fx-padding: 10 28; -fx-cursor: hand;");
        saveBtn.setOnAction(e -> handleSave());

        btnRow.getChildren().addAll(clearBtn, saveBtn);
        formContent.getChildren().add(btnRow);

        formScroll.setContent(formContent);
        card.getChildren().add(formScroll);

        fetchPatientData();

        return card;
    }

    private void handleDownloadPDF() {
        String pid = patientIdField.getText();
        String pname = patientNameField.getText();

        if (pid.isEmpty() || pid.equals("ID_NOT_FOUND") || pid.equals("Fetching...")) {
            showCustomAlert(false, "Error", "Cannot generate PDF. Valid Patient ID is missing.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Patient Medical Record");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        
        String safeName = pname.isEmpty() ? "Patient" : pname.replace(" ", "_");
        fileChooser.setInitialFileName("Medical_Record_" + safeName + ".pdf");

        File file = fileChooser.showSaveDialog(view.getScene().getWindow());

        if (file != null) {
            createPDFDocument(file, pid, pname);
        }
    }

    private void createPDFDocument(File file, String pid, String pname) {
    new Thread(() -> {
        try {
            // ---------- 1) Local PDF create (iText) ----------
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD);
            Font sectionFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
            Font boldFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);

            Paragraph title = new Paragraph("HerHealth - Patient Medical Record", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Patient Details", sectionFont));
            document.add(new Paragraph(" "));
            PdfPTable basicTable = new PdfPTable(2);
            basicTable.setWidthPercentage(100);
            basicTable.setSpacingAfter(20);

            addTableRow(basicTable, "Patient ID:", pid, boldFont, normalFont);
            addTableRow(basicTable, "Patient Name:", pname, boldFont, normalFont);

            String dob = dobPicker.getValue() != null
                    ? dobPicker.getValue().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                    : "N/A";
            addTableRow(basicTable, "Date of Birth / Age:", dob, boldFont, normalFont);
            addTableRow(basicTable, "Gender:", genderCombo.getValue(), boldFont, normalFont);
            addTableRow(basicTable, "Blood Group:", bloodGroupCombo.getValue(), boldFont, normalFont);
            addTableRow(basicTable, "Allergies:", allergiesArea.getText(), boldFont, normalFont);
            addTableRow(basicTable, "Existing Conditions:", existingConditionsArea.getText(), boldFont, normalFont);
            addTableRow(basicTable, "Current Medications:", currentMedicationsArea.getText(), boldFont, normalFont);
            document.add(basicTable);

            document.add(new Paragraph("Medical History", sectionFont));
            document.add(new Paragraph(" "));
            PdfPTable historyTable = new PdfPTable(2);
            historyTable.setWidthPercentage(100);
            historyTable.setWidths(new float[]{1.2f, 2.5f});
            historyTable.setSpacingAfter(20);

            addTableRow(historyTable, "Previous Diagnoses:", prevDiagnosesArea.getText(), boldFont, normalFont);
            addTableRow(historyTable, "Previous Surgeries:", prevSurgeriesArea.getText(), boldFont, normalFont);
            addTableRow(historyTable, "Family History:", familyHistoryArea.getText(), boldFont, normalFont);
            addTableRow(historyTable, "Previous Treatment:", prevTreatmentArea.getText(), boldFont, normalFont);
            document.add(historyTable);

            document.add(new Paragraph(" "));
            Paragraph footer = new Paragraph(
                    "Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")),
                    normalFont);
            footer.setAlignment(Element.ALIGN_RIGHT);
            document.add(footer);
            document.close();

            System.out.println("✅ Local PDF saved: " + file.getAbsolutePath());

            // ---------- 2) Upload to Cloudinary ----------
            Platform.runLater(() ->
                    showCustomAlert(true, "Uploading...", "PDF created.\nUploading to cloud..."));

            ImageUploadController uploader = new ImageUploadController();
            String cloudUrl = uploader.documentUpload(file);

            if (cloudUrl == null || cloudUrl.trim().isEmpty()) {
                Platform.runLater(() -> {
                    showCustomAlert(false, "Upload Failed",
                            "PDF saved on device but Cloudinary upload failed.\nFile: " + file.getName());
                    openPdfLocally(file);
                });
                return;
            }

            System.out.println("☁️ Cloudinary PDF URL: " + cloudUrl);

            // ---------- 3) Save URL to Firebase ----------
            String email = (loggedInEmail != null && !loggedInEmail.isEmpty())
                    ? loggedInEmail
                    : UserSession.getLoggedInEmail();

            boolean saved = controller.saveHistoryPdfUrl(pid, email, pname, cloudUrl);

            Platform.runLater(() -> {
                if (saved) {
                    showCustomAlert(true, "PDF Ready",
                            "Success!\nPDF uploaded to cloud.\nURL saved for Doctor/Hospital access.\n\n"
                                    + file.getName());
                } else {
                    showCustomAlert(false, "Partial Success",
                            "PDF uploaded to Cloudinary but Firebase URL save failed.\n"
                                    + "URL:\n" + cloudUrl);
                }
                openPdfLocally(file);
            });

        } catch (Exception e) {
            e.printStackTrace();
            Platform.runLater(() ->
                    showCustomAlert(false, "Error", "Failed to generate/upload PDF.\n" + e.getMessage()));
        }
    }).start();
}

private void openPdfLocally(File file) {
    try {
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(file);
        }
    } catch (Exception ex) {
        System.err.println("Could not open PDF automatically: " + ex.getMessage());
    }
}

   /*  private void createPDFDocument(File file, String pid, String pname) {
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD);
            Font sectionFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
            Font boldFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);

            // 1. Title
            Paragraph title = new Paragraph("HerHealth - Patient Medical Record", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            // 2. Patient Details Table
            document.add(new Paragraph("Patient Details", sectionFont));
            document.add(new Paragraph(" "));
            PdfPTable basicTable = new PdfPTable(2);
            basicTable.setWidthPercentage(100);
            basicTable.setSpacingAfter(20);

            addTableRow(basicTable, "Patient ID:", pid, boldFont, normalFont);
            addTableRow(basicTable, "Patient Name:", pname, boldFont, normalFont);
            
            String dob = dobPicker.getValue() != null ? dobPicker.getValue().format(DateTimeFormatter.ofPattern("dd MMM yyyy")) : "N/A";
            addTableRow(basicTable, "Date of Birth / Age:", dob, boldFont, normalFont);
            addTableRow(basicTable, "Gender:", genderCombo.getValue(), boldFont, normalFont);
            addTableRow(basicTable, "Blood Group:", bloodGroupCombo.getValue(), boldFont, normalFont);
            
            addTableRow(basicTable, "Allergies:", allergiesArea.getText(), boldFont, normalFont);
            addTableRow(basicTable, "Existing Conditions:", existingConditionsArea.getText(), boldFont, normalFont);
            addTableRow(basicTable, "Current Medications:", currentMedicationsArea.getText(), boldFont, normalFont);
            document.add(basicTable);

            // 3. Medical History Table
            document.add(new Paragraph("Medical History", sectionFont));
            document.add(new Paragraph(" "));
            PdfPTable historyTable = new PdfPTable(2);
            historyTable.setWidthPercentage(100);
            historyTable.setWidths(new float[]{1.2f, 2.5f});
            historyTable.setSpacingAfter(20);

            addTableRow(historyTable, "Previous Diagnoses:", prevDiagnosesArea.getText(), boldFont, normalFont);
            addTableRow(historyTable, "Previous Surgeries:", prevSurgeriesArea.getText(), boldFont, normalFont);
            addTableRow(historyTable, "Family History:", familyHistoryArea.getText(), boldFont, normalFont);
            addTableRow(historyTable, "Previous Treatment:", prevTreatmentArea.getText(), boldFont, normalFont);
            document.add(historyTable);

            // 4. Footer
            document.add(new Paragraph(" "));
            Paragraph footer = new Paragraph("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")), normalFont);
            footer.setAlignment(Element.ALIGN_RIGHT);
            document.add(footer);

            document.close();

            Platform.runLater(() -> {
                showCustomAlert(true, "PDF Generated", "Success!\nPDF saved as:\n" + file.getName());

                try {
                    if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().open(file);
                    }
                } catch (Exception ex) {
                    System.err.println("Could not open PDF file automatically: " + ex.getMessage());
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Platform.runLater(() -> showCustomAlert(false, "Error", "Failed to generate PDF."));
        }
    }

 */   private void addTableRow(PdfPTable table, String label, String value, Font bold, Font normal) {
        table.addCell(new PdfPCell(new Paragraph(label, bold)));
        table.addCell(new PdfPCell(new Paragraph(value == null || value.trim().isEmpty() ? "N/A" : value, normal)));
    }

    private void handleSave() {
        String pid = patientIdField.getText() != null ? patientIdField.getText().trim() : "";
        String pname = patientNameField.getText() != null ? patientNameField.getText().trim() : "";

        if (pid.isEmpty() || pid.equals("ID_NOT_FOUND") || pid.equals("Fetching...")) {
            showCustomAlert(false, "Error", "Valid Patient ID is missing. Please wait or re-login.");
            return;
        }
        if (pname.isEmpty()) {
            showCustomAlert(false, "Incomplete", "Patient Name is required.");
            return;
        }

        PatientHistoryDB model = new PatientHistoryDB();
        model.setPatientId(pid);
        model.setPatientName(pname);
        model.setDob(
                dobPicker.getValue() != null
                        ? dobPicker.getValue().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                        : "");
        model.setGender(genderCombo.getValue());
        model.setBloodGroup(bloodGroupCombo.getValue());
        model.setAllergies(allergiesArea.getText());
        model.setExistingConditions(existingConditionsArea.getText());
        model.setCurrentMedications(currentMedicationsArea.getText());
        model.setPrevDiagnoses(prevDiagnosesArea.getText());
        model.setPrevSurgeries(prevSurgeriesArea.getText());
        model.setFamilyHistory(familyHistoryArea.getText());
        model.setPrevTreatment(prevTreatmentArea.getText());
        model.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")));

        new Thread(() -> {
            boolean success = controller.saveHistory(model);
            Platform.runLater(() -> {
                if (success) {
                    showCustomAlert(true, "Success", "Patient history saved successfully!");
                    if (mainTitle != null) {
                        mainTitle.setText("✏️ Update Patient Record");
                    }
                } else {
                    showCustomAlert(false, "Error", "Failed to save data to Firebase.");
                }
            });
        }).start();
    }

    private void showCustomAlert(boolean isSuccess, String title, String message) {
        VBox overlay = new VBox();
        overlay.setAlignment(Pos.CENTER);
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.4);");

        VBox alertBox = new VBox(15);
        alertBox.setMaxWidth(400);
        alertBox.setPadding(new Insets(30));
        alertBox.setAlignment(Pos.CENTER);
        alertBox.setStyle(
                "-fx-background-color: white; -fx-background-radius: 16; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 4);");

        Label icon = new Label(isSuccess ? "✅" : "⚠️");
        icon.setStyle("-fx-font-size: 45px; -fx-text-fill: " + (isSuccess ? SUCCESS_GREEN : DANGER_RED) + ";");

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label msgLbl = new Label(message);
        msgLbl.setWrapText(true);
        msgLbl.setTextAlignment(TextAlignment.CENTER);

        Button okBtn = new Button("OK");
        okBtn.setStyle("-fx-background-color: " + (isSuccess ? SUCCESS_GREEN : PRIMARY_PINK)
                + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 28; -fx-background-radius: 20; -fx-cursor: hand;");
        okBtn.setOnAction(e -> view.getChildren().remove(overlay));

        alertBox.getChildren().addAll(icon, titleLbl, msgLbl, okBtn);
        overlay.getChildren().add(alertBox);
        Platform.runLater(() -> view.getChildren().add(overlay));
    }

    private void clearForm() {
        clearAllFields();
        if (mainTitle != null) mainTitle.setText("➕ Add New Patient Record");
        fetchPatientData();
    }

    private TextField styledTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color: " + ROW_BG
                + "; -fx-background-radius: 12; -fx-border-color: #E0D0D5; -fx-border-radius: 12; -fx-padding: 10 14; -fx-font-size: 13px;");
        return tf;
    }

    private TextArea styledTextArea(String prompt, int rows) {
        TextArea ta = new TextArea();
        ta.setPromptText(prompt);
        ta.setPrefRowCount(rows);
        ta.setWrapText(true);
        ta.setStyle("-fx-background-color: " + ROW_BG
                + "; -fx-background-radius: 12; -fx-border-color: #E0D0D5; -fx-border-radius: 12; -fx-font-size: 13px;");
        return ta;
    }

    private ComboBox<String> styledCombo(String[] items, String defaultVal) {
        ComboBox<String> cb = new ComboBox<>();
        cb.getItems().addAll(items);
        cb.setValue(defaultVal);
        cb.setMaxWidth(Double.MAX_VALUE);
        cb.setStyle("-fx-background-color: " + ROW_BG
                + "; -fx-background-radius: 12; -fx-border-color: #E0D0D5; -fx-border-radius: 12; -fx-padding: 4 8;");
        return cb;
    }

    private String styledPickerCSS() {
        return "-fx-background-color: " + ROW_BG
                + "; -fx-background-radius: 12; -fx-border-color: #E0D0D5; -fx-border-radius: 12;";
    }

    private VBox fieldBox(String labelText, javafx.scene.Node input) {
        VBox box = new VBox(6);
        Label l = new Label(labelText);
        l.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        box.getChildren().addAll(l, input);
        if (input instanceof Region)
            ((Region) input).setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private VBox growField(VBox fieldBox) {
        HBox.setHgrow(fieldBox, Priority.ALWAYS);
        return fieldBox;
    }

    private HBox createSectionLabel(String icon, String title) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 0, 4, 0));
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 16px;");
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 16px; -fx-font-weight: bold;");
        Region line = new Region();
        line.setMinHeight(1);
        line.setMaxHeight(1);
        HBox.setHgrow(line, Priority.ALWAYS);
        line.setStyle("-fx-background-color: " + BORDER_COLOR + ";");
        row.getChildren().addAll(iconLbl, titleLbl, line);
        return row;
    }

    private Region createSeparator() {
        Region sep = new Region();
        sep.setMinHeight(1);
        sep.setMaxHeight(1);
        sep.setStyle("-fx-background-color: " + BORDER_COLOR + ";");
        VBox.setMargin(sep, new Insets(10, 0, 10, 0));
        return sep;
    }

    private Region createSectionSeparator() {
        Region sep = new Region();
        sep.setMinHeight(1);
        sep.setMaxHeight(1);
        sep.setStyle("-fx-background-color: " + BORDER_COLOR + ";");
        VBox.setMargin(sep, new Insets(10, 0, 6, 0));
        return sep;
    }
}
