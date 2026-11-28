package com.health.medicalrecord.dto;

import java.sql.Timestamp;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.health.common.service.TimestampSerializer;

import lombok.Data;

@Data
public class HealthCareDiagnosisRequestDTO {
	private String healthCareVisitId;			// "HEALTH_CARE_VISIT_ID "
	private String healthCareDiagnosisId;  //"HEALTH_CARE_DIAGNOSIS_ID"
    private String codeType;         // "ICD_10", "SNOMED_CT", "FREE_TEXT"
    private String code;             // ICD10_CM_ID or SNOMED_CT or free text description
    private String description;
    private String notes;
    private String patientPartyId;          // Patient ID
    private String healthCareVisitReasonId;
    private List<String> labels;
    
    
    @JsonSerialize(using = TimestampSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm")
    private Timestamp fromDate;
    
    @JsonSerialize(using = TimestampSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm")
    private Timestamp thruDate;
    private boolean addFavourites;
    
}
