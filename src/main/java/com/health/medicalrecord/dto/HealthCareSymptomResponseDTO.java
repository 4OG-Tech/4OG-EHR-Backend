package com.health.medicalrecord.dto;

import java.util.Map;
import java.util.Set;

import lombok.Data;

@Data
public class HealthCareSymptomResponseDTO {

	private String healthCareVisitId;
	private String healthCareSymptomId;
	private String patientPartyId;
	private String icd10Code;
	private String description;
    private String notes;
    private String durationDays;
	private Map<String, Object> fromDate;
    private Map<String, Object> thruDate;
    private String createdStamp;
    private String lastUpdatedStamp;
    private String userFullName;
    private Set<String> labels;
}
