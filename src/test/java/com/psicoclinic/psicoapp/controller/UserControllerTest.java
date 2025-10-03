package com.psicoclinic.psicoapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.psicoclinic.psicoapp.dto.UserInfoDTO;
import com.psicoclinic.psicoapp.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        // Setup will be done in each test as needed
    }

    @Test
    void getCurrentUser_ShouldReturnUserInfo_WhenAuthenticated() throws Exception {
        // Arrange
        String userId = "123e4567-e89b-12d3-a456-426614174000";
        String email = "user@example.com";
        String name = "John Doe";
        
        UserInfoDTO expectedUserInfo = new UserInfoDTO(userId, email, name);
        
        when(userService.getUserInfo(any(Authentication.class))).thenReturn(expectedUserInfo);
        
        // Act & Assert
        mockMvc.perform(get("/api/me")
                .with(jwt().jwt(builder -> builder
                        .subject(userId)
                        .claim("email", email)
                        .claim("name", name))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.name").value(name));
    }

    @Test
    void getCurrentUser_ShouldReturnUnauthorized_WhenNotAuthenticated() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/me")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getCurrentUser_ShouldReturnUserInfo_WithPreferredUsername() throws Exception {
        // Arrange
        String userId = "456e7890-e89b-12d3-a456-426614174111";
        String email = "jane@example.com";
        String preferredUsername = "janedoe";
        
        UserInfoDTO expectedUserInfo = new UserInfoDTO(userId, email, preferredUsername);
        
        when(userService.getUserInfo(any(Authentication.class))).thenReturn(expectedUserInfo);
        
        // Act & Assert
        mockMvc.perform(get("/api/me")
                .with(jwt().jwt(builder -> builder
                        .subject(userId)
                        .claim("email", email)
                        .claim("preferred_username", preferredUsername))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.name").value(preferredUsername));
    }

    @Test
    void getCurrentUser_ShouldReturnUserInfo_WithGivenAndFamilyName() throws Exception {
        // Arrange
        String userId = "789e0123-e89b-12d3-a456-426614174222";
        String email = "bob@example.com";
        String givenName = "Bob";
        String familyName = "Smith";
        String fullName = "Bob Smith";
        
        UserInfoDTO expectedUserInfo = new UserInfoDTO(userId, email, fullName);
        
        when(userService.getUserInfo(any(Authentication.class))).thenReturn(expectedUserInfo);
        
        // Act & Assert
        mockMvc.perform(get("/api/me")
                .with(jwt().jwt(builder -> builder
                        .subject(userId)
                        .claim("email", email)
                        .claim("given_name", givenName)
                        .claim("family_name", familyName))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.name").value(fullName));
    }

    @Test
    @WithMockUser
    void getCurrentUser_ShouldHandleNonJwtAuthentication() throws Exception {
        // Arrange
        UserInfoDTO expectedUserInfo = new UserInfoDTO("mock-user", null, null);
        
        when(userService.getUserInfo(any(Authentication.class))).thenReturn(expectedUserInfo);
        
        // Act & Assert - This will use a non-JWT authentication (UsernamePasswordAuthenticationToken)
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("mock-user"));
    }

    @Test
    void getCurrentUser_ShouldReturnUserInfo_WithKeycloakClaims() throws Exception {
        // Arrange
        String userId = "f47ac10b-58cc-4372-a567-0e02b2c3d479";
        String email = "psychologist@clinic.com";
        String name = "Dr. Jane Smith";
        
        UserInfoDTO expectedUserInfo = new UserInfoDTO(userId, email, name);
        
        when(userService.getUserInfo(any(Authentication.class))).thenReturn(expectedUserInfo);
        
        // Act & Assert - simulate Keycloak JWT structure
        mockMvc.perform(get("/api/me")
                .with(jwt().jwt(builder -> builder
                        .header("alg", "RS256")
                        .header("typ", "JWT")
                        .header("kid", "key-id")
                        .issuer("http://localhost:8081/realms/psychologist")
                        .subject(userId)
                        .audience(java.util.List.of("account"))
                        .claim("email", email)
                        .claim("email_verified", true)
                        .claim("name", name)
                        .claim("preferred_username", "drsmith")
                        .claim("given_name", "Jane")
                        .claim("family_name", "Smith")
                        .claim("realm_access", Map.of("roles", new String[]{"psychologist", "user"}))
                        .claim("resource_access", Map.of("account", Map.of("roles", new String[]{"manage-account"})))
                        .claim("scope", "openid email profile")
                        .issuedAt(Instant.now())
                        .expiresAt(Instant.now().plusSeconds(300)))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.name").value(name));
    }
}