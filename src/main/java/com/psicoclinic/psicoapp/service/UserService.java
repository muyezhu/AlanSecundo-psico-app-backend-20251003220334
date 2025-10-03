package com.psicoclinic.psicoapp.service;

import com.psicoclinic.psicoapp.dto.UserInfoDTO;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    /**
     * Extracts user information from the JWT token
     * 
     * @param authentication Spring Security Authentication object
     * @return UserInfoDTO containing user id, email, and name
     */
    public UserInfoDTO getUserInfo(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt)) {
            throw new IllegalArgumentException("Invalid authentication object");
        }

        Jwt jwt = (Jwt) authentication.getPrincipal();
        
        // Extract user information from JWT claims
        String userId = jwt.getSubject(); // The 'sub' claim typically contains the user ID
        String email = getClaimAsString(jwt, "email");
        String name = getClaimAsString(jwt, "name");
        
        // If name is not present, try to get it from other possible claims
        if (name == null || name.isEmpty()) {
            name = getClaimAsString(jwt, "preferred_username");
        }
        
        if (name == null || name.isEmpty()) {
            String givenName = getClaimAsString(jwt, "given_name");
            String familyName = getClaimAsString(jwt, "family_name");
            if (givenName != null || familyName != null) {
                name = ((givenName != null ? givenName : "") + " " + 
                        (familyName != null ? familyName : "")).trim();
            }
        }
        
        return new UserInfoDTO(userId, email, name);
    }
    
    /**
     * Helper method to safely extract string claims from JWT
     * 
     * @param jwt JWT token
     * @param claimName Name of the claim to extract
     * @return String value of the claim or null if not present
     */
    private String getClaimAsString(Jwt jwt, String claimName) {
        Object claim = jwt.getClaim(claimName);
        return claim != null ? claim.toString() : null;
    }
}