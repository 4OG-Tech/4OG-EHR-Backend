package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class MedicationResponseDTO {

	private String drugId;
    private String visitId;
    private String healthcareDeliveryId;
    private String drugOrderId;
    private String patientPartyId;
    private String rxcui;
    private String drugName;
    private String strength;
    private String direction;
    private int quantity;
    private int refills;
    private int daySupply;
    private String startDate;
    private String endDate;
    private String notes;
    private boolean addFavourites;
    
    private String refillsReminder1;
    private String refillsReminder2;
    private String refillsReminder3;
    private String refillsReminder4;
    private String refillsReminder5;
    
}
