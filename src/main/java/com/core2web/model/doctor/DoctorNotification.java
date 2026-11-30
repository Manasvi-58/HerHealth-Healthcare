package com.core2web.model.doctor;
public class DoctorNotification {

    private String id;
    private String forEmail;
    private String title;
    private String message;
    private String date;
    private boolean read;

    public DoctorNotification() {
    }

    /** Constructor WITHOUT id (filled by the DAO). */
    public DoctorNotification(
            String forEmail,
            String title,
            String message,
            String date,
            boolean read
    ) {
        this.id = null;
        this.forEmail = forEmail;
        this.title = title;
        this.message = message;
        this.date = date;
        this.read = read;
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

    /** Firestore maps the boolean field through this getter. */
    public boolean isRead() { return read; }

    public void setRead(boolean read) { this.read = read; }
}
