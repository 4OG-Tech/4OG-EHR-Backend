package com.health.medicalrecord.dto;

import java.util.List;

import lombok.Data;

@Data
public class HealthCareGynecologyDTO {
	
	private String healthCareGynecologyId;
	private String healthCareVisitId;
	private String patientPartyId;
	private String menarcheAge;
	private String menopauseAge;
	private String cycleRegularity;
	private String cycleDuration;
	private String daysCycle;
	private String flow;
	private String dysmenorrhea;
	private String sexuallyActive;
	private List<String> contraceptiveMethod;
	private List<String> presentingComplaint;
	private String notes;
	
	private String gravida;
	private String para;
	private String abortion;
	private String livingChildren;
	private String datePregnancyConfirmed;
	private String gestationalAge;
	private String estimatedDueDate;
	private String urineAnalysis;
	private String hemoglobin;
	private String fetalHeartRatePattern;
	private String fetalHeartRate;
	private String fundalHeight;
	private String ultrasoundFindings;
	private List<String> pregnancyComplications;
	private String highRiskPregnancy;

	private String createDated;
    private String lastUpdated;
    private String createdBy;
}
