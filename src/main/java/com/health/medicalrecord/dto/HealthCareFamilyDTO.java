package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class HealthCareFamilyDTO {
	
	private String healthCareVisitId;
	private String healthCareFamilyId;
	private String patientPartyId;
	private String relationShip;
	private String codeType;
	private String code;
	private String description;
	private String notes;
	private String createdStamp;
	private String lastUpdatedStamp;
	private String userFullName;
}
