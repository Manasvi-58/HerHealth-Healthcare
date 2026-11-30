
package com.core2web.dao.user;

import com.core2web.config.FirebaseConfig;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;

import java.util.HashMap;
import java.util.Map;

public class UserDao {

    private static final String COLLECTION = "User";
    private Firestore db = FirebaseConfig.getFirestore();

    public void saveUser(String email, String role, String name) {
        try {
            if (email == null || email.trim().isEmpty()) {
                System.err.println("❌ UserDao: email empty");
                return;
            }

            String docId = email.trim().toLowerCase();

            Map<String, Object> data = new HashMap<>();
            data.put("email", docId);
            data.put("role", role);
            data.put("name", name != null ? name : "");

            db.collection(COLLECTION)
              .document(docId)
              .set(data)
              .get();

            System.out.println("✅ User collection saved: " + docId + " | role=" + role);
        } catch (Exception e) {
            System.err.println("❌ UserDao saveUser error:");
            e.printStackTrace();
        }
    }

    public String getRoleByEmail(String email) {
        try {
            if (email == null || email.trim().isEmpty()) {
                return null;
            }

            String docId = email.trim().toLowerCase();
            DocumentSnapshot doc = db.collection(COLLECTION)
                    .document(docId)
                    .get()
                    .get();

            if (doc.exists()) {
                String role = doc.getString("role");
                System.out.println("🔍 User role for " + docId + " = " + role);
                return role;
            }

            System.out.println("⚠ No User doc for: " + docId);
            return null;
        } catch (Exception e) {
            System.err.println("❌ UserDao getRoleByEmail error:");
            e.printStackTrace();
            return null;
        }
    }
    public String getNameByEmail(String email) {
    return null;
}
    public Map<String, Object> getUserByEmail(String email) {
        try {
            if (email == null || email.trim().isEmpty()) {
                return null;
            }

            String docId = email.trim().toLowerCase();
            DocumentSnapshot doc = db.collection(COLLECTION)
                    .document(docId)
                    .get()
                    .get();

            if (doc.exists()) {
                return doc.getData();
            }

            return null;
        } catch (Exception e) {
            System.err.println("❌ UserDao getUserByEmail error:");
            e.printStackTrace();
            return null;
        }
    }
}
