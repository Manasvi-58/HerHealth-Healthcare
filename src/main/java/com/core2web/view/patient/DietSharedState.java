
package com.core2web.view.patient;

import java.util.*;

public class DietSharedState {

    // ============ 1. AUTH DATA & TRIGGER ============
    private String userId = "";
    private String idToken = "";
    private Runnable onStateChanged;

    // ============ 2. PROFILE DATA (user input) ============
    private String userName = "";
    private String userAge = "";
    private String userHeight = "";
    private String userWeight = "";
    private String activityLevel = "";
    private Set<String> selectedConditions = new HashSet<>();
    private String foodPreference = "";
    private Set<String> selectedCuisines = new HashSet<>();
    private String mealsPerDay = "";
    private Set<String> selectedAllergies = new HashSet<>();
    private String dislikedFoods = "";
    private String userGoal = "";

    // ============ 3. TRACKING DATA ============
    private Map<String, Boolean> checkedMeals = new HashMap<>();
    private int waterCount = 0;
    private int fruitCount = 0;
    private int vegCount = 0;

    // ============ 4. MEALS DATA (AI fills this) ============
    private List<MealData> todaysMeals = new ArrayList<>();

    public DietSharedState() {
        // empty — profile user kadun filled hoil, meals AI generator generate karel
    }

    public String getUserId() { return userId; }
    public void setUserId(String v) { this.userId = v != null ? v : ""; }
    
    public String getIdToken() { return idToken; }
    public void setIdToken(String v) { this.idToken = v != null ? v : ""; }

    public void setOnStateChanged(Runnable r) { this.onStateChanged = r; }
    private void notifyChange() { 
        if (onStateChanged != null) onStateChanged.run(); 
    }

    public String getHealthCondition() {
        if (selectedConditions == null || selectedConditions.isEmpty()) return "General";
        return String.join(", ", selectedConditions);
    }

    public String getDietType() {
        return (foodPreference == null || foodPreference.isBlank()) ? "Vegetarian" : foodPreference;
    }

    public String getAllergies() {
        if (selectedAllergies == null || selectedAllergies.isEmpty()) return "None";
        return String.join(", ", selectedAllergies);
    }

    public String getGoal() {
        return (userGoal == null || userGoal.isBlank()) ? "General wellness" : userGoal;
    }

    public int getAge() {
        try { return Integer.parseInt(userAge.trim()); } 
        catch (Exception e) { return 0; }
    }

    public String getCuisinesText() {
        if (selectedCuisines == null || selectedCuisines.isEmpty()) return "Any";
        return String.join(", ", selectedCuisines);
    }

    public boolean isProfileComplete() {
        return userAge != null && !userAge.isBlank()
            && userHeight != null && !userHeight.isBlank()
            && userWeight != null && !userWeight.isBlank()
            && foodPreference != null && !foodPreference.isBlank()
            && userGoal != null && !userGoal.isBlank();
    }

    public String getUserName() { return userName; }
    public void setUserName(String v) { this.userName = v != null ? v : ""; }

    public String getUserAge() { return userAge; }
    public void setUserAge(String v) { this.userAge = v != null ? v : ""; }

    public String getUserHeight() { return userHeight; }
    public void setUserHeight(String v) { this.userHeight = v != null ? v : ""; }

    public String getUserWeight() { return userWeight; }
    public void setUserWeight(String v) { this.userWeight = v != null ? v : ""; }

    public String getActivityLevel() { return activityLevel; }
    public void setActivityLevel(String v) { this.activityLevel = v != null ? v : ""; }

    public Set<String> getSelectedConditions() { return selectedConditions; }
    public void setSelectedConditions(Set<String> v) { this.selectedConditions = v != null ? v : new HashSet<>(); }
    public void toggleCondition(String c) {
        if (selectedConditions.contains(c)) selectedConditions.remove(c);
        else selectedConditions.add(c);
    }

    public String getFoodPreference() { return foodPreference; }
    public void setFoodPreference(String v) { this.foodPreference = v != null ? v : ""; }

    public Set<String> getSelectedCuisines() { return selectedCuisines; }
    public void setSelectedCuisines(Set<String> v) { this.selectedCuisines = v != null ? v : new HashSet<>(); }
    public void toggleCuisine(String c) {
        if (selectedCuisines.contains(c)) selectedCuisines.remove(c);
        else selectedCuisines.add(c);
    }

    public String getMealsPerDay() { return mealsPerDay; }
    public void setMealsPerDay(String v) { this.mealsPerDay = v != null ? v : ""; }

    public Set<String> getSelectedAllergies() { return selectedAllergies; }
    public void setSelectedAllergies(Set<String> v) { this.selectedAllergies = v != null ? v : new HashSet<>(); }
    public void toggleAllergy(String a) {
        if (selectedAllergies.contains(a)) selectedAllergies.remove(a);
        else selectedAllergies.add(a);
    }

    public String getDislikedFoods() { return dislikedFoods; }
    public void setDislikedFoods(String v) { this.dislikedFoods = v != null ? v : ""; }

    public String getUserGoal() { return userGoal; }
    public void setUserGoal(String v) { this.userGoal = v != null ? v : ""; }

    public Map<String, Boolean> getCheckedMeals() { return checkedMeals; }
    public boolean isMealChecked(String meal) { return checkedMeals.getOrDefault(meal, false); }
    
    public void toggleMeal(String meal) {
        checkedMeals.put(meal, !checkedMeals.getOrDefault(meal, false));
        notifyChange(); // Save to Database trigger mapping
    }
    
    public int getMealsLoggedCount() {
        return (int) checkedMeals.values().stream().filter(v -> v).count();
    }

    public int getWaterCount() { return waterCount; }
    public void setWaterCount(int v) { 
        this.waterCount = Math.max(0, v); 
        notifyChange(); // Save to Database trigger mapping
    }

    public int getFruitCount() { return fruitCount; }
    public void setFruitCount(int v) { 
        this.fruitCount = Math.max(0, v); 
        notifyChange(); // Save to Database trigger mapping
    }

    public int getVegCount() { return vegCount; }
    public void setVegCount(int v) { 
        this.vegCount = Math.max(0, v); 
        notifyChange(); // Save to Database trigger mapping
    }

    public List<MealData> getTodaysMeals() { return todaysMeals; }
    public void setTodaysMeals(List<MealData> meals) {
        this.todaysMeals = meals != null ? meals : new ArrayList<>();
    }

    public void clearMealChecks() {
        checkedMeals.clear();
        notifyChange();
    }

    public int getNutritionScore() {
        int mealTarget = Math.max(todaysMeals.size(), 1);
        return (int) (
            (getMealsLoggedCount() / (double) mealTarget) * 25 +
            (waterCount / 10.0) * 25 +
            (Math.min(fruitCount, 2) / 2.0) * 25 +
            (Math.min(vegCount, 3) / 3.0) * 25
        );
    }

    public String getScoreLabel() {
        int s = getNutritionScore();
        if (s == 0) return "Needs work";
        if (s < 40) return "Getting started";
        if (s < 70) return "Good progress";
        if (s < 90) return "Great job";
        return "Excellent!";
    }

    public static class MealData {
        public String emoji, type, time, name, portion, why;
        public String calories; // String type selected consistently for parser matching
        public String protein, fibre, iron, swap;

        // ✅ Constructor corrected to match 'String calories' to avoid compilation type mismatches
        public MealData(String emoji, String type, String time,
                        String name, String portion, String why,
            String calories2, String protein, String fibre, String iron,
                        String swap) {
            this.emoji = emoji;
            this.type = type;
            this.time = time;
            this.name = name;
            this.portion = portion;
            this.why = why;
            this.calories = calories2;
            this.protein = protein;
            this.fibre = fibre;
            this.iron = iron;
            this.swap = swap;
        }
    }
}

