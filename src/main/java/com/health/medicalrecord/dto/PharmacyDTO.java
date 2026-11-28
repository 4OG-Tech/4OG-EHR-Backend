package com.health.medicalrecord.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PharmacyDTO {
	private String userPartyId;
	private String pharmacyName;
	private String userLoginId;
	private String primaryPhone;
	private String mobileCountryCode;
}
