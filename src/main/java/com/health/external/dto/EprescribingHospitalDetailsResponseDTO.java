package com.health.external.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EprescribingHospitalDetailsResponseDTO {
    private String userLoginId;
	private String countryCode;
	private String mobileNumber;
	private String groupName;
	private String address1;
	private String address2;
	private String city;
	private String stateProvinceGeoId;
	private String postalCode;
}
