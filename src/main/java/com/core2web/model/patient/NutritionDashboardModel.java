package com.core2web.model.patient;

public class NutritionDashboardModel {

    private String userEmail;
    private String date;
    private int nutritionScore;
    private String scoreLabel;

    // Consumed
    private int consumedCalories;
    private int consumedProtein;
    private int consumedFibre;
    private double consumedIron;
    private int consumedWater;
    private int consumedVegetables;
    private int consumedFruits;

    // Target
    private int targetCalories;
    private int targetProtein;
    private int targetFibre;
    private double targetIron;
    private int targetWater;
    private int targetVegetables;

    // Summary
    private int mealsLogged;
    private int totalMeals;
    private long timestamp;

    public NutritionDashboardModel() {
        this.timestamp = System.currentTimeMillis();
    }

    // --- Getters & Setters ---
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public int getNutritionScore() { return nutritionScore; }
    public void setNutritionScore(int nutritionScore) { this.nutritionScore = nutritionScore; }

    public String getScoreLabel() { return scoreLabel; }
    public void setScoreLabel(String scoreLabel) { this.scoreLabel = scoreLabel; }

    public int getConsumedCalories() { return consumedCalories; }
    public void setConsumedCalories(int consumedCalories) { this.consumedCalories = consumedCalories; }

    public int getConsumedProtein() { return consumedProtein; }
    public void setConsumedProtein(int consumedProtein) { this.consumedProtein = consumedProtein; }

    public int getConsumedFibre() { return consumedFibre; }
    public void setConsumedFibre(int consumedFibre) { this.consumedFibre = consumedFibre; }

    public double getConsumedIron() { return consumedIron; }
    public void setConsumedIron(double consumedIron) { this.consumedIron = consumedIron; }

    public int getConsumedWater() { return consumedWater; }
    public void setConsumedWater(int consumedWater) { this.consumedWater = consumedWater; }

    public int getConsumedVegetables() { return consumedVegetables; }
    public void setConsumedVegetables(int consumedVegetables) { this.consumedVegetables = consumedVegetables; }

    public int getConsumedFruits() { return consumedFruits; }
    public void setConsumedFruits(int consumedFruits) { this.consumedFruits = consumedFruits; }

    public int getTargetCalories() { return targetCalories; }
    public void setTargetCalories(int targetCalories) { this.targetCalories = targetCalories; }

    public int getTargetProtein() { return targetProtein; }
    public void setTargetProtein(int targetProtein) { this.targetProtein = targetProtein; }

    public int getTargetFibre() { return targetFibre; }
    public void setTargetFibre(int targetFibre) { this.targetFibre = targetFibre; }

    public double getTargetIron() { return targetIron; }
    public void setTargetIron(double targetIron) { this.targetIron = targetIron; }

    public int getTargetWater() { return targetWater; }
    public void setTargetWater(int targetWater) { this.targetWater = targetWater; }

    public int getTargetVegetables() { return targetVegetables; }
    public void setTargetVegetables(int targetVegetables) { this.targetVegetables = targetVegetables; }

    public int getMealsLogged() { return mealsLogged; }
    public void setMealsLogged(int mealsLogged) { this.mealsLogged = mealsLogged; }

    public int getTotalMeals() { return totalMeals; }
    public void setTotalMeals(int totalMeals) { this.totalMeals = totalMeals; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
