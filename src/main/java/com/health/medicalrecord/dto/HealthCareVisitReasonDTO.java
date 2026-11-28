package com.health.medicalrecord.dto;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class HealthCareVisitReasonDTO {
    private String visitId;
    private String visitReasonId;
    private String patientPartyId;
    private String appointmentType;
    private String appointmentTypeDesc;
    private String description;
    private String historyOfPresentIllness;
    private boolean addFavourites;
    private List<String> labels;
}

