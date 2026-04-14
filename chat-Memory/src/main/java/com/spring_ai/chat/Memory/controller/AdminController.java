package com.spring_ai.chat.Memory.controller;

import com.spring_ai.chat.Memory.dto.AdminAiResponseDTO;
import com.spring_ai.chat.Memory.dto.response.AdminUserResponse;
import com.spring_ai.chat.Memory.dto.response.ApiResponse;
import com.spring_ai.chat.Memory.entity.AiRecommendationLog;
import com.spring_ai.chat.Memory.service.impl.AdminAiService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
@Validated
public class AdminController {

    private final AdminAiService adminAiService;

    // ── AI Analysis ──────────────────────────────────────────────

    @PostMapping("/analyze")
    public ResponseEntity<ApiResponse<AdminAiResponseDTO>> analyze(@RequestBody Map<String, String> body,
                                                                   HttpServletRequest request) {
        String query = body.getOrDefault("query", "Give me a full system health report.");
        AdminAiResponseDTO data = adminAiService.analyze(query);
        return ResponseEntity.ok(
                ApiResponse.success(data, "Admin AI analysis completed", request.getRequestURI())
        );
    }

    // ── User Management ──────────────────────────────────────────

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<AdminUserResponse>>> getAllUsers(HttpServletRequest request) {
        List<AdminUserResponse> data = adminAiService.getAllUsers();
        return ResponseEntity.ok(
                ApiResponse.success(data, "Users fetched successfully", request.getRequestURI())
        );
    }

    @PatchMapping("/users/{userId}/block")
    public ResponseEntity<ApiResponse<AdminUserResponse>> blockUser(@PathVariable @Positive(message = "User ID must be a positive number") Long userId,
                                                       HttpServletRequest request) {
        AdminUserResponse data = adminAiService.blockUser(userId);
        return ResponseEntity.ok(
                ApiResponse.success(data, "User blocked successfully", request.getRequestURI())
        );
    }

    @PatchMapping("/users/{userId}/unblock")
    public ResponseEntity<ApiResponse<AdminUserResponse>> unblockUser(@PathVariable @Positive(message = "User ID must be a positive number") Long userId,
                                                         HttpServletRequest request) {
        AdminUserResponse data = adminAiService.unblockUser(userId);
        return ResponseEntity.ok(
                ApiResponse.success(data, "User unblocked successfully", request.getRequestURI())
        );
    }

    @PatchMapping("/users/{userId}/role")
    public ResponseEntity<ApiResponse<AdminUserResponse>> assignRole(@PathVariable @Positive(message = "User ID must be a positive number") Long userId,
                                                        @RequestBody Map<String, String> body,
                                                        HttpServletRequest request) {
        String role = body.get("role");
        if (role == null || role.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Role must not be blank", HttpStatus.BAD_REQUEST, request.getRequestURI()));
        }
        AdminUserResponse data = adminAiService.assignRole(userId, role);
        return ResponseEntity.ok(
                ApiResponse.success(data, "Role assigned successfully", request.getRequestURI())
        );
    }

    // ── AI Log Monitoring ─────────────────────────────────────────

    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<List<AiRecommendationLog>>> getAllLogs(HttpServletRequest request) {
        List<AiRecommendationLog> data = adminAiService.getAllLogs();
        return ResponseEntity.ok(
                ApiResponse.success(data, "Logs fetched successfully", request.getRequestURI())
        );
    }

    @GetMapping("/logs/{username}")
    public ResponseEntity<ApiResponse<List<AiRecommendationLog>>> getUserLogs(@PathVariable String username,
                                                                              HttpServletRequest request) {
        List<AiRecommendationLog> data = adminAiService.getUserLogs(username);
        return ResponseEntity.ok(
                ApiResponse.success(data, "User logs fetched successfully", request.getRequestURI())
        );
    }
}
