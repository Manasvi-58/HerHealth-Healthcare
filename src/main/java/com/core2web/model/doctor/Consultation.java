package com.core2web.model.doctor;

/**
 * Firestore POJO for the "Consultations" collection.
 *
 * Field names MUST match the live Firebase console
 * character-for-case.
 *
 *   collection : "Consultations"
 *   fields     : doctorEmail, patientName, patientEmail,
 *                date ("yyyy-MM-dd"), time, diagnosis,
 *                medicines, status
 *
 * "id" is NOT a stored field — the DAO fills it with the
 * Firestore document ID after reading.
 */
public class Consultation {

    private String id;
    private String doctorEmail;
    private String patientName;
    private String patientEmail;
    private String date;
    private String time;
    private String diagnosis;
    private String medicines;
    private String status;

    public Consultation() {
    }

    /** Constructor WITHOUT id (filled by the DAO). */
    public Consultation(
            String doctorEmail,
            String patientName,
            String patientEmail,
            String date,
            String time,
            String diagnosis,
            String medicines,
            String status
    ) {
        this.id = null;
        this.doctorEmail = doctorEmail;
        this.patientName = patientName;
        this.patientEmail = patientEmail;
        this.date = date;
        this.time = time;
        this.diagnosis = diagnosis;
        this.medicines = medicines;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDoctorEmail() { return doctorEmail; }
    public void setDoctorEmail(String doctorEmail) { this.doctorEmail = doctorEmail; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPatientEmail() { return patientEmail; }
    public void setPatientEmail(String patientEmail) { this.patientEmail = patientEmail; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getMedicines() { return medicines; }
    public void setMedicines(String medicines) { this.medicines = medicines; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
