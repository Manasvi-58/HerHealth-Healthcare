
package com.core2web.view.patient;
import java.util.function.Consumer;
import com.core2web.model.doctor.DoctorDB;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class MyConditionsPage {

    private final String PRIMARY_PINK = "#b7135b";
    private final String DARK_BG = "#3d1f2b";
    private final String LIGHT_BG = "#f8dbe3";
    private final String CARD_BG = "#FFFFFF";
    private final String SIDEBAR_BG = "#3d1f2b";
    private final String TEXT_DARK = "#170b23";
    private final String SECTION_HEADER = "#855065";

    private final String BORDER_COLOR = "#f3c2cd";
    private final String LIGHT_PINK = "#f8dbe3";
    private final String ACCENT_DARK = "#b7135b";

    private final String COMMON_CARD_STYLE =
        "-fx-background-color: " + CARD_BG + ";" +
        "-fx-background-radius: 18;" +
        "-fx-border-color: " + BORDER_COLOR + ";" +
        "-fx-border-width: 1.5;" +
        "-fx-border-radius: 18;" +
        "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.05), 15, 0.1, 0, 4);";

    private VBox mainContent;
    private VBox flowContainer;
    private ScrollPane contentScrollPane;
    private Runnable backCallback;

    private Consumer<DoctorDB> onBookAppointment;

    public MyConditionsPage(Runnable backCallback, ScrollPane contentScrollPane) {
        this(backCallback, contentScrollPane, null);
    }

    public MyConditionsPage(Runnable backCallback,
                            ScrollPane contentScrollPane,
                            Consumer<DoctorDB> onBookAppointment) {
        this.backCallback = backCallback;
        this.contentScrollPane = contentScrollPane;
        this.onBookAppointment = onBookAppointment;
    }

    public VBox getPage() {
        mainContent = new VBox(25);
        mainContent.setPadding(new Insets(35, 40, 40, 40));
        mainContent.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        mainContent.setFillWidth(true);

        mainContent.getChildren().add(createHeader());
        mainContent.getChildren().add(createStep1());

        flowContainer = new VBox(25);
        mainContent.getChildren().add(flowContainer);

        return mainContent;
    }

    private HBox createHeader() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);
        Label title = new Label("My Conditions");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label(
            "Start by telling us where you are today. Already diagnosed patients get an AI care plan; " +
            "undiagnosed patients get a symptom analysis and a matched doctor list."
        );
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");
        sub.setWrapText(true);
        titleBox.getChildren().addAll(title, sub);

        header.getChildren().addAll(titleBox);
        return header;
    }

    private VBox createStep1() {
        VBox card = new VBox(20);
        card.setStyle(COMMON_CARD_STYLE);
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Step 1 — Where are you right now?");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("You can switch between the two paths any time.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");

        HBox pathRow = new HBox(20);
        pathRow.setFillHeight(true);

        VBox diagCard = createPathCard("🩺", "I am already diagnosed",
            "PCOS, PCOD, thyroid disorder or anemia confirmed by a doctor. AI will tell you what to do next.");
        HBox.setHgrow(diagCard, Priority.ALWAYS);

        VBox notDiagCard = createPathCard("📋", "I am not diagnosed yet",
            "You have symptoms but no diagnosis. AI will suggest a symptom list, analyse it and find a doctor for you.");
        HBox.setHgrow(notDiagCard, Priority.ALWAYS);

        // ✅ Diagnosed path
        diagCard.setOnMouseClicked(e -> {
            System.out.println("✅ Diagnosed path selected");
            highlightCard(diagCard, true);
            highlightCard(notDiagCard, false);
            flowContainer.getChildren().clear();

            DiagnosedFlow diagFlow = new DiagnosedFlow(contentScrollPane, () -> {
                contentScrollPane.setContent(getPage());
                contentScrollPane.setVvalue(0);
            });

            // Pass booking callback
            if (onBookAppointment != null) {
                diagFlow.setOnBookAppointment(onBookAppointment);
            }

            flowContainer.getChildren().add(diagFlow.getFlow());
        });

        // ✅ Not Diagnosed path - FIXED
        notDiagCard.setOnMouseClicked(e -> {
            System.out.println("✅ Not Diagnosed path selected");
            highlightCard(diagCard, false);
            highlightCard(notDiagCard, true);
            flowContainer.getChildren().clear();

            NotDiagnosedFlow notDiagFlow = new NotDiagnosedFlow(contentScrollPane, () -> {
                contentScrollPane.setContent(getPage());
                contentScrollPane.setVvalue(0);
            });

            // ✅ THE FIX: Pass booking callback to NotDiagnosedFlow
            if (onBookAppointment != null) {
                notDiagFlow.setOnBookAppointment(onBookAppointment);
            }

            flowContainer.getChildren().add(notDiagFlow.getFlow());
        });

        pathRow.getChildren().addAll(diagCard, notDiagCard);
        card.getChildren().addAll(title, sub, pathRow);
        return card;
    }

    private VBox createPathCard(String icon, String title, String desc) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setCursor(Cursor.HAND);
        card.setStyle(
            "-fx-background-color: white; -fx-background-radius: 15;" +
            "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1.5; -fx-border-radius: 15;"
        );

        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);
        StackPane iconBox = new StackPane();
        Circle bg = new Circle(22);
        bg.setFill(Color.web(LIGHT_PINK));
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 20px;");
        iconBox.getChildren().addAll(bg, iconLbl);
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        topRow.getChildren().addAll(iconBox, titleLbl);

        Label descLbl = new Label(desc);
        descLbl.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        descLbl.setWrapText(true);

        card.getChildren().addAll(topRow, descLbl);
        return card;
    }

    private void highlightCard(VBox card, boolean selected) {
        String bg = selected ? LIGHT_PINK : "white";
        String border = selected ? ACCENT_DARK : BORDER_COLOR;
        String width = selected ? "2" : "1.5";
        card.setStyle(
            "-fx-background-color: " + bg + "; -fx-background-radius: 15;" +
            "-fx-border-color: " + border + "; -fx-border-width: " + width + "; -fx-border-radius: 15;"
        );
    }
}
