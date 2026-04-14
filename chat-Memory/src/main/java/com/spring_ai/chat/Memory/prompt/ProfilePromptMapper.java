package com.spring_ai.chat.Memory.prompt;

import com.spring_ai.chat.Memory.entity.UserProfile;
import org.springframework.stereotype.Component;

@Component
public class ProfilePromptMapper {

    public String mapToPrompt(UserProfile p) {
        return """
                User Profile:
                - Age: %s years
                - Gender: %s
                - Height: %s cm
                - Weight: %s kg
                - Activity Level: %s
                - Health Goal: %s
                - Dietary Preference: %s
                - Diet Type: %s
                - Health Conditions: %s
                - Allergies: %s
                - Dietary Restrictions: %s
                - Daily Water Intake: %s
                - Sleep Duration: %s
                - Region: %s
                - Budget: %s
                """.formatted(
                p.getAge(),
                capitalize(p.getSex()),
                p.getHeight(),
                p.getWeight(),
                formatText(p.getActivityLevel()),
                formatGoal(p.getGoal()),
                formatDiet(p.getFoodPreference()),
                formatDietType(p.getDietType()),
                orNone(p.getHealthConditions()),
                orNone(p.getAllergies()),
                orNone(p.getDietaryRestrictions()),
                orNone(p.getWaterIntake()),
                orNone(p.getSleepDuration()),
                orNone(p.getRegion()),
                formatBudget(p.getBudget())
        );
    }

    private String orNone(String value) {
        return (value == null || value.isBlank()) ? "None" : formatText(value);
    }

    private String capitalize(String value) {
        if (value == null || value.isBlank()) return "Not specified";
        return value.substring(0, 1).toUpperCase() + value.substring(1).toLowerCase();
    }

    private String formatText(String value) {
        if (value == null || value.isBlank()) return "Not specified";
        return value.trim().replace("_", " ");
    }

    private String formatGoal(String goal) {
        if (goal == null) return "Not specified";
        return switch (goal.toLowerCase()) {
            case "weight_loss"  -> "Weight Loss (Fat Reduction)";
            case "weight_gain"  -> "Weight Gain";
            case "muscle_gain"  -> "Muscle Gain";
            case "maintenance"  -> "Weight Maintenance";
            default             -> formatText(goal);
        };
    }

    private String formatDietType(String dietType) {
        if (dietType == null) return "Not specified";
        return switch (dietType.toLowerCase()) {
            case "veg"                  -> "Vegetarian (no meat, no fish)";
            case "non-veg", "non_veg"   -> "Non-Vegetarian (meat and fish allowed)";
            case "vegan"                -> "Vegan (no animal products)";
            default                     -> formatText(dietType);
        };
    }

    private String formatDiet(String diet) {
        if (diet == null) return "Not specified";
        return switch (diet.toLowerCase()) {
            case "veg"      -> "Vegetarian";
            case "non_veg"  -> "Non-Vegetarian";
            case "vegan"    -> "Vegan";
            default         -> formatText(diet);
        };
    }

    private String formatBudget(String budget) {
        if (budget == null) return "Not specified";
        return switch (budget.toLowerCase()) {
            case "low"    -> "Low (affordable, budget-friendly meals)";
            case "medium" -> "Medium (moderate cost meals)";
            case "high"   -> "High (premium ingredients allowed)";
            default       -> formatText(budget);
        };
    }
}
