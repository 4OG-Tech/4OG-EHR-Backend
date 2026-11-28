package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class PharmacyOrderSentDTO {
	private String visitId;
    private String pharmacyEmail;
}
