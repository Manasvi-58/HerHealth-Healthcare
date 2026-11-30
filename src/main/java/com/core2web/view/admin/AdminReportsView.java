package com.core2web.view.admin;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.core2web.view.ScreenSize;

public class AdminReportsView {

    private Runnable backCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    public Scene getReportsScene(Runnable callBackAction) {
        this.backCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        sidebarContainer = AdminDashboardView.createSidebar("Reports", mainRoot);
        mainRoot.setLeft(sidebarContainer);

        VBox rightContainer = new VBox();
        rightContainer.setStyle("-fx-background-color: #f8dbe3;");

        HBox topBar = AdminDashboardView.createTopBar(() -> {
            if (mainRoot.getLeft() != null)
                mainRoot.setLeft(null);
            else
                mainRoot.setLeft(sidebarContainer);
        }, mainRoot);

        ScrollPane scrollContent = createMainContent();
        VBox.setVgrow(scrollContent, Priority.ALWAYS);

        rightContainer.getChildren().addAll(topBar, scrollContent);
        mainRoot.setCenter(rightContainer);

        return new Scene(
                mainRoot,
                ScreenSize.getWidth(),
                ScreenSize.getHeight());
    }

    private ScrollPane createMainContent() {
        VBox contentBox = new VBox(22);
        contentBox.setPadding(new Insets(25, 30, 35, 30));
        contentBox.setStyle("-fx-background-color: transparent;");

        contentBox.getChildren().addAll(
                createHeaderSection(),
                createReportsGrid());

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        // ✅ FIXED: Hide scrollbars
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        // ✅ Hide scrollbar visually but keep scrolling functionality
        scrollPane.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            for (Node node : scrollPane.lookupAll(".scroll-bar")) {
                node.setStyle("-fx-opacity: 0; -fx-pref-width: 0; -fx-pref-height: 0;");
            }
        });

        return scrollPane;
    }

    // ── Page Header ──
    private VBox createHeaderSection() {
        VBox header = new VBox(6);

        Label title = new Label("Reports");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Generate and export platform reports for reviews, audits and presentations.");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");
        subtitle.setWrapText(true);

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private GridPane createReportsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(c1, c2);

        grid.add(createReportCard("Daily Report", "Registrations, appointments and emergencies for today"), 0, 0);
        grid.add(createReportCard("Weekly Report", "7-day rollover-week platform activity summary"), 1, 0);
        grid.add(createReportCard("Monthly Report", "Full month analytics with disease breakdown"), 0, 1);
        grid.add(createReportCard("Hospital Report", "Bed utilization, departments and verification status"), 1, 1);
        grid.add(createReportCard("Doctor Report", "Consultations, ratings and patients treated"), 0, 2);
        grid.add(createReportCard("Patient Report", "Age, city and condition-wise patient data"), 1, 2);

        return grid;
    }

    // ── Individual Report Card ──
    private VBox createReportCard(String title, String description) {
        VBox card = new VBox(15);
        card.setPadding(new Insets(25, 28, 25, 28));
        card.setPrefHeight(220);
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #170b23;");

        Label descLabel = new Label(description);
        descLabel.setFont(Font.font("Arial", 14));
        descLabel.setStyle("-fx-text-fill: #855065;");
        descLabel.setWrapText(true);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Buttons Row
        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_LEFT);

        Button pdfBtn = new Button("📄  PDF");
        pdfBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        pdfBtn.setPadding(new Insets(10, 22, 10, 22));
        pdfBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """);
        pdfBtn.setOnMouseEntered(e -> pdfBtn.setStyle("""
                    -fx-background-color: #9a0f4e;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                    -fx-effect: dropshadow(gaussian, rgba(183,19,91,0.35), 12, 0, 0, 4);
                """));
        pdfBtn.setOnMouseExited(e -> pdfBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: #ffffff;
                    -fx-background-radius: 25;
                    -fx-cursor: hand;
                """));
        // ✅ FIXED: Opens Overlay instead of Stage
        pdfBtn.setOnAction(e -> showExportOverlay(title, "PDF"));

        Button excelBtn = new Button("📊  Excel");
        excelBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        excelBtn.setPadding(new Insets(10, 22, 10, 22));
        excelBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #170b23;
                    -fx-background-radius: 25;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """);
        excelBtn.setOnMouseEntered(e -> excelBtn.setStyle("""
                    -fx-background-color: #fef5f8;
                    -fx-text-fill: #170b23;
                    -fx-background-radius: 25;
                    -fx-border-color: #b7135b;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """));
        excelBtn.setOnMouseExited(e -> excelBtn.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-text-fill: #170b23;
                    -fx-background-radius: 25;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 25;
                    -fx-border-width: 1;
                    -fx-cursor: hand;
                """));
        // ✅ FIXED: Opens Overlay instead of Stage
        excelBtn.setOnAction(e -> showExportOverlay(title, "Excel"));

        btnRow.getChildren().addAll(pdfBtn, excelBtn);

        card.getChildren().addAll(titleLabel, descLabel, spacer, btnRow);
        return card;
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

    private void showExportOverlay(String reportName, String format) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(450);
        formBox.setMaxHeight(420);
        formBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        // Header
        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        String icon = format.equals("PDF") ? "📄" : "📊";
        Label title = new Label(icon + "  " + format + " Export");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        // Icon + Heading
        HBox iconRow = new HBox(12);
        iconRow.setAlignment(Pos.CENTER_LEFT);

        Label iconLbl = new Label(icon);
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(50, 50);
        iconLbl.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        iconLbl.setStyle("-fx-background-color: #fce4ec; -fx-text-fill: #b7135b; -fx-background-radius: 50%;");

        Label headingLbl = new Label("Generating " + reportName + " as " + format + "...");
        headingLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        headingLbl.setStyle("-fx-text-fill: #170b23;");
        headingLbl.setWrapText(true);

        iconRow.getChildren().addAll(iconLbl, headingLbl);

        // Details Card
        VBox detailsCard = new VBox(10);
        detailsCard.setPadding(new Insets(18));
        detailsCard.setStyle("""
                    -fx-background-color: #fdf5f7;
                    -fx-background-radius: 15;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                """);

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

        Label detail1 = new Label("📋  Report: " + reportName);
        detail1.setFont(Font.font("Arial", 13.5));
        detail1.setStyle("-fx-text-fill: #170b23;");

        Label detail2 = new Label("📁  Format: " + format);
        detail2.setFont(Font.font("Arial", 13.5));
        detail2.setStyle("-fx-text-fill: #170b23;");

        Label detail3 = new Label("📅  Generated: " + timestamp);
        detail3.setFont(Font.font("Arial", 13.5));
        detail3.setStyle("-fx-text-fill: #170b23;");

        Label detail4 = new Label("💾  Location: Downloads folder");
        detail4.setFont(Font.font("Arial", 13.5));
        detail4.setStyle("-fx-text-fill: #170b23;");

        detailsCard.getChildren().addAll(detail1, detail2, detail3, detail4);

        // Success message
        Label successMsg = new Label("✓ The file will be downloaded shortly.");
        successMsg.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        successMsg.setStyle("-fx-text-fill: #00796b;");

        // OK Button
        HBox btnRow = new HBox();
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button okBtn = new Button("Done");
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

        formBox.getChildren().addAll(headerRow, iconRow, detailsCard, successMsg, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        addOverlay(overlay);
    }
}
