package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class HealthCareStatusFavoriteDTO {
    private String statusAssignId;
    private String moduleType;
    private String codeId;
    private String description;
    private String startDate; // formatted as yyyy-MM-dd
    private String dataFrom;
}
