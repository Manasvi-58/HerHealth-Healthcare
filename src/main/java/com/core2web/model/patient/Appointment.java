package com.core2web.model.patient;

public class Appointment {
    private String id;
    private String patientEmail;
    private String patientName;

    private String hospitalEmail;
    private String hospitalName;

    private String doctorEmail;
    private String doctorName;
    private String doctorSpecialization;

    private String date;         // yyyy-MM-dd
    private String time;         // e.g. "09:30"
    private String type;         // "In clinic" | "Video consultation"
    private String reason;

    private double fee;
    private String paymentStatus; // "Pending" | "Paid"
    private String status;        // "Pending" | "Accepted" | "Rejected" | "Completed" | "Cancelled"

    private long createdAt;

    public Appointment() {}

    // Getters + Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPatientEmail() { return patientEmail; }
    public void setPatientEmail(String patientEmail) { this.patientEmail = patientEmail; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getHospitalEmail() { return hospitalEmail; }
    public void setHospitalEmail(String hospitalEmail) { this.hospitalEmail = hospitalEmail; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getDoctorEmail() { return doctorEmail; }
    public void setDoctorEmail(String doctorEmail) { this.doctorEmail = doctorEmail; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDoctorSpecialization() { return doctorSpecialization; }
    public void setDoctorSpecialization(String doctorSpecialization) { this.doctorSpecialization = doctorSpecialization; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public double getFee() { return fee; }
    public void setFee(double fee) { this.fee = fee; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
