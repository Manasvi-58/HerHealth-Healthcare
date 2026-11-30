package com.core2web.model.doctor;

import java.util.List;

/**
 * Firestore POJO for the "DietPlans" collection.
 *
 * Field names MUST match the live Firebase console
 * character-for-case.
 *
 *   collection : "DietPlans"
 *   fields     : doctorEmail, condition, title,
 *                calories (int), items (array of strings)
 *
 * "id" is NOT a stored field — the DAO fills it with the
 * Firestore document ID after reading.
 */
public class DietPlan {

    private String id;
    private String doctorEmail;
    private String condition;
    private String title;
    private int calories;
    private List<String> items;

    public DietPlan() {
    }

    /** Constructor WITHOUT id (filled by the DAO). */
    public DietPlan(
            String doctorEmail,
            String condition,
            String title,
            int calories,
            List<String> items
    ) {
        this.id = null;
        this.doctorEmail = doctorEmail;
        this.condition = condition;
        this.title = title;
        this.calories = calories;
        this.items = items;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDoctorEmail() { return doctorEmail; }
    public void setDoctorEmail(String doctorEmail) { this.doctorEmail = doctorEmail; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }

    public List<String> getItems() { return items; }
    public void setItems(List<String> items) { this.items = items; }
}
