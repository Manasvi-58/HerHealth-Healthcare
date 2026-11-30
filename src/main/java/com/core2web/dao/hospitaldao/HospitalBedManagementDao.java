
package com.core2web.dao.hospitaldao;

import com.core2web.model.hospital.HospitalBedManagementModel;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.firebase.cloud.FirestoreClient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class HospitalBedManagementDao {

    private final Firestore db;

    public HospitalBedManagementDao() {
        this.db = FirestoreClient.getFirestore();
    }

    public void listenToBeds(String hospitalEmail, Consumer<List<HospitalBedManagementModel>> onDataChange) {
        db.collection("hospitals").document(hospitalEmail).collection("beds")
            .addSnapshotListener((snapshots, e) -> {
                if (e != null) {
                    System.err.println("Listen failed: " + e.getMessage());
                    return;
                }
                
                List<HospitalBedManagementModel> bedList = new ArrayList<>();
                if (snapshots != null) {
                    for (QueryDocumentSnapshot doc : snapshots) {
                        HospitalBedManagementModel bed = doc.toObject(HospitalBedManagementModel.class);
                        bedList.add(bed);
                    }
                }
                onDataChange.accept(bedList);
            });
    }

    public void addOrUpdateBed(String hospitalEmail, HospitalBedManagementModel bed, Runnable onSuccess) {
        db.collection("hospitals").document(hospitalEmail).collection("beds")
            .document(bed.getBedNo()) // Document ID = Bed Number
            .set(bed)
            .addListener(() -> {
                if (onSuccess != null) onSuccess.run();
            }, Runnable::run);
    }
}
