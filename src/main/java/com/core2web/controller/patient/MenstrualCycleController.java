package com.core2web.controller.patient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.core2web.dao.patientdao.MenstrualCycleDAO;
import com.core2web.model.patient.MenstrualCycleModel;

public class MenstrualCycleController {

    private final MenstrualCycleDAO dao = new MenstrualCycleDAO();

    public boolean saveCycleData(String email, String averageCycle, String variation,
                                  String lastPeriodStart, String nextPeriodPredicted) {

        if (email == null || email.trim().isEmpty()) {
            System.err.println("✗ Email is required to save cycle data");
            return false;
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        MenstrualCycleModel model = new MenstrualCycleModel(
                email,
                averageCycle,
                variation,
                lastPeriodStart,
                nextPeriodPredicted,
                timestamp
        );

        return dao.saveOrUpdateCycle(model);
    }

    public MenstrualCycleModel fetchCycleData(String email) {
        return dao.getCycleByEmail(email);
    }
}
