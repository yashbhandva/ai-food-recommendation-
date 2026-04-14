package com.spring_ai.chat.Memory.service;


import com.spring_ai.chat.Memory.dto.request.ProfileRequest;
import com.spring_ai.chat.Memory.dto.response.ProfileResponse;

public interface ProfileService {
    ProfileResponse createProfile(String bearerToken, ProfileRequest profileCreateRequest);

    ProfileResponse getProfile(String bearerToken);

    ProfileResponse updateProfile(ProfileRequest profileCreateRequest, String bearerToken);
}
