package com.health.medicalrecord.dto;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HealthCareCustomFormResponseDto {

    private String formListId;
    private String healthCareVisitId;
    private String partyId;
    private String parentId;
    private String formTitle;
    private Map<String, Object> formData;
    private LocalDateTime fromDate;
    private LocalDateTime thruDate;
    private LocalDateTime createdStamp;
    private LocalDateTime lastUpdatedStamp;
    private String createdByUserLogin;
    private String lastUpdatedByUserLogin;
    private String healthCareFormListDataId;
}