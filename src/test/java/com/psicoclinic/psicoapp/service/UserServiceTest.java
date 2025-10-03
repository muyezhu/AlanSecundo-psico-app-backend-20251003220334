package com.psicoclinic.psicoapp.service;

import com.psicoclinic.psicoapp.dto.UserInfoDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @InjectMocks
    private UserService userService;

    private Authentication authentication;
    private Jwt jwt;

    @BeforeEach
    void setUp() {
        authentication = mock(Authentication.class);
    }

    @Test
    void getUserInfo_ShouldReturnUserInfo_WithAllClaims() {
        // Arrange
        String userId = "123e4567-e89b-12d3-a456-426614174000";
        String email = "user@example.com";
        String name = "John Doe";

        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", userId);
        claims.put("email", email);
        claims.put("name", name);

        jwt = new Jwt(
            "token-value",
            Instant.now(),
            Instant.now().plusSeconds(3600),
            Map.of("alg", "RS256", "typ", "JWT"),
            claims
        );

        when(authentication.getPrincipal()).thenReturn(jwt);

        // Act
        UserInfoDTO result = userService.getUserInfo(authentication);

        // Assert
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals(email, result.getEmail());
        assertEquals(name, result.getName());
    }

    @Test
    void getUserInfo_ShouldReturnUserInfo_WithPreferredUsername() {
        // Arrange
        String userId = "456e7890-e89b-12d3-a456-426614174111";
        String email = "jane@example.com";
        String preferredUsername = "janedoe";

        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", userId);
        claims.put("email", email);
        claims.put("preferred_username", preferredUsername);

        jwt = new Jwt(
            "token-value",
            Instant.now(),
            Instant.now().plusSeconds(3600),
            Map.of("alg", "RS256", "typ", "JWT"),
            claims
        );

        when(authentication.getPrincipal()).thenReturn(jwt);

        // Act
        UserInfoDTO result = userService.getUserInfo(authentication);

        // Assert
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals(email, result.getEmail());
        assertEquals(preferredUsername, result.getName());
    }

    @Test
    void getUserInfo_ShouldReturnUserInfo_WithGivenAndFamilyName() {
        // Arrange
        String userId = "789e0123-e89b-12d3-a456-426614174222";
        String email = "bob@example.com";
        String givenName = "Bob";
        String familyName = "Smith";
        String expectedFullName = "Bob Smith";

        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", userId);
        claims.put("email", email);
        claims.put("given_name", givenName);
        claims.put("family_name", familyName);

        jwt = new Jwt(
            "token-value",
            Instant.now(),
            Instant.now().plusSeconds(3600),
            Map.of("alg", "RS256", "typ", "JWT"),
            claims
        );

        when(authentication.getPrincipal()).thenReturn(jwt);

        // Act
        UserInfoDTO result = userService.getUserInfo(authentication);

        // Assert
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals(email, result.getEmail());
        assertEquals(expectedFullName, result.getName());
    }

    @Test
    void getUserInfo_ShouldReturnUserInfo_WithOnlyGivenName() {
        // Arrange
        String userId = "abc1234-e89b-12d3-a456-426614174333";
        String email = "alice@example.com";
        String givenName = "Alice";

        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", userId);
        claims.put("email", email);
        claims.put("given_name", givenName);

        jwt = new Jwt(
            "token-value",
            Instant.now(),
            Instant.now().plusSeconds(3600),
            Map.of("alg", "RS256", "typ", "JWT"),
            claims
        );

        when(authentication.getPrincipal()).thenReturn(jwt);

        // Act
        UserInfoDTO result = userService.getUserInfo(authentication);

        // Assert
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals(email, result.getEmail());
        assertEquals(givenName, result.getName());
    }

    @Test
    void getUserInfo_ShouldReturnUserInfo_WithOnlyFamilyName() {
        // Arrange
        String userId = "def5678-e89b-12d3-a456-426614174444";
        String email = "user@example.com";
        String familyName = "Johnson";

        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", userId);
        claims.put("email", email);
        claims.put("family_name", familyName);

        jwt = new Jwt(
            "token-value",
            Instant.now(),
            Instant.now().plusSeconds(3600),
            Map.of("alg", "RS256", "typ", "JWT"),
            claims
        );

        when(authentication.getPrincipal()).thenReturn(jwt);

        // Act
        UserInfoDTO result = userService.getUserInfo(authentication);

        // Assert
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals(email, result.getEmail());
        assertEquals(familyName, result.getName());
    }

    @Test
    void getUserInfo_ShouldReturnUserInfo_WithMinimalClaims() {
        // Arrange
        String userId = "minimal-user-id";

        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", userId);

        jwt = new Jwt(
            "token-value",
            Instant.now(),
            Instant.now().plusSeconds(3600),
            Map.of("alg", "RS256", "typ", "JWT"),
            claims
        );

        when(authentication.getPrincipal()).thenReturn(jwt);

        // Act
        UserInfoDTO result = userService.getUserInfo(authentication);

        // Assert
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertNull(result.getEmail());
        assertNull(result.getName());
    }

    @Test
    void getUserInfo_ShouldThrowException_WhenAuthenticationIsNull() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> userService.getUserInfo(null)
        );
        assertEquals("Invalid authentication object", exception.getMessage());
    }

    @Test
    void getUserInfo_ShouldThrowException_WhenPrincipalIsNotJwt() {
        // Arrange
        when(authentication.getPrincipal()).thenReturn("not-a-jwt");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> userService.getUserInfo(authentication)
        );
        assertEquals("Invalid authentication object", exception.getMessage());
    }

    @Test
    void getUserInfo_ShouldPrioritizeNameOverPreferredUsername() {
        // Arrange
        String userId = "priority-test-id";
        String email = "priority@example.com";
        String name = "Actual Name";
        String preferredUsername = "username123";

        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", userId);
        claims.put("email", email);
        claims.put("name", name);
        claims.put("preferred_username", preferredUsername);

        jwt = new Jwt(
            "token-value",
            Instant.now(),
            Instant.now().plusSeconds(3600),
            Map.of("alg", "RS256", "typ", "JWT"),
            claims
        );

        when(authentication.getPrincipal()).thenReturn(jwt);

        // Act
        UserInfoDTO result = userService.getUserInfo(authentication);

        // Assert
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals(email, result.getEmail());
        assertEquals(name, result.getName()); // Should use 'name' not 'preferred_username'
    }

    @Test
    void getUserInfo_ShouldPrioritizePreferredUsernameOverGivenFamilyName() {
        // Arrange
        String userId = "priority-test-id-2";
        String email = "priority2@example.com";
        String preferredUsername = "preferreduser";
        String givenName = "Given";
        String familyName = "Family";

        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", userId);
        claims.put("email", email);
        claims.put("preferred_username", preferredUsername);
        claims.put("given_name", givenName);
        claims.put("family_name", familyName);

        jwt = new Jwt(
            "token-value",
            Instant.now(),
            Instant.now().plusSeconds(3600),
            Map.of("alg", "RS256", "typ", "JWT"),
            claims
        );

        when(authentication.getPrincipal()).thenReturn(jwt);

        // Act
        UserInfoDTO result = userService.getUserInfo(authentication);

        // Assert
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals(email, result.getEmail());
        assertEquals(preferredUsername, result.getName()); // Should use 'preferred_username' not given/family names
    }
}