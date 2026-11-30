

//  * Common Overlay Helper Class for all Hospital View pages.
//  * Provides Notifications and Profile overlays.
//  */

//         formBox.setStyle("""

//         notificationsList.getChildren().addAll(

//         okBtn.setStyle("""

//         formBox.setStyle("""

//         detailsCard.setStyle("""

//         detailsCard.getChildren().addAll(

//         logoutBtn.setStyle("""

//         okBtn.setStyle("""

package com.core2web.view.hospital;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import com.core2web.model.user.UserSession;

/**
 * Common Overlay Helper for Hospital pages.
 * - Bell  -> Notifications overlay
 * - Profile (AH) -> Full Hospital Profile SCENE (not overlay)
 */
public class TopBarOverlays {

    private BorderPane mainRoot;
    private Runnable backToDashboardCallback;

    public TopBarOverlays(BorderPane mainRoot) {
        this.mainRoot = mainRoot;
        this.backToDashboardCallback = null;
    }

    public TopBarOverlays(BorderPane mainRoot, Runnable backToDashboardCallback) {
        this.mainRoot = mainRoot;
        this.backToDashboardCallback = backToDashboardCallback;
    }

    private void addOverlay(StackPane overlay) {
        Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().add(overlay);
        } else {
            StackPane wrappedCenter = new StackPane(currentCenter, overlay);
            mainRoot.setCenter(wrappedCenter);
        }
    }

    private void removeOverlay(StackPane overlay) {
        Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().remove(overlay);
        }
    }

    public void showNotificationsOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(430);
        formBox.setMaxHeight(420);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("🔔  Notifications");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        Label subHeading = new Label("You have 3 new notifications");
        subHeading.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        subHeading.setStyle("-fx-text-fill: #613045;");

        VBox notificationsList = new VBox(10);
        notificationsList.getChildren().addAll(
                createNotificationItem("⚠", "Emergency case E-003 admitted", "#fff0f0", "#ff1717"),
                createNotificationItem("🚑", "Ambulance KA-01-9234 en route", "#fff7ea", "#fa6900"),
                createNotificationItem("🩸", "Blood bank: O- stock low", "#fdecee", "#b7135b")
        );

        HBox btnRow = new HBox();
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button okBtn = new Button("Close");
        okBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 35 10 35;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                    -fx-font-size: 13px;
                """);
        okBtn.setOnAction(e -> removeOverlay(overlay));

        btnRow.getChildren().add(okBtn);

        formBox.getChildren().addAll(headerRow, subHeading, notificationsList, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private HBox createNotificationItem(String icon, String text, String bgColor, String iconColor) {
        HBox item = new HBox(12);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(12, 15, 12, 15));
        item.setStyle("-fx-background-color: " + bgColor + "; -fx-background-radius: 12;");

        Label iconLbl = new Label(icon);
        iconLbl.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        iconLbl.setStyle("-fx-text-fill: " + iconColor + ";");

        Label textLbl = new Label(text);
        textLbl.setFont(Font.font("Arial", 13.5));
        textLbl.setStyle("-fx-text-fill: #170b23;");
        textLbl.setWrapText(true);

        item.getChildren().addAll(iconLbl, textLbl);
        return item;
    }

    /**
     * Topbar AH / profile circle click.
     * Opens HospitalProfileView as a full scene (not popup overlay).
     */
    public void showProfileOverlay() {
        openHospitalProfileScene();
    }

    /** Explicit method name if you want to call navigation directly */
       public void openHospitalProfileScene() {
        HospitalProfileView profilePage = new HospitalProfileView();

        Runnable back;
        if (backToDashboardCallback != null) {
            back = backToDashboardCallback;
        } else {
            back = () -> {
                DashboardView dashboard = new DashboardView();
                if (DashboardView.mainStage != null) {
                    DashboardView.mainStage.setScene(dashboard.getHospitalDashboardScene(DashboardView.mainStage));
                }
            };
        }

        if (DashboardView.mainStage != null) {
            DashboardView.mainStage.setScene(
                    profilePage.getHospitalProfileScene(back)
            );
        } else {
            System.err.println("DashboardView.mainStage is null — cannot open Hospital Profile scene");
        }
    }

    public void showProfileQuickOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(430);
        formBox.setMaxHeight(450);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Hospital Profile");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        String email = UserSession.getLoggedInEmail() != null ? UserSession.getLoggedInEmail() : "N/A";

        HBox profileHeader = new HBox(15);
        profileHeader.setAlignment(Pos.CENTER_LEFT);

        StackPane profileCircle = new StackPane();
        Circle profileBg = new Circle(35);
        profileBg.setFill(Color.web("#4A1C24"));
        Label initials = new Label("AH");
        initials.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 22px;");
        profileCircle.getChildren().addAll(profileBg, initials);

        VBox nameBox = new VBox(3);
        Label hospitalName = new Label("Hospital Account");
        hospitalName.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        hospitalName.setStyle("-fx-text-fill: #170b23;");

        Label statusLbl = new Label("● Active");
        statusLbl.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
        statusLbl.setStyle("-fx-text-fill: #00796b;");

        nameBox.getChildren().addAll(hospitalName, statusLbl);
        profileHeader.getChildren().addAll(profileCircle, nameBox);

        VBox detailsCard = new VBox(10);
        detailsCard.setPadding(new Insets(18));
        detailsCard.setStyle("""
                    -fx-background-color: #fdf5f7;
                    -fx-background-radius: 15;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                """);

        detailsCard.getChildren().addAll(
                createProfileDetail("✉", "Email:", email),
                createProfileDetail("👤", "Role:", UserSession.getRole() != null ? UserSession.getRole() : "Hospital")
        );

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button viewFullBtn = new Button("View Full Profile");
        viewFullBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                    -fx-font-size: 13px;
                """);
        viewFullBtn.setOnAction(e -> {
            removeOverlay(overlay);
            openHospitalProfileScene();
        });

        Button closeOnlyBtn = new Button("Close");
        closeOnlyBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #613045;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 20;
                    -fx-background-radius: 20;
                    -fx-padding: 10 25 10 25;
                    -fx-cursor: hand;
                    -fx-font-weight: bold;
                    -fx-font-size: 13px;
                """);
        closeOnlyBtn.setOnAction(e -> removeOverlay(overlay));

        btnRow.getChildren().addAll(closeOnlyBtn, viewFullBtn);

        formBox.getChildren().addAll(headerRow, profileHeader, detailsCard, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }

    private HBox createProfileDetail(String icon, String label, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label iconLbl = new Label(icon);
        iconLbl.setFont(Font.font("Arial", 14));
        iconLbl.setPrefWidth(25);

        Label labelLbl = new Label(label);
        labelLbl.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        labelLbl.setStyle("-fx-text-fill: #855065;");
        labelLbl.setPrefWidth(115);

        Label valueLbl = new Label(value);
        valueLbl.setFont(Font.font("Arial", 13));
        valueLbl.setStyle("-fx-text-fill: #170b23;");

        row.getChildren().addAll(iconLbl, labelLbl, valueLbl);
        return row;
    }
}
