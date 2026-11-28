package com.health.medicalrecord.dto;

import java.time.LocalDateTime;
import java.util.Map;
import lombok.Data;

@Data
public class HealthCareCustomFormRequestDto {
    private String healthCareVisitId;
    private String partyId;
    private String formId;
    private String parentId;
    private String formTitle;
    private Map<String, Object> formData; 
    private LocalDateTime fromDate;
    private LocalDateTime thruDate;
    private String patientPartyId;
    private String healthCareFormId;
}