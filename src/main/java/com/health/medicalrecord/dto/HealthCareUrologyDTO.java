package com.health.medicalrecord.dto;

import java.util.List;

import lombok.Data;

@Data
public class HealthCareUrologyDTO {
    private String healthCareUrologyId;
    private String healthCareVisitId;
    private String partyId;
    private String doctorPartyId;
    private List<String> presentingComplaint;
    private String painLocation;
    private String painSeverity;
    private String painCharacter;
    private String aggravatingFactors;
    private String voidingPattern;
    private String nocturia;
    private String urineColour;
    private String urineOdour;
    private String urineSediment;
    private String urineBlood;
    private String createDated;
    private String lastUpdated;
    private String createdBy;
}