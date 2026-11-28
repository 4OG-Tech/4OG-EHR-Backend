package com.health.medicalrecord.dto;

import java.util.List;

import lombok.Data;

@Data
public class HealthCareGastroenterologyDTO {
    private String healthCareGastroenterologyId;
    private String healthCareVisitId;
    private String patientPartyId;
    private String doctorPartyId;

    // Presenting Complaint
    private List<String> primaryConcerns;
    private Integer concernDurationValue;
    private String concernDurationUnit;
    private String progression;

    // Pain Assessment
    private String presenceOfPain;
    private String affectedLocation;
    private String painQuality;
    private String severity;
    private String onset;
    private String pattern;

    // Bowel Symptoms
    private Integer stoolFrequency;
    private String stoolConsistency;
    private String stoolColour;
    private String bloodInStool;
    
    private String createDated;
    private String lastUpdated;
    private String createdBy;
}
