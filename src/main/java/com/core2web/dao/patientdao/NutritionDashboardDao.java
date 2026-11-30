package com.core2web.dao.patientdao;

import com.core2web.model.patient.NutritionDashboardModel;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.WriteResult;
import com.google.firebase.cloud.FirestoreClient;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class NutritionDashboardDao {

    private static final String COLLECTION_NAME = "nutrition_dashboard";

    /**
     */
    public boolean saveNutritionData(String docId, NutritionDashboardModel model) {
        try {
            Firestore db = FirestoreClient.getFirestore();

            Map<String, Object> data = new HashMap<>();
            data.put("userEmail", model.getUserEmail());
            data.put("date", model.getDate());
            data.put("nutritionScore", model.getNutritionScore());
            data.put("scoreLabel", model.getScoreLabel());

            // Consumed Values
            data.put("consumedCalories", model.getConsumedCalories());
            data.put("consumedProtein", model.getConsumedProtein());
            data.put("consumedFibre", model.getConsumedFibre());
            data.put("consumedIron", model.getConsumedIron());
            data.put("consumedWater", model.getConsumedWater());
            data.put("consumedVegetables", model.getConsumedVegetables());
            data.put("consumedFruits", model.getConsumedFruits());

            // Target Values
            data.put("targetCalories", model.getTargetCalories());
            data.put("targetProtein", model.getTargetProtein());
            data.put("targetFibre", model.getTargetFibre());
            data.put("targetIron", model.getTargetIron());
            data.put("targetWater", model.getTargetWater());
            data.put("targetVegetables", model.getTargetVegetables());

            // Summary Info
            data.put("mealsLogged", model.getMealsLogged());
            data.put("totalMeals", model.getTotalMeals());
            data.put("timestamp", model.getTimestamp());

            ApiFuture<WriteResult> future = db.collection(COLLECTION_NAME).document(docId).set(data);
            future.get();

            return true;
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("❌ DAO Error saving data: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     */
    public NutritionDashboardModel getNutritionData(String docId) {
        try {
            Firestore db = FirestoreClient.getFirestore();
            DocumentReference docRef = db.collection(COLLECTION_NAME).document(docId);
            ApiFuture<DocumentSnapshot> future = docRef.get();
            DocumentSnapshot doc = future.get();

            if (doc.exists()) {
                NutritionDashboardModel m = new NutritionDashboardModel();
                m.setUserEmail(doc.getString("userEmail"));
                m.setDate(doc.getString("date"));
                m.setNutritionScore(doc.getLong("nutritionScore").intValue());
                m.setScoreLabel(doc.getString("scoreLabel"));

                m.setConsumedCalories(doc.getLong("consumedCalories").intValue());
                m.setConsumedProtein(doc.getLong("consumedProtein").intValue());
                m.setConsumedFibre(doc.getLong("consumedFibre").intValue());
                m.setConsumedIron(doc.getDouble("consumedIron"));
                m.setConsumedWater(doc.getLong("consumedWater").intValue());
                m.setConsumedVegetables(doc.getLong("consumedVegetables").intValue());
                m.setConsumedFruits(doc.getLong("consumedFruits").intValue());

                m.setTargetCalories(doc.getLong("targetCalories").intValue());
                m.setTargetProtein(doc.getLong("targetProtein").intValue());
                m.setTargetFibre(doc.getLong("targetFibre").intValue());
                m.setTargetIron(doc.getDouble("targetIron"));
                m.setTargetWater(doc.getLong("targetWater").intValue());
                m.setTargetVegetables(doc.getLong("targetVegetables").intValue());

                m.setMealsLogged(doc.getLong("mealsLogged").intValue());
                m.setTotalMeals(doc.getLong("totalMeals").intValue());
                m.setTimestamp(doc.getLong("timestamp"));
                return m;
            }
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("❌ DAO Error fetching data: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}
