package com.spring_ai.chat.Memory.controller;

import com.spring_ai.chat.Memory.dto.request.LoginRequest;
import com.spring_ai.chat.Memory.dto.request.UserRequest;
import com.spring_ai.chat.Memory.dto.response.ApiResponse;
import com.spring_ai.chat.Memory.dto.response.LoginResponse;
import com.spring_ai.chat.Memory.dto.response.UserResponse;
import com.spring_ai.chat.Memory.service.AuthService;
import com.spring_ai.chat.Memory.utils.JwtUtils;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @PostMapping("/sign-up")
    public ResponseEntity<ApiResponse<UserResponse>> registerUser(@Valid @RequestBody UserRequest request,
                                                                  HttpServletRequest path){

        UserResponse data = authService.registerUser(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        ApiResponse.success(data ,"user registration complete successfully." ,path.getRequestURI() )
                );
    }

    @PostMapping("/sign-in")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request, HttpServletRequest path) {

        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
        } catch (
                AuthenticationException authenticationException) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(
                            ApiResponse.error(authenticationException.getMessage(), HttpStatus.UNAUTHORIZED, path.getRequestURI())
                    );
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtils.generateTokenForUser(userDetails);

        Set<String > authority = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        LoginResponse data = new LoginResponse(token , authentication.getName() ,authority);
        return ResponseEntity.status(HttpStatus.OK)
                .body(
                        ApiResponse.success(data , "Authentication success" ,path.getRequestURI())
                );
    }
}