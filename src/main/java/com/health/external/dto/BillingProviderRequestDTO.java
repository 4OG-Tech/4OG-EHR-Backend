package com.health.external.dto;

import lombok.Data;

@Data
public class BillingProviderRequestDTO {

    private String billingProviderId;
    private String providerFirstName;
    private String providerLastName;
    private String organizationName;
    private String dbaName;
    private String mobileNumber; //mobile Number
    private String mobileCountryCode; //91
    private String npiType;
    private String npiNumber;
    private String taxIdType;
    private String taxIdNumber;
    private String taxonomyCode;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String postalCode;
    private String stateProvinceGeoId;
    private String countryGeoId;
    private String submitterFirstName;
    private String submitterLastName;
    private String submitterOrganizationName;
    private String submitterMobileCountryCode;
    private String submitterMobileNumber;
    private String serviceCode;
    private String currency;
    private String status;
}
