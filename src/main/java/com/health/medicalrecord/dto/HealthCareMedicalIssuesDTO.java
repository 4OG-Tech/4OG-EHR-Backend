package com.health.medicalrecord.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class HealthCareMedicalIssuesDTO {

    private String medicalIssueId;
    private String healthCareVisitId;
    private String doctorPartyId;
    private String patientPartyId;
    private String generalIssues;
    private String skinIssues;
    private String heentIssues;
    private String cardiovascularIssues;
    private String respiratoryIssues;
    private String gastrointestinalIssues;
    private String genitourinaryIssues;
    private String musculoskeletalIssues;
    private String neurologicalIssues;
    private String psychiatricIssues;
    private String endocrineIssues;
    private String hematologicIssues;
    private String userFullName;
    private String lastUpdatedStamp;
    private String createdStamp;
}
