package com.core2web.dao.patientdao;

import com.core2web.model.patient.AnemiaModel;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.WriteResult;
import com.google.firebase.cloud.FirestoreClient;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class AnemiaDAO {

    private static final String COLLECTION_NAME = "Anemia";

    public boolean saveOrUpdateAnemia(AnemiaModel model) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            Map<String, Object> data = new HashMap<>();
            data.put("email", model.getEmail());
            data.put("hemoglobin", model.getHemoglobin());
            data.put("ferritin", model.getFerritin());
            data.put("ironSupplement", model.getIronSupplement());
            data.put("hbStatus", model.getHbStatus());
            data.put("ferritinStatus", model.getFerritinStatus());
            data.put("severity", model.getSeverity());
            data.put("lastUpdated", model.getLastUpdated());

            // Use email as document ID (upsert - updates instead of creating duplicates)
            DocumentReference docRef = db.collection(COLLECTION_NAME).document(model.getEmail());
            ApiFuture<WriteResult> result = docRef.set(data);

            System.out.println("✓ Anemia data saved at: " + result.get().getUpdateTime());
            return true;

        } catch (InterruptedException | ExecutionException e) {
            System.err.println("✗ Error saving anemia data: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public AnemiaModel getAnemiaByEmail(String email) {
        try {
            Firestore db = FirestoreClient.getFirestore();
            DocumentReference docRef = db.collection(COLLECTION_NAME).document(email);
            ApiFuture<DocumentSnapshot> future = docRef.get();
            DocumentSnapshot document = future.get();

            if (document.exists()) {
                AnemiaModel model = new AnemiaModel();
                model.setEmail(document.getString("email"));
                model.setHemoglobin(document.getString("hemoglobin"));
                model.setFerritin(document.getString("ferritin"));
                model.setIronSupplement(document.getString("ironSupplement"));
                model.setHbStatus(document.getString("hbStatus"));
                model.setFerritinStatus(document.getString("ferritinStatus"));
                model.setSeverity(document.getString("severity"));
                model.setLastUpdated(document.getString("lastUpdated"));
                return model;
            }
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("✗ Error fetching anemia data: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}
