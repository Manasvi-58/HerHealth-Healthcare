
package com.core2web.view;
import com.core2web.view.patient.LoginPage;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SplachScreen extends Application {

    public static Stage primaryStage;

    private static final String DARK = "#681F35";
    private static final String TEXT = "#65484F";
    private static final String WHITE = "#FFFFFF";
    private static final String LIGHT_PINK = "#FBE5E8";
    private static final String BORDER = "#F1D7DC";

    public Scene splashScreenScene() {
        ScrollPane page = createPage();
        return new Scene(page, 1600, 900);
    }

    public ScrollPane createPage() {

        BorderPane root = new BorderPane();

        root.setPrefHeight(850);
        root.setMinHeight(850);

        root.setStyle(
                "-fx-background-color: linear-gradient(" +
                        "to bottom right, #FFFDFC, #EDBFB6);"
        );

        BorderPane navContainer = new BorderPane();

        navContainer.setPadding(
                new Insets(8, 60, 8, 60)
        );

        navContainer.setPrefHeight(65);
        navContainer.setMinHeight(65);

        navContainer.setStyle(
                "-fx-background-color: rgba(255,253,252,0.88);" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-width: 0 0 1 0;"
        );

        ImageView logoImage = new ImageView();

        try {

            if (getClass().getResource(
                    "/assects/Icon/inshot.png"
            ) != null) {

                Image logo = new Image(
                        getClass()
                                .getResource(
                                        "/assects/Icon/inshot.png"
                                )
                                .toExternalForm()
                );

                logoImage.setImage(logo);

            } else {

                System.out.println("Logo not found");

            }

        } catch (Exception e) {

            System.out.println(
                    "Logo error: " + e.getMessage()
            );

        }

        logoImage.setFitWidth(250);
        logoImage.setFitHeight(150);
        logoImage.setPreserveRatio(true);

        HBox logoBox = new HBox(logoImage);
        logoBox.setAlignment(Pos.CENTER_LEFT);

        navContainer.setLeft(logoBox);

        root.setTop(navContainer);

        HBox mainContent = new HBox();

        mainContent.setAlignment(Pos.CENTER);
        mainContent.setSpacing(65);

        mainContent.setPadding(
                new Insets(35, 80, 40, 80)
        );

        VBox leftContent = new VBox();

        leftContent.setAlignment(Pos.TOP_LEFT);
        leftContent.setSpacing(18);
        leftContent.setPrefWidth(510);

        Label badge = new Label(
                "✧  Built for women's hormonal & blood health"
        );

        badge.setPadding(
                new Insets(7, 14, 7, 14)
        );

        badge.setStyle(
                "-fx-background-color: " + LIGHT_PINK + ";" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 20;" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 12px;"
        );

        Label heading = new Label(
                "Your whole health\n" +
                        "story, finally in one\n" +
                        "place."
        );

        heading.setWrapText(true);

        heading.setStyle(
                "-fx-text-fill: " + DARK + ";" +
                        "-fx-font-size: 52px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Georgia';" +
                        "-fx-line-spacing: 3px;"
        );

        Label description = new Label(
                "HerHealth brings symptoms, lab values, cycles, mood, reports\n" +
                        "and specialists together — so PMOS, PCOD, thyroid and\n" +
                        "anemia stop feeling like separate battles."
        );

        description.setWrapText(true);

        description.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 16px;" +
                        "-fx-line-spacing: 5px;"
        );

        Button getStarted = createPrimaryButton("Get started");

        getStarted.setOnAction(e -> {

            System.out.println(
                    "Get Started → Login Page"
            );

            openLoginPage();

        });

        HBox buttons = new HBox(
                12,
                getStarted
        );

        buttons.setAlignment(Pos.CENTER_LEFT);

        HBox stats = new HBox(14);

        VBox stat1 = createStatCard(
                "4",
                "conditions covered"
        );

        VBox stat2 = createStatCard(
                "18+",
                "tracking modules"
        );

        VBox stat3 = createStatCard(
                "24/7",
                "emergency support"
        );

        stats.getChildren().addAll(
                stat1,
                stat2,
                stat3
        );

        leftContent.getChildren().addAll(
                badge,
                heading,
                description,
                buttons,
                stats
        );

        StackPane imageContainer = new StackPane();

        imageContainer.setPrefSize(480, 600);
        imageContainer.setMaxSize(480, 600);

        StackPane imageCard = new StackPane();

        imageCard.setPrefSize(480, 600);
        imageCard.setMaxSize(480, 600);

        imageCard.setStyle(
                "-fx-background-color: " + WHITE + ";" +
                        "-fx-background-radius: 45;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 45;" +
                        "-fx-border-width: 1;" +
                        "-fx-effect: dropshadow(" +
                        "gaussian, rgba(90,40,50,0.18)," +
                        "25, 0.20, 0, 10);"
        );

        Rectangle clip = new Rectangle(
                480,
                600
        );

        clip.setArcWidth(45);
        clip.setArcHeight(45);

        ImageView imageView = new ImageView();

        try {

            if (getClass().getResource(
                    "/assects/Images/image.png"
            ) != null) {

                Image image = new Image(
                        getClass()
                                .getResource(
                                        "/assects/Images/image.png"
                                )
                                .toExternalForm()
                );

                imageView.setImage(image);

            } else {

                System.out.println(
                        "Image not found"
                );

            }

        } catch (Exception ex) {

            System.out.println(
                    "Image error: " + ex.getMessage()
            );

        }

        imageView.setFitWidth(480);
        imageView.setFitHeight(600);
        imageView.setPreserveRatio(false);
        imageView.setClip(clip);

        imageCard.getChildren().add(imageView);

        imageContainer.getChildren().add(
                imageCard
        );

        imageContainer.setOnMouseEntered(e -> {

            ScaleTransition sc =
                    new ScaleTransition(
                            Duration.millis(350),
                            imageContainer
                    );

            sc.setToX(1.025);
            sc.setToY(1.025);

            sc.play();

        });

        imageContainer.setOnMouseExited(e -> {

            ScaleTransition sc =
                    new ScaleTransition(
                            Duration.millis(350),
                            imageContainer
                    );

            sc.setToX(1);
            sc.setToY(1);

            sc.play();

        });

        mainContent.getChildren().addAll(
                leftContent,
                imageContainer
        );

        root.setCenter(mainContent);

        animateFade(
                leftContent,
                700
        );

        animateSlide(
                leftContent,
                -60,
                700
        );

        animateFade(
                imageContainer,
                900
        );

        animateSlide(
                imageContainer,
                80,
                900
        );

        animateLogo(logoBox);

        ConditionPage conditionPage =
                new ConditionPage();

        Node conditionNode =
                conditionPage.getPage();

        CareFeaturesPage careFeaturesPage =
                new CareFeaturesPage();

        Node careNode =
                careFeaturesPage.getPage();

        VBox allPages = new VBox();

        allPages.setAlignment(
                Pos.TOP_CENTER
        );

        allPages.setFillWidth(true);
        allPages.setSpacing(0);

        allPages.getChildren().addAll(
                root,
                conditionNode,
                careNode
        );

        ScrollPane scrollPane =
                new ScrollPane();

        scrollPane.setContent(
                allPages
        );

        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setPannable(true);

        scrollPane.setStyle(
                "-fx-background-color: #FCF1EF;"
        );

        return scrollPane;
    }

    private Button createPrimaryButton(
            String text
    ) {

        Button button =
                new Button(text);

        button.setPadding(
                new Insets(
                        12,
                        23,
                        12,
                        23
                )
        );

        button.setStyle(
                "-fx-background-color: " + DARK + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e -> {

            ScaleTransition sc =
                    new ScaleTransition(
                            Duration.millis(150),
                            button
                    );

            sc.setToX(1.05);
            sc.setToY(1.05);

            sc.play();

        });

        button.setOnMouseExited(e -> {

            ScaleTransition sc =
                    new ScaleTransition(
                            Duration.millis(150),
                            button
                    );

            sc.setToX(1);
            sc.setToY(1);

            sc.play();

        });

        return button;
    }

    private VBox createStatCard(
            String number,
            String text
    ) {

        Label numberLabel =
                new Label(number);

        numberLabel.setStyle(
                "-fx-text-fill: " + DARK + ";" +
                        "-fx-font-family: 'Georgia';" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;"
        );

        Label textLabel =
                new Label(text);

        textLabel.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 11px;"
        );

        VBox card =
                new VBox(
                        5,
                        numberLabel,
                        textLabel
                );

        card.setAlignment(
                Pos.CENTER
        );

        card.setPrefSize(
                125,
                78
        );

        card.setStyle(
                "-fx-background-color: rgba(255,253,252,0.82);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: " + BORDER + ";" +
                        "-fx-border-radius: 20;"
        );

        return card;
    }

    private void animateLogo(
            Node logo
    ) {

        logo.setOpacity(0);
        logo.setTranslateX(-30);

        FadeTransition fade =
                new FadeTransition(
                        Duration.millis(700),
                        logo
                );

        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide =
                new TranslateTransition(
                        Duration.millis(700),
                        logo
                );

        slide.setFromX(-30);
        slide.setToX(0);

        new ParallelTransition(
                fade,
                slide
        ).play();
    }

    private void animateFade(
            Node node,
            int duration
    ) {

        node.setOpacity(0);

        FadeTransition fade =
                new FadeTransition(
                        Duration.millis(duration),
                        node
                );

        fade.setFromValue(0);
        fade.setToValue(1);

        fade.play();
    }

    private void animateSlide(
            Node node,
            double distance,
            int duration
    ) {

        node.setTranslateX(distance);

        TranslateTransition tr =
                new TranslateTransition(
                        Duration.millis(duration),
                        node
                );

        tr.setFromX(distance);
        tr.setToX(0);

        tr.play();
    }

    @Override
    public void start(
            Stage stage
    ) {

        primaryStage = stage;

        Scene scene =
                splashScreenScene();

        stage.setTitle(
                "HerHealth"
        );

        stage.setWidth(1600);
        stage.setHeight(900);

        stage.setScene(scene);

        stage.show();

        System.out.println(
                "✅ App Started!"
        );
    }

    public static void openLoginPage() {

        if (primaryStage == null) {
            return;
        }

        System.out.println(
                "✅ Navigating to Login Page..."
        );

        Runnable backToSplash = () -> {

            System.out.println(
                    "🔙 Login → Splash"
            );

            SplachScreen splash =
                    new SplachScreen();

            try {

                splash.start(
                        primaryStage
                );

            } catch (Exception ex) {

                ex.printStackTrace();

            }
        };

        Runnable goToPatientDashboard = () -> {

            System.out.println(
                    "✅ Patient Login → Dashboard"
            );

            com.core2web.view.patient.PatientDashboard
                    dashboard =
                    new com.core2web.view.patient.PatientDashboard();

            // Logout from patient dashboard
            Runnable logoutCallback = () -> {

                System.out.println(
                        "🔙 Patient Logout → Login"
                );

                openLoginPage();

            };

            Scene dashScene =
                    dashboard.createDashboardScene(
                            logoutCallback
                    );

            primaryStage.setScene(
                    dashScene
            );

            primaryStage.setTitle(
                    "HerHealth - Dashboard"
            );
        };

        Runnable goToDoctor = () -> {

            String email =
                    com.core2web.model.user.UserSession.getLoggedInEmail() != null
                            ? com.core2web.model.user.UserSession.getLoggedInEmail().trim()
                            : "m@email.com";

            System.out.println(
                    "🔐 Doctor gate: checking Firestore for "
                            + email
            );

            /*
             * Firestore should not be accessed directly
             * on the JavaFX Application Thread.
             *
             * Therefore we use a background thread.
             */

            new Thread(() -> {

                com.core2web.model.doctor.DoctorDB doctor =
                        null;

                try {

                    doctor =
                            new com.core2web.controller.doctor.DoctorController()
                                    .getDoctorByEmail(email);

                } catch (Exception ex) {

                    System.out.println(
                            "⚠ Firestore gate error: "
                                    + ex.getMessage()
                    );

                    ex.printStackTrace();

                }

                final com.core2web.model.doctor.DoctorDB result =
                        doctor;

                // Return to JavaFX Application Thread
                Platform.runLater(() -> {

                    if (result == null) {

                        Alert alert =
                                new Alert(
                                        Alert.AlertType.WARNING
                                );

                        alert.setTitle(
                                "Profile Not Found"
                        );

                        alert.setHeaderText(
                                null
                        );

                        alert.setContentText(
                                "No doctor profile found for "
                                        + email
                                        + ".\n\n"
                                        + "Please register as a doctor first "
                                        + "(Login > Register > Doctor)."
                        );

                        alert.showAndWait();

                        // Return to login page
                        openLoginPage();

                        return;
                    }

                    String status =
                            result.getStatus();

                    System.out.println(
                            "Doctor status for "
                                    + email
                                    + " = "
                                    + status
                    );

                    String name =
                            (
                                    result.getFullName() != null
                                            &&
                                            !result.getFullName()
                                                    .trim()
                                                    .isEmpty()
                            )
                                    ? result.getFullName()
                                    .trim()
                                    :
                                    (
                                            email.contains("@")
                                                    ?
                                                    email.substring(
                                                            0,
                                                            email.indexOf("@")
                                                    )
                                                    :
                                                    email
                                    );

                    System.out.println(
                            "Doctor name = "
                                    + name
                    );

                    com.core2web.view.doctor.DoctorNavigation
                            navigation =
                            new com.core2web.view.doctor.DoctorNavigation(
                                    primaryStage,
                                    email
                            );

                    navigation.start();

                });

            }).start();
        };
        

        Runnable goToHospital = () -> {

            System.out.println(
                    "✅ Directing to Hospital Dashboard..."
            );

            com.core2web.view.hospital.DashboardView
                    hospitalDashboard =
                    new com.core2web.view.hospital.DashboardView();

            Scene hospScene =
                    hospitalDashboard
                            .getHospitalDashboardScene(
                                    primaryStage
                            );

            primaryStage.setScene(
                    hospScene
            );

            primaryStage.setTitle(
                    "HerHealth - Hospital Dashboard"
            );
        };

        Runnable goToAdmin = () -> {

            System.out.println(
                    "✅ Directing to Admin Dashboard..."
            );

            com.core2web.view.admin.AdminDashboardView
                    adminDash =
                    new com.core2web.view.admin.AdminDashboardView();

            try {

                adminDash.start(
                        primaryStage
                );

            } catch (Exception e) {

                e.printStackTrace();

            }
        };

        Runnable goToDoctorRegister = () -> {

            System.out.println(
                    "🚀 Navigating to Doctor Registration..."
            );

            DoctorRegistrationPage
                    docRegPage =
                    new DoctorRegistrationPage();

            Runnable backToLogin =
                    () -> openLoginPage();

            Runnable onRegistrationSuccess =
                    () -> {

                        System.out.println(
                                "✅ Doctor Registered → Login"
                        );

                        openLoginPage();

                    };

            Scene docRegScene =
                    docRegPage.getScene(
                            backToLogin,
                            onRegistrationSuccess
                    );

            primaryStage.setScene(
                    docRegScene
            );

            primaryStage.setTitle(
                    "HerHealth - Doctor Registration"
            );
        };

        Runnable goToHospitalRegister = () -> {

            System.out.println(
                    "🚀 Navigating to Hospital Registration..."
            );

            HospitalRegisterPage
                    hospRegPage =
                    new HospitalRegisterPage();

            Runnable backToLogin =
                    () -> openLoginPage();

            Runnable onRegistrationSuccess =
                    () -> {

                        System.out.println(
                                "✅ Hospital Registered → Login"
                        );

                        openLoginPage();

                    };

            Scene hospRegScene =
                    hospRegPage.getScene(
                            backToLogin,
                            onRegistrationSuccess
                    );

            primaryStage.setScene(
                    hospRegScene
            );

            primaryStage.setTitle(
                    "HerHealth - Hospital Registration"
            );
        };

        LoginPage loginPage =
                new LoginPage();

        Scene loginScene =
                loginPage.loginScene(
                        backToSplash,
                        goToPatientDashboard,
                        goToDoctor,
                        goToHospital,
                        goToAdmin,
                        goToDoctorRegister,
                        goToHospitalRegister
                );

        primaryStage.setScene(
                loginScene
        );

        primaryStage.setTitle(
                "HerHealth - Login"
        );
    }
}
