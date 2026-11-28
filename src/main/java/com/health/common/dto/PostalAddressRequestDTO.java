package com.health.common.dto;

import lombok.Data;

@Data
public class PostalAddressRequestDTO {
	private String partyId;
    private String contactMechId;
    private String address1;
    private String address2;
    private String city;
    private String postalCode;
    private String countryGeoId;
    private String stateProvinceGeoId;
    private String continentName;
    private String notes;
}