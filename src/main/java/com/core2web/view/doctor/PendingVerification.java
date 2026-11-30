package com.core2web.view.doctor;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.net.URL;

public class PendingVerification {

    private final String doctorName;
    private final String doctorEmail;
    private final boolean rejected;
    private final Runnable onRecheck;
    private final Runnable onLogout;

    public PendingVerification(
            String doctorName,
            String doctorEmail,
            boolean rejected,
            Runnable onRecheck,
            Runnable onLogout
    ) {

        this.doctorName = doctorName;
        this.doctorEmail = doctorEmail;
        this.rejected = rejected;
        this.onRecheck = onRecheck;
        this.onLogout = onLogout;
    }

    public Node create() {

        BorderPane root = new BorderPane();

        URL stylesheet =
                getClass().getResource("/css/doctor.css");

        if (stylesheet == null) {
            throw new IllegalStateException(
                    "Could not find /css/doctor.css");
        }

        root.getStylesheets().add(stylesheet.toExternalForm());
        root.getStyleClass().add("page-background");

        // -----------------------------------------------------
        // CENTERED CARD
        // -----------------------------------------------------

        VBox card = new VBox(18);
        card.setPadding(new Insets(40));
        card.setPrefWidth(560);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("content-card");

        // -----------------------------------------------------
        // -----------------------------------------------------

        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(72, 72);
        iconCircle.setMinSize(72, 72);
        iconCircle.setMaxSize(72, 72);

        iconCircle.getStyleClass().add(
                rejected
                        ? "verification-icon-rejected"
                        : "verification-icon");

        Label iconText =
                new Label(rejected ? "✕" : "!");

        iconText.getStyleClass().add(
                rejected
                        ? "verification-icon-text-rejected"
                        : "verification-icon-text");

        iconCircle.getChildren().add(iconText);

        // -----------------------------------------------------
        // TITLE + SUBTITLE
        // -----------------------------------------------------

        Label title = new Label(
                rejected
                        ? "Registration Rejected"
                        : "Admin Verification Pending");

        title.getStyleClass().add("page-title");
        title.setAlignment(Pos.CENTER);

        Label subtitle = new Label(
                rejected
                        ? "An administrator reviewed your credentials and rejected the application. If you believe this is a mistake, contact the admin team or re-apply with corrected documents."
                        : "Your doctor account has been registered. An administrator must verify your credentials before you can access the HerHealth doctor portal.");

        subtitle.setWrapText(true);
        subtitle.getStyleClass().add("page-subtitle");
        subtitle.setAlignment(Pos.CENTER);

        // -----------------------------------------------------
        // ACCOUNT INFO + STATUS BADGE
        // -----------------------------------------------------

        Label account =
                new Label(doctorName + "  •  " + doctorEmail);

        account.getStyleClass().add("patient-name");
        account.setAlignment(Pos.CENTER);

        Label badge =
                new Label(
                        rejected
                                ? "Rejected by admin"
                                : "Pending admin verification");

        badge.getStyleClass().add(
                rejected ? "rejected-badge" : "pending-badge");

        VBox accountBox =
                new VBox(10, account, badge);

        accountBox.setAlignment(Pos.CENTER);

        // -----------------------------------------------------
        // BUTTONS
        // -----------------------------------------------------

        Button checkButton =
                new Button("Check Status");

        checkButton.getStyleClass().add("secondary-button");

        checkButton.setOnAction(event -> {
            if (onRecheck != null) {
                onRecheck.run();
            }
        });

        Button logoutButton =
                new Button("Logout");

        logoutButton.getStyleClass().add("secondary-button");

        logoutButton.setOnAction(event -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });

        HBox buttons =
                new HBox(12, checkButton, logoutButton);

        buttons.setAlignment(Pos.CENTER);

        card.getChildren().addAll(
                iconCircle,
                title,
                subtitle,
                accountBox,
                buttons
        );

        StackPane center = new StackPane(card);
        center.setPadding(new Insets(40));

        root.setCenter(center);

        return root;
    }
}
