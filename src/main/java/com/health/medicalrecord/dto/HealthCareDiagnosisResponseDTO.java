package com.health.medicalrecord.dto;

import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.Data;

@Data
public class HealthCareDiagnosisResponseDTO {
	
	private String healthCareVisitId;			// "HEALTH_CARE_VISIT_ID "
	private String healthCareDiagnosisId;  //"HEALTH_CARE_DIAGNOSIS_ID"
    private String codeType;         // "ICD_10", "SNOMED_CT", "FREE_TEXT"
    private String code;             // ICD10_CM_ID or SNOMED_CT or free text description
    private String description;
    private String notes;
    private String patientPartyId;          // Patient ID
    private String healthCareVisitReasonId;
    private Map<String, Object> fromDate;
    private Map<String, Object> thruDate;
    private String createdStamp;
    private String lastUpdatedStamp;
    private String userFullName;
    private Set<String> labels;
}
