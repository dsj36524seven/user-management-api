package com.portfolio.usermanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.usermanagement.dto.request.LoginRequest;
import com.portfolio.usermanagement.dto.request.RegisterRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("AuthController Integration Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/v1/auth/register - should return 201 and JWT token")
    void register_shouldReturn201_withToken() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setUserFirstname("Jane");
        request.setUserSurname("Doe");
        request.setUserEmail("jane.doe@example.com");
        request.setUserPhone("+447911123456");
        request.setPassword("securePass123");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.userEmail").value("jane.doe@example.com"))
                .andExpect(jsonPath("$.user.userId").isNotEmpty());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - should return 400 when email is invalid")
    void register_shouldReturn400_whenEmailInvalid() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setUserFirstname("Jane");
        request.setUserSurname("Doe");
        request.setUserEmail("not-an-email");
        request.setPassword("securePass123");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.userEmail").exists());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - should return 409 when email already exists")
    void register_shouldReturn409_whenEmailDuplicated() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setUserFirstname("John");
        request.setUserSurname("Doe");
        request.setUserEmail("duplicate@example.com");
        request.setPassword("securePass123");

        // First registration
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // Duplicate registration
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("duplicate@example.com")));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - should return 200 and JWT token")
    void login_shouldReturn200_withToken() throws Exception {
        // Register first
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUserFirstname("John");
        registerRequest.setUserSurname("Smith");
        registerRequest.setUserEmail("john.smith@example.com");
        registerRequest.setPassword("securePass123");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        // Now login
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUserEmail("john.smith@example.com");
        loginRequest.setPassword("securePass123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.user.userEmail").value("john.smith@example.com"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - should return 401 on wrong password")
    void login_shouldReturn401_onWrongPassword() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUserEmail("nobody@example.com");
        loginRequest.setPassword("wrongPassword");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }
}
