package com.health.medicalrecord.dto;

import java.util.List;

import lombok.Data;

@Data
public class HealthCarePulmonologyDTO {

	private String healthCarePulmonologyId;
	private String healthCareVisitId;
	private String partyId;
	private List<String> mainConcern;
	private String concernDuration;
	private String concernDurationUnit;
	private String onset;
	private String progression;
	private String coughType;
	private String frequencyType;
	private String sputumType;
	private String dyspneaSeverity;
	private String dyspneaType;
	private String wheezing;
	private String hemoptysis;
	private String createDated;
    private String lastUpdated;
    private String createdBy;
}