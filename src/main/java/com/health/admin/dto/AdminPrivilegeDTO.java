package com.health.admin.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminPrivilegeDTO {
    private String id;
    private String email;
    private String password;
    private String authorizationStatus;
}
