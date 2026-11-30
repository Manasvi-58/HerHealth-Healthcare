package com.core2web.view;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

public class CareFeaturesPage {

    private static final String BACKGROUND_START = "#F4D1D8";
    private static final String BACKGROUND_END = "#E8B6C1";

    private static final String CARD = "#FFF5F6";
    private static final String MAROON = "#681F35";
    private static final String TEXT = "#65484F";
    private static final String PINK = "#B84F6B";
    private static final String LIGHT_PINK = "#EFC6CF";
    private static final String BORDER = "#D7AAB5";

    public VBox getPage() {
        return getContent();
    }

    public VBox getContent() {

        StackPane background = new StackPane();

        background.setPrefWidth(1600);
        background.setPrefHeight(850);

        background.setStyle(
                "-fx-background-color: linear-gradient(" +
                "to bottom right, " +
                BACKGROUND_START + ", " +
                BACKGROUND_END + ");"
        );

        VBox content = new VBox();

        content.setAlignment(Pos.TOP_CENTER);

        content.setPadding(
                new Insets(70, 60, 80, 60)
        );

        Label heading = new Label(
                "Everything your care needs, connected"
        );

        heading.setAlignment(Pos.CENTER);

        heading.setStyle(
                "-fx-text-fill: " + MAROON + ";" +
                "-fx-font-family: 'Georgia';" +
                "-fx-font-size: 36px;" +
                "-fx-font-weight: bold;"
        );

        GridPane grid = new GridPane();

        grid.setAlignment(Pos.CENTER);

        grid.setHgap(20);
        grid.setVgap(20);

        VBox symptom = createFeatureCard(
                "⌁",
                "Symptom & risk\nanalysis",
                "Combine symptoms, BMI, WHR,\n" +
                "cycle and lifestyle into a Low /\n" +
                "Moderate / High preliminary read\n" +
                "with suggested next steps."
        );

        VBox report = createFeatureCard(
                "♧",
                "Report analyzer",
                "Upload blood, thyroid and\n" +
                "ultrasound reports. Abnormal\n" +
                "values are highlighted and\n" +
                "medical terms explained in plain\n" +
                "language."
        );

        VBox cycle = createFeatureCard(
                "▣",
                "Cycle & mood tracking",
                "Period prediction, irregularity\n" +
                "flags, cycle-linked mood and\n" +
                "weekly emotional trends."
        );

        VBox food = createFeatureCard(
                "♨",
                "Food scanner & diet",
                "Scan a meal photo for calories,\n" +
                "protein, carbs, sugar and iron,\n" +
                "plus condition-specific food\n" +
                "guidance."
        );

        VBox doctors = createFeatureCard(
                "♧",
                "Doctors & consultations",
                "Filter allopathic or homeopathic\n" +
                "specialists, book slots and\n" +
                "consult securely with your\n" +
                "reports shared."
        );

        VBox emergency = createFeatureCard(
                "✚",
                "Emergency & family\nalerts",
                "One tap shares only the\n" +
                "information you authorized with\n" +
                "hospitals and the people you\n" +
                "trust."
        );

        VBox community = createFeatureCard(
                "♧",
                "Community",
                "Support groups and success\n" +
                "stories for PCOS, PCOD, thyroid\n" +
                "and anemia — post anonymously\n" +
                "if you prefer."
        );

        VBox daily = createFeatureCard(
                "✦",
                "Daily plan & streaks",
                "Medicine, water, movement, diet\n" +
                "and sleep in one checklist with\n" +
                "weekly progress and badges."
        );

        grid.add(symptom, 0, 0);
        grid.add(report, 1, 0);
        grid.add(cycle, 2, 0);
        grid.add(food, 3, 0);

        grid.add(doctors, 0, 1);
        grid.add(emergency, 1, 1);
        grid.add(community, 2, 1);
        grid.add(daily, 3, 1);

        VBox.setMargin(
                grid,
                new Insets(34, 0, 0, 0)
        );

        content.getChildren().addAll(
                heading,
                grid
        );

        Circle c1 = createBackgroundCircle(
                150,
                "#C9788E"
        );

        Circle c2 = createBackgroundCircle(
                100,
                "#D98EA0"
        );

        Circle c3 = createBackgroundCircle(
                70,
                "#E4A9B6"
        );

        StackPane.setAlignment(
                c1,
                Pos.TOP_LEFT
        );

        StackPane.setMargin(
                c1,
                new Insets(100, 0, 0, 40)
        );

        StackPane.setAlignment(
                c2,
                Pos.TOP_RIGHT
        );

        StackPane.setMargin(
                c2,
                new Insets(180, 60, 0, 0)
        );

        StackPane.setAlignment(
                c3,
                Pos.BOTTOM_LEFT
        );

        StackPane.setMargin(
                c3,
                new Insets(0, 0, 70, 160)
        );

        background.getChildren().addAll(
                c1,
                c2,
                c3,
                content
        );

        animateIn(heading, 100);

        animateIn(symptom, 200);
        animateIn(report, 300);
        animateIn(cycle, 400);
        animateIn(food, 500);

        animateIn(doctors, 600);
        animateIn(emergency, 700);
        animateIn(community, 800);
        animateIn(daily, 900);

        floatingAnimation(
                c1,
                18,
                3.5
        );

        floatingAnimation(
                c2,
                -15,
                4
        );

        floatingAnimation(
                c3,
                12,
                3
        );

        VBox section = new VBox();

        section.setAlignment(
                Pos.TOP_CENTER
        );

        section.setFillWidth(true);

        section.getChildren().add(
                background
        );

        return section;
    }

    private VBox createFeatureCard(
            String iconText,
            String title,
            String description
    ) {

        VBox card = new VBox();

        card.setPrefSize(
                250,
                238
        );

        card.setMinSize(
                250,
                238
        );

        card.setMaxSize(
                250,
                238
        );

        card.setPadding(
                new Insets(22)
        );

        card.setSpacing(12);

        card.setCursor(
                Cursor.HAND
        );

        Label iconLabel = new Label(
                iconText
        );

        iconLabel.setStyle(
                "-fx-text-fill: " + MAROON + ";" +
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;"
        );

        StackPane iconCircle = new StackPane(
                iconLabel
        );

        iconCircle.setPrefSize(
                44,
                44
        );

        iconCircle.setMaxSize(
                44,
                44
        );

        iconCircle.setStyle(
                "-fx-background-color: " +
                LIGHT_PINK + ";" +
                "-fx-background-radius: 50;"
        );

        Label titleLabel = new Label(
                title
        );

        titleLabel.setWrapText(true);

        titleLabel.setStyle(
                "-fx-text-fill: " + MAROON + ";" +
                "-fx-font-family: 'Georgia';" +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;"
        );

        Label descriptionLabel = new Label(
                description
        );

        descriptionLabel.setWrapText(true);

        descriptionLabel.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                "-fx-font-size: 13px;" +
                "-fx-line-spacing: 3px;"
        );

        VBox.setVgrow(
                descriptionLabel,
                Priority.ALWAYS
        );

        Label arrow = new Label(
                "→"
        );

        arrow.setStyle(
                "-fx-text-fill: " + PINK + ";" +
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;"
        );

        StackPane arrowCircle = new StackPane(
                arrow
        );

        arrowCircle.setPrefSize(
                38,
                38
        );

        arrowCircle.setMaxSize(
                38,
                38
        );

        arrowCircle.setStyle(
                "-fx-background-color: #E9B8C3;" +
                "-fx-background-radius: 50;"
        );

        HBox bottom = new HBox(
                arrowCircle
        );

        bottom.setAlignment(
                Pos.CENTER_RIGHT
        );

        card.getChildren().addAll(
                iconCircle,
                titleLabel,
                descriptionLabel,
                bottom
        );

        setNormalStyle(card);

        card.setOnMouseEntered(e -> {

            ScaleTransition scale =
                    new ScaleTransition(
                            Duration.millis(260),
                            card
                    );

            scale.setToX(1.045);
            scale.setToY(1.045);

            scale.setInterpolator(
                    Interpolator.EASE_BOTH
            );

            scale.play();

            TranslateTransition move =
                    new TranslateTransition(
                            Duration.millis(260),
                            card
                    );

            move.setToY(-8);

            move.setInterpolator(
                    Interpolator.EASE_BOTH
            );

            move.play();

            ScaleTransition iconScale =
                    new ScaleTransition(
                            Duration.millis(260),
                            iconCircle
                    );

            iconScale.setToX(1.15);
            iconScale.setToY(1.15);

            iconScale.play();

            RotateTransition rotate =
                    new RotateTransition(
                            Duration.millis(350),
                            iconCircle
                    );

            rotate.setByAngle(8);

            rotate.play();

            TranslateTransition arrowMove =
                    new TranslateTransition(
                            Duration.millis(220),
                            arrow
                    );

            arrowMove.setToX(6);

            arrowMove.play();

            // Dark pink hover

            card.setStyle(
                    "-fx-background-color: #FFECEF;" +
                    "-fx-background-radius: 22;" +
                    "-fx-border-color: #B84F6B;" +
                    "-fx-border-width: 1.5;" +
                    "-fx-border-radius: 22;" +
                    "-fx-effect: dropshadow(" +
                    "gaussian, rgba(104,31,53,0.28)," +
                    "25,0.22,0,10);"
            );
        });

        card.setOnMouseExited(e -> {

            ScaleTransition scale =
                    new ScaleTransition(
                            Duration.millis(260),
                            card
                    );

            scale.setToX(1);
            scale.setToY(1);

            scale.play();

            TranslateTransition move =
                    new TranslateTransition(
                            Duration.millis(260),
                            card
                    );

            move.setToY(0);

            move.play();

            ScaleTransition iconScale =
                    new ScaleTransition(
                            Duration.millis(260),
                            iconCircle
                    );

            iconScale.setToX(1);
            iconScale.setToY(1);

            iconScale.play();

            RotateTransition rotate =
                    new RotateTransition(
                            Duration.millis(300),
                            iconCircle
                    );

            rotate.setToAngle(0);

            rotate.play();

            TranslateTransition arrowMove =
                    new TranslateTransition(
                            Duration.millis(220),
                            arrow
                    );

            arrowMove.setToX(0);

            arrowMove.play();

            setNormalStyle(card);
        });

        return card;
    }

    private void setNormalStyle(
            VBox card
    ) {

        card.setStyle(
                "-fx-background-color: " + CARD + ";" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 22;" +
                "-fx-effect: dropshadow(" +
                "gaussian, rgba(104,31,53,0.16)," +
                "16,0.12,0,6);"
        );
    }

    private Circle createBackgroundCircle(
            double size,
            String color
    ) {

        Circle circle = new Circle(
                size
        );

        circle.setFill(
                Color.web(color)
        );

        circle.setOpacity(
                0.30
        );

        return circle;
    }

    private void floatingAnimation(
            Circle circle,
            double distance,
            double seconds
    ) {

        TranslateTransition animation =
                new TranslateTransition(
                        Duration.seconds(seconds),
                        circle
                );

        animation.setFromY(0);

        animation.setToY(
                distance
        );

        animation.setAutoReverse(true);

        animation.setCycleCount(
                Animation.INDEFINITE
        );

        animation.setInterpolator(
                Interpolator.EASE_BOTH
        );

        animation.play();
    }

    private void animateIn(
            javafx.scene.Node node,
            int delay
    ) {

        node.setOpacity(0);

        node.setTranslateY(30);

        node.setScaleX(0.96);

        node.setScaleY(0.96);

        // Fade

        FadeTransition fade =
                new FadeTransition(
                        Duration.millis(650),
                        node
                );

        fade.setFromValue(0);

        fade.setToValue(1);

        // Slide

        TranslateTransition slide =
                new TranslateTransition(
                        Duration.millis(650),
                        node
                );

        slide.setFromY(30);

        slide.setToY(0);

        // Scale

        ScaleTransition scale =
                new ScaleTransition(
                        Duration.millis(650),
                        node
                );

        scale.setFromX(0.96);

        scale.setFromY(0.96);

        scale.setToX(1);

        scale.setToY(1);

        // Combine

        ParallelTransition animation =
                new ParallelTransition(
                        fade,
                        slide,
                        scale
                );

        animation.setDelay(
                Duration.millis(delay)
        );

        animation.setInterpolator(
                Interpolator.EASE_OUT
        );

        animation.play();
    }
}

