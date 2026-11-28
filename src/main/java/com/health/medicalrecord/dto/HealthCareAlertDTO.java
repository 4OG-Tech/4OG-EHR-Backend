package com.health.medicalrecord.dto;

import java.util.Date;

import lombok.Data;

/**
 * DTO for creating/updating HealthCareAlert
 */
@Data
public class HealthCareAlertDTO {
    private String healthCareAlertId;
    private String healthCareVisitId;
    private String patientPartyId;
    private String alert;
    private String visibility;
    private String visibilityPartyId;
}
