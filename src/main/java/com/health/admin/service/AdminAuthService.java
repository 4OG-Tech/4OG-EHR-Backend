package com.health.admin.service;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.health.admin.constants.AdminConstants;
import com.health.admin.dto.AdminLoginDTO;
import com.health.admin.dto.AdminLoginResponseDTO;
import com.health.admin.dto.AdminRefreshTokenDTO;
import com.health.admin.dto.AdminTokenDTO;
import com.health.admin.exception.AdminAuthException;
import com.health.admin.repository.AdminUserListRepository;
import com.health.model.entity.AdminUserList;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for admin authentication operations
 * Handles login, logout, and token refresh for admin users
 * Uses AdminUserList for authorization and credentials
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private final AdminUserListRepository adminUserListRepository;
    private final AdminJwtService adminJwtService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Authenticate admin user and generate tokens
     */
    @Transactional(readOnly = true)
    public ResponseEntity<Object> login(AdminLoginDTO loginDTO) {
        String email = loginDTO.getEmail().toLowerCase().trim();
        log.info("Admin login attempt for email: {}", email);

        // Find admin user in admin_user_list
        AdminUserList adminUser = adminUserListRepository.findByUserLoginId(email)
                .orElseThrow(() -> {
                    log.warn("Admin user not found: {}", email);
                    return AdminAuthException.userNotFound();
                });

//        // Check if admin is authorized
//        if (!"Y".equalsIgnoreCase(adminUser.getAuthorizeStatus())) {
//            log.warn("Login attempt for unauthorized admin account: {}", email);
//            throw AdminAuthException.accountInactive();
//        }

        // Verify password
        if (adminUser.getPassword() == null ||
            !passwordEncoder.matches(loginDTO.getPassword(), adminUser.getPassword())) {
            log.warn("Invalid password for admin: {}", email);
            throw AdminAuthException.invalidCredentials();
        }

        // Generate tokens
        AdminTokenDTO tokens = adminJwtService.generateTokens(adminUser);

        // Build response
        AdminLoginResponseDTO response = AdminLoginResponseDTO.builder()
                .userLoginId(adminUser.getUserLoginId())
                .authorizeStatus(adminUser.getAuthorizeStatus())
                .token(tokens)
                .message(AdminConstants.LOGIN_SUCCESS)
                .build();

        log.info("Admin login successful for: {}", email);
        return buildSuccessResponse(response);
    }

    /**
     * Refresh access token using refresh token
     */
    @Transactional(readOnly = true)
    public ResponseEntity<Object> refreshToken(AdminRefreshTokenDTO refreshTokenDTO) {
        String refreshToken = refreshTokenDTO.getRefreshToken();

        // Validate refresh token
        if (!adminJwtService.isValidToken(refreshToken)) {
            throw AdminAuthException.invalidToken();
        }

        if (!adminJwtService.isRefreshToken(refreshToken)) {
            throw AdminAuthException.invalidToken();
        }

        if (adminJwtService.isTokenExpired(refreshToken)) {
            throw AdminAuthException.tokenExpired();
        }

        // Extract admin info from token
        String userLoginId = adminJwtService.extractUsername(refreshToken);

        // Verify admin still exists and is authorized
        AdminUserList adminUser = adminUserListRepository.findActiveByUserLoginId(userLoginId)
                .orElseThrow(AdminAuthException::invalidToken);

        log.info("Token refreshed for admin: {}", userLoginId);
        return ResponseEntity.ok(Map.of("message", AdminConstants.TOKEN_REFRESHED, "result", adminJwtService.generateTokens(adminUser)));
    }

    /**
     * Logout admin user (invalidate token)
     */
    public ResponseEntity<Object> logout(String token) {
        // In a production environment, you would add the token to a blacklist
        // or use Redis to track invalidated tokens
        log.info("Admin logout requested");
        return ResponseEntity.ok(Map.of("message", AdminConstants.LOGOUT_SUCCESS));
    }

    /**
     * Get admin profile by token
     */
    @Transactional(readOnly = true)
    public ResponseEntity<Object> getProfile(String token) {
        String userLoginId = adminJwtService.extractUsername(token);

        AdminUserList adminUser = adminUserListRepository.findByUserLoginId(userLoginId)
                .orElseThrow(AdminAuthException::invalidToken);

        Map<String, Object> profile = new HashMap<>();
        profile.put("userLoginId", adminUser.getUserLoginId());
        profile.put("authorizeStatus", adminUser.getAuthorizeStatus());

        return ResponseEntity.ok(Map.of("result", profile));
    }

    /**
     * Build success response
     */
    private ResponseEntity<Object> buildSuccessResponse(Object data) {
        return ResponseEntity.status(HttpStatus.OK).body(Map.of("result", data));
    }
}
