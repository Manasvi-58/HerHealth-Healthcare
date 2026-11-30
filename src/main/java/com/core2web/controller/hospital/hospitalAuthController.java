
package com.core2web.controller.hospital;

import com.core2web.config.AppConfig;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;
import com.core2web.model.hospital.HospitalDB;

public class hospitalAuthController {

    private static final String FIREBASE_API_KEY = AppConfig.get("FIREBASE_API_KEY");
    private static final String PROJECT_ID = AppConfig.get("FIREBASE_PROJECT_ID");
    private final HttpClient client = HttpClient.newHttpClient();

    /**
     */
    public boolean registerHospitalInFirebase(HospitalDB hospital, String password) {
        try {
            if (hospital == null || hospital.getEmail() == null || password == null) {
                System.err.println("❌ Invalid Hospital Object or Password!");
                return false;
            }

            // ========== 1) Firebase Auth SignUp ==========
            String signUpUrl = "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=" + FIREBASE_API_KEY;

            JSONObject signUpBody = new JSONObject();
            signUpBody.put("email", hospital.getEmail());
            signUpBody.put("password", password);
            signUpBody.put("returnSecureToken", true);

            HttpRequest signUpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(signUpUrl))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(signUpBody.toString()))
                    .build();

            HttpResponse<String> signUpResponse = client.send(signUpRequest, HttpResponse.BodyHandlers.ofString());

            System.out.println("📝 SignUp Status Code: " + signUpResponse.statusCode());
            System.out.println("📝 SignUp Response: " + signUpResponse.body());

            if (signUpResponse.statusCode() != 200) {
                System.err.println("❌ Firebase SignUp Failed!");
                return false;
            }

            JSONObject signUpJson = new JSONObject(signUpResponse.body());
            String localId = signUpJson.getString("localId");   // UID
            String idToken = signUpJson.getString("idToken");   // Auth token
            hospital.setUid(localId);

            String docId = hospital.getHospitalName().trim().replace("/", "-");
            String encodedDocId = URLEncoder.encode(docId, StandardCharsets.UTF_8);

            String firestoreUrl = "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
                    "/databases/(default)/documents/hospitals?documentId=" + encodedDocId;

            // Firestore format fields mapping
            Map<String, Object> fields = new HashMap<>();
            fields.put("hospitalName", mapValue(hospital.getHospitalName()));
            fields.put("address", mapValue(hospital.getAddress()));
            fields.put("registrationNo", mapValue(hospital.getRegistrationNo()));
            fields.put("licenseNo", mapValue(hospital.getLicenseNo()));
            fields.put("contactNo", mapValue(hospital.getContactNo()));
            fields.put("emergencyNo", mapValue(hospital.getEmergencyNo()));
            fields.put("email", mapValue(hospital.getEmail()));
            fields.put("workingHr", mapValue(hospital.getWorkingHr()));
            fields.put("about", mapValue(hospital.getAbout()));
            fields.put("role", mapValue("Hospital"));
            fields.put("uid", mapValue(localId));

            JSONObject document = new JSONObject();
            document.put("fields", fields);

            HttpRequest firestoreRequest = HttpRequest.newBuilder()
                    .uri(URI.create(firestoreUrl))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + idToken)
                    .POST(HttpRequest.BodyPublishers.ofString(document.toString()))
                    .build();

            HttpResponse<String> firestoreResponse = client.send(firestoreRequest, HttpResponse.BodyHandlers.ofString());

            System.out.println("🔥 Firestore Status Code: " + firestoreResponse.statusCode());
            System.out.println("🔥 Firestore Response: " + firestoreResponse.body());

            if (firestoreResponse.statusCode() == 200) {
                System.out.println("✅ Hospital Registered Successfully with Doc ID (Name): " + docId);
                return true;
            } else {
                System.err.println("❌ Firestore Save Failed!");
                return false;
            }

        } catch (Exception e) {
            System.err.println("❌ Error in registerHospitalInFirebase: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Helper method for Firestore JSON structure
    private Map<String, Object> mapValue(String value) {
        Map<String, Object> map = new HashMap<>();
        map.put("stringValue", value == null ? "" : value);
        return map;
    }

    /**
     * Hospital Login (Firebase Auth)
     */
    public boolean loginHospital(String email, String password) {
        try {
            String signInUrl = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + FIREBASE_API_KEY;

            JSONObject body = new JSONObject();
            body.put("email", email);
            body.put("password", password);
            body.put("returnSecureToken", true);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(signInUrl))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("🔐 SignIn Status Code: " + response.statusCode());
            System.out.println("🔐 SignIn Response: " + response.body());

            return response.statusCode() == 200;

        } catch (Exception e) {
            System.err.println("❌ Login Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
