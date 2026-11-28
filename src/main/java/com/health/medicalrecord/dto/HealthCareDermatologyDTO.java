package com.health.medicalrecord.dto;

import java.util.List;

import lombok.Data;

@Data
public class HealthCareDermatologyDTO {
	
	private String healthCareDermatologyId;
	private String healthCareVisitId;
	private String partyId;
	private String skinColour;
	private String skinType;
	private String skinFindingsType;
	private String skinFindingsColour;
	private String skinFindingsShape;
	private String skinFindingsTexture;
	private String skinDescription;
	private String hairScalpCondition;
	private String hairType;
	private String hairDensity;
	private String hairDescription;
	private String hairBreakage;
	private String patternOfHairLoss;
	private List<String> hairConditions;
	private String nailShape;
	private String nailColour;
	private String nailTexture;
	private String nailInvolvement;
	private String nailSurfaceChanges;
	private String nailDescription;
	private String createDated;
	private String lastUpdated;
	private String createdBy;
}
