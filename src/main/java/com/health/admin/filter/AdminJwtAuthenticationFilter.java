package com.health.admin.filter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import com.google.gson.Gson;
import com.health.admin.constants.AdminConstants;
import com.health.admin.dto.AdminUserDetails;
import com.health.admin.repository.AdminUserListRepository;
import com.health.admin.service.AdminJwtService;
import com.health.model.entity.AdminUserList;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public class AdminJwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final long SERVER_START_TIME = System.currentTimeMillis();

    private final AdminJwtService adminJwtService;
    private final AdminUserListRepository adminUserListRepository;
    private final Gson gson;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private static String authPath = AdminConstants.ADMIN_SECURITY_PATH + AdminConstants.AUTH_PATH;

    private static final List<String> PUBLIC_ADMIN_ENDPOINTS = Arrays.asList(
    		authPath + AdminConstants.LOGIN_PATH,
    		authPath + AdminConstants.REFRESH_TOKEN_PATH
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        if (!path.startsWith(AdminConstants.ADMIN_SECURITY_PATH)) {
            filterChain.doFilter(request, response);
            return;
        }

        if (isPublicAdminEndpoint(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = extractToken(request);
            if (token == null || token.isEmpty()) {
                sendErrorResponse(response, 401, "Missing authentication token", "ADMIN_AUTH_001");
                return;
            }

            if (!adminJwtService.isValidToken(token)) {
                sendErrorResponse(response, 401, "Invalid or expired token", "ADMIN_AUTH_002");
                return;
            }

            if (adminJwtService.isRefreshToken(token)) {
                sendErrorResponse(response, 401, "Invalid token type", "ADMIN_AUTH_003");
                return;
            }

            Date issuedAt = adminJwtService.extractClaim(token, Claims::getIssuedAt);
            if (issuedAt != null && issuedAt.getTime() < SERVER_START_TIME) {
                sendErrorResponse(response, 401, "Your session has expired. Please log in again.", "ADMIN_AUTH_008");
                return;
            }

            String userLoginId = adminJwtService.extractUsername(token);
            if (userLoginId == null || userLoginId.isEmpty()) {
                sendErrorResponse(response, 401, "Invalid token: user not found", "ADMIN_AUTH_004");
                return;
            }

            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                authenticateAdminUser(request, userLoginId);
            }

            filterChain.doFilter(request, response);

        } catch (ExpiredJwtException ex) {
            log.warn("Admin JWT token expired: {}", ex.getMessage());
            sendErrorResponse(response, 401, "Token has expired", "ADMIN_AUTH_005");
        } catch (SignatureException ex) {
            log.warn("Admin JWT signature validation failed: {}", ex.getMessage());
            sendErrorResponse(response, 401, "Invalid token signature", "ADMIN_AUTH_006");
        } catch (Exception ex) {
            log.error("Admin authentication error: {}", ex.getMessage());
            sendErrorResponse(response, 401, "Authentication failed", "ADMIN_AUTH_007");
        }
    }

    private boolean isPublicAdminEndpoint(String path) {
        return PUBLIC_ADMIN_ENDPOINTS.stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length());
        }
        return null;
    }

    private void authenticateAdminUser(HttpServletRequest request, String userLoginId) {
        AdminUserList adminUser = adminUserListRepository.findActiveByUserLoginId(userLoginId)
                .orElseThrow(() -> new RuntimeException("Admin user not found or inactive"));

        AdminUserDetails userDetails = new AdminUserDetails(adminUser);

        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authToken);
        log.debug("Admin user authenticated: {}", userLoginId);
    }

    private void sendErrorResponse(HttpServletResponse response, int status, String message, String code)
            throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        String jsonResponse = String.format(
            "{\"success\":false,\"message\":\"%s\",\"errorCode\":\"%s\"}",
            message,
            code
        );
        response.getWriter().write(jsonResponse);
    }
}
