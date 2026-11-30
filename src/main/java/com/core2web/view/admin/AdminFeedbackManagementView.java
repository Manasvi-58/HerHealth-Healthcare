package com.core2web.view.admin;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.core2web.view.ScreenSize;

public class AdminFeedbackManagementView {

    private Runnable backCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    // Filter State
    private String selectedTab = "All Feedback";
    private List<Button> tabButtons = new ArrayList<>();
    private VBox feedbackCardsContainer;

    // Stat Labels (dynamic update)
    private Label averageRatingLabel;
    private Label openComplaintsLabel;
    private Label resolvedLabel;
    private Label reviewsCountLabel;

    // Feedback Data
    private List<FeedbackData> feedbackList = new ArrayList<>();

    public AdminFeedbackManagementView() {
        initSampleData();
    }

    private void initSampleData() {
        feedbackList.add(new FeedbackData("Sanika Patil", "Patient", "Dr. Neha Kulkarni",
                "Very supportive consultation for PCOS care plan.", 5.0, "Resolved"));

        feedbackList.add(new FeedbackData("Aditi Sharma", "Patient", "Sahyadri Care",
                "Long waiting time at the reception desk.", 3.0, "Open"));

        feedbackList.add(new FeedbackData("Dr. Ayesha Khan", "Doctor", "Platform",
                "Appointment slots should allow bulk edits.", 4.0, "Open"));

        feedbackList.add(new FeedbackData("City Mother & Child", "Hospital", "Platform",
                "Bed availability sync delay of a few minutes.", 4.0, "In Review"));

        feedbackList.add(new FeedbackData("Meera Joshi", "Patient", "Wellness Multispeciality",
                "Reports were shared late.", 2.0, "Open"));

        feedbackList.add(new FeedbackData("Dr. Rupali Shinde", "Doctor", "Platform",
                "Great platform for consultations.", 4.5, "Open"));
    }

    public Scene getFeedbackManagementScene(Runnable callBackAction) {
        this.backCallback = callBackAction;

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        sidebarContainer = AdminDashboardView.createSidebar("Feedback Management", mainRoot);
        mainRoot.setLeft(sidebarContainer);

        VBox rightContainer = new VBox();
        rightContainer.setStyle("-fx-background-color: #f8dbe3;");

       HBox topBar = AdminDashboardView.createTopBar(() -> {
    if (mainRoot.getLeft() != null)
        mainRoot.setLeft(null);
    else
        mainRoot.setLeft(sidebarContainer);
}, mainRoot);  // ✅ mainRoot pass kela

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
            createStatsGrid(),
            createFilterTabs(),
            createFeedbackCardsSection());

    ScrollPane scrollPane = new ScrollPane(contentBox);
    scrollPane.setFitToWidth(true);
    // ✅ FIXED: Hide scrollbars
    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

    // ✅ Hide scrollbar visually but keep scrolling functionality
    scrollPane.skinProperty().addListener((obs, oldSkin, newSkin) -> {
        for (javafx.scene.Node node : scrollPane.lookupAll(".scroll-bar")) {
            node.setStyle("-fx-opacity: 0; -fx-pref-width: 0; -fx-pref-height: 0;");
        }
    });

    return scrollPane;
}
    // ── Page Header ──
    private VBox createHeaderSection() {
        VBox header = new VBox(6);

        Label title = new Label("Feedback Management");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");

        Label subtitle = new Label("Ratings and complaints from patients, doctors and hospitals.");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");
        subtitle.setWrapText(true);

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private GridPane createStatsGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);

        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(33.33);
        grid.getColumnConstraints().addAll(c, c, c);

        double avgRating = feedbackList.stream().mapToDouble(f -> f.rating).average().orElse(0.0);
        long open = feedbackList.stream().filter(f -> f.status.equals("Open") || f.status.equals("In Review")).count();
        long resolved = feedbackList.stream().filter(f -> f.status.equals("Resolved")).count();

        averageRatingLabel = new Label(String.format("%.1f", avgRating));
        openComplaintsLabel = new Label(String.valueOf(open));
        resolvedLabel = new Label(String.valueOf(resolved));
        reviewsCountLabel = new Label(feedbackList.size() + " reviews");

        grid.add(createRatingStatCard("AVERAGE\nRATING", averageRatingLabel, reviewsCountLabel, "⭐", "#fdf0d5",
                "#a56a1a"), 0, 0);
        grid.add(createStatCard("OPEN\nCOMPLAINTS", openComplaintsLabel, "✓✓", "#fdecee", "#d32f2f"), 1, 0);
        grid.add(createStatCard("RESOLVED", resolvedLabel, "✓✓", "#e0f2f1", "#00796b"), 2, 0);

        return grid;
    }

    // ── Rating Stat Card (with sub-label) ──
    private HBox createRatingStatCard(String title, Label valueLabel, Label subLabel, String icon, String iconBg,
            String iconColor) {
        HBox card = new HBox();
        card.setPadding(new Insets(20, 22, 20, 22));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefHeight(125);
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 8, 0, 0, 3);
                """);

        VBox textBox = new VBox(6);
        textBox.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        titleLabel.setStyle("-fx-text-fill: #855065;");
        titleLabel.setWrapText(true);

        valueLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 32));
        valueLabel.setStyle("-fx-text-fill: #170b23;");

        subLabel.setFont(Font.font("Arial", 13));
        subLabel.setStyle("-fx-text-fill: #855065;");

        textBox.getChildren().addAll(titleLabel, valueLabel, subLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(45, 45);
        iconCircle.setMaxSize(45, 45);
        iconCircle.setStyle("-fx-background-color: " + iconBg + "; -fx-background-radius: 50%;");

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        iconLabel.setStyle("-fx-text-fill: " + iconColor + ";");

        iconCircle.getChildren().add(iconLabel);

        card.getChildren().addAll(textBox, spacer, iconCircle);
        return card;
    }

    // ── Simple Stat Card (No sub-label) ──
    private HBox createStatCard(String title, Label valueLabel, String icon, String iconBg, String iconColor) {
        HBox card = new HBox();
        card.setPadding(new Insets(20, 22, 20, 22));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefHeight(125);
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 8, 0, 0, 3);
                """);

        VBox textBox = new VBox(8);
        textBox.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        titleLabel.setStyle("-fx-text-fill: #855065;");
        titleLabel.setWrapText(true);

        valueLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 32));
        valueLabel.setStyle("-fx-text-fill: #170b23;");

        textBox.getChildren().addAll(titleLabel, valueLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(45, 45);
        iconCircle.setMaxSize(45, 45);
        iconCircle.setStyle("-fx-background-color: " + iconBg + "; -fx-background-radius: 50%;");

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        iconLabel.setStyle("-fx-text-fill: " + iconColor + ";");

        iconCircle.getChildren().add(iconLabel);

        card.getChildren().addAll(textBox, spacer, iconCircle);
        return card;
    }

    private HBox createFilterTabs() {
        HBox tabsContainer = new HBox(0);
        tabsContainer.setAlignment(Pos.CENTER_LEFT);
        tabsContainer.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 15;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 15;
                    -fx-border-width: 1;
                    -fx-padding: 4;
                """);
        tabsContainer.setMaxWidth(Region.USE_PREF_SIZE);

        String[] tabs = { "All Feedback", "Patient Feedback", "Doctor Feedback", "Hospital Feedback" };
        tabButtons.clear();

        for (String tabName : tabs) {
            Button tab = new Button(tabName);
            tab.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
            tab.setPadding(new Insets(9, 22, 9, 22));

            if (tabName.equals(selectedTab)) {
                tab.setStyle("""
                            -fx-background-color: #ffffff;
                            -fx-text-fill: #170b23;
                            -fx-background-radius: 12;
                            -fx-cursor: hand;
                            -fx-font-weight: bold;
                            -fx-border-color: #f3c2cd;
                            -fx-border-radius: 12;
                            -fx-border-width: 1;
                        """);
            } else {
                tab.setStyle("""
                            -fx-background-color: transparent;
                            -fx-text-fill: #855065;
                            -fx-background-radius: 12;
                            -fx-cursor: hand;
                        """);
            }

            tab.setOnAction(e -> {
                selectedTab = tabName;
                updateTabStyles();
                renderFeedbackCards();
            });

            tabButtons.add(tab);
            tabsContainer.getChildren().add(tab);
        }

        return tabsContainer;
    }

    private void updateTabStyles() {
        for (Button btn : tabButtons) {
            if (btn.getText().equals(selectedTab)) {
                btn.setStyle("""
                            -fx-background-color: #ffffff;
                            -fx-text-fill: #170b23;
                            -fx-background-radius: 12;
                            -fx-cursor: hand;
                            -fx-font-weight: bold;
                            -fx-border-color: #f3c2cd;
                            -fx-border-radius: 12;
                            -fx-border-width: 1;
                        """);
            } else {
                btn.setStyle("""
                            -fx-background-color: transparent;
                            -fx-text-fill: #855065;
                            -fx-background-radius: 12;
                            -fx-cursor: hand;
                        """);
            }
        }
    }

    private VBox createFeedbackCardsSection() {
        feedbackCardsContainer = new VBox(16);
        renderFeedbackCards();
        return feedbackCardsContainer;
    }

    private void renderFeedbackCards() {
        if (feedbackCardsContainer == null)
            return;
        feedbackCardsContainer.getChildren().clear();

        List<FeedbackData> filtered = feedbackList.stream()
                .filter(f -> {
                    if (selectedTab.equals("All Feedback"))
                        return true;
                    if (selectedTab.equals("Patient Feedback"))
                        return f.role.equals("Patient");
                    if (selectedTab.equals("Doctor Feedback"))
                        return f.role.equals("Doctor");
                    if (selectedTab.equals("Hospital Feedback"))
                        return f.role.equals("Hospital");
                    return true;
                })
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            VBox emptyBox = new VBox();
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(50));
            emptyBox.setStyle("""
                        -fx-background-color: #ffffff;
                        -fx-background-radius: 18;
                        -fx-border-color: #f3c2cd;
                        -fx-border-radius: 18;
                        -fx-border-width: 1;
                    """);

            Label emptyText = new Label("No feedback found for this filter.");
            emptyText.setFont(Font.font("Arial", 14));
            emptyText.setStyle("-fx-text-fill: #855065;");
            emptyBox.getChildren().add(emptyText);
            feedbackCardsContainer.getChildren().add(emptyBox);
            return;
        }

        for (FeedbackData feedback : filtered) {
            feedbackCardsContainer.getChildren().add(createFeedbackCard(feedback));
        }
    }

    // ── Individual Feedback Card ──
    private VBox createFeedbackCard(FeedbackData feedback) {
        VBox card = new VBox(14);
        card.setPadding(new Insets(20, 22, 20, 22));
        card.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 18;
                    -fx-border-color: #f3c2cd;
                    -fx-border-radius: 18;
                    -fx-border-width: 1;
                    -fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);
                """);

        // ── Top Row: Name + Role Badge + Status Badge + Star Rating ──
        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox infoBox = new VBox(6);

        HBox nameRow = new HBox(10);
        nameRow.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(feedback.name);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Label roleBadge = new Label(feedback.role);
        roleBadge.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        roleBadge.setPadding(new Insets(4, 12, 4, 12));
        roleBadge.setStyle(getRoleBadgeStyle(feedback.role));

        Label statusBadge = new Label(feedback.status);
        statusBadge.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        statusBadge.setPadding(new Insets(4, 12, 4, 12));
        statusBadge.setStyle(getStatusBadgeStyle(feedback.status));

        nameRow.getChildren().addAll(nameLabel, roleBadge, statusBadge);

        Label aboutLabel = new Label("About: " + feedback.about);
        aboutLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
        aboutLabel.setStyle("-fx-text-fill: #855065;");

        infoBox.getChildren().addAll(nameRow, aboutLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Star Rating
        HBox ratingBox = new HBox(6);
        ratingBox.setAlignment(Pos.CENTER_RIGHT);

        Label starIcon = new Label("⭐");
        starIcon.setFont(Font.font("Arial", 16));

        Label ratingLabel = new Label(String.format("%.1f", feedback.rating));
        ratingLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        ratingLabel.setStyle("-fx-text-fill: #170b23;");

        ratingBox.getChildren().addAll(starIcon, ratingLabel);

        topRow.getChildren().addAll(infoBox, spacer, ratingBox);

        // ── Bottom Row: Feedback Text + Resolve Button ──
        HBox bottomRow = new HBox(15);
        bottomRow.setAlignment(Pos.CENTER_LEFT);

        Label feedbackText = new Label(feedback.text);
        feedbackText.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        feedbackText.setStyle("-fx-text-fill: #613045;");
        feedbackText.setWrapText(true);
        HBox.setHgrow(feedbackText, Priority.ALWAYS);

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        if (!feedback.status.equalsIgnoreCase("Resolved")) {
            Button resolveBtn = createResolveButton(feedback);
            bottomRow.getChildren().addAll(feedbackText, bottomSpacer, resolveBtn);
        } else {
            bottomRow.getChildren().addAll(feedbackText);
        }

        card.getChildren().addAll(topRow, bottomRow);
        return card;
    }

    // ── Resolve Button ──
    private Button createResolveButton(FeedbackData feedback) {
        Button btn = new Button("✓✓  Resolve");
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        btn.setPadding(new Insets(9, 22, 9, 22));

        // Special styling for "In Review" status
        boolean isInReview = feedback.status.equalsIgnoreCase("In Review");

        if (isInReview) {
            btn.setStyle("""
                        -fx-background-color: #d0f0ec;
                        -fx-text-fill: #00796b;
                        -fx-background-radius: 25;
                        -fx-border-color: transparent;
                        -fx-cursor: hand;
                    """);
            btn.setOnMouseEntered(e -> btn.setStyle("""
                        -fx-background-color: #b2e5df;
                        -fx-text-fill: #00796b;
                        -fx-background-radius: 25;
                        -fx-border-color: transparent;
                        -fx-cursor: hand;
                    """));
            btn.setOnMouseExited(e -> btn.setStyle("""
                        -fx-background-color: #d0f0ec;
                        -fx-text-fill: #00796b;
                        -fx-background-radius: 25;
                        -fx-border-color: transparent;
                        -fx-cursor: hand;
                    """));
        } else {
            btn.setStyle("""
                        -fx-background-color: #ffffff;
                        -fx-text-fill: #170b23;
                        -fx-background-radius: 25;
                        -fx-border-color: #f3c2cd;
                        -fx-border-radius: 25;
                        -fx-border-width: 1;
                        -fx-cursor: hand;
                    """);
            btn.setOnMouseEntered(e -> btn.setStyle("""
                        -fx-background-color: #fef5f8;
                        -fx-text-fill: #b7135b;
                        -fx-background-radius: 25;
                        -fx-border-color: #b7135b;
                        -fx-border-radius: 25;
                        -fx-border-width: 1;
                        -fx-cursor: hand;
                    """));
            btn.setOnMouseExited(e -> btn.setStyle("""
                        -fx-background-color: #ffffff;
                        -fx-text-fill: #170b23;
                        -fx-background-radius: 25;
                        -fx-border-color: #f3c2cd;
                        -fx-border-radius: 25;
                        -fx-border-width: 1;
                        -fx-cursor: hand;
                    """));
        }

        btn.setOnAction(e -> {
            feedback.status = "Resolved";
            updateStats();
            renderFeedbackCards();
        });

        return btn;
    }

    private String getRoleBadgeStyle(String role) {
        return switch (role) {
            case "Patient" -> "-fx-background-color: #fdeef4; -fx-text-fill: #b7135b; -fx-background-radius: 15;";
            case "Doctor" -> "-fx-background-color: #fdeef4; -fx-text-fill: #b7135b; -fx-background-radius: 15;";
            case "Hospital" -> "-fx-background-color: #f3e5f5; -fx-text-fill: #7b1fa2; -fx-background-radius: 15;";
            default -> "-fx-background-color: #f5f5f5; -fx-text-fill: #757575; -fx-background-radius: 15;";
        };
    }

    private String getStatusBadgeStyle(String status) {
        return switch (status) {
            case "Resolved" -> "-fx-background-color: #e0f2f1; -fx-text-fill: #00796b; -fx-background-radius: 15;";
            case "Open" -> "-fx-background-color: #b2ebf2; -fx-text-fill: #00838f; -fx-background-radius: 15;";
            case "In Review" -> "-fx-background-color: #b2ebf2; -fx-text-fill: #00838f; -fx-background-radius: 15;";
            default -> "-fx-background-color: #f5f5f5; -fx-text-fill: #757575; -fx-background-radius: 15;";
        };
    }

    // ── Update Stats Dynamically ──
    private void updateStats() {
        double avg = feedbackList.stream().mapToDouble(f -> f.rating).average().orElse(0.0);
        long open = feedbackList.stream().filter(f -> f.status.equals("Open") || f.status.equals("In Review")).count();
        long resolved = feedbackList.stream().filter(f -> f.status.equals("Resolved")).count();

        if (averageRatingLabel != null)
            averageRatingLabel.setText(String.format("%.1f", avg));
        if (openComplaintsLabel != null)
            openComplaintsLabel.setText(String.valueOf(open));
        if (resolvedLabel != null)
            resolvedLabel.setText(String.valueOf(resolved));
        if (reviewsCountLabel != null)
            reviewsCountLabel.setText(feedbackList.size() + " reviews");
    }

    private static class FeedbackData {
        String name;
        String role;
        String about;
        String text;
        double rating;
        String status;

        public FeedbackData(String name, String role, String about, String text, double rating, String status) {
            this.name = name;
            this.role = role;
            this.about = about;
            this.text = text;
            this.rating = rating;
            this.status = status;
        }
    }
}
