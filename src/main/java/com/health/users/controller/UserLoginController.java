package com.health.users.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.health.model.entity.UserLogin;
import com.health.users.service.UserLoginService;

import java.util.List;

/**
 * Controller layer for handling HTTP requests related to the UserLogin entity.
 */
@RestController
@RequestMapping("/api1")
@RequiredArgsConstructor
public class UserLoginController {

    private final UserLoginService userLoginService;

    // Fetch all user logins
    @GetMapping
    public List<UserLogin> getAllUserLogins() {
        return userLoginService.getAllUserLogins();
    }
    
    @GetMapping("/Hello")
    //@PreAuthorize("hasRole('ADMIN')") 
    public ResponseEntity<UserLogin> usersData() {
    	String userLoginId = "kfnikehej@emltmp.com";
        return userLoginService.getUserLoginById(userLoginId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // Fetch a user login by ID
    @GetMapping("/{userLoginId}")
    public ResponseEntity<UserLogin> getUserLoginById(@PathVariable String userLoginId) {
        return userLoginService.getUserLoginById(userLoginId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete a user login by ID
    @DeleteMapping("/{userLoginId}")
    public ResponseEntity<Void> deleteUserLogin(@PathVariable String userLoginId) {
        userLoginService.deleteUserLogin(userLoginId);
        return ResponseEntity.noContent().build();
    }
}