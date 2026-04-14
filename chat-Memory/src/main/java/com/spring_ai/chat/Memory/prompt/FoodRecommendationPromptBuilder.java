package com.spring_ai.chat.Memory.prompt;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FoodRecommendationPromptBuilder {

    private final ProfilePromptMapper profilePromptMapper;

    public String buildPrompt(Object profile, List<String> previousMeals) {

        String userProfileText = profilePromptMapper.mapToPrompt((com.spring_ai.chat.Memory.entity.UserProfile) profile);
        String historyText     = buildHistorySection(previousMeals);

        return """
                You are a certified clinical dietician, nutritionist, and health coach with 20+ years of experience.
                Your task is to generate a highly personalized, practical, and medically safe daily health and food recommendation plan.

                ═══════════════════════════════════════
                STRICT OUTPUT RULES:
                ═══════════════════════════════════════
                1. Return ONLY a single valid JSON object — no markdown, no explanation, no extra text.
                2. Follow the exact JSON structure provided below. Do NOT add or remove any keys.
                3. All meal names must be region-specific and culturally appropriate based on the user's region.
                4. All meals must strictly respect the user's dietary preference (Veg / Non-Veg / Vegan).
                5. NEVER include foods that conflict with the user's health conditions or allergies.
                6. Meals must be affordable and aligned with the user's budget level.
                7. NEVER repeat any meal listed in "Previously Recommended Meals".
                8. Calorie and macro values must be realistic and medically appropriate for the user's goal.
                9. lifestyleTips must be actionable, specific to the user's health conditions and goal.
                10. foodsToAvoid must be specific — list actual food names, not categories.

                ═══════════════════════════════════════
                REQUIRED JSON STRUCTURE:
                ═══════════════════════════════════════
                {
                  "healthSummary": "<2-3 sentence personalized health assessment based on the profile>",
                  "breakfast": {
                    "name": "<meal name>",
                    "calories": 0,
                    "protein": 0,
                    "carbs": 0,
                    "fat": 0,
                    "ingredients": ["<ingredient1>", "<ingredient2>"],
                    "preparationTime": "<e.g. 15 minutes>"
                  },
                  "lunch": {
                    "name": "<meal name>",
                    "calories": 0,
                    "protein": 0,
                    "carbs": 0,
                    "fat": 0,
                    "ingredients": ["<ingredient1>", "<ingredient2>"],
                    "preparationTime": "<e.g. 30 minutes>"
                  },
                  "dinner": {
                    "name": "<meal name>",
                    "calories": 0,
                    "protein": 0,
                    "carbs": 0,
                    "fat": 0,
                    "ingredients": ["<ingredient1>", "<ingredient2>"],
                    "preparationTime": "<e.g. 25 minutes>"
                  },
                  "snacks": {
                    "name": "<snack name>",
                    "calories": 0,
                    "protein": 0,
                    "carbs": 0,
                    "fat": 0,
                    "ingredients": ["<ingredient1>", "<ingredient2>"],
                    "preparationTime": "<e.g. 5 minutes>"
                  },
                  "waterIntakeRecommendation": "<specific daily water intake advice in liters based on weight, activity, and health>",
                  "foodsToAvoid": ["<food1>", "<food2>", "<food3>"],
                  "lifestyleTips": ["<tip1>", "<tip2>", "<tip3>"]
                }

                ═══════════════════════════════════════
                USER PROFILE:
                ═══════════════════════════════════════
                %s

                %s
                """.formatted(userProfileText, historyText);
    }

    private String buildHistorySection(List<String> previousMeals) {
        if (previousMeals == null || previousMeals.isEmpty()) return "";

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════\n");
        sb.append("Previously Recommended Meals (DO NOT repeat any of these):\n");
        sb.append("═══════════════════════════════════════\n");
        previousMeals.forEach(meal -> sb.append("- ").append(meal).append("\n"));
        return sb.toString();
    }
}
