package com.health.medicalrecord.dto;

import lombok.Data;
import java.util.Set;
/**
 * DTO representing a vaccine record for a patient visit.
 */
@Data
public class HealthCareVaccineResponseDTO {

    private String vaccineId;
    private String patientPartyId;
    private String visitId;
    private String cvxCode;
    private String vaccineName;
    private String dosage;
    private String administrationRoute;
    private String manufactureDate;
    private String expiryDate;
    private String description;
    private String notes;
    private String batchNo;
    private String doctorPartyId;
    private String status;
    private String vaccineDate;
    private String vaccinationSchedule;
    private String createdStamp;
    private String lastUpdatedStamp;
    private String userFullName;
    private Set<String> labels;
}
