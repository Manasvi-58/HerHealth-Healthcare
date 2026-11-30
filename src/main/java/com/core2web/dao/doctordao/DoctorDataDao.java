package com.core2web.dao.doctordao;
import com.core2web.config.FirebaseConfig;
import com.core2web.model.doctor.Appointment;
import com.core2web.model.doctor.Consultation;
import com.core2web.model.doctor.DietPlan;
import com.core2web.model.doctor.DoctorNotification;
import com.core2web.model.doctor.PatientInfo;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
public class DoctorDataDao {
    private final Firestore db =
            FirebaseConfig.getFirestore();
    private static String norm(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
    public List<Appointment> getAppointmentsByDoctor(String doctorEmail) {

        List<Appointment> list = new ArrayList<>();
        try {
            QuerySnapshot snaps =
                    db.collection("Appointments")
                      .whereEqualTo("doctorEmail", norm(doctorEmail))
                      .get()
                      .get();

            for (QueryDocumentSnapshot s : snaps) {
                Appointment a = s.toObject(Appointment.class);
                if (a != null) {
                    a.setId(s.getId());
                    list.add(a);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
    public boolean addAppointment(Appointment ap) {

        try {
            ap.setDoctorEmail(norm(ap.getDoctorEmail()));
            db.collection("Appointments")
              .document()
              .set(ap);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    /** status: Requested / Accepted / Rejected / Completed / Cancelled */
    public boolean updateAppointmentStatus(String docId, String status) {

        try {
            db.collection("Appointments")
              .document(docId)
              .update("status", status);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Consultation> getConsultationsByDoctor(String doctorEmail) {

        List<Consultation> list = new ArrayList<>();

        try {
            QuerySnapshot snaps =
                    db.collection("Consultations")
                      .whereEqualTo("doctorEmail", norm(doctorEmail))
                      .get()
                      .get();

            for (QueryDocumentSnapshot s : snaps) {
                Consultation c = s.toObject(Consultation.class);
                if (c != null) {
                    c.setId(s.getId());
                    list.add(c);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean addConsultation(Consultation c) {

        try {
            c.setDoctorEmail(norm(c.getDoctorEmail()));
            db.collection("Consultations")
              .document()
              .set(c);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<DoctorNotification> getNotificationsFor(String email) {

        List<DoctorNotification> list = new ArrayList<>();

        try {
            QuerySnapshot snaps =
                    db.collection("Notifications")
                      .whereEqualTo("forEmail", norm(email))
                      .get()
                      .get();

            for (QueryDocumentSnapshot s : snaps) {
                DoctorNotification n = s.toObject(DoctorNotification.class);
                if (n != null) {
                    n.setId(s.getId());
                    list.add(n);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean addNotification(DoctorNotification n) {

        try {
            n.setForEmail(norm(n.getForEmail()));
            db.collection("Notifications")
              .document()
              .set(n);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean markNotificationRead(String docId) {

        try {
            db.collection("Notifications")
              .document(docId)
              .update("read", true);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<DietPlan> getDietPlansByDoctor(String doctorEmail) {

        List<DietPlan> list = new ArrayList<>();

        try {
            QuerySnapshot snaps =
                    db.collection("DietPlans")
                      .whereEqualTo("doctorEmail", norm(doctorEmail))
                      .get()
                      .get();

            for (QueryDocumentSnapshot s : snaps) {
                DietPlan p = s.toObject(DietPlan.class);
                if (p != null) {
                    p.setId(s.getId());
                    list.add(p);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean addDietPlan(DietPlan p) {

        try {
            p.setDoctorEmail(norm(p.getDoctorEmail()));
            db.collection("DietPlans")
              .document()
              .set(p);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================
    // =========================================================

    public List<PatientInfo> getAllPatients() {

        List<PatientInfo> list = new ArrayList<>();

        try {
            QuerySnapshot snaps =
                    db.collection("Patient")
                      .get()
                      .get();

            for (QueryDocumentSnapshot s : snaps) {
                PatientInfo p = s.toObject(PatientInfo.class);
                if (p != null) {
                    list.add(p);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void seedDemoData(String doctorEmail) {

        String d = norm(doctorEmail);

        if (d.isEmpty()) {
            return;
        }

        try {

            if (!getAppointmentsByDoctor(d).isEmpty()) {
                System.out.println(
                    "Seed skipped: " + d +
                    " already has appointments"
                );
                return;
            }

            LocalDate today = LocalDate.now();
            DateTimeFormatter fmt =
                    DateTimeFormatter.ofPattern("yyyy-MM-dd");

            // ---------- APPOINTMENTS ----------
            addAppointment(new Appointment(d, "Ananya Sharma", "ananya@gmail.com",
                    today.format(fmt), "09:30", "Video consult", "Accepted", false,
                    "Follow-up: PMOS review"));
            addAppointment(new Appointment(d, "Priya Patil", "priya@gmail.com",
                    today.format(fmt), "14:30", "In person", "Requested", true,
                    "Sudden fatigue, needs review"));
            addAppointment(new Appointment(d, "Sneha Kulkarni", "sneha@gmail.com",
                    today.plusDays(1).format(fmt), "11:00", "Video consult", "Accepted", false,
                    "Thyroid report review"));
            addAppointment(new Appointment(d, "Riya Deshmukh", "riya@gmail.com",
                    today.plusDays(3).format(fmt), "16:00", "In person", "Accepted", false,
                    "New patient: anemia workup"));
            addAppointment(new Appointment(d, "Kavya Iyer", "kavya@gmail.com",
                    today.minusDays(1).format(fmt), "10:00", "Video consult", "Completed", false,
                    "Diet plan shared"));
            addAppointment(new Appointment(d, "Meera Joshi", "meera@gmail.com",
                    today.minusDays(3).format(fmt), "12:30", "In person", "Completed", false,
                    "Lab workup discussed"));

            // ---------- CONSULTATIONS ----------
            addConsultation(new Consultation(d, "Ananya Sharma", "ananya@gmail.com",
                    today.minusDays(7).format(fmt), "10:30",
                    "PMOS — insulin resistance",
                    "Metformin 500mg + lifestyle changes", "Active"));
            addConsultation(new Consultation(d, "Kavya Iyer", "kavya@gmail.com",
                    today.minusDays(1).format(fmt), "10:00",
                    "Hypothyroidism, stable",
                    "Thyroxine 50mcg", "Active"));
            addConsultation(new Consultation(d, "Meera Joshi", "meera@gmail.com",
                    today.minusDays(3).format(fmt), "12:30",
                    "Iron deficiency anemia",
                    "Ferrous ascorbate + Vitamin D3", "Completed"));

            // ---------- NOTIFICATIONS ----------
            addNotification(new DoctorNotification(d, "New appointment request",
                    "Priya Patil requested an appointment today at 2:30 PM.",
                    today.format(fmt), false));
            addNotification(new DoctorNotification(d, "Report ready",
                    "Sneha Kulkarni's thyroid report is ready to review.",
                    today.format(fmt), false));
            addNotification(new DoctorNotification(d, "Appointment reminder",
                    "Video consult with Ananya Sharma at 9:30 AM.",
                    today.format(fmt), true));
            addNotification(new DoctorNotification(d, "Prescription sent",
                    "Ferrous ascorbate prescription sent to Meera Joshi.",
                    today.minusDays(3).format(fmt), true));

            // ---------- DIET PLANS ----------
            addDietPlan(new DietPlan(d, "PMOS", "Low-GI Balanced Plan", 1600,
                    Arrays.asList(
                        "Breakfast: Vegetable oats + sprouts",
                        "Mid-morning: Handful of walnuts",
                        "Lunch: Brown rice, dal, seasonal vegetables",
                        "Evening: Green tea + roasted chana",
                        "Dinner: Grilled paneer + sauteed vegetables")));
            addDietPlan(new DietPlan(d, "Thyroid", "Metabolism Support Plan", 1500,
                    Arrays.asList(
                        "Breakfast: Poha with peanuts + coconut",
                        "Mid-morning: Apple + flaxseed",
                        "Lunch: Multigrain roti, dal, salad",
                        "Evening: Buttermilk + makhana",
                        "Dinner: Grilled fish/paneer + leafy greens")));
            addDietPlan(new DietPlan(d, "Anemia", "Iron-Rich Recovery Plan", 1700,
                    Arrays.asList(
                        "Breakfast: Jaggery + dates + sesame laddu",
                        "Mid-morning: Pomegranate juice",
                        "Lunch: Brown rice, palak dal, curry leaves",
                        "Evening: Sprout chaat",
                        "Dinner: Grilled chicken/paneer + beetroot salad")));
            addDietPlan(new DietPlan(d, "General", "Women's Wellness Plan", 1800,
                    Arrays.asList(
                        "Breakfast: Idli + sambar",
                        "Mid-morning: Seasonal fruit",
                        "Lunch: Multigrain roti, dal, sabzi",
                        "Evening: Green tea + nuts",
                        "Dinner: Grilled fish/paneer + vegetables")));

            System.out.println(
                "Demo data seeded for " + d
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
