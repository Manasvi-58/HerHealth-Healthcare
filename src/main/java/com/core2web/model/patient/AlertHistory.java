package com.core2web.model.patient;

public class AlertHistory {
    private String id;
    private String sentTo;
    private String sentToPhone;
    private String message;
    private String timestamp;
    private String alertType;

    public AlertHistory() {}

    public AlertHistory(String id, String sentTo, String sentToPhone, String message, String timestamp, String alertType) {
        this.id = id; this.sentTo = sentTo; this.sentToPhone = sentToPhone;
        this.message = message; this.timestamp = timestamp; this.alertType = alertType;
    }

    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getSentTo() { return sentTo; } public void setSentTo(String sentTo) { this.sentTo = sentTo; }
    public String getSentToPhone() { return sentToPhone; } public void setSentToPhone(String sentToPhone) { this.sentToPhone = sentToPhone; }
    public String getMessage() { return message; } public void setMessage(String message) { this.message = message; }
    public String getTimestamp() { return timestamp; } public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public String getAlertType() { return alertType; } public void setAlertType(String alertType) { this.alertType = alertType; }
}
