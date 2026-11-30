

package com.core2web.model.doctor;

import java.util.List;
import java.util.Map;

public class DoctorDB {

    // ---------------------------------------------------------
    // PROFILE FIELDS
    // ---------------------------------------------------------

    private String fullName;
    private String email;
    private String phoneNo;
    private String specialization;
    private String qulification;          // <- typo kept ON PURPOSE (matches Firebase)
    private String medicalRegistration;
    private String hospitalName;
    private String type;
    private String city;
    private String address;
    private String about;
    private String experience;
    private double rating;
    private List<String> slots;

    // ---------------------------------------------------------
    // ADMIN / SYSTEM FIELDS
    // ---------------------------------------------------------

    /** e.g. "DOC-001" (from the DoctorCounter collection) */
    private String doctorId;

    /** "Pending" | "Approved" | "Rejected" — must never be null. */
    private String status;

    /** Profile photo URL from Cloudinary (null until uploaded). */
    private String photoUrl;

    /** Verified documents: [ {name, url, type}, ... ] */
    private List<Map<String, Object>> documents;

    private String clinicName;
    private String clinicPhone;
    private String clinicAddress;
    private String clinicTimings;
    private String hospitalPhone;
    private String hospitalTimings;

    /** "Female" | "Male" | "Other" */
    private String gender;

    /** e.g. "Gynecology" (only when working in a hospital) */
    private String hospitalDepartment;

    /** e.g. "Senior Consultant" (only when working in a hospital) */
    private String hospitalDesignation;

    /** Consultation fee in ₹ (0 = not set) */
    private double consultationFee = 0.0;

    /** "In person" | "Video consultation" | "Both" */
    private String consultationMode;

    // ---------------------------------------------------------
    // ---------------------------------------------------------

    public DoctorDB() {
    }

    public DoctorDB(
            String name, String email, String phoneNo,
            String specialization, String qulification,
            String medicalRegistration, String hospitalName,
            String type, String city, String address,
            String about, String experience,
            double rating, List<String> slots
    ) {
        this.fullName = name;
        this.email = email;
        this.phoneNo = phoneNo;
        this.specialization = specialization;
        this.qulification = qulification;
        this.medicalRegistration = medicalRegistration;
        this.hospitalName = hospitalName;
        this.type = type;
        this.city = city;
        this.address = address;
        this.about = about;
        this.experience = experience;
        this.rating = rating;
        this.slots = slots;
    }

    // ---------------------------------------------------------
    // GETTERS + SETTERS
    // ---------------------------------------------------------

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNo() { return phoneNo; }
    public void setPhoneNo(String phoneNo) { this.phoneNo = phoneNo; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getqulification() { return qulification; }
    public void setqulification(String qulification) { this.qulification = qulification; }

    public String getMedicalRegistration() { return medicalRegistration; }
    public void setMedicalRegistration(String medicalRegistration) { this.medicalRegistration = medicalRegistration; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getAbout() { return about; }
    public void setAbout(String about) { this.about = about; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public List<String> getSlots() { return slots; }
    public void setSlots(List<String> slots) { this.slots = slots; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

        public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public List<Map<String, Object>> getDocuments() {
        return documents;
    }

    public void setDocuments(List<Map<String, Object>> documents) {
        this.documents = documents;
    }

    public String getClinicName() { return clinicName; }
    public void setClinicName(String clinicName) { this.clinicName = clinicName; }

    public String getClinicPhone() { return clinicPhone; }
    public void setClinicPhone(String clinicPhone) { this.clinicPhone = clinicPhone; }

    public String getClinicAddress() { return clinicAddress; }
    public void setClinicAddress(String clinicAddress) { this.clinicAddress = clinicAddress; }

    public String getClinicTimings() { return clinicTimings; }
    public void setClinicTimings(String clinicTimings) { this.clinicTimings = clinicTimings; }

    public String getHospitalPhone() { return hospitalPhone; }
    public void setHospitalPhone(String hospitalPhone) { this.hospitalPhone = hospitalPhone; }

    public String getHospitalTimings() { return hospitalTimings; }
    public void setHospitalTimings(String hospitalTimings) { this.hospitalTimings = hospitalTimings; }

    // ---------------------------------------------------------
    // ✅ NEW REGISTRATION FIELDS — getters + setters
    // ---------------------------------------------------------

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getHospitalDepartment() { return hospitalDepartment; }
    public void setHospitalDepartment(String hospitalDepartment) { this.hospitalDepartment = hospitalDepartment; }

    public String getHospitalDesignation() { return hospitalDesignation; }
    public void setHospitalDesignation(String hospitalDesignation) { this.hospitalDesignation = hospitalDesignation; }

    public double getConsultationFee() { return consultationFee; }
    public void setConsultationFee(double consultationFee) { this.consultationFee = consultationFee; }

    public String getConsultationMode() { return consultationMode; }
    public void setConsultationMode(String consultationMode) { this.consultationMode = consultationMode; }

    /** "PENDING" | "APPROVED" | "REJECTED" */
    private String verificationStatus = "PENDING";

    /** Reason if admin rejects */
    private String rejectionReason = "";

    /** Date when doctor submitted registration (yyyy-MM-dd) */
    private String submittedDate = "";

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public String getSubmittedDate() { return submittedDate; }
    public void setSubmittedDate(String submittedDate) { this.submittedDate = submittedDate; }

        // ✅ NEW: Duty Status (On Duty, Off Duty, On Leave)
    private String dutyStatus = "off Duty";

    public String getDutyStatus() { return dutyStatus; }
    public void setDutyStatus(String dutyStatus) { this.dutyStatus = dutyStatus; }
}
