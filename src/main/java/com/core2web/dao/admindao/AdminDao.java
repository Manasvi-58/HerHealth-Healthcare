

//             db.collection("Admin")

package com.core2web.dao.admindao;

import com.core2web.config.FirebaseConfig;
import com.core2web.model.admin.AdminDB;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;

import java.util.List;

public class AdminDao {

    private Firestore db = FirebaseConfig.getFirestore();

    public void dataSave(AdminDB adminDB) {
        try {
            String docId = adminDB.getFullName();
            if (docId == null || docId.trim().isEmpty()) {
                docId = adminDB.getEmail();
            }

            db.collection("Admin")
              .document(adminDB.getEmail())
              .set(adminDB)
              .get();

            System.out.println("✅ Admin Data Inserted Successfully!");
        } catch (Exception e) {
            System.err.println("❌ AdminDao Save Error:");
            e.printStackTrace();
        }
    }

    // Check whether the email belongs to an administrator.
    public boolean isAdminExists(String email) {
        try {
            if (email == null || email.trim().isEmpty()) {
                return false;
            }

            String normalizedEmail = email.trim();
            ApiFuture<QuerySnapshot> future = db.collection("Admin")
                    .get();

            List<QueryDocumentSnapshot> docs = future.get().getDocuments();
            boolean exists = docs != null && docs.stream().anyMatch(doc -> {
                String storedEmail = doc.getString("email");
                return storedEmail != null
                        && storedEmail.equalsIgnoreCase(normalizedEmail);
            });

            System.out.println("🔍 Admin check for email=" + email + " → " + exists);
            return exists;

        } catch (Exception e) {
            System.err.println("❌ Admin exists check failed:");
            e.printStackTrace();
            return false;
        }
    }
}
