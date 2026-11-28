package com.health.medicalrecord.dto;

import java.util.List;
import lombok.Data;

@Data
public class HealthCareDeliveryNoteAssignDTO {

	private List<String> healthCareDeliveryNoteAssignIds;
	private String healthCareDeliveryNoteAssignId;
	private String deliveryNotes;
	private String dataFrom;
	
}
