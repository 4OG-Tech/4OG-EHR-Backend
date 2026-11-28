package com.health.external.dto;

import java.util.List;

import lombok.Data;

@Data
public class ClaimBillingRequest {
	
	private String claimId;
	private String patientPartyId;
	private String patientFirstName;
	private String patientLastName;
	private List<ClaimDiagnosisGetDTO> claimDiagnoses;
	private List<ClaimProcedureGetDTO> claimProcedures; 
	 
}
