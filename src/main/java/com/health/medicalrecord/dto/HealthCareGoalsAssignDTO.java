package com.health.medicalrecord.dto;

import java.util.List;
import lombok.Data;

@Data
public class HealthCareGoalsAssignDTO {
	
	private List<String> healthCareGoalAssignIds;
    private String healthCareGoalAssignId;
    private String doctorPartyId;
    private String description;
    private String dataFrom;
}
