package com.core2web.model.patient;
import java.util.*;

public class YogaPlan {
    private String planId;
    private String userId;
    private String problemText;
    private Set<String> conditions;
    private String energyLevel;
    private String fitnessLevel;
    private String timeAvailable;
    private List<ExerciseItem> exercises;
    private String aiSummary;
    private String createdAt;
    private boolean completed;

    public YogaPlan() {
        this.exercises = new ArrayList<>();
        this.conditions = new HashSet<>();
        this.createdAt = new Date().toString();
        this.completed = false;
    }

    public YogaPlan(String planId, String userId, String problemText,
                    Set<String> conditions, String energyLevel,
                    String fitnessLevel, String timeAvailable) {
        this();
        this.planId = planId;
        this.userId = userId;
        this.problemText = problemText;
        this.conditions = conditions;
        this.energyLevel = energyLevel;
        this.fitnessLevel = fitnessLevel;
        this.timeAvailable = timeAvailable;
    }

    // --- Getters and Setters ---
    public String getPlanId() { return planId; }
    public void setPlanId(String planId) { this.planId = planId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getProblemText() { return problemText; }
    public void setProblemText(String problemText) { this.problemText = problemText; }

    public Set<String> getConditions() { return conditions; }
    public void setConditions(Set<String> conditions) { this.conditions = conditions; }

    public String getEnergyLevel() { return energyLevel; }
    public void setEnergyLevel(String energyLevel) { this.energyLevel = energyLevel; }

    public String getFitnessLevel() { return fitnessLevel; }
    public void setFitnessLevel(String fitnessLevel) { this.fitnessLevel = fitnessLevel; }

    public String getTimeAvailable() { return timeAvailable; }
    public void setTimeAvailable(String timeAvailable) { this.timeAvailable = timeAvailable; }

    public List<ExerciseItem> getExercises() { return exercises; }
    public void setExercises(List<ExerciseItem> exercises) { this.exercises = exercises; }

    public String getAiSummary() { return aiSummary; }
    public void setAiSummary(String aiSummary) { this.aiSummary = aiSummary; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("planId", planId);
        map.put("userId", userId);
        map.put("problemText", problemText);
        map.put("conditions", new ArrayList<>(conditions));
        map.put("energyLevel", energyLevel);
        map.put("fitnessLevel", fitnessLevel);
        map.put("timeAvailable", timeAvailable);
        map.put("aiSummary", aiSummary);
        map.put("createdAt", createdAt);
        map.put("completed", completed);

        List<Map<String, Object>> exerciseList = new ArrayList<>();
        for (ExerciseItem ex : exercises) {
            exerciseList.add(ex.toMap());
        }
        map.put("exercises", exerciseList);
        return map;
    }

    @SuppressWarnings("unchecked")
    public static YogaPlan fromMap(Map<String, Object> map) {
        YogaPlan plan = new YogaPlan();
        plan.setPlanId((String) map.get("planId"));
        plan.setUserId((String) map.get("userId"));
        plan.setProblemText((String) map.get("problemText"));
        plan.setEnergyLevel((String) map.get("energyLevel"));
        plan.setFitnessLevel((String) map.get("fitnessLevel"));
        plan.setTimeAvailable((String) map.get("timeAvailable"));
        plan.setAiSummary((String) map.get("aiSummary"));
        plan.setCreatedAt((String) map.get("createdAt"));
        plan.setCompleted(map.get("completed") != null && (Boolean) map.get("completed"));

        List<String> condList = (List<String>) map.get("conditions");
        if (condList != null) plan.setConditions(new HashSet<>(condList));

        List<Map<String, Object>> exList = (List<Map<String, Object>>) map.get("exercises");
        if (exList != null) {
            List<ExerciseItem> items = new ArrayList<>();
            for (Map<String, Object> exMap : exList) {
                items.add(ExerciseItem.fromMap(exMap));
            }
            plan.setExercises(items);
        }
        return plan;
    }
}
