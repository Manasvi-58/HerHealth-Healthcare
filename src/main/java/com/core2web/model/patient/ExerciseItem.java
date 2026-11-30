package com.core2web.model.patient;
import java.util.*;

public class ExerciseItem {
    private String name;
    private String emoji;
    private String description;
    private String duration;
    private String category; // yoga, gym, cardio, breathing
    private String targetArea;
    private String imageUrl;
    private String youtubeQuery;
    private boolean completed;

    public ExerciseItem() {
        this.completed = false;
    }

    public ExerciseItem(String name, String emoji, String description,
                        String duration, String category, String targetArea) {
        this();
        this.name = name;
        this.emoji = emoji;
        this.description = description;
        this.duration = duration;
        this.category = category;
        this.targetArea = targetArea;
        this.youtubeQuery = name + " tutorial for " + targetArea;
    }

    // --- Getters and Setters ---
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmoji() { return emoji; }
    public void setEmoji(String emoji) { this.emoji = emoji; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTargetArea() { return targetArea; }
    public void setTargetArea(String targetArea) { this.targetArea = targetArea; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getYoutubeQuery() { return youtubeQuery; }
    public void setYoutubeQuery(String youtubeQuery) { this.youtubeQuery = youtubeQuery; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("emoji", emoji);
        map.put("description", description);
        map.put("duration", duration);
        map.put("category", category);
        map.put("targetArea", targetArea);
        map.put("imageUrl", imageUrl);
        map.put("youtubeQuery", youtubeQuery);
        map.put("completed", completed);
        return map;
    }

    public static ExerciseItem fromMap(Map<String, Object> map) {
        ExerciseItem item = new ExerciseItem();
        item.setName((String) map.get("name"));
        item.setEmoji((String) map.get("emoji"));
        item.setDescription((String) map.get("description"));
        item.setDuration((String) map.get("duration"));
        item.setCategory((String) map.get("category"));
        item.setTargetArea((String) map.get("targetArea"));
        item.setImageUrl((String) map.get("imageUrl"));
        item.setYoutubeQuery((String) map.get("youtubeQuery"));
        item.setCompleted(map.get("completed") != null && (Boolean) map.get("completed"));
        return item;
    }
}
