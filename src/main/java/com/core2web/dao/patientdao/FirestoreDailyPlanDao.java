package com.core2web.dao.patientdao;

import com.core2web.config.FirebaseConfig;
import com.core2web.model.patient.DailyPlanTask;
import com.core2web.model.patient.DailyStats;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.SetOptions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Firestore-backed storage for the Daily Plan feature. */
public class FirestoreDailyPlanDao {
    private static final String COLLECTION = "daily_plan_tracker";

    private Firestore db() { return FirebaseConfig.getFirestore(); }
    private String userId(String email) { return email.trim().toLowerCase(); }

    public String saveTask(String email, DailyPlanTask task) {
        try {
            String id = db().collection(COLLECTION).document(userId(email)).collection("tasks").document().getId();
            task.setTaskId(id);
            db().collection(COLLECTION).document(userId(email)).collection("tasks").document(id).set(task).get(8, TimeUnit.SECONDS);
            return id;
        } catch (Exception e) { System.err.println("Daily Plan save failed: " + e.getMessage()); return null; }
    }

    public boolean updateTaskChecked(String email, String taskId, boolean checked, long completedAt) {
        try {
            Map<String, Object> update = new HashMap<>();
            update.put("checked", checked);
            update.put("completedAt", completedAt);
            db().collection(COLLECTION).document(userId(email)).collection("tasks").document(taskId).update(update).get(8, TimeUnit.SECONDS);
            return true;
        } catch (Exception e) { System.err.println("Daily Plan update failed: " + e.getMessage()); return false; }
    }

    public boolean deleteTask(String email, String taskId) {
        try {
            db().collection(COLLECTION).document(userId(email)).collection("tasks").document(taskId).delete().get(8, TimeUnit.SECONDS);
            return true;
        } catch (Exception e) { System.err.println("Daily Plan delete failed: " + e.getMessage()); return false; }
    }

    public List<DailyPlanTask> getUserTasksByDate(String email, String date) {
        List<DailyPlanTask> tasks = new ArrayList<>();
        try {
            QuerySnapshot result = db().collection(COLLECTION).document(userId(email)).collection("tasks")
                    .whereEqualTo("date", date).get().get(8, TimeUnit.SECONDS);
            for (QueryDocumentSnapshot document : result.getDocuments()) {
                DailyPlanTask task = document.toObject(DailyPlanTask.class);
                task.setTaskId(document.getId());
                tasks.add(task);
            }
        } catch (Exception e) { System.err.println("Daily Plan load failed: " + e.getMessage()); }
        return tasks;
    }

    public String getLastActiveDate(String email) {
        try {
            DocumentSnapshot document = db().collection(COLLECTION).document(userId(email)).get().get(8, TimeUnit.SECONDS);
            return document.getString("lastActiveDate");
        } catch (Exception e) { return null; }
    }

    public void setLastActiveDate(String email, String date) {
        try { db().collection(COLLECTION).document(userId(email)).set(Map.of("lastActiveDate", date), SetOptions.merge()).get(8, TimeUnit.SECONDS); }
        catch (Exception e) { System.err.println("Daily Plan date update failed: " + e.getMessage()); }
    }

    public void saveDailyStats(String email, DailyStats stats) {
        try { db().collection(COLLECTION).document(userId(email)).collection("history").document(stats.getDate()).set(stats).get(8, TimeUnit.SECONDS); }
        catch (Exception e) { System.err.println("Daily Plan statistics save failed: " + e.getMessage()); }
    }

    public DailyStats getDailyStats(String email, String date) {
        try {
            DocumentSnapshot document = db().collection(COLLECTION).document(userId(email)).collection("history").document(date).get().get(8, TimeUnit.SECONDS);
            return document.exists() ? document.toObject(DailyStats.class) : null;
        } catch (Exception e) { return null; }
    }

    public void markReminderSent(String email, String taskId) {
        try { db().collection(COLLECTION).document(userId(email)).collection("tasks").document(taskId).update("reminderSent", true).get(8, TimeUnit.SECONDS); }
        catch (Exception e) { System.err.println("Daily Plan reminder update failed: " + e.getMessage()); }
    }

    public void addAchievement(String email, String title, String date) {
        try {
            Map<String, Object> value = new HashMap<>();
            value.put("title", title); value.put("date", date); value.put("timestamp", System.currentTimeMillis());
            db().collection(COLLECTION).document(userId(email)).collection("achievements").document().set(value).get(8, TimeUnit.SECONDS);
        } catch (Exception e) { System.err.println("Daily Plan achievement save failed: " + e.getMessage()); }
    }

    public List<String> getRecentAchievements(String email, int limit) {
        List<String> list = new ArrayList<>();
        try {
            QuerySnapshot result = db().collection(COLLECTION).document(userId(email)).collection("achievements")
                    .orderBy("timestamp").limitToLast(limit).get().get(8, TimeUnit.SECONDS);
            for (QueryDocumentSnapshot document : result.getDocuments()) {
                String title = document.getString("title"), date = document.getString("date");
                if (title != null) list.add(title + " - " + (date == null ? "" : date));
            }
        } catch (Exception e) { System.err.println("Daily Plan achievement load failed: " + e.getMessage()); }
        return list;
    }
}
