package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class HealthCareClinicalHistoryDTO {
	private String healthCareVisitId;
	private String healthCareClinicalHistoryId;
	private String patientPartyId;
	private String historyOfPresentIllness;
	private String pastClinicalHistory;
	private String surgicalHistory;
	private String medicationHistory;
	private String problemHistory;
	private String hospitalization;
	private String createdStamp;
	private String lastUpdatedStamp;
	private String userFullName;
	
}


