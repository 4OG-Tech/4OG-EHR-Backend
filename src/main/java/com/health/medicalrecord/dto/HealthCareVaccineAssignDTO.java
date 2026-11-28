package com.health.medicalrecord.dto;

import java.util.List;

import lombok.Data;

/**
 * DTO for saving and retrieving favorite vaccines assigned by a doctor.
 */
@Data
public class HealthCareVaccineAssignDTO {

	private List<String> healthCareVaccineAssignIds;
	private String healthCareVaccineAssignId;
	private String doctorPartyId;
    private String cvxCode;
    private String vaccineName;
    private String description;
    private String dataFrom;
}
