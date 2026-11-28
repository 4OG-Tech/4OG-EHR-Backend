package com.health.admin.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminAccountStatisticsDTO {

    private String createdOn;
    private Long accountsCreated;
}
