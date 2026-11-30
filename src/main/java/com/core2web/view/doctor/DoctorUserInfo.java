package com.core2web.view.doctor;

import com.core2web.controller.doctor.DoctorController;
import com.core2web.model.doctor.DoctorDB;
import com.core2web.view.patient.LoginPage;
import javafx.application.Platform;
import javafx.scene.control.Label;

/**
 * Small helper that binds the sidebar's
 *   initials / doctor name / email
 * labels to the REAL logged-in doctor from Firestore.
 *
 * Usage in every doctor page sidebar:
 *
 *     DoctorUserInfo.bind(initialsLabel, nameLabel, emailLabel);
 *     DoctorUserInfo.refresh();
 *
 * The Firestore read happens on a background thread
 * (never blocks the UI); when it arrives the labels
 * update automatically. The doctor is cached per email,
 * so switching pages does not re-fetch every time.
 */
public class DoctorUserInfo {

    private static Label initialsLabel;
    private static Label nameLabel;
    private static Label emailLabel;

    private static DoctorDB doctor;
    private static String fetchedForEmail;

    /**
     * Bind the three sidebar labels. Call this inside
     * createSidebar() before refresh().
     */
    public static void bind(
            Label initials,
            Label name,
            Label email
    ) {

        initialsLabel = initials;
        nameLabel = name;
        emailLabel = email;
    }

    /**
     * Fetch (or reuse the cached) logged-in doctor and
     * fill the bound labels.
     */
    public static void refresh() {

        String loggedIn = com.core2web.controller.user.UserController. getLoggedInEmail();

        if (loggedIn == null || loggedIn.trim().isEmpty()) {
            return;
        }

        final String email = loggedIn.trim();

        // already fetched for this doctor -> just apply
        if (doctor != null && email.equals(fetchedForEmail)) {
            apply();
            return;
        }

        new Thread(() -> {

            DoctorDB result = null;

            try {
                result = new DoctorController()
                        .getDoctorByEmail(email);
            } catch (Exception ex) {
                System.out.println(
                    "DoctorUserInfo load error: "
                    + ex.getMessage()
                );
            }

            final DoctorDB fDoctor = result;
            final String fEmail = email;

            Platform.runLater(() -> {

                doctor = fDoctor;
                fetchedForEmail = fEmail;

                apply();
            });
        }).start();
    }

    // ---------------------------------------------------------
    // FILL LABELS
    // ---------------------------------------------------------

    private static void apply() {

        if (nameLabel == null) {
            return;
        }

        if (doctor != null) {

            if (doctor.getFullName() != null
                    && !doctor.getFullName().trim().isEmpty()) {

                nameLabel.setText(doctor.getFullName());

                if (initialsLabel != null) {
                    initialsLabel.setText(
                            getInitials(doctor.getFullName())
                    );
                }
            }

            if (emailLabel != null
                    && doctor.getEmail() != null) {

                emailLabel.setText(doctor.getEmail());
            }

        } else {

            nameLabel.setText("Doctor");

            if (emailLabel != null && fetchedForEmail != null) {
                emailLabel.setText(fetchedForEmail);
            }
        }
    }

    // ---------------------------------------------------------
    // "Sneha Kulkarni" -> "SK"
    // ---------------------------------------------------------

    private static String getInitials(String name) {

        if (name == null || name.trim().isEmpty()) {
            return "DR";
        }

        String[] parts = name.trim().split("\\s+");

        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0)
                    + parts[1].charAt(0)).toUpperCase();
        }

        return ("" + parts[0].charAt(0)).toUpperCase();
    }
}
