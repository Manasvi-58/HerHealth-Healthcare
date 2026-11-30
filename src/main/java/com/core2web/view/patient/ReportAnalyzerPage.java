
package com.core2web.view.patient;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import java.io.File;
import java.util.List;
import com.core2web.services.ai_services.AIReportService;
import com.core2web.services.ai_services.AIReportService.AbnormalValue;
import com.core2web.services.ai_services.AIReportService.HealthInsight;
import com.core2web.services.ai_services.AIReportService.MedicalTerm;
import com.core2web.services.ai_services.AIReportService.ReportAnalysis;

public class ReportAnalyzerPage {

    // ============ NEW COLOR THEME ============
    private final String PRIMARY_PINK = "#b7135b";
    private final String DARK_BG = "#3d1f2b";
    private final String LIGHT_BG = "#f8dbe3";
    private final String CARD_BG = "#FFFFFF";
    private final String SIDEBAR_BG = "#3d1f2b";
    private final String TEXT_DARK = "#170b23";
    private final String SECTION_HEADER = "#855065";

    // Supporting colors (derived from theme)
    private final String TEXT_BODY = "#3D2A2E";
    private final String BORDER_COLOR = "#F1D7DC";
    private final String LIGHT_PINK = "#FBE5E8";
    private final String ACCENT_DARK = "#b7135b";
    private final String TAKEN_GREEN = "#27AE60";
    private final String SOS_RED = "#C0392B";
    private final String WARNING_ORANGE = "#F39C12";

    private final String CARD_STYLE =
        "-fx-background-color: #FFFFFF; -fx-background-radius: 18;" +
        "-fx-border-color: #F1D7DC; -fx-border-width: 1.5; -fx-border-radius: 18;" +
        "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.08), 15, 0.1, 0, 4);";

    private Runnable backCallback;

    // Dynamic UI containers
    private VBox reportsListBox;
    private VBox abnormalValuesBox;
    private Label abnormalCountBadge;
    private Label reportsCountBadge;
    private GridPane medicalTermsGrid;
    private VBox healthInsightsBox;
    private VBox mainContent;

    // Loading indicator
    private VBox loadingOverlay;

    public ReportAnalyzerPage(Runnable backCallback) {
        this.backCallback = backCallback;
    }

    public VBox getPage() {
        mainContent = new VBox(25);
        mainContent.setPadding(new Insets(35, 40, 40, 40));
        mainContent.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        mainContent.setFillWidth(true);

        mainContent.getChildren().add(createHeader());

        // Upload section
        mainContent.getChildren().add(createUploadSection());

        // Reports + Abnormal values row
        HBox middleRow = new HBox(20);
        middleRow.setFillHeight(true);

        VBox reportsBox = createReportsListCard();
        HBox.setHgrow(reportsBox, Priority.ALWAYS);

        VBox abnormalBox = createAbnormalValuesCard();
        HBox.setHgrow(abnormalBox, Priority.ALWAYS);

        middleRow.getChildren().addAll(reportsBox, abnormalBox);
        mainContent.getChildren().add(middleRow);

        // Medical terms card
        mainContent.getChildren().add(createMedicalTermsCard());

        // Health insights card
        mainContent.getChildren().add(createHealthInsightsCard());

        // Footer disclaimer
        mainContent.getChildren().add(createDisclaimer());

        refreshAllSections();

        return mainContent;
    }

    // ============ HEADER (BACK BUTTON REMOVED) ============
    private HBox createHeader() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);
        Label title = new Label("Medical Report Analyzer");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("Upload any report — AI extracts parameters, flags abnormalities and explains in plain language.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");
        sub.setWrapText(true);
        titleBox.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button exportBtn = new Button("📥 Export All");
        exportBtn.setStyle(
            "-fx-background-color: white; -fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 25; -fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-radius: 25; -fx-padding: 10 20; -fx-cursor: hand;"
        );
        exportBtn.setOnAction(e -> {
            List<ReportAnalysis> reports = AIReportService.getStoredReports();
            if (reports.isEmpty()) {
                showAlert("Export", "No reports to export. Upload a report first.", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Export", "Exporting " + reports.size() + " reports...", Alert.AlertType.INFORMATION);
            }
        });

        header.getChildren().addAll(titleBox, spacer, exportBtn);
        return header;
    }

    // ============ UPLOAD SECTION ============
    private VBox createUploadSection() {
        VBox card = new VBox(15);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(30));
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Upload a report");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label sub = new Label("Blood, thyroid, ultrasound, prescription or bill. (PDF, JPG, PNG — max 20MB)");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");

        // Drop zone
        VBox dropZone = new VBox(15);
        dropZone.setAlignment(Pos.CENTER);
        dropZone.setPadding(new Insets(50));
        dropZone.setMinHeight(220);
        dropZone.setMaxWidth(Double.MAX_VALUE);
        dropZone.setStyle(
            "-fx-background-color: #FDF7F9;" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 2; -fx-border-style: dashed;" +
            "-fx-border-radius: 15;"
        );

        StackPane uploadIcon = new StackPane();
        Circle iconBg = new Circle(30);
        iconBg.setFill(Color.web(LIGHT_PINK));
        Label icon = new Label("☁");
        icon.setStyle("-fx-font-size: 32px; -fx-text-fill: " + PRIMARY_PINK + ";");
        uploadIcon.getChildren().addAll(iconBg, icon);

        Label dropText = new Label("Drop a PDF or image");
        dropText.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label subText = new Label("Stored privately against your record");
        subText.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");

        // Status label for upload progress
        Label statusLabel = new Label("");
        statusLabel.setStyle("-fx-text-fill: " + PRIMARY_PINK + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        statusLabel.setVisible(false);

        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setPrefSize(35, 35);
        progressIndicator.setVisible(false);

        Button chooseBtn = new Button("Choose file");
        chooseBtn.setPrefHeight(45);
        chooseBtn.setPrefWidth(160);
        chooseBtn.setStyle(
            "-fx-background-color: " + PRIMARY_PINK + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-background-radius: 25;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.3), 10, 0, 0, 4);"
        );

        chooseBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Medical Report");
            fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Reports", "*.pdf", "*.jpg", "*.png", "*.jpeg"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
            );

            File selectedFile = fileChooser.showOpenDialog(chooseBtn.getScene().getWindow());
            if (selectedFile != null) {
                // Validate file
                String validationError = AIReportService.validateFile(selectedFile);
                if (validationError != null) {
                    showAlert("Invalid File", validationError, Alert.AlertType.WARNING);
                    return;
                }

                // Show loading state
                chooseBtn.setDisable(true);
                statusLabel.setText("🔄 Analyzing report with AI...");
                statusLabel.setVisible(true);
                progressIndicator.setVisible(true);

                // Call AI service asynchronously
                AIReportService.analyzeReport(selectedFile)
                    .thenAccept(analysis -> {
                        Platform.runLater(() -> {
                            // Hide loading
                            chooseBtn.setDisable(false);
                            progressIndicator.setVisible(false);

                            // Show success
                            statusLabel.setText("✅ Analysis complete — " +
                                analysis.flaggedCount + " values flagged");
                            statusLabel.setStyle(
                                "-fx-text-fill: " + TAKEN_GREEN + ";" +
                                "-fx-font-size: 13px; -fx-font-weight: bold;"
                            );

                            // Refresh all UI sections
                            refreshAllSections();

                            // Show summary alert
                            showAlert("Analysis Complete",
                                "Report: " + analysis.fileName + "\n" +
                                "Type: " + analysis.reportType + "\n" +
                                "Date: " + analysis.reportDate + "\n" +
                                "Summary: " + analysis.summary + "\n" +
                                "Flagged Values: " + analysis.flaggedCount,
                                Alert.AlertType.INFORMATION);
                        });
                    })
                    .exceptionally(ex -> {
                        Platform.runLater(() -> {
                            chooseBtn.setDisable(false);
                            progressIndicator.setVisible(false);
                            statusLabel.setText("❌ Analysis failed. Please try again.");
                            statusLabel.setStyle(
                                "-fx-text-fill: " + SOS_RED + ";" +
                                "-fx-font-size: 13px; -fx-font-weight: bold;"
                            );
                            showAlert("Error",
                                "Failed to analyze report: " + ex.getMessage(),
                                Alert.AlertType.ERROR);
                        });
                        return null;
                    });
            }
        });

        dropZone.getChildren().addAll(uploadIcon, dropText, subText, chooseBtn, progressIndicator, statusLabel);
        card.getChildren().addAll(title, sub, dropZone);
        return card;
    }

    // ============ REPORTS LIST ============
    private VBox createReportsListCard() {
        VBox card = new VBox(15);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(3);
        Label title = new Label("Your reports");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("Most recent first.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        titleBox.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        reportsCountBadge = new Label("0 reports");
        reportsCountBadge.setStyle(
            "-fx-background-color: " + LIGHT_PINK + ";" +
            "-fx-text-fill: " + TEXT_DARK + ";" +
            "-fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-padding: 5 14; -fx-background-radius: 15;"
        );
        header.getChildren().addAll(titleBox, spacer, reportsCountBadge);

        reportsListBox = new VBox(10);

        // Empty state
        Label emptyLabel = new Label("No reports uploaded yet. Upload your first report above.");
        emptyLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        emptyLabel.setWrapText(true);
        reportsListBox.getChildren().add(emptyLabel);

        card.getChildren().addAll(header, reportsListBox);
        return card;
    }

    private void refreshReportsList() {
        if (reportsListBox == null) return;
        reportsListBox.getChildren().clear();

        List<ReportAnalysis> reports = AIReportService.getStoredReports();

        if (reports.isEmpty()) {
            Label emptyLabel = new Label("No reports uploaded yet. Upload your first report above.");
            emptyLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
            emptyLabel.setWrapText(true);
            reportsListBox.getChildren().add(emptyLabel);
        } else {
            for (ReportAnalysis report : reports) {
                reportsListBox.getChildren().add(createReportItem(report));
            }
        }

        if (reportsCountBadge != null) {
            reportsCountBadge.setText(reports.size() + " reports");
        }
    }

    private HBox createReportItem(ReportAnalysis report) {
        HBox item = new HBox(12);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(15));
        item.setStyle(
            "-fx-background-color: #FDF7F9;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 1; -fx-border-radius: 12;"
        );
        item.setCursor(Cursor.HAND);

        Label icon = new Label("📄");
        icon.setStyle("-fx-font-size: 20px;");

        VBox infoBox = new VBox(3);
        HBox.setHgrow(infoBox, Priority.ALWAYS);
        Label nameLabel = new Label(report.fileName);
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label detailsLabel = new Label(report.reportType + " · " + report.reportDate);
        detailsLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 12px;");
        infoBox.getChildren().addAll(nameLabel, detailsLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        String statusText;
        String badgeColor;
        String badgeBg;
        if (report.flaggedCount > 0) {
            statusText = report.flaggedCount + " flagged";
            badgeColor = WARNING_ORANGE;
            badgeBg = "#FFF4E5";
        } else {
            statusText = "All normal";
            badgeColor = TAKEN_GREEN;
            badgeBg = "#E8F5E9";
        }

        Label statusBadge = new Label(statusText);
        statusBadge.setStyle(
            "-fx-background-color: " + badgeBg + ";" +
            "-fx-text-fill: " + badgeColor + ";" +
            "-fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-padding: 5 14; -fx-background-radius: 15;"
        );

        item.getChildren().addAll(icon, infoBox, spacer, statusBadge);

        // Click handler - show detailed analysis
        item.setOnMouseClicked(e -> {
            StringBuilder details = new StringBuilder();
            details.append("📋 Report: ").append(report.fileName).append("\n");
            details.append("📁 Type: ").append(report.reportType).append("\n");
            details.append("📅 Date: ").append(report.reportDate).append("\n");
            details.append("📝 Summary: ").append(report.summary).append("\n\n");

            if (!report.abnormalValues.isEmpty()) {
                details.append("⚠ Abnormal Values:\n");
                for (AbnormalValue av : report.abnormalValues) {
                    details.append("  • ").append(av.parameterName)
                           .append(": ").append(av.actualValue)
                           .append(" (Ref: ").append(av.referenceRange).append(")")
                           .append(" [").append(av.direction).append("]\n");
                }
            }

            showAlert("Report Details", details.toString(), Alert.AlertType.INFORMATION);
        });

        // Hover effect
        item.setOnMouseEntered(e -> item.setStyle(
            "-fx-background-color: " + LIGHT_PINK + ";" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + PRIMARY_PINK + ";" +
            "-fx-border-width: 1; -fx-border-radius: 12;" +
            "-fx-cursor: hand;"
        ));
        item.setOnMouseExited(e -> item.setStyle(
            "-fx-background-color: #FDF7F9;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 1; -fx-border-radius: 12;" +
            "-fx-cursor: hand;"
        ));

        return item;
    }

    // ============ ABNORMAL VALUES ============
    private VBox createAbnormalValuesCard() {
        VBox card = new VBox(15);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(3);
        Label title = new Label("Abnormal values detected");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("Across your uploaded reports.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        titleBox.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        abnormalCountBadge = new Label("0 flagged");
        abnormalCountBadge.setStyle(
            "-fx-background-color: #FFEBEE;" +
            "-fx-text-fill: " + SOS_RED + ";" +
            "-fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-padding: 5 14; -fx-background-radius: 15;"
        );
        header.getChildren().addAll(titleBox, spacer, abnormalCountBadge);

        abnormalValuesBox = new VBox(10);

        Label emptyLabel = new Label("No abnormal values detected yet.");
        emptyLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        abnormalValuesBox.getChildren().add(emptyLabel);

        card.getChildren().addAll(header, abnormalValuesBox);
        return card;
    }

    private void refreshAbnormalValues() {
        if (abnormalValuesBox == null) return;
        abnormalValuesBox.getChildren().clear();

        List<AbnormalValue> values = AIReportService.getAllAbnormalValues();

        if (values.isEmpty()) {
            Label emptyLabel = new Label("No abnormal values detected yet.");
            emptyLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
            abnormalValuesBox.getChildren().add(emptyLabel);
        } else {
            for (AbnormalValue av : values) {
                abnormalValuesBox.getChildren().add(createAbnormalValueItem(av));
            }
        }

        if (abnormalCountBadge != null) {
            int count = AIReportService.getTotalFlaggedCount();
            abnormalCountBadge.setText(count + " flagged");
        }
    }

    private HBox createAbnormalValueItem(AbnormalValue av) {
        HBox item = new HBox(10);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(12, 15, 12, 15));
        item.setStyle(
            "-fx-background-color: #FDF7F9;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 1; -fx-border-radius: 10;"
        );

        // Direction arrow
        String arrow = av.direction.equals("HIGH") ? "↑" : "↓";
        Label dirLabel = new Label(arrow);
        dirLabel.setStyle(
            "-fx-font-size: 16px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + (av.direction.equals("HIGH") ? SOS_RED : WARNING_ORANGE) + ";"
        );

        VBox infoBox = new VBox(3);
        HBox.setHgrow(infoBox, Priority.ALWAYS);
        Label nameLabel = new Label(av.parameterName);
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label refLabel = new Label("Reference: " + av.referenceRange);
        refLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px;");
        infoBox.getChildren().addAll(nameLabel, refLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label valueLabel = new Label(av.actualValue);
        String color = av.isAbnormal ? WARNING_ORANGE : TAKEN_GREEN;
        String bg = av.isAbnormal ? "#FFF4E5" : "#E8F5E9";
        valueLabel.setStyle(
            "-fx-background-color: " + bg + ";" +
            "-fx-text-fill: " + color + ";" +
            "-fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-padding: 6 14; -fx-background-radius: 12;"
        );

        item.getChildren().addAll(dirLabel, infoBox, spacer, valueLabel);
        return item;
    }

    // ============ MEDICAL TERMS ============
    private VBox createMedicalTermsCard() {
        VBox card = new VBox(15);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("Medical terms in simple language");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        medicalTermsGrid = new GridPane();
        medicalTermsGrid.setHgap(20);
        medicalTermsGrid.setVgap(15);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        medicalTermsGrid.getColumnConstraints().addAll(c1, c2);

        Label emptyLabel = new Label("Upload a report to see medical terms explained simply.");
        emptyLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        medicalTermsGrid.add(emptyLabel, 0, 0, 2, 1);

        card.getChildren().addAll(title, medicalTermsGrid);
        return card;
    }

    private void refreshMedicalTerms() {
        if (medicalTermsGrid == null) return;
        medicalTermsGrid.getChildren().clear();

        List<MedicalTerm> terms = AIReportService.getAllMedicalTerms();

        if (terms.isEmpty()) {
            Label emptyLabel = new Label("Upload a report to see medical terms explained simply.");
            emptyLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
            medicalTermsGrid.add(emptyLabel, 0, 0, 2, 1);
        } else {
            int col = 0, row = 0;
            for (MedicalTerm term : terms) {
                medicalTermsGrid.add(createTermCard(term.term, term.explanation), col, row);
                col++;
                if (col > 1) {
                    col = 0;
                    row++;
                }
            }
        }
    }

    private VBox createTermCard(String term, String explanation) {
        VBox termBox = new VBox(8);
        termBox.setPadding(new Insets(15));
        termBox.setStyle(
            "-fx-background-color: #FDF7F9;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 1; -fx-border-radius: 12;"
        );
        termBox.setMaxWidth(Double.MAX_VALUE);

        Label termLabel = new Label(term);
        termLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY_PINK + ";");

        Label expLabel = new Label(explanation);
        expLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px;");
        expLabel.setWrapText(true);

        termBox.getChildren().addAll(termLabel, expLabel);
        return termBox;
    }

    // ============ HEALTH INSIGHTS ============
    private VBox createHealthInsightsCard() {
        VBox card = new VBox(15);
        card.setStyle(CARD_STYLE);
        card.setPadding(new Insets(25));
        card.setMaxWidth(Double.MAX_VALUE);

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(3);
        Label title = new Label("💡 Health insights");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label sub = new Label("AI-generated personalized recommendations based on your reports.");
        sub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        titleBox.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label aiTag = new Label("✨ AI Powered");
        aiTag.setStyle(
            "-fx-background-color: #E8F5E9;" +
            "-fx-text-fill: " + TAKEN_GREEN + ";" +
            "-fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-padding: 5 14; -fx-background-radius: 15;"
        );
        header.getChildren().addAll(titleBox, spacer, aiTag);

        healthInsightsBox = new VBox(10);

        Label emptyLabel = new Label("Upload a report to receive personalized health insights.");
        emptyLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        healthInsightsBox.getChildren().add(emptyLabel);

        card.getChildren().addAll(header, healthInsightsBox);
        return card;
    }

    private void refreshHealthInsights() {
        if (healthInsightsBox == null) return;
        healthInsightsBox.getChildren().clear();

        List<HealthInsight> insights = AIReportService.getAllHealthInsights();

        if (insights.isEmpty()) {
            Label emptyLabel = new Label("Upload a report to receive personalized health insights.");
            emptyLabel.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
            healthInsightsBox.getChildren().add(emptyLabel);
        } else {
            for (HealthInsight insight : insights) {
                healthInsightsBox.getChildren().add(createInsightItem(insight));
            }
        }
    }

    private VBox createInsightItem(HealthInsight insight) {
        VBox item = new VBox(8);
        item.setPadding(new Insets(15));
        item.setStyle(
            "-fx-background-color: #FDF7F9;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + BORDER_COLOR + ";" +
            "-fx-border-width: 1; -fx-border-radius: 12;"
        );

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label titleLabel = new Label(insight.emoji + " " + insight.title);
        titleLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        String priorityColor;
        switch (insight.priority) {
            case "High Priority": priorityColor = SOS_RED; break;
            case "Medium Priority": priorityColor = WARNING_ORANGE; break;
            default: priorityColor = TAKEN_GREEN; break;
        }

        Label priorityBadge = new Label(insight.priority);
        priorityBadge.setStyle(
            "-fx-background-color: " + priorityColor + "22;" +
            "-fx-text-fill: " + priorityColor + ";" +
            "-fx-font-size: 10px; -fx-font-weight: bold;" +
            "-fx-padding: 4 12; -fx-background-radius: 12;"
        );
        topRow.getChildren().addAll(titleLabel, sp, priorityBadge);

        Label descLabel = new Label(insight.description);
        descLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px;");
        descLabel.setWrapText(true);

        item.getChildren().addAll(topRow, descLabel);
        return item;
    }

    // ============ DISCLAIMER ============
    private HBox createDisclaimer() {
        HBox disclaimer = new HBox(10);
        disclaimer.setAlignment(Pos.CENTER_LEFT);
        disclaimer.setPadding(new Insets(15));
        disclaimer.setStyle(
            "-fx-background-color: #FFF4E5;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #F5D5A0;" +
            "-fx-border-width: 1; -fx-border-radius: 12;"
        );
        Label warnIcon = new Label("⚠");
        warnIcon.setStyle("-fx-font-size: 18px;");
        Label warnText = new Label("AI report analysis assists understanding only. Always review findings with your doctor before taking action.");
        warnText.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        warnText.setWrapText(true);
        disclaimer.getChildren().addAll(warnIcon, warnText);
        return disclaimer;
    }

    // ============ REFRESH ALL SECTIONS ============
    private void refreshAllSections() {
        refreshReportsList();
        refreshAbnormalValues();
        refreshMedicalTerms();
        refreshHealthInsights();
    }

    // ============ HELPER ============
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
