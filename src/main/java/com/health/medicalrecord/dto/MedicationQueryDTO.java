package com.health.medicalrecord.dto;

import java.math.BigDecimal;

import lombok.Data;
import java.util.Set;
@Data
public class MedicationQueryDTO {

    private String drugId;
    private String visitId;
    private String healthcareDeliveryId;
    private String drugOrderId;
    private String patientPartyId;
    private String rxcui;
    private String drugName;
    private String strength;
    private String direction;
    private BigDecimal quantity;
    private BigDecimal refills;
    private String daySupply;
    private String startDate;
    private String endDate;
    private String notes;
    private String status;
    private String createdStamp;
    private String lastUpdatedStamp;
    private String userFullName;
    
    private String refillsReminder1;
    private String refillsReminder2;
    private String refillsReminder3;
    private String refillsReminder4;
    private String refillsReminder5;

    public MedicationQueryDTO(String drugId, String visitId, String healthcareDeliveryId, String drugOrderId,
                               String patientPartyId, String rxcui, String drugName, String strength, String direction,
                               BigDecimal quantity, BigDecimal refills, String daySupply, String startDate, String endDate, String notes,
                               String status, String refillsReminder1, String refillsReminder2, String refillsReminder3,
                               String refillsReminder4, String refillsReminder5, String createdStamp, String lastUpdatedStamp, String userFullName) {
        this.drugId = drugId;
        this.visitId = visitId;
        this.healthcareDeliveryId = healthcareDeliveryId;
        this.drugOrderId = drugOrderId;
        this.patientPartyId = patientPartyId;
        this.rxcui = rxcui;
        this.drugName = drugName;
        this.strength = strength;
        this.direction = direction;
        this.quantity = quantity;
        this.refills = refills;
        this.daySupply = daySupply;
        this.startDate = startDate;
        this.endDate = endDate;
        this.notes = notes;
        this.status = status;
        this.createdStamp = createdStamp;
        this.lastUpdatedStamp = lastUpdatedStamp;
        this.userFullName = userFullName;
        
        this.refillsReminder1 = refillsReminder1;
        this.refillsReminder2 = refillsReminder2;
        this.refillsReminder3 = refillsReminder3;
        this.refillsReminder4 = refillsReminder4;
        this.refillsReminder5 = refillsReminder5;     
    }
}
