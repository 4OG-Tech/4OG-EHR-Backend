package com.health.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for admin refresh token request
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminRefreshTokenDTO {

    @NotBlank(message = "Refresh token is required")
    private String refreshToken;
}
