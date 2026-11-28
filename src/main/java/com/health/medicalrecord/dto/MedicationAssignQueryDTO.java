package com.health.medicalrecord.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class MedicationAssignQueryDTO {
    private String drugId;
    private String visitId;
    private String healthcareDeliveryId;
    private String drugOrderId;
    private String patientPartyId;
    private String rxNorm;
    private String shortDescription;
    private String strength;
    private String direction;
    private BigDecimal quantity;
    private BigDecimal refills;
    private String daySupply;
    private String startDate;
    private String endDate;
    private String notes;


    public MedicationAssignQueryDTO(String drugId, String visitId, String healthcareDeliveryId, String drugOrderId,
                               String patientPartyId, String rxNorm, String shortDescription, String strength, String direction,
                               BigDecimal quantity, BigDecimal refills, String daySupply, String startDate, String endDate, String notes
                           ) {
        this.drugId = drugId;
        this.visitId = visitId;
        this.healthcareDeliveryId = healthcareDeliveryId;
        this.drugOrderId = drugOrderId;
        this.patientPartyId = patientPartyId;
        this.rxNorm = rxNorm;
        this.shortDescription = shortDescription;
        this.strength = strength;
        this.direction = direction;
        this.quantity = quantity;
        this.refills = refills;
        this.daySupply = daySupply;
        this.startDate = startDate;
        this.endDate = endDate;
        this.notes = notes;
    }
}
