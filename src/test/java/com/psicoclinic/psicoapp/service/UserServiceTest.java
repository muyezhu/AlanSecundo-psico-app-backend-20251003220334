package com.psicoclinic.psicoapp.service;

import com.psicoclinic.psicoapp.dto.UserDTO;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserServiceTest {

    @Test
    public void testGetUserFromJwt() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn("test-id");
        when(jwt.getClaim("email")).thenReturn("test@test.com");
        when(jwt.getClaim("name")).thenReturn("Test User");

        UserService userService = new UserService();
        UserDTO userDTO = userService.getUserFromJwt(jwt);

        assertEquals("test-id", userDTO.getId());
        assertEquals("test@test.com", userDTO.getEmail());
        assertEquals("Test User", userDTO.getName());
    }
}