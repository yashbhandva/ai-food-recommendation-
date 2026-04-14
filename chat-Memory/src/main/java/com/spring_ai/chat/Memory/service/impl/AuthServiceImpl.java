package com.spring_ai.chat.Memory.service.impl;

import com.spring_ai.chat.Memory.dto.request.UserRequest;
import com.spring_ai.chat.Memory.dto.response.UserResponse;
import com.spring_ai.chat.Memory.entity.Role;
import com.spring_ai.chat.Memory.entity.User;
import com.spring_ai.chat.Memory.exception.ResourceNotFoundException;
import com.spring_ai.chat.Memory.repository.RoleRepository;
import com.spring_ai.chat.Memory.repository.UserRepository;
import com.spring_ai.chat.Memory.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public UserResponse registerUser(UserRequest registrationRequest) {

        if (userRepository.findByUserName(registrationRequest.getUsername()).isPresent()) {
            throw new RuntimeException("Username is already taken!");
        }

        if (userRepository.existsByEmail(registrationRequest.getEmail())) {
            throw new RuntimeException("Email is already registered!");
        }

        Role defaultRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new ResourceNotFoundException("Role 'ROLE_USER' not found! Please ensure it exists in the database."));

        User user = User.builder()
                .email(registrationRequest.getEmail())
                .username(registrationRequest.getUsername())
                .password(passwordEncoder.encode(registrationRequest.getPassword()))
                .roles(Set.of(defaultRole))
                .build();

        User savedUser = userRepository.save(user);
        return mspToResponse(savedUser);
    }

    private UserResponse mspToResponse(User response) {
        return UserResponse.builder()
                .userId(response.getUserId())
                .email(response.getEmail())
                .username(response.getUsername())
                .userRole(response.getRoles())
                .createdAt(response.getCreatedAt())
                .updatedAt(response.getUpdatedAt())
                .build();
    }
}
