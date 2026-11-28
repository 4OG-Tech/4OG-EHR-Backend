package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class HealthCareDiabetesDTO {

	private String healthCareDiabetesId;
	private String healthCareVisitId;
	private String patientPartyId;
	// Diabetes details
	private String diabetesType;
	// diabetes duration
	private String diabetesDuration;
	private String diabetesUnit;
	// Fasting glucose unit
	private String fastingGlucose;
	private String postPrandialGlucose;
	private String fastingUnit;
	private String hba1c;
	//symptoms
	private String diabetesSymptoms;
	
	// Complications
	private String ldl;
	private String hdl;
	private String tgl;
	private String totalCholesterol;
	private String tsh;
	
	// Diabetes complications
	private String edema;
	private String footUlcersOrProblems;
	private String diabeticNephropathy;
	
	private String createDated;
    private String lastUpdated;
    private String createdBy;
	
}
