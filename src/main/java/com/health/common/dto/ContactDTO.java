package com.health.common.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Patient Contact Information.
 */
@Data
@NoArgsConstructor
public class ContactDTO {
    private String contactMechId;
    private String address1;
    private String address2;
    private String city;
    private String postalCode;
    private String countryGeoId;
    private String stateProvinceGeoId;
    private String notes;

    private String countryCode;
    private String secondaryMobile;

    private String country;
    private String state;
    
 // Constructor for Query Mapping
    public ContactDTO(String contactMechId, String address1, String address2, String city,
                             String postalCode, String countryGeoId, String stateProvinceGeoId, String notes, 
                             String state, String country) {
        this.contactMechId = contactMechId;
        this.address1 = address1;
        this.address2 = address2;
        this.city = city;
        this.postalCode = postalCode;
        this.countryGeoId = countryGeoId;
        this.stateProvinceGeoId = stateProvinceGeoId;
        this.notes = notes;
        this.state = state;
        this.country = country;
    }

    public ContactDTO(String countryCode, String secondaryMobile) {
        this.countryCode = countryCode;
        this.secondaryMobile = secondaryMobile;
    }
    
    public String getCountryCode() {
        return countryCode;
    }

    public String getSecondaryMobile() {
        return secondaryMobile;
    }


}
