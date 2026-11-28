package com.health.admin.service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.health.admin.constants.AdminConstants;
import com.health.admin.dto.AdminTokenDTO;
import com.health.model.entity.AdminUserList;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for handling admin JWT token operations
 * Generates, validates, and parses JWT tokens for admin authentication
 */
@Slf4j
@Service
public class AdminJwtService {

    @Value("${com.health.admin.auth.jwt.secret-key}")
    private String secretKey;

    @Value("${com.health.admin.auth.jwt.access-token.validity}")
    private long accessTokenExpiry;

    @Value("${com.health.admin.auth.jwt.refresh-token.validity}")
    private long refreshTokenExpiry;

    /**
     * Get access token expiry in milliseconds
     */
    private long getAccessTokenExp() {
        return TimeUnit.MINUTES.toMillis(accessTokenExpiry);
    }

    /**
     * Get refresh token expiry in milliseconds
     */
    private long getRefreshTokenExp() {
        return TimeUnit.MINUTES.toMillis(refreshTokenExpiry);
    }

    /**
     * Generate access and refresh tokens for admin user
     */
    public AdminTokenDTO generateTokens(AdminUserList adminUser) {
        String accessToken = generateAccessToken(adminUser);
        String refreshToken = generateRefreshToken(adminUser);
        return AdminTokenDTO.of(accessToken, refreshToken, getAccessTokenExp());
    }

    /**
     * Generate access token
     */
    public String generateAccessToken(AdminUserList adminUser) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(AdminConstants.ADMIN_CLAIM_KEY, adminUser.getUserLoginId());
        claims.put("authorizeStatus", adminUser.getAuthorizeStatus());
        claims.put("type", "access");

        return createToken(claims, adminUser.getUserLoginId(), getAccessTokenExp());
    }

    /**
     * Generate refresh token
     */
    public String generateRefreshToken(AdminUserList adminUser) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(AdminConstants.ADMIN_CLAIM_KEY, adminUser.getUserLoginId());
        claims.put("type", "refresh");

        return createToken(claims, adminUser.getUserLoginId(), getRefreshTokenExp());
    }

    /**
     * Create JWT token
     */
    private String createToken(Map<String, Object> claims, String subject, long expiry) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiry))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Get signing key
     */
    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Extract username (userLoginId) from token
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extract admin user login ID from token
     */
    public String extractAdminUserLoginId(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get(AdminConstants.ADMIN_CLAIM_KEY, String.class);
    }

    /**
     * Extract expiration date from token
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extract specific claim from token
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extract all claims from token
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Check if token is expired
     */
    public boolean isTokenExpired(String token) {
        try {
            return extractExpiration(token).before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }

    /**
     * Validate token
     */
    public boolean validateToken(String token, AdminUserList adminUser) {
        try {
            final String username = extractUsername(token);
            return (username.equals(adminUser.getUserLoginId()) && !isTokenExpired(token));
        } catch (Exception e) {
            log.error("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Validate token format and signature
     */
    public boolean isValidToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSignKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }

    /**
     * Check if token is a refresh token
     */
    public boolean isRefreshToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            String type = claims.get("type", String.class);
            return "refresh".equals(type);
        } catch (Exception e) {
            return false;
        }
    }
}
