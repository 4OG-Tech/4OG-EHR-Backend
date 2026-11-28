package com.health.patient.dto;

import java.util.List;

import lombok.Data;

@Data
public class PatientDocumentDownloadRequest {
	private String patientPartyId;
	private List<String> resourceIds;

}
