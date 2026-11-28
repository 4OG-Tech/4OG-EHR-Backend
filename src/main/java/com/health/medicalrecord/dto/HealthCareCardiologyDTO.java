package com.health.medicalrecord.dto;

import java.util.List;

import lombok.Data;

@Data
public class HealthCareCardiologyDTO {

    private String healthCareCardiologyId;
    private String partyId; // Reference to Patient
    private String healthCareVisitId; // Reference to HealthCareVisit
    private String doctorPartyId;
    private String heartRate;
    private String respiratoryRate;
    private String systolicBp;
    private String diastolicBp;
    private String oxygenSaturation;
    private List<String> cardiologySymptoms;
    private String heartRhythm;
    private String ejectionFraction;
    private String qrsComplex;
    private String ctni;
    private String ctnt;
    private String bnp;
    private String ntProbnp;
    private String ldl;
    private String hdl;
    private String triglycerides;
    private String totalCholesterol;
    private String cardiacOutput;
    private String strokeVolume;
    private String normalPap;
    private String systolicPap;
    private String diastolicPap;
    private String createDated;
    private String lastUpdated;
    private String createdBy;	
    
}
