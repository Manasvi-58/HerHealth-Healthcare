
    
package com.core2web.dao.hospitaldao;

import com.core2web.model.hospital.HospitalNetworkModel;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.firebase.cloud.FirestoreClient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class HospitalNetworkDao {

    private final Firestore db;

    public HospitalNetworkDao() {
        this.db = FirestoreClient.getFirestore();
    }

    public void listenToNetwork(String hospitalEmail, Consumer<List<HospitalNetworkModel>> onDataChange) {
        db.collection("hospitals").document(hospitalEmail).collection("network")
            .addSnapshotListener((snapshots, e) -> {
                if (e != null) {
                    System.err.println("Listen failed: " + e.getMessage());
                    return;
                }
                
                List<HospitalNetworkModel> networkList = new ArrayList<>();
                if (snapshots != null) {
                    for (QueryDocumentSnapshot doc : snapshots) {
                        HospitalNetworkModel hospital = doc.toObject(HospitalNetworkModel.class);
                        hospital.setId(doc.getId());
                        networkList.add(hospital);
                    }
                }
                onDataChange.accept(networkList);
            });
    }

    public void addPartnerHospital(String hospitalEmail, HospitalNetworkModel hospital, Runnable onSuccess) {
        db.collection("hospitals").document(hospitalEmail).collection("network")
            .add(hospital) // Auto-generates ID in Firebase
            .addListener(() -> {
                if (onSuccess != null) onSuccess.run();
            }, Runnable::run);
    }
}
