package com.health.external.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class ClaimValidationRequestDTO {
    private String patientPartyId;
    private String tradingPartnerServiceId;
    private String receiverOrgName;
    private String paymentResponsibilityLevelCode;

    @JsonProperty("billingProviderNpi")
    @JsonAlias({"biilingProviderNpi"})
    private String billingProviderNpi;

    @JsonProperty("billingProviderSsn")
    @JsonAlias({"biilingProviderSsn"})
    private String billingProviderSsn;

    @JsonProperty("billingProviderOrgName")
    @JsonAlias({"biilingProviderOrgName"})
    private String billingProviderOrgName;

    @JsonProperty("billingProviderAddress")
    @JsonAlias({"biilingProviderAddress"})
    private String billingProviderAddress;

    @JsonProperty("billingProviderCity")
    @JsonAlias({"biilingProviderCity"})
    private String billingProviderCity;

    @JsonProperty("billingProviderState")
    @JsonAlias({"biilingProviderState"})
    private String billingProviderState;

    @JsonProperty("billingProviderPostal")
    @JsonAlias({"biilingProviderPostal"})
    private String billingProviderPostal;

    private String insuranceIdNumber;
    private String billingContactName;
    private String claimId;
    private String patientControlNumber;
    private String claimFilingCode;
    private String claimFrequency;
    private String claimChargeAmount;
    private String placeOfServiceCode;
    private String planParticipationCode;
    private String benefitsAssignmentCertificationIndicator;
    private String releaseInformationCode;
    
    private String submitterFirstName;
    private String submitterLastName;
    private String submitterMobileNumber;
    private String submitterOrganizationName;
    
    private List<DiagnosisCodeDTO> diagnosisCodes;    
    private List<ServiceLineDTO> serviceLines;
}
