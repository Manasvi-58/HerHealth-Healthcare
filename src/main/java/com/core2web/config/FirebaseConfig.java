package com.core2web.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FirebaseConfig {
    private static Firestore db;

    private FirebaseConfig() {
    }

    public static synchronized void initializeFirebase() {
        try {
            if (FirebaseApp.getApps().isEmpty()) {
                String credentialsPath = AppConfig.get("FIREBASE_SERVICE_ACCOUNT_PATH");
                if (credentialsPath.isBlank()) {
                    throw new IllegalStateException("Set FIREBASE_SERVICE_ACCOUNT_PATH in your .env file.");
                }

                Path path = Path.of(credentialsPath).toAbsolutePath().normalize();
                if (!Files.isRegularFile(path)) {
                    throw new IllegalStateException("Firebase service-account file not found: " + path);
                }

                try (InputStream serviceAccount = new FileInputStream(path.toFile())) {
                    FirebaseOptions options = FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                            .setDatabaseUrl(AppConfig.get("FIREBASE_DATABASE_URL"))
                            .setStorageBucket(AppConfig.get("FIREBASE_STORAGE_BUCKET"))
                            .build();
                    FirebaseApp.initializeApp(options);
                }
            }
            db = FirestoreClient.getFirestore();
        } catch (Exception e) {
            System.err.println("Firebase initialization failed: " + e.getMessage());
            throw new IllegalStateException("Unable to initialize Firebase.", e);
        }
    }

    public static Firestore getFirestore() {
        if (db == null) {
            initializeFirebase();
        }
        return db;
    }
}
