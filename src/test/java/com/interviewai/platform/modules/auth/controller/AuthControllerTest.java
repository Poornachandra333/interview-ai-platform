package com.interviewai.platform.modules.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.interviewai.platform.modules.auth.dto.AuthResponse;
import com.interviewai.platform.modules.auth.dto.LoginRequest;
import com.interviewai.platform.modules.auth.dto.RegisterRequest;
import com.interviewai.platform.modules.auth.dto.UserResponse;
import com.interviewai.platform.modules.auth.service.AuthService;
import com.interviewai.platform.modules.user.entity.Role;
import com.interviewai.platform.modules.user.repository.UserRepository;
import com.interviewai.platform.security.JwtAuthenticationFilter;
import com.interviewai.platform.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private AuthResponse authResponse;

    @BeforeEach
    void setUp() {
        registerRequest = RegisterRequest.builder()
                .fullName("Jane Doe")
                .email("jane@example.com")
                .password("Password@123")
                .role(Role.ROLE_USER)
                .build();

        loginRequest = LoginRequest.builder()
                .email("jane@example.com")
                .password("Password@123")
                .build();

        UserResponse userResponse = UserResponse.builder()
                .id(1L)
                .fullName("Jane Doe")
                .email("jane@example.com")
                .role(Role.ROLE_USER)
                .build();

        authResponse = AuthResponse.builder()
                .accessToken("mock_jwt_token_for_test")
                .user(userResponse)
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - Should register user and return 201 CREATED")
    void register_Returns201Created() throws Exception {
        when(authService.register(any(RegisterRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User registered successfully"))
                .andExpect(jsonPath("$.data.accessToken").value("mock_jwt_token_for_test"))
                .andExpect(jsonPath("$.data.user.email").value("jane@example.com"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - Should authenticate user and return 200 OK")
    void login_Returns200Ok() throws Exception {
        when(authService.login(any(LoginRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/api/v1/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.accessToken").value("mock_jwt_token_for_test"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - Should return 400 BAD REQUEST when request validation fails")
    void register_InvalidRequest_Returns400() throws Exception {
        RegisterRequest invalidRequest = RegisterRequest.builder()
                .fullName("")
                .email("invalid-email")
                .password("short")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
