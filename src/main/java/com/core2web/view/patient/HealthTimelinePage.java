
package com.core2web.view.patient;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import com.core2web.controller.patient.TimelineController;
import com.core2web.model.patient.TimelineEventDB;
import com.core2web.model.user.UserSession;

public class HealthTimelinePage {

    private static final String PAGE_BG = "#f8dbe3";
    private static final String CARD_BG = "#FFFFFF";
    private static final String INNER_CARD_BG = "#fdf2f5";
    private static final String LIGHT_PINK = "#fdecee";
    private static final String TEXT_DARK = "#170b23";
    private static final String TEXT_MUTED = "#855065";
    private static final String PRIMARY_DARK = "#3d1f2b";
    private static final String ACCENT_PINK = "#b7135b";
    private static final String BORDER_COLOR = "#f3c2cd";
    private static final String CHIP_BG = "#FDF7F9";

    private static final String LAB_BG = "#e0f2f1";
    private static final String LAB_TEXT = "#00796b";
    private static final String CONSULT_BG = "#ede7f6";
    private static final String CONSULT_TEXT = "#4527a0";
    private static final String MED_BG = "#f3e5f5";
    private static final String MED_TEXT = "#7b1fa2";
    private static final String CYCLE_BG = "#fdecee";
    private static final String CYCLE_TEXT = "#b7135b";
    private static final String DIAG_BG = "#fdecee";
    private static final String DIAG_TEXT = "#d32f2f";
    private static final String VACC_BG = "#fff3e0";
    private static final String VACC_TEXT = "#e65100";

    private final Runnable backToDashboard;
    private final List<TimelineEvent> allEvents = new ArrayList<>();
    private final List<Button> filterButtons = new ArrayList<>();
    private String activeFilter = "All";
    private VBox timelineList;
    private Label eventCountLabel;

    private final TimelineController timelineController = new TimelineController();
    private String currentUserEmail = "";

    public HealthTimelinePage(Runnable backToDashboard) {
        this(backToDashboard, UserSession.getEmail());
    }

    public HealthTimelinePage(Runnable backToDashboard, String userEmail) {
        this.backToDashboard = backToDashboard;
        loadCurrentUserEmail(userEmail);
    }

    private void loadCurrentUserEmail(String passedEmail) {
        try {
            if (passedEmail != null && !passedEmail.trim().isEmpty()) {
                currentUserEmail = passedEmail.trim().toLowerCase();
            } else if (UserSession.getEmail() != null && !UserSession.getEmail().trim().isEmpty()) {
                currentUserEmail = UserSession.getEmail().trim().toLowerCase();
            } else {
                currentUserEmail = "";
            }
            System.out.println("👤 Timeline page initialized for user: [" + currentUserEmail + "]");
        } catch (Exception e) {
            System.out.println("⚠️ Could not load user email: " + e.getMessage());
            currentUserEmail = "";
        }
    }

    public VBox getView() {
        if (currentUserEmail == null || currentUserEmail.isEmpty()) {
            loadCurrentUserEmail(UserSession.getEmail());
        }

        VBox page = new VBox(20);
        page.setPadding(new Insets(35, 40, 40, 40));
        page.setFillWidth(true);
        page.setMaxWidth(Double.MAX_VALUE);
        page.setMinWidth(0);
        page.setStyle("-fx-background-color: " + PAGE_BG + ";");
        page.getChildren().add(createHeader());
        page.getChildren().add(createFilterChips());
        page.getChildren().add(createTimelineCard());
        page.getChildren().add(createFooterLabel());

        loadEventsFromFirestore();
        return page;
    }

    private HBox createHeader() {
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane iconCircle = new StackPane();
        Circle bg = new Circle(24);
        bg.setFill(Color.web(LIGHT_PINK));
        Label icon = new Label("🕒");
        icon.setStyle("-fx-font-size: 18px;");
        iconCircle.getChildren().addAll(bg, icon);

        VBox titleBox = new VBox(2);
        Label tag = new Label("MY HEALTH");
        tag.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 11px; -fx-font-weight: bold;");
        Label title = new Label("Health Timeline");
        title.setStyle("-fx-font-family: 'Georgia'; -fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        Label subtitle = new Label("Everything that happened, in order — useful for second opinions and insurance claims.");
        subtitle.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 14px;");
        subtitle.setWrapText(true);
        titleBox.getChildren().addAll(tag, title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addEventBtn = new Button("+  Add Event");
        addEventBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, " + PRIMARY_DARK + ", " + ACCENT_PINK + ");" +
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-padding: 10 22; -fx-background-radius: 22; -fx-cursor: hand;"
        );
        addEventBtn.setOnAction(e -> openAddEventDialog());

        // Back button kadhla, baki UI elements same thevle
        header.getChildren().addAll(iconCircle, titleBox, spacer, addEventBtn);
        return header;
    }

    private void openAddEventDialog() {
        if (currentUserEmail == null || currentUserEmail.isEmpty()) {
            currentUserEmail = UserSession.getEmail() != null ? UserSession.getEmail() : "";
        }
        if (currentUserEmail == null || currentUserEmail.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Not Logged In", "User email not found. Please login again.");
            return;
        }

        Dialog<TimelineEventDB> dialog = new Dialog<>();
        dialog.setTitle("Add Timeline Event");
        dialog.setHeaderText("Add a new event to your Health Timeline");

        ButtonType saveType = new ButtonType("💾  Save Event", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        titleField.setPromptText("e.g. Vitamin D test");
        titleField.setPrefWidth(380);
        titleField.setStyle(getInputStyle());

        TextArea messageArea = new TextArea();
        messageArea.setPromptText("e.g. 25(OH)D — 22 ng/mL (deficient)");
        messageArea.setPrefRowCount(3);
        messageArea.setWrapText(true);
        messageArea.setStyle(getInputStyle());

        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setPrefWidth(380);
        datePicker.setStyle(getInputStyle());

        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Consult", "Medication", "Cycle", "Diagnosis", "Vaccine", "Lab");
        typeCombo.setPromptText("Select timeline type");
        typeCombo.setPrefWidth(380);
        typeCombo.setStyle(getInputStyle());

        grid.add(new Label("Title"), 0, 0);
        grid.add(titleField, 0, 1);
        grid.add(new Label("Message / Description"), 0, 2);
        grid.add(messageArea, 0, 3);
        grid.add(new Label("Date"), 0, 4);
        grid.add(datePicker, 0, 5);
        grid.add(new Label("Timeline Type"), 0, 6);
        grid.add(typeCombo, 0, 7);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(450);

        dialog.setResultConverter(btn -> {
            if (btn == saveType) {
                if (titleField.getText().trim().isEmpty()) {
                    showAlert(Alert.AlertType.WARNING, "Validation", "Please enter a title!");
                    return null;
                }
                if (typeCombo.getValue() == null) {
                    showAlert(Alert.AlertType.WARNING, "Validation", "Please select a timeline type!");
                    return null;
                }
                if (datePicker.getValue() == null) {
                    showAlert(Alert.AlertType.WARNING, "Validation", "Please select a date!");
                    return null;
                }

                String formattedDate = datePicker.getValue()
                        .format(DateTimeFormatter.ofPattern("d MMM yyyy"));

                return new TimelineEventDB(
                    currentUserEmail,
                    titleField.getText().trim(),
                    messageArea.getText().trim(),
                    formattedDate,
                    typeCombo.getValue()
                );
            }
            return null;
        });

        dialog.showAndWait().ifPresent(this::saveEventAsync);
    }

    private String getInputStyle() {
        return "-fx-background-color: " + INNER_CARD_BG + ";" +
               "-fx-border-color: " + BORDER_COLOR + ";" +
               "-fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;" +
               "-fx-padding: 8; -fx-font-size: 13px;";
    }

    private void saveEventAsync(TimelineEventDB event) {
        if (currentUserEmail == null || currentUserEmail.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Not Logged In", "Cannot save event — user email not found!");
            return;
        }

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return timelineController.saveEvent(event);
            }
        };

        task.setOnSucceeded(e -> Platform.runLater(() -> {
            if (Boolean.TRUE.equals(task.getValue())) {
                showAlert(Alert.AlertType.INFORMATION, "Saved", "Timeline event saved successfully!");
                loadEventsFromFirestore();
            } else {
                showAlert(Alert.AlertType.ERROR, "Failed", "Could not save event. Please try again.");
            }
        }));

        task.setOnFailed(e -> Platform.runLater(() ->
                showAlert(Alert.AlertType.ERROR, "Error",
                        "Save failed: " + task.getException().getMessage())));

        Thread t = new Thread(task, "SaveTimelineEvent");
        t.setDaemon(true);
        t.start();
    }

    private void loadEventsFromFirestore() {
        if (currentUserEmail == null || currentUserEmail.isEmpty()) {
            System.out.println("⚠️ Cannot load — no user email");
            return;
        }

        Task<List<TimelineEventDB>> task = new Task<>() {
            @Override
            protected List<TimelineEventDB> call() {
                return timelineController.getEventsByEmail(currentUserEmail);
            }
        };

        task.setOnSucceeded(e -> Platform.runLater(() -> {
            allEvents.clear();
            List<TimelineEventDB> fetched = task.getValue();
            if (fetched != null) {
                for (TimelineEventDB ev : fetched) {
                    allEvents.add(new TimelineEvent(
                        ev.getTitle(),
                        ev.getType(),
                        defaultIconFor(ev.getType()),
                        ev.getMessage(),
                        ev.getDate()
                    ));
                }
            }
            refreshTimeline();
        }));

        task.setOnFailed(e -> Platform.runLater(this::refreshTimeline));

        Thread t = new Thread(task, "LoadTimelineEvents");
        t.setDaemon(true);
        t.start();
    }

    private String defaultIconFor(String type) {
        if (type == null) return "📝";
        switch (type.toLowerCase()) {
            case "lab": return "📄";
            case "consult": return "🩺";
            case "medication": return "💊";
            case "cycle": return "🗓";
            case "diagnosis": return "❤";
            case "vaccine": return "💉";
            default: return "📝";
        }
    }

    private FlowPane createFilterChips() {
        FlowPane chips = new FlowPane(10, 10);
        chips.setAlignment(Pos.CENTER_LEFT);
        String[] filters = {"All", "Lab", "Consult", "Medication", "Cycle", "Diagnosis", "Vaccine"};
        filterButtons.clear();
        for (String filter : filters) {
            Button btn = createChip(filter);
            filterButtons.add(btn);
            chips.getChildren().add(btn);
        }
        refreshChipStyles();
        return chips;
    }

    private Button createChip(String label) {
        Button btn = new Button(label);
        btn.setFocusTraversable(false);
        btn.setUserData(label);
        btn.setOnAction(e -> {
            activeFilter = label;
            refreshChipStyles();
            refreshTimeline();
        });
        return btn;
    }

    private void refreshChipStyles() {
        String idle = "-fx-background-color: white; -fx-text-fill: " + TEXT_DARK + ";"
                + "-fx-font-size: 13px; -fx-padding: 9 22; -fx-background-radius: 22;"
                + "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1.5; -fx-border-radius: 22; -fx-cursor: hand;";
        String active = "-fx-background-color: linear-gradient(to right, " + PRIMARY_DARK + ", " + ACCENT_PINK + ");"
                + "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;"
                + "-fx-padding: 9 22; -fx-background-radius: 22; -fx-cursor: hand;";
        for (Button b : filterButtons) {
            b.setStyle(b.getUserData().equals(activeFilter) ? active : idle);
        }
    }

    private VBox createTimelineCard() {
        VBox card = createBaseCard();
        card.setSpacing(18);

        VBox headerBox = new VBox(2);
        eventCountLabel = new Label("0 events");
        eventCountLabel.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 17px; -fx-font-weight: bold;");
        Label sub = new Label("Newest first.");
        sub.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");
        headerBox.getChildren().addAll(eventCountLabel, sub);

        timelineList = new VBox(16);
        timelineList.setPadding(new Insets(10, 0, 0, 0));
        card.getChildren().addAll(headerBox, timelineList);
        refreshTimeline();
        return card;
    }

    private void refreshTimeline() {
        timelineList.getChildren().clear();
        int count = 0;
        for (TimelineEvent event : allEvents) {
            if (activeFilter.equals("All") || event.type.equalsIgnoreCase(activeFilter)) {
                timelineList.getChildren().add(createTimelineRow(event));
                count++;
            }
        }
        eventCountLabel.setText(count + (count == 1 ? " event" : " events"));
        if (count == 0) {
            Label empty = new Label(allEvents.isEmpty()
                    ? "No events yet — click \"+ Add Event\" to create your first entry."
                    : "No events found for this filter.");
            empty.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px; -fx-padding: 20 0;");
            timelineList.getChildren().add(empty);
        }
    }

    private HBox createTimelineRow(TimelineEvent event) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.TOP_LEFT);

        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(38, 38);
        Circle bg = new Circle(19);
        bg.setFill(Color.web(getEventBg(event.type)));
        Label icon = new Label(event.icon);
        icon.setStyle("-fx-font-size: 15px; -fx-text-fill: " + getEventText(event.type) + ";");
        iconCircle.getChildren().addAll(bg, icon);

        VBox eventCard = new VBox(6);
        eventCard.setPadding(new Insets(14, 18, 14, 18));
        eventCard.setStyle("-fx-background-color: " + INNER_CARD_BG + "; -fx-background-radius: 14;");
        HBox.setHgrow(eventCard, Priority.ALWAYS);

        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(event.title);
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        Label badge = new Label(event.type);
        badge.setStyle("-fx-background-color: " + getEventBg(event.type) + "; -fx-text-fill: "
                + getEventText(event.type) + "; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-padding: 3 10; -fx-background-radius: 10;");
        titleRow.getChildren().addAll(title, badge);

        Label desc = new Label(event.description);
        desc.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12.5px;");
        desc.setWrapText(true);

        Label date = new Label(event.date == null ? "" : event.date.toUpperCase());
        date.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 11px; -fx-font-weight: bold;");

        eventCard.getChildren().addAll(titleRow, desc, date);
        row.getChildren().addAll(iconCircle, eventCard);
        return row;
    }

    private String getEventBg(String type) {
        switch (type.toLowerCase()) {
            case "lab": return LAB_BG;
            case "consult": return CONSULT_BG;
            case "medication": return MED_BG;
            case "cycle": return CYCLE_BG;
            case "diagnosis": return DIAG_BG;
            case "vaccine": return VACC_BG;
            default: return CHIP_BG;
        }
    }

    private String getEventText(String type) {
        switch (type.toLowerCase()) {
            case "lab": return LAB_TEXT;
            case "consult": return CONSULT_TEXT;
            case "medication": return MED_TEXT;
            case "cycle": return CYCLE_TEXT;
            case "diagnosis": return DIAG_TEXT;
            case "vaccine": return VACC_TEXT;
            default: return PRIMARY_DARK;
        }
    }

    private Label createFooterLabel() {
        Label footer = new Label("HerHealth by Women4Wellness · your personal timeline");
        footer.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 11px; -fx-padding: 10 0 0 0;");
        return footer;
    }

    private VBox createBaseCard() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(22));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-background-color: " + CARD_BG + "; -fx-background-radius: 18; -fx-border-color: "
                + BORDER_COLOR + "; -fx-border-width: 1; -fx-border-radius: 18;");
        return card;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static class TimelineEvent {
        String title, type, icon, description, date;
        TimelineEvent(String title, String type, String icon, String description, String date) {
            this.title = title;
            this.type = type;
            this.icon = icon;
            this.description = description;
            this.date = date;
        }
    }
}
