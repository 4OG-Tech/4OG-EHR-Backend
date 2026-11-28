package com.health.medicalrecord.dto;

import lombok.Data;

@Data
public class PharmacyEmailListDTO {
	private String pharmacyId;
    private String pharmacyName;
    private String userLoginId; 
    private String contactNumber;
    private String countryCode;
    private String mobileCountryCode;
}
