package com.health.medicalrecord.dto;

import lombok.Data;

import java.util.List;

@Data
public class VitalsDto {
	
	private String laboratoryId;
    private String healthCareVisitId;
    private String patientPartyId;
    private String doctorPartyId;
    private List<VitalDto> vitals;
}

