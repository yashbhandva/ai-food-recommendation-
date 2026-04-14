package com.spring_ai.chat.Memory.service.impl;

import com.spring_ai.chat.Memory.dto.AdminAiResponseDTO;
import com.spring_ai.chat.Memory.dto.response.AdminUserResponse;
import com.spring_ai.chat.Memory.entity.AiRecommendationLog;
import com.spring_ai.chat.Memory.entity.Role;
import com.spring_ai.chat.Memory.entity.User;
import com.spring_ai.chat.Memory.exception.ResourceNotFoundException;
import com.spring_ai.chat.Memory.prompt.AdminContextBuilder;
import com.spring_ai.chat.Memory.prompt.AdminPromptBuilder;
import com.spring_ai.chat.Memory.repository.AiRecommendationLogRepository;
import com.spring_ai.chat.Memory.repository.RoleRepository;
import com.spring_ai.chat.Memory.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAiService {

    private final ChatClient.Builder chatClientBuilder;
    private final AdminPromptBuilder promptBuilder;
    private final AdminContextBuilder contextBuilder;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AiRecommendationLogRepository logRepository;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public AdminAiResponseDTO analyze(String adminQuery) {
        String context = contextBuilder.buildContext();
        String prompt  = promptBuilder.buildPrompt(context, adminQuery);
        try {
            String raw = chatClientBuilder.build()
                    .prompt()
                    .user(prompt)
                    .call()
                    .content();
            String cleaned = cleanJson(raw);
            return objectMapper.readValue(cleaned, AdminAiResponseDTO.class);
        } catch (Exception e) {
            log.error("Admin AI analysis failed", e);
            if (isTokenLimitError(e)) {
                throw new RuntimeException("AI request is too large for the free tier (token limit exceeded). Please try a shorter query or upgrade your Groq plan.");
            }
            throw new RuntimeException("Admin AI analysis failed. Please try again.");
        }
    }

    private boolean isTokenLimitError(Throwable e) {
        // Walk the full exception chain — Spring AI wraps the HTTP error in cause(s)
        Throwable current = e;
        while (current != null) {
            String msg = current.getMessage() != null ? current.getMessage() : "";
            if (msg.contains("rate_limit_exceeded") || msg.contains("tokens per minute")
                    || msg.contains("Request too large") || msg.contains("413")
                    || msg.contains("token limit")) {
                return true;
            }
            // Also check the raw response body for HttpClientErrorException
            if (current instanceof HttpClientErrorException httpEx) {
                String body = httpEx.getResponseBodyAsString();
                if (body.contains("rate_limit_exceeded") || body.contains("tokens per minute")
                        || body.contains("Request too large")) {
                    return true;
                }
            }
            current = current.getCause();
        }
        return false;
    }

    private String cleanJson(String raw) {
        if (raw == null) return "{}";
        // Strip markdown code fences e.g. ```json ... ```
        String cleaned = raw.replaceAll("(?s)```(?:json)?\\s*", "").trim();
        // Extract only the outermost JSON object
        int start = cleaned.indexOf('{');
        int end   = cleaned.lastIndexOf('}');
        if (start != -1 && end != -1 && end > start) {
            cleaned = cleaned.substring(start, end + 1);
        }
        return cleaned;
    }

    public List<AdminUserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::toAdminUserResponse).collect(Collectors.toList());
    }

    @Transactional
    public AdminUserResponse blockUser(Long userId) {
        User user = findUser(userId);
        user.setBlocked(true);
        return toAdminUserResponse(userRepository.save(user));
    }

    @Transactional
    public AdminUserResponse unblockUser(Long userId) {
        User user = findUser(userId);
        user.setBlocked(false);
        return toAdminUserResponse(userRepository.save(user));
    }

    @Transactional
    public AdminUserResponse assignRole(Long userId, String roleName) {
        User user = findUser(userId);
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
        user.getRoles().add(role);
        return toAdminUserResponse(userRepository.save(user));
    }

    private AdminUserResponse toAdminUserResponse(User user) {
        return AdminUserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .blocked(user.isBlocked())
                .roles(user.getRoles())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public List<AiRecommendationLog> getAllLogs() {
        return logRepository.findAll();
    }

    public List<AiRecommendationLog> getUserLogs(String username) {
        return logRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }
}
