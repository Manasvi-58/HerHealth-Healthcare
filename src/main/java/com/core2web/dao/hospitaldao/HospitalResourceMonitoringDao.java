
    
package com.core2web.dao.hospitaldao;

import com.core2web.model.hospital.HospitalResourceMonitoringModel;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.firebase.cloud.FirestoreClient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class HospitalResourceMonitoringDao {

    private final Firestore db;

    public HospitalResourceMonitoringDao() {
        this.db = FirestoreClient.getFirestore();
    }

    public void listenToResources(String hospitalEmail, Consumer<List<HospitalResourceMonitoringModel>> onDataChange) {
        db.collection("hospitals").document(hospitalEmail).collection("resources")
            .addSnapshotListener((snapshots, e) -> {
                if (e != null) {
                    System.err.println("Listen failed: " + e.getMessage());
                    return;
                }

                List<HospitalResourceMonitoringModel> list = new ArrayList<>();
                if (snapshots != null) {
                    for (QueryDocumentSnapshot doc : snapshots) {
                        HospitalResourceMonitoringModel res = doc.toObject(HospitalResourceMonitoringModel.class);
                        list.add(res);
                    }
                }
                onDataChange.accept(list);
            });
    }

    public void addOrUpdateResource(String hospitalEmail, HospitalResourceMonitoringModel resource, Runnable onSuccess) {
        db.collection("hospitals").document(hospitalEmail).collection("resources")
            .document(resource.getName()) // Document ID = Resource Name
            .set(resource)
            .addListener(() -> {
                if (onSuccess != null) onSuccess.run();
            }, Runnable::run);
    }
}
