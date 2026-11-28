package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for admin login response
 * Contains authentication tokens and admin user details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminLoginResponseDTO {

    private String userLoginId;
    private String authorizeStatus;
    private AdminTokenDTO token;
    private String message;
}
