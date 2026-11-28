package com.health.medicalrecord.dto;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.health.common.service.TimestampSerializer;

import lombok.Data;

@Data
public class HealthCareSocialDTO  {
	
	private String healthCareSocialId;
    private String partyId; 
    private String healthCareVisitId; 
    private String habitType;
    private String description;
    private String snomedCt;
    @JsonSerialize(using = TimestampSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm")
    private Timestamp fromDate;
    
    @JsonSerialize(using = TimestampSerializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm")
    private Timestamp thruDate;
    private String createdStamp;
    private String lastUpdatedStamp;
    private String userFullName;
	
}
