
package com.core2web.controller.patient;

import com.core2web.dao.patientdao.MedicalRecordDAO;
import com.core2web.model.patient.MedicalRecord;
import com.core2web.model.patient.RecordMarker;
import com.core2web.model.user.UserSession;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecordController {

    private final MedicalRecordDAO dao;
    private final List<MedicalRecord> cachedRecords;
    private String overrideEmail;

    public MedicalRecordController() {
        this.dao = new MedicalRecordDAO();
        this.cachedRecords = new ArrayList<>();
    }

    public MedicalRecordController(String userEmail) {
        this();
        setCurrentUser(userEmail);
    }

    public void setCurrentUser(String email) {
        if (email == null || email.trim().isEmpty()) {
            System.err.println("[Controller WARN] setCurrentUser called with empty email.");
            return;
        }
        this.overrideEmail = email.trim().toLowerCase();
        UserSession.getInstance().setEmail(this.overrideEmail);
        cachedRecords.clear();
        System.out.println("[Controller INFO] Current user set to: " + this.overrideEmail);
    }

    private String getLoggedInEmail() {
        if (overrideEmail != null && !overrideEmail.isEmpty()) {
            return overrideEmail;
        }

        String sessionEmail = UserSession.getLoggedInEmail();
        if (sessionEmail == null || sessionEmail.trim().isEmpty()) {
            sessionEmail = UserSession.getEmail();
        }

        if (sessionEmail == null || sessionEmail.trim().isEmpty()) {
            System.err.println("[Controller ERROR] No user email found in UserSession or Controller!");
            return null;
        }
        return sessionEmail.trim().toLowerCase();
    }

    public String getCurrentUserEmail() {
        return getLoggedInEmail();
    }

    public List<MedicalRecord> loadRecords() {
        String email = getLoggedInEmail();
        if (email == null) {
            System.err.println("[Controller ERROR] Cannot load records — email missing.");
            return new ArrayList<>();
        }

        System.out.println("[Controller INFO] Loading records for: " + email);
        List<MedicalRecord> fresh = dao.getRecordsByEmail(email);
        cachedRecords.clear();
        cachedRecords.addAll(fresh);
        return cachedRecords;
    }

    public List<MedicalRecord> getCachedRecords() {
        return cachedRecords;
    }

    /**
     * ✅ Save new record → File upload to Cloudinary → URL saved in Firestore
     */
    public boolean saveRecord(String reportName, String date, String provider,
                              String statusText, String statusColor, String statusBg,
                              String summary, File file, List<RecordMarker> markers) {

        String email = getLoggedInEmail();
        if (email == null) {
            System.err.println("🚨 [Controller ERROR] Save Failed: email is NULL!");
            return false;
        }

        System.out.println("[Controller INFO] Saving record for: " + email);

        MedicalRecord record = new MedicalRecord(email, reportName, date, provider, statusText, summary);
        record.setStatusColor(statusColor);
        record.setStatusBg(statusBg);

        if (markers != null) {
            record.setMarkers(markers);
        }

        // STEP 1: Upload file to CLOUDINARY & get URL
        if (file != null && file.exists()) {
            System.out.println("[Controller INFO] Uploading file to Cloudinary: " + file.getName());
            String fileUrl = dao.uploadFile(email, file);

            if (fileUrl != null && !fileUrl.isEmpty()) {
                record.setFileUrl(fileUrl);
                record.setFileName(file.getName());
                System.out.println("✅ [Controller INFO] Cloudinary URL saved: " + fileUrl);
            } else {
                System.err.println("⚠️ [Controller WARNING] Cloudinary upload failed. Saving without file URL.");
            }
        } else {
            System.err.println("⚠️ [Controller WARNING] No file provided.");
        }

        // STEP 2: Save Firestore document with URL
        boolean ok = dao.saveRecord(record);
        if (ok) {
            cachedRecords.add(0, record);
            System.out.println("✅ [Controller SUCCESS] Record saved for " + email);
        } else {
            System.err.println("❌ [Controller ERROR] Firestore save failed.");
        }
        return ok;
    }

    public boolean deleteRecord(MedicalRecord record) {
        String email = getLoggedInEmail();
        if (email == null || record == null || record.getRecordId() == null) {
            System.err.println("[Controller ERROR] Delete failed — missing email or recordId.");
            return false;
        }

        boolean deleted = dao.deleteRecord(email, record.getRecordId());
        if (deleted) {
            cachedRecords.remove(record);
            System.out.println("✅ [Controller SUCCESS] Record deleted.");
        }
        return deleted;
    }
}
