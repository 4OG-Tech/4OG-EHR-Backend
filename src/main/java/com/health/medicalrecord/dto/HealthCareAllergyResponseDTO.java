package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class HealthCareAllergyResponseDTO {

	private String healthCareAllergyId;
    private String patientPartyId;
    private String healthCareVisitId;
    private String allergyType;
    private String allergen;
    private String reaction;
    private String description;
    private String snomedCt;
    private String rxnorm;
    private String shortDescription;
    private String status;
    private String severity;
    private String onSet;
    private String createdStamp;
    private String lastUpdatedStamp;
    private String userFullName;
	
}
