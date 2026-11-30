package com.core2web.services.ai_services;

import java.util.ArrayList;
import java.util.List;

public class AIPlan {
    public String summary;
    public List<Exercise> exercises = new ArrayList<>();

    public static class Exercise {
        public String emoji;
        public String name;
        public String description;
        public String duration;
        public String category; // e.g., Yoga, Strength, Cardio, Stretch
        public String targetArea; // e.g., Core, Full Body, Neck
        public boolean completed = false;

        // Default Constructor
        public Exercise() {}

        // Parameterized Constructor
        public Exercise(String emoji, String name, String description, String duration, String category, String targetArea) {
            this.emoji = emoji;
            this.name = name;
            this.description = description;
            this.duration = duration;
            this.category = category;
            this.targetArea = targetArea;
            this.completed = false;
        }
    }
}
