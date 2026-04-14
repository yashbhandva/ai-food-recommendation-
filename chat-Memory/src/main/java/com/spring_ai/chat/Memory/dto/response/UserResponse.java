package com.spring_ai.chat.Memory.dto.response;

import com.spring_ai.chat.Memory.entity.Role;
import jakarta.persistence.CascadeType;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private Long userId;

    private String username;

    private String email;

    private Set<Role> userRole;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
