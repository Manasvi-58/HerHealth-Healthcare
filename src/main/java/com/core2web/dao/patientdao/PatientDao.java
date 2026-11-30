package com.core2web.dao.patientdao;

import com.core2web.config.FirebaseConfig;
import com.core2web.model.patient.PatientDB;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Transaction;

import java.util.HashMap;
import java.util.Map;

public class PatientDao {

    private Firestore db = FirebaseConfig.getFirestore();

    public String dataSave(PatientDB patientDB) {

        try {

            DocumentReference counterRef = db.collection("Patient")
                    .document("PatientCounter");

            String patientId = db.runTransaction(transaction -> {

                // Get current counter
                var counterSnapshot = transaction.get(counterRef).get();

                long nextNumber = 1;

                if (counterSnapshot.exists()) {
                    Long lastNumber = counterSnapshot.getLong("lastPatientNumber");

                    if (lastNumber != null) {
                        nextNumber = lastNumber + 1;
                    }
                }

                // Update counter
                Map<String, Object> counterData = new HashMap<>();
                counterData.put("lastPatientNumber", nextNumber);

                transaction.set(counterRef, counterData);

                return String.format("PAT-%03d", nextNumber);

            }).get();
            patientDB.setPatientId(patientId);
            db.collection("Patient")
                    .document(patientDB.getEmail())
                    .create(patientDB);

            System.out.println("✅ Patient Data Inserted");
            System.out.println("✅ Patient ID: " + patientId);

            return patientId;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
