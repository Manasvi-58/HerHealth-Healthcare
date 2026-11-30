
package com.core2web.view.patient;
import com.core2web.controller.patient.DailyPlanController;
import com.core2web.dao.patientdao.NotificationDao;
import com.core2web.model.patient.AppNotification;
import com.core2web.model.patient.DailyPlanTask;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.*;

public class ReminderScheduler {

    private static ScheduledExecutorService scheduler;
    private static final DailyPlanController controller = new DailyPlanController();
    private static final NotificationDao notificationDao = new NotificationDao();
    private static final ConcurrentHashMap<String, Long> recentlyNotified = new ConcurrentHashMap<>();

    public static void start(String email, Stage ownerStage) {
        stop();
        if (email == null || email.isBlank()) return;

        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "ReminderThread");
            t.setDaemon(true);
            return t;
        });

        // every 20 sec check
        scheduler.scheduleAtFixedRate(() -> {
            try {
                List<DailyPlanTask> pending = controller.getPendingTasksForReminder(email);
                for (DailyPlanTask task : pending) {
                    String key = email + "|" + task.getTaskId();
                    long now = System.currentTimeMillis();
                    Long last = recentlyNotified.get(key);
                    // Prevent the same task from being scheduled again within two minutes.
                    if (last != null && (now - last) < 120_000) continue;
                    recentlyNotified.put(key, now);

                    // 1) Save the notification in the Firestore Notifications collection.
                    pushToFirestoreNotifications(email, task);

                    // 2) In-app toast
                    Platform.runLater(() -> showToast(ownerStage, task));

                    // 3) task marked as reminderSent
                    String cat = task.getCategory() == null ? "other" : task.getCategory();
                    controller.markReminderSent(email, cat, task.getTaskId());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 5, 20, TimeUnit.SECONDS);
    }

    public static void stop() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        scheduler = null;
    }

    /** Exact tumchya Firebase format madhe write */
    private static void pushToFirestoreNotifications(String email, DailyPlanTask task) {
        String taskName = task.getTaskName() != null ? task.getTaskName() : "Task";
        String time = task.getTaskTime() != null ? task.getTaskTime() : "";

        AppNotification n = new AppNotification(
                email,
                "⏰ Task Reminder",
                taskName + " is scheduled at " + time + " · Not completed yet",
                LocalDate.now().toString()
        );
        n.setType("TASK_REMINDER");
        notificationDao.saveNotification(n);
    }

    private static void showToast(Stage owner, DailyPlanTask task) {
        try {
            if (owner == null || !owner.isShowing()) return;

            Popup popup = new Popup();
            VBox box = new VBox(6);
            box.setStyle(
                    "-fx-background-color: #3d1f2b;" +
                    "-fx-padding: 16 22;" +
                    "-fx-background-radius: 14;" +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 12, 0.2, 0, 4);"
            );
            box.setAlignment(Pos.CENTER_LEFT);

            String name = task.getTaskName() != null ? task.getTaskName() : "Task";
            String time = task.getTaskTime() != null ? task.getTaskTime() : "";

            Label title = new Label("⏰ Reminder: " + name);
            title.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
            Label sub = new Label("Scheduled at " + time + " · Not completed yet");
            sub.setStyle("-fx-text-fill: #f3c2cd; -fx-font-size: 12px;");

            box.getChildren().addAll(title, sub);
            popup.getContent().add(box);

            double x = owner.getX() + owner.getWidth() - 380;
            double y = owner.getY() + 80;
            popup.show(owner, x, y);

            PauseTransition delay = new PauseTransition(Duration.seconds(6));
            delay.setOnFinished(e -> popup.hide());
            delay.play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
