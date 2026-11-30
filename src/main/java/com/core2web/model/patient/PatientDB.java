package com.core2web.model.patient;

public class PatientDB {

    private String FullName;
    private String Email;
    private String PhoneNo;
    private String PatientId;
    private String RegistrationDate;

    public PatientDB() {
    }

    public PatientDB(String patientId, String fullName, String email, String phoneNo, String registrationDate) {
        this.PatientId = patientId;
        this.FullName = fullName;
        this.Email = email;
        this.PhoneNo = phoneNo;
        this.RegistrationDate = registrationDate;
    }

    public String getFullName() {
        return FullName;
    }

    public void setFullName(String fullName) {
        FullName = fullName;
    }

    public String getPatientId() {
        return PatientId;
    }

    public void setPatientId(String patientId) {
        PatientId = patientId;
    }

    public String getEmail() {
        return Email;
    }

    public void setEmail(String email) {
        Email = email;
    }

    public String getPhoneNo() {
        return PhoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        PhoneNo = phoneNo;
    }

    public String getRegistrationDate() {
        return RegistrationDate;
    }

    public void setRegistrationDate(String registrationDate) {
        RegistrationDate = registrationDate;
    }

}
