package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class ImportDTO {
	
	private String patientId;
	private String visitId;
	private String newPatientId;

}
