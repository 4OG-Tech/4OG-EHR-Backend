package com.health.medicalrecord.dto;

import java.util.List;

import lombok.Data;

@Data
public class HealthCarePhysiotherapyDTO {
    private String healthCarePhysiotherapyId;
    private String healthCareVisitId;
    private String patientPartyId;
    private String doctorPartyId;

    // Presenting Complaint
    private List<String> primaryConcerns;
    private Integer durationValue;
    private String durationUnit;
    private String affectedArea;

    // Pain Assessment
    private String presenceOfPain;
    private String painIntensity;
    private List<String> painCharacter;
    private String triggersModifiers;

    // Functional Limitations
    private List<String> activitiesAffected;
    private String impactOnDailyLife;

    // Physical Assessment
    private String rangeOfMotion;
    private String muscleStrength;
    private String postureGait;
    private String createDated;
    private String lastUpdated;
    private String createdBy;
}
