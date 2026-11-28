package com.health.medicalrecord.dto;

import java.sql.Date;

import lombok.Data;

@Data
public class HealthCareDentalDTO {
	
	private String healthCareDentalId;
	private String healthCareVisitId;
	private String patientPartyId;
	private String mainConcern;
	private String concernDuration;
	private String durationType;
	private String dentalExam;
	private String extraoralExaminationFindings;
	private String intraoralFindings;
	private String hardTissueCharting;
	private String bleedingOnProbing;
	private String toothDecay;
	private String calculusStatus;
	private String implantPresent;
	private String implantLocation;
	private Date placementDate;
	private String systemUsed;
	private String createDated;
    private String lastUpdated;
    private String createdBy;
	
}
