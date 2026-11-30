package com.core2web.controller.hospital;

import com.core2web.config.AppConfig;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.json.JSONObject;

import com.core2web.dao.hospitaldao.HospitalDao;
import com.core2web.model.hospital.HospitalDB;

public class HospitalController {

    private static final String FIREBASE_API_KEY =
            AppConfig.get("FIREBASE_API_KEY");

    private final HttpClient client = HttpClient.newHttpClient();

    private final HospitalDao hospitalDao = new HospitalDao();

    /**
     * Hospital Registration
     *
     *    Example: HH-HOS-001
     * 6. Firestore Document ID = Hospital Email
     */
    public boolean registerHospitalInFirebase(HospitalDB hospital, String password) {

        try {

            if (hospital == null) {
                System.err.println("❌ Hospital object is null!");
                return false;
            }

            if (hospital.getEmail() == null ||
                    hospital.getEmail().trim().isEmpty()) {

                System.err.println("❌ Hospital email is empty!");
                return false;
            }

            if (password == null || password.trim().isEmpty()) {
                System.err.println("❌ Password is empty!");
                return false;
            }

            String signUpUrl =
                    "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key="
                            + FIREBASE_API_KEY;

            JSONObject signUpBody = new JSONObject();

            signUpBody.put(
                    "email",
                    hospital.getEmail().trim()
            );

            signUpBody.put(
                    "password",
                    password
            );

            signUpBody.put(
                    "returnSecureToken",
                    true
            );

            HttpRequest signUpRequest =
                    HttpRequest.newBuilder()
                            .uri(URI.create(signUpUrl))
                            .header(
                                    "Content-Type",
                                    "application/json"
                            )
                            .POST(
                                    HttpRequest.BodyPublishers
                                            .ofString(signUpBody.toString())
                            )
                            .build();

            HttpResponse<String> signUpResponse =
                    client.send(
                            signUpRequest,
                            HttpResponse.BodyHandlers.ofString()
                    );

            System.out.println(
                    "📝 SignUp Status Code: "
                            + signUpResponse.statusCode()
            );

            System.out.println(
                    "📝 SignUp Response: "
                            + signUpResponse.body()
            );

            if (signUpResponse.statusCode() != 200) {

                System.err.println(
                        "❌ Firebase SignUp Failed!"
                );

                return false;
            }

            JSONObject signUpJson =
                    new JSONObject(signUpResponse.body());

            String localId =
                    signUpJson.getString("localId");

            System.out.println(
                    "✅ Firebase UID: " + localId
            );

            hospital.setUid(localId);

            /*
             *
             * HospitalCounter
             *      ↓
             * HH-HOS-001
             *
             *
             * Document ID = Hospital Email
             */

            boolean saved =
                    hospitalDao.dataSave(hospital);

            if (saved) {

                System.out.println(
                        "✅ Hospital Registered Successfully!"
                );

                System.out.println(
                        "✅ Hospital ID: "
                                + hospital.getHospitalId()
                );

                System.out.println(
                        "✅ Hospital Email: "
                                + hospital.getEmail()
                );

                return true;

            } else {

                System.err.println(
                        "❌ Hospital Firestore Save Failed!"
                );

                return false;
            }

        } catch (Exception e) {

            System.err.println(
                    "❌ Error in registerHospitalInFirebase: "
                            + e.getMessage()
            );

            e.printStackTrace();

            return false;
        }
    }

    /**
     * Hospital Login
     */
    public boolean loginHospital(
            String email,
            String password) {

        try {

            String signInUrl =
                    "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key="
                            + FIREBASE_API_KEY;

            JSONObject body =
                    new JSONObject();

            body.put(
                    "email",
                    email
            );

            body.put(
                    "password",
                    password
            );

            body.put(
                    "returnSecureToken",
                    true
            );

            HttpRequest request =
                    HttpRequest.newBuilder()
                            .uri(URI.create(signInUrl))
                            .header(
                                    "Content-Type",
                                    "application/json"
                            )
                            .POST(
                                    HttpRequest.BodyPublishers
                                            .ofString(body.toString())
                            )
                            .build();

            HttpResponse<String> response =
                    client.send(
                            request,
                            HttpResponse.BodyHandlers.ofString()
                    );

            System.out.println(
                    "🔐 SignIn Status Code: "
                            + response.statusCode()
            );

            System.out.println(
                    "🔐 SignIn Response: "
                            + response.body()
            );

            return response.statusCode() == 200;

        } catch (Exception e) {

            System.err.println(
                    "❌ Login Error: "
                            + e.getMessage()
            );

            e.printStackTrace();

            return false;
        }
    }
}
