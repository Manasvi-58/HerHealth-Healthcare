
package com.core2web.view.patient;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.core2web.model.patient.Appointment;
import com.core2web.model.patient.HospitalStaffDoctor;
import com.core2web.controller.patient.AppointmentController;
import com.core2web.model.doctor.DoctorDB;
import com.core2web.model.user.UserSession;
import com.core2web.services.Razorpay.Razorpay;

import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class AppointmentBookingPage {

    // ============ COLORS (Same theme) ============
    private final String LIGHT_BG = "#f8dbe3";
    private final String CARD_BG = "#ffffff";
    private final String TEXT_DARK = "#170b23";
    private final String TEXT_BODY = "#613045";
    private final String SECTION_HEADER = "#855065";
    private final String BORDER_COLOR = "#f3c2cd";
    private final String LIGHT_PINK = "#fdebd3";
    private final String ACCENT_DARK = "#3d1f2b";
    private final String ACCENT_DARK_HOVER = "#2a1520";
    private final String ACCENT_PINK = "#b7135b";
    private final String TAKEN_GREEN = "#2e7d32";
    private final String SUCCESS_BG = "#e8f5e9";
    private final String SOS_RED = "#d32f2f";
    private final String DANGER_BG = "#fdecee";
    private final String PAY_ORANGE = "#e65100";
    private final String WARNING_BG = "#fff3e0";

    private final String CARD_STYLE =
        "-fx-background-color: #ffffff; -fx-background-radius: 20;" +
        "-fx-border-color: #f3c2cd; -fx-border-width: 1; -fx-border-radius: 20;" +
        "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.05), 15, 0.1, 0, 4);";

    // ============ CONTROLLER ============
    private final AppointmentController controller = new AppointmentController();

    // ============ Selection State ============
    private Map<String, Object> selectedHospital;    // from hospitals collection
    private DoctorDB selectedDoctor;                  // from Doctor collection (real doctor with fee/slots)
    private String selectedSlot = "";
    private LocalDate selectedDate = LocalDate.now();
    private String consultType = "In clinic";
    private String reasonText = "";

    // Data cache
    private List<Map<String, Object>> hospitalsCache = new ArrayList<>();
    private List<HospitalStaffDoctor> doctorsForHospital = new ArrayList<>();

    // UI refs
    private ComboBox<String> hospitalCombo;
    private ComboBox<String> doctorCombo;
    private FlowPane slotFlow;
    private Button inClinicBtn, videoBtn;
    private Label feeLabel;

    // Calendar
    private Label monthYearLabel;
    private GridPane calendarGrid;
    private LocalDate currentMonth = LocalDate.now();
    private Label dateDisplay;

    private VBox rootContainer;
    private VBox historyListBox;
    private List<Appointment> appointmentList = new ArrayList<>();

    // Kept for backward compatibility (from FindDoctor & DiagnosedFlow)
    private String preselectDoctorName;
    private String preselectSpecialty;
    private String preselectCity;
    private String[] preselectSlots;
    private Runnable backCallback;

    public AppointmentBookingPage(String name, String specialty, String city, String[] slots, Runnable backCallback) {
        this.preselectDoctorName = name;
        this.preselectSpecialty = specialty;
        this.preselectCity = city;
        this.preselectSlots = slots;
        this.backCallback = backCallback;
    }

    public VBox getPage() {
        rootContainer = new VBox();
        rootContainer.setFillWidth(true);
        rootContainer.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        showMainView();
        loadPatientAppointments();
        return rootContainer;
    }

    private void loadPatientAppointments() {
        String email = UserSession.getLoggedInEmail();
        if (email == null || email.isEmpty()) return;

        CompletableFuture.runAsync(() -> {
            List<Appointment> list = controller.getPatientAppointments(email);
            Platform.runLater(() -> {
                appointmentList.clear();
                appointmentList.addAll(list);
                refreshHistoryList();
            });
        });
    }

    private void showMainView() {
        rootContainer.getChildren().clear();

        VBox content = new VBox(25);
        content.setPadding(new Insets(35, 40, 40, 40));
        content.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        content.setFillWidth(true);

        content.getChildren().add(createHeader());

        HBox mainRow = new HBox(25);
        mainRow.setFillHeight(true);

        VBox leftBox = createBookingForm();
        HBox.setHgrow(leftBox, Priority.ALWAYS);

        VBox rightBox = createAppointmentHistory();
        HBox.setHgrow(rightBox, Priority.ALWAYS);

        mainRow.getChildren().addAll(leftBox, rightBox);
        content.getChildren().add(mainRow);

        Label footer = new Label("💊 Appointment booking assists in scheduling and never replaces professional medical advice.");
        footer.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px; -fx-font-style: italic;");
        content.getChildren().add(footer);

        rootContainer.getChildren().add(content);
    }

    private VBox createHeader() {
        VBox headerContainer = new VBox(15);
        VBox titleBox = new VBox(5);
        Label title = new Label("Appointments");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("Book in three taps: hospital, doctor, slot.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(title, sub);
        headerContainer.getChildren().add(titleBox);
        return headerContainer;
    }

    // ============ LEFT: BOOKING FORM ============
    private VBox createBookingForm() {
        VBox card = new VBox(20);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(30));
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Book an appointment");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        // ===== HOSPITAL =====
        Label hospitalLabel = createFormLabel("Select Hospital");
        hospitalCombo = new ComboBox<>();
        hospitalCombo.setPromptText("Loading hospitals...");
        hospitalCombo.setMaxWidth(Double.MAX_VALUE);
        hospitalCombo.setPrefHeight(55);
        hospitalCombo.setStyle(comboStyle());
        loadHospitalsAsync();

        hospitalCombo.setOnAction(e -> {
            int idx = hospitalCombo.getSelectionModel().getSelectedIndex();
            if (idx >= 0 && idx < hospitalsCache.size()) {
                selectedHospital = hospitalsCache.get(idx);
                String hEmail = safeStr(selectedHospital.get("email"));
                if (hEmail.isEmpty()) hEmail = safeStr(selectedHospital.get("hospitalEmail"));
                loadDoctorsForHospital(hEmail);
            }
        });

        // ===== DOCTOR =====
        Label docLabel = createFormLabel("Select Doctor");
        doctorCombo = new ComboBox<>();
        doctorCombo.setPromptText("First select hospital");
        doctorCombo.setMaxWidth(Double.MAX_VALUE);
        doctorCombo.setPrefHeight(55);
        doctorCombo.setStyle(comboStyle());
        doctorCombo.setDisable(true);

        doctorCombo.setOnAction(e -> {
            int idx = doctorCombo.getSelectionModel().getSelectedIndex();
            if (idx >= 0 && idx < doctorsForHospital.size()) {
                HospitalStaffDoctor staffDoc = doctorsForHospital.get(idx);
                loadRealDoctorDetails(staffDoc.getName());
            }
        });

        // ===== DATE =====
        Label dateLabel = createFormLabel("Date");
        HBox dateInputBox = new HBox(0);
        dateInputBox.setAlignment(Pos.CENTER_LEFT);
        dateInputBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 15;"
        );
        dateInputBox.setPrefHeight(55);
        dateInputBox.setCursor(javafx.scene.Cursor.HAND);

        dateDisplay = new Label(selectedDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        dateDisplay.setStyle("-fx-font-family: 'Arial'; -fx-font-size: 14px; -fx-text-fill: " + TEXT_DARK + "; -fx-padding: 0 15;");
        dateDisplay.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(dateDisplay, Priority.ALWAYS);
        Label calendarIcon = new Label("📅");
        calendarIcon.setStyle("-fx-font-size: 18px; -fx-padding: 0 15 0 0;");
        dateInputBox.getChildren().addAll(dateDisplay, calendarIcon);

        VBox calendarPopup = createCalendarWidget();
        calendarPopup.setVisible(false);
        calendarPopup.setManaged(false);
        dateInputBox.setOnMouseClicked(e -> {
            boolean newState = !calendarPopup.isVisible();
            calendarPopup.setVisible(newState);
            calendarPopup.setManaged(newState);
        });

        // ===== CONSULTATION TYPE =====
        Label typeLabel = createFormLabel("Consultation Type");
        feeLabel = new Label("Fee: ₹0 (Select a doctor)");
        feeLabel.setStyle("-fx-text-fill: " + ACCENT_PINK + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        HBox typeRow = new HBox(10);
        inClinicBtn = createTypeButton("🏥 In Clinic", true);
        videoBtn = createTypeButton("📹 Video Consult", false);
        typeRow.getChildren().addAll(inClinicBtn, videoBtn);

        inClinicBtn.setOnAction(e -> {
            consultType = "In clinic";
            updateTypeStyle(inClinicBtn, true);
            updateTypeStyle(videoBtn, false);
        });
        videoBtn.setOnAction(e -> {
            consultType = "Video consultation";
            updateTypeStyle(inClinicBtn, false);
            updateTypeStyle(videoBtn, true);
        });

        // ===== TIME SLOTS =====
        Label slotLabel = createFormLabel("Select Time Slot");
        slotFlow = new FlowPane(10, 10);
        Label noSlotHint = new Label("Please select a doctor to view slots");
        noSlotHint.setStyle("-fx-text-fill: #999; -fx-font-size: 12px;");
        slotFlow.getChildren().add(noSlotHint);

        // ===== REASON =====
        Label reasonLabel = createFormLabel("Reason for Visit (Optional)");
        TextArea reasonField = new TextArea();
        reasonField.setPromptText("Briefly describe your symptoms...");
        reasonField.setPrefRowCount(3);
        reasonField.setWrapText(true);
        reasonField.setStyle(
            "-fx-control-inner-background: white; -fx-background-color: white;" +
            "-fx-background-radius: 15; -fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 1; -fx-border-radius: 15; -fx-font-size: 14px; -fx-padding: 5;"
        );
        reasonField.textProperty().addListener((obs, oldVal, newVal) -> reasonText = newVal);

        // ===== CONFIRM =====
        Button bookBtn = new Button("✅ Confirm Booking");
        bookBtn.setMaxWidth(Double.MAX_VALUE);
        bookBtn.setPrefHeight(50);
        String bs = "-fx-background-color: " + ACCENT_DARK + "; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 25; -fx-cursor: hand;";
        bookBtn.setStyle(bs);
        bookBtn.setOnMouseEntered(e -> bookBtn.setStyle(bs.replace(ACCENT_DARK, ACCENT_DARK_HOVER)));
        bookBtn.setOnMouseExited(e -> bookBtn.setStyle(bs));
        bookBtn.setOnAction(e -> confirmBooking());

        card.getChildren().addAll(
            title,
            hospitalLabel, hospitalCombo,
            docLabel, doctorCombo,
            dateLabel, dateInputBox, calendarPopup,
            typeLabel, feeLabel, typeRow,
            slotLabel, slotFlow,
            reasonLabel, reasonField,
            bookBtn
        );
        return card;
    }

    private String comboStyle() {
        return "-fx-background-color: white; -fx-background-radius: 15;" +
               "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1; -fx-border-radius: 15;" +
               "-fx-font-size: 14px; -fx-text-fill: " + TEXT_DARK + "; -fx-padding: 5 15;";
    }

    private void loadHospitalsAsync() {
        CompletableFuture.runAsync(() -> {
            List<Map<String, Object>> hs = controller.getAllHospitals();
            Platform.runLater(() -> {
                hospitalsCache.clear();
                hospitalsCache.addAll(hs);
                hospitalCombo.getItems().clear();
                for (Map<String, Object> h : hs) {
                    String name = safeStr(h.get("name"));
                    if (name.isEmpty()) name = safeStr(h.get("hospitalName"));
                    String city = safeStr(h.get("city"));
                    hospitalCombo.getItems().add(name + (city.isEmpty() ? "" : " — " + city));
                }
                if (hs.isEmpty()) hospitalCombo.setPromptText("No hospitals found");
                else hospitalCombo.setPromptText("Select a hospital");
            });
        });
    }

    private void loadDoctorsForHospital(String hospitalEmail) {
        doctorCombo.getItems().clear();
        doctorCombo.setPromptText("Loading doctors...");
        doctorCombo.setDisable(true);
        selectedDoctor = null;
        clearSlotsAndFee();

        CompletableFuture.runAsync(() -> {
            List<HospitalStaffDoctor> docs = controller.getDoctorsByHospital(hospitalEmail);
            Platform.runLater(() -> {
                doctorsForHospital.clear();
                doctorsForHospital.addAll(docs);
                for (HospitalStaffDoctor d : docs) {
                    String label = d.getName() + (d.getDepartment() != null ? " — " + d.getDepartment() : "");
                    doctorCombo.getItems().add(label);
                }
                if (docs.isEmpty()) {
                    doctorCombo.setPromptText("No doctors in this hospital");
                    doctorCombo.setDisable(true);
                } else {
                    doctorCombo.setPromptText("Select a doctor");
                    doctorCombo.setDisable(false);
                }
            });
        });
    }

    private void loadRealDoctorDetails(String doctorName) {
        clearSlotsAndFee();
        feeLabel.setText("Loading doctor details...");

        CompletableFuture.runAsync(() -> {
            DoctorDB d = controller.getDoctorByName(doctorName);
            Platform.runLater(() -> {
                selectedDoctor = d;
                if (d == null) {
                    feeLabel.setText("⚠ Doctor profile not found in registered doctors");
                    return;
                }

                double fee = d.getConsultationFee();
                String mode = d.getConsultationMode();
                inClinicBtn.setText("🏥 In Clinic — ₹" + (int) fee);
                videoBtn.setText("📹 Video Consult — ₹" + (int) fee);

                if (mode != null) {
                    if (mode.equalsIgnoreCase("Video consultation")) {
                        inClinicBtn.setDisable(true); videoBtn.setDisable(false);
                        consultType = "Video consultation";
                        updateTypeStyle(inClinicBtn, false);
                        updateTypeStyle(videoBtn, true);
                    } else if (mode.equalsIgnoreCase("In person")) {
                        inClinicBtn.setDisable(false); videoBtn.setDisable(true);
                        consultType = "In clinic";
                        updateTypeStyle(inClinicBtn, true);
                        updateTypeStyle(videoBtn, false);
                    } else {
                        inClinicBtn.setDisable(false); videoBtn.setDisable(false);
                    }
                }

                feeLabel.setText("Fee: ₹" + (int) fee + (mode != null ? " · Mode: " + mode : ""));

                // Populate slots
                slotFlow.getChildren().clear();
                List<String> slots = d.getSlots();
                if (slots == null || slots.isEmpty()) {
                    Label noSlot = new Label("No slots available for this doctor");
                    noSlot.setStyle("-fx-text-fill: #999; -fx-font-size: 12px;");
                    slotFlow.getChildren().add(noSlot);
                } else {
                    for (String slot : slots) {
                        Button slotBtn = createSlotButton(slot);
                        slotFlow.getChildren().add(slotBtn);
                    }
                }
            });
        });
    }

    private void clearSlotsAndFee() {
        selectedSlot = "";
        slotFlow.getChildren().clear();
        Label hint = new Label("Please select a doctor to view slots");
        hint.setStyle("-fx-text-fill: #999; -fx-font-size: 12px;");
        slotFlow.getChildren().add(hint);
        feeLabel.setText("Fee: ₹0 (Select a doctor)");
        inClinicBtn.setText("🏥 In Clinic");
        videoBtn.setText("📹 Video Consult");
    }

    private Button createSlotButton(String slot) {
        Button btn = new Button(slot);
        btn.setPrefSize(85, 40);
        applySlotStyle(btn, slot.equals(selectedSlot));
        btn.setOnAction(e -> {
            selectedSlot = slot;
            for (var node : slotFlow.getChildren()) {
                if (node instanceof Button) {
                    Button b = (Button) node;
                    applySlotStyle(b, b.getText().equals(slot));
                }
            }
        });
        return btn;
    }

    private void applySlotStyle(Button b, boolean sel) {
        b.setStyle(
            "-fx-background-color: " + (sel ? ACCENT_DARK : "white") + ";" +
            "-fx-text-fill: " + (sel ? "white" : TEXT_DARK) + ";" +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 20;" +
            "-fx-border-color: " + (sel ? ACCENT_DARK : BORDER_COLOR) + ";" +
            "-fx-border-width: 1; -fx-border-radius: 20; -fx-cursor: hand;"
        );
    }

    private Button createTypeButton(String text, boolean active) {
        Button btn = new Button(text);
        btn.setPrefHeight(45);
        btn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btn, Priority.ALWAYS);
        updateTypeStyle(btn, active);
        return btn;
    }

    private void updateTypeStyle(Button btn, boolean active) {
        String bg = active ? ACCENT_DARK : "white";
        String text = active ? "white" : TEXT_DARK;
        String border = active ? ACCENT_DARK : BORDER_COLOR;
        btn.setStyle(
            "-fx-background-color: " + bg + "; -fx-text-fill: " + text + ";" +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 18;" +
            "-fx-border-color: " + border + "; -fx-border-width: 1; -fx-border-radius: 18; -fx-cursor: hand;"
        );
    }

    private Label createFormLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_BODY + ";");
        return l;
    }

    // ============ CALENDAR ============
    private VBox createCalendarWidget() {
        VBox calendar = new VBox(10);
        calendar.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1; -fx-border-radius: 15;");
        calendar.setPadding(new Insets(15));

        HBox monthHeader = new HBox(10);
        monthHeader.setAlignment(Pos.CENTER);
        Button prev = new Button("◀");
        prev.setStyle("-fx-background-color: transparent; -fx-text-fill: " + ACCENT_DARK + "; -fx-font-weight: bold; -fx-cursor: hand;");
        prev.setOnAction(e -> { currentMonth = currentMonth.minusMonths(1); updateCalendar(); });
        monthYearLabel = new Label(currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        monthYearLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        monthYearLabel.setMaxWidth(Double.MAX_VALUE); monthYearLabel.setAlignment(Pos.CENTER);
        HBox.setHgrow(monthYearLabel, Priority.ALWAYS);
        Button next = new Button("▶");
        next.setStyle("-fx-background-color: transparent; -fx-text-fill: " + ACCENT_DARK + "; -fx-font-weight: bold; -fx-cursor: hand;");
        next.setOnAction(e -> { currentMonth = currentMonth.plusMonths(1); updateCalendar(); });
        monthHeader.getChildren().addAll(prev, monthYearLabel, next);

        HBox daysHeader = new HBox();
        daysHeader.setAlignment(Pos.CENTER);
        for (String d : new String[]{"Su","Mo","Tu","We","Th","Fr","Sa"}) {
            Label dl = new Label(d);
            dl.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-min-width: 40;");
            dl.setAlignment(Pos.CENTER); dl.setPrefWidth(40);
            daysHeader.getChildren().add(dl);
        }

        calendarGrid = new GridPane();
        calendarGrid.setAlignment(Pos.CENTER);
        calendarGrid.setHgap(2); calendarGrid.setVgap(2);
        updateCalendar();

        calendar.getChildren().addAll(monthHeader, daysHeader, calendarGrid);
        return calendar;
    }

    private void updateCalendar() {
        calendarGrid.getChildren().clear();
        monthYearLabel.setText(currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        LocalDate firstDay = currentMonth.withDayOfMonth(1);
        int startDay = firstDay.getDayOfWeek().getValue() % 7;
        int daysInMonth = currentMonth.lengthOfMonth();
        int prevDays = currentMonth.minusMonths(1).lengthOfMonth();

        int row = 0, col = 0;
        for (int i = startDay - 1; i >= 0; i--) {
            calendarGrid.add(dayCell(String.valueOf(prevDays - i), true, false, false), col++, row);
        }
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate d = currentMonth.withDayOfMonth(day);
            boolean isToday = d.equals(LocalDate.now());
            boolean isSel = d.equals(selectedDate);
            Label l = dayCell(String.valueOf(day), false, isToday, isSel);
            final int cd = day;
            l.setOnMouseClicked(e -> {
                selectedDate = currentMonth.withDayOfMonth(cd);
                dateDisplay.setText(selectedDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                updateCalendar();
            });
            calendarGrid.add(l, col++, row);
            if (col == 7) { col = 0; row++; }
        }
        int nd = 1;
        while (col < 7 && row < 6) {
            calendarGrid.add(dayCell(String.valueOf(nd++), true, false, false), col++, row);
            if (col == 7) { col = 0; row++; }
        }
    }

    private Label dayCell(String day, boolean other, boolean today, boolean sel) {
        Label l = new Label(day);
        l.setAlignment(Pos.CENTER);
        l.setPrefSize(40, 35);
        l.setCursor(javafx.scene.Cursor.HAND);
        String tc, bg, w = "normal";
        if (sel) { tc = "white"; bg = ACCENT_DARK; w = "bold"; }
        else if (today) { tc = ACCENT_DARK; bg = LIGHT_BG; w = "bold"; }
        else if (other) { tc = "#C9B0B5"; bg = "transparent"; }
        else { tc = TEXT_DARK; bg = "transparent"; }
        l.setStyle("-fx-text-fill: " + tc + "; -fx-background-color: " + bg + "; -fx-background-radius: 20; -fx-font-size: 13px; -fx-font-weight: " + w + ";");
        return l;
    }

    // ============ HISTORY ============
    private VBox createAppointmentHistory() {
        VBox card = new VBox(15);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(30));
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Appointment history");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("View status, reschedule or cancel upcoming visits.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        card.getChildren().addAll(title, sub);

        historyListBox = new VBox(12);
        ScrollPane sp = new ScrollPane(historyListBox);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        sp.setPrefHeight(650);
        card.getChildren().add(sp);
        return card;
    }

    private void refreshHistoryList() {
        historyListBox.getChildren().clear();
        if (appointmentList.isEmpty()) {
            Label empty = new Label("No appointments yet. Book your first!");
            empty.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-padding: 20; -fx-font-style: italic;");
            historyListBox.getChildren().add(empty);
            return;
        }
        for (Appointment apt : appointmentList) {
            historyListBox.getChildren().add(createAppointmentItem(apt));
        }
    }

    private VBox createAppointmentItem(Appointment apt) {
        VBox item = new VBox(8);
        item.setPadding(new Insets(15));
        item.setStyle("-fx-background-color: #FDF5F7; -fx-background-radius: 15; -fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1; -fx-border-radius: 15;");

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox infoBox = new VBox(3);
        Label docLabel = new Label(apt.getDoctorName() != null ? apt.getDoctorName() : "-");
        docLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        String det = safeStr(apt.getDate()) + " · " + safeStr(apt.getTime()) + " · " + safeStr(apt.getType());
        Label detLbl = new Label(det);
        detLbl.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");
        infoBox.getChildren().addAll(docLabel, detLbl);

        if (apt.getHospitalName() != null && !apt.getHospitalName().isEmpty()) {
            Label hLbl = new Label("🏥 " + apt.getHospitalName());
            hLbl.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px;");
            infoBox.getChildren().add(hLbl);
        }

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        // Status badge
        String status = apt.getStatus() != null ? apt.getStatus() : "Pending";
        String bg, tc;
        switch (status.toLowerCase()) {
            case "accepted": bg = SUCCESS_BG; tc = TAKEN_GREEN; break;
            case "rejected": case "cancelled": bg = DANGER_BG; tc = SOS_RED; break;
            case "completed": bg = SUCCESS_BG; tc = TAKEN_GREEN; break;
            default: bg = WARNING_BG; tc = PAY_ORANGE; break;   // Pending
        }
        Label statusLabel = new Label(status);
        statusLabel.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + tc + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 15;");

        topRow.getChildren().addAll(infoBox, sp, statusLabel);
        item.getChildren().add(topRow);

        // Payment
        boolean paid = "Paid".equalsIgnoreCase(apt.getPaymentStatus());
        if (paid) {
            Label paidBadge = new Label("✅ Paid ₹" + (int) apt.getFee());
            paidBadge.setStyle("-fx-background-color: " + SUCCESS_BG + "; -fx-text-fill: " + TAKEN_GREEN + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 15;");
            item.getChildren().add(paidBadge);
        } else {
            Label unpaid = new Label("⚠ Payment Pending ₹" + (int) apt.getFee());
            unpaid.setStyle("-fx-background-color: " + WARNING_BG + "; -fx-text-fill: " + PAY_ORANGE + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 15;");
            item.getChildren().add(unpaid);
        }

        return item;
    }

    // ============ CONFIRM BOOKING ============
    private void confirmBooking() {
        if (selectedHospital == null) {
            alert("Select Hospital", "Please select a hospital first.");
            return;
        }
        if (selectedDoctor == null) {
            alert("Select Doctor", "Please select a doctor first.");
            return;
        }
        if (selectedSlot.isEmpty()) {
            alert("Select Slot", "Please select a time slot.");
            return;
        }

        double fee = selectedDoctor.getConsultationFee();
        if (fee <= 0) fee = consultType.equals("In clinic") ? 500 : 400;

        String hName = safeStr(selectedHospital.get("name"));
        if (hName.isEmpty()) hName = safeStr(selectedHospital.get("hospitalName"));
        String hEmail = safeStr(selectedHospital.get("email"));
        if (hEmail.isEmpty()) hEmail = safeStr(selectedHospital.get("hospitalEmail"));

        Appointment appt = new Appointment();
        appt.setPatientEmail(safeLower(UserSession.getLoggedInEmail()));
        appt.setPatientName(UserSession.getInstance().getFullName());
        appt.setHospitalEmail(hEmail);
        appt.setHospitalName(hName);
        appt.setDoctorEmail(safeLower(selectedDoctor.getEmail()));
        appt.setDoctorName("Dr. " + selectedDoctor.getFullName().replaceAll("(?i)^dr\\.?\\s*", ""));
        appt.setDoctorSpecialization(selectedDoctor.getSpecialization());
        appt.setDate(selectedDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        appt.setTime(selectedSlot);
        appt.setType(consultType);
        appt.setReason(reasonText);
        appt.setFee(fee);
        appt.setStatus("Pending");
        appt.setPaymentStatus("Pending");

        // Show Payment Page BEFORE saving to DB
        showPaymentView(appt);
    }

    // ============ PAYMENT VIEW ============
    private void showPaymentView(Appointment appt) {
        rootContainer.getChildren().clear();

        VBox content = new VBox(25);
        content.setPadding(new Insets(35, 40, 40, 40));
        content.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        content.setFillWidth(true);

        Button back = new Button("⟵  Back");
        back.setStyle("-fx-background-color: white; -fx-text-fill: " + ACCENT_DARK + "; -fx-font-weight: bold; -fx-background-radius: 25; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 25; -fx-border-width: 1.5; -fx-padding: 10 22; -fx-cursor: hand;");
        back.setOnAction(e -> showMainView());

        VBox titleBox = new VBox(5);
        Label title = new Label("💳 Complete Payment");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("Secure payment for your appointment");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(title, sub);

        content.getChildren().addAll(back, titleBox);

        VBox payCard = new VBox(22);
        payCard.setStyle(CARD_STYLE);
        payCard.setPadding(new Insets(35));
        payCard.setMaxWidth(700);

        VBox summary = new VBox(10);
        summary.setPadding(new Insets(22));
        summary.setStyle("-fx-background-color: #FDF5F7; -fx-background-radius: 15; -fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1; -fx-border-radius: 15;");
        Label sumTitle = new Label("Appointment Summary");
        sumTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        summary.getChildren().add(sumTitle);
        summary.getChildren().add(row("🏥  Hospital:", appt.getHospitalName()));
        summary.getChildren().add(row("🩺  Doctor:", appt.getDoctorName()));
        summary.getChildren().add(row("📅  Date:", appt.getDate()));
        summary.getChildren().add(row("🕐  Time:", appt.getTime()));
        summary.getChildren().add(row("💼  Type:", appt.getType()));

        Region div = new Region(); div.setPrefHeight(1); div.setStyle("-fx-background-color: " + BORDER_COLOR + ";");
        summary.getChildren().add(div);

        HBox totalRow = new HBox();
        Label tl = new Label("Total Amount:");
        tl.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Region rs = new Region(); HBox.setHgrow(rs, Priority.ALWAYS);
        Label ta = new Label("₹" + (int) appt.getFee());
        ta.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_PINK + ";");
        totalRow.getChildren().addAll(tl, rs, ta);
        summary.getChildren().add(totalRow);

        HBox btnRow = new HBox(15);
        btnRow.setAlignment(Pos.CENTER);

        Button payBtn = new Button("💳 Pay ₹" + (int) appt.getFee());
        payBtn.setPrefHeight(50); payBtn.setPrefWidth(260);
        payBtn.setStyle("-fx-background-color: " + ACCENT_DARK + "; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 25; -fx-cursor: hand;");
        payBtn.setOnAction(e -> {
            try {
                // 1. SAVE APPOINTMENT (status=Pending, payment=Pending)
                String docId = controller.bookAppointment(appt);
                if (docId == null) {
                    alert("Save Failed", "Could not save appointment to database.");
                    return;
                }
                appt.setId(docId);

                // 2. OPEN RAZORPAY
                Razorpay razorpay = new Razorpay();
                razorpay.openPayment((int) appt.getFee());

                controller.markPaid(docId);
                appt.setPaymentStatus("Paid");

                // 4. Show success screen
                showPaymentSuccessView(appt);

                // Reload appointments
                loadPatientAppointments();

            } catch (Exception ex) {
                ex.printStackTrace();
                alert("Payment Error", "Unable to start Razorpay: " + ex.getMessage());
            }
        });

        Button cancel = new Button("Cancel");
        cancel.setPrefHeight(50); cancel.setPrefWidth(150);
        cancel.setStyle("-fx-background-color: white; -fx-text-fill: " + TEXT_DARK + "; -fx-font-weight: bold; -fx-background-radius: 18; -fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1; -fx-border-radius: 18; -fx-cursor: hand;");
        cancel.setOnAction(e -> showMainView());

        btnRow.getChildren().addAll(payBtn, cancel);

        payCard.getChildren().addAll(summary, btnRow);

        HBox center = new HBox(payCard);
        center.setAlignment(Pos.TOP_CENTER);
        content.getChildren().add(center);

        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: " + LIGHT_BG + "; -fx-background-color: " + LIGHT_BG + ";");
        rootContainer.getChildren().add(sp);
    }

    private void showPaymentSuccessView(Appointment appt) {
        rootContainer.getChildren().clear();
        VBox content = new VBox(30);
        content.setPadding(new Insets(80, 40, 40, 40));
        content.setAlignment(Pos.TOP_CENTER);
        content.setStyle("-fx-background-color: " + LIGHT_BG + ";");

        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(50, 40, 50, 40));
        card.setMaxWidth(550);

        Label icon = new Label("✅"); icon.setStyle("-fx-font-size: 80px;");
        Label title = new Label("Payment Successful!");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: " + TAKEN_GREEN + ";");
        Label sub = new Label("Your appointment request has been sent to the doctor.");
        sub.setStyle("-fx-font-size: 15px; -fx-text-fill: " + SECTION_HEADER + ";");

        Label status = new Label("⏳ Status: PENDING — Waiting for doctor's approval");
        status.setStyle("-fx-background-color: " + WARNING_BG + "; -fx-text-fill: " + PAY_ORANGE + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 15;");

        VBox det = new VBox(8);
        det.setPadding(new Insets(20));
        det.setStyle("-fx-background-color: #FDF5F7; -fx-background-radius: 15; -fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1; -fx-border-radius: 15;");
        det.setMaxWidth(400);
        det.getChildren().add(row("🩺  Doctor:", appt.getDoctorName()));
        det.getChildren().add(row("🏥  Hospital:", appt.getHospitalName()));
        det.getChildren().add(row("📅  Date:", appt.getDate()));
        det.getChildren().add(row("🕐  Time:", appt.getTime()));
        det.getChildren().add(row("💰  Paid:", "₹" + (int) appt.getFee()));

        Button back = new Button("⟵  Back to Appointments");
        back.setPrefHeight(48); back.setPrefWidth(280);
        back.setStyle("-fx-background-color: " + ACCENT_DARK + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 25; -fx-cursor: hand;");
        back.setOnAction(e -> showMainView());

        card.getChildren().addAll(icon, title, sub, status, det, back);
        content.getChildren().add(card);
        rootContainer.getChildren().add(content);
    }

    private HBox row(String key, String value) {
        HBox r = new HBox();
        r.setAlignment(Pos.CENTER_LEFT);
        r.setPadding(new Insets(4, 0, 4, 0));
        Label k = new Label(key);
        k.setStyle("-fx-font-size: 14px; -fx-text-fill: " + SECTION_HEADER + "; -fx-min-width: 100;");
        Label v = new Label(value != null ? value : "-");
        v.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        r.getChildren().addAll(k, v);
        return r;
    }

    private void alert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg);
        a.showAndWait();
    }

    private String safeStr(Object o) { return o == null ? "" : o.toString().trim(); }
    private String safeLower(String s) { return s == null ? "" : s.trim().toLowerCase(); }
}
