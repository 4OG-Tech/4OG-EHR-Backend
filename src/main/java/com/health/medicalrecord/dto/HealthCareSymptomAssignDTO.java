package com.health.medicalrecord.dto;

import java.util.List;
import lombok.Data;

@Data
public class HealthCareSymptomAssignDTO {
    private List<String> symptomAssignIds;
	private String healthCareSymptomAssignId;
	private String icd10Code;
	private String description;
	private String notes;
	private String dataFrom;
	private List<String> labels; 
}
