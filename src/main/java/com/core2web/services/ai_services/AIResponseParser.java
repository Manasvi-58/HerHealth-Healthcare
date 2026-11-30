package com.core2web.services.ai_services;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses structured AI response into sections for UI rendering
 */
public class AIResponseParser {

    private String description = "";
    private List<String> steps = new ArrayList<>();
    private List<String> tests = new ArrayList<>();
    private List<String> modules = new ArrayList<>();
    private List<String> lifestyle = new ArrayList<>();
    private List<String> diet = new ArrayList<>();
    private String warning = "";

    public AIResponseParser(String rawResponse) {
        if (rawResponse != null && !rawResponse.isEmpty()) {
            parse(rawResponse);
        }
    }

    private void parse(String raw) {
        String currentSection = "";
        String[] lines = raw.split("\n");

        for (String line : lines) {
            String trimmed = line.trim();

            // Check for section headers
            if (trimmed.contains("===DESCRIPTION===")) {
                currentSection = "DESCRIPTION";
                continue;
            } else if (trimmed.contains("===STEPS===")) {
                currentSection = "STEPS";
                continue;
            } else if (trimmed.contains("===TESTS===")) {
                currentSection = "TESTS";
                continue;
            } else if (trimmed.contains("===MODULES===")) {
                currentSection = "MODULES";
                continue;
            } else if (trimmed.contains("===LIFESTYLE===")) {
                currentSection = "LIFESTYLE";
                continue;
            } else if (trimmed.contains("===DIET===")) {
                currentSection = "DIET";
                continue;
            } else if (trimmed.contains("===WARNING===")) {
                currentSection = "WARNING";
                continue;
            }

            // Skip empty lines
            if (trimmed.isEmpty()) continue;

            // Clean the line - remove bullet markers
            String cleaned = cleanLine(trimmed);
            if (cleaned.isEmpty()) continue;

            // Add to appropriate section
            switch (currentSection) {
                case "DESCRIPTION":
                    if (description.isEmpty()) {
                        description = cleaned;
                    } else {
                        description += " " + cleaned;
                    }
                    break;
                case "STEPS":
                    steps.add(cleaned);
                    break;
                case "TESTS":
                    tests.add(cleaned);
                    break;
                case "MODULES":
                    modules.add(cleaned);
                    break;
                case "LIFESTYLE":
                    lifestyle.add(cleaned);
                    break;
                case "DIET":
                    diet.add(cleaned);
                    break;
                case "WARNING":
                    if (warning.isEmpty()) {
                        warning = cleaned;
                    } else {
                        warning += " " + cleaned;
                    }
                    break;
            }
        }

        // Ensure we have at least some content
        if (description.isEmpty()) {
            description = "Your personalized care plan has been generated.";
        }
        if (warning.isEmpty()) {
            warning = "This is an AI-generated care plan and not a confirmed medical diagnosis. Always consult your doctor.";
        }
    }

    private String cleanLine(String line) {
        // Remove common bullet/list markers
        String cleaned = line;
        if (cleaned.startsWith("- ")) cleaned = cleaned.substring(2);
        else if (cleaned.startsWith("• ")) cleaned = cleaned.substring(2);
        else if (cleaned.startsWith("* ")) cleaned = cleaned.substring(2);
        // Remove numbered list markers like "1. ", "2. " etc.
        if (cleaned.matches("^\\d+\\.\\s.*")) {
            cleaned = cleaned.replaceFirst("^\\d+\\.\\s", "");
        }
        // Remove ** markdown bold
        cleaned = cleaned.replace("**", "");
        return cleaned.trim();
    }

    // ================== GETTERS ==================

    public String getDescription() {
        return description;
    }

    public List<String> getSteps() {
        return steps;
    }

    public List<String> getTests() {
        return tests;
    }

    public List<String> getModules() {
        return modules;
    }

    public List<String> getLifestyle() {
        return lifestyle;
    }

    public List<String> getDiet() {
        return diet;
    }

    public String getWarning() {
        return warning;
    }

    public boolean hasData() {
        return !steps.isEmpty() || !lifestyle.isEmpty() || !tests.isEmpty();
    }

    @Override
    public String toString() {
        return "AIResponseParser{" +
            "description='" + description + '\'' +
            ", steps=" + steps.size() +
            ", tests=" + tests.size() +
            ", modules=" + modules.size() +
            ", lifestyle=" + lifestyle.size() +
            ", diet=" + diet.size() +
            '}';
    }
}
