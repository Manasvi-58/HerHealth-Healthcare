package com.core2web.controller.patient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.core2web.dao.patientdao.ThyroidDAO;
import com.core2web.model.patient.ThyroidModel;

public class ThyroidController {

    private final ThyroidDAO dao = new ThyroidDAO();

    public boolean saveThyroidData(String email, String tsh, String freeT3, String freeT4,
                                    String tshStatus, String t3Status, String t4Status) {

        if (email == null || email.trim().isEmpty()) {
            System.err.println("✗ Email is required to save thyroid data");
            return false;
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        ThyroidModel model = new ThyroidModel(
                email,
                tsh,
                freeT3,
                freeT4,
                tshStatus,
                t3Status,
                t4Status,
                timestamp
        );

        return dao.saveOrUpdateThyroid(model);
    }

    public ThyroidModel fetchThyroidData(String email) {
        return dao.getThyroidByEmail(email);
    }
}
