package com.psicoclinic.psicoapp.service;

import com.psicoclinic.psicoapp.dto.UserDTO;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    public UserDTO getUserFromJwt(Jwt principal) {
        String id = principal.getSubject();
        String email = principal.getClaim("email");
        String name = principal.getClaim("name");
        return new UserDTO(id, email, name);
    }
}