package com.core2web.model.doctor;

public class Appointment {

    /** Firestore document ID (filled by the DAO). */
    private String id;

    /** Lowercase email of the doctor this appointment belongs to. */
    private String doctorEmail;

    /** Appointment date as "yyyy-MM-dd". */
    private String date;

    private String patientName;
    private String patientEmail;

    /** "09:30" or "09:30 AM" */
    private String time;

    /** Consultation / Follow-up / Video Consultation / ... */
    private String type;

    /** Requested / Accepted / Rejected / Completed / Cancelled */
    private String status;

    private boolean emergency;

    private String notes;

    private String risk;

    private String condition;

    // ---------------------------------------------------------
    // ---------------------------------------------------------

    public Appointment() {
    }

    /**
     * Constructor WITHOUT id (filled by the DAO).
     * Used by DoctorDataDao (seeder + patient booking).
     */
    public Appointment(
            String doctorEmail,
            String patientName,
            String patientEmail,
            String date,
            String time,
            String type,
            String status,
            boolean emergency,
            String notes
    ) {
        this.id = null;
        this.doctorEmail = doctorEmail;
        this.patientName = patientName;
        this.patientEmail = patientEmail;
        this.date = date;
        this.time = time;
        this.type = type;
        this.status = status;
        this.emergency = emergency;
        this.notes = notes;
    }

    /** Constructor WITH id (full round-trip). */
    public Appointment(
            String id,
            String doctorEmail,
            String date,
            String patientName,
            String patientEmail,
            String time,
            String type,
            String status,
            boolean emergency,
            String notes
    ) {
        this.id = id;
        this.doctorEmail = doctorEmail;
        this.date = date;
        this.patientName = patientName;
        this.patientEmail = patientEmail;
        this.time = time;
        this.type = type;
        this.status = status;
        this.emergency = emergency;
        this.notes = notes;
    }

    // ---------------------------------------------------------
    // GETTERS + SETTERS
    // ---------------------------------------------------------

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDoctorEmail() { return doctorEmail; }
    public void setDoctorEmail(String doctorEmail) { this.doctorEmail = doctorEmail; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPatientEmail() { return patientEmail; }
    public void setPatientEmail(String patientEmail) { this.patientEmail = patientEmail; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isEmergency() { return emergency; }
    public void setEmergency(boolean emergency) { this.emergency = emergency; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getRisk() { return risk; }
    public void setRisk(String risk) { this.risk = risk; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
}
