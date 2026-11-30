  
package com.core2web.dao.patientdao;

import com.core2web.config.AppConfig;

import com.core2web.model.patient.DailyPlanTask;
import com.core2web.model.patient.DailyStats;
import com.google.firebase.database.*;

import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class DailyPlanDao {

    private DatabaseReference rootRef;

    public DailyPlanDao() {
        try {
            this.rootRef = FirebaseDatabase.getInstance().getReference("dailyPlans");
        } catch (Exception e) {
            try {
                this.rootRef = FirebaseDatabase.getInstance(AppConfig.get("FIREBASE_DATABASE_URL"))
                        .getReference("dailyPlans");
            } catch (Exception ex) {
                System.err.println("❌ DB connection error: " + ex.getMessage());
            }
        }
    }

    private DatabaseReference getRootRef() {
        if (this.rootRef == null) {
            try {
                this.rootRef = FirebaseDatabase.getInstance().getReference("dailyPlans");
            } catch (Exception e) {
                this.rootRef = FirebaseDatabase.getInstance(AppConfig.get("FIREBASE_DATABASE_URL"))
                        .getReference("dailyPlans");
            }
        }
        return this.rootRef;
    }

    private String emailKey(String email) {
        if (email == null) return "unknown";
        return email.replace(".", "_").replace("@", "_at_");
    }

    public String saveTask(String email, DailyPlanTask task) {
        try {
            if (email == null || task == null) return null;

            String cat = (task.getCategory() == null) ? "other" : task.getCategory().toLowerCase();
            String userKey = emailKey(email);

            // 1. Generate ID instantly on Client side
            DatabaseReference ref = getRootRef().child(userKey).child("tasks").child(cat).push();
            String generatedId = ref.getKey();
            task.setTaskId(generatedId);

            Map<String, Object> taskMap = new HashMap<>();
            taskMap.put("taskId", generatedId);
            taskMap.put("taskName", task.getTaskName());
            taskMap.put("description", task.getDescription() == null ? "" : task.getDescription());
            taskMap.put("category", task.getCategory());
            taskMap.put("icon", task.getIcon() == null ? "📝" : task.getIcon());
            taskMap.put("taskTime", task.getTaskTime() == null ? "" : task.getTaskTime());
            taskMap.put("status", task.isStatus());
            taskMap.put("taskDate", task.getTaskDate());
            taskMap.put("createdAt", task.getCreatedAt());
            taskMap.put("completedAt", task.getCompletedAt());
            taskMap.put("reminderSent", task.isReminderSent());

            // 2. Save async (does not block UI or backend)
            ref.setValueAsync(taskMap);
            System.out.println("✅ TASK SAVED LOCALLY & SYNCING TO FIREBASE. ID: " + generatedId);
            
            // 3. Return immediately! No timeout exception possible.
            return generatedId;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean updateTaskChecked(String email, String category, String taskId, boolean status, long completedAt) {
        try {
            if (email == null || taskId == null) return false;
            String cat = (category == null) ? "other" : category.toLowerCase();
            DatabaseReference ref = getRootRef().child(emailKey(email)).child("tasks").child(cat).child(taskId);

            Map<String, Object> upd = new HashMap<>();
            upd.put("status", status);
            upd.put("completedAt", completedAt);

            ref.updateChildrenAsync(upd);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean deleteTask(String email, String category, String taskId) {
        try {
            if (email == null || taskId == null) return false;
            String cat = (category == null) ? "other" : category.toLowerCase();
            getRootRef().child(emailKey(email)).child("tasks").child(cat).child(taskId).removeValueAsync();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // GET TASKS (Safe wait)
    public List<DailyPlanTask> getUserTasksByDate(String email, String date) {
        List<DailyPlanTask> list = new ArrayList<>();
        try {
            CountDownLatch latch = new CountDownLatch(1);
            getRootRef().child(emailKey(email)).child("tasks")
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot snap) {
                            for (DataSnapshot categorySnap : snap.getChildren()) {
                                for (DataSnapshot taskSnap : categorySnap.getChildren()) {
                                    try {
                                        DailyPlanTask t = new DailyPlanTask();
                                        t.setTaskId(taskSnap.getKey());
                                        if (taskSnap.child("taskName").exists()) t.setTaskName(taskSnap.child("taskName").getValue(String.class));
                                        if (taskSnap.child("category").exists()) t.setCategory(taskSnap.child("category").getValue(String.class));
                                        if (taskSnap.child("icon").exists()) t.setIcon(taskSnap.child("icon").getValue(String.class));
                                        if (taskSnap.child("taskTime").exists()) t.setTaskTime(taskSnap.child("taskTime").getValue(String.class));
                                        if (taskSnap.child("status").exists() && taskSnap.child("status").getValue() != null) 
                                            t.setStatus(taskSnap.child("status").getValue(Boolean.class));
                                        if (taskSnap.child("taskDate").exists()) t.setTaskDate(taskSnap.child("taskDate").getValue(String.class));
                                        if (taskSnap.child("reminderSent").exists() && taskSnap.child("reminderSent").getValue() != null) 
                                            t.setReminderSent(taskSnap.child("reminderSent").getValue(Boolean.class));

                                        if (date.equals(t.getTaskDate())) list.add(t);
                                    } catch (Exception ex) {}
                                }
                            }
                            latch.countDown();
                        }
                        @Override public void onCancelled(DatabaseError e) { latch.countDown(); }
                    });
            try { latch.await(5, TimeUnit.SECONDS); } catch (Exception e) {}
        } catch (Exception e) {}
        return list;
    }

    public void saveDailyStats(String email, DailyStats stats) {
        if (email == null || stats == null || stats.getDayName() == null) return;
        getRootRef().child(emailKey(email)).child("weeklyProgress").child(stats.getDayName()).setValueAsync(stats);
    }

    public Map<String, DailyStats> getWeeklyProgress(String email) {
        Map<String, DailyStats> map = new HashMap<>();
        try {
            CountDownLatch latch = new CountDownLatch(1);
            getRootRef().child(emailKey(email)).child("weeklyProgress")
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot s) {
                            for (DataSnapshot day : s.getChildren()) {
                                DailyStats stat = day.getValue(DailyStats.class);
                                if (stat != null) map.put(day.getKey(), stat);
                            }
                            latch.countDown();
                        }
                        @Override public void onCancelled(DatabaseError e) { latch.countDown(); }
                    });
            try { latch.await(5, TimeUnit.SECONDS); } catch (Exception e) {}
        } catch (Exception e) {}
        return map;
    }

    public void addAchievement(String email, String title, String date) {
        DatabaseReference ref = getRootRef().child(emailKey(email)).child("achievements").push();
        Map<String, Object> ach = new HashMap<>();
        ach.put("title", title); ach.put("date", date); ach.put("timestamp", System.currentTimeMillis());
        ref.setValueAsync(ach);
    }

    public List<String> getRecentAchievements(String email, int limit) {
        List<String> list = new ArrayList<>();
        try {
            CountDownLatch latch = new CountDownLatch(1);
            getRootRef().child(emailKey(email)).child("achievements").limitToLast(limit)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override public void onDataChange(DataSnapshot snap) {
                            for (DataSnapshot s : snap.getChildren()) {
                                Object t = s.child("title").getValue();
                                if (t != null) list.add(t.toString());
                            }
                            latch.countDown();
                        }
                        @Override public void onCancelled(DatabaseError e) { latch.countDown(); }
                    });
            try { latch.await(5, TimeUnit.SECONDS); } catch (Exception e) {}
        } catch (Exception e) {}
        Collections.reverse(list);
        return list;
    }

    public void saveAiPlan(String email, String date, String plan) {
        Map<String, Object> data = new HashMap<>();
        data.put("date", date); data.put("plan", plan); data.put("createdAt", System.currentTimeMillis());
        getRootRef().child(emailKey(email)).child("aiPlan").setValueAsync(data);
    }

    public String getAiPlan(String email, String todayDate) {
        try {
            CountDownLatch latch = new CountDownLatch(1);
            final String[] result = {null};
            getRootRef().child(emailKey(email)).child("aiPlan")
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override public void onDataChange(DataSnapshot s) {
                            if (s.exists() && todayDate.equals(s.child("date").getValue(String.class))) {
                                result[0] = s.child("plan").getValue(String.class);
                            }
                            latch.countDown();
                        }
                        @Override public void onCancelled(DatabaseError e) { latch.countDown(); }
                    });
            try { latch.await(5, TimeUnit.SECONDS); } catch (Exception e) {}
            return result[0];
        } catch (Exception e) { return null; }
    }

    public void deleteAiPlan(String email) {
        getRootRef().child(emailKey(email)).child("aiPlan").removeValueAsync();
    }

    public void markReminderSent(String email, String category, String taskId) {
        String cat = (category == null) ? "other" : category.toLowerCase();
        getRootRef().child(emailKey(email)).child("tasks").child(cat).child(taskId).child("reminderSent").setValueAsync(true);
    }
}
