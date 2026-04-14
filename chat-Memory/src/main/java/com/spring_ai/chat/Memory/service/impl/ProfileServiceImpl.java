package com.spring_ai.chat.Memory.service.impl;

import com.spring_ai.chat.Memory.dto.request.ProfileRequest;
import com.spring_ai.chat.Memory.dto.response.ProfileResponse;
import com.spring_ai.chat.Memory.dto.response.UserResponse;
import com.spring_ai.chat.Memory.entity.User;
import com.spring_ai.chat.Memory.entity.UserProfile;
import com.spring_ai.chat.Memory.exception.ResourceNotFoundException;
import com.spring_ai.chat.Memory.repository.ProfileRepository;
import com.spring_ai.chat.Memory.repository.UserRepository;
import com.spring_ai.chat.Memory.service.ProfileService;
import com.spring_ai.chat.Memory.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final JwtUtils jwtUtils;

    @Override
    @Transactional
    public ProfileResponse createProfile(String bearerToken, ProfileRequest request) {

        String token = "";
        if (bearerToken != null && bearerToken.startsWith("Bearer ")){
            token = bearerToken.substring(7);
        }

        String username = jwtUtils.getUsernameFromToken(token);

        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found!"));

        if (profileRepository.findByUserUsername(username).isPresent()) {
            throw new RuntimeException("Profile already exists. Please update your existing profile.");
        }

        UserProfile userProfile = UserProfile.builder()
                .age(request.getAge())
                .sex(request.getSex())
                .height(request.getHeight())
                .weight(request.getWeight())
                .activityLevel(request.getActivityLevel())
                .goal(request.getGoal())
                .foodPreference(request.getFoodPreference())
                .healthConditions(request.getHealthConditions())
                .allergies(request.getAllergies())
                .dietaryRestrictions(request.getDietaryRestrictions())
                .waterIntake(request.getWaterIntake())
                .dietType(request.getDietType())
                .sleepDuration(request.getSleepDuration())
                .region(request.getRegion())
                .budget(request.getBudget())
                .user(user)
                .build();

        UserProfile saved = profileRepository.save(userProfile);

        return mapToProfileResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getProfile(String bearerToken) {

        String token = "";
        if (bearerToken != null && bearerToken.startsWith("Bearer ")){
            token = bearerToken.substring(7);
        }

        String username = jwtUtils.getUsernameFromToken(token);
        UserProfile userProfile = profileRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Profile for user " + username + " not found"));

        return mapToProfileResponse(userProfile);
    }

    @Override
    @Transactional
    public ProfileResponse updateProfile(ProfileRequest request, String bearerToken) {

        String token = "";
        if (bearerToken != null && bearerToken.startsWith("Bearer ")){
            token = bearerToken.substring(7);
        }

        String username = jwtUtils.getUsernameFromToken(token);
        UserProfile existingProfile = profileRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Profile for user " + username + " not found"));

        if (request.getSex() != null) {
            existingProfile.setSex(request.getSex());
        }
        if (request.getActivityLevel() != null) {
            existingProfile.setActivityLevel(request.getActivityLevel());
        }
        if (request.getGoal() != null) {
            existingProfile.setGoal(request.getGoal());
        }
        if (request.getFoodPreference() != null) {
            existingProfile.setFoodPreference(request.getFoodPreference());
        }
        if (request.getHealthConditions() != null) {
            existingProfile.setHealthConditions(request.getHealthConditions());
        }
        if (request.getAllergies() != null) {
            existingProfile.setAllergies(request.getAllergies());
        }
        if (request.getDietaryRestrictions() != null) {
            existingProfile.setDietaryRestrictions(request.getDietaryRestrictions());
        }
        if (request.getWaterIntake() != null) {
            existingProfile.setWaterIntake(request.getWaterIntake());
        }
        if (request.getDietType() != null) {
            existingProfile.setDietType(request.getDietType());
        }
        if (request.getSleepDuration() != null) {
            existingProfile.setSleepDuration(request.getSleepDuration());
        }
        if (request.getRegion() != null) {
            existingProfile.setRegion(request.getRegion());
        }
        if (request.getBudget() != null) {
            existingProfile.setBudget(request.getBudget());
        }
        if (request.getAge() > 0) {
            existingProfile.setAge(request.getAge());
        }
        if (request.getHeight() > 0.0) {
            existingProfile.setHeight(request.getHeight());
        }
        if (request.getWeight() > 0.0) {
            existingProfile.setWeight(request.getWeight());
        }

        UserProfile updatedProfile = profileRepository.save(existingProfile);

        return mapToProfileResponse(updatedProfile);
    }

    private ProfileResponse mapToProfileResponse(UserProfile userProfile) {
        return ProfileResponse.builder()
                .id(userProfile.getId())
                .age(userProfile.getAge())
                .sex(userProfile.getSex())
                .height(userProfile.getHeight())
                .weight(userProfile.getWeight())
                .activityLevel(userProfile.getActivityLevel())
                .goal(userProfile.getGoal())
                .foodPreference(userProfile.getFoodPreference())
                .healthConditions(userProfile.getHealthConditions())
                .allergies(userProfile.getAllergies())
                .dietaryRestrictions(userProfile.getDietaryRestrictions())
                .waterIntake(userProfile.getWaterIntake())
                .dietType(userProfile.getDietType())
                .sleepDuration(userProfile.getSleepDuration())
                .region(userProfile.getRegion())
                .budget(userProfile.getBudget())
                .user(mapToUserResponse(userProfile.getUser()))
                .build();
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .userRole(user.getRoles())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
