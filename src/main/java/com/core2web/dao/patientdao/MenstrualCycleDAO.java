package com.core2web.dao.patientdao;

import com.core2web.model.patient.MenstrualCycleModel;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.WriteResult;
import com.google.firebase.cloud.FirestoreClient;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class MenstrualCycleDAO {

    private static final String COLLECTION_NAME = "MenstrualCycle";

    public boolean saveOrUpdateCycle(MenstrualCycleModel model) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            Map<String, Object> data = new HashMap<>();
            data.put("email", model.getEmail());
            data.put("averageCycle", model.getAverageCycle());
            data.put("variation", model.getVariation());
            data.put("lastPeriodStart", model.getLastPeriodStart());
            data.put("nextPeriodPredicted", model.getNextPeriodPredicted());
            data.put("lastUpdated", model.getLastUpdated());

            // Use email as document ID so it updates (upsert) instead of creating duplicates
            DocumentReference docRef = db.collection(COLLECTION_NAME).document(model.getEmail());
            ApiFuture<WriteResult> result = docRef.set(data);

            System.out.println("✓ Cycle data saved at: " + result.get().getUpdateTime());
            return true;

        } catch (InterruptedException | ExecutionException e) {
            System.err.println("✗ Error saving cycle data: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public MenstrualCycleModel getCycleByEmail(String email) {
        try {
            Firestore db = FirestoreClient.getFirestore();
            DocumentReference docRef = db.collection(COLLECTION_NAME).document(email);
            ApiFuture<com.google.cloud.firestore.DocumentSnapshot> future = docRef.get();
            com.google.cloud.firestore.DocumentSnapshot document = future.get();

            if (document.exists()) {
                MenstrualCycleModel model = new MenstrualCycleModel();
                model.setEmail(document.getString("email"));
                model.setAverageCycle(document.getString("averageCycle"));
                model.setVariation(document.getString("variation"));
                model.setLastPeriodStart(document.getString("lastPeriodStart"));
                model.setNextPeriodPredicted(document.getString("nextPeriodPredicted"));
                model.setLastUpdated(document.getString("lastUpdated"));
                return model;
            }
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("✗ Error fetching cycle data: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}
