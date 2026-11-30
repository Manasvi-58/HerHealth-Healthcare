
package com.core2web.controller.patient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.core2web.dao.patientdao.PatientDao;
import com.core2web.model.patient.PatientDB;

public class PatientController {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MM yyyy");
    String registrationDate = LocalDate.now().format(formatter);
    PatientDao dao = new PatientDao();

    public String saveData(String fullName, String email, String phoneNo) {

        PatientDB patientDB = new PatientDB(
                null,
                fullName,
                email,
                phoneNo,
                registrationDate);

        return dao.dataSave(patientDB);
    }
}
