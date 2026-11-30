package com.core2web.view.patient;

public class LocalBodyMetricsStore {

    // BMI Inputs & Results
    public static int age = 0;
    public static String gender = "";
    public static double height = 0.0;
    public static double weight = 0.0;
    public static double bmiValue = 0.0;
    public static String bmiCategory = "";
    public static String bmiAITips = "";
    public static boolean isBmiSavedLocally = false;

    // WHR Inputs & Results
    public static double waist = 0.0;
    public static double hip = 0.0;
    public static double whrValue = 0.0;
    public static String whrCategory = "";
    public static String whrAITips = "";
    public static boolean isWhrSavedLocally = false;

    public static void clearAll() {
        age = 0;
        gender = "";
        height = 0.0;
        weight = 0.0;
        bmiValue = 0.0;
        bmiCategory = "";
        bmiAITips = "";
        isBmiSavedLocally = false;

        waist = 0.0;
        hip = 0.0;
        whrValue = 0.0;
        whrCategory = "";
        whrAITips = "";
        isWhrSavedLocally = false;
    }
}
