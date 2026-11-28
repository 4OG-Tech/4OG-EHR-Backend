package com.health.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminActiveSessionDTO {
    private String visitId;
    private String userName;
    private String userLoginId;
    private String loginTime;
    private String ipAddress;
    private String serverHost;
}
