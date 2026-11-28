package com.health.medicalrecord.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HealthCareVisitReasonResponseDTO {
	private String visitId;
    private String visitReasonId;
    private String appointmentType;
    private String appointmentTypeDesc;
    private String description;
    private String historyOfPresentIllness;
    private String userFullName;
    private String createdStamp;
    private String lastUpdatedStamp;
    private Set<String> labels;

    
    public HealthCareVisitReasonResponseDTO(String visitId, String visitReasonId, String appointmentType,
        String appointmentTypeDesc, String description,
        String historyOfPresentIllness, String userFullName,
        LocalDateTime createdStamp, LocalDateTime lastUpdatedStamp) {
		this.visitId = visitId;
		this.visitReasonId = visitReasonId;
		this.appointmentType = appointmentType;
		this.appointmentTypeDesc = appointmentTypeDesc;
		this.description = description;
		this.historyOfPresentIllness = historyOfPresentIllness;
		this.userFullName = userFullName;
		this.createdStamp = createdStamp != null 
				? createdStamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) 
						: null;
		this.lastUpdatedStamp = lastUpdatedStamp != null 
				? lastUpdatedStamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) 
						: null;
	}
    
}
