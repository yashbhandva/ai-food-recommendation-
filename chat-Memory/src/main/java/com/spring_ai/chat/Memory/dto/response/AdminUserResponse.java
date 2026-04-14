package com.spring_ai.chat.Memory.dto.response;

import com.spring_ai.chat.Memory.entity.Role;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminUserResponse {
    private Long userId;
    private String username;
    private String email;
    private boolean blocked;
    private Set<Role> roles;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
