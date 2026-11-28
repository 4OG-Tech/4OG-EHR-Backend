package com.health.external.dto;

import java.util.Date;

import lombok.Data;

@Data
public class InsuranceInformationPayloadDTO {
   // private InsuranceInformationRequestDTO primary;
   // private InsuranceInformationRequestDTO secondary;
    
    private String insuranceInformationId; // For update scenarios
    private String patientPartyId;
    private String insuranceType;
    private String claimType;
    private String payerId;
    private String payerIdName;
    private String healthInsuranceProgram;
    private String insuranceNumber;
    private String groupNumber;
    private String patientRelationshipToInsured;
    private String startDate;
    private String endDate;
    private String countryCode;
    private String mobileNumber;
    private String firstName;
    private String lastName;
    private String gender;
    private Date birthDate;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String postalCode;
    private String stateProvinceGeoId;
    private String countryGeoId;
    private Boolean demographicsStatus;
    
}
