package com.core2web.view.hospital;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.InputStream;

/**
 * Common sidebar for ALL hospital pages.
 * Order is ALWAYS the same — Hospital Profile is LAST (above Logout).
 */
public class HospitalSidebar {

    public enum ActivePage {
        DASHBOARD,
        BED_MANAGEMENT,
        AMBULANCE,
        BLOOD_BANK,
        DOCTOR_DUTY,
        HOSPITAL_NETWORK,
        PATIENT_HISTORY,
        RESOURCES,
        LABORATORY,
        WOMENS_ANALYTICS,
        FAMILY_ALERT,
        HOSPITAL_PROFILE
    }

    /**
     * @param active which page is currently open (highlighted)
     * @param backToDashboardCallback dashboard / home callback
     * @param onLogout runnable when logout clicked (optional overlay from parent)
     */
    public static VBox build(ActivePage active, Runnable backToDashboardCallback, Runnable onLogout) {
        VBox sidebar = new VBox();
        sidebar.setPrefWidth(280);
        sidebar.setMinWidth(280);
        sidebar.setStyle("""
                    -fx-background-color: #3C2A2E;
                    -fx-border-color: #2a1520;
                    -fx-border-width: 0 1 0 0;
                """);

        // Logo
        VBox logoSection = new VBox(8);
        logoSection.setAlignment(Pos.CENTER_LEFT);
        logoSection.setPadding(new Insets(20, 15, 20, 15));
        logoSection.setStyle("-fx-border-color: transparent transparent #5c3040 transparent; -fx-border-width: 0 0 1 0;");

        HBox logoRow = new HBox(12);
        logoRow.setAlignment(Pos.CENTER_LEFT);

        try {
            InputStream logoStream = HospitalSidebar.class.getResourceAsStream("/assets/images/logo.png");
            if (logoStream != null) {
                ImageView logoView = new ImageView(new Image(logoStream));
                logoView.setFitWidth(55);
                logoView.setFitHeight(55);
                logoView.setPreserveRatio(true);
                logoView.setSmooth(true);
                logoRow.getChildren().add(logoView);
            } else {
                addFallbackLogo(logoRow);
            }
        } catch (Exception e) {
            addFallbackLogo(logoRow);
        }

        VBox textBox = new VBox(4);
        Label brandName = new Label("HerHealth");
        brandName.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        brandName.setStyle("-fx-text-fill: #ffffff;");
        Label taglineText = new Label("Women for Wellness");
        taglineText.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        taglineText.setStyle("-fx-text-fill: #d4a5b3;");
        textBox.getChildren().addAll(brandName, taglineText);
        logoRow.getChildren().add(textBox);
        logoSection.getChildren().add(logoRow);

        // Menu — FIXED ORDER (Profile always last before Logout)
        VBox menuBox = new VBox(4);
        menuBox.setPadding(new Insets(12, 10, 12, 10));

        Button dashboardBtn = nav("⌂", "Dashboard", active == ActivePage.DASHBOARD);
        dashboardBtn.setOnAction(e -> {
            if (backToDashboardCallback != null) backToDashboardCallback.run();
        });

        Button bedBtn = nav("▱", "Bed Management", active == ActivePage.BED_MANAGEMENT);
        bedBtn.setOnAction(e -> {
            BedManagementView page = new BedManagementView();
            DashboardView.mainStage.setScene(page.getBedManagementScene(backToDashboardCallback));
        });

        Button ambulanceBtn = nav("♧", "Ambulance", active == ActivePage.AMBULANCE);
        ambulanceBtn.setOnAction(e -> {
            AmbulanceView page = new AmbulanceView();
            DashboardView.mainStage.setScene(page.getAmbulanceScene(backToDashboardCallback));
        });

        Button bloodBtn = nav("♨", "Blood Bank", active == ActivePage.BLOOD_BANK);
        bloodBtn.setOnAction(e -> {
            BloodBankView page = new BloodBankView();
            DashboardView.mainStage.setScene(page.getBloodBankScene(backToDashboardCallback));
        });

        Button doctorBtn = nav("♧", "Doctor Duty", active == ActivePage.DOCTOR_DUTY);
        doctorBtn.setOnAction(e -> {
            DoctorDutyView page = new DoctorDutyView();
            DashboardView.mainStage.setScene(page.getDoctorDutyScene(backToDashboardCallback));
        });

        Button hospitalNetBtn = nav("▥", "Hospital Network", active == ActivePage.HOSPITAL_NETWORK);
        hospitalNetBtn.setOnAction(e -> {
            HospitalListView page = new HospitalListView();
            DashboardView.mainStage.setScene(page.getHospitalListScene(backToDashboardCallback));
        });

        Button historyBtn = nav("▤", "Patient History", active == ActivePage.PATIENT_HISTORY);
        historyBtn.setOnAction(e -> {
            PatientHistoryView page = new PatientHistoryView();
            DashboardView.mainStage.setScene(page.getPatientHistoryScene(backToDashboardCallback));
        });

        Button resourcesBtn = nav("◇", "Resources", active == ActivePage.RESOURCES);
        resourcesBtn.setOnAction(e -> {
            ResourcesView page = new ResourcesView();
            DashboardView.mainStage.setScene(page.getResourcesScene(backToDashboardCallback));
        });

        /*Button labBtn = nav("♙", "Laboratory", active == ActivePage.LABORATORY);
        labBtn.setOnAction(e -> {
            LaboratoryView page = new LaboratoryView();
            DashboardView.mainStage.setScene(page.getLaboratoryScene(backToDashboardCallback));
        });
*/
        Button analyticsBtn = nav("▥", "Women's Analytics", active == ActivePage.WOMENS_ANALYTICS);
        analyticsBtn.setOnAction(e -> {
            WomensAnalyticsView page = new WomensAnalyticsView();
            DashboardView.mainStage.setScene(page.getWomensAnalyticsScene(backToDashboardCallback));
        });

        Button familyBtn = nav("♧", "Family Alert", active == ActivePage.FAMILY_ALERT);
        familyBtn.setOnAction(e -> {
            FamilyAlertView page = new FamilyAlertView();
            DashboardView.mainStage.setScene(page.getFamilyAlertScene(backToDashboardCallback));
        });

        // ✅ ALWAYS LAST (above Logout)
        Button profileBtn = nav("🏥", "Hospital Profile", active == ActivePage.HOSPITAL_PROFILE);
        profileBtn.setOnAction(e -> {
            HospitalProfileView page = new HospitalProfileView();
            DashboardView.mainStage.setScene(page.getHospitalProfileScene(backToDashboardCallback));
        });

        menuBox.getChildren().addAll(
                dashboardBtn,
                bedBtn,
                ambulanceBtn,
                bloodBtn,
                doctorBtn,
                hospitalNetBtn,
                historyBtn,
                resourcesBtn,
                /*labBtn,*/
                analyticsBtn,
                familyBtn,
                profileBtn   // last
        );

        ScrollPane sidebarScroll = new ScrollPane(menuBox);
        sidebarScroll.setFitToWidth(true);
        sidebarScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button signOutBtn = nav("↪", "Logout", false);
        signOutBtn.setOnAction(e -> {
            if (onLogout != null) onLogout.run();
        });

        VBox signOutBox = new VBox(signOutBtn);
        signOutBox.setPadding(new Insets(10, 10, 15, 10));
        signOutBox.setStyle("-fx-border-color: #5c3040 transparent transparent transparent; -fx-border-width: 1 0 0 0;");

        sidebar.getChildren().addAll(logoSection, sidebarScroll, spacer, signOutBox);
        VBox.setVgrow(sidebarScroll, Priority.ALWAYS);
        return sidebar;
    }

    private static void addFallbackLogo(HBox row) {
        Label fallbackIcon = new Label("♡");
        fallbackIcon.setAlignment(Pos.CENTER);
        fallbackIcon.setPrefSize(55, 55);
        fallbackIcon.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        fallbackIcon.setStyle("-fx-background-color: #f8dbe3; -fx-text-fill: #7a1a2f; -fx-background-radius: 50%;");
        row.getChildren().add(fallbackIcon);
    }

    private static Button nav(String icon, String text, boolean active) {
        Button button = new Button(icon + "   " + text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(40);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
        button.setPadding(new Insets(0, 15, 0, 15));

        if (active) {
            button.setStyle("-fx-background-color: #d5a6bb; -fx-text-fill: #ffffff; -fx-background-radius: 20; -fx-cursor: hand; -fx-font-weight: bold;");
        } else {
            button.setStyle("-fx-background-color: transparent; -fx-text-fill: #e8d4dc; -fx-background-radius: 20; -fx-cursor: hand;");
            button.setOnMouseEntered(e -> button.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: #ffffff; -fx-background-radius: 20; -fx-cursor: hand;"));
            button.setOnMouseExited(e -> button.setStyle(
                    "-fx-background-color: transparent; -fx-text-fill: #e8d4dc; -fx-background-radius: 20; -fx-cursor: hand;"));
        }
        return button;
    }
}
