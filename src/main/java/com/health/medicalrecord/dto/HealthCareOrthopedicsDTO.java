package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class HealthCareOrthopedicsDTO {

	private String healthCareOrthopedicsId;
	private String healthCareVisitId;
	private String partyId;
	private String location;
	private String severity;
	private String painCharacter;
	private String aggravatingFactors;
	private String strength;
	private String rangeOfMotion;
	private String gait;
	private String createDated;
    private String lastUpdated;
    private String createdBy;
	
}
