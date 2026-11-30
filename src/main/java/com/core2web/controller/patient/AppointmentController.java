package com.core2web.controller.patient;
import java.util.List;
import java.util.Map;
import com.core2web.dao.patientdao.AppointmentDao;
import com.core2web.model.patient.Appointment;
import com.core2web.model.doctor.DoctorDB;
import com.core2web.model.patient.HospitalStaffDoctor;

public class AppointmentController {

    private final AppointmentDao dao = new AppointmentDao();

    public List<Map<String, Object>> getAllHospitals() {
        return dao.getAllHospitals();
    }

    public List<HospitalStaffDoctor> getDoctorsByHospital(String hospitalEmail) {
        return dao.getDoctorsByHospital(hospitalEmail);
    }

    public DoctorDB getDoctorByName(String doctorName) {
        return dao.getDoctorByName(doctorName);
    }

    public String bookAppointment(Appointment appt) {
        return dao.saveAppointment(appt);
    }

    public boolean markPaid(String appointmentId) {
        return dao.updatePaymentStatus(appointmentId, "Paid");
    }

    public List<Appointment> getPatientAppointments(String patientEmail) {
        return dao.getAppointmentsByPatient(patientEmail);
    }

    public boolean cancelAppointment(String appointmentId) {
        return dao.cancelAppointment(appointmentId);
    }

    public boolean rescheduleAppointment(String id, String date, String time, String type, double fee) {
        return dao.rescheduleAppointment(id, date, time, type, fee);
    }
}
