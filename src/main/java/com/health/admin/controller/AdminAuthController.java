package com.health.admin.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.health.admin.constants.AdminConstants;
import com.health.admin.dto.AdminLoginDTO;
import com.health.admin.dto.AdminRefreshTokenDTO;
import com.health.admin.service.AdminAuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST Controller for admin authentication
 * Handles admin login, logout, and token refresh operations
 *
 * Base path: /api/admin/auth  (WebConfig adds /v1 prefix → /v1/api/admin/auth)
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(AdminConstants.ADMIN_BASE_PATH + AdminConstants.AUTH_PATH)
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    /**
     * Admin login endpoint
     *
     * POST /api/admin/auth/login
     *
     * @param loginDTO Login credentials (email, password)
     * @return JWT tokens and admin details on success
     */
    @PostMapping(AdminConstants.LOGIN_PATH)
    public ResponseEntity<Object> login(@Valid @RequestBody AdminLoginDTO loginDTO) {
        log.info("Admin login request received for: {}", loginDTO.getEmail());
        return adminAuthService.login(loginDTO);
    }

    /**
     * Refresh access token endpoint
     *
     * POST /api/admin/auth/refresh-token
     *
     * @param refreshTokenDTO Refresh token
     * @return New access and refresh tokens
     */
    @PostMapping(AdminConstants.REFRESH_TOKEN_PATH)
    public ResponseEntity<Object> refreshToken(@Valid @RequestBody AdminRefreshTokenDTO refreshTokenDTO) {
        log.info("Admin token refresh request received");
        return adminAuthService.refreshToken(refreshTokenDTO);
    }

    /**
     * Admin logout endpoint
     *
     * POST /api/admin/auth/logout
     *
     * @param authorization Bearer token from header
     * @return Success message
     */
    @PostMapping(AdminConstants.LOGOUT_PATH)
    public ResponseEntity<Object> logout(@RequestHeader("Authorization") String authorization) {
        String token = extractToken(authorization);
        log.info("Admin logout request received");
        return adminAuthService.logout(token);
    }

    /**
     * Get admin profile endpoint
     *
     * GET /api/admin/auth/profile
     *
     * @param authorization Bearer token from header
     * @return Admin profile details
     */
    @GetMapping(AdminConstants.PROFILE_PATH)
    public ResponseEntity<Object> getProfile(@RequestHeader("Authorization") String authorization) {
        String token = extractToken(authorization);
        log.info("Admin profile request received");
        return adminAuthService.getProfile(token);
    }

    /**
     * Extract token from Authorization header
     */
    private String extractToken(String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        return authorization;
    }
}
