package com.health.medicalrecord.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import java.util.List;
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HealthCareVaccineDTO {
	private String vaccinationSchedule;
    private String patientPartyId;
    private String visitId;
    private String vaccineId;
    private String cvxCode;
    private String vaccineDate;
    private String description;
    private String vaccineName;
    private String dosage;
    private String administrationRoute;
    private String manufactureDate;
    private String expiryDate;
    private String notes;
    private String batchNo;
    private String doctorPartyId;
    private String status;
    private String addFavourites;
    private String isNew;
    private String thruDate;
    private List<String> labels;
}
