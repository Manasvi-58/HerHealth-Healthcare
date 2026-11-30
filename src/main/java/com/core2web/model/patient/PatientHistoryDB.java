

package com.core2web.model.patient;

import java.util.HashMap;
import java.util.Map;

public class PatientHistoryDB {

    private String historyDocId;
    private String email;
    private String patientId;
    private String patientName;
    private String dob;
    private String gender;
    private String bloodGroup;
    private String allergies;
    private String existingConditions;
    private String currentMedications;
    private String prevDiagnoses;
    private String prevSurgeries;
    private String familyHistory;
    private String prevTreatment;
    private String timestamp;
    private String pdfUrl; // 🟢 Field Added

    // Empty constructor
    public PatientHistoryDB() {
    }

    public Map<String, Object> toMap() {
        Map<String, Object> data = new HashMap<>();

        data.put("email", email != null ? email : "");
        data.put("patientId", patientId != null ? patientId : "");
        data.put("patientName", patientName != null ? patientName : "");
        data.put("dob", dob != null ? dob : "");
        data.put("gender", gender != null ? gender : "");
        data.put("bloodGroup", bloodGroup != null ? bloodGroup : "");
        data.put("allergies", allergies != null ? allergies : "");
        data.put("existingConditions", existingConditions != null ? existingConditions : "");
        data.put("currentMedications", currentMedications != null ? currentMedications : "");
        data.put("prevDiagnoses", prevDiagnoses != null ? prevDiagnoses : "");
        data.put("prevSurgeries", prevSurgeries != null ? prevSurgeries : "");
        data.put("familyHistory", familyHistory != null ? familyHistory : "");
        data.put("prevTreatment", prevTreatment != null ? prevTreatment : "");
        data.put("timestamp", timestamp != null ? timestamp : "");
        data.put("pdfUrl", pdfUrl != null ? pdfUrl : ""); // 🟢 Map entry added
        data.put("updatedAt", System.currentTimeMillis());

        return data;
    }

    public String getHistoryDocId() { return historyDocId; }
    public void setHistoryDocId(String historyDocId) { this.historyDocId = historyDocId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getAllergies() { return allergies; }
    public void setAllergies(String allergies) { this.allergies = allergies; }

    public String getExistingConditions() { return existingConditions; }
    public void setExistingConditions(String existingConditions) { this.existingConditions = existingConditions; }

    public String getCurrentMedications() { return currentMedications; }
    public void setCurrentMedications(String currentMedications) { this.currentMedications = currentMedications; }

    public String getPrevDiagnoses() { return prevDiagnoses; }
    public void setPrevDiagnoses(String prevDiagnoses) { this.prevDiagnoses = prevDiagnoses; }

    public String getPrevSurgeries() { return prevSurgeries; }
    public void setPrevSurgeries(String prevSurgeries) { this.prevSurgeries = prevSurgeries; }

    public String getFamilyHistory() { return familyHistory; }
    public void setFamilyHistory(String familyHistory) { this.familyHistory = familyHistory; }

    public String getPrevTreatment() { return prevTreatment; }
    public void setPrevTreatment(String prevTreatment) { this.prevTreatment = prevTreatment; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getPdfUrl() { return pdfUrl; }
    public void setPdfUrl(String pdfUrl) { this.pdfUrl = pdfUrl; }
}
