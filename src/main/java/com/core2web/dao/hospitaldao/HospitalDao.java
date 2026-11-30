
package com.core2web.dao.hospitaldao;

import com.core2web.config.FirebaseConfig;
import com.core2web.model.hospital.HospitalDB;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class HospitalDao {

    private static final String COLLECTION_NAME = "hospitals";
    private Firestore db = FirebaseConfig.getFirestore();

    public boolean dataSave(HospitalDB hospitals) {
        try {
            if (hospitals == null) {
                System.err.println("❌ HospitalDB is null!");
                return false;
            }

            String email = hospitals.getEmail();
            if (email == null || email.trim().isEmpty()) {
                System.err.println("❌ Hospital Email is null or empty! Cannot save.");
                return false;
            }
            
            String docId = email.trim().toLowerCase().replace("/", "-");

            DocumentReference counterRef = db.collection(COLLECTION_NAME)
                    .document("HospitalCounter");

            String hospitalId = db.runTransaction(transaction -> {

                var counterSnapshot = transaction.get(counterRef).get();
                long nextNumber = 1;

                if (counterSnapshot.exists()) {
                    Long lastNumber = counterSnapshot.getLong("lastHospitalNumber");
                    if (lastNumber != null) {
                        nextNumber = lastNumber + 1;
                    }
                }

                Map<String, Object> counterData = new HashMap<>();
                counterData.put("lastHospitalNumber", nextNumber);
                transaction.set(counterRef, counterData, SetOptions.merge());

                return String.format("HH-HOS-%03d", nextNumber);
                

            }).get();

            hospitals.setHospitalId(hospitalId);

            Map<String, Object> data = new HashMap<>();
            data.put("hospitalId", hospitalId);
            data.put("uid", safe(hospitals.getUid()));
            data.put("hospitalName", safe(hospitals.getHospitalName()));
            data.put("email", safe(hospitals.getEmail()));
            data.put("contactNo", safe(hospitals.getContactNo()));
            data.put("emergencyNo", safe(hospitals.getEmergencyNo()));
            data.put("registrationNo", safe(hospitals.getRegistrationNo()));
            data.put("licenseNo", safe(hospitals.getLicenseNo()));
            data.put("workingHr", safe(hospitals.getWorkingHr()));
            data.put("address", safe(hospitals.getAddress()));
            data.put("about", safe(hospitals.getAbout()));
            data.put("role", hospitals.getRole() != null && !hospitals.getRole().isEmpty() 
                    ? hospitals.getRole() : "Hospital");

            System.out.println("🔥 Saving to Firestore collection='" + COLLECTION_NAME + "', Doc ID (Email)=" + docId);

            db.collection(COLLECTION_NAME)
                    .document(docId)
                    .set(data, SetOptions.merge())
                    .get();

            System.out.println("✅ Hospital Data Saved Successfully!");
            System.out.println("✅ Document ID (Email): " + docId);
            System.out.println("✅ Generated Hospital ID: " + hospitalId);

            return true;

        } catch (Exception e) {
            System.err.println("❌ HospitalDao Save Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
