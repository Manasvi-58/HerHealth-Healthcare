

        

                

//             task.setDescription((description == null || description.trim().isEmpty())

package com.core2web.controller.patient;

import com.core2web.dao.patientdao.DailyPlanDao;
import com.core2web.model.patient.DailyPlanTask;
import com.core2web.model.patient.DailyStats;
import com.core2web.services.ai_services.AiPlannerService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

public class DailyPlanController {

    private final DailyPlanDao dao;

    public DailyPlanController() {
        this.dao = new DailyPlanDao();
    }

    public String getAiPlan(String email) {
        return dao.getAiPlan(email, LocalDate.now().toString());
    }

    public void deleteAiPlan(String email) {
        dao.deleteAiPlan(email);
    }

    public String generateAiPlan(String email, String userPrompt) {
        if (email == null || email.isBlank()) return "Error: User email missing.";
        String result = AiPlannerService.generatePlan(userPrompt);
        if (result != null && !result.startsWith("Error")) {
            dao.saveAiPlan(email, LocalDate.now().toString(), result);
        }
        return result;
    }

    public String addTask(String email, String name, String description,
                          String category, String icon, String time) {
        if (email == null || email.isBlank() || name == null || name.trim().isEmpty()) return null;

        String cat = (category == null || category.isBlank()) ? "other" : category.trim().toLowerCase();
        if (cat.equals("movement")) cat = "movements";

        DailyPlanTask task = new DailyPlanTask();
        task.setTaskName(name.trim());
        task.setDescription((description == null || description.trim().isEmpty()) ? "Custom task" : description.trim());
        task.setCategory(cat);
        task.setIcon((icon == null || icon.isBlank()) ? getDefaultIcon(cat) : icon);
        task.setTaskTime(time == null ? "" : time.trim());
        task.setStatus(false);
        task.setReminderSent(false);
        task.setTaskDate(LocalDate.now().toString());
        task.setCreatedAt(System.currentTimeMillis());
        task.setCompletedAt(0);

        String taskId = dao.saveTask(email, task);
        if (taskId != null) syncTodayStats(email);
        return taskId;
    }

    private String getDefaultIcon(String cat) {
        switch (cat) {
            case "medication": return "💊";
            case "hydration": return "💧";
            case "movements": return "🧘";
            case "meals": return "🍎";
            case "mind": return "🧠";
            case "sleep": return "🌙";
            default: return "📝";
        }
    }

    public boolean toggleTaskChecked(String email, String category, String taskId, boolean status) {
        String cat = (category == null || category.isBlank()) ? "other" : category.toLowerCase();
        boolean ok = dao.updateTaskChecked(email, cat, taskId, status, System.currentTimeMillis());
        if (ok) {
            syncTodayStats(email);
            if (status) dao.addAchievement(email, "✅ Task completed", LocalDate.now().toString());
        }
        return ok;
    }

    public boolean deleteTask(String email, String category, String taskId) {
        String cat = (category == null || category.isBlank()) ? "other" : category.toLowerCase();
        boolean deleted = dao.deleteTask(email, cat, taskId);
        if (deleted) syncTodayStats(email);
        return deleted;
    }

    public List<DailyPlanTask> loadTodayTasks(String email) {
        List<DailyPlanTask> list = dao.getUserTasksByDate(email, LocalDate.now().toString());
        return list == null ? new ArrayList<>() : list;
    }

    public void syncTodayStats(String email) {
        String todayDate = LocalDate.now().toString();
        String dayName = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        List<DailyPlanTask> tasks = dao.getUserTasksByDate(email, todayDate);
        int total = tasks == null ? 0 : tasks.size();
        int completed = 0;
        if (tasks != null) {
            for (DailyPlanTask t : tasks) if (t.isStatus()) completed++;
        }
        dao.saveDailyStats(email, new DailyStats(todayDate, dayName, total, completed));
    }

    public Map<String, DailyStats> getWeeklyProgress(String email) {
        return dao.getWeeklyProgress(email);
    }

    public List<String> getRecentAchievements(String email) {
        return dao.getRecentAchievements(email, 5);
    }

    public List<DailyPlanTask> getPendingTasksForReminder(String email) {
        List<DailyPlanTask> result = new ArrayList<>();
        try {
            List<DailyPlanTask> tasks = dao.getUserTasksByDate(email, LocalDate.now().toString());
            if (tasks == null) return result;
            LocalTime now = LocalTime.now();
            for (DailyPlanTask t : tasks) {
                if (t.isStatus() || t.isReminderSent() || t.getTaskTime() == null || t.getTaskTime().trim().isEmpty()) continue;
                LocalTime taskTime = parseTime(t.getTaskTime());
                if (taskTime == null) continue;
                if (!now.isBefore(taskTime) && now.isBefore(taskTime.plusMinutes(2))) result.add(t);
            }
        } catch (Exception e) {}
        return result;
    }

    public void markReminderSent(String email, String category, String taskId) {
        String cat = (category == null || category.isBlank()) ? "other" : category.toLowerCase();
        dao.markReminderSent(email, cat, taskId);
    }

    private LocalTime parseTime(String s) {
        try {
            s = s.trim().toUpperCase().replace(" ", "");
            if (s.endsWith("AM") || s.endsWith("PM")) return LocalTime.parse(s, DateTimeFormatter.ofPattern("h:mma"));
            return LocalTime.parse(s, DateTimeFormatter.ofPattern("H:mm"));
        } catch (Exception e) { return null; }
    }
}
