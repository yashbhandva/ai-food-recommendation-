package com.spring_ai.chat.Memory.service;

import com.spring_ai.chat.Memory.dto.request.UserRequest;
import com.spring_ai.chat.Memory.dto.response.UserResponse;

public interface AuthService {
    UserResponse registerUser(UserRequest registrationRequest);
}
