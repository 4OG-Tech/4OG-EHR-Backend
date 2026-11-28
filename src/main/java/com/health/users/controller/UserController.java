package com.health.users.controller;

import java.util.Map;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.health.users.dto.UserDTO;
import com.health.users.dto.UserDetailsDTO;
import com.health.users.service.UserService;
import com.health.util.Utils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Controller layer for handling HTTP requests related to the UserLogin entity.
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllUserLogins(
    		@RequestParam("partyId") String partyId,
    		@RequestParam("status") String status,
    		@RequestParam("search") String search,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        return Utils.buildPaginatedResponse("users",  userService.getAllUserList(partyId, status, search, pageable));
    }
    
    @PostMapping
    public ResponseEntity<Map<String, String>> createUser(@Valid @RequestBody UserDTO userDTO) {
        return userService.saveUser(userDTO);
    }
    
    @GetMapping("/check-existing-auxiliary-user")
    public ResponseEntity<Map<String, Object>> verifyExistingAuxiliaryUser(@RequestParam("email") String email, @RequestParam("role") String role) {
        return userService.verifyExistingAuxiliaryUser(email, role);
    }
    
    @GetMapping("/{partyId}")
    public UserDetailsDTO getUserDetails(@PathVariable("partyId") String partyId) {
        return userService.getUserInfo(partyId);
    }

    @PutMapping("/{partyId}")
    public ResponseEntity<?> updateUser(
            @PathVariable("partyId") String partyId,
            @RequestBody UserDetailsDTO userDetailsDTO) {
        
        ResponseEntity<Map<String, String>> updatedUser = (ResponseEntity<Map<String, String>>) userService.updateUserDetails(partyId, userDetailsDTO);
        return ResponseEntity.ok(updatedUser);
    }

}