package com.health.medicalrecord.dto;


import lombok.Data;
import java.util.List;
import java.util.Set;
@Data
public class HealthCareDeliveryDTO {
	private String healthCareVisitId;
	private String healthCareDeliveryId;
	private String patientPartyId;
	private String deliveryNotes;
	private boolean addFavourites;
	private String createdStamp;
	private String lastUpdatedStamp;
	private String userFullName;
    private Set<String> labels;
    private List<String> deliverylabels;
}
