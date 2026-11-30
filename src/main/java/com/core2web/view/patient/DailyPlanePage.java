
package com.core2web.view.patient;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

import com.core2web.controller.patient.DailyPlanController;
import com.core2web.model.patient.DailyPlanTask;
import com.core2web.model.patient.DailyStats;
import com.core2web.model.user.UserSession;

public class DailyPlanePage {
    public static final String CHECKED_ROW_BG = null;
    private static final String PROGRESS_LIGHT = null;
    public static final String PROGRESS_DARK = null;
    private final Runnable onBack;
    private VBox view;

    private final String LIGHT_BG = "#f8dbe3";
    private final String CARD_BG = "#FFFFFF";
    private final String TEXT_DARK = "#170b23";
    private final String SECTION_HEADER = "#855065";
    private final String BORDER_COLOR = "#f3c2cd";
    private final String INNER_CARD_BG = "#fdf2f5";
    private final String ACCENT_PINK = "#b7135b";
    private final String CHECKED_MAROON = "#3d1f2b";
    private final String SUCCESS_GREEN = "#00796b";
    private final String ERROR_RED = "#d32f2f";
    private final String WARN_ORANGE = "#e65100";

    private final DailyPlanController controller = new DailyPlanController();
    private String currentUserEmail;

    private VBox checklistContainer;
    private VBox aiPlanContentBox;
    private VBox weeklyProgressBox;
    private VBox achievementsList;
    private Map<String, List<ChecklistItem>> categoryItems = new LinkedHashMap<>();

    public DailyPlanePage(Runnable onBack) {
        this.onBack = onBack;
        if (UserSession.getInstance() != null) this.currentUserEmail = UserSession.getInstance().getEmail();
        if (this.currentUserEmail == null || this.currentUserEmail.trim().isEmpty()) this.currentUserEmail = "guest@gmail.com";

        this.view = buildView();
        loadTasksFromFirebase();
        refreshWeeklyProgress();
        refreshAchievements();
    }

    public VBox getView() { return view; }

    public void startReminders(javafx.stage.Stage stage) {
        if (stage != null && currentUserEmail != null && !currentUserEmail.isBlank()) {
            ReminderScheduler.start(currentUserEmail, stage);
        }
    }

    private void loadTasksFromFirebase() {
        new Thread(() -> {
            List<DailyPlanTask> tasks = controller.loadTodayTasks(currentUserEmail);
            javafx.application.Platform.runLater(() -> {
                categoryItems.clear();
                if (tasks != null) {
                    for (DailyPlanTask t : tasks) {
                        String sub = (t.getTaskTime() == null || t.getTaskTime().isEmpty()) ? t.getDescription() : t.getDescription() + " · " + t.getTaskTime();
                        String cat = (t.getCategory() == null) ? "OTHER" : t.getCategory().toUpperCase();
                        ChecklistItem item = new ChecklistItem(t.getIcon(), t.getTaskName(), sub, t.isStatus(), cat);
                        item.setTaskId(t.getTaskId());
                        categoryItems.computeIfAbsent(cat, k -> new ArrayList<>()).add(item);
                    }
                }
                rebuildChecklist();
            });
        }).start();
    }

    private VBox buildView() {
        VBox content = new VBox(22);
        content.setPadding(new Insets(35, 40, 40, 40));
        content.setStyle("-fx-background-color: " + LIGHT_BG + ";");

        Label pageTitle = new Label("Daily Plan & AI Planner");
        pageTitle.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 32px; -fx-font-weight: bold; -fx-font-family: 'Georgia', serif;");
        Label pageSub = new Label("AI-powered health planning tailored for your hormonal balance.");
        pageSub.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 13px;");
        content.getChildren().addAll(pageTitle, pageSub);

        HBox mainContent = new HBox(22);

        VBox leftPanel = new VBox(22);
        HBox.setHgrow(leftPanel, Priority.ALWAYS);
        leftPanel.getChildren().addAll(createAiPlannerCard(), createChecklistCard());

        VBox rightPanel = new VBox(22);
        rightPanel.setMinWidth(340);
        rightPanel.setPrefWidth(380);
        rightPanel.getChildren().addAll(createWeeklyProgressCard(), createAchievementsCard());

        mainContent.getChildren().addAll(leftPanel, rightPanel);
        content.getChildren().add(mainContent);

        return content;
    }

    // ================= AI PLANNER (SMOOTH UI) =================
    private VBox createAiPlannerCard() {
        VBox card = createBaseCard();
        card.setMinHeight(220); // Prevents jumping UI!

        Label title = new Label("✨ AI Health Planner");
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 20px; -fx-font-weight: bold;");

        aiPlanContentBox = new VBox(12);
        Label loading = new Label("⏳ Loading AI Planner...");
        loading.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 14px;");
        aiPlanContentBox.getChildren().add(loading);

        refreshAiCardUI();
        card.getChildren().addAll(title, aiPlanContentBox);
        return card;
    }

    private void refreshAiCardUI() {
        new Thread(() -> {
            String existingPlan = controller.getAiPlan(currentUserEmail);
            javafx.application.Platform.runLater(() -> {
                aiPlanContentBox.getChildren().clear();

                if (existingPlan != null && !existingPlan.isEmpty() && !existingPlan.startsWith("Error")) {
                    Label planLabel = new Label(existingPlan);
                    planLabel.setWrapText(true);
                    planLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + TEXT_DARK + "; -fx-line-spacing: 4px;");

                    Button refreshBtn = new Button("🔄 New Plan");
                    styleActionBtn(refreshBtn, ACCENT_PINK);
                    refreshBtn.setOnAction(e -> {
                        refreshBtn.setText("Loading...");
                        new Thread(() -> {
                            controller.deleteAiPlan(currentUserEmail);
                            javafx.application.Platform.runLater(this::refreshAiCardUI);
                        }).start();
                    });

                    aiPlanContentBox.getChildren().addAll(planLabel, refreshBtn);
                } else {
                    TextArea promptInput = new TextArea();
                    promptInput.setPromptText("How is your day? Example: PCOS flare, office till 6...");
                    promptInput.setPrefRowCount(3);
                    promptInput.setWrapText(true);
                    promptInput.setStyle("-fx-background-radius: 10; -fx-font-size: 13px;");

                    Label statusLbl = new Label(existingPlan != null ? existingPlan : "");
                    statusLbl.setStyle("-fx-text-fill: " + ERROR_RED + "; -fx-font-size: 12px;");

                    Button generateBtn = new Button("✨ Generate My Plan");
                    styleActionBtn(generateBtn, ACCENT_PINK);

                    generateBtn.setOnAction(e -> {
                        if (promptInput.getText().trim().isEmpty()) {
                            statusLbl.setText("⚠ Please describe your day.");
                            return;
                        }
                        generateBtn.setDisable(true);
                        generateBtn.setText("🤖 Thinking...");
                        new Thread(() -> {
                            String res = controller.generateAiPlan(currentUserEmail, promptInput.getText());
                            javafx.application.Platform.runLater(() -> {
                                if (res != null && !res.startsWith("Error")) refreshAiCardUI();
                                else {
                                    generateBtn.setDisable(false);
                                    generateBtn.setText("✨ Generate My Plan");
                                    statusLbl.setText("❌ " + res);
                                }
                            });
                        }).start();
                    });

                    aiPlanContentBox.getChildren().addAll(promptInput, generateBtn, statusLbl);
                }
            });
        }).start();
    }

    // ================= CHECKLIST (SMOOTH UI) =================
    private VBox createChecklistCard() {
        VBox card = createBaseCard();
        card.setMinHeight(250); // Prevents jumping UI!

        Label title = new Label("📋 Today's Checklist");
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 20px; -fx-font-weight: bold;");

        checklistContainer = new VBox(4);
        Label loading = new Label("⏳ Loading your tasks...");
        loading.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-padding: 10;");
        checklistContainer.getChildren().add(loading);

        card.getChildren().addAll(title, checklistContainer, createAddTaskSection());
        return card;
    }

    private void rebuildChecklist() {
        checklistContainer.getChildren().clear();
        if (categoryItems.isEmpty()) {
            Label empty = new Label("📭 No tasks for today yet. Add one below!");
            empty.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-padding: 15 0; -fx-font-size: 13px;");
            checklistContainer.getChildren().add(empty);
            return;
        }

        for (Map.Entry<String, List<ChecklistItem>> entry : categoryItems.entrySet()) {
            Label catHeader = new Label(entry.getKey());
            catHeader.setStyle("-fx-text-fill: " + SECTION_HEADER + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 10 0 5 0;");
            checklistContainer.getChildren().add(catHeader);
            for (ChecklistItem item : entry.getValue()) {
                checklistContainer.getChildren().add(createChecklistRow(item));
            }
        }
    }

    private HBox createChecklistRow(ChecklistItem item) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 15, 10, 15));
        row.setStyle("-fx-background-color: " + (item.isStatus() ? CHECKED_ROW_BG : INNER_CARD_BG) + "; -fx-background-radius: 10; -fx-cursor: hand;");

        StackPane checkbox = new StackPane();
        Circle outer = new Circle(12, Color.TRANSPARENT);
        outer.setStroke(item.isStatus() ? Color.web(CHECKED_MAROON) : Color.web(SECTION_HEADER));
        outer.setStrokeWidth(2);
        Circle inner = new Circle(12, item.isStatus() ? Color.web(CHECKED_MAROON) : Color.TRANSPARENT);
        checkbox.getChildren().addAll(inner, outer);

        VBox text = new VBox(2);
        Label title = new Label(item.getTitle());
        title.setStyle("-fx-font-weight: bold; " + (item.isStatus() ? "-fx-strikethrough: true; -fx-opacity: 0.5;" : ""));
        Label sub = new Label(item.getSubtitle());
        sub.setStyle("-fx-font-size: 11px; -fx-text-fill: " + SECTION_HEADER + ";");
        text.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button delBtn = new Button("✕");
        delBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: red; -fx-cursor: hand;");

        delBtn.setOnAction(e -> new Thread(() -> {
            controller.deleteTask(currentUserEmail, item.getCategory(), item.getTaskId());
            javafx.application.Platform.runLater(this::loadTasksFromFirebase);
        }).start());

        row.getChildren().addAll(checkbox, new Label(item.getIcon()), text, spacer, delBtn);

        row.setOnMouseClicked(e -> {
            if (e.getTarget() == delBtn) return;
            boolean newState = !item.isStatus();
            item.setStatus(newState);
            inner.setFill(newState ? Color.web(CHECKED_MAROON) : Color.TRANSPARENT);
            title.setStyle("-fx-font-weight: bold; " + (newState ? "-fx-strikethrough: true; -fx-opacity: 0.5;" : ""));
            row.setStyle("-fx-background-color: " + (newState ? CHECKED_ROW_BG : INNER_CARD_BG) + "; -fx-background-radius: 10; -fx-cursor: hand;");

            new Thread(() -> {
                controller.toggleTaskChecked(currentUserEmail, item.getCategory(), item.getTaskId(), newState);
                javafx.application.Platform.runLater(this::refreshWeeklyProgress);
            }).start();
        });

        return row;
    }

    private VBox createAddTaskSection() {
        VBox section = new VBox(10);
        TextField titleF = new TextField(); titleF.setPromptText("Task name");
        TextField timeF = new TextField(); timeF.setPromptText("Time (e.g. 8:00 AM)");
        ComboBox<String> catC = new ComboBox<>();
        catC.getItems().addAll("MEDICATION", "HYDRATION", "MOVEMENTS", "MEALS", "MIND", "SLEEP", "OTHER");
        catC.setValue("OTHER");

        Button addBtn = new Button("+ Add");
        styleActionBtn(addBtn, CHECKED_MAROON);
        Label addStatus = new Label("");

        addBtn.setOnAction(e -> {
            if (titleF.getText().isEmpty()) { addStatus.setText("⚠ Name required"); addStatus.setStyle("-fx-text-fill: " + WARN_ORANGE + ";"); return; }
            addBtn.setText("Saving...");
            new Thread(() -> {
                String id = controller.addTask(currentUserEmail, titleF.getText(), "", catC.getValue(), "📝", timeF.getText());
                javafx.application.Platform.runLater(() -> {
                    addBtn.setText("+ Add");
                    if (id != null) {
                        titleF.clear(); timeF.clear();
                        addStatus.setText("✅ Task Saved"); addStatus.setStyle("-fx-text-fill: " + SUCCESS_GREEN + ";");
                        loadTasksFromFirebase(); refreshWeeklyProgress();
                    } else { addStatus.setText("❌ Failed"); addStatus.setStyle("-fx-text-fill: " + ERROR_RED + ";"); }
                });
            }).start();
        });

        HBox inputs = new HBox(10, titleF, timeF, catC, addBtn);
        section.getChildren().addAll(inputs, addStatus);
        return section;
    }

    // ================= PROGRESS & OTHERS =================
    private VBox createWeeklyProgressCard() {
        VBox card = createBaseCard();
        card.setMinHeight(280);
        Label title = new Label("📊 Weekly Progress");
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 18px; -fx-font-weight: bold;");
        weeklyProgressBox = new VBox(8);
        card.getChildren().addAll(title, weeklyProgressBox);
        return card;
    }

    private void refreshWeeklyProgress() {
        new Thread(() -> {
            Map<String, DailyStats> data = controller.getWeeklyProgress(currentUserEmail);
            javafx.application.Platform.runLater(() -> {
                weeklyProgressBox.getChildren().clear();
                String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
                for (String day : days) {
                    int percent = (data != null && data.containsKey(day)) ? data.get(day).getPercent() : 0;
                    HBox row = new HBox(10);
                    row.setAlignment(Pos.CENTER_LEFT);
                    Label dayLabel = new Label(day.substring(0, 3)); dayLabel.setMinWidth(40);
                    StackPane barBg = new StackPane(); barBg.setPrefSize(200, 10); barBg.setStyle("-fx-background-color: " + PROGRESS_LIGHT + "; -fx-background-radius: 6;");
                    Region fill = new Region(); fill.setPrefSize(200.0 * percent / 100.0, 10); fill.setStyle("-fx-background-color: " + PROGRESS_DARK + "; -fx-background-radius: 6;");
                    StackPane.setAlignment(fill, Pos.CENTER_LEFT); barBg.getChildren().add(fill);
                    Label perc = new Label(percent + "%"); perc.setMinWidth(40); perc.setAlignment(Pos.CENTER_RIGHT);
                    row.getChildren().addAll(dayLabel, barBg, perc);
                    weeklyProgressBox.getChildren().add(row);
                }
            });
        }).start();
    }

    private VBox createAchievementsCard() {
        VBox card = createBaseCard();
        card.setMinHeight(150);
        Label title = new Label("🏆 Achievements");
        title.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 18px; -fx-font-weight: bold;");
        achievementsList = new VBox(8);
        card.getChildren().addAll(title, achievementsList);
        return card;
    }

    private void refreshAchievements() {
        new Thread(() -> {
            List<String> ach = controller.getRecentAchievements(currentUserEmail);
            javafx.application.Platform.runLater(() -> {
                achievementsList.getChildren().clear();
                if (ach == null || ach.isEmpty()) achievementsList.getChildren().add(new Label("No achievements yet."));
                else for (String a : ach) {
                    Label l = new Label("🏆 " + a);
                    l.setStyle("-fx-font-size: 13px; -fx-padding: 5; -fx-background-color: " + INNER_CARD_BG + "; -fx-background-radius: 6;");
                    achievementsList.getChildren().add(l);
                }
            });
        }).start();
    }

    private VBox createBaseCard() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: " + CARD_BG + "; -fx-background-radius: 18; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 18; -fx-border-width: 1.5;");
        return card;
    }

    private void styleActionBtn(Button btn, String color) {
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12.5px; -fx-background-radius: 20; -fx-padding: 8 16; -fx-cursor: hand;");
    }

    static class ChecklistItem {
        private String taskId, icon, title, subtitle, category; private boolean status;
        public ChecklistItem(String i, String t, String s, boolean st, String c) { icon=i; title=t; subtitle=s; status=st; category=c; }
        public String getTaskId() { return taskId; } public void setTaskId(String taskId) { this.taskId = taskId; }
        public String getIcon() { return icon; } public String getTitle() { return title; }
        public String getSubtitle() { return subtitle; } public boolean isStatus() { return status; }
        public void setStatus(boolean status) { this.status = status; } public String getCategory() { return category; }
    }
}
