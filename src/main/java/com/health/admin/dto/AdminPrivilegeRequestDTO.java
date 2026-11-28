package com.health.admin.dto;

import lombok.Data;

@Data
public class AdminPrivilegeRequestDTO {
    private String email;
    private String password;
    private String authorizeStatus;
}
