
package com.core2web.controller.patient;

import com.core2web.dao.patientdao.BodyParametersDao;
import com.core2web.model.patient.BodyParametersDB;
import com.core2web.model.user.UserSession;

public class BodyParametersController {

    private final BodyParametersDao dao = new BodyParametersDao();

    /**
     */
    public boolean saveAllData(BodyParametersDB data) {
        try {
            if (data == null) return false;

            if (data.getPatientEmail() == null || data.getPatientEmail().isEmpty()) {
                String sessionEmail = UserSession.getInstance().getLoggedInEmail();
                data.setPatientEmail(sessionEmail);
            }

            return dao.saveBodyParameters(data);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     */
    public boolean saveBMIData(int age, String gender, double height, double weight,
                               double bmiValue, String bmiCategory, String bmiTips) {
        try {
            String userEmail = UserSession.getInstance().getLoggedInEmail();
            if (userEmail == null || userEmail.isEmpty()) {
                System.err.println("⚠️ User not in session, saving might need email.");
            }

            BodyParametersDB model = new BodyParametersDB();
            model.setPatientEmail(userEmail);
            model.setAge(age);
            model.setGender(gender);
            model.setHeight(height);
            model.setWeight(weight);
            model.setBmiValue(bmiValue);
            model.setBmiCategory(bmiCategory);
            model.setBmiAITips(bmiTips);

            return dao.saveBodyParameters(model);
        } catch (Exception e) {
            System.err.println("❌ Error saving BMI: " + e.getMessage());
            return false;
        }
    }

    /**
     */
    public boolean saveWHRData(double waist, double hip, double whrValue,
                               String whrCategory, String whrTips) {
        try {
            String userEmail = UserSession.getInstance().getLoggedInEmail();

            BodyParametersDB model = new BodyParametersDB();
            model.setPatientEmail(userEmail);
            model.setWaistCircumference(waist);
            model.setHipCircumference(hip);
            model.setWhrValue(whrValue);
            model.setWhrCategory(whrCategory);
            model.setWhrAITips(whrTips);

            return dao.saveBodyParameters(model);
        } catch (Exception e) {
            System.err.println("❌ Error saving WHR: " + e.getMessage());
            return false;
        }
    }
}
