package com.spring_ai.chat.Memory.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "user_profile")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;
}
