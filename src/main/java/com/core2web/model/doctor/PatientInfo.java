package com.core2web.model.doctor;
public class PatientInfo {

    private String id;

    private String email;

    // live field is "fullName" (NOT "name")
    private String fullName;

    // live field is "phoneNo" (NOT "phone")
    private String phoneNo;

    // live field is a NUMBER (e.g. 78) — must be Double,
    // a String field would map to null
    private Double healthScore;

    private String patientId;

    public PatientInfo() {
    }

    public PatientInfo(String fullName, String email, String phoneNo) {
        this.fullName = fullName;
        this.email = email;
        this.phoneNo = phoneNo;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhoneNo() { return phoneNo; }
    public void setPhoneNo(String phoneNo) { this.phoneNo = phoneNo; }

    public Double getHealthScore() { return healthScore; }
    public void setHealthScore(Double healthScore) { this.healthScore = healthScore; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
}
