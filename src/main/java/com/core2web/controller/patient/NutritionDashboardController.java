package com.core2web.controller.patient;

import com.core2web.dao.patientdao.NutritionDashboardDao;
import com.core2web.model.patient.NutritionDashboardModel;
import com.core2web.model.user.UserSession;

import java.text.SimpleDateFormat;
import java.util.Date;

public class NutritionDashboardController {

    private NutritionDashboardDao dao;

    public NutritionDashboardController() {
        this.dao = new NutritionDashboardDao();
    }

    /**
     */
    public boolean saveNutritionData(NutritionDashboardModel model) {
        if (!UserSession.getInstance().isLoggedIn()) {
            System.err.println("❌ Controller: Save failed. User not logged in!");
            return false;
        }

        String safeEmail = UserSession.getInstance().getLoggedInEmail();
        String docId = safeEmail + "_" + model.getDate();

        return dao.saveNutritionData(docId, model);
    }

    /**
     */
    public NutritionDashboardModel getNutritionData(String date) {
        if (!UserSession.getInstance().isLoggedIn()) {
            System.err.println("❌ Controller: Fetch failed. User not logged in!");
            return null;
        }

        String safeEmail = UserSession.getInstance().getLoggedInEmail();
        String docId = safeEmail + "_" + date;

        return dao.getNutritionData(docId);
    }

    /**
     */
    public static String getTodayDate() {
        return new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }
}
