package com.spring_ai.chat.Memory.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfileResponse {
    private Long id;

    private int age;
    private String sex;
    private double height;
    private double weight;
    private String activityLevel;
    private String goal;
    private String foodPreference;
    private String healthConditions;
    private String allergies;
    private String dietaryRestrictions;
    private String waterIntake;
    private String dietType;
    private String sleepDuration;
    private String region;
    private String budget;

    private UserResponse user;
}
