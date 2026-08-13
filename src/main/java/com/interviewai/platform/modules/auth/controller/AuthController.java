package com.interviewai.platform.modules.auth.controller;

import com.interviewai.platform.common.api.ApiResponse;
import com.interviewai.platform.common.utils.SecurityUtils;
import com.interviewai.platform.modules.auth.dto.AuthResponse;
import com.interviewai.platform.modules.auth.dto.LoginRequest;
import com.interviewai.platform.modules.auth.dto.RegisterRequest;
import com.interviewai.platform.modules.auth.dto.UserResponse;
import com.interviewai.platform.modules.auth.service.AuthService;
import com.interviewai.platform.modules.user.entity.User;
import com.interviewai.platform.modules.user.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for user registration, login, and profile fetching")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account with ROLE_USER or specified role")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return new ResponseEntity<>(ApiResponse.success("User registered successfully", response), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user", description = "Validates user credentials and returns JWT Bearer token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user profile", description = "Returns details of the currently authenticated user based on JWT token")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUserProfile() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User profile not found"));
        UserResponse response = authService.mapToUserResponse(user);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
