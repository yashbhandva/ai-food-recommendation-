package com.spring_ai.chat.Memory.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfileRequest {

    @Min(value = 1, message = "Age must be at least 1")
    @Max(value = 120, message = "Age must be at most 120")
    private int age;

    @NotBlank(message = "Sex is required")
    private String sex;

    @DecimalMin(value = "50.0", message = "Height must be at least 50 cm")
    @DecimalMax(value = "300.0", message = "Height must be at most 300 cm")
    private double height;

    @DecimalMin(value = "1.0", message = "Weight must be at least 1 kg")
    @DecimalMax(value = "500.0", message = "Weight must be at most 500 kg")
    private double weight;

    @NotBlank(message = "Activity level is required")
    private String activityLevel;

    @NotBlank(message = "Goal is required")
    private String goal;

    @NotBlank(message = "Food preference is required")
    private String foodPreference;

    private String healthConditions;
    private String allergies;
    private String dietaryRestrictions;
    private String waterIntake;

    @NotBlank(message = "Diet type is required (veg or non-veg)")
    private String dietType;
    private String sleepDuration;
    private String region;
    private String budget;
}
