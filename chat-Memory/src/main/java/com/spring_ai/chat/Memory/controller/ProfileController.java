package com.spring_ai.chat.Memory.controller;

import com.spring_ai.chat.Memory.dto.request.ProfileRequest;
import com.spring_ai.chat.Memory.dto.response.ApiResponse;
import com.spring_ai.chat.Memory.dto.response.ProfileResponse;
import com.spring_ai.chat.Memory.service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProfileResponse>> createProfile(@Valid @RequestBody ProfileRequest profileCreateRequest,
                                                                      @RequestHeader("Authorization") String bearerToken,
                                                                      HttpServletRequest request) {

        ProfileResponse data = profileService.createProfile(bearerToken, profileCreateRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        ApiResponse.success(data, "user profile created successfully", request.getRequestURI())
                );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ProfileResponse>> getProfile(
            @RequestHeader("Authorization") String bearerToken,
            HttpServletRequest request) {

        ProfileResponse data = profileService.getProfile(bearerToken);

        return ResponseEntity.status(HttpStatus.OK)
                .body(
                        ApiResponse.success(data, "welcome ", request.getRequestURI())
                );
    }

    @PutMapping
    public ResponseEntity<ApiResponse<ProfileResponse>> updateProfile(@Valid @RequestBody ProfileRequest profileCreateRequest,
                                                                      @RequestHeader("Authorization") String bearerToken,
                                                                      HttpServletRequest request) {

        ProfileResponse data = profileService.updateProfile(profileCreateRequest, bearerToken);

        return ResponseEntity.status(HttpStatus.OK)
                .body(
                        ApiResponse.success(data, "profile updated successfully", request.getRequestURI())
                );
    }
}
