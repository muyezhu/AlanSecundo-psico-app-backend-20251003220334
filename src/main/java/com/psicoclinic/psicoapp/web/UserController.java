package com.psicoclinic.psicoapp.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    @GetMapping("/me")
    public UserProfileResponse getAuthenticatedUser(@AuthenticationPrincipal Jwt jwt) {
        return new UserProfileResponse(
            getClaimAsString(jwt, "sub"),
            getClaimAsString(jwt, "email"),
            resolveName(jwt)
        );
    }

    private String resolveName(Jwt jwt) {
        String name = getClaimAsString(jwt, "name");
        if (name != null && !name.isBlank()) {
            return name;
        }
        return getClaimAsString(jwt, "preferred_username");
    }

    private String getClaimAsString(Jwt jwt, String claim) {
        Object value = jwt.getClaim(claim);
        return value != null ? value.toString() : null;
    }

    public record UserProfileResponse(String id, String email, String name) {
    }
}
