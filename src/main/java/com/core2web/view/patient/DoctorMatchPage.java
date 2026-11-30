package com.core2web.view.patient;

import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DoctorMatchPage {

    private final String TEXT_DARK = "#2D1F21";
    private final String SECTION_HEADER = "#8B6F75";
    private final String BORDER_COLOR = "#F1D7DC";
    private final String LIGHT_PINK = "#FBE5E8";
    private final String ACCENT_DARK = "#681F35";
    private final String TAKEN_GREEN = "#27AE60";

    private final String CARD_STYLE =
        "-fx-background-color: #FFFFFF; -fx-background-radius: 18;" +
        "-fx-border-color: #F1D7DC; -fx-border-width: 1.5; -fx-border-radius: 18;" +
        "-fx-effect: dropshadow(gaussian, rgba(104,31,53,0.08), 15, 0.1, 0, 4);";

    private String activeFilter = "All approaches";
    private ScrollPane contentScrollPane;
    private Runnable backToConditions;

    public DoctorMatchPage(ScrollPane contentScrollPane, Runnable backToConditions) {
        this.contentScrollPane = contentScrollPane;
        this.backToConditions = backToConditions;
    }

    public VBox getPage() {
        VBox card = new VBox(20);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Step 4 — Doctors matched to your problem");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("Choose your treatment approach, then filter by city, rating or experience.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");

        // Dynamic filter buttons
        HBox filterRow = new HBox(10);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        VBox doctorGrid = new VBox(20); // Will be rebuilt on filter

        Button allBtn = createFilterBtn("All approaches", true);
        Button alloBtn = createFilterBtn("Allopathic", false);
        Button homeoBtn = createFilterBtn("Homeopathic", false);

        allBtn.setOnAction(e -> {
            activeFilter = "All approaches";
            updateFilterStyles(allBtn, alloBtn, homeoBtn);
            rebuildDoctors(doctorGrid, "All");
        });
        alloBtn.setOnAction(e -> {
            activeFilter = "Allopathic";
            updateFilterStyles(alloBtn, allBtn, homeoBtn);
            rebuildDoctors(doctorGrid, "Allopathic");
        });
        homeoBtn.setOnAction(e -> {
            activeFilter = "Homeopathic";
            updateFilterStyles(homeoBtn, allBtn, alloBtn);
            rebuildDoctors(doctorGrid, "Homeopathic");
        });

        filterRow.getChildren().addAll(allBtn, alloBtn, homeoBtn);

        // Search
        TextField searchField = new TextField();
        searchField.setPromptText("🔍 Search name, degree or city");
        searchField.setPrefHeight(45);
        searchField.setStyle(
            "-fx-background-color: white; -fx-background-radius: 25;" +
            "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1.5; -fx-border-radius: 25;" +
            "-fx-padding: 0 20; -fx-font-size: 13px;"
        );
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            rebuildDoctorsFiltered(doctorGrid, activeFilter.equals("All approaches") ? "All" : activeFilter, newVal);
        });

        // Initial doctors
        rebuildDoctors(doctorGrid, "All");

        card.getChildren().addAll(title, sub, filterRow, searchField, doctorGrid);
        return card;
    }

    private void rebuildDoctors(VBox grid, String filter) {
        rebuildDoctorsFiltered(grid, filter, "");
    }

    private void rebuildDoctorsFiltered(VBox grid, String filter, String search) {
        grid.getChildren().clear();

        String[][] doctors = {
            {"Dr. Meera Nair", "Gynecologist · PCOS specialist", "MBBS, MS (O&G), FMAS", "Pune", "14 yrs", "4.8", "09:30,11:00,16:30", "Allopathic"},
            {"Dr. Kavya Rao", "Homeopathy · Women's hormonal health", "BHMS, MD (Homeopathy)", "Bengaluru", "9 yrs", "4.6", "09:00,13:00,17:15", "Homeopathic"},
            {"Dr. Ritu Sharma", "Homeopathy · Thyroid & fatigue", "BHMS, PGDCH", "Delhi", "16 yrs", "4.9", "08:30,14:00,19:00", "Homeopathic"},
            {"Dr. Anita Deshmukh", "Endocrinologist · Thyroid", "MBBS, MD, DM (Endocrinology)", "Mumbai", "11 yrs", "4.7", "10:00,12:30,18:00", "Allopathic"},
            {"Dr. Sneha Patil", "Hematologist · Anemia care", "MBBS, MD, Fellowship Hematology", "Nashik", "8 yrs", "4.5", "11:30,15:00", "Allopathic"}
        };

        GridPane docGrid = new GridPane();
        docGrid.setHgap(20);
        docGrid.setVgap(20);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        docGrid.getColumnConstraints().addAll(c1, c2);

        int row = 0, col = 0;
        for (String[] doc : doctors) {
            String type = doc[7];

            // Filter
            if (!filter.equals("All") && !type.equals(filter)) continue;

            // Search
            if (!search.isEmpty()) {
                String lower = search.toLowerCase();
                if (!doc[0].toLowerCase().contains(lower) &&
                    !doc[2].toLowerCase().contains(lower) &&
                    !doc[3].toLowerCase().contains(lower)) continue;
            }

            VBox docCard = createDoctorCard(doc[0], doc[1], doc[2], doc[3], doc[4], doc[5], doc[6].split(","), doc[7]);
            docGrid.add(docCard, col, row);
            col++;
            if (col > 1) { col = 0; row++; }
        }

        grid.getChildren().add(docGrid);
    }

    private VBox createDoctorCard(String name, String spec, String degree, String city,
                                  String exp, String rating, String[] slots, String type) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
            "-fx-background-color: white; -fx-background-radius: 15;" +
            "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1.5; -fx-border-radius: 15;"
        );

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox nameBox = new VBox(3);
        nameBox.getChildren().addAll(
            new Label(name) {{ setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";"); }},
            new Label(spec) {{ setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;"); }}
        );
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        VBox badges = new VBox(5);
        badges.setAlignment(Pos.CENTER_RIGHT);
        String typeBg = type.equals("Allopathic") ? "#E8F5E9" : "#FFF4E5";
        String typeClr = type.equals("Allopathic") ? TAKEN_GREEN : "#F39C12";
        badges.getChildren().addAll(
            new Label(type) {{ setStyle("-fx-background-color: " + typeBg + "; -fx-text-fill: " + typeClr + "; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 12;"); }},
            new Label("Matches your result") {{ setStyle("-fx-background-color: " + LIGHT_PINK + "; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 10px; -fx-padding: 4 12; -fx-background-radius: 12;"); }}
        );
        header.getChildren().addAll(nameBox, sp, badges);

        // Degree + Info
        Label degLbl = new Label("🎓 " + degree);
        degLbl.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 12px;");

        HBox info = new HBox(15);
        info.getChildren().addAll(
            new Label("📍 " + city) {{ setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;"); }},
            new Label(exp + " exp") {{ setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;"); }},
            new Label("⭐ " + rating) {{ setStyle("-fx-text-fill: #F39C12; -fx-font-size: 12px;"); }}
        );

        // Slots
        HBox slotsRow = new HBox(8);
        for (String slot : slots) {
            slotsRow.getChildren().add(
                new Label(slot) {{ setStyle("-fx-background-color: " + LIGHT_PINK + "; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 5 12; -fx-background-radius: 12;"); }}
            );
        }

        // Buttons
        HBox btnRow = new HBox(10);
        Button bookBtn = new Button("Book appointment");
        bookBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(bookBtn, Priority.ALWAYS);
        bookBtn.setStyle(
            "-fx-background-color: " + ACCENT_DARK + "; -fx-text-fill: white;" +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 25;" +
            "-fx-padding: 10 20; -fx-cursor: hand;"
        );
        bookBtn.setOnAction(e -> {
            System.out.println("📅 Book appointment: " + name);
            if (contentScrollPane != null) {
                AppointmentBookingPage bookingPage = new AppointmentBookingPage(
                    name, spec, city, slots, backToConditions
                );
                contentScrollPane.setContent(bookingPage.getPage());
                contentScrollPane.setVvalue(0);
            }
        });

        Button videoBtn = new Button("Video consult");
        videoBtn.setStyle(
            "-fx-background-color: white; -fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 25;" +
            "-fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 25;" +
            "-fx-padding: 10 20; -fx-cursor: hand;"
        );
        videoBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Video Consult");
            alert.setHeaderText("Starting video consult with " + name);
            alert.setContentText("Video consultation feature coming soon!");
            alert.showAndWait();
        });

        btnRow.getChildren().addAll(bookBtn, videoBtn);
        card.getChildren().addAll(header, degLbl, info, slotsRow, btnRow);
        return card;
    }

    private Button createFilterBtn(String text, boolean active) {
        Button btn = new Button(text);
        btn.setCursor(Cursor.HAND);
        setFilterStyle(btn, active);
        return btn;
    }

    private void setFilterStyle(Button btn, boolean active) {
        String bg = active ? ACCENT_DARK : "white";
        String txt = active ? "white" : TEXT_DARK;
        btn.setStyle(
            "-fx-background-color: " + bg + "; -fx-text-fill: " + txt + ";" +
            "-fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-background-radius: 20; -fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-radius: 20; -fx-padding: 8 18; -fx-cursor: hand;"
        );
    }

    private void updateFilterStyles(Button active, Button b1, Button b2) {
        setFilterStyle(active, true);
        setFilterStyle(b1, false);
        setFilterStyle(b2, false);
    }
}
