package com.health.medicalrecord.dto;
import lombok.Data;

@Data
public class HealthCarePediatricsDTO {
	
	private String healthCarePediatricsId;
	private String healthCareVisitId;
	private String patientPartyId;
	
	//vital data
	
	private String skin;
	private String heartSounds;
	private String breathSounds;
	private String abdomen;
	private String complications;
	private String chronicConditions;
	private String nutritionConcerns;
	private String infections;
	private String createDated;
    private String lastUpdated;
    private String createdBy;
}
