package com.health.medicalrecord.dto;

import java.util.List;

import lombok.Data;

@Data
public class HealthCareOncologyDTO {
	
	private String healthCareOncologyId;
	private String healthCareVisitId;
	private String partyId;
	private String cancerType;
	private String siteOrgan;
	private String histologyType;
	private String grade;
	private String tumorStage;
	private String nodalStage;
	private String metastasisStage;
	private String overallStage;
	private String performanceStatus;
	private String painSeverity;
	private String painLocation;
	private String painNature;
	private String painDuration;
	private List<String> therapiesReceived;
	private String treatmentDateStart;
    private String treatmentDateEnd;
	private String treatmentResponse;
	private String toxicities;
	private String createDated;
	private String lastUpdated;
	private String createdBy;
}