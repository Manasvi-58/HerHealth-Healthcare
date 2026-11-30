
package com.core2web.view.patient;
import java.lang.ModuleLayer.Controller;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import com.core2web.controller.patient.MedicalRecordController;
import com.core2web.dao.patientdao.NotificationDao;
import com.core2web.model.patient.AppNotification;
import com.core2web.model.user.UserSession;
import com.core2web.model.doctor.DoctorDB;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.*;
import javafx.util.Duration;
import com.core2web.view.patient.ReminderScheduler;

public class PatientDashboard {
    private BorderPane rootLayout;
    private BorderPane contentArea;
    private ScrollPane contentScrollPane;
    private VBox sidebarContainer;
    private boolean sidebarVisible = true;
    private Runnable logoutCallback;

    private String loggedInEmail;

    private Button currentActiveBtn = null;

    private Button menuBtn;
    private StackPane bellIconNode;
    private StackPane profileIconNode;
    private Button patientHistoryBtn;
    private Button historySidebarBtn;

    // ✅ NEW: Root StackPane reference for overlays
    private StackPane mainRootPane;

    // ✅ REAL-TIME NOTIFICATION FIELDS
    private final NotificationDao notificationDao = new NotificationDao();
    private Label bellBadgeCountLbl;
    private StackPane bellBadgeNode;
    private VBox liveNotificationsListRef;   // drawer list refresh reference
    private StackPane liveOverlayRef;        // overlay ref for redirect on click
    private List<AppNotification> currentNotifications = new java.util.ArrayList<>();

    private final String PRIMARY_PINK = "#b7135b";
    private final String DARK_BG = "#3d1f2b";
    private final String LIGHT_BG = "#f8dbe3";
    private final String CARD_BG = "#FFFFFF";
    private final String SIDEBAR_BG = "#3d1f2b";
    private final String TEXT_DARK = "#170b23";
    private final String SECTION_HEADER = "#855065";

    private final String COMMON_CARD_STYLE = "-fx-background-color: #FFFFFF;" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: #f3c2cd;" +
            "-fx-border-width: 1.5;" +
            "-fx-border-radius: 18;" +
            "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.05), 15, 0.1, 0, 4);";

    private final String COMMON_FEATURE_STYLE = "-fx-background-color: #FDF7F9;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #f3c2cd;" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 12;";

    public PatientDashboard() {
        this("patient@gmail.com");
    }

    public PatientDashboard(String patientEmail) {
        this.loggedInEmail = (patientEmail != null && !patientEmail.trim().isEmpty())
                ? patientEmail.trim()
                : "patient@gmail.com";
        System.out.println("🔑 Dashboard opened for: " + this.loggedInEmail);
    }

    public void setLoggedInEmail(String email) {
        if (email != null && !email.trim().isEmpty()) {
            this.loggedInEmail = email.trim();
        }
    }

    public String getLoggedInEmail() {
        return loggedInEmail;
    }

    public Scene createDashboardScene(Runnable logoutCallback) {
        this.logoutCallback = logoutCallback;

        String sessionEmail = UserSession.getLoggedInEmail();
        if (sessionEmail != null && !sessionEmail.isEmpty()) {
            this.loggedInEmail = sessionEmail;
        }

        rootLayout = new BorderPane();
        rootLayout.setStyle("-fx-background-color: " + LIGHT_BG + ";");

        sidebarContainer = createSidebar();
        rootLayout.setLeft(sidebarContainer);

        contentArea = new BorderPane();
        contentArea.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        contentArea.setTop(createStaticHeader());

        contentScrollPane = new ScrollPane();
        contentScrollPane.setFitToWidth(true);
        contentScrollPane.setFitToHeight(false);
        contentScrollPane.setStyle(
                "-fx-background: " + LIGHT_BG +
                        "; -fx-background-color: " + LIGHT_BG +
                        "; -fx-border-color: transparent;");
        contentScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        contentScrollPane.setContent(createDashboardContent());

        contentArea.setCenter(contentScrollPane);
        rootLayout.setCenter(contentArea);

        StackPane mainRoot = new StackPane(rootLayout);
        this.mainRootPane = mainRoot;

        boolean isFirstLogin = true;

        if (isFirstLogin) {
            sidebarContainer.setMouseTransparent(true);
            contentScrollPane.setMouseTransparent(true);
            if (menuBtn != null)
                menuBtn.setMouseTransparent(true);
            if (bellIconNode != null)
                bellIconNode.setMouseTransparent(true);
            if (profileIconNode != null)
                profileIconNode.setMouseTransparent(true);

            Pane overlayPane = new Pane();
            overlayPane.setMouseTransparent(true);

            Rectangle highlightShape = new Rectangle();
            highlightShape.setFill(Color.TRANSPARENT);
            highlightShape.setStroke(Color.web("#d32f2f"));
            highlightShape.setStrokeWidth(3);
            highlightShape.setArcWidth(40);
            highlightShape.setArcHeight(40);
            highlightShape.getStrokeDashArray().addAll(8d, 6d);

            Label arrowLabel = new Label("⬆ Fill History");
            arrowLabel.setStyle(
                    "-fx-text-fill: #d32f2f; -fx-font-size: 16px; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, white, 4, 0.8, 0, 0);");

            Timeline pulse = new Timeline(
                    new KeyFrame(Duration.ZERO, e -> {
                        highlightShape.setOpacity(1.0);
                        arrowLabel.setTranslateY(0);
                    }),
                    new KeyFrame(Duration.seconds(0.5), e -> {
                        highlightShape.setOpacity(0.4);
                        arrowLabel.setTranslateY(-8);
                    }),
                    new KeyFrame(Duration.seconds(1.0), e -> {
                        highlightShape.setOpacity(1.0);
                        arrowLabel.setTranslateY(0);
                    }));
            pulse.setCycleCount(Animation.INDEFINITE);
            pulse.play();

            overlayPane.getChildren().addAll(highlightShape, arrowLabel);
            mainRoot.getChildren().add(overlayPane);

            Platform.runLater(() -> {
                if (patientHistoryBtn != null) {
                    Bounds bounds = patientHistoryBtn.localToScene(patientHistoryBtn.getBoundsInLocal());
                    highlightShape.setX(bounds.getMinX() - 5);
                    highlightShape.setY(bounds.getMinY() - 5);
                    highlightShape.setWidth(bounds.getWidth() + 10);
                    highlightShape.setHeight(bounds.getHeight() + 10);

                    arrowLabel.setLayoutX(bounds.getMinX() + 15);
                    arrowLabel.setLayoutY(bounds.getMaxY() + 12);
                }
            });

            if (patientHistoryBtn != null) {
                patientHistoryBtn.setOnAction(e -> {
                    mainRoot.getChildren().remove(overlayPane);
                    pulse.stop();
                    sidebarContainer.setMouseTransparent(false);
                    contentScrollPane.setMouseTransparent(false);
                    if (menuBtn != null)
                        menuBtn.setMouseTransparent(false);
                    if (bellIconNode != null)
                        bellIconNode.setMouseTransparent(false);
                    if (profileIconNode != null)
                        profileIconNode.setMouseTransparent(false);

                    openPatientHistoryPage();
                });
            }
        } else {
            if (patientHistoryBtn != null) {
                patientHistoryBtn.setOnAction(e -> openPatientHistoryPage());
            }
        }

        // ✅ In-app incoming call overlay (NO separate Stage)
        String emailForCalls = UserSession.getLoggedInEmail();
        if (emailForCalls == null || emailForCalls.isBlank()) {
            emailForCalls = this.loggedInEmail;
        }
        System.out.println("📞 Call listener for: " + emailForCalls);
        IncomingCallListener.start(mainRoot);

        // ✅ REAL-TIME NOTIFICATIONS + REMINDER SCHEDULER START
        Platform.runLater(() -> {
            if (mainRoot.getScene() != null && mainRoot.getScene().getWindow() instanceof javafx.stage.Stage) {
                javafx.stage.Stage st = (javafx.stage.Stage) mainRoot.getScene().getWindow();
                startRealtimeNotifications(st);
            } else if (mainRoot.getScene() != null) {
                mainRoot.getScene().windowProperty().addListener((obs, oldW, newW) -> {
                    if (newW instanceof javafx.stage.Stage) {
                        startRealtimeNotifications((javafx.stage.Stage) newW);
                    }
                });
            }
        });

        return new Scene(mainRoot, 1400, 800);
    }

    private void startRealtimeNotifications(javafx.stage.Stage stage) {
        try {
            // Reminder scheduler (task time zala ki auto toast + firestore write)
            ReminderScheduler.start(loggedInEmail, stage);

            // Firestore realtime listener → bell badge + drawer live update
            notificationDao.listenForNotifications(
                    loggedInEmail,
                    this::updateBellBadge,
                    this::refreshLiveNotifications
            );
            System.out.println("🔔 Real-time notification listener started for: " + loggedInEmail);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void updateBellBadge(int count) {
        if (bellBadgeCountLbl == null || bellBadgeNode == null) return;
        if (count <= 0) {
            bellBadgeNode.setVisible(false);
        } else {
            bellBadgeNode.setVisible(true);
            bellBadgeCountLbl.setText(count > 9 ? "9+" : String.valueOf(count));
        }
    }

    private void refreshLiveNotifications(List<AppNotification> list) {
        this.currentNotifications = (list != null) ? list : new java.util.ArrayList<>();
        // Refresh the dashboard if the drawer is open.
        if (liveNotificationsListRef != null && liveOverlayRef != null) {
            renderLiveNotifications(liveNotificationsListRef, liveOverlayRef);
        }
    }

    private void openBookingPage(DoctorDB doctor) {
        try {
            String docNameRaw = doctor.getFullName() != null ? doctor.getFullName() : "Unknown Doctor";
            String docName = docNameRaw.trim().toLowerCase().startsWith("dr")
                    ? docNameRaw : "Dr. " + docNameRaw;

            String spec = doctor.getSpecialization() != null ? doctor.getSpecialization() : "Specialist";
            String city = doctor.getCity() != null ? doctor.getCity() : "Online Consult";

            String[] slots;
            if (doctor.getSlots() != null && !doctor.getSlots().isEmpty()) {
                slots = doctor.getSlots().toArray(new String[0]);
            } else {
                slots = new String[] { "09:30 AM", "11:00 AM", "02:30 PM", "04:00 PM" };
            }

            System.out.println("📅 Opening Appointment Booking Page for: " + docName);

            AppointmentBookingPage appointmentPage = new AppointmentBookingPage(
                    docName, spec, city, slots, backToDashboard());

            setPage(appointmentPage.getPage());

        } catch (Exception ex) {
            System.err.println("❌ Error loading Booking Page: " + ex.getMessage());
            ex.printStackTrace();
            setPage(createPlaceholderContent("Appointment Booking"));
        }
    }

    private void openAIDiagnosisFlowPage() {
        try {
            VBox container = new VBox(20);
            container.setPadding(new Insets(35, 40, 40, 40));
            container.setStyle("-fx-background-color: " + LIGHT_BG + ";");

            HBox titleRow = new HBox(15);
            titleRow.setAlignment(Pos.CENTER_LEFT);
            Button backBtn = createBackButton();
            backBtn.setOnAction(e -> setPage(createDashboardContent()));

            VBox titleBox = new VBox(5);
            Label title = new Label("AI Care Match");
            title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #170b23;");
            Label sub = new Label("Select your conditions, get a personalized plan, and match with doctors.");
            sub.setStyle("-fx-text-fill: #855065; -fx-font-size: 14px;");
            titleBox.getChildren().addAll(title, sub);
            titleRow.getChildren().addAll(backBtn, titleBox);

            DiagnosedFlow aiFlow = new DiagnosedFlow(contentScrollPane, backToDashboard());

            aiFlow.setOnBookAppointment(doctor -> {
                openBookingPage(doctor);
            });

            container.getChildren().addAll(titleRow, aiFlow.getFlow());
            setPage(container);

        } catch (Exception ex) {
            ex.printStackTrace();
            setPage(createPlaceholderContent("AI Care Match"));
        }
    }

    private void openPatientHistoryPage() {
        try {
            if (historySidebarBtn != null) {
                setActiveButton(historySidebarBtn);
            }

            String email = UserSession.getLoggedInEmail();
            if (email == null || email.trim().isEmpty()) {
                email = loggedInEmail;
            }

            if (email == null || email.trim().isEmpty()) {
                System.err.println("❌ ERROR: Email is missing for Patient History!");
                setPage(createPlaceholderContent("Patient History"));
                return;
            }

            System.out.println("📂 Opening Patient History for: " + email);

            PatientHistoryPage historyPage = new PatientHistoryPage(backToDashboard(), email);
            setPage(historyPage.getView());

        } catch (Exception ex) {
            System.err.println("❌ Error loading Patient History: " + ex.getMessage());
            ex.printStackTrace();
            setPage(createPlaceholderContent("Patient History"));
        }
    }

    private void openMedicalRecordsPage() {
        try {
            String email = UserSession.getLoggedInEmail();
            if (email == null || email.trim().isEmpty()) {
                email = loggedInEmail;
            }

            if (email == null || email.trim().isEmpty()) {
                System.err.println("❌ ERROR: Email is missing for Medical Records!");
                setPage(createPlaceholderContent("Medical Records"));
                return;
            }

            System.out.println("📂 Opening Medical Records for: " + email);

            MedicalRecordController medicalController = new MedicalRecordController();
            medicalController.setCurrentUser(email);

            MedicalRecordsPage recordsPage = new MedicalRecordsPage(backToDashboard(), medicalController);
            setPage(recordsPage.getView());

        } catch (Exception ex) {
            System.err.println("❌ Error loading Medical Records: " + ex.getMessage());
            ex.printStackTrace();
            setPage(createPlaceholderContent("Medical Records"));
        }
    }

    private void toggleSidebar() {
        if (sidebarVisible) {
            rootLayout.setLeft(null);
            sidebarVisible = false;
        } else {
            rootLayout.setLeft(sidebarContainer);
            sidebarVisible = true;
        }
    }

    private Runnable backToDashboard() {
        return () -> {
            contentScrollPane.setContent(createDashboardContent());
            contentScrollPane.setVvalue(0);
        };
    }

    private void setPage(javafx.scene.Node node) {
        contentScrollPane.setContent(node);
        contentScrollPane.setVvalue(0);
    }

    private String getInactiveStyle() {
        return "-fx-background-color: transparent;" +
                "-fx-text-fill: #e8d4dc;" +
                "-fx-font-size: 13.5px;" +
                "-fx-cursor: hand;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 8 12 8 12;";
    }

    private String getHoverStyle() {
        return "-fx-background-color: rgba(248, 219, 227, 0.2);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 13.5px;" +
                "-fx-cursor: hand;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 8 12 8 12;";
    }

    private String getActiveStyle() {
        return "-fx-background-color: #f8dbe3;" +
                "-fx-text-fill: #b7135b;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 8 12 8 12;";
    }

    private void setActiveButton(Button btn) {
        if (btn == null)
            return;
        if (currentActiveBtn != null && currentActiveBtn != btn) {
            Button oldBtn = currentActiveBtn;
            oldBtn.setStyle(getInactiveStyle());
            oldBtn.setOnMouseEntered(ev -> oldBtn.setStyle(getHoverStyle()));
            oldBtn.setOnMouseExited(ev -> oldBtn.setStyle(getInactiveStyle()));
        }
        currentActiveBtn = btn;
        btn.setStyle(getActiveStyle());
        btn.setOnMouseEntered(null);
        btn.setOnMouseExited(null);
    }

    private void openFindDoctorPage() {
        try {
            FindDoctorPage findDoctorPage = new FindDoctorPage(selectedDoctor -> {
                openBookingPage(selectedDoctor);
            });
            setPage(findDoctorPage.getPage());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public HBox createStaticHeader() {
        HBox headerRow = new HBox(20);
        headerRow.setAlignment(Pos.CENTER);
        headerRow.setPadding(new Insets(18, 35, 18, 35));
        headerRow.setStyle(
                "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #f0c5d1;" +
                        "-fx-border-width: 0 0 1 0;");
        headerRow.setMinHeight(65);
        headerRow.setMaxHeight(65);

        menuBtn = new Button("☰");
        menuBtn.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        menuBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #b7135b;" +
                        "-fx-cursor: hand; -fx-padding: 0 5;");
        menuBtn.setOnAction(e -> toggleSidebar());

        String fullName = UserSession.getInstance().getFullName();
        if (fullName == null || fullName.trim().isEmpty()) {
            fullName = "Patient";
        }

        VBox welcomeBox = new VBox(2);
        Label welcomeLabel = new Label("Welcome back");
        welcomeLabel.setStyle("-fx-text-fill: #855065; -fx-font-size: 13px;");
        Label nameLabel = new Label(fullName);
        nameLabel.setStyle(
                "-fx-text-fill: #170b23; -fx-font-size: 20px; -fx-font-weight: bold;");
        welcomeBox.getChildren().addAll(welcomeLabel, nameLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox rightBox = new HBox(15);
        rightBox.setAlignment(Pos.CENTER_RIGHT);

        bellIconNode = createBellIcon();
        profileIconNode = createProfileCircle();

        patientHistoryBtn = new Button("📝 Patient History");
        patientHistoryBtn.setStyle(
                "-fx-background-color: #b7135b;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13.5px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-padding: 8 20 8 20;" +
                        "-fx-cursor: hand;");

        patientHistoryBtn.setOnMouseEntered(e -> patientHistoryBtn.setStyle(
                "-fx-background-color: #9a0f4d;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13.5px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-padding: 8 20 8 20;" +
                        "-fx-cursor: hand;"));
        patientHistoryBtn.setOnMouseExited(e -> patientHistoryBtn.setStyle(
                "-fx-background-color: #b7135b;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13.5px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-padding: 8 20 8 20;" +
                        "-fx-cursor: hand;"));

        patientHistoryBtn.setOnAction(e -> openPatientHistoryPage());

        rightBox.getChildren().addAll(bellIconNode, patientHistoryBtn, profileIconNode);
        headerRow.getChildren().addAll(menuBtn, welcomeBox, spacer, rightBox);
        return headerRow;
    }

    private StackPane createBellIcon() {
        StackPane bellContainer = new StackPane();
        bellContainer.setStyle("-fx-cursor: hand;");

        Circle bellBg = new Circle(20);
        bellBg.setFill(Color.WHITE);
        bellBg.setStroke(Color.web("#f0c5d1"));
        bellBg.setStrokeWidth(1.5);

        Label bellIcon = new Label("🔔");
        bellIcon.setStyle("-fx-font-size: 16px;");

        // ✅ REAL-TIME BADGE
        bellBadgeNode = new StackPane();
        Circle badgeCircle = new Circle(8);
        badgeCircle.setFill(Color.web("#d32f2f"));
        badgeCircle.setStroke(Color.WHITE);
        badgeCircle.setStrokeWidth(1);
        bellBadgeCountLbl = new Label("0");
        bellBadgeCountLbl.setStyle("-fx-text-fill: white; -fx-font-size: 9px; -fx-font-weight: bold;");
        bellBadgeNode.getChildren().addAll(badgeCircle, bellBadgeCountLbl);
        StackPane.setAlignment(bellBadgeNode, Pos.TOP_RIGHT);
        bellBadgeNode.setTranslateX(7);
        bellBadgeNode.setTranslateY(-7);
        bellBadgeNode.setVisible(false); // starts hidden

        bellContainer.getChildren().addAll(bellBg, bellIcon, bellBadgeNode);

        // 🔔 Bell Click → Shake + Open Right-Side Drawer
        bellContainer.setOnMouseClicked(e -> {
            RotateTransition shake = new RotateTransition(Duration.millis(100), bellIcon);
            shake.setFromAngle(0);
            shake.setToAngle(15);
            shake.setCycleCount(4);
            shake.setAutoReverse(true);
            shake.play();

            showNotificationsOverlay();
        });

        // 🖱 Hover effect
        bellContainer.setOnMouseEntered(e -> {
            bellBg.setFill(Color.web("#fdf0d5"));
            ScaleTransition scaleUp = new ScaleTransition(Duration.millis(150), bellContainer);
            scaleUp.setToX(1.1);
            scaleUp.setToY(1.1);
            scaleUp.play();
        });

        bellContainer.setOnMouseExited(e -> {
            bellBg.setFill(Color.WHITE);
            ScaleTransition scaleDown = new ScaleTransition(Duration.millis(150), bellContainer);
            scaleDown.setToX(1.0);
            scaleDown.setToY(1.0);
            scaleDown.play();
        });

        return bellContainer;
    }

    private void addOverlay(StackPane overlay) {
        if (mainRootPane != null && !mainRootPane.getChildren().contains(overlay)) {
            mainRootPane.getChildren().add(overlay);
        }
    }

    private void removeOverlay(StackPane overlay) {
        if (mainRootPane != null) {
            mainRootPane.getChildren().remove(overlay);
        }
    }

    public void showNotificationsOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);");

        // Drawer Container
        VBox drawer = new VBox(0);
        drawer.setPrefWidth(420);
        drawer.setMaxWidth(420);
        drawer.setStyle(
                "-fx-background-color: #ffffff;" +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, -5, 0);");

        // ============ HEADER ============
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(22, 20, 18, 20));
        header.setStyle("-fx-background-color: #fdf0f4; -fx-border-color: #f3c2cd; -fx-border-width: 0 0 1.5 0;");

        Label bellEmoji = new Label("🔔");
        bellEmoji.setStyle("-fx-font-size: 20px;");

        Label title = new Label("  Notifications");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // ✅ Mark all read button
        Button markAllBtn = new Button("Mark all read");
        markAllBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #b7135b;" +
                "-fx-font-size: 11px;" +
                "-fx-cursor: hand;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 8;");
        markAllBtn.setOnAction(ev -> {
            new Thread(() -> notificationDao.markAllAsRead(loggedInEmail)).start();
        });

        Button closeBtn = new Button("✕");
        closeBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #b7135b;" +
                "-fx-font-size: 20px;" +
                "-fx-cursor: hand;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5;");

        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #880e4f;" +
                "-fx-font-size: 20px;" +
                "-fx-cursor: hand;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5;"));

        closeBtn.setOnMouseExited(e -> closeBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #b7135b;" +
                "-fx-font-size: 20px;" +
                "-fx-cursor: hand;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5;"));

        header.getChildren().addAll(bellEmoji, title, spacer, markAllBtn, closeBtn);

        // ============ NOTIFICATION LIST CONTAINER ============
        VBox notificationsList = new VBox(0);
        notificationsList.setPadding(new Insets(0));
        notificationsList.setStyle("-fx-background-color: #ffffff;");

        // ✅ Save reference for realtime refresh
        this.liveNotificationsListRef = notificationsList;
        this.liveOverlayRef = overlay;

        // ✅ FIRST RENDER from cached data
        renderLiveNotifications(notificationsList, overlay);

        ScrollPane scrollPane = new ScrollPane(notificationsList);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(
                "-fx-background: #ffffff;" +
                "-fx-background-color: #ffffff;" +
                "-fx-border-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        drawer.getChildren().addAll(header, scrollPane);

        StackPane.setAlignment(drawer, Pos.CENTER_RIGHT);
        overlay.getChildren().add(drawer);
        addOverlay(overlay);

        // 🎭 Slide in from Right
        drawer.setTranslateX(420);
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(450), drawer);
        slideIn.setToX(0);
        slideIn.setInterpolator(Interpolator.EASE_OUT);
        slideIn.play();

        // Close action
        Runnable closeDrawer = () -> {
            TranslateTransition slideOut = new TranslateTransition(Duration.millis(300), drawer);
            slideOut.setToX(420);
            slideOut.setInterpolator(Interpolator.EASE_IN);
            slideOut.setOnFinished(ev -> {
                removeOverlay(overlay);
                // Cleanup refs
                if (liveOverlayRef == overlay) {
                    liveOverlayRef = null;
                    liveNotificationsListRef = null;
                }
            });
            slideOut.play();
        };

        closeBtn.setOnAction(e -> closeDrawer.run());
        overlay.setOnMouseClicked(e -> {
            if (e.getTarget() == overlay) closeDrawer.run();
        });
    }

    private void renderLiveNotifications(VBox notificationsList, StackPane overlay) {
        Platform.runLater(() -> {
            notificationsList.getChildren().clear();

            List<AppNotification> list = this.currentNotifications;

            if (list == null || list.isEmpty()) {
                // ============ EMPTY STATE ============
                VBox emptyState = new VBox(15);
                emptyState.setAlignment(Pos.CENTER);
                emptyState.setPadding(new Insets(80, 30, 80, 30));

                Label emptyIcon = new Label("🔕");
                emptyIcon.setStyle("-fx-font-size: 48px;");

                Label emptyTitle = new Label("No notifications yet");
                emptyTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
                emptyTitle.setStyle("-fx-text-fill: #b7135b;");

                Label emptyDesc = new Label("When you receive appointment updates,\nhealth reminders, or alerts — they'll appear here.");
                emptyDesc.setStyle("-fx-text-fill: #855065; -fx-font-size: 13px; -fx-text-alignment: center;");
                emptyDesc.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
                emptyDesc.setWrapText(true);

                Region divider = new Region();
                divider.setMinHeight(1);
                divider.setMaxHeight(1);
                divider.setMaxWidth(200);
                divider.setStyle("-fx-background-color: #f3c2cd;");

                Label hint = new Label("💡 Tip: Add a task with time to get reminders");
                hint.setStyle("-fx-text-fill: #a0667a; -fx-font-size: 12px;");

                emptyState.getChildren().addAll(emptyIcon, emptyTitle, emptyDesc, divider, hint);
                notificationsList.getChildren().add(emptyState);
                return;
            }

            // Group by type
            List<AppNotification> doctorList = new java.util.ArrayList<>();
            List<AppNotification> healthList = new java.util.ArrayList<>();
            List<AppNotification> systemList = new java.util.ArrayList<>();

            for (AppNotification n : list) {
                String type = n.getType() == null ? "SYSTEM" : n.getType().toUpperCase();
                if (type.contains("APPOINTMENT") || type.contains("DOCTOR")) {
                    doctorList.add(n);
                } else if (type.contains("TASK") || type.contains("HEALTH") || type.contains("REMINDER")) {
                    healthList.add(n);
                } else {
                    systemList.add(n);
                }
            }

            if (!doctorList.isEmpty()) {
                notificationsList.getChildren().add(createNotifCategoryHeader("Doctor"));
                for (AppNotification n : doctorList) {
                    notificationsList.getChildren().add(createLiveNotifItem(n, "DOCTOR", overlay));
                }
            }
            if (!healthList.isEmpty()) {
                notificationsList.getChildren().add(createNotifCategoryHeader("Health"));
                for (AppNotification n : healthList) {
                    notificationsList.getChildren().add(createLiveNotifItem(n, "HEALTH", overlay));
                }
            }
            if (!systemList.isEmpty()) {
                notificationsList.getChildren().add(createNotifCategoryHeader("System"));
                for (AppNotification n : systemList) {
                    notificationsList.getChildren().add(createLiveNotifItem(n, "SYSTEM", overlay));
                }
            }
        });
    }

    private HBox createNotifCategoryHeader(String category) {
        HBox headerBox = new HBox(8);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(18, 20, 8, 20));
        headerBox.setStyle("-fx-background-color: #fdf7f9;");

        String headerIcon;
        switch (category.toUpperCase()) {
            case "DOCTOR":  headerIcon = "🩺"; break;
            case "HEALTH":  headerIcon = "💊"; break;
            default:        headerIcon = "🔔"; break;
        }

        Label iconLbl = new Label(headerIcon);
        iconLbl.setStyle("-fx-font-size: 14px;");

        Label headerLabel = new Label(category + " Notifications");
        headerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        headerLabel.setStyle("-fx-text-fill: #b7135b;");

        Region line = new Region();
        HBox.setHgrow(line, Priority.ALWAYS);
        line.setMinHeight(1);
        line.setMaxHeight(1);
        line.setStyle("-fx-background-color: #f3c2cd;");

        headerBox.getChildren().addAll(iconLbl, headerLabel, line);
        return headerBox;
    }

    private HBox createLiveNotifItem(AppNotification n, String type, StackPane overlay) {
        HBox item = new HBox(14);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(14, 20, 14, 20));

        // Unread → highlighted bg
        String baseBg = n.isRead() ? "#fef8fa" : "#fdecee";
        String baseStyle =
                "-fx-background-color: " + baseBg + ";" +
                "-fx-border-color: #f8e0e8;" +
                "-fx-border-width: 0 0 1 0;" +
                "-fx-cursor: hand;";
        item.setStyle(baseStyle);

        // Icon circle
        StackPane iconCircle = new StackPane();
        Circle iconBg = new Circle(18);
        iconBg.setFill(Color.web("#fce4ec"));
        iconBg.setStroke(Color.web("#f3c2cd"));
        iconBg.setStrokeWidth(1);

        String iconEmoji;
        switch (type) {
            case "DOCTOR": iconEmoji = "🩺"; break;
            case "HEALTH": iconEmoji = "⏰"; break;
            default:       iconEmoji = "🔔";
        }
        Label iconLbl = new Label(iconEmoji);
        iconLbl.setStyle("-fx-font-size: 16px;");
        iconCircle.getChildren().addAll(iconBg, iconLbl);

        // Text
        VBox textBox = new VBox(4);
        HBox.setHgrow(textBox, Priority.ALWAYS);

        HBox titleRow = new HBox(6);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label titleLbl = new Label(n.getTitle() == null ? "Notification" : n.getTitle());
        titleLbl.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        titleLbl.setStyle("-fx-text-fill: #3d1f2b;");

        Region ts = new Region();
        HBox.setHgrow(ts, Priority.ALWAYS);

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM · hh:mm a");
        Label timeLbl = new Label(sdf.format(new Date(n.getTimestamp())));
        timeLbl.setStyle("-fx-text-fill: #855065; -fx-font-size: 10px;");

        titleRow.getChildren().addAll(titleLbl, ts, timeLbl);

        Label msgLbl = new Label(n.getMessage() == null ? "" : n.getMessage());
        msgLbl.setFont(Font.font("Arial", FontWeight.NORMAL, 12.5));
        msgLbl.setStyle("-fx-text-fill: #3d1f2b;");
        msgLbl.setWrapText(true);

        String hintText = "";
        if (type.equals("DOCTOR")) hintText = "Tap to view appointment →";
        else if (type.equals("HEALTH")) hintText = "Tap to open daily plan →";

        textBox.getChildren().addAll(titleRow, msgLbl);
        if (!hintText.isEmpty()) {
            Label hintLbl = new Label(hintText);
            hintLbl.setFont(Font.font("Arial", 11));
            hintLbl.setStyle("-fx-text-fill: #b7135b;");
            textBox.getChildren().add(hintLbl);
        }

        Label arrow = new Label("");
        if (type.equals("DOCTOR") || type.equals("HEALTH")) {
            arrow.setText("›");
            arrow.setStyle("-fx-font-size: 22px; -fx-text-fill: #b7135b; -fx-font-weight: bold;");
        }

        // Unread dot
        if (!n.isRead()) {
            Circle unreadDot = new Circle(4);
            unreadDot.setFill(Color.web("#b7135b"));
            HBox rightBox = new HBox(6, unreadDot, arrow);
            rightBox.setAlignment(Pos.CENTER);
            item.getChildren().addAll(iconCircle, textBox, rightBox);
        } else {
            item.getChildren().addAll(iconCircle, textBox, arrow);
        }

        // Hover
        item.setOnMouseEntered(e -> item.setStyle(
                "-fx-background-color: #fce4ec;" +
                "-fx-border-color: #f3c2cd;" +
                "-fx-border-width: 0 0 1 0;" +
                "-fx-cursor: hand;"));
        item.setOnMouseExited(e -> item.setStyle(baseStyle));

        // Click → mark read + redirect
        item.setOnMouseClicked(e -> {
            // Mark as read in Firestore
            if (!n.isRead() && n.getId() != null) {
                new Thread(() -> notificationDao.markAsRead(n.getId())).start();
            }

            // Slide out then redirect
            Runnable closeAndRedirect = () -> {
                for (javafx.scene.Node child : overlay.getChildren()) {
                    if (child instanceof VBox) {
                        VBox drawerNode = (VBox) child;
                        TranslateTransition slideOut = new TranslateTransition(Duration.millis(300), drawerNode);
                        slideOut.setToX(420);
                        slideOut.setInterpolator(Interpolator.EASE_IN);
                        slideOut.setOnFinished(ev -> {
                            removeOverlay(overlay);
                            liveOverlayRef = null;
                            liveNotificationsListRef = null;
                            switch (type) {
                                case "DOCTOR": redirectToAppointments(); break;
                                case "HEALTH": redirectToDailyPlan(); break;
                                default: break;
                            }
                        });
                        slideOut.play();
                        break;
                    }
                }
            };
            closeAndRedirect.run();
        });

        return item;
    }

    private void redirectToAppointments() {
        Platform.runLater(() -> {
            try {
                String[] defaultSlots = {"09:30", "11:00", "14:30", "16:00", "17:30"};
                AppointmentBookingPage appointmentPage = new AppointmentBookingPage(
                        "Dr. Ananya Rao",
                        "Gynecology · Women's Health",
                        "Pune",
                        defaultSlots,
                        backToDashboard());
                setPage(appointmentPage.getPage());
                System.out.println("✅ Redirected to Appointments tab");
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Appointments"));
            }
        });
    }

    private void redirectToDailyPlan() {
        Platform.runLater(() -> {
            try {
                DailyPlanePage dailyPage = new DailyPlanePage(backToDashboard());
                setPage(dailyPage.getView());

                if (contentScrollPane.getScene() != null
                        && contentScrollPane.getScene().getWindow() instanceof javafx.stage.Stage) {
                    dailyPage.startReminders((javafx.stage.Stage) contentScrollPane.getScene().getWindow());
                }
                System.out.println("✅ Redirected to Daily Plan tab");
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Daily Plan"));
            }
        });
    }

    private StackPane createProfileCircle() {
        StackPane profileCircle = new StackPane();
        profileCircle.setStyle("-fx-cursor: hand;");

        Circle profileBg = new Circle(22);
        profileBg.setFill(Color.web("#fdebd3"));

        String fullName = UserSession.getInstance().getFullName();
        String initialStr = "P";
        if (fullName != null && !fullName.trim().isEmpty()) {
            String[] parts = fullName.trim().split(" ");
            initialStr = String.valueOf(parts[0].charAt(0));
            if (parts.length > 1) {
                initialStr += parts[1].charAt(0);
            }
        }

        Label initials = new Label(initialStr.toUpperCase());
        initials.setStyle("-fx-text-fill: #d35d22; -fx-font-weight: bold; -fx-font-size: 14px;");

        Circle onlineDot = new Circle(5);
        onlineDot.setFill(Color.web("#00796b"));
        onlineDot.setStroke(Color.WHITE);
        onlineDot.setStrokeWidth(2);
        StackPane.setAlignment(onlineDot, Pos.BOTTOM_RIGHT);
        onlineDot.setTranslateX(2);
        onlineDot.setTranslateY(2);

        profileCircle.getChildren().addAll(profileBg, initials, onlineDot);
        profileCircle.setOnMouseClicked(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Profile");

            String currentName = UserSession.getInstance().getFullName();
            if (currentName == null || currentName.isEmpty())
                currentName = "Patient";
            String email = UserSession.getLoggedInEmail();
            if (email == null)
                email = loggedInEmail;

            alert.setHeaderText(currentName);
            alert.setContentText("Email: " + email + "\nStatus: Active");
            alert.showAndWait();
        });
        return profileCircle;
    }

    // ===============================================
    // ===============================================
    private VBox createSidebar() {
        HBox logoBox = new HBox(12);
        logoBox.setAlignment(Pos.CENTER);
        logoBox.setPadding(new Insets(25, 20, 15, 20));
        logoBox.setStyle("-fx-background-color: #3d1f2b; -fx-border-color: #5c3040; -fx-border-width: 0 0 1 0;");
        logoBox.setMinHeight(90);
        logoBox.setMaxHeight(90);

        ImageView logoImageView = new ImageView();
        try {
            Image logoImage = new Image(getClass().getResourceAsStream("/assets/images/LogoImage.png"));
            if (!logoImage.isError()) {
                logoImageView.setImage(logoImage);
                logoImageView.setFitWidth(55);
                logoImageView.setFitHeight(55);
                logoImageView.setPreserveRatio(true);
                Circle clip = new Circle(27.5, 27.5, 27.5);
                logoImageView.setClip(clip);
            }
        } catch (Exception ex) {
            System.err.println("Logo error: " + ex.getMessage());
        }

        VBox logoText = new VBox(2);
        Label brandName = new Label("HerHealth");
        brandName.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 22px; -fx-font-weight: bold;");
        Label tagline = new Label("Women for Wellness");
        tagline.setStyle("-fx-text-fill: #d4a5b3; -fx-font-size: 12px;");
        logoText.getChildren().addAll(brandName, tagline);
        logoBox.getChildren().addAll(logoImageView, logoText);

        VBox menuBox = new VBox();
        menuBox.setStyle("-fx-background-color: #3d1f2b;");
        menuBox.setPadding(new Insets(10, 5, 25, 5));
        menuBox.setSpacing(4);

        // OVERVIEW
        menuBox.getChildren().add(createSectionHeader("OVERVIEW"));

        Button dashboardBtn = createNavButton("▣", "Dashboard", true);
        currentActiveBtn = dashboardBtn;
        dashboardBtn.setOnAction(e -> {
            setActiveButton(dashboardBtn);
            setPage(createDashboardContent());
        });

        Button bodyMetricsBtn = createNavButton("〰", "Body Metrics", false);
        bodyMetricsBtn.setOnAction(e -> {
            setActiveButton(bodyMetricsBtn);
            try {
                BodyMatricesButton bodyPage = new BodyMatricesButton(backToDashboard(), contentScrollPane, this);
                setPage(bodyPage.getView());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Body Metrics"));
            }
        });

        Button myConditionsBtn = createNavButton("♡", "My Conditions", false);
        myConditionsBtn.setOnAction(e -> {
            setActiveButton(myConditionsBtn);
            try {
                MyConditionsPage conditionsPage = new MyConditionsPage(
                        backToDashboard(),
                        contentScrollPane,
                        doctor -> openBookingPage(doctor));
                setPage(conditionsPage.getPage());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("My Conditions"));
            }
        });

        Button healthProfileBtn = createNavButton("👤", "Health Profile", false);
        healthProfileBtn.setOnAction(e -> {
            setActiveButton(healthProfileBtn);
            try {
                HealthProfilePage profilePage = new HealthProfilePage(backToDashboard());
                setPage(profilePage.getPage());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Health Profile"));
            }
        });

        menuBox.getChildren().addAll(dashboardBtn, bodyMetricsBtn, myConditionsBtn, healthProfileBtn);
        menuBox.getChildren().add(createSidebarSeparator());

        // CONDITION CARE
        menuBox.getChildren().add(createSectionHeader("CONDITION CARE"));

        Button pcosBtn = createNavButton("⚘", "PMOS Care", false);
        pcosBtn.setOnAction(e -> {
            setActiveButton(pcosBtn);
            try {
                PCOSCarePage pcosPage = new PCOSCarePage(backToDashboard());
                setPage(pcosPage.getView());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("PCOS Care"));
            }
        });

        Button pcodBtn = createNavButton("⚘", "PCOD Care", false);
        pcodBtn.setOnAction(e -> {
            setActiveButton(pcodBtn);
            try {
                PCODCarePage pcodPage = new PCODCarePage(backToDashboard());
                setPage(pcodPage.getView());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("PCOD Care"));
            }
        });

        Button thyroidBtn = createNavButton("〰", "Thyroid Health", false);
        thyroidBtn.setOnAction(e -> {
            setActiveButton(thyroidBtn);
            try {
                ThyroidCarePage thyroidPage = new ThyroidCarePage(backToDashboard());
                setPage(thyroidPage.getView());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Thyroid Health"));
            }
        });

        Button anemiaBtn = createNavButton("💧", "Anemia Care", false);
        anemiaBtn.setOnAction(e -> {
            setActiveButton(anemiaBtn);
            try {
                AnemiaCarePage anemiaPage = new AnemiaCarePage(backToDashboard());
                setPage(anemiaPage.getView());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Anemia Care"));
            }
        });

        menuBox.getChildren().addAll(pcosBtn, pcodBtn, thyroidBtn, anemiaBtn);
        menuBox.getChildren().add(createSidebarSeparator());

        // DAILY CARE
        menuBox.getChildren().add(createSectionHeader("DAILY CARE"));

        Button cycleBtn = createNavButton("▦", "Cycle Tracker", false);
        cycleBtn.setOnAction(e -> {
            setActiveButton(cycleBtn);
            try {
                CycleTracker cyclePage = new CycleTracker(backToDashboard());
                setPage(cyclePage.getView());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Cycle Tracker"));
            }
        });

        Button dietBtn = createNavButton("🍎", "Healthy Diet", false);
        dietBtn.setOnAction(e -> {
            setActiveButton(dietBtn);
            try {
                HealthyDietPage dietPage = new HealthyDietPage(backToDashboard());
                setPage(dietPage.getPage());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Healthy Diet"));
            }
        });

        Button yogaBtn = createNavButton("⚘", "Yoga & Fitness", false);
        yogaBtn.setOnAction(e -> {
            setActiveButton(yogaBtn);
            try {
                YogaFitnessPage yogaPage = new YogaFitnessPage(backToDashboard());
                setPage(yogaPage.getPage());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Yoga & Fitness"));
            }
        });

        Button moodBtn = createNavButton("☺", "Mood Tracker", false);
        moodBtn.setOnAction(e -> {
            setActiveButton(moodBtn);
            try {
                MoodTrackerPage moodPage = new MoodTrackerPage();
                setPage(moodPage.getView());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Mood Tracker"));
            }
        });

        Button dailyPlanBtn = createNavButton("☰", "Daily Plan", false);
        dailyPlanBtn.setOnAction(e -> {
            setActiveButton(dailyPlanBtn);
            try {
                DailyPlanePage dailyPage = new DailyPlanePage(backToDashboard());
                setPage(dailyPage.getView());
                if (contentScrollPane.getScene() != null
                        && contentScrollPane.getScene().getWindow() instanceof javafx.stage.Stage) {
                    dailyPage.startReminders((javafx.stage.Stage) contentScrollPane.getScene().getWindow());
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Daily Plan"));
            }
        });

        menuBox.getChildren().addAll(cycleBtn, dietBtn, yogaBtn, moodBtn, dailyPlanBtn);
        menuBox.getChildren().add(createSidebarSeparator());

        // RECORDS & CARE TEAM
        menuBox.getChildren().add(createSectionHeader("RECORDS & CARE TEAM"));

        Button reportBtn = createNavButton("◧", "Report Analyzer", false);
        reportBtn.setOnAction(e -> {
            setActiveButton(reportBtn);
            try {
                ReportAnalyzerPage reportPage = new ReportAnalyzerPage(backToDashboard());
                setPage(reportPage.getPage());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Report Analyzer"));
            }
        });
        UserSession userSession = new UserSession();
        String email = userSession.getEmail();
        Button timelineBtn = createNavButton("◔", "Health Timeline", false);
        timelineBtn.setOnAction(e -> {
            setActiveButton(timelineBtn);
            try {
                HealthTimelinePage timelinePage = new HealthTimelinePage(backToDashboard(), email);
                setPage(timelinePage.getView());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Health Timeline"));
            }
        });

        Button findDoctorBtn = createNavButton("⚕", "Find a Doctor", false);
        findDoctorBtn.setOnAction(e -> {
            setActiveButton(findDoctorBtn);
            openFindDoctorPage();
        });

        Button appointmentsBtn = createNavButton("◉", "Appointments", false);
        appointmentsBtn.setOnAction(e -> {
            setActiveButton(appointmentsBtn);
            try {
                String[] defaultSlots = { "09:30", "11:00", "14:30", "16:00", "17:30" };
                AppointmentBookingPage appointmentPage = new AppointmentBookingPage(
                        "Dr. Ananya Rao",
                        "Gynecology · Women's Health",
                        "Pune",
                        defaultSlots,
                        backToDashboard());
                setPage(appointmentPage.getPage());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Appointments"));
            }
        });

        Button medRecordsBtn = createNavButton("◧", "Medical Records", false);
        medRecordsBtn.setOnAction(e -> {
            setActiveButton(medRecordsBtn);
            openMedicalRecordsPage();
        });

        historySidebarBtn = createNavButton("📝", "Patient History", false);
        historySidebarBtn.setOnAction(e -> openPatientHistoryPage());

        menuBox.getChildren().addAll(reportBtn, timelineBtn, findDoctorBtn, appointmentsBtn, medRecordsBtn,
                historySidebarBtn);
        menuBox.getChildren().add(createSidebarSeparator());

        // EMERGENCY & SAFETY
        menuBox.getChildren().add(createSectionHeader("EMERGENCY & SAFETY"));

        Button familyBtn = createNavButton("♥", "Family Alert", false);
        familyBtn.setOnAction(e -> {
            setActiveButton(familyBtn);
            try {
                FamilyAlertPage familyPage = new FamilyAlertPage(backToDashboard());
                setPage(familyPage.getView());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Family Alert"));
            }
        });

        Button hospitalBtn = createNavButton("✚", "Hospital", false);
        hospitalBtn.setOnAction(e -> {
            setActiveButton(hospitalBtn);
            try {
                HospitalPage hospitalPage = new HospitalPage(backToDashboard());
                setPage(hospitalPage.getView());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Hospital"));
            }
        });

        Button ambulanceBtn = createNavButton("♧", "Ambulance", false);
        ambulanceBtn.setOnAction(e -> {
            setActiveButton(ambulanceBtn);
            try {
                AmbulancePage ambulancePage = new AmbulancePage(backToDashboard());
                setPage(ambulancePage.getView());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Ambulance"));
            }
        });

        menuBox.getChildren().addAll(familyBtn, hospitalBtn, ambulanceBtn);
        menuBox.getChildren().add(createSidebarSeparator());

        // LOGOUT
        Button logoutBtn = new Button("⏻   Logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setAlignment(Pos.CENTER);
        logoutBtn.setPadding(new Insets(12, 20, 12, 20));
        logoutBtn.setStyle(
                "-fx-background-color: rgba(211,47,47,0.15);" +
                        "-fx-text-fill: #d32f2f;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 12;");
        VBox.setMargin(logoutBtn, new Insets(5, 12, 0, 12));

        logoutBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Logout");
            alert.setHeaderText("Are you sure?");
            alert.setContentText("You will be redirected to login.");
            alert.showAndWait().ifPresent(r -> {
                if (r == ButtonType.OK) {
                    IncomingCallListener.stop();
                    // ✅ Cleanup notifications
                    try {
                        ReminderScheduler.stop();
                        notificationDao.removeAllListeners();
                    } catch (Exception ignored) {}
                    if (logoutCallback != null) {
                        logoutCallback.run();
                    }
                }
            });
        });
        menuBox.getChildren().add(logoutBtn);

        ScrollPane menuScroll = new ScrollPane(menuBox);
        menuScroll.setFitToWidth(true);
        menuScroll.setStyle(
                "-fx-background: #3d1f2b;" +
                        "-fx-background-color: #3d1f2b;" +
                        "-fx-border-color: transparent; -fx-padding: 0;");
        menuScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        menuScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(menuScroll, Priority.ALWAYS);

        menuBox.setOnScroll(event -> {
            double deltaY = event.getDeltaY() * 2;
            menuScroll.setVvalue(menuScroll.getVvalue() - deltaY / menuBox.getHeight());
        });

        VBox sidebarWrapper = new VBox();
        sidebarWrapper.setPrefWidth(280);
        sidebarWrapper.setMinWidth(280);
        sidebarWrapper.setMaxWidth(280);
        sidebarWrapper.setStyle(
                "-fx-background-color: #3d1f2b;" +
                        "-fx-border-color: #2a1520;" +
                        "-fx-border-width: 0 1 0 0;");
        sidebarWrapper.getChildren().addAll(logoBox, menuScroll);

        return sidebarWrapper;
    }

    private Button createNavButton(String icon, String text, boolean isActive) {
        Button btn = new Button(icon + "   " + text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setFont(Font.font("Arial", isActive ? FontWeight.BOLD : FontWeight.NORMAL, 13.5));

        String baseStyle = isActive ? getActiveStyle() : getInactiveStyle();
        btn.setStyle(baseStyle);

        VBox.setMargin(btn, new Insets(1, 20, 1, 20));

        if (!isActive) {
            btn.setOnMouseEntered(ev -> btn.setStyle(getHoverStyle()));
            btn.setOnMouseExited(ev -> btn.setStyle(getInactiveStyle()));
        }
        return btn;
    }

    private Label createSectionHeader(String text) {
        Label header = new Label(text);
        header.setStyle("-fx-text-fill: #855065; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 15 20 5 20;");
        header.setMaxWidth(Double.MAX_VALUE);
        return header;
    }

    private Region createSidebarSeparator() {
        Region sep = new Region();
        sep.setMinHeight(1);
        sep.setMaxHeight(1);
        sep.setStyle("-fx-background-color: rgba(255,255,255,0.08);");
        VBox.setMargin(sep, new Insets(5, 15, 5, 15));
        return sep;
    }

    private VBox createDashboardContent() {
        VBox content = new VBox(25);
        content.setPadding(new Insets(35, 40, 40, 40));
        content.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        content.setFillWidth(true);

        HBox titleRow = new HBox();
        titleRow.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(5);
        Label pageTitle = new Label("Dashboard");
        pageTitle.setStyle("-fx-text-fill: #170b23; -fx-font-size: 32px; -fx-font-weight: bold;");
        Label pageSub = new Label("Everything your care team looks at, updated as you log through the day.");
        pageSub.setStyle("-fx-text-fill: #855065; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(pageTitle, pageSub);

        Region titleSpacer = new Region();
        HBox.setHgrow(titleSpacer, Priority.ALWAYS);

        Button startConsult = new Button("✦ Start Consult");
        startConsult.setStyle(
                "-fx-background-color: white;" +
                        "-fx-text-fill: #170b23;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-border-color: #f3c2cd;" +
                        "-fx-border-radius: 25;" +
                        "-fx-padding: 10 22;" +
                        "-fx-cursor: hand;");
        startConsult.setOnAction(e -> openFindDoctorPage());

        Button emergencySOS = new Button("⚡ Emergency SOS");
        emergencySOS.setStyle(
                "-fx-background-color: #d32f2f;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-padding: 10 22;" +
                        "-fx-cursor: hand;");
        emergencySOS.setOnAction(e -> {
            try {
                FamilyAlertPage familyPage = new FamilyAlertPage(backToDashboard());
                setPage(familyPage.getView());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Emergency & Safety"));
            }
        });

        HBox btnBox = new HBox(12, startConsult, emergencySOS);
        btnBox.setAlignment(Pos.CENTER_RIGHT);
        titleRow.getChildren().addAll(titleBox, titleSpacer, btnBox);
        content.getChildren().add(titleRow);

        HBox healthRow = new HBox(20);
        healthRow.setPrefHeight(280);
        healthRow.setFillHeight(true);

        VBox trendCard = createCard("", 0, 270);
        HBox.setHgrow(trendCard, Priority.ALWAYS);
        trendCard.setMaxWidth(Double.MAX_VALUE);
        HBox trendHeader = new HBox();
        trendHeader.setAlignment(Pos.CENTER_LEFT);
        Label trendTitle = new Label("Health score trend");
        trendTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #170b23;");
        Region trendSpacer = new Region();
        HBox.setHgrow(trendSpacer, Priority.ALWAYS);
        Label trendBadge = new Label("+12 this week");
        trendBadge.setStyle(
                "-fx-background-color: #fdebd3; -fx-text-fill: #d35d22; -fx-padding: 5 14; -fx-background-radius: 15; -fx-font-size: 12px;");
        trendHeader.getChildren().addAll(trendTitle, trendSpacer, trendBadge);
        Canvas chartCanvas = new Canvas(650, 200);
        drawHealthChart(chartCanvas);
        trendCard.getChildren().addAll(trendHeader, chartCanvas);

        VBox scoreCard = createCard("", 350, 270);
        scoreCard.setMinWidth(350);
        Label scoreTitle = new Label("Health score");
        scoreTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #170b23;");
        StackPane donut = createDonutScore(86, "Excellent");
        VBox metricsBox = new VBox(10);
        metricsBox.getChildren().addAll(
                createMetricBar("Hormonal balance", 78, "#d32f2f"),
                createMetricBar("Nutrition", 84, "#e65100"),
                createMetricBar("Mental wellness", 91, "#00796b"));
        scoreCard.getChildren().addAll(scoreTitle, donut, metricsBox);
        healthRow.getChildren().addAll(trendCard, scoreCard);
        content.getChildren().add(healthRow);

        HBox statsRow = new HBox(20);
        statsRow.setFillHeight(true);
        VBox stat1 = createStatCard("🔥", "Calories", "1,480", "of 1,900 kcal");
        VBox stat2 = createStatCard("💧", "Water", "1.9 L", "of 2.5 L");
        VBox stat3 = createStatCard("👣", "Steps", "7,240", "of 9,000");
        VBox stat4 = createStatCard("🌙", "Sleep", "7h 48m", "Good quality");
        HBox.setHgrow(stat1, Priority.ALWAYS);
        HBox.setHgrow(stat2, Priority.ALWAYS);
        HBox.setHgrow(stat3, Priority.ALWAYS);
        HBox.setHgrow(stat4, Priority.ALWAYS);
        statsRow.getChildren().addAll(stat1, stat2, stat3, stat4);
        content.getChildren().add(statsRow);

        HBox bottomRow = new HBox(20);
        bottomRow.setFillHeight(true);

        VBox medicineCard = createCard("", 0, 0);
        HBox.setHgrow(medicineCard, Priority.ALWAYS);
        medicineCard.setMaxWidth(Double.MAX_VALUE);
        medicineCard.setFillWidth(true);
        Label medTitle = new Label("Today's medicine");
        medTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #170b23;");
        medicineCard.getChildren().addAll(
                medTitle,
                createMedicineItem("Ferrous ascorbate", "8:00 AM", "Taken", "#00796b"),
                createMedicineItem("Vitamin D3", "1:00 PM", "Taken", "#00796b"),
                createMedicineItem("Metformin 500mg", "9:00 PM", "Due", "#d32f2f"));

        VBox adherenceCard = createCard("", 0, 0);
        HBox.setHgrow(adherenceCard, Priority.ALWAYS);
        adherenceCard.setMaxWidth(Double.MAX_VALUE);
        Label adhTitle = new Label("Medicine adherence");
        adhTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #170b23;");
        Canvas barChart = new Canvas(250, 160);
        drawBarChart(barChart);
        adherenceCard.getChildren().addAll(adhTitle, barChart);

        VBox upcomingCard = createCard("", 0, 0);
        HBox.setHgrow(upcomingCard, Priority.ALWAYS);
        upcomingCard.setMaxWidth(Double.MAX_VALUE);
        Label upTitle = new Label("Upcoming & emergency");
        upTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #170b23;");
        Label nextApptLabel = new Label("Next appointment");
        nextApptLabel.setStyle("-fx-text-fill: #855065; -fx-font-size: 12px;");
        Label doctorName = new Label("Dr. Ananya Rao · Gynecology");
        doctorName.setStyle("-fx-text-fill: #170b23; -fx-font-size: 16px; -fx-font-weight: bold;");
        Label apptTime = new Label("Today, 4:30 PM · Video consult");
        apptTime.setStyle("-fx-text-fill: #855065; -fx-font-size: 13px;");
        Button viewAppt = new Button("View appointment");
        viewAppt.setMaxWidth(Double.MAX_VALUE);
        viewAppt.setStyle(
                "-fx-background-color: #3d1f2b;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-padding: 12 0;" +
                        "-fx-cursor: hand;");
        viewAppt.setOnAction(e -> {
            try {
                String[] slots = { "09:30", "11:00", "14:30", "16:00", "17:30" };
                AppointmentBookingPage apptPage = new AppointmentBookingPage(
                        "Dr. Ananya Rao",
                        "Gynecology · Women's Health",
                        "Pune",
                        slots,
                        backToDashboard());
                setPage(apptPage.getPage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        Region upSpacer = new Region();
        VBox.setVgrow(upSpacer, Priority.ALWAYS);
        upcomingCard.getChildren().addAll(upTitle, nextApptLabel, doctorName, apptTime, upSpacer, viewAppt);

        bottomRow.getChildren().addAll(medicineCard, adherenceCard, upcomingCard);
        content.getChildren().add(bottomRow);

        VBox healthProfileSection = createHealthProfileSection();
        content.getChildren().add(healthProfileSection);

        return content;
    }

    private VBox createHealthProfileSection() {
        VBox section = new VBox(18);
        section.setPadding(new Insets(10, 0, 0, 0));

        HBox sectionTitleRow = new HBox(12);
        sectionTitleRow.setAlignment(Pos.CENTER_LEFT);
        Label sectionIcon = new Label("👤");
        sectionIcon.setStyle("-fx-font-size: 24px;");
        VBox sectionTitleBox = new VBox(3);
        Label sectionTitle = new Label("Health Profile");
        sectionTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #170b23;");
        Label sectionSub = new Label("Your personal health summary at a glance");
        sectionSub.setStyle("-fx-font-size: 13px; -fx-text-fill: #855065;");
        sectionTitleBox.getChildren().addAll(sectionTitle, sectionSub);

        Region sectionSpacer = new Region();
        HBox.setHgrow(sectionSpacer, Priority.ALWAYS);

        Button viewFullProfile = new Button("View Full Profile →");
        viewFullProfile.setStyle(
                "-fx-background-color: #b7135b;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-padding: 10 22;" +
                        "-fx-cursor: hand;");
        viewFullProfile.setOnMouseEntered(e -> viewFullProfile.setStyle(
                "-fx-background-color: #9a0f4d;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-padding: 10 22;" +
                        "-fx-cursor: hand;"));
        viewFullProfile.setOnMouseExited(e -> viewFullProfile.setStyle(
                "-fx-background-color: #b7135b;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-padding: 10 22;" +
                        "-fx-cursor: hand;"));
        viewFullProfile.setOnAction(e -> {
            try {
                HealthProfilePage profilePage = new HealthProfilePage(backToDashboard());
                setPage(profilePage.getPage());
            } catch (Exception ex) {
                ex.printStackTrace();
                setPage(createPlaceholderContent("Health Profile"));
            }
        });

        sectionTitleRow.getChildren().addAll(sectionIcon, sectionTitleBox, sectionSpacer, viewFullProfile);
        section.getChildren().add(sectionTitleRow);

        HBox profileCardsRow = new HBox(20);
        profileCardsRow.setFillHeight(true);

        VBox personalCard = createCard("", 0, 0);
        HBox.setHgrow(personalCard, Priority.ALWAYS);
        personalCard.setMaxWidth(Double.MAX_VALUE);

        Label personalTitle = new Label("🧑 Personal Info");
        personalTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #170b23;");

        String userName = UserSession.getInstance().getFullName();
        if (userName == null || userName.isEmpty())
            userName = "Patient";
        String userEmail = UserSession.getLoggedInEmail();
        if (userEmail == null)
            userEmail = loggedInEmail;

        VBox personalDetails = new VBox(8);
        personalDetails.setPadding(new Insets(8, 0, 0, 0));
        personalDetails.getChildren().addAll(
                createProfileInfoRow("Name", userName),
                createProfileInfoRow("Email", userEmail),
                createProfileInfoRow("Gender", "Female"),
                createProfileInfoRow("Blood Group", "B+"));
        personalCard.getChildren().addAll(personalTitle, personalDetails);

        VBox vitalsCard = createCard("", 0, 0);
        HBox.setHgrow(vitalsCard, Priority.ALWAYS);
        vitalsCard.setMaxWidth(Double.MAX_VALUE);

        Label vitalsTitle = new Label("💓 Vitals Summary");
        vitalsTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #170b23;");

        VBox vitalsDetails = new VBox(8);
        vitalsDetails.setPadding(new Insets(8, 0, 0, 0));
        vitalsDetails.getChildren().addAll(
                createProfileInfoRow("Blood Pressure", "120/80 mmHg"),
                createProfileInfoRow("Heart Rate", "72 bpm"),
                createProfileInfoRow("BMI", "22.4 (Normal)"),
                createProfileInfoRow("Hemoglobin", "12.8 g/dL"));
        vitalsCard.getChildren().addAll(vitalsTitle, vitalsDetails);

        VBox conditionsCard = createCard("", 0, 0);
        HBox.setHgrow(conditionsCard, Priority.ALWAYS);
        conditionsCard.setMaxWidth(Double.MAX_VALUE);

        Label conditionsTitle = new Label("⚕ Active Conditions");
        conditionsTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #170b23;");

        VBox conditionsList = new VBox(10);
        conditionsList.setPadding(new Insets(8, 0, 0, 0));
        conditionsList.getChildren().addAll(
                createConditionBadge("PCOS", "#b7135b"),
                createConditionBadge("Iron Deficiency Anemia", "#e65100"),
                createConditionBadge("Vitamin D Deficiency", "#d35d22"),
                createConditionBadge("Thyroid (Monitoring)", "#00796b"));
        conditionsCard.getChildren().addAll(conditionsTitle, conditionsList);

        profileCardsRow.getChildren().addAll(personalCard, vitalsCard, conditionsCard);
        section.getChildren().add(profileCardsRow);

        HBox quickActionsRow = new HBox(15);
        quickActionsRow.setAlignment(Pos.CENTER_LEFT);

        Button updateProfileBtn = createProfileActionButton("✏ Update Profile", "#3d1f2b", "#ffffff");
        updateProfileBtn.setOnAction(e -> {
            try {
                HealthProfilePage profilePage = new HealthProfilePage(backToDashboard());
                setPage(profilePage.getPage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        Button viewRecordsBtn = createProfileActionButton("📋 View Records", "#ffffff", "#170b23");
        viewRecordsBtn.setOnAction(e -> openMedicalRecordsPage());

        Button viewHistoryBtn = createProfileActionButton("📝 Patient History", "#ffffff", "#170b23");
        viewHistoryBtn.setOnAction(e -> openPatientHistoryPage());

        quickActionsRow.getChildren().addAll(updateProfileBtn, viewRecordsBtn, viewHistoryBtn);
        section.getChildren().add(quickActionsRow);

        return section;
    }

    private HBox createProfileInfoRow(String label, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(6, 12, 6, 12));
        row.setStyle(COMMON_FEATURE_STYLE);

        Label labelText = new Label(label);
        labelText.setStyle("-fx-text-fill: #855065; -fx-font-size: 12px; -fx-min-width: 100;");
        labelText.setMinWidth(100);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label valueText = new Label(value);
        valueText.setStyle("-fx-text-fill: #170b23; -fx-font-size: 13px; -fx-font-weight: bold;");

        row.getChildren().addAll(labelText, spacer, valueText);
        return row;
    }

    private HBox createConditionBadge(String condition, String color) {
        HBox badge = new HBox(8);
        badge.setAlignment(Pos.CENTER_LEFT);
        badge.setPadding(new Insets(8, 14, 8, 14));
        badge.setStyle(
                "-fx-background-color: " + color + "15;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + color + "40;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 12;");

        Circle dot = new Circle(5);
        dot.setFill(Color.web(color));

        Label condLabel = new Label(condition);
        condLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px; -fx-font-weight: bold;");

        badge.getChildren().addAll(dot, condLabel);
        return badge;
    }

    private Button createProfileActionButton(String text, String bgColor, String textColor) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                        "-fx-text-fill: " + textColor + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-border-color: #f3c2cd;" +
                        "-fx-border-radius: 25;" +
                        "-fx-padding: 10 22;" +
                        "-fx-cursor: hand;");
        return btn;
    }

    private VBox createPlaceholderContent(String tabName) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(35, 40, 40, 40));
        content.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        content.setFillWidth(true);

        HBox titleRow = new HBox(15);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Button backBtn = createBackButton();
        backBtn.setOnAction(e -> setPage(createDashboardContent()));
        VBox titleBox = new VBox(5);
        Label title = new Label(tabName);
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #170b23;");
        Label sub = new Label("View and manage your " + tabName.toLowerCase() + " information.");
        sub.setStyle("-fx-text-fill: #855065; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(title, sub);
        titleRow.getChildren().addAll(backBtn, titleBox);
        content.getChildren().add(titleRow);

        VBox placeholderCard = createCard("", 0, 0);
        placeholderCard.setMaxWidth(Double.MAX_VALUE);
        placeholderCard.setAlignment(Pos.CENTER);
        placeholderCard.setMinHeight(400);
        Label comingSoon = new Label("🚧 Coming Soon");
        comingSoon.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #855065;");
        Label desc = new Label("This module is under development.");
        desc.setStyle("-fx-font-size: 14px; -fx-text-fill: #855065;");
        placeholderCard.getChildren().addAll(comingSoon, desc);
        content.getChildren().add(placeholderCard);
        return content;
    }

    public Button createBackButton() {
        Button backBtn = new Button("←");
        backBtn.setStyle(
                "-fx-background-color: white;" +
                        "-fx-text-fill: #170b23;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 50;" +
                        "-fx-border-color: #f3c2cd;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 50;" +
                        "-fx-min-width: 45; -fx-min-height: 45;" +
                        "-fx-max-width: 45; -fx-max-height: 45;" +
                        "-fx-cursor: hand;");
        return backBtn;
    }

    public VBox createCard(String titleText, double prefWidth, double prefHeight) {
        VBox card = new VBox(12);
        card.setStyle(COMMON_CARD_STYLE);
        card.setPadding(new Insets(22));
        card.setFillWidth(true);
        if (prefWidth > 0)
            card.setPrefWidth(prefWidth);
        if (prefHeight > 0)
            card.setPrefHeight(prefHeight);
        if (!titleText.isEmpty()) {
            Label title = new Label(titleText);
            title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #170b23;");
            card.getChildren().add(title);
        }
        return card;
    }

    public ScrollPane getContentScrollPane() {
        return contentScrollPane;
    }

    private VBox createStatCard(String icon, String label, String value, String subtext) {
        VBox card = new VBox(8);
        card.setStyle(COMMON_CARD_STYLE);
        card.setPadding(new Insets(22));
        card.setAlignment(Pos.TOP_LEFT);
        card.setMinHeight(130);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPrefWidth(200);
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 24px;");
        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #170b23;");
        Label labelLabel = new Label(label);
        labelLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #855065;");
        Label subLabel = new Label(subtext);
        subLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #613045;");
        card.getChildren().addAll(iconLabel, valueLabel, labelLabel, subLabel);
        return card;
    }

    private StackPane createDonutScore(int score, String label) {
        StackPane stack = new StackPane();
        Canvas canvas = new Canvas(140, 140);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setLineWidth(14);
        gc.setStroke(Color.web("#f3c2cd"));
        gc.strokeArc(15, 15, 110, 110, 0, 360, javafx.scene.shape.ArcType.OPEN);
        gc.setStroke(Color.web("#b7135b"));
        gc.strokeArc(15, 15, 110, 110, 90, -(score * 3.6), javafx.scene.shape.ArcType.OPEN);
        Label scoreLabel = new Label(String.valueOf(score));
        scoreLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #170b23;");
        Label descLabel = new Label(label);
        descLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #855065;");
        VBox textBox = new VBox(2);
        textBox.setAlignment(Pos.CENTER);
        textBox.getChildren().addAll(scoreLabel, descLabel);
        stack.getChildren().addAll(canvas, textBox);
        return stack;
    }

    private HBox createMetricBar(String name, int percentage, String color) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-text-fill: #855065; -fx-font-size: 12px;");
        nameLabel.setMinWidth(120);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label percLabel = new Label(percentage + "%");
        percLabel.setStyle("-fx-text-fill: #170b23; -fx-font-size: 12px; -fx-font-weight: bold;");
        percLabel.setMinWidth(35);
        StackPane barBg = new StackPane();
        barBg.setMinHeight(7);
        barBg.setMaxHeight(7);
        barBg.setPrefWidth(180);
        barBg.setStyle("-fx-background-color: #f3c2cd; -fx-background-radius: 5;");
        Region barFill = new Region();
        barFill.setMinHeight(7);
        barFill.setMaxHeight(7);
        barFill.setPrefWidth(180.0 * percentage / 100);
        barFill.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 5;");
        StackPane.setAlignment(barFill, Pos.CENTER_LEFT);
        barBg.getChildren().add(barFill);
        row.getChildren().addAll(nameLabel, spacer, barBg, percLabel);
        return row;
    }

    private HBox createMedicineItem(String name, String time, String status, String statusColor) {
        HBox item = new HBox(10);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(12, 15, 12, 15));
        item.setStyle(COMMON_FEATURE_STYLE);
        item.setMaxWidth(Double.MAX_VALUE);
        VBox infoBox = new VBox(3);
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #170b23;");
        Label timeLabel = new Label(time);
        timeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #855065;");
        infoBox.getChildren().addAll(nameLabel, timeLabel);
        HBox.setHgrow(infoBox, Priority.ALWAYS);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label statusLabel = new Label(status);
        statusLabel.setStyle(
                "-fx-text-fill: " + statusColor +
                        "; -fx-font-size: 12px; -fx-font-weight: bold;" +
                        " -fx-background-color: " + statusColor + "22;" +
                        " -fx-padding: 4 14; -fx-background-radius: 15;");
        item.getChildren().addAll(infoBox, spacer, statusLabel);
        return item;
    }

    private void drawHealthChart(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        gc.setStroke(Color.web("#f3c2cd"));
        gc.setLineWidth(1);
        String[] yLabels = { "100", "90", "80", "70", "60" };
        for (int i = 0; i < 5; i++) {
            double y = 20 + i * 40;
            gc.strokeLine(40, y, w - 20, y);
            gc.setFill(Color.web("#855065"));
            gc.setFont(Font.font("Arial", 11));
            gc.fillText(yLabels[i], 10, y + 4);
        }
        String[] days = { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun" };
        double xStart = 70;
        double xGap = (w - 100) / 6;
        for (int i = 0; i < 7; i++) {
            gc.setFill(Color.web("#855065"));
            gc.fillText(days[i], xStart + i * xGap - 10, h - 5);
        }
        double[] values = { 72, 74, 76, 80, 83, 86, 88 };
        double[] xPoints = new double[7];
        double[] yPoints = new double[7];
        for (int i = 0; i < 7; i++) {
            xPoints[i] = xStart + i * xGap;
            yPoints[i] = 20 + (100 - values[i]) * 4;
        }
        gc.setFill(Color.web("#b7135b", 0.15));
        gc.beginPath();
        gc.moveTo(xPoints[0], 180);
        for (int i = 0; i < 7; i++)
            gc.lineTo(xPoints[i], yPoints[i]);
        gc.lineTo(xPoints[6], 180);
        gc.closePath();
        gc.fill();
        gc.setStroke(Color.web("#b7135b"));
        gc.setLineWidth(2.5);
        for (int i = 0; i < 6; i++)
            gc.strokeLine(xPoints[i], yPoints[i], xPoints[i + 1], yPoints[i + 1]);
        gc.setFill(Color.web("#b7135b"));
        for (int i = 0; i < 7; i++)
            gc.fillOval(xPoints[i] - 4, yPoints[i] - 4, 8, 8);
    }

    private void drawBarChart(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double[] heights = { 120, 100, 130, 90, 140, 110, 125 };
        double barWidth = 25;
        double gap = 10;
        double x = 10;
        for (int i = 0; i < heights.length; i++) {
            gc.setFill(Color.web("#00796b"));
            gc.fillRoundRect(x, 160 - heights[i], barWidth, heights[i], 6, 6);
            x += barWidth + gap;
        }
    }
}
