

    

//                 ? ""

//                     "❌ dataSave: no email — nothing saved"

//                     db.collection("Doctor")

//                         "⚠️ doctorId generation failed — "

//             ref.set(doctor)    // .set() = upsert

//                 "❌ dataSave Error: " + e.getMessage()

//                     db.collection("Doctor")

//                     && snapshot.exists()

//                 "❌ nextDoctorId Error: " + e.getMessage()

//                 "Total Doctors Fetched: "
//                 + doctorList.size()

//                 "Error fetching all doctors: "
//                 + e.getMessage()

//                     db.collection("Doctor")

//                 "✅ Total Approved Doctors Fetched (with photos): " 
//                 + doctorList.size()

//                 "❌ getAllApprovedDoctors Error: " 
//                 + e.getMessage()

//                     db.collection("Doctor")

//                 "❌ getDoctorsByStatus Error: "
//                 + e.getMessage()

//                     db.collection("Doctor")

//                 "❌ getDoctorByEmail Error: "
//                 + e.getMessage()

//     @SuppressWarnings("unchecked")

//             String email,
//             String status

//             db.collection("Doctor")

//                 "Status of " + docId(email)

//                 "❌ updateStatus Error: "
//                 + e.getMessage()

//                 "✅ Consultation details updated for " + docId(email)

//                 "❌ updateConsultationDetails Error: "
//                 + e.getMessage()

//                 "Appointments for "
//                 + doctorEmail.trim().toLowerCase()

//                 "❌ getAppointmentsByDoctor Error: "
//                 + e.getMessage()

//             db.collection("Appointments")

//                 "Appointment "
//                 + appointmentDocId

//                 "❌ updateAppointmentStatus Error: "
//                 + e.getMessage()
    

//             String email,
//             String photoUrl

//             db.collection("Doctor")

//                 "Photo URL saved for " + docId(email)

//                 "❌ updateProfilePhotoUrl Error: "
//                 + e.getMessage()

//             String email,
//             List<Map<String, Object>> documents

//             db.collection("Doctor")

//                 "❌ updateDocuments Error: "
//                 + e.getMessage()
package com.core2web.dao.doctordao;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.core2web.config.FirebaseConfig;
import com.core2web.model.doctor.DoctorDB;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.core2web.model.doctor.Appointment;

public class Doctordao {

    private final Firestore db =
            FirebaseConfig.getFirestore();

    private static String docId(String email) {
        return email == null
                ? ""
                : email.trim().toLowerCase();
    }

    // =========================================================
    // =========================================================

    public boolean dataSave(DoctorDB doctor) {

        try {

            if (doctor == null
                    || docId(doctor.getEmail()).isEmpty()) {

                System.out.println(
                    "❌ dataSave: no email — nothing saved"
                );

                return false;
            }

            DocumentReference ref =
                    db.collection("Doctor")
                      .document(docId(doctor.getEmail()));

            DocumentSnapshot existing =
                    ref.get().get();

            boolean exists =
                    (existing != null && existing.exists());

            if (exists) {

                DoctorDB old =
                        existing.toObject(DoctorDB.class);

                if (old != null) {

                    if (doctor.getStatus() == null
                            || doctor.getStatus().trim().isEmpty()) {
                        doctor.setStatus(old.getStatus());
                    }

                    if (doctor.getDoctorId() == null
                            || doctor.getDoctorId().trim().isEmpty()) {
                        doctor.setDoctorId(old.getDoctorId());
                    }

                    if (doctor.getPhotoUrl() == null) {
                        doctor.setPhotoUrl(old.getPhotoUrl());
                    }

                    if (doctor.getDocuments() == null) {
                        doctor.setDocuments(old.getDocuments());
                    }

                    // ---------------------------------------------------------
                    // PRESERVE NEW REGISTRATION FIELDS IF EMPTY IN UPDATE
                    // ---------------------------------------------------------
                    if (doctor.getConsultationFee() <= 0.0 && old.getConsultationFee() > 0.0) {
                        doctor.setConsultationFee(old.getConsultationFee());
                    }

                    if (doctor.getConsultationMode() == null 
                            || doctor.getConsultationMode().trim().isEmpty()) {
                        doctor.setConsultationMode(old.getConsultationMode());
                    }

                    if (doctor.getGender() == null 
                            || doctor.getGender().trim().isEmpty()) {
                        doctor.setGender(old.getGender());
                    }

                    if (doctor.getHospitalDepartment() == null 
                            || doctor.getHospitalDepartment().trim().isEmpty()) {
                        doctor.setHospitalDepartment(old.getHospitalDepartment());
                    }

                    if (doctor.getHospitalDesignation() == null 
                            || doctor.getHospitalDesignation().trim().isEmpty()) {
                        doctor.setHospitalDesignation(old.getHospitalDesignation());
                    }

                    // ✅ Preserve dutyStatus
                    if (doctor.getDutyStatus() == null || doctor.getDutyStatus().trim().isEmpty()) {
                        doctor.setDutyStatus(old.getDutyStatus());
                    }
                }
            }

            if (doctor.getStatus() == null
                    || doctor.getStatus().trim().isEmpty()) {
                doctor.setStatus("Pending");
            }
            
            // default duty status -> starts as "Available"
            if (doctor.getDutyStatus() == null || doctor.getDutyStatus().trim().isEmpty()) {
                doctor.setDutyStatus("Available");
            }

            if (doctor.getDoctorId() == null
                    || doctor.getDoctorId().trim().isEmpty()) {

                String generated = nextDoctorId();

                if (generated != null) {
                    doctor.setDoctorId(generated);
                } else {
                    System.out.println("⚠️ doctorId generation failed");
                }
            }

            ref.set(doctor).get();       // wait until saved

            System.out.println(
                "✅ Doctor saved: " + docId(doctor.getEmail())
                + " | status: " + doctor.getStatus()
                + " | duty: " + doctor.getDutyStatus()
            );

            return true;

        } catch (Exception e) {
            System.out.println(
                "❌ dataSave Error: " + e.getMessage()
            );
            e.printStackTrace();
            return false;
        }
    }

    public String nextDoctorId() {

        try {

            DocumentReference counterRef =
                    db.collection("Doctor")
                      .document("DoctorCounter");

            DocumentSnapshot snapshot =
                    counterRef.get().get();

            long next = 1;

            if (snapshot != null
                    && snapshot.exists()
                    && snapshot.contains("lastDoctorNumber")) {

                Object value =
                        snapshot.get("lastDoctorNumber");

                if (value instanceof Number) {
                    next = ((Number) value).longValue() + 1;
                }
            }

            if (snapshot == null || !snapshot.exists()) {
                counterRef.set(
                        Map.of("lastDoctorNumber", next)
                ).get();
            } else {
                counterRef.update(
                        "lastDoctorNumber", next
                ).get();
            }

            return String.format("DOC-%03d", next);

        } catch (Exception e) {
            System.out.println("❌ nextDoctorId Error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public List<DoctorDB> getAllDoctors() {
        List<DoctorDB> doctorList = new ArrayList<>();
        try {
            ApiFuture<QuerySnapshot> future = db.collection("Doctor").get();
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();

            for (QueryDocumentSnapshot document : documents) {
                if ("DoctorCounter".equals(document.getId())) { continue; }
                DoctorDB doctor = document.toObject(DoctorDB.class);
                if (doctor != null) { doctorList.add(doctor); }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return doctorList;
    }

    public List<DoctorDB> getAllApprovedDoctors() {
        List<DoctorDB> doctorList = new ArrayList<>();
        try {
            ApiFuture<QuerySnapshot> future = db.collection("Doctor").whereEqualTo("status", "Approved").get();
            for (QueryDocumentSnapshot document : future.get().getDocuments()) {
                if ("DoctorCounter".equals(document.getId())) { continue; }
                DoctorDB doctor = document.toObject(DoctorDB.class);
                if (doctor != null) {
                    if (document.contains("photoUrl")) {
                        doctor.setPhotoUrl(document.getString("photoUrl"));
                    }
                    doctorList.add(doctor);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return doctorList;
    }

    public List<DoctorDB> getDoctorsByStatus(String status) {
        List<DoctorDB> doctorList = new ArrayList<>();
        try {
            ApiFuture<QuerySnapshot> future = db.collection("Doctor").whereEqualTo("status", status).get();
            for (QueryDocumentSnapshot document : future.get().getDocuments()) {
                DoctorDB doctor = document.toObject(DoctorDB.class);
                if (doctor != null) { doctorList.add(doctor); }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return doctorList;
    }

    public DoctorDB getDoctorByEmail(String email) {
        try {
            ApiFuture<DocumentSnapshot> future = db.collection("Doctor").document(docId(email)).get();
            DocumentSnapshot snapshot = future.get();
            if (snapshot == null || !snapshot.exists()) { return null; }
            return snapshot.toObject(DoctorDB.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getDocumentsRaw(String email) {
        List<Map<String, Object>> list = new ArrayList<>();
        try {
            DocumentSnapshot snapshot = db.collection("Doctor").document(docId(email)).get().get();
            if (snapshot == null || !snapshot.exists()) return list;
            Object d = snapshot.get("documents");
            if (d instanceof List) {
                for (Object o : (List<?>) d) {
                    if (o instanceof Map) {
                        list.add((Map<String, Object>) o);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateStatus(String email, String status) {
        try {
            db.collection("Doctor").document(docId(email)).update("status", status);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ New explicitly update dutyStatus
    public boolean updateDutyStatus(String email, String dutyStatus) {
        try {
            db.collection("Doctor").document(docId(email)).update("dutyStatus", dutyStatus).get();
            System.out.println("✅ Duty Status updated for " + docId(email) + " | Status: " + dutyStatus);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateConsultationDetails(String email, double consultationFee, String consultationMode) {
        try {
            db.collection("Doctor").document(docId(email)).update(
                  "consultationFee", consultationFee,
                  "consultationMode", consultationMode
              ).get();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Appointment> getAppointmentsByDoctor(String doctorEmail) {
        List<Appointment> list = new ArrayList<>();
        if (doctorEmail == null || doctorEmail.trim().isEmpty()) { return list; }
        try {
            ApiFuture<QuerySnapshot> future = db.collection("Appointments")
                      .whereEqualTo("doctorEmail", doctorEmail.trim().toLowerCase()).get();
            for (QueryDocumentSnapshot document : future.get().getDocuments()) {
                Appointment appt = document.toObject(Appointment.class);
                if (appt != null) {
                    if (appt.getId() == null || appt.getId().trim().isEmpty()) {
                        appt.setId(document.getId());
                    }
                    list.add(appt);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateAppointmentStatus(String appointmentDocId, String status) {
        try {
            db.collection("Appointments").document(appointmentDocId).update("status", status);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateProfilePhotoUrl(String email, String photoUrl) {
        try {
            db.collection("Doctor").document(docId(email)).update("photoUrl", photoUrl);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateDocuments(String email, List<Map<String, Object>> documents) {
        try {
            db.collection("Doctor").document(docId(email)).update("documents", documents);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

