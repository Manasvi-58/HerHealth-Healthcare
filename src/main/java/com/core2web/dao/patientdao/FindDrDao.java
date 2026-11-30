
package com.core2web.dao.patientdao;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.firebase.cloud.FirestoreClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class FindDrDao {
    private static final String COLLECTION_NAME = "Doctor";
    public void getAllDoctors(Consumer<List<Map<String, Object>>> onSuccess, Consumer<Exception> onError) {
        new Thread(() -> {
            try {
                Firestore db = FirestoreClient.getFirestore();
                System.out.println("🔍 Fetching doctors from collection: " + COLLECTION_NAME);

                ApiFuture<QuerySnapshot> future = db.collection(COLLECTION_NAME).get();
                List<QueryDocumentSnapshot> documents = future.get().getDocuments();

                List<Map<String, Object>> doctorList = new ArrayList<>();
                for (QueryDocumentSnapshot document : documents) {
                    Map<String, Object> data = document.getData();
                    data.put("id", document.getId());
                    doctorList.add(data);
                }

                System.out.println("✅ Total Doctors Fetched: " + doctorList.size());

                if (onSuccess != null) {
                    onSuccess.accept(doctorList);
                }
            } catch (Exception e) {
                System.err.println("❌ Error fetching doctors: " + e.getMessage());
                if (onError != null) {
                    onError.accept(e);
                }
            }
        }).start();
    }
    public List<Map<String, Object>> getAllDoctors() {
        List<Map<String, Object>> doctorList = new ArrayList<>();
        try {
            Firestore db = FirestoreClient.getFirestore();
            ApiFuture<QuerySnapshot> future = db.collection(COLLECTION_NAME).get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
            for (QueryDocumentSnapshot document : documents) {
                Map<String, Object> data = document.getData();
                data.put("id", document.getId());
                doctorList.add(data);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return doctorList;
    }
}
