

package com.core2web.model.patient;

public class AppNotification {
    private String id;
    private String forEmail;
    private String title;
    private String message;
    private String date;
    private boolean read;
    private long timestamp;
    private String type;

    public AppNotification() {}

    public AppNotification(String forEmail, String title, String message, String date) {
        this.forEmail = forEmail;
        this.title = title;
        this.message = message;
        this.date = date;
        this.read = false;
        this.timestamp = System.currentTimeMillis();
        this.type = "TASK_REMINDER";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getForEmail() { return forEmail; }
    public void setForEmail(String forEmail) { this.forEmail = forEmail; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
