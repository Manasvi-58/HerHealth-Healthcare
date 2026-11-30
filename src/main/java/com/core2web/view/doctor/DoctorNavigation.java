package com.core2web.view.doctor;

import com.core2web.controller.doctor.DoctorController;
import com.core2web.model.doctor.DoctorDB;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * Doctor module navigation.
 *
 * The verification gate now reads FIRESTORE directly
 * (Doctor collection -> status field). No in-memory
 * DoctorRegistry anymore:
 *
 *   Approved -> full portal
 *   Pending  -> PendingVerification screen
 *   Rejected -> PendingVerification screen (rejected state)
 *
 * The status is cached after the first check; the
 * "Check Status" button on the pending screen re-reads
 * Firestore (so an admin approval in the console is
 * picked up without restarting the app).
 */
public class DoctorNavigation {

    private final Stage stage;

    private final BorderPane root;

    // The doctor's email (set at login).
    private final String doctorEmail;

    // Cached from the last Firestore read.
    private String cachedStatus = null;   // Pending / Approved / Rejected
    private String cachedName = null;

    public DoctorNavigation(Stage stage, String doctorEmail) {

        this.stage = stage;
        this.doctorEmail =
                doctorEmail == null ? "" : doctorEmail.trim();

        this.root = new BorderPane();
        root.setStyle("-fx-background-color: #fff8f8;");
    }

    // Legacy constructor (demo doctor account)
    public DoctorNavigation(Stage stage) {
        this(stage, "m@email.com");
    }

    public void start() {
        showDashboard();
    }

    // =========================================================
    // =========================================================

    private void present(Node node, String title) {

        root.setCenter(node);

        Scene scene = stage.getScene();

        if (scene == null || scene.getRoot() != root) {
            scene = new Scene(root, 1200, 700);
            stage.setScene(scene);
        }

        stage.setTitle("HerHealth - " + title);
        stage.show();
    }

    private void showPage(Node page, String title) {

        if ("Approved".equalsIgnoreCase(cachedStatus)) {
            present(page, title);
            return;
        }

        // unknown or not approved yet -> verify against
        verify(() -> {
            if ("Approved".equalsIgnoreCase(cachedStatus)) {
                present(page, title);
            } else {
                showPending();
            }
        });
    }

    private void verify(Runnable onResult) {

        new Thread(() -> {

            DoctorDB doc = null;

            try {
                doc = new DoctorController()
                        .getDoctorByEmail(doctorEmail);
            } catch (Exception e) {
                System.out.println(
                    "⚠ Verification check failed: "
                    + e.getMessage());
            }

            final DoctorDB fDoc = doc;

            Platform.runLater(() -> {

                if (fDoc != null) {
                    cachedStatus = fDoc.getStatus();

                    if (fDoc.getFullName() != null
                            && !fDoc.getFullName().trim().isEmpty()) {

                        cachedName = fDoc.getFullName().trim();
                    }

                    System.out.println(
                        "Doctor status for "
                        + doctorEmail
                        + " = " + cachedStatus);
                }

                if (onResult != null) {
                    onResult.run();
                }
            });
        }).start();
    }

    private void showPending() {

        String name =
                cachedName != null
                        ? cachedName
                        : (doctorEmail.contains("@")
                                ? doctorEmail.substring(0, doctorEmail.indexOf("@"))
                                : doctorEmail);

        boolean rejected =
                "Rejected".equalsIgnoreCase(cachedStatus);

    }

    private void recheck() {

        new Thread(() -> {

            DoctorDB doc = null;

            try {
                doc = new DoctorController()
                        .getDoctorByEmail(doctorEmail);
            } catch (Exception e) {
                System.out.println(
                    "⚠ Status recheck failed: "
                    + e.getMessage());
            }

            final DoctorDB fDoc = doc;

            Platform.runLater(() -> {

                String status =
                        fDoc == null ? null : fDoc.getStatus();

                if (fDoc != null
                        && fDoc.getFullName() != null
                        && !fDoc.getFullName().trim().isEmpty()) {

                    cachedName = fDoc.getFullName().trim();
                }

                cachedStatus = status;

                if ("Approved".equalsIgnoreCase(status)) {

                    // admin approved -> straight into the portal
                    showDashboard();

                } else if ("Rejected".equalsIgnoreCase(status)) {

                    showAlert(
                        "Still Rejected",
                        "Your application is still rejected. If you "
                        + "believe this is a mistake, please contact "
                        + "admin@herhealth.com."
                    );

                } else {

                    showAlert(
                        "Still Pending",
                        "Your account is still pending admin "
                        + "verification. Please check back later."
                    );
                }
            });
        }).start();
    }

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void logout() {

        // TODO: return to the shared Login page once the
        // LoginPage integration is finalized
        System.out.println("🔙 Doctor logged out");
    }

    public void showDashboard() {

        Dashboard dashboard = new Dashboard(
                this::showDashboard,
                this::showPatients,
                this::showAppointments,
                this::showConsultations,
                this::showDietPlans,
                this::showAISummary,
                this::showProfile,
                this::showNotifications
        );

        showPage(dashboard.create(), "Dashboard");
    }

    public void showPatients() {

        Patients patients = new Patients(
                this::showDashboard,
                this::showPatients,
                this::showAppointments,
                this::showConsultations,
                this::showDietPlans,
                this::showAISummary,
                this::showProfile,
                this::showNotifications
        );

        showPage(patients.create(), "Patients");
    }

    public void showAppointments() {

        Appointments appointments = new Appointments(
                stage,
                this::showDashboard,
                this::showPatients,
                this::showAppointments,
                this::showConsultations,
                this::showDietPlans,
                this::showAISummary,
                this::showProfile,
                this::showNotifications
        );

        showPage(appointments, "Appointments");
    }

    public void showConsultations() {

        Consultations consultations = new Consultations(
                this::showDashboard,
                this::showPatients,
                this::showAppointments,
                this::showConsultations,
                this::showDietPlans,
                this::showAISummary,
                this::showProfile,
                this::showNotifications
        );

        showPage(consultations.create(), "Consultations");
    }

    public void showDietPlans() {

        DietPlans dietPlans = new DietPlans(
                this::showDashboard,
                this::showPatients,
                this::showAppointments,
                this::showConsultations,
                this::showDietPlans,
                this::showAISummary,
                this::showProfile,
                this::showNotifications
        );

        showPage(dietPlans.create(), "Diet Plans");
    }

    public void showAISummary() {

        AISummary aiSummary = new AISummary(
                this::showDashboard,
                this::showPatients,
                this::showAppointments,
                this::showConsultations,
                this::showDietPlans,
                this::showAISummary,
                this::showProfile,
                this::showNotifications
        );

        showPage(aiSummary.create(), "AI Summary");
    }

    public void showProfile() {

        DoctorProfile profile = new DoctorProfile(
                this::showDashboard,
                this::showPatients,
                this::showAppointments,
                this::showConsultations,
                this::showDietPlans,
                this::showAISummary,
                this::showProfile,
                this::showNotifications
        );

        showPage(profile.create(), "Profile");
    }

    public void showNotifications() {

        Notifications notifications = new Notifications(
                this::showDashboard,
                this::showPatients,
                this::showAppointments,
                this::showConsultations,
                this::showDietPlans,
                this::showAISummary,
                this::showProfile,
                this::showNotifications
        );

        showPage(notifications.create(), "Notifications");
    }
}
