package com.core2web.dao.patientdao;

import com.core2web.model.patient.ThyroidModel;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.WriteResult;
import com.google.firebase.cloud.FirestoreClient;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class ThyroidDAO {

    private static final String COLLECTION_NAME = "Thyroid";

    public boolean saveOrUpdateThyroid(ThyroidModel model) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            Map<String, Object> data = new HashMap<>();
            data.put("email", model.getEmail());
            data.put("tsh", model.getTsh());
            data.put("freeT3", model.getFreeT3());
            data.put("freeT4", model.getFreeT4());
            data.put("tshStatus", model.getTshStatus());
            data.put("t3Status", model.getT3Status());
            data.put("t4Status", model.getT4Status());
            data.put("lastUpdated", model.getLastUpdated());

            // Use email as document ID (upsert behavior - updates instead of creating duplicates)
            DocumentReference docRef = db.collection(COLLECTION_NAME).document(model.getEmail());
            ApiFuture<WriteResult> result = docRef.set(data);

            System.out.println("✓ Thyroid data saved at: " + result.get().getUpdateTime());
            return true;

        } catch (InterruptedException | ExecutionException e) {
            System.err.println("✗ Error saving thyroid data: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public ThyroidModel getThyroidByEmail(String email) {
        try {
            Firestore db = FirestoreClient.getFirestore();
            DocumentReference docRef = db.collection(COLLECTION_NAME).document(email);
            ApiFuture<DocumentSnapshot> future = docRef.get();
            DocumentSnapshot document = future.get();

            if (document.exists()) {
                ThyroidModel model = new ThyroidModel();
                model.setEmail(document.getString("email"));
                model.setTsh(document.getString("tsh"));
                model.setFreeT3(document.getString("freeT3"));
                model.setFreeT4(document.getString("freeT4"));
                model.setTshStatus(document.getString("tshStatus"));
                model.setT3Status(document.getString("t3Status"));
                model.setT4Status(document.getString("t4Status"));
                model.setLastUpdated(document.getString("lastUpdated"));
                return model;
            }
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("✗ Error fetching thyroid data: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}
