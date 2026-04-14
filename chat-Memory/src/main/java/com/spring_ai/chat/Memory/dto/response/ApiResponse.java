package com.spring_ai.chat.Memory.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
    private LocalDateTime timestamp;
    private String message;
    private T data;
    private int status;
    private String path;
    private boolean success;

    public static <T> ApiResponse<T> success(T data, String message, String path) {
        return new ApiResponse<>(
                LocalDateTime.now(),
                message,
                data,
                HttpStatus.OK.value(),
                path,
                true
        );
    }

    public static <T> ApiResponse<T> error(String message, HttpStatus status, String path) {
        return new ApiResponse<>(
            LocalDateTime.now(),
                message,
                null,
                status.value(),
                path,
                false
        );
    }
}
