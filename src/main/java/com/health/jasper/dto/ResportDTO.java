package com.health.jasper.dto;

import lombok.Data;

@Data
public class ResportDTO {
	
	private String reportName;
	private String exportType;
	private String fromDate;
	private String toDate;
	
	private String userPartyId;
	private String visitId;
	private String patientPartyId;
	private String invoiceId;
	private String admissionId;
	private String hospitalPartyId;
	private String timeZone;
	private String showLogo;
	
}
