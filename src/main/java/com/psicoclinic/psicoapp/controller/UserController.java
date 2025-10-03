package com.psicoclinic.psicoapp.controller;

import com.psicoclinic.psicoapp.dto.UserInfoDTO;
import com.psicoclinic.psicoapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * GET /me endpoint that returns current user information
     * 
     * @param authentication Spring Security Authentication object containing JWT token
     * @return UserInfoDTO with user id, email, and name
     */
    @GetMapping("/me")
    public ResponseEntity<UserInfoDTO> getCurrentUser(Authentication authentication) {
        UserInfoDTO userInfo = userService.getUserInfo(authentication);
        return ResponseEntity.ok(userInfo);
    }
}