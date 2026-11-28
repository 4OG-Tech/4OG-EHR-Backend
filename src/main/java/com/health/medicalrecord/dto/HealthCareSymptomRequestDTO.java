package com.health.medicalrecord.dto;

import java.sql.Timestamp;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.health.common.service.TimestampSerializer;

import lombok.Data;

@Data
public class HealthCareSymptomRequestDTO {

	private String healthCareVisitId;
	private String healthCareSymptomId;
	private String patientPartyId;
	private String icd10Code;
	private String description;
    private String notes;
    private String durationDays;
    private List<String> labels;
    
    @JsonSerialize(using = TimestampSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm")
    private Timestamp fromDate;
    
    @JsonSerialize(using = TimestampSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm")
    private Timestamp thruDate;
    private boolean addFavourites;
	
}
