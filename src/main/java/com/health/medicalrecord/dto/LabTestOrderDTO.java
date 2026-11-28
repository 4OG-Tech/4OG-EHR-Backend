package com.health.medicalrecord.dto;


import java.util.List;

import com.health.laborder.dto.LabFileResponseDTO;

import lombok.Data;

@Data
public class LabTestOrderDTO {
	private String testOrderId;
    private String healthCareLaboratoryId;  // optional for update
    private String description;             // short description
    private String notes;
    private String diagnosticImage;
    private String partyId;
    private String healthCareVisitId;
    private String price;
    private String codeId;     // either LOINC_NUM or TEST_CODE
    private String codeType;   // values: "FREE-TEXT", "LOINC-NUM", "TEST-CODE"
    private String Status;
    private String addFavourites;
    private List<HealthCareResultDTO> results;
    private List<LabFileResponseDTO> labRepots;
    private String createdStamp;
    private String lastUpdatedStamp;
    private String userFullname;
    private List<String> labels;
}
