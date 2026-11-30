package com.core2web.view;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class ConditionPage {

    private static final String BG = "#FFF9F7";
    private static final String CARD = "#FFFDFC";
    private static final String MAROON = "#681F35";
    private static final String TEXT = "#65484F";
    private static final String PINK = "#D95D7C";
    private static final String LIGHT_PINK = "#FBE5E8";
    private static final String BORDER = "#F1D7DC";

    public Node getPage() {

        BorderPane root = new BorderPane();
        root.setStyle(
        "-fx-background-color: linear-gradient(" +
        "to bottom right, #FFFDFC, #edbfb6);"
);

       // root.setStyle(
         //       "-fx-background-color: linear-gradient(" +
        

        VBox mainContent = new VBox();

        mainContent.setAlignment(
                Pos.TOP_CENTER
        );

        mainContent.setPadding(
                new Insets(30, 60, 30, 60)
        );

        Label heading = new Label(
                "Care shaped around your condition"
        );

        heading.setAlignment(
                Pos.CENTER
        );

        heading.setStyle(
                "-fx-text-fill: " + MAROON + ";" +
                "-fx-font-family: 'Georgia';" +
                "-fx-font-size: 40px;" +
                "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Choose what you're managing and the app reshapes itself — modules,\n" +
                "recommendations and dashboard cards follow you, not a generic template."
        );

        subtitle.setTextAlignment(
                javafx.scene.text.TextAlignment.CENTER
        );

        subtitle.setAlignment(
                Pos.CENTER
        );

        subtitle.setWrapText(
                true
        );

        subtitle.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                "-fx-font-size: 15px;" +
                "-fx-line-spacing: 5px;"
        );

        VBox titleSection = new VBox(
                10,
                heading,
                subtitle
        );

        titleSection.setAlignment(
                Pos.CENTER
        );

        GridPane grid = new GridPane();

        grid.setAlignment(
                Pos.CENTER
        );

        grid.setHgap(
                20
        );

        grid.setVgap(
                18
        );

        VBox pcos = createCard(
                "♡",
                "PCOS",
                "Irregular cycles, acne, excess hair and stubborn weight —\n" +
                "tracked together with BMI, WHR and preliminary risk scoring."
        );

        VBox pcod = createCard(
                "▦",
                "PCOD",
                "Cycle monitoring, hormonal symptom logs and low-glycemic\n" +
                "diet guidance tuned to your pattern."
        );

        VBox thyroid = createCard(
                "♢",
                "Thyroid",
                "Log TSH, T3 and T4, see trend lines, catch abnormal values\n" +
                "and get medication reminders."
        );

        VBox anemia = createCard(
                "♥",
                "Anemia",
                "Hemoglobin, ferritin and iron trends with iron-rich and\n" +
                "vitamin-C-rich food recommendations."
        );

        grid.add(
                pcos,
                0,
                0
        );

        grid.add(
                pcod,
                1,
                0
        );

        grid.add(
                thyroid,
                2,
                0
        );

        grid.add(
                anemia,
                3,
                0
        );

        VBox notDiagnosed =
                createNotDiagnosedCard();

        VBox benefits =
                createBenefits();

        grid.add(
                notDiagnosed,
                0,
                1,
                2,
                1
        );

        grid.add(
                benefits,
                2,
                1,
                2,
                1
        );

        VBox.setMargin(
                grid,
                new Insets(25, 0, 20, 0)
        );

        mainContent.getChildren().addAll(
                titleSection,
                grid
        );

        ScrollPane scrollPane =
                new ScrollPane();

        scrollPane.setContent(
                mainContent
        );

        scrollPane.setFitToWidth(
                true
        );

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setPannable(
                true
        );
        scrollPane.setStyle(
        "-fx-background-color: transparent;" +
        "-fx-background: transparent;" +
        "-fx-border-color: transparent;"
);
      //  scrollPane.setStyle(

       // scrollPane.setStyle(

        root.setCenter(
                scrollPane
        );

        StackPane footer =
                createWaveFooter();

        root.setBottom(
                footer
        );

        animateIn(
                heading,
                100
        );

        animateIn(
                subtitle,
                200
        );

        animateIn(
                pcos,
                300
        );

        animateIn(
                pcod,
                400
        );

        animateIn(
                thyroid,
                500
        );

        animateIn(
                anemia,
                600
        );

        animateIn(
                notDiagnosed,
                700
        );

        animateIn(
                benefits,
                800
        );

        return root;
    }

    private VBox createCard(
            String iconText,
            String title,
            String description
    ) {

        VBox card =
                new VBox();

        card.setPrefSize(
                310,
                330
        );

        card.setMaxSize(
                310,
                330
        );

        card.setPadding(
                new Insets(22)
        );

        card.setSpacing(
                12
        );

        card.setCursor(
                Cursor.HAND
        );

        Rectangle line =
                new Rectangle(
                        65,
                        5
                );

        line.setArcWidth(
                10
        );

        line.setArcHeight(
                10
        );

        line.setFill(
                Color.web(PINK)
        );

        Label iconLabel =
                new Label(
                        iconText
                );

        iconLabel.setStyle(
                "-fx-text-fill: " + PINK + ";" +
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;"
        );

        StackPane icon =
                new StackPane(
                        iconLabel
                );

        icon.setPrefSize(
                62,
                62
        );

        icon.setMaxSize(
                62,
                62
        );

        icon.setStyle(
                "-fx-background-color: " +
                LIGHT_PINK + ";" +
                "-fx-background-radius: 50;"
        );

        Label titleLabel =
                new Label(
                        title
                );

        titleLabel.setStyle(
                "-fx-text-fill: " + MAROON + ";" +
                "-fx-font-family: 'Georgia';" +
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;"
        );

        Label descriptionLabel =
                new Label(
                        description
                );

        descriptionLabel.setWrapText(
                true
        );

        descriptionLabel.setPrefHeight(
                95
        );

        descriptionLabel.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                "-fx-font-size: 15px;" +
                "-fx-line-spacing: 5px;"
        );

        Label arrow =
                new Label(
                        "→"
                );

        arrow.setStyle(
                "-fx-text-fill: #D64F70;" +
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;"
        );

        StackPane arrowCircle =
                new StackPane(
                        arrow
                );

        arrowCircle.setPrefSize(
                44,
                44
        );

        arrowCircle.setStyle(
                "-fx-background-color: #FBE0E5;" +
                "-fx-background-radius: 50;"
        );

        HBox arrowBox =
                new HBox(
                        arrowCircle
                );

        arrowBox.setAlignment(
                Pos.CENTER_RIGHT
        );

        VBox.setVgrow(
                descriptionLabel,
                Priority.ALWAYS
        );

        card.getChildren().addAll(
                line,
                icon,
                titleLabel,
                descriptionLabel,
                arrowBox
        );

        setNormalCardStyle(
                card
        );

        card.setOnMouseEntered(
                e -> {

                    ScaleTransition scale =
                            new ScaleTransition(
                                    Duration.millis(250),
                                    card
                            );

                    scale.setToX(
                            1.035
                    );

                    scale.setToY(
                            1.035
                    );

                    scale.play();

                    TranslateTransition move =
                            new TranslateTransition(
                                    Duration.millis(250),
                                    card
                            );

                    move.setToY(
                            -7
                    );

                    move.play();

                    ScaleTransition iconScale =
                            new ScaleTransition(
                                    Duration.millis(250),
                                    icon
                            );

                    iconScale.setToX(
                            1.12
                    );

                    iconScale.setToY(
                            1.12
                    );

                    iconScale.play();

                    TranslateTransition arrowMove =
                            new TranslateTransition(
                                    Duration.millis(250),
                                    arrow
                            );

                    arrowMove.setToX(
                            5
                    );

                    arrowMove.play();

                    card.setStyle(
                            "-fx-background-color: #FFF8F7;" +
                            "-fx-background-radius: 25;" +
                            "-fx-border-color: #E57B93;" +
                            "-fx-border-width: 2;" +
                            "-fx-border-radius: 25;" +
                            "-fx-effect: dropshadow(" +
                            "gaussian, rgba(210,80,110,0.28)," +
                            "25,0.25,0,12);"
                    );
                }
        );

        card.setOnMouseExited(
                e -> {

                    ScaleTransition scale =
                            new ScaleTransition(
                                    Duration.millis(250),
                                    card
                            );

                    scale.setToX(
                            1
                    );

                    scale.setToY(
                            1
                    );

                    scale.play();

                    TranslateTransition move =
                            new TranslateTransition(
                                    Duration.millis(250),
                                    card
                            );

                    move.setToY(
                            0
                    );

                    move.play();

                    ScaleTransition iconScale =
                            new ScaleTransition(
                                    Duration.millis(250),
                                    icon
                            );

                    iconScale.setToX(
                            1
                    );

                    iconScale.setToY(
                            1
                    );

                    iconScale.play();

                    TranslateTransition arrowMove =
                            new TranslateTransition(
                                    Duration.millis(250),
                                    arrow
                            );

                    arrowMove.setToX(
                            0
                    );

                    arrowMove.play();

                    setNormalCardStyle(
                            card
                    );
                }
        );

        return card;
    }

    private void setNormalCardStyle(
            VBox card
    ) {

        card.setStyle(
                "-fx-background-color: " + CARD + ";" +
                "-fx-background-radius: 25;" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-border-radius: 25;" +
                "-fx-effect: dropshadow(" +
                "gaussian, rgba(90,40,50,0.10)," +
                "18,0.15,0,7);"
        );
    }

    private VBox createNotDiagnosedCard() {

        VBox card =
                new VBox();

        card.setPrefSize(
                640,
                205
        );

        card.setPadding(
                new Insets(20)
        );

        card.setSpacing(
                10
        );

        card.setCursor(
                Cursor.HAND
        );

        Rectangle line =
                new Rectangle(
                        60,
                        5
                );

        line.setArcWidth(
                10
        );

        line.setArcHeight(
                10
        );

        line.setFill(
                Color.web(PINK)
        );

        Label question =
                new Label(
                        "?"
                );

        question.setStyle(
                "-fx-text-fill: " + MAROON + ";" +
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;"
        );

        StackPane icon =
                new StackPane(
                        question
                );

        icon.setPrefSize(
                55,
                55
        );

        icon.setStyle(
                "-fx-background-color: #FBE7E9;" +
                "-fx-background-radius: 50;"
        );

        Label title =
                new Label(
                        "Not diagnosed yet"
                );

        title.setStyle(
                "-fx-text-fill: " + MAROON + ";" +
                "-fx-font-family: 'Georgia';" +
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;"
        );

        HBox titleRow =
                new HBox(
                        15,
                        icon,
                        title
                );

        titleRow.setAlignment(
                Pos.CENTER_LEFT
        );

        Label description =
                new Label(
                        "Experiencing symptoms without answers? Log them,\n" +
                        "get a preliminary risk read and walk into your appointment prepared."
                );

        description.setWrapText(
                true
        );

        description.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                "-fx-font-size: 14px;" +
                "-fx-line-spacing: 5px;"
        );

        Label arrow =
                new Label(
                        "→"
                );

        arrow.setStyle(
                "-fx-text-fill: #D64F70;" +
                "-fx-font-size: 26px;"
        );

        HBox arrowBox =
                new HBox(
                        arrow
                );

        arrowBox.setAlignment(
                Pos.CENTER_RIGHT
        );

        card.getChildren().addAll(
                line,
                titleRow,
                description,
                arrowBox
        );

        card.setStyle(
                "-fx-background-color: rgba(255,253,252,0.9);" +
                "-fx-background-radius: 25;" +
                "-fx-border-color: #F0A7B5;" +
                "-fx-border-style: dashed;" +
                "-fx-border-radius: 25;"
        );

        card.setOnMouseEntered(
                e -> {

                    ScaleTransition scale =
                            new ScaleTransition(
                                    Duration.millis(250),
                                    card
                            );

                    scale.setToX(
                            1.025
                    );

                    scale.setToY(
                            1.025
                    );

                    scale.play();

                    TranslateTransition move =
                            new TranslateTransition(
                                    Duration.millis(250),
                                    card
                            );

                    move.setToY(
                            -7
                    );

                    move.play();
                }
        );

        card.setOnMouseExited(
                e -> {

                    ScaleTransition scale =
                            new ScaleTransition(
                                    Duration.millis(250),
                                    card
                            );

                    scale.setToX(
                            1
                    );

                    scale.setToY(
                            1
                    );

                    scale.play();

                    TranslateTransition move =
                            new TranslateTransition(
                                    Duration.millis(250),
                                    card
                            );

                    move.setToY(
                            0
                    );

                    move.play();
                }
        );

        return card;
    }

    private VBox createBenefits() {

        VBox panel =
                new VBox();

        panel.setPrefSize(
                640,
                205
        );

        panel.setPadding(
                new Insets(18)
        );

        panel.setStyle(
                "-fx-background-color: #FCEBEC;" +
                "-fx-background-radius: 25;"
        );

        HBox items =
                new HBox();

        items.setAlignment(
                Pos.CENTER
        );

        items.setSpacing(
                5
        );

        items.getChildren().addAll(

                benefit(
                        "✦",
                        "Personalized",
                        "Modules adapt to\nyour condition."
                ),

                separator(),

                benefit(
                        "▥",
                        "Track & Monitor",
                        "Smart tracking\nwith insights."
                ),

                separator(),

                benefit(
                        "♧",
                        "Reminders",
                        "Never miss meds,\ntests or follow-ups."
                ),

                separator(),

                benefit(
                        "♡",
                        "Secure & Private",
                        "Your health data\nis protected."
                )
        );

        panel.getChildren().add(
                items
        );

        return panel;
    }

    private VBox benefit(
            String iconText,
            String title,
            String text
    ) {

        VBox box =
                new VBox(
                        7
                );

        box.setAlignment(
                Pos.CENTER
        );

        box.setPrefWidth(
                135
        );

        Label icon =
                new Label(
                        iconText
                );

        icon.setStyle(
                "-fx-text-fill: #D65D7B;" +
                "-fx-font-size: 22px;"
        );

        StackPane iconCircle =
                new StackPane(
                        icon
                );

        iconCircle.setPrefSize(
                55,
                55
        );

        iconCircle.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 50;"
        );

        Label titleLabel =
                new Label(
                        title
                );

        titleLabel.setStyle(
                "-fx-text-fill: " + MAROON + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;"
        );

        Label textLabel =
                new Label(
                        text
                );

        textLabel.setTextAlignment(
                javafx.scene.text.TextAlignment.CENTER
        );

        textLabel.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                "-fx-font-size: 11px;" +
                "-fx-line-spacing: 3px;"
        );

        box.getChildren().addAll(
                iconCircle,
                titleLabel,
                textLabel
        );

        box.setOnMouseEntered(
                e -> {

                    ScaleTransition scale =
                            new ScaleTransition(
                                    Duration.millis(200),
                                    box
                            );

                    scale.setToX(
                            1.08
                    );

                    scale.setToY(
                            1.08
                    );

                    scale.play();
                }
        );

        box.setOnMouseExited(
                e -> {

                    ScaleTransition scale =
                            new ScaleTransition(
                                    Duration.millis(200),
                                    box
                            );

                    scale.setToX(
                            1
                    );

                    scale.setToY(
                            1
                    );

                    scale.play();
                }
        );

        return box;
    }

    private Region separator() {

        Region line =
                new Region();

        line.setPrefWidth(
                1
        );

        line.setPrefHeight(
                90
        );

        line.setStyle(
                "-fx-background-color: #E8C6CD;"
        );

        return line;
    }

    private StackPane createWaveFooter() {

        StackPane footer =
                new StackPane();

        footer.setPrefHeight(
                65
        );

        footer.setMinHeight(
                65
        );

        Path lightWave =
                new Path();

        lightWave.getElements().addAll(

                new MoveTo(
                        0,
                        12
                ),

                new CubicCurveTo(
                        250,
                        40,
                        430,
                        2,
                        700,
                        18
                ),

                new CubicCurveTo(
                        980,
                        40,
                        1200,
                        2,
                        1600,
                        18
                ),

                new LineTo(
                        1600,
                        65
                ),

                new LineTo(
                        0,
                        65
                ),

                new ClosePath()
        );

        lightWave.setFill(
                Color.web("#F8DDE2")
        );

        lightWave.setStroke(
                Color.TRANSPARENT
        );

        Path mediumWave =
                new Path();

        mediumWave.getElements().addAll(

                new MoveTo(
                        0,
                        30
                ),

                new CubicCurveTo(
                        260,
                        55,
                        470,
                        18,
                        720,
                        34
                ),

                new CubicCurveTo(
                        1000,
                        55,
                        1250,
                        18,
                        1600,
                        30
                ),

                new LineTo(
                        1600,
                        65
                ),

                new LineTo(
                        0,
                        65
                ),

                new ClosePath()
        );

        mediumWave.setFill(
                Color.web("#E9A9B8")
        );

        mediumWave.setStroke(
                Color.TRANSPARENT
        );

        Path darkWave =
                new Path();

        darkWave.getElements().addAll(

                new MoveTo(
                        0,
                        43
                ),

                new CubicCurveTo(
                        250,
                        65,
                        500,
                        30,
                        760,
                        45
                ),

                new CubicCurveTo(
                        1040,
                        65,
                        1300,
                        30,
                        1600,
                        43
                ),

                new LineTo(
                        1600,
                        65
                ),

                new LineTo(
                        0,
                        65
                ),

                new ClosePath()
        );

        darkWave.setFill(
                Color.web("#C87892")
        );

        darkWave.setStroke(
                Color.TRANSPARENT
        );

        Label heart =
                new Label(
                        "♡"
                );

        heart.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;"
        );

        HBox heartLine =
                new HBox(
                        12
                );

        heartLine.setAlignment(
                Pos.CENTER
        );

        Region leftLine =
                new Region();

        Region rightLine =
                new Region();

        leftLine.setPrefSize(
                150,
                1
        );

        rightLine.setPrefSize(
                150,
                1
        );

        leftLine.setStyle(
                "-fx-background-color: rgba(255,255,255,0.6);"
        );

        rightLine.setStyle(
                "-fx-background-color: rgba(255,255,255,0.6);"
        );

        heartLine.getChildren().addAll(
                leftLine,
                heart,
                rightLine
        );

        Label leftStar =
                new Label(
                        "✦"
                );

        leftStar.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 18px;"
        );

        StackPane.setAlignment(
                leftStar,
                Pos.CENTER_LEFT
        );

        StackPane.setMargin(
                leftStar,
                new Insets(
                        0,
                        0,
                        0,
                        55
                )
        );

        Label rightStar =
                new Label(
                        "✦"
                );

        rightStar.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 18px;"
        );

        StackPane.setAlignment(
                rightStar,
                Pos.CENTER_RIGHT
        );

        StackPane.setMargin(
                rightStar,
                new Insets(
                        0,
                        55,
                        0,
                        0
                )
        );

        footer.getChildren().addAll(
                lightWave,
                mediumWave,
                darkWave,
                heartLine,
                leftStar,
                rightStar
        );

        TranslateTransition waveAnimation =
                new TranslateTransition(
                        Duration.seconds(3),
                        darkWave
                );

        waveAnimation.setFromX(
                -8
        );

        waveAnimation.setToX(
                8
        );

        waveAnimation.setAutoReverse(
                true
        );

        waveAnimation.setCycleCount(
                Animation.INDEFINITE
        );

        waveAnimation.play();

        return footer;
    }

    private void animateIn(
            Node node,
            int delay
    ) {

        node.setOpacity(
                0
        );

        node.setTranslateY(
                18
        );

        FadeTransition fade =
                new FadeTransition(
                        Duration.millis(600),
                        node
                );

        fade.setFromValue(
                0
        );

        fade.setToValue(
                1
        );

        TranslateTransition slide =
                new TranslateTransition(
                        Duration.millis(600),
                        node
                );

        slide.setFromY(
                18
        );

        slide.setToY(
                0
        );

        ParallelTransition animation =
                new ParallelTransition(
                        fade,
                        slide
                );

        animation.setDelay(
                Duration.millis(delay)
        );

        animation.play();
    }
}

