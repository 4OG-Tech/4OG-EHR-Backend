package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class HealthCareAmendmentDTO {
    
    private String healthCareAmendmentId;
    private String patientPartyId;
    private String healthCareVisitId;
    private String source;
    private String notes;
    private String status;
    private String reason;
    
    private String userType;
    private String userFullName;

}
