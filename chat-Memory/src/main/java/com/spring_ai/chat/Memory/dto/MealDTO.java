package com.spring_ai.chat.Memory.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MealDTO {
    private String name;
    private int calories;
    private int protein;
    private int carbs;
    private int fat;
    private List<String> ingredients;
    private String preparationTime;
}
