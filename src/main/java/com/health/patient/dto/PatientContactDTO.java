package com.health.patient.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Patient Contact Information.
 */
@Data
@NoArgsConstructor
public class PatientContactDTO {
    private String contactMechId;
    private String address1;
    private String address2;
    private String city;
    private String postalCode;
    private String countryGeoId;
    private String country;
    private String state;
    private String stateProvinceGeoId;
    private String notes;

    private String countryCode;
    private String secondaryMobile;

    private String contactId;
    private String partyId;
    private String alternateContactName;
    private String alternateContactNumber;
    private String alternateCountryCode;
    private String relationship;
    
 // Constructor for Query Mapping
    public PatientContactDTO(String contactMechId, String address1, String address2, String city,
                             String postalCode, String countryGeoId, String stateProvinceGeoId, String notes) {
        this.contactMechId = contactMechId;
        this.address1 = address1;
        this.address2 = address2;
        this.city = city;
        this.postalCode = postalCode;
        this.countryGeoId = countryGeoId;
        this.stateProvinceGeoId = stateProvinceGeoId;
        this.notes = notes;
    }

    public PatientContactDTO(String countryCode, String secondaryMobile) {
        this.countryCode = countryCode;
        this.secondaryMobile = secondaryMobile;
    }
    
    public String getCountryCode() {
        return countryCode;
    }

    public String getSecondaryMobile() {
        return secondaryMobile;
    }

    public PatientContactDTO(String contactId, String partyId, String alternateContactName, String alternateContactNumber, String relationship) {
        this.contactId = contactId;
        this.partyId = partyId;
        this.alternateContactName = alternateContactName;
        this.alternateContactNumber = alternateContactNumber;
        this.relationship = relationship;
    }
}
