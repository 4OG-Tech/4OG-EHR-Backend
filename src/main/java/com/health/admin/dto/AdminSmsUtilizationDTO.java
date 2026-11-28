package com.health.admin.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminSmsUtilizationDTO {
    private String orgId;
    private String orgName;
    private String plan;
    private Integer noOfUsers;
    private Integer total;
    private Integer used;
    private Integer remaining;
}
