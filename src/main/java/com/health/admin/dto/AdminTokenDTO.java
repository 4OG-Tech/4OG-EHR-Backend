package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for admin JWT tokens
 * Contains access and refresh tokens for admin authentication
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminTokenDTO {

    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
    private String tokenType;

    public static AdminTokenDTO of(String accessToken, String refreshToken, Long expiresIn) {
        return AdminTokenDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(expiresIn)
                .tokenType("Bearer")
                .build();
    }
}
