package com.core2web.controller.patient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.core2web.dao.patientdao.AnemiaDAO;
import com.core2web.model.patient.AnemiaModel;

public class AnemiaController {

    private final AnemiaDAO dao = new AnemiaDAO();

    public boolean saveAnemiaData(String email, String hemoglobin, String ferritin, String ironSupplement,
                                   String hbStatus, String ferritinStatus, String severity) {

        if (email == null || email.trim().isEmpty()) {
            System.err.println("✗ Email is required to save anemia data");
            return false;
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        AnemiaModel model = new AnemiaModel(
                email,
                hemoglobin,
                ferritin,
                ironSupplement,
                hbStatus,
                ferritinStatus,
                severity,
                timestamp
        );

        return dao.saveOrUpdateAnemia(model);
    }

    public AnemiaModel fetchAnemiaData(String email) {
        return dao.getAnemiaByEmail(email);
    }
}
