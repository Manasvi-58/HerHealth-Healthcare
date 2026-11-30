
package com.core2web.dao.patientdao;

import com.core2web.config.FirebaseConfig;
import com.core2web.model.patient.MedicalRecord;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;

import java.io.File;
import java.util.*;

public class MedicalRecordDAO {

    private static final String COLLECTION_NAME = "records_pdf";

    private Firestore getDB() {
        return FirebaseConfig.getFirestore();
    }

    private String sanitizeEmail(String email) {
        if (email == null || email.trim().isEmpty())
            return "unknown";
        return email.trim().toLowerCase();
    }

    /**
     * Save record under email document (flat structure).
     * Structure: records_pdf / {email} / records_list [array]
     */
    public boolean saveRecord(MedicalRecord record) {
        try {
            if (getDB() == null) {
                System.err.println("[DAO ERROR] Firestore DB instance is NULL! Check FirebaseConfig.");
                return false;
            }

            String sanitizedEmail = sanitizeEmail(record.getUserEmail());

            String recordId = UUID.randomUUID().toString();
            record.setRecordId(recordId);
            record.setUploadTimestamp(System.currentTimeMillis());

            DocumentReference docRef = getDB()
                    .collection(COLLECTION_NAME)
                    .document(sanitizedEmail);

            ApiFuture<DocumentSnapshot> snapshotFuture = docRef.get();
            DocumentSnapshot snapshot = snapshotFuture.get();

            List<Map<String, Object>> existingRecords = new ArrayList<>();
            if (snapshot.exists() && snapshot.get("records_list") != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> old = (List<Map<String, Object>>) snapshot.get("records_list");
                if (old != null)
                    existingRecords.addAll(old);
            }

            existingRecords.add(0, record.toMap());

            Map<String, Object> payload = new HashMap<>();
            payload.put("userEmail", sanitizedEmail);
            payload.put("lastUpdated", System.currentTimeMillis());
            payload.put("records_list", existingRecords);

            ApiFuture<WriteResult> result = docRef.set(payload);
            WriteResult writeResult = result.get();

            System.out.println("[DAO SUCCESS] Record saved for " + sanitizedEmail +
                    " at " + writeResult.getUpdateTime() + " | Record ID: " + recordId);
            return true;

        } catch (Exception e) {
            System.err.println("[DAO ERROR] Exception while writing to Firestore:");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * ✅ NEW: Upload file to CLOUDINARY (instead of Firebase Storage)
     * Returns the public secure URL of uploaded file.
     */
    public String uploadFile(String userEmail, File file) {
        if (file == null || !file.exists()) {
            System.err.println("❌ [DAO ERROR] File is null or does not exist!");
            return null;
        }

        System.out.println(
                "[DAO INFO] Delegating upload to Cloudinary for user: "
                        + userEmail);

        com.core2web.controller.ImageUploadController imageUploadController = new com.core2web.controller.ImageUploadController();

        String cloudUrl = imageUploadController.documentUpload(
                file,
                sanitizeEmail(userEmail));

        if (cloudUrl == null) {
            System.err.println("❌ [DAO ERROR] Cloudinary returned null URL.");
        }
        return cloudUrl;
    }

    /**
     * Fetch all records for a specific email.
     */
    @SuppressWarnings("unchecked")
    public List<MedicalRecord> getRecordsByEmail(String userEmail) {
        List<MedicalRecord> records = new ArrayList<>();
        try {
            if (getDB() == null)
                return records;

            String sanitizedEmail = sanitizeEmail(userEmail);

            DocumentReference docRef = getDB()
                    .collection(COLLECTION_NAME)
                    .document(sanitizedEmail);

            ApiFuture<DocumentSnapshot> future = docRef.get();
            DocumentSnapshot snapshot = future.get();

            if (snapshot.exists() && snapshot.get("records_list") != null) {
                List<Map<String, Object>> list = (List<Map<String, Object>>) snapshot.get("records_list");
                if (list != null) {
                    for (Map<String, Object> data : list) {
                        records.add(MedicalRecord.fromMap(data));
                    }
                }
            }

            System.out.println("[DAO INFO] Fetched " + records.size() + " records for " + sanitizedEmail);

        } catch (Exception e) {
            System.err.println("[DAO ERROR] Error fetching records:");
            e.printStackTrace();
        }
        return records;
    }

    /**
     * Delete a single record from the email's records_list array.
     */
    @SuppressWarnings("unchecked")
    public boolean deleteRecord(String userEmail, String recordId) {
        try {
            String sanitizedEmail = sanitizeEmail(userEmail);

            DocumentReference docRef = getDB()
                    .collection(COLLECTION_NAME)
                    .document(sanitizedEmail);

            ApiFuture<DocumentSnapshot> snapshotFuture = docRef.get();
            DocumentSnapshot snapshot = snapshotFuture.get();

            if (!snapshot.exists() || snapshot.get("records_list") == null) {
                System.err.println("[DAO ERROR] No records found for " + sanitizedEmail);
                return false;
            }

            List<Map<String, Object>> list = (List<Map<String, Object>>) snapshot.get("records_list");
            if (list == null)
                return false;

            List<Map<String, Object>> updated = new ArrayList<>();
            for (Map<String, Object> m : list) {
                Object rid = m.get("recordId");
                if (rid != null && rid.toString().equals(recordId)) {
                    continue; // skip this one (delete)
                }
                updated.add(m);
            }

            Map<String, Object> payload = new HashMap<>();
            payload.put("userEmail", sanitizedEmail);
            payload.put("lastUpdated", System.currentTimeMillis());
            payload.put("records_list", updated);

            docRef.set(payload).get();

            System.out.println("[DAO SUCCESS] Record " + recordId + " deleted successfully.");
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
