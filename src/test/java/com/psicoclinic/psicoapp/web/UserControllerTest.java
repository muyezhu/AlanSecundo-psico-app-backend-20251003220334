package com.psicoclinic.psicoapp.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.psicoclinic.psicoapp.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnUserProfileFromJwtClaims() throws Exception {
        mockMvc.perform(get("/me")
                .with(jwt().jwt(jwt -> jwt
                    .claim("sub", "user-id")
                    .claim("email", "user@example.com")
                    .claim("name", "User Name"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value("user-id"))
            .andExpect(jsonPath("$.email").value("user@example.com"))
            .andExpect(jsonPath("$.name").value("User Name"));
    }

    @Test
    void shouldFallbackToPreferredUsernameWhenNameIsMissing() throws Exception {
        mockMvc.perform(get("/me")
                .with(jwt().jwt(jwt -> jwt
                    .claim("sub", "user-id")
                    .claim("email", "user@example.com")
                    .claim("preferred_username", "user.preferred"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("user.preferred"));
    }
}
