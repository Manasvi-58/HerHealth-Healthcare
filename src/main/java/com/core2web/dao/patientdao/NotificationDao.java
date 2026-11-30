
package com.core2web.dao.patientdao;

import com.core2web.model.patient.AppNotification;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class NotificationDao {

    private static final String COLLECTION = "Notifications";
    private final Firestore db;
    private final List<ListenerRegistration> activeListeners = new CopyOnWriteArrayList<>();

    public NotificationDao() {
        this.db = FirestoreClient.getFirestore();
    }

    public String saveNotification(AppNotification n) {
        try {
            DocumentReference ref = db.collection(COLLECTION).document();
            n.setId(ref.getId());

            Map<String, Object> data = new HashMap<>();
            data.put("id", ref.getId());
            data.put("forEmail", n.getForEmail());
            data.put("title", n.getTitle());
            data.put("message", n.getMessage());
            data.put("date", n.getDate() != null ? n.getDate() : LocalDate.now().toString());
            data.put("read", false);
            data.put("timestamp", System.currentTimeMillis());
            data.put("type", n.getType() != null ? n.getType() : "TASK_REMINDER");

            ref.set(data).get();
            return ref.getId();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public int getUnreadCount(String email) {
        try {
            ApiFuture<QuerySnapshot> future = db.collection(COLLECTION)
                    .whereEqualTo("forEmail", email)
                    .whereEqualTo("read", false)
                    .get();
            return future.get().size();
        } catch (Exception e) {
            return 0;
        }
    }

    public List<AppNotification> getNotifications(String email, int limit) {
        List<AppNotification> list = new ArrayList<>();
        try {
            // NO orderBy → no composite index needed
            ApiFuture<QuerySnapshot> future = db.collection(COLLECTION)
                    .whereEqualTo("forEmail", email)
                    .get();

            for (DocumentSnapshot doc : future.get().getDocuments()) {
                AppNotification n = doc.toObject(AppNotification.class);
                if (n != null) {
                    n.setId(doc.getId());
                    list.add(n);
                }
            }

            list.sort((a, b) -> Long.compare(
                    b.getTimestamp(),
                    a.getTimestamp()
            ));

            if (list.size() > limit) {
                return new ArrayList<>(list.subList(0, limit));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public void markAsRead(String notificationId) {
        try {
            if (notificationId == null || notificationId.isBlank()) return;
            db.collection(COLLECTION).document(notificationId).update("read", true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void markAllAsRead(String email) {
        try {
            ApiFuture<QuerySnapshot> future = db.collection(COLLECTION)
                    .whereEqualTo("forEmail", email)
                    .whereEqualTo("read", false)
                    .get();

            WriteBatch batch = db.batch();
            for (DocumentSnapshot doc : future.get().getDocuments()) {
                batch.update(doc.getReference(), "read", true);
            }
            batch.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteNotification(String notificationId) {
        try {
            if (notificationId == null || notificationId.isBlank()) return;
            db.collection(COLLECTION).document(notificationId).delete();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * REAL-TIME listener
     * IMPORTANT: only whereEqualTo(forEmail) — NO orderBy
     * Sorting is done in Java memory so index is NOT required.
     */
    public ListenerRegistration listenForNotifications(
            String email,
            Consumer<Integer> onUnreadCountChange,
            Consumer<List<AppNotification>> onListChange
    ) {
        if (email == null || email.isBlank()) return null;

        ListenerRegistration reg = db.collection(COLLECTION)
                .whereEqualTo("forEmail", email)   // ✅ only this filter
                .addSnapshotListener((snap, error) -> {
                    if (error != null) {
                        System.err.println("⚠️ Notification listener error: " + error.getMessage());
                        return;
                    }
                    if (snap == null) return;

                    List<AppNotification> list = new ArrayList<>();
                    int unread = 0;

                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        AppNotification n = doc.toObject(AppNotification.class);
                        if (n != null) {
                            n.setId(doc.getId());
                            list.add(n);
                            if (!n.isRead()) unread++;
                        }
                    }

                    // newest first
                    list.sort((a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));

                    final int unreadFinal = unread;
                    final List<AppNotification> listFinal = list;

                    javafx.application.Platform.runLater(() -> {
                        if (onUnreadCountChange != null) onUnreadCountChange.accept(unreadFinal);
                        if (onListChange != null) onListChange.accept(listFinal);
                    });
                });

        activeListeners.add(reg);
        return reg;
    }

    public void removeAllListeners() {
        for (ListenerRegistration r : activeListeners) {
            try { r.remove(); } catch (Exception ignored) {}
        }
        activeListeners.clear();
    }
}
