
package com.core2web.dao.patientdao;
import com.core2web.model.patient.PatientHistoryDB;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.SetOptions;
import com.google.firebase.cloud.FirestoreClient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PatientHistoryDao {

    private static final String PATIENT_COLLECTION = "Patient";
    private static final String HISTORY_COLLECTION = "patient History";

    // ===============================================
    // ===============================================
    public Map<String, Object> fetchPatientDataByEmail(String email) throws Exception {

        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        Firestore db = FirestoreClient.getFirestore();

        QuerySnapshot query = db.collection(PATIENT_COLLECTION)
                .whereEqualTo("email", email.trim())
                .limit(1)
                .get()
                .get();

        List<QueryDocumentSnapshot> docs = query.getDocuments();

        if (!docs.isEmpty()) {
            QueryDocumentSnapshot doc = docs.get(0);
            Map<String, Object> data = new HashMap<>(doc.getData());
            data.put("documentId", doc.getId());

            System.out.println("✅ Patient found: " + email);
            return data;
        }

        System.out.println("❌ Patient not found: " + email);
        return null;
    }

    // ===============================================
    // ===============================================
    public Map<String, Object> fetchHistoryByPatientId(String patientId) throws Exception {

        if (patientId == null || patientId.trim().isEmpty()) {
            return null;
        }

        Firestore db = FirestoreClient.getFirestore();

        DocumentSnapshot snap = db.collection(HISTORY_COLLECTION)
                .document(patientId.trim())
                .get()
                .get();

        if (snap.exists()) {
            Map<String, Object> data = new HashMap<>(snap.getData());
            System.out.println("✅ History found for: " + patientId);
            return data;
        }

        System.out.println("ℹ️ No history yet for: " + patientId);
        return null;
    }

    // ===============================================
    // ===============================================
    public Map<String, Object> fetchExistingHistoryByEmail(String email) throws Exception {

        Map<String, Object> patient = fetchPatientDataByEmail(email);
        if (patient == null) return null;

        Object pidObj = patient.get("patientId");
        if (pidObj == null || pidObj.toString().trim().isEmpty()) {
            System.out.println("❌ patientId missing in Patient doc");
            return null;
        }

        return fetchHistoryByPatientId(pidObj.toString().trim());
    }

    public void savePatientHistory(PatientHistoryDB historyData) throws Exception {

        if (historyData == null) {
            throw new IllegalArgumentException("History data cannot be null");
        }

        String patientId = historyData.getPatientId();
        if (patientId == null || patientId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID is required");
        }

        Firestore db = FirestoreClient.getFirestore();

        Map<String, Object> data = historyData.toMap();

        db.collection(HISTORY_COLLECTION)
                .document(patientId.trim())
                .set(data, SetOptions.merge())
                .get();

        System.out.println("✅ History saved for patientId: " + patientId);
    }

    public void savePdfUrl(String patientId, String pdfUrl) throws Exception {

        if (patientId == null || patientId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID is required to save PDF URL");
        }

        Firestore db = FirestoreClient.getFirestore();

        Map<String, Object> pdfData = new HashMap<>();
        pdfData.put("pdfUrl", pdfUrl != null ? pdfUrl.trim() : "");
        pdfData.put("pdfUpdatedAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")));

        db.collection(HISTORY_COLLECTION)
                .document(patientId.trim())
                .set(pdfData, SetOptions.merge())
                .get();

        System.out.println("☁️ PDF URL successfully saved in Firebase for patientId: " + patientId);
    }

    // ===============================================
    // ===============================================
    public String fetchPdfUrlByPatientId(String patientId) throws Exception {

        if (patientId == null || patientId.trim().isEmpty()) {
            return null;
        }

        Firestore db = FirestoreClient.getFirestore();

        DocumentSnapshot snap = db.collection(HISTORY_COLLECTION)
                .document(patientId.trim())
                .get()
                .get();

        if (snap.exists() && snap.contains("pdfUrl")) {
            Object urlObj = snap.get("pdfUrl");
            return urlObj != null ? urlObj.toString() : null;
        }

        return null;
    }
}
