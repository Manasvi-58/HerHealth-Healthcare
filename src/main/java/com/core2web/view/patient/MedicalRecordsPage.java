
package com.core2web.view.patient;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import com.core2web.controller.patient.MedicalRecordController;
import com.core2web.model.patient.MedicalRecord;
import com.core2web.model.patient.RecordMarker;

public class MedicalRecordsPage {

    private final Runnable onBack;
    private VBox rootContainer;
    private final MedicalRecordController controller;

    // Theme Colors
    private final String LIGHT_BG = "#f8dbe3";
    private final String CARD_BG = "#FFFFFF";
    private final String TEXT_DARK = "#170b23";
    private final String TEXT_BODY = "#613045";
    private final String SECTION_HEADER = "#855065";
    private final String BORDER_COLOR = "#f3c2cd";
    private final String ACCENT_DARK = "#3d1f2b";
    private final String ACCENT_DARK_HOVER = "#2a1520";
    private final String ACCENT_PINK = "#b7135b";
    private final String NORMAL_GREEN = "#2e7d32";
    private final String NORMAL_BG = "#e8f5e9";
    private final String LOW_ORANGE = "#e65100";
    private final String LOW_BG = "#fff3e0";
    private final String FLAG_RED = "#d32f2f";
    private final String FLAG_BG = "#fdecee";
    private final String REVIEWED_BLUE = "#5C7CFA";
    private final String REVIEWED_BG = "#EDF1FF";
    private final String ROW_BG = "#FDF5F7";

    private final String CARD_STYLE =
        "-fx-background-color: #FFFFFF; -fx-background-radius: 18;" +
        "-fx-border-color: #f3c2cd; -fx-border-width: 1.5; -fx-border-radius: 18;" +
        "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.05), 15, 0.1, 0, 4);";

    private List<MedicalRecord> records = new ArrayList<>();
    private MedicalRecord selectedReport;

    private VBox reportsListContainer;
    private VBox latestAnalysisContainer;

    public MedicalRecordsPage(Runnable onBack) {
        this(onBack, new MedicalRecordController());
    }

    public MedicalRecordsPage(Runnable onBack, MedicalRecordController controller) {
        this.onBack = onBack;
        this.controller = controller;
    }

    public VBox getView() {
        rootContainer = new VBox();
        rootContainer.setFillWidth(true);
        rootContainer.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        showLoadingAndFetch();
        return rootContainer;
    }

    private void showLoadingAndFetch() {
        rootContainer.getChildren().clear();
        VBox loading = new VBox(15);
        loading.setAlignment(Pos.CENTER);
        loading.setPadding(new Insets(100));

        ProgressIndicator pi = new ProgressIndicator();
        pi.setStyle("-fx-accent: " + ACCENT_DARK + ";");
        Label lbl = new Label("Fetching your health records from database...");
        lbl.setStyle("-fx-text-fill: " + TEXT_BODY + "; -fx-font-weight: bold; -fx-font-size: 15px;");

        loading.getChildren().addAll(pi, lbl);
        rootContainer.getChildren().add(loading);

        Thread fetchThread = new Thread(() -> {
            List<MedicalRecord> list = controller.loadRecords();
            Platform.runLater(() -> {
                this.records = list;
                this.selectedReport = records.isEmpty() ? null : records.get(0);
                showMainView();
            });
        });
        fetchThread.setDaemon(true);
        fetchThread.start();
    }

    private void showMainView() {
        rootContainer.getChildren().clear();

        VBox content = new VBox(22);
        content.setPadding(new Insets(35, 40, 40, 40));

        // HEADER
        HBox headerRow = new HBox(15);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(3);
        Label myHealth = new Label("MY HEALTH");
        myHealth.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px; -fx-font-weight: bold;");
        Label pageTitle = new Label("Medical Records");
        pageTitle.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 32px; -fx-font-weight: bold;");
        Label pageSub = new Label("All your lab reports, scans and prescriptions in one place.");
        pageSub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(myHealth, pageTitle, pageSub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button uploadBtn = new Button("⬆ Upload report");
        String btnStyle = "-fx-background-color: " + ACCENT_DARK + "; -fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 25; -fx-padding: 12 26; -fx-cursor: hand;";
        uploadBtn.setStyle(btnStyle);
        uploadBtn.setOnAction(e -> showUploadView());

        headerRow.getChildren().addAll(titleBox, spacer, uploadBtn);
        content.getChildren().add(headerRow);

        if (records.isEmpty()) {
            VBox empty = createEmptyState();
            content.getChildren().add(empty);
        } else {
            HBox mainRow = new HBox(22);
            latestAnalysisContainer = new VBox();
            HBox.setHgrow(latestAnalysisContainer, Priority.ALWAYS);
            renderLatestAnalysis();

            VBox listCard = createReportsListCard();
            listCard.setMinWidth(360);
            listCard.setPrefWidth(400);

            mainRow.getChildren().addAll(latestAnalysisContainer, listCard);
            content.getChildren().add(mainRow);
        }

        rootContainer.getChildren().add(content);
    }

    private VBox createEmptyState() {
        VBox box = new VBox(15);
        box.setStyle(CARD_STYLE);
        box.setPadding(new Insets(50));
        box.setAlignment(Pos.CENTER);

        Label emptyIcon = new Label("📂");
        emptyIcon.setStyle("-fx-font-size: 48px;");
        Label emptyTitle = new Label("No health records found.");
        emptyTitle.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 18px; -fx-font-weight: bold;");
        Label emptySub = new Label("All documents uploaded using this email address will appear here.");
        emptySub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");

        box.getChildren().addAll(emptyIcon, emptyTitle, emptySub);
        return box;
    }

    private void renderLatestAnalysis() {
        if (selectedReport == null) return;

        VBox card = new VBox(16);
        card.setPadding(new Insets(24));
        card.setStyle(CARD_STYLE);

        VBox titleBox = new VBox(3);
        Label title = new Label("Document Information");
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        Label sub = new Label(selectedReport.getReportName() + " · " + selectedReport.getDate());
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12.5px;");
        titleBox.getChildren().addAll(title, sub);
        card.getChildren().add(titleBox);

        // Document Details Box
        VBox infoBox = new VBox(10);
        infoBox.setPadding(new Insets(16));
        infoBox.setStyle("-fx-background-color: " + ROW_BG + "; -fx-background-radius: 14;");

        Label providerLbl = new Label("🏥 Lab/Hospital: " + selectedReport.getProvider());
        providerLbl.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13.5px;");

        Label notesLbl = new Label("📝 Summary: " + selectedReport.getSummary());
        notesLbl.setWrapText(true);
        notesLbl.setStyle("-fx-text-fill: " + TEXT_BODY + "; -fx-font-size: 13px;");

        if (selectedReport.getFileName() != null && !selectedReport.getFileName().isEmpty()) {
            Label fileNameLbl = new Label("📄 File: " + selectedReport.getFileName());
            fileNameLbl.setStyle("-fx-text-fill: " + TEXT_BODY + "; -fx-font-size: 13px;");
            infoBox.getChildren().addAll(providerLbl, notesLbl, fileNameLbl);
        } else {
            infoBox.getChildren().addAll(providerLbl, notesLbl);
        }
        card.getChildren().add(infoBox);

        // Display test values
        if (selectedReport.getMarkers() != null && !selectedReport.getMarkers().isEmpty()) {
            Label valTitle = new Label("Recorded Test Values:");
            valTitle.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-weight: bold; -fx-font-size: 14px;");
            card.getChildren().add(valTitle);

            for (RecordMarker m : selectedReport.getMarkers()) {
                HBox r = new HBox(12);
                r.setPadding(new Insets(10, 15, 10, 15));
                r.setStyle("-fx-background-color: #ffffff; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 10; -fx-background-radius: 10;");
                r.setAlignment(Pos.CENTER_LEFT);

                Label nm = new Label(m.getName());
                nm.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-weight: bold;");

                Region rSp = new Region();
                HBox.setHgrow(rSp, Priority.ALWAYS);

                Label val = new Label(m.getValue());
                val.setStyle("-fx-text-fill: " + TEXT_DARK + ";");

                Label status = new Label(m.getStatus());
                status.setStyle("-fx-background-color: " + m.getStatusBg() + "; -fx-text-fill: " + m.getStatusColor() + "; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-padding: 3 8; -fx-background-radius: 8;");

                r.getChildren().addAll(nm, rSp, val, status);
                card.getChildren().add(r);
            }
        }

        // Open attached file from Firebase URL
        if (selectedReport.getFileUrl() != null && !selectedReport.getFileUrl().isEmpty()) {
            Button openBtn = new Button("📎 View Attached Document");
            openBtn.setStyle("-fx-background-color: " + ACCENT_DARK + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 10 20; -fx-cursor: hand;");
            openBtn.setOnAction(e -> {
                try {
                    java.awt.Desktop.getDesktop().browse(new java.net.URI(selectedReport.getFileUrl()));
                } catch (Exception ex) {
                    ex.printStackTrace();
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Could not open document.\nURL: " + selectedReport.getFileUrl());
                    alert.showAndWait();
                }
            });
            card.getChildren().add(openBtn);
        } else {
            Label noFileLbl = new Label("⚠ No document attached to this record.");
            noFileLbl.setStyle("-fx-text-fill: " + LOW_ORANGE + "; -fx-font-size: 12px; -fx-font-weight: bold;");
            card.getChildren().add(noFileLbl);
        }

        latestAnalysisContainer.getChildren().setAll(card);
    }

    private VBox createReportsListCard() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(24));
        card.setStyle(CARD_STYLE);

        Label title = new Label("Your Reports");
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        card.getChildren().add(title);

        reportsListContainer = new VBox(10);
        rebuildReportsList();

        ScrollPane scroll = new ScrollPane(reportsListContainer);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        scroll.setPrefHeight(400);

        card.getChildren().add(scroll);
        return card;
    }

    private void rebuildReportsList() {
        reportsListContainer.getChildren().clear();
        for (MedicalRecord report : records) {
            HBox row = createReportRow(report);
            reportsListContainer.getChildren().add(row);
        }
    }

    private HBox createReportRow(MedicalRecord report) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 16, 12, 16));
        boolean isSelected = report == selectedReport;
        row.setStyle(
            "-fx-background-color: " + (isSelected ? "#F5E0EA" : ROW_BG) + ";" +
            "-fx-background-radius: 12; -fx-cursor: hand;" +
            (isSelected ? "-fx-border-color: " + ACCENT_DARK + "; -fx-border-radius: 12; -fx-border-width: 1.5;" : "")
        );

        VBox info = new VBox(3);
        Label name = new Label(report.getReportName());
        name.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;");

        String metaText = report.getDate() + " · " + report.getProvider();
        if (report.getFileUrl() != null && !report.getFileUrl().isEmpty()) {
            metaText += " · 📎";
        }
        Label meta = new Label(metaText);
        meta.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");
        info.getChildren().addAll(name, meta);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        VBox rightSide = new VBox(4);
        rightSide.setAlignment(Pos.CENTER_RIGHT);

        Label statusTag = new Label(report.getStatusText());
        statusTag.setStyle("-fx-background-color: " + report.getStatusBg() + "; -fx-text-fill: " + report.getStatusColor() + "; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 8; -fx-background-radius: 10;");

        Button delBtn = new Button("✕");
        delBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + FLAG_RED + "; -fx-cursor: hand; -fx-font-size: 12px;");
        delBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Delete this medical record permanently?", ButtonType.YES, ButtonType.NO);
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    Thread dThread = new Thread(() -> {
                        boolean ok = controller.deleteRecord(report);
                        Platform.runLater(() -> {
                            if (ok) {
                                records.remove(report);
                                selectedReport = records.isEmpty() ? null : records.get(0);
                                showMainView();
                            }
                        });
                    });
                    dThread.setDaemon(true);
                    dThread.start();
                }
            });
        });

        rightSide.getChildren().addAll(statusTag, delBtn);
        row.getChildren().addAll(info, sp, rightSide);

        row.setOnMouseClicked(e -> {
            selectedReport = report;
            renderLatestAnalysis();
            rebuildReportsList();
        });

        return row;
    }

    private void showUploadView() {
        rootContainer.getChildren().clear();

        VBox content = new VBox(22);
        content.setPadding(new Insets(35, 40, 40, 40));

        Button backBtn = new Button("⟵ Back");
        backBtn.setStyle("-fx-background-color: white; -fx-text-fill: " + ACCENT_DARK + "; -fx-font-weight: bold; -fx-background-radius: 20; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 20; -fx-padding: 8 20; -fx-cursor: hand;");
        backBtn.setOnAction(e -> showMainView());

        VBox titleBox = new VBox(5);
        Label title = new Label("📂 Add New Medical Record");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("Fill details below. Attached documents will upload directly to Firebase Secure Storage.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + ";");
        titleBox.getChildren().addAll(title, sub);

        VBox formCard = new VBox(15);
        formCard.setStyle(CARD_STYLE);
        formCard.setPadding(new Insets(30));
        formCard.setMaxWidth(700);

        // ========== FILE SELECT (REQUIRED) ==========
        Label fileLblTitle = new Label("Attach document (PDF or Image) *");
        fileLblTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: " + TEXT_BODY + ";");

        HBox fileRow = new HBox(12);
        fileRow.setAlignment(Pos.CENTER_LEFT);

        Button attachBtn = new Button("📎 Select File");
        attachBtn.setStyle("-fx-background-color: white; -fx-text-fill: " + ACCENT_DARK + "; -fx-border-color: " + ACCENT_DARK + "; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 8 16; -fx-cursor: hand;");

        Label fileLblStatus = new Label("No document chosen.");
        fileLblStatus.setStyle("-fx-text-fill: " + SECTION_HEADER + ";");

        // Holds selected file for save action
        final File[] selectHolder = { null };

        attachBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select Medical Report");
            chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PDF / Images", "*.pdf", "*.jpg", "*.jpeg", "*.png"),
                new FileChooser.ExtensionFilter("PDF Files", "*.pdf"),
                new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png")
            );

            File file = chooser.showOpenDialog(rootContainer.getScene().getWindow());
            if (file != null && file.exists()) {
                selectHolder[0] = file;
                fileLblStatus.setText("✅ Selected: " + file.getName() + "  (" + formatFileSize(file.length()) + ")");
                fileLblStatus.setStyle("-fx-text-fill: " + NORMAL_GREEN + "; -fx-font-weight: bold;");
                System.out.println("[UI] File selected: " + file.getAbsolutePath());
            } else {
                System.out.println("[UI] File selection cancelled.");
            }
        });
        fileRow.getChildren().addAll(attachBtn, fileLblStatus);

        TextField nameField = styledTextField("Document Title (e.g. Blood Test, Thyroid Scan)");
        TextField providerField = styledTextField("Provider Name / Hospital");

        DatePicker dPicker = new DatePicker(LocalDate.now());
        dPicker.setMaxWidth(Double.MAX_VALUE);
        dPicker.setPrefHeight(45);
        dPicker.setStyle("-fx-background-color: white; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 12;");

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("Normal", "Reviewed", "Pending", "Critical");
        statusCombo.setValue("Normal");
        statusCombo.setMaxWidth(Double.MAX_VALUE);
        statusCombo.setPrefHeight(45);
        statusCombo.setStyle("-fx-background-color: white; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 12;");

        TextArea summaryText = new TextArea();
        summaryText.setPromptText("Enter summary notes or remarks here...");
        summaryText.setPrefRowCount(3);
        summaryText.setWrapText(true);
        summaryText.setStyle("-fx-control-inner-background: white; -fx-background-color: white; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 12;");

        // Dynamic Markers
        Label markersTitle = new Label("Individual Marker Ranges (Optional)");
        markersTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        VBox markersWrapper = new VBox(8);
        List<HBox> activeMarkers = new ArrayList<>();

        Button addValueBtn = new Button("+ Add Marker Value");
        addValueBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + ACCENT_PINK + "; -fx-border-color: " + ACCENT_PINK + "; -fx-border-radius: 12; -fx-cursor: hand; -fx-padding: 6 12;");
        addValueBtn.setOnAction(evt -> {
            HBox markerRow = createMarkerInputRow(markersWrapper, activeMarkers);
            activeMarkers.add(markerRow);
            markersWrapper.getChildren().add(markerRow);
        });

        VBox markerSec = new VBox(10, markersTitle, markersWrapper, addValueBtn);

        Label processStatus = new Label();
        processStatus.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        processStatus.setVisible(false);
        processStatus.setWrapText(true);

        HBox actRow = new HBox(12);
        actRow.setAlignment(Pos.CENTER);

        Button saveBtn = new Button("✓ Save File to Firebase");
        saveBtn.setStyle("-fx-background-color: " + ACCENT_DARK + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 25; -fx-pref-height: 48; -fx-pref-width: 240; -fx-cursor: hand;");

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: white; -fx-text-fill: " + TEXT_DARK + "; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 25; -fx-background-radius: 25; -fx-pref-height: 48; -fx-pref-width: 120; -fx-cursor: hand;");
        cancelBtn.setOnAction(e -> showMainView());
        actRow.getChildren().addAll(saveBtn, cancelBtn);

        // ================== SAVE ACTION (FILE + URL GENERATION) ==================
        saveBtn.setOnAction(e -> {

            // 1) Title required
            String titleStr = nameField.getText().trim();
            if (titleStr.isEmpty()) {
                nameField.setStyle("-fx-background-color: #FFEBEE; -fx-border-color: " + FLAG_RED + "; -fx-border-radius: 12; -fx-padding: 10 14;");
                nameField.setPromptText("⚠ Record Name Required");
                processStatus.setText("⚠ Please enter Document Title.");
                processStatus.setStyle("-fx-text-fill: " + FLAG_RED + "; -fx-font-weight: bold;");
                processStatus.setVisible(true);
                return;
            }

            // 2) FILE REQUIRED — without file, fileUrl will always be null
            if (selectHolder[0] == null || !selectHolder[0].exists()) {
                processStatus.setText("⚠ Please select a PDF or Image file first! (📎 Select File)");
                processStatus.setStyle("-fx-text-fill: " + FLAG_RED + "; -fx-font-weight: bold;");
                processStatus.setVisible(true);
                attachBtn.setStyle("-fx-background-color: #FFEBEE; -fx-text-fill: " + FLAG_RED + "; -fx-border-color: " + FLAG_RED + "; -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 8 16; -fx-cursor: hand;");
                System.err.println("[UI ERROR] Save blocked — no file selected. fileUrl would be null.");
                return;
            }

            saveBtn.setDisable(true);
            cancelBtn.setDisable(true);
            processStatus.setText("⏳ Uploading file to Firebase Storage & generating URL...");
            processStatus.setStyle("-fx-text-fill: " + ACCENT_PINK + "; -fx-font-weight: bold;");
            processStatus.setVisible(true);

            String provStr = providerField.getText().trim().isEmpty() ? "Self Added" : providerField.getText().trim();
            String dateStr = dPicker.getValue() != null
                ? dPicker.getValue().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                : LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
            String comboStatus = statusCombo.getValue() != null ? statusCombo.getValue() : "Normal";

            final String statusColor;
            final String statusBg;
            if ("Pending".equals(comboStatus)) {
                statusColor = LOW_ORANGE;
                statusBg = LOW_BG;
            } else if ("Critical".equals(comboStatus)) {
                statusColor = FLAG_RED;
                statusBg = FLAG_BG;
            } else if ("Reviewed".equals(comboStatus)) {
                statusColor = REVIEWED_BLUE;
                statusBg = REVIEWED_BG;
            } else {
                statusColor = NORMAL_GREEN;
                statusBg = NORMAL_BG;
            }

            String notesRaw = summaryText.getText() != null ? summaryText.getText().trim() : "";
            final String finalNotes = notesRaw.isEmpty() ? "No added details." : notesRaw;

            List<RecordMarker> finalMarkers = new ArrayList<>();
            for (HBox rowObj : activeMarkers) {
                TextField mN = (TextField) rowObj.getChildren().get(0);
                TextField mV = (TextField) rowObj.getChildren().get(1);
                @SuppressWarnings("unchecked")
                ComboBox<String> mS = (ComboBox<String>) rowObj.getChildren().get(2);

                if (!mN.getText().trim().isEmpty()) {
                    final String mc;
                    final String mb;
                    if ("Low".equals(mS.getValue())) {
                        mc = LOW_ORANGE;
                        mb = LOW_BG;
                    } else if ("High".equals(mS.getValue())) {
                        mc = FLAG_RED;
                        mb = FLAG_BG;
                    } else {
                        mc = NORMAL_GREEN;
                        mb = NORMAL_BG;
                    }
                    finalMarkers.add(new RecordMarker(
                        mN.getText().trim(),
                        mV.getText().trim(),
                        mS.getValue(),
                        mc,
                        mb
                    ));
                }
            }

            final String finalTitle = titleStr;
            final String finalProvider = provStr;
            final String finalDate = dateStr;
            final String finalComboStatus = comboStatus;
            final File finalFile = selectHolder[0];
            final List<RecordMarker> finalMarkersList = finalMarkers;

            System.out.println("========== SAVE DEBUG ==========");
            System.out.println("[UI] Title   : " + finalTitle);
            System.out.println("[UI] File    : " + finalFile.getAbsolutePath());
            System.out.println("[UI] Exists  : " + finalFile.exists());
            System.out.println("[UI] Size    : " + finalFile.length() + " bytes");
            System.out.println("================================");

            Thread saveThread = new Thread(() -> {
                boolean ok = controller.saveRecord(
                    finalTitle,
                    finalDate,
                    finalProvider,
                    finalComboStatus,
                    statusColor,
                    statusBg,
                    finalNotes,
                    finalFile,           // ✅ file always non-null here → URL will generate
                    finalMarkersList
                );

                Platform.runLater(() -> {
                    if (ok) {
                        processStatus.setText("✅ Saved! File uploaded & URL stored in Firestore.");
                        processStatus.setStyle("-fx-text-fill: " + NORMAL_GREEN + "; -fx-font-weight: bold;");
                        // short delay then refresh list
                        new Thread(() -> {
                            try { Thread.sleep(600); } catch (InterruptedException ignored) {}
                            Platform.runLater(this::showLoadingAndFetch);
                        }).start();
                    } else {
                        saveBtn.setDisable(false);
                        cancelBtn.setDisable(false);
                        processStatus.setText("❌ Save failed! Check console: Storage Bucket / internet / FirebaseConfig.");
                        processStatus.setStyle("-fx-text-fill: " + FLAG_RED + "; -fx-font-weight: bold;");
                    }
                });
            });
            saveThread.setDaemon(true);
            saveThread.start();
        });
        // ================== END SAVE ACTION ==================

        formCard.getChildren().addAll(
            fileLblTitle, fileRow, new Separator(),
            new Label("Record Title *"), nameField,
            new Label("Date Completed"), dPicker,
            new Label("Lab / Medical Center"), providerField,
            new Label("Filing Status"), statusCombo,
            new Label("Filing Notes / Diagnosis Summary"), summaryText,
            new Separator(), markerSec, new Separator(),
            processStatus, actRow
        );

        content.getChildren().addAll(backBtn, titleBox, formCard);

        ScrollPane mainScroller = new ScrollPane(content);
        mainScroller.setFitToWidth(true);
        mainScroller.setStyle("-fx-background: " + LIGHT_BG + "; -fx-background-color: " + LIGHT_BG + "; -fx-border-color: transparent;");

        rootContainer.getChildren().add(mainScroller);
    }

    private HBox createMarkerInputRow(VBox container, List<HBox> list) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        TextField name = styledTextField("Marker (e.g. WBC)");
        name.setPrefWidth(180);
        TextField val = styledTextField("Value (e.g. 7.1)");
        val.setPrefWidth(120);

        ComboBox<String> status = new ComboBox<>();
        status.getItems().addAll("Normal", "Low", "High");
        status.setValue("Normal");
        status.setPrefWidth(110);
        status.setPrefHeight(40);
        status.setStyle("-fx-background-color: white; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 12;");

        Button deleteRow = new Button("✕");
        deleteRow.setStyle("-fx-background-color: transparent; -fx-text-fill: " + FLAG_RED + "; -fx-font-weight: bold; -fx-cursor: hand;");
        deleteRow.setOnAction(e -> {
            container.getChildren().remove(row);
            list.remove(row);
        });

        row.getChildren().addAll(name, val, status, deleteRow);
        return row;
    }

    private TextField styledTextField(String hint) {
        TextField f = new TextField();
        f.setPromptText(hint);
        f.setPrefHeight(45);
        f.setStyle("-fx-background-color: white; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 12; -fx-padding: 10 14; -fx-font-size: 13px;");
        return f;
    }

    /** Human-readable file size for UI */
    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
    }
}
