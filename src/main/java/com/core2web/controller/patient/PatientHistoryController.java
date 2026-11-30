
package com.core2web.controller.patient;

import com.core2web.dao.patientdao.PatientHistoryDao;
import com.core2web.model.patient.PatientHistoryDB;

import java.util.Map;

public class PatientHistoryController {

    private final PatientHistoryDao dao = new PatientHistoryDao();

    public Map<String, Object> getPatientDetails(String email) {
        try {
            return dao.fetchPatientDataByEmail(email);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public PatientHistoryDB getHistoryByPatientId(String patientId) {
        try {
            Map<String, Object> map = dao.fetchHistoryByPatientId(patientId);
            if (map == null || map.isEmpty()) return null;
            return mapToModel(map);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean saveHistory(PatientHistoryDB model) {
        try {
            dao.savePatientHistory(model);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     */
    public boolean savePdfUrl(String patientId, String pdfUrl) {
        try {
            dao.savePdfUrl(patientId, pdfUrl);
            return true;
        } catch (Exception e) {
            System.err.println("❌ Error saving PDF URL to Firebase: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     */
    public String getPdfUrlByPatientId(String patientId) {
        try {
            return dao.fetchPdfUrlByPatientId(patientId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public boolean saveHistoryPdfUrl(String patientId, String email, String patientName, String pdfUrl) {
        try {
            dao.savePdfUrl(patientId, pdfUrl);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Map → Model
    private PatientHistoryDB mapToModel(Map<String, Object> map) {
        PatientHistoryDB m = new PatientHistoryDB();
        m.setEmail(str(map, "email")); // 🟢 Email Mapping added
        m.setPatientId(str(map, "patientId"));
        m.setPatientName(str(map, "patientName"));
        m.setDob(str(map, "dob"));
        m.setGender(str(map, "gender"));
        m.setBloodGroup(str(map, "bloodGroup"));
        m.setAllergies(str(map, "allergies"));
        m.setExistingConditions(str(map, "existingConditions"));
        m.setCurrentMedications(str(map, "currentMedications"));
        m.setPrevDiagnoses(str(map, "prevDiagnoses"));
        m.setPrevSurgeries(str(map, "prevSurgeries"));
        m.setFamilyHistory(str(map, "familyHistory"));
        m.setPrevTreatment(str(map, "prevTreatment"));
        m.setTimestamp(str(map, "timestamp"));
        
        // ☁️ Cloudinary PDF URL field
        m.setPdfUrl(str(map, "pdfUrl"));
        
        return m;
    }

    private String str(Map<String, Object> map, String key) {
        Object o = map.get(key);
        return o == null ? "" : o.toString();
    }
}
