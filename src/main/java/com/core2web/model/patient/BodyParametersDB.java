

package com.core2web.model.patient;

import java.util.HashMap;
import java.util.Map;

public class BodyParametersDB {

    private String patientId;
    private String patientEmail;

    // ── BMI Input Fields ──
    private int age;
    private String gender;
    private double height;
    private double weight;

    // ── BMI Result Fields ──
    private double bmiValue;
    private String bmiCategory;
    private String bmiAITips;

    // ── WHR Input Fields ──
    private double waistCircumference;
    private double hipCircumference;

    // ── WHR Result Fields ──
    private double whrValue;
    private String whrCategory;
    private String whrAITips;

    private long timestamp;

    public BodyParametersDB() {}

    /** 
     */
    public Map<String, Object> toBmiMap() {
        Map<String, Object> map = new HashMap<>();
        
        if (age > 0) map.put("age", age);
        if (gender != null && !gender.trim().isEmpty()) map.put("gender", gender);
        if (height > 0) map.put("height", height);
        if (weight > 0) map.put("weight", weight);
        if (bmiValue > 0) map.put("bmiValue", bmiValue);
        
        if (bmiCategory != null && !bmiCategory.trim().isEmpty()) {
            map.put("category", bmiCategory);
        }
        if (bmiAITips != null && !bmiAITips.trim().isEmpty()) {
            map.put("aiTips", bmiAITips);
        }
        
        map.put("updatedAt", System.currentTimeMillis());
        return map;
    }

    /** 
     */
    public Map<String, Object> toWhrMap() {
        Map<String, Object> map = new HashMap<>();

        if (waistCircumference > 0) map.put("waistCircumference", waistCircumference);
        if (hipCircumference > 0) map.put("hipCircumference", hipCircumference);
        if (whrValue > 0) map.put("whrValue", whrValue);

        if (whrCategory != null && !whrCategory.trim().isEmpty()) {
            map.put("category", whrCategory);
        }
        if (whrAITips != null && !whrAITips.trim().isEmpty()) {
            map.put("aiTips", whrAITips);
        }

        map.put("updatedAt", System.currentTimeMillis());
        return map;
    }

    // ── Getters / Setters ──
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getPatientEmail() { return patientEmail; }
    public void setPatientEmail(String patientEmail) { this.patientEmail = patientEmail; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public double getBmiValue() { return bmiValue; }
    public void setBmiValue(double bmiValue) { this.bmiValue = bmiValue; }

    public String getBmiCategory() { return bmiCategory; }
    public void setBmiCategory(String bmiCategory) { this.bmiCategory = bmiCategory; }

    public String getBmiAITips() { return bmiAITips; }
    public void setBmiAITips(String bmiAITips) { this.bmiAITips = bmiAITips; }

    public double getWaistCircumference() { return waistCircumference; }
    public void setWaistCircumference(double waistCircumference) { this.waistCircumference = waistCircumference; }

    public double getHipCircumference() { return hipCircumference; }
    public void setHipCircumference(double hipCircumference) { this.hipCircumference = hipCircumference; }

    public double getWhrValue() { return whrValue; }
    public void setWhrValue(double whrValue) { this.whrValue = whrValue; }

    public String getWhrCategory() { return whrCategory; }
    public void setWhrCategory(String whrCategory) { this.whrCategory = whrCategory; }

    public String getWhrAITips() { return whrAITips; }
    public void setWhrAITips(String whrAITips) { this.whrAITips = whrAITips; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
