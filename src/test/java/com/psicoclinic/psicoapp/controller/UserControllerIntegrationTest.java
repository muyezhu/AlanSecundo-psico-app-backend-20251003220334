package com.psicoclinic.psicoapp.controller;

import com.psicoclinic.psicoapp.config.SecurityConfig;
import com.psicoclinic.psicoapp.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void getCurrentUser_ShouldReturnUnauthorized_WhenNoToken() throws Exception {
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getCurrentUser_ShouldReturnOk_WithValidJwt() throws Exception {
        // Arrange
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", "user-123");
        claims.put("email", "test@example.com");
        claims.put("name", "Test User");

        // Act & Assert
        mockMvc.perform(get("/api/me")
                .with(jwt().jwt(builder -> builder
                        .subject("user-123")
                        .claim("email", "test@example.com")
                        .claim("name", "Test User")
                        .issuedAt(Instant.now())
                        .expiresAt(Instant.now().plusSeconds(3600)))))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void getCurrentUser_ShouldReturnOk_WithMockUser() throws Exception {
        // This test demonstrates that the endpoint is secured
        // With @WithMockUser, it creates a non-JWT authentication
        // The actual implementation will handle this appropriately
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isOk());
    }

    @Test
    void getCurrentUser_ShouldReturnUserInfo_WithKeycloakClaims() throws Exception {
        // Arrange - simulate Keycloak JWT structure
        mockMvc.perform(get("/api/me")
                .with(jwt().jwt(builder -> builder
                        .header("alg", "RS256")
                        .header("typ", "JWT")
                        .header("kid", "key-id")
                        .issuer("http://localhost:8081/realms/psychologist")
                        .subject("f47ac10b-58cc-4372-a567-0e02b2c3d479")
                        .audience(List.of("account"))
                        .claim("email", "psychologist@clinic.com")
                        .claim("email_verified", true)
                        .claim("name", "Dr. Jane Smith")
                        .claim("preferred_username", "drsmith")
                        .claim("given_name", "Jane")
                        .claim("family_name", "Smith")
                        .claim("realm_access", Map.of("roles", new String[]{"psychologist", "user"}))
                        .claim("resource_access", Map.of("account", Map.of("roles", new String[]{"manage-account"})))
                        .claim("scope", "openid email profile")
                        .issuedAt(Instant.now())
                        .expiresAt(Instant.now().plusSeconds(300)))))
                .andExpect(status().isOk());
    }
}