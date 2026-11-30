package com.core2web.model.patient;
public class FindDrModel {
    private String docId;
    private String fullName;
    private String email;
    private String phoneNo;
    private String city;
    private String address;
    private String hospitalName;
    private String experience;
    private String medicalRegistration;
    private String qulification;   
    private String specilization;  
    private String about;
    public FindDrModel() {} // Required by Firebase

    // --- Getters ---
    public String getDocId() { return docId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhoneNo() { return phoneNo; }
    public String getCity() { return city; }
    public String getAddress() { return address; }
    public String getHospitalName() { return hospitalName; }
    public String getExperience() { return experience; }
    public String getMedicalRegistration() { return medicalRegistration; }
    public String getQulification() { return qulification; }
    public String getSpecilization() { return specilization; }
    public String getAbout() { return about; }

    // --- Setters ---
    public void setDocId(String docId) { this.docId = docId; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setPhoneNo(String phoneNo) { this.phoneNo = phoneNo; }
    public void setCity(String city) { this.city = city; }
    public void setAddress(String address) { this.address = address; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
    public void setExperience(String experience) { this.experience = experience; }
    public void setMedicalRegistration(String medicalRegistration) { this.medicalRegistration = medicalRegistration; }
    public void setQulification(String qulification) { this.qulification = qulification; }
    public void setSpecilization(String specilization) { this.specilization = specilization; }
    public void setAbout(String about) { this.about = about; }
}
