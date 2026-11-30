package com.core2web.dao.hospitaldao;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.cloud.FirestoreClient;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class HospitalProfileDao {

    private final Firestore db;
    private static final String COLLECTION = "hospitals";

    public HospitalProfileDao() {
        this.db = FirestoreClient.getFirestore();
    }

    public void listenHospitalProfile(String emailId, Consumer<HospitalProfileData> onDataChange) {
        db.collection(COLLECTION).document(emailId)
            .addSnapshotListener((snapshot, e) -> {
                if (e != null) {
                    System.err.println("Listen failed: " + e.getMessage());
                    return;
                }
                if (snapshot != null && snapshot.exists()) {
                    HospitalProfileData data = new HospitalProfileData();
                    data.hospitalName = getStr(snapshot, "hospitalName");
                    data.address = getStr(snapshot, "address");
                    data.regNumber = getStr(snapshot, "registrationNo");
                    data.licenseNumber = getStr(snapshot, "licenseNo");
                    data.contactNumber = getStr(snapshot, "contactNo");
                    data.emergencyNumber = getStr(snapshot, "emergencyNo");
                    data.email = getStr(snapshot, "email");
                    data.workingHours = getStr(snapshot, "workingHr");
                    data.description = getStr(snapshot, "about");
                    
                    data.profileImageUrl = getStr(snapshot, "profileImageUrl");

                    if (snapshot.contains("facilityPhotos")) {
                        data.facilityPhotos = (Map<String, String>) snapshot.get("facilityPhotos");
                    }

                    onDataChange.accept(data);
                }
            });
    }

    public void updateProfile(String emailId, HospitalProfileData data, Runnable onSuccess) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("hospitalName", data.hospitalName);
        updates.put("address", data.address);
        updates.put("registrationNo", data.regNumber);
        updates.put("licenseNo", data.licenseNumber);
        updates.put("contactNo", data.contactNumber);
        updates.put("emergencyNo", data.emergencyNumber);
        updates.put("email", data.email);
        updates.put("workingHr", data.workingHours);
        updates.put("about", data.description);

        db.collection(COLLECTION).document(emailId).update(updates)
            .addListener(() -> { if (onSuccess != null) onSuccess.run(); }, Runnable::run);
    }

    public void updateProfileImage(String emailId, String imageUrl, Runnable onSuccess) {
        db.collection(COLLECTION).document(emailId).update("profileImageUrl", imageUrl)
            .addListener(() -> { if (onSuccess != null) onSuccess.run(); }, Runnable::run);
    }

    public void updateFacilityPhoto(String emailId, String label, String imageUrl, Runnable onSuccess) {
        String fieldPath = "facilityPhotos." + label;
        db.collection(COLLECTION).document(emailId).update(fieldPath, imageUrl)
            .addListener(() -> { if (onSuccess != null) onSuccess.run(); }, Runnable::run);
    }

    private String getStr(DocumentSnapshot snap, String key) {
        String val = snap.getString(key);
        return val != null ? val : "";
    }

    public static class HospitalProfileData {
        public String hospitalName = "";
        public String address = "";
        public String regNumber = "";
        public String licenseNumber = "";
        public String contactNumber = "";
        public String emergencyNumber = "";
        public String email = "";
        public String workingHours = "";
        public String description = "";
        public String profileImageUrl = ""; // 👈 For Main Logo
        public Map<String, String> facilityPhotos = new HashMap<>(); // 👈 For Gallery
    }
}
