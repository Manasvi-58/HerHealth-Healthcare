package com.core2web.dao.patientdao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.core2web.config.FirebaseConfig;
import com.core2web.model.patient.Appointment;
import com.core2web.model.patient.HospitalStaffDoctor;
import com.core2web.model.doctor.DoctorDB;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;

public class AppointmentDao {

    private final Firestore db = FirebaseConfig.getFirestore();

    public List<Map<String, Object>> getAllHospitals() {
        List<Map<String, Object>> list = new ArrayList<>();
        try {
            ApiFuture<QuerySnapshot> future = db.collection("hospitals").get();
            for (QueryDocumentSnapshot doc : future.get().getDocuments()) {
                Map<String, Object> data = doc.getData();
                data.put("__docId", doc.getId());
                list.add(data);
            }
            System.out.println("✅ Total Hospitals Fetched: " + list.size());
        } catch (Exception e) {
            System.err.println("❌ getAllHospitals Error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public List<HospitalStaffDoctor> getDoctorsByHospital(String hospitalEmail) {
        List<HospitalStaffDoctor> list = new ArrayList<>();
        if (hospitalEmail == null || hospitalEmail.trim().isEmpty()) return list;
        try {
            ApiFuture<QuerySnapshot> future = db.collection("hospital_doctor_duty")
                    .whereEqualTo("hospitalEmail", hospitalEmail.trim())
                    .get();

            for (QueryDocumentSnapshot doc : future.get().getDocuments()) {
                HospitalStaffDoctor d = doc.toObject(HospitalStaffDoctor.class);
                if (d != null) list.add(d);
            }
            System.out.println("✅ Doctors for " + hospitalEmail + ": " + list.size());
        } catch (Exception e) {
            System.err.println("❌ getDoctorsByHospital Error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public DoctorDB getDoctorByName(String doctorName) {
        if (doctorName == null || doctorName.trim().isEmpty()) return null;
        try {
            String cleanName = doctorName.replaceAll("(?i)^dr\\.?\\s*", "").trim();

            ApiFuture<QuerySnapshot> future = db.collection("Doctor").get();
            for (QueryDocumentSnapshot doc : future.get().getDocuments()) {
                if ("DoctorCounter".equals(doc.getId())) continue;
                DoctorDB d = doc.toObject(DoctorDB.class);
                if (d == null || d.getFullName() == null) continue;
                String dbName = d.getFullName().replaceAll("(?i)^dr\\.?\\s*", "").trim();
                if (dbName.equalsIgnoreCase(cleanName)) {
                    return d;
                }
            }
        } catch (Exception e) {
            System.err.println("❌ getDoctorByName Error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public String saveAppointment(Appointment appt) {
        try {
            if (appt == null) return null;

            if (appt.getStatus() == null || appt.getStatus().trim().isEmpty()) {
                appt.setStatus("Pending");
            }
            if (appt.getPaymentStatus() == null || appt.getPaymentStatus().trim().isEmpty()) {
                appt.setPaymentStatus("Pending");
            }
            if (appt.getCreatedAt() == 0) {
                appt.setCreatedAt(System.currentTimeMillis());
            }

            DocumentReference ref = db.collection("Appointments").document();
            appt.setId(ref.getId());
            ref.set(appt).get();

            System.out.println("✅ Appointment saved: " + ref.getId()
                    + " | doctor=" + appt.getDoctorEmail()
                    + " | patient=" + appt.getPatientEmail()
                    + " | status=" + appt.getStatus());
            return ref.getId();
        } catch (Exception e) {
            System.err.println("❌ saveAppointment Error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public boolean updatePaymentStatus(String appointmentId, String paymentStatus) {
        try {
            Map<String, Object> updates = new HashMap<>();
            updates.put("paymentStatus", paymentStatus);
            db.collection("Appointments").document(appointmentId).update(updates).get();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Appointment> getAppointmentsByPatient(String patientEmail) {
        List<Appointment> list = new ArrayList<>();
        if (patientEmail == null || patientEmail.trim().isEmpty()) return list;
        try {
            ApiFuture<QuerySnapshot> future = db.collection("Appointments")
                    .whereEqualTo("patientEmail", patientEmail.trim().toLowerCase())
                    .get();

            for (QueryDocumentSnapshot doc : future.get().getDocuments()) {
                Appointment appt = doc.toObject(Appointment.class);
                if (appt != null) {
                    if (appt.getId() == null || appt.getId().isEmpty()) {
                        appt.setId(doc.getId());
                    }
                    list.add(appt);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateStatus(String appointmentId, String status) {
        try {
            db.collection("Appointments").document(appointmentId)
                    .update("status", status).get();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean cancelAppointment(String appointmentId) {
        return updateStatus(appointmentId, "Cancelled");
    }

    public boolean rescheduleAppointment(String appointmentId, String newDate,
                                         String newTime, String newType, double newFee) {
        try {
            Map<String, Object> updates = new HashMap<>();
            updates.put("date", newDate);
            updates.put("time", newTime);
            updates.put("type", newType);
            updates.put("fee", newFee);
            updates.put("status", "Pending");
            db.collection("Appointments").document(appointmentId).update(updates).get();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
