package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class HealthCareResultDTO {
	private String resultId;
    private String resultVal;
    private String unit;
    private String curatedRange;
    private String abnormal;
    private String labId;
    private String loincNum;
    private String testCodeNum;
    private String description;
    private String shortDescription;
    private String fromDate;
    private String visitId;
    private String patientPartyId;
    private String createdStamp;
    private String lastUpdatedStamp;
    private String userFullName;
}
