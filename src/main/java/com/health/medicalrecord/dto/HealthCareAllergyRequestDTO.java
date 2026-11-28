package com.health.medicalrecord.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class HealthCareAllergyRequestDTO {
	private String patientPartyId;
    private String healthCareVisitId;
    private String healthCareAllergyId;
    private String allergyType; //medical ,food,others
    private String allergencodeId;
    private String allergen;
    private String reaction;
    private String severity;
    private String status;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate fromDate;
    private String notes; //description
    private String description;//short description
    //private String doctorPartyId;
    
}
