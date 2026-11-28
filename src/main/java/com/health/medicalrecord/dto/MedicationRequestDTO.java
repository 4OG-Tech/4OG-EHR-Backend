package com.health.medicalrecord.dto;

import lombok.Data;

import java.util.List;
@Data
public class MedicationRequestDTO {
	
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
    private int differenceInDays;
    private int daySupply;
    private String startDate;
    private String endDate;
    private int refills;
    private boolean addFavourites;
    private String notes;
    private int price;
    private List<String> labels; 
}
