package com.health.medicalrecord.dto;

import java.util.List;
import lombok.Data;

@Data
public class HealthCareDiagnosisAssignDTO {
	private List<String> diagnosisAssignIds;
	private String healthCareDiagnosisAssgnId;
	private String codeType;
	private String code;
	private String description;
	private String notes;
	private String dataFrom;
	private List<String> labels;
}
