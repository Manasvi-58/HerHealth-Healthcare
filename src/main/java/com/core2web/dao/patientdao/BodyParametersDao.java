
package com.core2web.dao.patientdao;

import com.core2web.model.patient.BodyParametersDB;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.SetOptions;
import com.google.cloud.firestore.WriteResult;
import com.google.firebase.cloud.FirestoreClient;

import java.util.HashMap;
import java.util.Map;

public class BodyParametersDao {

    private static final String BODY_PARAM_COLLECTION = "body_parameters";

    /**
     * Firebase Structure:
     * collection: "body_parameters" -> document: "{user_email}"
     */
    public boolean saveBodyParameters(BodyParametersDB data) {
        try {
            if (data == null) {
                System.err.println("❌ [DAO] Data object is null!");
                return false;
            }

            String docId = (data.getPatientEmail() != null && !data.getPatientEmail().trim().isEmpty())
                    ? data.getPatientEmail().trim()
                    : data.getPatientId();

            if (docId == null || docId.trim().isEmpty()) {
                System.err.println("❌ [DAO] Cannot save! Both Patient Email and Patient ID are missing.");
                return false;
            }

            Firestore db = FirestoreClient.getFirestore();
            Map<String, Object> payload = new HashMap<>();

            payload.put("patientEmail", docId);
            if (data.getPatientId() != null) {
                payload.put("patientId", data.getPatientId());
            }

            boolean hasData = false;

            if (data.getBmiValue() > 0) {
                payload.put("BMI", data.toBmiMap());
                hasData = true;
                System.out.println("✅ [DAO] BMI payload ready for: " + docId);
            }

            if (data.getWhrValue() > 0) {
                payload.put("WHR", data.toWhrMap());
                hasData = true;
                System.out.println("✅ [DAO] WHR payload ready for: " + docId);
            }

            if (!hasData) {
                System.err.println("❌ [DAO] No BMI or WHR data found in object to save!");
                return false;
            }

            payload.put("updatedAt", System.currentTimeMillis());

            ApiFuture<WriteResult> future = db.collection(BODY_PARAM_COLLECTION)
                    .document(docId)
                    .set(payload, SetOptions.merge());

            future.get();

            System.out.println("🎉 [DAO] Successfully saved in Firestore -> Collection: " 
                               + BODY_PARAM_COLLECTION + " | Doc: " + docId);
            return true;

        } catch (Exception e) {
            System.err.println("❌ [DAO] Firebase Save Exception: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
