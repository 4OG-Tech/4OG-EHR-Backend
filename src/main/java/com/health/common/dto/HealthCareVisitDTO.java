package com.health.common.dto;

import lombok.Data;

@Data
public class HealthCareVisitDTO {
	String visitId;
    String patientName;
    String createdOn;
    String updatedOn;
    String visitStatus;
    String appointmentType;
}
