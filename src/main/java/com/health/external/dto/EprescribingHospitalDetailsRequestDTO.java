package com.health.external.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EprescribingHospitalDetailsRequestDTO {
	private String userLoginId;
    private String countryCode;
    private String mobileNumber;
    private String groupName;
    private String faxNumber;
    private String taxId;
    private String address1;
    private String address2;
    private String city;
    private String stateProvinceGeoId;
    private String postalCode;
}
