package com.core2web.model.patient;
import java.util.HashMap;
import java.util.Map;

public class TimelineEventDB {

    private String eventId;
    private String userEmail;
    private String title;
    private String message;
    private String date;
    private String type;      // Consult / Medication / Cycle / Diagnosis / Vaccine / Lab
    private long createdAt;

    public TimelineEventDB() {}

    public TimelineEventDB(String userEmail, String title, String message,
                           String date, String type) {
        this.userEmail = userEmail;
        this.title = title;
        this.message = message;
        this.date = date;
        this.type = type;
        this.createdAt = System.currentTimeMillis();
    }

    // ============ GETTERS & SETTERS ============
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    // ============ CONVERT TO FIRESTORE MAP ============
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("userEmail", userEmail);
        map.put("title", title);
        map.put("message", message);
        map.put("date", date);
        map.put("type", type);
        map.put("createdAt", createdAt);
        return map;
    }
}
