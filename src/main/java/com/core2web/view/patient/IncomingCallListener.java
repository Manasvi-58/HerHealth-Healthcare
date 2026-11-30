package com.core2web.view.patient;

import com.core2web.config.FirebaseConfig;
import com.core2web.model.user.UserSession;
import com.google.cloud.firestore.*;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.awt.Desktop;
import java.net.URI;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * In-app incoming call overlay (NO separate Stage window).
 * Listens VideoCalls for patientEmail and shows Answer/Decline on dashboard StackPane.
 */
public class IncomingCallListener {

    private static ListenerRegistration registration;
    private static StackPane hostRoot;          // PatientDashboard mainRoot
    private static StackPane activeOverlay;     // current call UI
    private static final Set<String> handledIds = new HashSet<>();
    private static Timeline pulseTimer;
    private static Timeline autoMissTimer;
    private static String listeningEmail = null;
    private static String activeCallId = null;

    private static final String PRIMARY_PINK = "#b7135b";
    private static final String DARK = "#3d1f2b";

    /** Pass PatientDashboard StackPane root */
    public static void start(StackPane dashboardRoot) {
        hostRoot = dashboardRoot;

        String email = UserSession.getLoggedInEmail();
        if (email == null || email.isBlank()) {
            System.out.println("⚠ IncomingCallListener: no email");
            return;
        }
        startForEmail(email.trim().toLowerCase());
    }

    public static void startForEmail(String patientEmailRaw) {
        if (patientEmailRaw == null || patientEmailRaw.isBlank()) return;
        String patientEmail = patientEmailRaw.trim().toLowerCase();

        if (patientEmail.equals(listeningEmail) && registration != null) {
            System.out.println("ℹ Listener already active for " + patientEmail);
            return;
        }

        stop(false);
        listeningEmail = patientEmail;
        handledIds.clear();

        Firestore db = FirebaseConfig.getFirestore();

        try {
            // single field query → no composite index
            registration = db.collection("VideoCalls")
                    .whereEqualTo("patientEmail", patientEmail)
                    .addSnapshotListener((snapshots, error) -> {
                        if (error != null) {
                            System.err.println("❌ listener error: " + error.getMessage());
                            return;
                        }
                        if (snapshots == null) return;

                        for (DocumentChange dc : snapshots.getDocumentChanges()) {
                            QueryDocumentSnapshot doc = dc.getDocument();
                            String status = safe(doc.getString("status"), "");
                            String callId = doc.getId();

                            // RINGING → show overlay
                            if ("RINGING".equalsIgnoreCase(status)) {
                                if (dc.getType() == DocumentChange.Type.ADDED
                                        || dc.getType() == DocumentChange.Type.MODIFIED) {
                                    handleRinging(doc);
                                }
                            }

                            // Doctor ended / declined / missed → close UI
                            if (callId.equals(activeCallId)) {
                                if ("ENDED".equalsIgnoreCase(status)
                                        || "DECLINED".equalsIgnoreCase(status)
                                        || "MISSED".equalsIgnoreCase(status)
                                        || "CANCELLED".equalsIgnoreCase(status)) {
                                    System.out.println("📴 Call " + callId + " → " + status + " (close patient UI)");
                                    Platform.runLater(() -> hideOverlay(true));
                                }
                            }
                        }
                    });

            System.out.println("✅ IncomingCallListener started for " + patientEmail);
            pollOnce(patientEmail);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void pollOnce(String patientEmail) {
        new Thread(() -> {
            try {
                var docs = FirebaseConfig.getFirestore()
                        .collection("VideoCalls")
                        .whereEqualTo("patientEmail", patientEmail)
                        .get().get().getDocuments();
                for (QueryDocumentSnapshot doc : docs) {
                    if ("RINGING".equalsIgnoreCase(safe(doc.getString("status"), ""))) {
                        handleRinging(doc);
                    }
                }
            } catch (Exception e) {
                System.err.println("pollOnce: " + e.getMessage());
            }
        }).start();
    }

    private static void handleRinging(QueryDocumentSnapshot doc) {
        String callId = doc.getId();
        synchronized (handledIds) {
            if (handledIds.contains(callId)) return;
            handledIds.add(callId);
        }

        String doctorName = safe(doc.getString("doctorName"), "Doctor");
        String roomUrl = safe(doc.getString("roomUrl"), "");
        String roomId = safe(doc.getString("roomId"), "");
        activeCallId = callId;

        System.out.println("📞 RINGING " + callId + " doctor=" + doctorName);

        Platform.runLater(() -> showOverlay(callId, doctorName, roomUrl, roomId));
    }

    private static void showOverlay(String callId, String doctorName, String roomUrl, String roomId) {
        if (hostRoot == null) {
            System.err.println("❌ hostRoot is null — call IncomingCallListener.start(mainRoot)");
            return;
        }

        hideOverlay(false); // remove old without clearing activeCallId wrongly

        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.55);");
        overlay.setPrefSize(hostRoot.getWidth(), hostRoot.getHeight());

        // keep full size with root
        overlay.prefWidthProperty().bind(hostRoot.widthProperty());
        overlay.prefHeightProperty().bind(hostRoot.heightProperty());

        VBox card = new VBox(18);
        card.setPadding(new Insets(28));
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(380);
        card.setMaxHeight(360);
        card.setStyle(
                "-fx-background-color: #ffffff;" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + PRIMARY_PINK + ";" +
                "-fx-border-radius: 22;" +
                "-fx-border-width: 2;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 25, 0.2, 0, 6);"
        );

        StackPane iconWrap = new StackPane();
        Circle bg = new Circle(45, Color.web(PRIMARY_PINK, 0.15));
        Circle inner = new Circle(35, Color.web(PRIMARY_PINK));
        Label icon = new Label("📹");
        icon.setStyle("-fx-font-size: 32px;");
        iconWrap.getChildren().addAll(bg, inner, icon);

        pulseTimer = new Timeline(
                new KeyFrame(Duration.ZERO, e -> bg.setRadius(45)),
                new KeyFrame(Duration.seconds(0.6), e -> bg.setRadius(58)),
                new KeyFrame(Duration.seconds(1.2), e -> bg.setRadius(45))
        );
        pulseTimer.setCycleCount(Animation.INDEFINITE);
        pulseTimer.play();

        Label ringingLbl = new Label("Incoming Video Call");
        ringingLbl.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        ringingLbl.setStyle("-fx-text-fill: " + PRIMARY_PINK + ";");

        Label docLbl = new Label(doctorName);
        docLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        docLbl.setStyle("-fx-text-fill: " + DARK + ";");

        Label roomLbl = new Label("Room: " + roomId);
        roomLbl.setWrapText(true);
        roomLbl.setStyle("-fx-text-fill: #855065; -fx-font-size: 11px;");

        HBox btnRow = new HBox(18);
        btnRow.setAlignment(Pos.CENTER);

        Button decline = new Button("✕  Decline");
        decline.setStyle(
                "-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-background-radius: 26;" +
                "-fx-padding: 12 24; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 13px;"
        );
        decline.setOnAction(e -> {
            updateCallStatus(callId, "DECLINED");
            hideOverlay(true);
        });

        Button answer = new Button("✓  Answer");
        answer.setStyle(
                "-fx-background-color: #00796b; -fx-text-fill: white; -fx-background-radius: 26;" +
                "-fx-padding: 12 24; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 13px;"
        );
        answer.setOnAction(e -> {
            updateCallStatus(callId, "ACCEPTED");
            openCallInBrowser(roomUrl);
            // keep listening so doctor END still closes UI state
            hideOverlay(false);
            activeCallId = callId; // still track end
            showInCallBanner(callId, doctorName, roomUrl);
        });

        btnRow.getChildren().addAll(decline, answer);
        card.getChildren().addAll(iconWrap, ringingLbl, docLbl, roomLbl, btnRow);

        StackPane.setAlignment(card, Pos.CENTER);
        overlay.getChildren().add(card);

        // block clicks to dashboard behind
        overlay.setMouseTransparent(false);

        activeOverlay = overlay;
        hostRoot.getChildren().add(overlay);

        // auto miss 60s
        if (autoMissTimer != null) autoMissTimer.stop();
        autoMissTimer = new Timeline(new KeyFrame(Duration.seconds(60), e -> {
            updateCallStatus(callId, "MISSED");
            hideOverlay(true);
        }));
        autoMissTimer.setCycleCount(1);
        autoMissTimer.play();
    }

    /** Small non-blocking banner after Answer (optional) */
    private static void showInCallBanner(String callId, String doctorName, String roomUrl) {
        if (hostRoot == null) return;

        HBox banner = new HBox(12);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setPadding(new Insets(12, 18, 12, 18));
        banner.setMaxWidth(420);
        banner.setStyle(
                "-fx-background-color: " + DARK + ";" +
                "-fx-background-radius: 14;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 12, 0.2, 0, 3);"
        );
        banner.setId("inCallBanner");

        Label t = new Label("In call with " + doctorName);
        t.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button rejoin = new Button("Open Call");
        rejoin.setStyle("-fx-background-color: #00796b; -fx-text-fill: white; -fx-background-radius: 14; -fx-cursor: hand;");
        rejoin.setOnAction(e -> openCallInBrowser(roomUrl));

        Button leave = new Button("Leave");
        leave.setStyle("-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-background-radius: 14; -fx-cursor: hand;");
        leave.setOnAction(e -> {
            updateCallStatus(callId, "ENDED");
            removeBanner();
            activeCallId = null;
        });

        banner.getChildren().addAll(t, sp, rejoin, leave);
        StackPane.setAlignment(banner, Pos.TOP_CENTER);
        StackPane.setMargin(banner, new Insets(18, 0, 0, 0));

        removeBanner();
        hostRoot.getChildren().add(banner);
    }

    private static void removeBanner() {
        if (hostRoot == null) return;
        hostRoot.getChildren().removeIf(n -> "inCallBanner".equals(n.getId()));
    }

    private static void hideOverlay(boolean clearActiveCall) {
        if (pulseTimer != null) {
            try { pulseTimer.stop(); } catch (Exception ignored) {}
            pulseTimer = null;
        }
        if (autoMissTimer != null) {
            try { autoMissTimer.stop(); } catch (Exception ignored) {}
            autoMissTimer = null;
        }
        if (hostRoot != null && activeOverlay != null) {
            hostRoot.getChildren().remove(activeOverlay);
        }
        activeOverlay = null;
        if (clearActiveCall) {
            removeBanner();
            activeCallId = null;
        }
    }

    public static void stop() {
        stop(true);
    }

    private static void stop(boolean clearAll) {
        if (registration != null) {
            try { registration.remove(); } catch (Exception ignored) {}
            registration = null;
        }
        hideOverlay(true);
        if (clearAll) {
            listeningEmail = null;
            handledIds.clear();
        }
    }

    private static void openCallInBrowser(String url) {
        if (url == null || url.isBlank()) return;
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            }
        } catch (Exception e) {
            System.err.println("Open call error: " + e.getMessage());
        }
    }

    private static void updateCallStatus(String callId, String status) {
        new Thread(() -> {
            try {
                Map<String, Object> upd = new HashMap<>();
                upd.put("status", status);
                upd.put("respondedAt", FieldValue.serverTimestamp());
                FirebaseConfig.getFirestore()
                        .collection("VideoCalls")
                        .document(callId)
                        .update(upd)
                        .get();
                System.out.println("Call " + callId + " → " + status);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private static String safe(String s, String def) {
        return (s == null || s.isBlank()) ? def : s;
    }
}
