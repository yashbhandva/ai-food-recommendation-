package com.spring_ai.chat.Memory.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class FoodRecommendationDTO {
    private String healthSummary;
    private MealDTO breakfast;
    private MealDTO lunch;
    private MealDTO dinner;
    private MealDTO snacks;
    private String waterIntakeRecommendation;
    private List<String> foodsToAvoid;
    private List<String> lifestyleTips;
}
