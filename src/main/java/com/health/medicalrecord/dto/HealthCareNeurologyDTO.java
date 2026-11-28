package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class HealthCareNeurologyDTO {

	private String healthCareNeurologyId;
	private String healthCareVisitId;
	private String patientPartyId;
	private String muscleStrength;
	private String sensoryCheck;
	private String basicSensoryCheckText;
	private String deepTendonReflexes;
	private String cranialNerveScreening;
	private String gaitBalance;
	private String mentalStatus;
	private String consciousnessLevel;
	private String createDated;
    private String lastUpdated;
    private String createdBy;
	
	
}
