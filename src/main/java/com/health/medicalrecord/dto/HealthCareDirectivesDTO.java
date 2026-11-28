package com.health.medicalrecord.dto;

import lombok.Data;
import java.util.Set;
import java.util.List;
@Data
public class HealthCareDirectivesDTO {

	private String healthCareVisitId;
	private String HealthCareDirectiveId;
	private String patientPartyId;
	private String moduleType;
	private String description;
	private boolean addFavourites;
	private String createdStamp;
	private String lastUpdatedStamp;
	private String userFullName;
	private Set<String> labels;
	private List<String> directivelabels;
}
